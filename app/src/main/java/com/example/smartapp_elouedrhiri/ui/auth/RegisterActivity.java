package com.example.smartapp_elouedrhiri.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.smartapp_elouedrhiri.R;
import com.example.smartapp_elouedrhiri.data.auth.AuthManager;
import com.example.smartapp_elouedrhiri.data.model.User;
import com.example.smartapp_elouedrhiri.data.session.SessionManager;
import com.example.smartapp_elouedrhiri.ui.home.HomeActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText etName, etEmail, etPassword;
    private RadioGroup rgRole;
    private MaterialButton btnRegister;
    private ProgressBar progress;
    private TextView tvBackToLogin;

    private final AuthManager authManager = new AuthManager();
    private SessionManager session;
    private final Handler timeoutHandler = new Handler(Looper.getMainLooper());
    private Runnable timeoutRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        session = new SessionManager(this);

        etName        = findViewById(R.id.etName);
        etEmail       = findViewById(R.id.etEmail);
        etPassword    = findViewById(R.id.etPassword);
        rgRole        = findViewById(R.id.rgRole);
        btnRegister   = findViewById(R.id.btnRegister);
        progress      = findViewById(R.id.progress);
        tvBackToLogin = findViewById(R.id.tvBackToLogin);

        btnRegister.setOnClickListener(v -> handleRegister());
        tvBackToLogin.setOnClickListener(v -> finish());
    }

    private void handleRegister() {
        String name     = textOf(etName);
        String email    = textOf(etEmail);
        String password = etPassword.getText() != null ? etPassword.getText().toString() : "";
        String role     = rgRole.getCheckedRadioButtonId() == R.id.rbResto ? "RESTAURATEUR" : "CLIENT";

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Tous les champs sont requis", Toast.LENGTH_SHORT).show();
            return;
        }
        if (password.length() < 6) {
            Toast.makeText(this, "Mot de passe : 6 caractères minimum", Toast.LENGTH_SHORT).show();
            return;
        }

        setLoading(true);

        timeoutRunnable = () -> {
            if (progress.getVisibility() == View.VISIBLE) {
                Toast.makeText(this,
                        "Inscription lente — c'est normal sur émulateur. " +
                        "Utilisez un vrai appareil pour plus de rapidité.",
                        Toast.LENGTH_LONG).show();
            }
        };
        timeoutHandler.postDelayed(timeoutRunnable, 12000);

        authManager.register(email, password, name, role, new AuthManager.AuthCallback() {
            @Override public void onSuccess(User user) {
                cancelTimeout();
                setLoading(false);
                session.saveUser(user);
                Toast.makeText(RegisterActivity.this,
                        "Bienvenue " + user.name + " !", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(RegisterActivity.this, HomeActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
            @Override public void onError(String message) {
                cancelTimeout();
                setLoading(false);
                Toast.makeText(RegisterActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void cancelTimeout() {
        if (timeoutRunnable != null) {
            timeoutHandler.removeCallbacks(timeoutRunnable);
        }
    }

    private String textOf(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    private void setLoading(boolean loading) {
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnRegister.setEnabled(!loading);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        cancelTimeout();
    }
}
