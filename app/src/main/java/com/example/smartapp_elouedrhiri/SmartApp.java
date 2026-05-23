package com.example.smartapp_elouedrhiri;

import android.app.Application;
import android.util.Log;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;

/**
 * Application class globale. Initialise Firebase au démarrage.
 */
public class SmartApp extends Application {

    private static final String TAG = "SmartApp";

    @Override
    public void onCreate() {
        super.onCreate();
        FirebaseApp.initializeApp(this);

        // En DEBUG uniquement : désactive la vérification reCAPTCHA/App Check
        // qui rend l'auth lente sur émulateur. À NE PAS activer en release.
        if (BuildConfig.DEBUG) {
            FirebaseAuth.getInstance().getFirebaseAuthSettings()
                    .setAppVerificationDisabledForTesting(true);
            Log.d(TAG, "AppVerificationDisabledForTesting = true (debug mode)");

            // Option : utiliser l'émulateur Firebase Auth pour des tests instantanés.
            // Nécessite de lancer dans un terminal (dossier backend) :
            //   firebase emulators:start --only auth
            // Puis décommenter la ligne ci-dessous :
            // FirebaseAuth.getInstance().useEmulator("10.0.2.2", 9099);
        }
    }
}
