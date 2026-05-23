package com.example.smartapp_elouedrhiri.ui.orders;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.smartapp_elouedrhiri.R;
import com.google.android.material.textfield.TextInputEditText;

public class OrderReturnActivity extends AppCompatActivity {
    public static final String EXTRA_ORDER_ID = "order_id";

    private ImageView ivPhoto;
    private TextInputEditText etReason;
    private boolean hasPhoto;

    private final ActivityResultLauncher<Void> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.TakePicturePreview(),
            this::onPhotoTaken);

    private final ActivityResultLauncher<String> permissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            granted -> {
                if (granted) cameraLauncher.launch(null);
                else Toast.makeText(this, "Permission caméra refusée", Toast.LENGTH_SHORT).show();
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_return);
        long orderId = getIntent().getLongExtra(EXTRA_ORDER_ID, -1);
        ((TextView) findViewById(R.id.tvOrder)).setText("Commande #" + orderId);
        ivPhoto = findViewById(R.id.ivPhoto);
        etReason = findViewById(R.id.etReason);
        findViewById(R.id.btnCamera).setOnClickListener(v -> openCamera());
        findViewById(R.id.btnSubmit).setOnClickListener(v -> submitReturn());
    }

    private void openCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            cameraLauncher.launch(null);
        } else {
            permissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void onPhotoTaken(Bitmap bitmap) {
        if (bitmap != null) {
            hasPhoto = true;
            ivPhoto.setImageBitmap(bitmap);
        }
    }

    private void submitReturn() {
        String reason = etReason.getText() != null ? etReason.getText().toString().trim() : "";
        if (!hasPhoto) {
            Toast.makeText(this, "Prenez une photo de la commande", Toast.LENGTH_SHORT).show();
            return;
        }
        if (reason.isEmpty()) {
            Toast.makeText(this, "Expliquez le motif du retour", Toast.LENGTH_SHORT).show();
            return;
        }
        Toast.makeText(this, "Demande de retour enregistrée avec photo", Toast.LENGTH_LONG).show();
        finish();
    }
}
