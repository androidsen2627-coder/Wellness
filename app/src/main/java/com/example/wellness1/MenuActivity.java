package com.example.wellness1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MenuActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_menu);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        TextView tvGreeting = findViewById(R.id.tvGreeting);
        TextView tvDayCount = findViewById(R.id.tvDayCount);

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            String name = currentUser.getDisplayName();
            if (name == null || name.isEmpty()) {
                String email = currentUser.getEmail();
                if (email != null && email.contains("@")) {
                    name = email.substring(0, email.indexOf('@'));
                } else {
                    name = "User";
                }
            }
            tvGreeting.setText("Hello, " + name);

            if (currentUser.getMetadata() != null) {
                long creationTimestamp = currentUser.getMetadata().getCreationTimestamp();
                long currentTime = System.currentTimeMillis();
                long diffMillis = currentTime - creationTimestamp;
                long days = diffMillis / (1000L * 60L * 60L * 24L);
                long activeDays = Math.max(1, days + 1);
                tvDayCount.setText(String.valueOf(activeDays));
            } else {
                tvDayCount.setText("1");
            }
        } else {
            tvGreeting.setText("Hello");
            tvDayCount.setText("1");
        }

        MaterialCardView cardCamera = findViewById(R.id.cardCamera);
        MaterialCardView cardMyFood = findViewById(R.id.cardMyFood);
        MaterialCardView cardAi = findViewById(R.id.cardAi);
        MaterialCardView cardProfile = findViewById(R.id.cardProfile);
        MaterialCardView cardLogOut = findViewById(R.id.cardLogOut);

        cardCamera.setOnClickListener(v -> startActivity(new Intent(MenuActivity.this, CameraActivity.class)));
        cardMyFood.setOnClickListener(v -> startActivity(new Intent(MenuActivity.this, MyFoodActivity.class)));
        cardAi.setOnClickListener(v -> startActivity(new Intent(MenuActivity.this, AiActivity.class)));
        cardProfile.setOnClickListener(v -> startActivity(new Intent(MenuActivity.this, ProfileActivity.class)));
        cardLogOut.setOnClickListener(v -> startActivity(new Intent(MenuActivity.this, LogOutActivity.class)));
    }
}
