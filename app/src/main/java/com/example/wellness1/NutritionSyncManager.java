package com.example.wellness1;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class NutritionSyncManager {

    private static final String PREF_NAME = "WellnessPrefs";

    public static void recalculateAndSyncNutrition(Context context, String userId) {
        List<FoodItem> items = FoodLogManager.getFoodItems(context, userId);
        int totalCalories = 0;
        int totalCarbs = 0;
        int totalFats = 0;
        int totalProteins = 0;

        for (FoodItem item : items) {
            totalCalories += item.getCalories();
            totalCarbs += item.getCarbs();
            totalFats += item.getFats();
            totalProteins += item.getProteins();
        }

        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit()
                .putInt("calorie_consumed_" + userId, totalCalories)
                .putInt("carb_consumed_" + userId, totalCarbs)
                .putInt("fat_consumed_" + userId, totalFats)
                .putInt("protein_consumed_" + userId, totalProteins)
                .apply();

        pushNutritionToFirebase(context, userId);
    }

    public static void checkDailyResetAndSync(Context context, Runnable onSynced) {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        String userId = currentUser != null ? currentUser.getUid() : "guest";

        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String todayDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        String lastDate = prefs.getString("last_log_date_" + userId, "");

        if (!todayDate.equals(lastDate)) {
            // New day detected at midnight (00:00 rollover)! Reset daily consumed nutrition and food list
            prefs.edit()
                    .putString("last_log_date_" + userId, todayDate)
                    .putInt("calorie_consumed_" + userId, 0)
                    .putInt("carb_consumed_" + userId, 0)
                    .putInt("fat_consumed_" + userId, 0)
                    .putInt("protein_consumed_" + userId, 0)
                    .apply();

            // Clear local food log
            FoodLogManager.saveFoodItems(context, userId, new ArrayList<>());

            // Reset in Firebase Realtime Database
            if (currentUser != null) {
                DatabaseReference nutritionRef = FirebaseDatabase.getInstance().getReference("users").child(userId).child("daily_nutrition");
                nutritionRef.child("date").setValue(todayDate);
                nutritionRef.child("calorie_consumed").setValue(0);
                nutritionRef.child("carb_consumed").setValue(0);
                nutritionRef.child("fat_consumed").setValue(0);
                nutritionRef.child("protein_consumed").setValue(0);
                nutritionRef.child("food_list").setValue(new ArrayList<>());
            }
        }

        // Sync from Firebase if connected
        if (currentUser != null) {
            DatabaseReference nutritionRef = FirebaseDatabase.getInstance().getReference("users").child(userId).child("daily_nutrition");
            nutritionRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        String fbDate = snapshot.child("date").getValue(String.class);
                        if (fbDate != null && fbDate.equals(todayDate)) {
                            Integer cal = snapshot.child("calorie_consumed").getValue(Integer.class);
                            Integer carb = snapshot.child("carb_consumed").getValue(Integer.class);
                            Integer fat = snapshot.child("fat_consumed").getValue(Integer.class);
                            Integer protein = snapshot.child("protein_consumed").getValue(Integer.class);

                            if (cal != null) prefs.edit().putInt("calorie_consumed_" + userId, cal).apply();
                            if (carb != null) prefs.edit().putInt("carb_consumed_" + userId, carb).apply();
                            if (fat != null) prefs.edit().putInt("fat_consumed_" + userId, fat).apply();
                            if (protein != null) prefs.edit().putInt("protein_consumed_" + userId, protein).apply();
                        }
                    } else {
                        // Push initial local state to Firebase
                        pushNutritionToFirebase(context, userId);
                    }
                    if (onSynced != null) {
                        onSynced.run();
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    if (onSynced != null) {
                        onSynced.run();
                    }
                }
            });
        } else {
            if (onSynced != null) {
                onSynced.run();
            }
        }
    }

    public static void pushNutritionToFirebase(Context context, String userId) {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) return;

        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String todayDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        int cal = prefs.getInt("calorie_consumed_" + userId, 0);
        int carb = prefs.getInt("carb_consumed_" + userId, 0);
        int fat = prefs.getInt("fat_consumed_" + userId, 0);
        int protein = prefs.getInt("protein_consumed_" + userId, 0);
        List<FoodItem> foodList = FoodLogManager.getFoodItems(context, userId);

        DatabaseReference nutritionRef = FirebaseDatabase.getInstance().getReference("users").child(userId).child("daily_nutrition");
        nutritionRef.child("date").setValue(todayDate);
        nutritionRef.child("calorie_consumed").setValue(cal);
        nutritionRef.child("carb_consumed").setValue(carb);
        nutritionRef.child("fat_consumed").setValue(fat);
        nutritionRef.child("protein_consumed").setValue(protein);

        List<Map<String, Object>> listMap = new ArrayList<>();
        for (FoodItem item : foodList) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", item.getId());
            map.put("name", item.getName());
            map.put("category", item.getCategory());
            map.put("calories", item.getCalories());
            map.put("carbs", item.getCarbs());
            map.put("fats", item.getFats());
            map.put("proteins", item.getProteins());
            map.put("timestamp", item.getTimestamp());
            listMap.add(map);
        }
        nutritionRef.child("food_list").setValue(listMap);
    }
}
