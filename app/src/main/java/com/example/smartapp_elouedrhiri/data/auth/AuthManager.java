package com.example.smartapp_elouedrhiri.data.auth;

import androidx.annotation.NonNull;

import com.example.smartapp_elouedrhiri.data.api.ApiClient;
import com.example.smartapp_elouedrhiri.data.api.ApiService;
import com.example.smartapp_elouedrhiri.data.model.ApiResponse;
import com.example.smartapp_elouedrhiri.data.model.User;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Wrapper Firebase + sync backend.
 *
 * Flux d'inscription :
 *   register(email, password) → Firebase crée user → callback success
 *   → on appelle authSync(name, role) sur le backend pour créer le user en BDD locale
 *
 * Flux de connexion :
 *   login(email, password) → Firebase auth → callback success
 *   → on appelle authSync() pour récupérer/synchroniser le user backend
 */
public class AuthManager {

    public interface AuthCallback {
        void onSuccess(User user);
        void onError(String message);
    }

    private final FirebaseAuth firebaseAuth = FirebaseAuth.getInstance();
    private final ApiService api = ApiClient.getApiService();

    public boolean isLoggedIn() {
        return firebaseAuth.getCurrentUser() != null;
    }

    public FirebaseUser getCurrentFirebaseUser() {
        return firebaseAuth.getCurrentUser();
    }

    /**
     * Inscription : crée le compte Firebase puis synchronise avec le backend.
     */
    public void register(String email, String password, String name, String role,
                         AuthCallback cb) {
        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful()) {
                        cb.onError(getFirebaseError(task.getException()));
                        return;
                    }
                    syncWithBackend(name, role, cb);
                });
    }

    /**
     * Connexion : auth Firebase puis sync backend (qui retourne le profil existant).
     */
    public void login(String email, String password, AuthCallback cb) {
        firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful()) {
                        cb.onError(getFirebaseError(task.getException()));
                        return;
                    }
                    // On sync sans name/role : le backend retournera le user existant
                    syncWithBackend(null, null, cb);
                });
    }

    /**
     * Synchronise le user Firebase courant avec le backend et retourne le User en BDD.
     */
    public void syncWithBackend(String name, String role, AuthCallback cb) {
        ApiService.AuthSyncRequest body = new ApiService.AuthSyncRequest(name, role);
        api.authSync(body).enqueue(new Callback<ApiResponse<ApiService.AuthSyncResponse>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<ApiService.AuthSyncResponse>> call,
                                   @NonNull Response<ApiResponse<ApiService.AuthSyncResponse>> response) {
                if (response.isSuccessful() && response.body() != null
                        && response.body().success && response.body().data != null) {
                    cb.onSuccess(response.body().data.user);
                } else {
                    String msg = "Erreur serveur";
                    if (response.body() != null && response.body().error != null) {
                        msg = response.body().error.message;
                    }
                    cb.onError(msg);
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<ApiService.AuthSyncResponse>> call,
                                  @NonNull Throwable t) {
                cb.onError("Connexion au serveur impossible : " + t.getMessage());
            }
        });
    }

    public void signOut() {
        firebaseAuth.signOut();
    }

    private String getFirebaseError(Exception e) {
        if (e == null) return "Erreur inconnue";
        String m = e.getMessage();
        if (m == null) return "Erreur d'authentification";
        if (m.contains("email address is already")) return "Cet email est déjà utilisé.";
        if (m.contains("password is invalid")) return "Mot de passe incorrect.";
        if (m.contains("no user record")) return "Aucun compte avec cet email.";
        if (m.contains("badly formatted")) return "Email invalide.";
        if (m.contains("at least 6 characters")) return "Le mot de passe doit faire au moins 6 caractères.";
        return m;
    }
}
