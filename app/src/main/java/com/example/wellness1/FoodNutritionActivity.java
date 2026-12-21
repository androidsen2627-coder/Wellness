package com.example.wellness1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class FoodNutritionActivity extends AppCompatActivity {

    public static final String EXTRA_EDIT_MODE = "edit_mode";
    public static final String EXTRA_FOOD_ID = "food_id";
    public static final String EXTRA_FOOD_NAME = "food_name";
    public static final String EXTRA_FOOD_CATEGORY = "food_category";
    public static final String EXTRA_FOOD_CALORIES = "food_calories";
    public static final String EXTRA_FOOD_CARBS = "food_carbs";
    public static final String EXTRA_FOOD_FATS = "food_fats";
    public static final String EXTRA_FOOD_PROTEINS = "food_proteins";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_food_nutrition);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        String cameraMode = getIntent().getStringExtra(CameraActivity.EXTRA_CAMERA_MODE);
        boolean isLabel = (cameraMode != null && cameraMode.equals(CameraActivity.MODE_PRODUCT_LABEL));

        String defaultFoodName = isLabel ? "Scanned Product Label" : "Analyzed Meal Dish";
        int calories = isLabel ? 280 : 450;
        int carbs = isLabel ? 32 : 45;
        int fats = isLabel ? 9 : 18;
        int proteins = isLabel ? 12 : 25;

        boolean isEditMode = getIntent().getBooleanExtra(EXTRA_EDIT_MODE, false);
        String editFoodId = getIntent().getStringExtra(EXTRA_FOOD_ID);
        String editFoodName = getIntent().getStringExtra(EXTRA_FOOD_NAME);
        String editCategory = getIntent().getStringExtra(EXTRA_FOOD_CATEGORY);
        int editCalories = getIntent().getIntExtra(EXTRA_FOOD_CALORIES, calories);
        int editCarbs = getIntent().getIntExtra(EXTRA_FOOD_CARBS, carbs);
        int editFats = getIntent().getIntExtra(EXTRA_FOOD_FATS, fats);
        int editProteins = getIntent().getIntExtra(EXTRA_FOOD_PROTEINS, proteins);

        TextInputEditText etFoodName = findViewById(R.id.etFoodName);
        TextView tvCaloriesValue = findViewById(R.id.tvCaloriesValue);
        TextView tvCarbsValue = findViewById(R.id.tvCarbsValue);
        TextView tvFatsValue = findViewById(R.id.tvFatsValue);
        TextView tvProteinsValue = findViewById(R.id.tvProteinsValue);
        RadioGroup radioGroupCategory = findViewById(R.id.radioGroupCategory);
        Button btnAddFood = findViewById(R.id.btnAddFood);
        Button btnBack = findViewById(R.id.btnBack);

        if (isEditMode) {
            defaultFoodName = editFoodName != null ? editFoodName : defaultFoodName;
            calories = editCalories;
            carbs = editCarbs;
            fats = editFats;
            proteins = editProteins;
            btnAddFood.setText("עדכן מאכל");

            if (editCategory != null) {
                switch (editCategory) {
                    case "ארוחת בוקר":
                        radioGroupCategory.check(R.id.rbBreakfast);
                        break;
                    case "ארוחת צהריים":
                        radioGroupCategory.check(R.id.rbLunch);
                        break;
                    case "ארוחת ערב":
                        radioGroupCategory.check(R.id.rbDinner);
                        break;
                    case "ארוחת ביניים":
                        radioGroupCategory.check(R.id.rbSnack);
                        break;
                }
            }
        }

        etFoodName.setText(defaultFoodName);
        tvCaloriesValue.setText(calories + " kcal");
        tvCarbsValue.setText(carbs + "g");
        tvFatsValue.setText(fats + "g");
        tvProteinsValue.setText(proteins + "g");

        btnBack.setOnClickListener(v -> finish());

        final String finalDefaultName = defaultFoodName;
        final int finalCalories = calories;
        final int finalCarbs = carbs;
        final int finalFats = fats;
        final int finalProteins = proteins;

        btnAddFood.setOnClickListener(v -> {
            int selectedId = radioGroupCategory.getCheckedRadioButtonId();
            if (selectedId == -1) {
                Toast.makeText(FoodNutritionActivity.this, "אנא בחר קטגוריית ארוחה (חובה)", Toast.LENGTH_SHORT).show();
                return;
            }

            RadioButton selectedRadioButton = findViewById(selectedId);
            String category = selectedRadioButton.getText().toString();

            String name = etFoodName.getText() != null ? etFoodName.getText().toString().trim() : "";
            if (name.isEmpty()) {
                name = finalDefaultName;
            }

            FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
            String userId = currentUser != null ? currentUser.getUid() : "guest";

            if (isEditMode) {
                FoodItem updatedItem = new FoodItem(
                        editFoodId,
                        name,
                        category,
                        finalCalories,
                        finalCarbs,
                        finalFats,
                        finalProteins,
                        System.currentTimeMillis()
                );
                FoodLogManager.updateFoodItem(FoodNutritionActivity.this, userId, updatedItem);
                Toast.makeText(FoodNutritionActivity.this, "המאכל עודכן בהצלחה!", Toast.LENGTH_SHORT).show();
            } else {
                FoodItem foodItem = new FoodItem(
                        String.valueOf(System.currentTimeMillis()),
                        name,
                        category,
                        finalCalories,
                        finalCarbs,
                        finalFats,
                        finalProteins,
                        System.currentTimeMillis()
                );
                FoodLogManager.addFoodItem(FoodNutritionActivity.this, userId, foodItem);
                Toast.makeText(FoodNutritionActivity.this, "המאכל נוסף בהצלחה!", Toast.LENGTH_SHORT).show();
            }

            // Flag goal check for MenuActivity resume
            getSharedPreferences("WellnessPrefs", MODE_PRIVATE)
                    .edit()
                    .putBoolean("check_goals_on_resume_" + userId, true)
                    .apply();

            // Recalculate and update all nutrition meters in MenuActivity & sync with Firebase
            NutritionSyncManager.recalculateAndSyncNutrition(FoodNutritionActivity.this, userId);

            // Navigate to MyFoodActivity
            Intent intent = new Intent(FoodNutritionActivity.this, MyFoodActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }
}
