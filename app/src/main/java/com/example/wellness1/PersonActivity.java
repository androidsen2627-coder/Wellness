package com.example.wellness1;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class PersonActivity extends AppCompatActivity {

    private EditText etName, etLastName, etWeight, etHeight, etAge, etStepGoal;
    private RadioGroup rgGender;
    private RadioButton rbMale, rbFemale;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_person);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etName = findViewById(R.id.etPersonName);
        etLastName = findViewById(R.id.etPersonLastName);
        rgGender = findViewById(R.id.rgPersonGender);
        rbMale = findViewById(R.id.rbMale);
        rbFemale = findViewById(R.id.rbFemale);
        etWeight = findViewById(R.id.etPersonWeight);
        etHeight = findViewById(R.id.etPersonHeight);
        etAge = findViewById(R.id.etPersonAge);
        etStepGoal = findViewById(R.id.etPersonStepGoal);
        Button btnSubmitPerson = findViewById(R.id.btnSubmitPerson);
        Button btnBackToAuth = findViewById(R.id.btnBackToAuth);

        btnBackToAuth.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(PersonActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        // Pre-fill details if already saved or available from Firebase User
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        String userId = currentUser != null ? currentUser.getUid() : "guest";
        SharedPreferences prefs = getSharedPreferences("WellnessPrefs", MODE_PRIVATE);

        if (currentUser != null && currentUser.getDisplayName() != null) {
            etName.setText(currentUser.getDisplayName());
        } else {
            String savedName = prefs.getString("name_" + userId, "");
            if (!savedName.isEmpty()) etName.setText(savedName);
        }

        String savedLastName = prefs.getString("last_name_" + userId, "");
        if (!savedLastName.isEmpty()) etLastName.setText(savedLastName);

        String savedGender = prefs.getString("gender_" + userId, "");
        if ("Male".equalsIgnoreCase(savedGender)) {
            rbMale.setChecked(true);
        } else if ("Female".equalsIgnoreCase(savedGender)) {
            rbFemale.setChecked(true);
        }

        String savedWeight = prefs.getString("weight_" + userId, "");
        if (!savedWeight.isEmpty()) etWeight.setText(savedWeight);

        String savedHeight = prefs.getString("height_" + userId, "");
        if (!savedHeight.isEmpty()) etHeight.setText(savedHeight);

        String savedAge = prefs.getString("age_" + userId, "");
        if (!savedAge.isEmpty()) etAge.setText(savedAge);

        int savedGoal = prefs.getInt("step_goal_" + userId, 10000);
        etStepGoal.setText(String.valueOf(savedGoal));

        btnSubmitPerson.setOnClickListener(v -> savePersonAndContinue());
    }

    private void savePersonAndContinue() {
        String name = etName.getText().toString().trim();
        String lastName = etLastName.getText().toString().trim();
        int selectedGenderId = rgGender.getCheckedRadioButtonId();
        String weight = etWeight.getText().toString().trim();
        String height = etHeight.getText().toString().trim();
        String age = etAge.getText().toString().trim();
        String stepGoalStr = etStepGoal.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            etName.setError("Name is required");
            etName.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(lastName)) {
            etLastName.setError("Last name is required");
            etLastName.requestFocus();
            return;
        }
        if (selectedGenderId == -1) {
            Toast.makeText(this, "Please select Male or Female", Toast.LENGTH_SHORT).show();
            return;
        }
        String gender = selectedGenderId == R.id.rbMale ? "Male" : "Female";

        if (TextUtils.isEmpty(weight)) {
            etWeight.setError("Weight is required");
            etWeight.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(height)) {
            etHeight.setError("Height is required");
            etHeight.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(age)) {
            etAge.setError("Age is required");
            etAge.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(stepGoalStr)) {
            etStepGoal.setError("Step goal is required");
            etStepGoal.requestFocus();
            return;
        }

        int stepGoal;
        try {
            stepGoal = Integer.parseInt(stepGoalStr);
            if (stepGoal <= 0) stepGoal = 10000;
        } catch (NumberFormatException e) {
            stepGoal = 10000;
        }

        int ageNum = 18;
        try {
            ageNum = Integer.parseInt(age);
            if (ageNum <= 0) ageNum = 18;
        } catch (NumberFormatException ignored) {}

        boolean isFemale = "Female".equalsIgnoreCase(gender);

        // 1. Calculate population reference midpoint calories based on age & gender
        int midpointCalories;
        if (ageNum < 14) {
            midpointCalories = isFemale ? 1800 : 2000;
        } else if (ageNum <= 18) {
            midpointCalories = isFemale ? 2100 : 2500;
        } else if (ageNum <= 50) {
            midpointCalories = isFemale ? 2000 : 2500;
        } else {
            midpointCalories = isFemale ? 1800 : 2200;
        }

        // 2. Calculate macronutrients in grams from midpoint calories using standard percentages:
        // - Carbohydrates: 55% of total calories (4 kcal/g)
        // - Fats: 27.5% of total calories (9 kcal/g)
        // - Proteins: 22.5% of total calories (4 kcal/g)
        int carbTarget = (int) Math.round((midpointCalories * 0.55) / 4.0);
        int fatTarget = (int) Math.round((midpointCalories * 0.275) / 9.0);
        int proteinTarget = (int) Math.round((midpointCalories * 0.225) / 4.0);

        // 3. Calculate total macronutrients in grams (Carbs + Fats + Proteins)
        int totalMacroTarget = carbTarget + fatTarget + proteinTarget;

        Person person = new Person(name, lastName, gender, weight, height, age, stepGoal);

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        String userId = currentUser != null ? currentUser.getUid() : "guest";

        if (currentUser != null) {
            // Update name in Firebase Authentication profile
            UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                    .setDisplayName(name)
                    .build();
            currentUser.updateProfile(profileUpdates);

            // Save user details and population-based nutrition targets in Firebase Realtime Database under UID
            DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("users").child(userId);
            userRef.child("name").setValue(name);
            userRef.child("lastName").setValue(lastName);
            userRef.child("gender").setValue(gender);
            userRef.child("weight").setValue(weight);
            userRef.child("height").setValue(height);
            userRef.child("age").setValue(age);
            userRef.child("stepGoal").setValue(stepGoal);
            userRef.child("midpointCalories").setValue(midpointCalories);
            userRef.child("carbTarget").setValue(carbTarget);
            userRef.child("fatTarget").setValue(fatTarget);
            userRef.child("proteinTarget").setValue(proteinTarget);
            userRef.child("totalMacroTarget").setValue(totalMacroTarget);
        }

        SharedPreferences prefs = getSharedPreferences("WellnessPrefs", MODE_PRIVATE);
        prefs.edit()
                .putString("name_" + userId, person.getName())
                .putString("last_name_" + userId, person.getLastName())
                .putString("gender_" + userId, person.getGender())
                .putString("weight_" + userId, person.getWeight())
                .putString("height_" + userId, person.getHeight())
                .putString("age_" + userId, person.getAge())
                .putInt("step_goal_" + userId, person.getStepGoal())
                .putInt("calorie_target_" + userId, midpointCalories)
                .putInt("carb_target_" + userId, carbTarget)
                .putInt("fat_target_" + userId, fatTarget)
                .putInt("protein_target_" + userId, proteinTarget)
                .putInt("total_macro_target_" + userId, totalMacroTarget)
                .putBoolean("person_details_saved_" + userId, true)
                .apply();

        Toast.makeText(this, "Personal details & customized food goals calculated!", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(PersonActivity.this, MenuActivity.class));
        finish();
    }
}
