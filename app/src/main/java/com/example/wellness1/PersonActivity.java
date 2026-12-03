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

        double weightNum = 70.0;
        double heightNum = 175.0;
        int ageNum = 25;
        try {
            weightNum = Double.parseDouble(weight);
            if (weightNum <= 0) weightNum = 70.0;
        } catch (NumberFormatException ignored) {}

        try {
            heightNum = Double.parseDouble(height);
            if (heightNum <= 0) heightNum = 175.0;
        } catch (NumberFormatException ignored) {}

        try {
            ageNum = Integer.parseInt(age);
            if (ageNum <= 0) ageNum = 25;
        } catch (NumberFormatException ignored) {}

        // Dynamically calculate food group targets tailored to the user's details (Weight, Height, Age, Gender, Step Goal)
        double genderAdjustment = "Female".equalsIgnoreCase(gender) ? -161.0 : 5.0;
        double bmr = (10.0 * weightNum) + (6.25 * heightNum) - (5.0 * ageNum) + genderAdjustment;
        double activityMultiplier = 1.2;
        if (stepGoal >= 10000) {
            activityMultiplier = 1.55;
        } else if (stepGoal >= 5000) {
            activityMultiplier = 1.375;
        }
        double tdee = bmr * activityMultiplier;

        int proteinTarget = (int) (weightNum * 2.0); // 2g protein per kg of body weight
        int fatCalories = (int) (tdee * 0.25);       // 25% of calories from healthy fats
        int fatTarget = fatCalories / 9;

        int proteinCalories = proteinTarget * 4;
        int remainingCaloriesForCarbs = (int) tdee - (proteinCalories + fatCalories);
        int carbTarget = Math.max(100, remainingCaloriesForCarbs / 4);

        Person person = new Person(name, lastName, gender, weight, height, age, stepGoal);

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        String userId = currentUser != null ? currentUser.getUid() : "guest";

        SharedPreferences prefs = getSharedPreferences("WellnessPrefs", MODE_PRIVATE);
        prefs.edit()
                .putString("name_" + userId, person.getName())
                .putString("last_name_" + userId, person.getLastName())
                .putString("gender_" + userId, person.getGender())
                .putString("weight_" + userId, person.getWeight())
                .putString("height_" + userId, person.getHeight())
                .putString("age_" + userId, person.getAge())
                .putInt("step_goal_" + userId, person.getStepGoal())
                .putInt("carb_target_" + userId, carbTarget)
                .putInt("fat_target_" + userId, fatTarget)
                .putInt("protein_target_" + userId, proteinTarget)
                .putBoolean("person_details_saved_" + userId, true)
                .apply();

        Toast.makeText(this, "Personal details & customized food goals calculated!", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(PersonActivity.this, MenuActivity.class));
        finish();
    }
}
