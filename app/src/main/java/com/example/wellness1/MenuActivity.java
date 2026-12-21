package com.example.wellness1;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;
import java.util.List;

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

        // Schedule daily 8:00 AM motivation alarm & request notification permissions on Android 13+
        DailyMotivationReceiver.scheduleDaily8AmAlarm(this);
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }

        TextView tvGreeting = findViewById(R.id.tvGreeting);
        TextView tvDayCount = findViewById(R.id.tvDayCount);
        StreakGraphView streakGraphView = findViewById(R.id.streakGraphView);

        // Step counter views
        TextView tvStepCount = findViewById(R.id.tvStepCount);
        TextView tvStepGoal = findViewById(R.id.tvStepGoal);
        ProgressBar progressSteps = findViewById(R.id.progressSteps);
        MaterialButton btnAddSteps = findViewById(R.id.btnAddSteps);

        // Calorie target views
        TextView tvCalorieProgress = findViewById(R.id.tvCalorieProgress);
        TextView tvCalorieGoal = findViewById(R.id.tvCalorieGoal);
        ProgressBar progressCalorie = findViewById(R.id.progressCalorie);
        MaterialButton btnAddCalorie = findViewById(R.id.btnAddCalorie);

        // Macro food group views
        TextView tvCarbProgress = findViewById(R.id.tvCarbProgress);
        ProgressBar progressCarb = findViewById(R.id.progressCarb);
        MaterialButton btnAddCarb = findViewById(R.id.btnAddCarb);

        TextView tvFatProgress = findViewById(R.id.tvFatProgress);
        ProgressBar progressFat = findViewById(R.id.progressFat);
        MaterialButton btnAddFat = findViewById(R.id.btnAddFat);

        TextView tvProteinProgress = findViewById(R.id.tvProteinProgress);
        ProgressBar progressProtein = findViewById(R.id.progressProtein);
        MaterialButton btnAddProtein = findViewById(R.id.btnAddProtein);

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        String userId = currentUser != null ? currentUser.getUid() : "guest";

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
        } else {
            tvGreeting.setText("Hello");
        }

        // Streak calculation using SharedPreferences:
        // Save the start time when the user first uses the app, and count days continuously.
        SharedPreferences prefs = getSharedPreferences("WellnessPrefs", MODE_PRIVATE);
        long streakStartTime = prefs.getLong("streak_start_time", 0);

        if (streakStartTime == 0) {
            streakStartTime = System.currentTimeMillis();
            prefs.edit().putLong("streak_start_time", streakStartTime).apply();
        }

        long currentTime = System.currentTimeMillis();
        long diffMillis = currentTime - streakStartTime;
        long days = diffMillis / (1000L * 60L * 60L * 24L);
        long activeDays = Math.max(1, days + 1);

        tvDayCount.setText("Streak: " + activeDays + (activeDays == 1 ? " Day" : " Days"));
        if (streakGraphView != null) {
            streakGraphView.setDays(activeDays);
        }

        // Check daily reset (midnight 00:00) and sync with Firebase Realtime Database
        NutritionSyncManager.checkDailyResetAndSync(this, () -> {
            updateAllNutritionUI(userId);
        });

        btnAddSteps.setOnClickListener(v -> {
            SharedPreferences p = getSharedPreferences("WellnessPrefs", MODE_PRIVATE);
            int currentSteps = p.getInt("current_steps_" + userId, 0);
            currentSteps += 1000;
            p.edit().putInt("current_steps_" + userId, currentSteps).apply();
            updateStepUI(userId, tvStepCount, progressSteps, tvStepGoal);
        });

        btnAddCalorie.setOnClickListener(v -> {
            SharedPreferences p = getSharedPreferences("WellnessPrefs", MODE_PRIVATE);
            int consumed = p.getInt("calorie_consumed_" + userId, 0);
            consumed += 250;
            p.edit().putInt("calorie_consumed_" + userId, consumed).apply();
            updateCalorieUI(userId, tvCalorieProgress, progressCalorie, tvCalorieGoal);
            NutritionSyncManager.pushNutritionToFirebase(MenuActivity.this, userId);
            checkNutrientExceeded(userId, "calorie");
        });

        btnAddCarb.setOnClickListener(v -> {
            SharedPreferences p = getSharedPreferences("WellnessPrefs", MODE_PRIVATE);
            int consumed = p.getInt("carb_consumed_" + userId, 0);
            consumed += 25;
            int calorieConsumed = p.getInt("calorie_consumed_" + userId, 0) + 100;
            p.edit()
                    .putInt("carb_consumed_" + userId, consumed)
                    .putInt("calorie_consumed_" + userId, calorieConsumed)
                    .apply();
            updateMacroUI(userId, tvCarbProgress, progressCarb, tvFatProgress, progressFat, tvProteinProgress, progressProtein);
            updateCalorieUI(userId, tvCalorieProgress, progressCalorie, tvCalorieGoal);
            NutritionSyncManager.pushNutritionToFirebase(MenuActivity.this, userId);
            checkNutrientExceeded(userId, "carb");
        });

        btnAddFat.setOnClickListener(v -> {
            SharedPreferences p = getSharedPreferences("WellnessPrefs", MODE_PRIVATE);
            int consumed = p.getInt("fat_consumed_" + userId, 0);
            consumed += 10;
            int calorieConsumed = p.getInt("calorie_consumed_" + userId, 0) + 90;
            p.edit()
                    .putInt("fat_consumed_" + userId, consumed)
                    .putInt("calorie_consumed_" + userId, calorieConsumed)
                    .apply();
            updateMacroUI(userId, tvCarbProgress, progressCarb, tvFatProgress, progressFat, tvProteinProgress, progressProtein);
            updateCalorieUI(userId, tvCalorieProgress, progressCalorie, tvCalorieGoal);
            NutritionSyncManager.pushNutritionToFirebase(MenuActivity.this, userId);
            checkNutrientExceeded(userId, "fat");
        });

        btnAddProtein.setOnClickListener(v -> {
            SharedPreferences p = getSharedPreferences("WellnessPrefs", MODE_PRIVATE);
            int consumed = p.getInt("protein_consumed_" + userId, 0);
            consumed += 20;
            int calorieConsumed = p.getInt("calorie_consumed_" + userId, 0) + 80;
            p.edit()
                    .putInt("protein_consumed_" + userId, consumed)
                    .putInt("calorie_consumed_" + userId, calorieConsumed)
                    .apply();
            updateMacroUI(userId, tvCarbProgress, progressCarb, tvFatProgress, progressFat, tvProteinProgress, progressProtein);
            updateCalorieUI(userId, tvCalorieProgress, progressCalorie, tvCalorieGoal);
            NutritionSyncManager.pushNutritionToFirebase(MenuActivity.this, userId);
            checkNutrientExceeded(userId, "protein");
        });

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

        // Setup RecyclerView for Daily Wellness Insights
        RecyclerView recyclerViewWellness = findViewById(R.id.recyclerViewWellness);
        recyclerViewWellness.setLayoutManager(new LinearLayoutManager(this));
        List<WellnessItem> wellnessItems = new ArrayList<>();
        wellnessItems.add(new WellnessItem("💧", "Hydration Check", "Drink 8 glasses of water daily to maintain peak health."));
        wellnessItems.add(new WellnessItem("🥗", "Nutrition Log", "Track your meals and monitor calorie intake with AI assistance."));
        wellnessItems.add(new WellnessItem("🧘", "Mindfulness & Rest", "Take 10 minutes of deep breathing exercises to reduce stress."));
        wellnessItems.add(new WellnessItem("🏃", "Daily Activity", "Maintain your daily exercise streak for optimal cardiovascular health."));
        WellnessAdapter wellnessAdapter = new WellnessAdapter(wellnessItems);
        recyclerViewWellness.setAdapter(wellnessAdapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        String userId = currentUser != null ? currentUser.getUid() : "guest";

        // Recalculate totals from logged food items and update UI every time menu resumes
        NutritionSyncManager.recalculateAndSyncNutrition(this, userId);
        updateAllNutritionUI(userId);

        SharedPreferences prefs = getSharedPreferences("WellnessPrefs", MODE_PRIVATE);
        boolean checkGoals = prefs.getBoolean("check_goals_on_resume_" + userId, false);
        if (checkGoals) {
            prefs.edit().putBoolean("check_goals_on_resume_" + userId, false).apply();
            checkNutrientExceeded(userId, "all");
        }
    }

    private void checkNutrientExceeded(String userId, String nutrientType) {
        SharedPreferences prefs = getSharedPreferences("WellnessPrefs", MODE_PRIVATE);

        int calTarget = prefs.getInt("calorie_target_" + userId, 2100);
        int calConsumed = prefs.getInt("calorie_consumed_" + userId, 0);

        int carbTarget = prefs.getInt("carb_target_" + userId, 289);
        int carbConsumed = prefs.getInt("carb_consumed_" + userId, 0);

        int fatTarget = prefs.getInt("fat_target_" + userId, 64);
        int fatConsumed = prefs.getInt("fat_consumed_" + userId, 0);

        int proteinTarget = prefs.getInt("protein_target_" + userId, 118);
        int proteinConsumed = prefs.getInt("protein_consumed_" + userId, 0);

        if ("calorie".equals(nutrientType) || "all".equals(nutrientType)) {
            if (calConsumed > calTarget) {
                showGoalExceededDialog(
                        "חריגה מיעד הקלוריות!",
                        "עברת את יעד הקלוריות היומי שנקבע לך (" + calConsumed + " / " + calTarget + " kcal)! ⚠️\nשים לב לשמור על איזון תזונתי בריא! 💪😊",
                        "🔥"
                );
                return;
            }
        }

        if ("carb".equals(nutrientType) || "all".equals(nutrientType)) {
            if (carbConsumed > carbTarget) {
                showGoalExceededDialog(
                        "חריגה מיעד הפחמימות!",
                        "עברת את יעד הפחמימות היומי שנקבע לך (" + carbConsumed + " / " + carbTarget + "g)! 🍞\nשים לב לצריכת הפחמימות להמשך היום! ⚖️😊",
                        "🍞"
                );
                return;
            }
        }

        if ("fat".equals(nutrientType) || "all".equals(nutrientType)) {
            if (fatConsumed > fatTarget) {
                showGoalExceededDialog(
                        "חריגה מיעד השומנים!",
                        "עברת את יעד השומנים היומי שנקבע לך (" + fatConsumed + " / " + fatTarget + "g)! 🥑\nזכור לשמור על תזונה מאוזנת! 💪😊",
                        "🥑"
                );
                return;
            }
        }

        if ("protein".equals(nutrientType) || "all".equals(nutrientType)) {
            if (proteinConsumed > proteinTarget) {
                showGoalExceededDialog(
                        "חריגה מיעד החלבונים!",
                        "עברת את יעד החלבונים היומי שנקבע לך (" + proteinConsumed + " / " + proteinTarget + "g)! 🥩\nכל הכבוד על החלבון, אך שים לב ליעד היומי! 🎯😊",
                        "🥩"
                );
                return;
            }
        }

        if (!"calorie".equals(nutrientType) && calConsumed > calTarget) {
            showGoalExceededDialog(
                    "חריגה מיעד הקלוריות!",
                    "עברת את יעד הקלוריות היומי שנקבע לך (" + calConsumed + " / " + calTarget + " kcal)! ⚠️\nשים לב לשמור על איזון תזונתי בריא! 💪😊",
                    "🔥"
            );
        }
    }

    private void showGoalExceededDialog(String title, String message, String emoji) {
        if (isFinishing() || isDestroyed()) return;

        android.app.Dialog dialog = new android.app.Dialog(this);
        dialog.setContentView(R.layout.dialog_goal_exceeded);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
        }

        TextView tvEmoji = dialog.findViewById(R.id.tvDialogEmoji);
        TextView tvTitle = dialog.findViewById(R.id.tvDialogTitle);
        TextView tvMessage = dialog.findViewById(R.id.tvDialogMessage);
        TextView btnClose = dialog.findViewById(R.id.btnDialogClose);
        MaterialButton btnOk = dialog.findViewById(R.id.btnDialogOk);

        if (tvEmoji != null && emoji != null) tvEmoji.setText(emoji);
        if (tvTitle != null && title != null) tvTitle.setText(title);
        if (tvMessage != null && message != null) tvMessage.setText(message);

        android.view.View.OnClickListener dismissListener = v -> dialog.dismiss();
        if (btnClose != null) btnClose.setOnClickListener(dismissListener);
        if (btnOk != null) btnOk.setOnClickListener(dismissListener);

        dialog.show();
    }

    private void updateAllNutritionUI(String userId) {
        TextView tvStepCount = findViewById(R.id.tvStepCount);
        ProgressBar progressSteps = findViewById(R.id.progressSteps);
        TextView tvStepGoal = findViewById(R.id.tvStepGoal);
        updateStepUI(userId, tvStepCount, progressSteps, tvStepGoal);

        TextView tvCalorieProgress = findViewById(R.id.tvCalorieProgress);
        ProgressBar progressCalorie = findViewById(R.id.progressCalorie);
        TextView tvCalorieGoal = findViewById(R.id.tvCalorieGoal);
        updateCalorieUI(userId, tvCalorieProgress, progressCalorie, tvCalorieGoal);

        TextView tvCarbProgress = findViewById(R.id.tvCarbProgress);
        ProgressBar progressCarb = findViewById(R.id.progressCarb);
        TextView tvFatProgress = findViewById(R.id.tvFatProgress);
        ProgressBar progressFat = findViewById(R.id.progressFat);
        TextView tvProteinProgress = findViewById(R.id.tvProteinProgress);
        ProgressBar progressProtein = findViewById(R.id.progressProtein);
        updateMacroUI(userId, tvCarbProgress, progressCarb, tvFatProgress, progressFat, tvProteinProgress, progressProtein);
    }

    private void updateStepUI(String userId, TextView tvStepCount, ProgressBar progressSteps, TextView tvStepGoal) {
        SharedPreferences prefs = getSharedPreferences("WellnessPrefs", MODE_PRIVATE);
        int goal = prefs.getInt("step_goal_" + userId, 10000);
        int steps = prefs.getInt("current_steps_" + userId, 0);

        progressSteps.setMax(goal);
        progressSteps.setProgress(steps);
        tvStepCount.setText(steps + " / " + goal);
        tvStepGoal.setText("Goal: " + goal + " steps");
    }

    private void updateCalorieUI(String userId, TextView tvCalorieProgress, ProgressBar progressCalorie, TextView tvCalorieGoal) {
        SharedPreferences prefs = getSharedPreferences("WellnessPrefs", MODE_PRIVATE);
        int calorieTarget = prefs.getInt("calorie_target_" + userId, 2100);
        int calorieConsumed = prefs.getInt("calorie_consumed_" + userId, 0);

        progressCalorie.setMax(calorieTarget);
        progressCalorie.setProgress(calorieConsumed);
        tvCalorieProgress.setText(calorieConsumed + " / " + calorieTarget + " kcal");
        tvCalorieGoal.setText("Goal: " + calorieTarget + " kcal");
    }

    private void updateMacroUI(String userId, TextView tvCarb, ProgressBar barCarb,
                               TextView tvFat, ProgressBar barFat,
                               TextView tvProtein, ProgressBar barProtein) {
        SharedPreferences prefs = getSharedPreferences("WellnessPrefs", MODE_PRIVATE);

        int carbTarget = prefs.getInt("carb_target_" + userId, 289);
        int carbConsumed = prefs.getInt("carb_consumed_" + userId, 0);
        barCarb.setMax(carbTarget);
        barCarb.setProgress(carbConsumed);
        tvCarb.setText(carbConsumed + " / " + carbTarget + "g");

        int fatTarget = prefs.getInt("fat_target_" + userId, 64);
        int fatConsumed = prefs.getInt("fat_consumed_" + userId, 0);
        barFat.setMax(fatTarget);
        barFat.setProgress(fatConsumed);
        tvFat.setText(fatConsumed + " / " + fatTarget + "g");

        int proteinTarget = prefs.getInt("protein_target_" + userId, 118);
        int proteinConsumed = prefs.getInt("protein_consumed_" + userId, 0);
        barProtein.setMax(proteinTarget);
        barProtein.setProgress(proteinConsumed);
        tvProtein.setText(proteinConsumed + " / " + proteinTarget + "g");
    }
}
