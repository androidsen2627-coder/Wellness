package com.example.wellness1;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mAuth = FirebaseAuth.getInstance();

        // If user is already logged in, check if profile details exist
        FirebaseUser currentUser = mAuth.getCurrentUser();
        SharedPreferences prefs = getSharedPreferences("WellnessPrefs", Context.MODE_PRIVATE);

        if (currentUser == null && prefs.getBoolean("first_user_saved", false)) {
            String firstEmail = prefs.getString("first_user_email", "");
            String firstPassword = prefs.getString("first_user_password", "");
            if (!firstEmail.isEmpty() && !firstPassword.isEmpty()) {
                mAuth.signInWithEmailAndPassword(firstEmail, firstPassword)
                        .addOnCompleteListener(task -> {
                            FirebaseUser user = mAuth.getCurrentUser();
                            String userId = user != null ? user.getUid() : prefs.getString("first_user_uid", "");
                            boolean detailsSaved = prefs.getBoolean("person_details_saved_" + userId, false)
                                    || prefs.contains("gender_" + userId);

                            Intent intent;
                            if (detailsSaved) {
                                intent = new Intent(MainActivity.this, MenuActivity.class);
                            } else {
                                intent = new Intent(MainActivity.this, PersonActivity.class);
                            }
                            startActivity(intent);
                            finish();
                        });
                return;
            } else {
                Intent intent = new Intent(MainActivity.this, MenuActivity.class);
                startActivity(intent);
                finish();
                return;
            }
        }

        if (currentUser != null) {
            String userId = currentUser.getUid();
            boolean detailsSaved = prefs.getBoolean("person_details_saved_" + userId, false)
                    || prefs.contains("gender_" + userId);

            Intent intent;
            if (detailsSaved) {
                intent = new Intent(MainActivity.this, MenuActivity.class);
            } else {
                intent = new Intent(MainActivity.this, PersonActivity.class);
            }
            startActivity(intent);
            finish();
            return;
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        TabLayout tabLayout = findViewById(R.id.tabLayout);
        ViewPager2 viewPager = findViewById(R.id.viewPager);

        AuthPagerAdapter adapter = new AuthPagerAdapter(this);
        viewPager.setAdapter(adapter);

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            if (position == 0) {
                tab.setText("Login");
            } else {
                tab.setText("Register");
            }
        }).attach();
    }
}