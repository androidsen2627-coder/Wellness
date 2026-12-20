package com.example.wellness1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ScannerCameraActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_scanner_camera);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageButton btnBack = findViewById(R.id.btnBack);
        TextView tvCameraTitle = findViewById(R.id.tvCameraTitle);
        TextView tvInstruction = findViewById(R.id.tvInstruction);
        Button btnCapture = findViewById(R.id.btnCapture);

        String mode = getIntent().getStringExtra(CameraActivity.EXTRA_CAMERA_MODE);
        if (mode != null && mode.equals(CameraActivity.MODE_PRODUCT_LABEL)) {
            tvCameraTitle.setText("Product Label Scanner");
            tvInstruction.setText("Align nutrition facts or ingredients label within frame");
        } else {
            tvCameraTitle.setText("Food Review Camera");
            tvInstruction.setText("Position the cooked meal or dish within frame for AI analysis");
        }

        btnBack.setOnClickListener(v -> finish());

        btnCapture.setOnClickListener(v -> {
            Intent intent = new Intent(ScannerCameraActivity.this, FoodNutritionActivity.class);
            intent.putExtra(CameraActivity.EXTRA_CAMERA_MODE, mode);
            startActivity(intent);
            finish();
        });
    }
}
