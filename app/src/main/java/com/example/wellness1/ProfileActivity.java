package com.example.wellness1;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class ProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        TextView tvProfileName = findViewById(R.id.tvProfileName);
        TextView tvProfileEmail = findViewById(R.id.tvProfileEmail);
        TextView tvProfileLastName = findViewById(R.id.tvProfileLastName);
        TextView tvProfileGender = findViewById(R.id.tvProfileGender);
        TextView tvProfileWeight = findViewById(R.id.tvProfileWeight);
        TextView tvProfileHeight = findViewById(R.id.tvProfileHeight);
        TextView tvProfileAge = findViewById(R.id.tvProfileAge);
        TextView tvProfileSteps = findViewById(R.id.tvProfileSteps);
        TextView tvProfileGoal = findViewById(R.id.tvProfileGoal);
        Button btnBackToMenu = findViewById(R.id.btnBackToMenu);

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        String userId = currentUser != null ? currentUser.getUid() : "guest";

        if (currentUser != null) {
            tvProfileEmail.setText(currentUser.getEmail() != null ? currentUser.getEmail() : "No email");
        } else {
            tvProfileEmail.setText("Not logged in");
        }

        // Retrieve recorded person details and step counter data using Person class
        SharedPreferences prefs = getSharedPreferences("WellnessPrefs", MODE_PRIVATE);
        String defaultName = currentUser != null && currentUser.getDisplayName() != null ? currentUser.getDisplayName() : "User";
        String name = prefs.getString("name_" + userId, defaultName);
        String lastName = prefs.getString("last_name_" + userId, "Not set");
        String gender = prefs.getString("gender_" + userId, "Not set");
        String weight = prefs.getString("weight_" + userId, "Not set");
        String height = prefs.getString("height_" + userId, "Not set");
        String age = prefs.getString("age_" + userId, "Not set");
        int steps = prefs.getInt("current_steps_" + userId, 0);
        int goal = prefs.getInt("step_goal_" + userId, 10000);

        Person person = new Person(name, lastName, gender, weight, height, age, goal);

        tvProfileName.setText(person.getName());
        tvProfileLastName.setText(person.getLastName());
        tvProfileGender.setText(person.getGender());
        tvProfileWeight.setText(person.getWeight().equals("Not set") ? "Not set" : person.getWeight() + " kg");
        tvProfileHeight.setText(person.getHeight().equals("Not set") ? "Not set" : person.getHeight() + " cm");
        tvProfileAge.setText(person.getAge().equals("Not set") ? "Not set" : person.getAge() + " years");
        tvProfileSteps.setText(steps + " steps");
        tvProfileGoal.setText(person.getStepGoal() + " steps");

        btnBackToMenu.setOnClickListener(v -> finish());
    }
}
