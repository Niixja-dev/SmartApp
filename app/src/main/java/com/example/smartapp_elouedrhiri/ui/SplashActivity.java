package com.example.smartapp_elouedrhiri.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.example.smartapp_elouedrhiri.R;
import com.example.smartapp_elouedrhiri.data.auth.AuthManager;
import com.example.smartapp_elouedrhiri.data.model.User;
import com.example.smartapp_elouedrhiri.data.session.SessionManager;
import com.example.smartapp_elouedrhiri.ui.auth.LoginActivity;
import com.example.smartapp_elouedrhiri.ui.home.HomeActivity;
import androidx.constraintlayout.motion.widget.MotionLayout;

/**
 * Écran d'accueil. Affiche le logo 1.5s puis :
 *  - si user Firebase loggé → tente sync backend → HomeActivity
 *  - sinon → LoginActivity
 */
public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DURATION_MS = 1500;

    private final AuthManager authManager = new AuthManager();
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        session = new SessionManager(this);

        MotionLayout motionLayout = findViewById(R.id.motionLayout);
        if (motionLayout != null) {
            motionLayout.setTransitionListener(new MotionLayout.TransitionListener() {
                @Override
                public void onTransitionStarted(MotionLayout motionLayout, int startId, int endId) {}

                @Override
                public void onTransitionChange(MotionLayout motionLayout, int startId, int endId, float progress) {}

                @Override
                public void onTransitionCompleted(MotionLayout motionLayout, int currentId) {
                    route();
                }

                @Override
                public void onTransitionTrigger(MotionLayout motionLayout, int triggerId, boolean positive, float progress) {}
            });
        } else {
            new Handler(Looper.getMainLooper()).postDelayed(this::route, SPLASH_DURATION_MS);
        }
    }

    private void route() {
        if (authManager.isLoggedIn()) {
            // Sync silencieux : si OK on va à Home, sinon on retombe sur Login
            authManager.syncWithBackend(null, null, new AuthManager.AuthCallback() {
                @Override public void onSuccess(User user) {
                    session.saveUser(user);
                    goTo(HomeActivity.class);
                }
                @Override public void onError(String message) {
                    authManager.signOut();
                    session.clear();
                    goTo(LoginActivity.class);
                }
            });
        } else {
            goTo(LoginActivity.class);
        }
    }

    private void goTo(Class<?> activity) {
        startActivity(new Intent(this, activity));
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }
}
