package com.example.wellness1;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.List;

public class MyFoodActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_my_food);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Button btnBackToMenu = findViewById(R.id.btnBackToMenu);
        btnBackToMenu.setOnClickListener(v -> finish());

        LinearLayout containerFoodList = findViewById(R.id.containerFoodList);
        TextView tvEmptyFood = findViewById(R.id.tvEmptyFood);

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        String userId = currentUser != null ? currentUser.getUid() : "guest";

        // Ensure nutrition meters are fully synchronized with logged foods
        NutritionSyncManager.recalculateAndSyncNutrition(this, userId);

        List<FoodItem> foodItems = FoodLogManager.getFoodItems(this, userId);

        if (foodItems.isEmpty()) {
            tvEmptyFood.setVisibility(View.VISIBLE);
        } else {
            tvEmptyFood.setVisibility(View.GONE);
            LayoutInflater inflater = LayoutInflater.from(this);
            for (FoodItem item : foodItems) {
                View itemView = inflater.inflate(R.layout.item_logged_food, containerFoodList, false);

                TextView tvName = itemView.findViewById(R.id.tvFoodItemName);
                TextView tvCategory = itemView.findViewById(R.id.tvFoodItemCategory);
                TextView tvNutrients = itemView.findViewById(R.id.tvFoodItemNutrients);
                ImageButton btnEditFood = itemView.findViewById(R.id.btnEditFood);
                ImageButton btnDeleteFood = itemView.findViewById(R.id.btnDeleteFood);

                tvName.setText(item.getName());
                tvCategory.setText("קטגוריה: " + item.getCategory());
                String nutrientsText = String.format("קלוריות: %d kcal | פחמימות: %dg | שומנים: %dg | חלבונים: %dg",
                        item.getCalories(), item.getCarbs(), item.getFats(), item.getProteins());
                tvNutrients.setText(nutrientsText);

                btnDeleteFood.setOnClickListener(v -> {
                    FoodLogManager.removeFoodItem(MyFoodActivity.this, userId, item.getId());
                    NutritionSyncManager.recalculateAndSyncNutrition(MyFoodActivity.this, userId);
                    Toast.makeText(MyFoodActivity.this, "המאכל הוסר בהצלחה", Toast.LENGTH_SHORT).show();
                    recreate();
                });

                btnEditFood.setOnClickListener(v -> {
                    Intent intent = new Intent(MyFoodActivity.this, FoodNutritionActivity.class);
                    intent.putExtra(FoodNutritionActivity.EXTRA_EDIT_MODE, true);
                    intent.putExtra(FoodNutritionActivity.EXTRA_FOOD_ID, item.getId());
                    intent.putExtra(FoodNutritionActivity.EXTRA_FOOD_NAME, item.getName());
                    intent.putExtra(FoodNutritionActivity.EXTRA_FOOD_CATEGORY, item.getCategory());
                    intent.putExtra(FoodNutritionActivity.EXTRA_FOOD_CALORIES, item.getCalories());
                    intent.putExtra(FoodNutritionActivity.EXTRA_FOOD_CARBS, item.getCarbs());
                    intent.putExtra(FoodNutritionActivity.EXTRA_FOOD_FATS, item.getFats());
                    intent.putExtra(FoodNutritionActivity.EXTRA_FOOD_PROTEINS, item.getProteins());
                    startActivity(intent);
                });

                containerFoodList.addView(itemView);
            }
        }
    }
}
