package com.example.wellness1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.card.MaterialCardView;

public class CameraActivity extends AppCompatActivity {

    public static final String EXTRA_CAMERA_MODE = "camera_mode";
    public static final String MODE_FOOD_REVIEW = "food_review";
    public static final String MODE_PRODUCT_LABEL = "product_label";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_camera);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        MaterialCardView cardFoodReview = findViewById(R.id.cardFoodReview);
        MaterialCardView cardProductLabel = findViewById(R.id.cardProductLabel);
        Button btnBackToMenu = findViewById(R.id.btnBackToMenu);

        cardFoodReview.setOnClickListener(v -> {
            Intent intent = new Intent(CameraActivity.this, ScannerCameraActivity.class);
            intent.putExtra(EXTRA_CAMERA_MODE, MODE_FOOD_REVIEW);
            startActivity(intent);
        });

        cardProductLabel.setOnClickListener(v -> {
            Intent intent = new Intent(CameraActivity.this, ScannerCameraActivity.class);
            intent.putExtra(EXTRA_CAMERA_MODE, MODE_PRODUCT_LABEL);
            startActivity(intent);
        });

        btnBackToMenu.setOnClickListener(v -> finish());
    }
}
