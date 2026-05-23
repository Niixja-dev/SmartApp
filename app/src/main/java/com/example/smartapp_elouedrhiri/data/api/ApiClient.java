package com.example.smartapp_elouedrhiri.data.api;

import com.example.smartapp_elouedrhiri.BuildConfig;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GetTokenResult;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Singleton qui crée et expose l'instance Retrofit (ApiService).
 * Inclut un intercepteur qui ajoute automatiquement le token Firebase
 * en header Authorization sur chaque requête.
 */
public final class ApiClient {

    private static volatile ApiService instance;

    private ApiClient() {}

    public static ApiService getApiService() {
        if (instance == null) {
            synchronized (ApiClient.class) {
                if (instance == null) {
                    instance = build();
                }
            }
        }
        return instance;
    }

    private static ApiService build() {
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(BuildConfig.DEBUG
                ? HttpLoggingInterceptor.Level.BODY
                : HttpLoggingInterceptor.Level.NONE);

        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(new AuthInterceptor())
                .addInterceptor(logging)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(120, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BuildConfig.API_BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        return retrofit.create(ApiService.class);
    }

    /**
     * Intercepteur OkHttp qui récupère (de manière synchrone) l'ID Token Firebase
     * de l'utilisateur courant et l'ajoute en header Authorization.
     */
    private static class AuthInterceptor implements Interceptor {
        @Override
        public Response intercept(Chain chain) throws IOException {
            Request original = chain.request();

            // Si déjà un header Authorization, on ne touche pas
            if (original.header("Authorization") != null) {
                return chain.proceed(original);
            }

            String token = null;
            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            if (user != null) {
                try {
                    GetTokenResult result = Tasks.await(user.getIdToken(false));
                    token = result.getToken();
                } catch (Exception e) {
                    // Token indisponible, on continue sans (le backend renverra 401)
                }
            }

            Request.Builder builder = original.newBuilder();
            if (token != null) {
                builder.header("Authorization", "Bearer " + token);
            }
            return chain.proceed(builder.build());
        }
    }
}
