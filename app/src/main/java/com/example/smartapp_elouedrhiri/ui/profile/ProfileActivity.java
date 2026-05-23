package com.example.smartapp_elouedrhiri.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.smartapp_elouedrhiri.R;
import com.example.smartapp_elouedrhiri.data.model.User;
import com.example.smartapp_elouedrhiri.data.session.SessionManager;
import com.example.smartapp_elouedrhiri.ui.chat.ChatAssistantActivity;
import com.example.smartapp_elouedrhiri.ui.orders.OrderHistoryActivity;

public class ProfileActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        User user = new SessionManager(this).getUser();
        String name = user != null && user.name != null ? user.name : "Invité";
        String email = user != null && user.email != null ? user.email : "";
        String role = user != null && user.role != null ? user.role : "CLIENT";

        ((TextView) findViewById(R.id.tvAvatar)).setText(initials(name));
        ((TextView) findViewById(R.id.tvName)).setText(name);
        ((TextView) findViewById(R.id.tvMeta)).setText(email + " | " + role);
        ((TextView) findViewById(R.id.tvAvatarDescription)).setText(
                "Avatar temps réel: il est généré depuis votre nom et votre rôle. " +
                "Il reste visible dans le profil et peut évoluer avec les données utilisateur.");

        findViewById(R.id.btnOrders).setOnClickListener(v ->
                startActivity(new Intent(this, OrderHistoryActivity.class)));
        findViewById(R.id.btnAssistant).setOnClickListener(v ->
                startActivity(new Intent(this, ChatAssistantActivity.class)));
    }

    private String initials(String name) {
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 0 || parts[0].isEmpty()) return "S";
        String first = parts[0].substring(0, 1);
        String second = parts.length > 1 ? parts[1].substring(0, 1) : "";
        return (first + second).toUpperCase();
    }
}
