package com.example.smartapp_elouedrhiri.ui.chat;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.smartapp_elouedrhiri.R;
import com.example.smartapp_elouedrhiri.data.api.ApiClient;
import com.example.smartapp_elouedrhiri.data.api.ApiService;
import com.example.smartapp_elouedrhiri.data.model.ApiResponse;
import com.google.android.material.textfield.TextInputEditText;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChatAssistantActivity extends AppCompatActivity {
    private ApiService api;
    private TextView tvConversation;
    private TextInputEditText etPrompt;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat_assistant);
        api = ApiClient.getApiService();
        tvConversation = findViewById(R.id.tvConversation);
        etPrompt = findViewById(R.id.etPrompt);
        tvConversation.setText(
                "Assistant: Bonjour, je suis l'IA locale de SmartApp via Ollama. " +
                "Je connais le projet, les restaurants et les plats du backend.\n");
        findViewById(R.id.btnAsk).setOnClickListener(v -> askOllama());
    }

    private void askOllama() {
        String prompt = etPrompt.getText() != null ? etPrompt.getText().toString().trim() : "";
        if (prompt.isEmpty()) return;

        StringBuilder sb = new StringBuilder(tvConversation.getText());
        sb.append("\nVous: ").append(prompt).append("\n");
        sb.append("Assistant: reflexion locale avec Ollama...\n");
        tvConversation.setText(sb.toString());
        etPrompt.setText("");

        api.askAssistant(new ApiService.AiRequest(prompt)).enqueue(new Callback<ApiResponse<ApiService.AiResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<ApiService.AiResponse>> call,
                                   Response<ApiResponse<ApiService.AiResponse>> response) {
                String current = removeLoadingLine();
                if (response.isSuccessful() && response.body() != null
                        && response.body().success && response.body().data != null) {
                    tvConversation.setText(current + "Assistant: " + response.body().data.answer + "\n");
                } else {
                    tvConversation.setText(current +
                            "Assistant: erreur IA (" + response.code() + ") " + errorText(response) + "\n");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<ApiService.AiResponse>> call, Throwable t) {
                String current = removeLoadingLine();
                tvConversation.setText(current +
                        "Assistant: connexion impossible a l'IA locale: " + t.getMessage() + "\n");
            }
        });
    }

    private String removeLoadingLine() {
        return tvConversation.getText().toString()
                .replace("Assistant: reflexion locale avec Ollama...\n", "");
    }

    private String errorText(Response<?> response) {
        if (response.errorBody() == null) return "Verifiez le backend et Ollama.";
        try {
            return response.errorBody().string();
        } catch (IOException e) {
            return "Erreur illisible.";
        }
    }
}
