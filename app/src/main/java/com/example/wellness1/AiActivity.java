package com.example.wellness1;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;
import java.util.concurrent.Executors;

public class AiActivity extends AppCompatActivity {

    // Replace with your Google Gemini API key
    private static final String GEMINI_API_KEY = "YOUR_GEMINI_API_KEY";

    private EditText etQuestion;
    private LinearLayout llChatContainer;
    private ScrollView svChat;

    private interface GeminiCallback {
        void onSuccess(String responseText);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_ai);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etQuestion = findViewById(R.id.etQuestion);
        llChatContainer = findViewById(R.id.llChatContainer);
        svChat = findViewById(R.id.svChat);

        Button btnSend = findViewById(R.id.btnSend);
        Button btnBackToMenu = findViewById(R.id.btnBackToMenu);

        TextView chipWater = findViewById(R.id.chipWater);
        TextView chipProtein = findViewById(R.id.chipProtein);
        TextView chipWeight = findViewById(R.id.chipWeight);
        TextView chipSteps = findViewById(R.id.chipSteps);
        TextView chipSleep = findViewById(R.id.chipSleep);

        btnBackToMenu.setOnClickListener(v -> finish());
        btnSend.setOnClickListener(v -> sendMessage());

        // Quick Suggestion Chips listeners
        chipWater.setOnClickListener(v -> sendQuickQuestion("How much water should I drink?"));
        chipProtein.setOnClickListener(v -> sendQuickQuestion("What are healthy protein food recommendations?"));
        chipWeight.setOnClickListener(v -> sendQuickQuestion("What healthy foods should I eat to manage weight?"));
        chipSteps.setOnClickListener(v -> sendQuickQuestion("How many steps have I walked today?"));
        chipSleep.setOnClickListener(v -> sendQuickQuestion("Why is sleep important for my recovery?"));
    }

    private void sendQuickQuestion(String questionText) {
        etQuestion.setText(questionText);
        sendMessage();
    }

    private void sendMessage() {
        String question = etQuestion.getText().toString().trim();

        if (TextUtils.isEmpty(question)) {
            Toast.makeText(this, "Please type a question", Toast.LENGTH_SHORT).show();
            return;
        }

        // Add User Message bubble (Right-aligned, plain text)
        addUserMessage(question);

        // Clear input field
        etQuestion.setText("");

        // Add temporary loading AI bubble
        TextView loadingBubble = addLoadingAiMessage();

        // Scroll chat to the bottom
        svChat.post(() -> svChat.fullScroll(ScrollView.FOCUS_DOWN));

        // Construct context prompt incorporating user profile data
        String fullPrompt = buildContextPrompt(question);

        // Call Gemini API (or fallback responder if offline/no key)
        fetchGeminiResponse(fullPrompt, question, responseText -> {
            loadingBubble.setText(responseText);
            svChat.post(() -> svChat.fullScroll(ScrollView.FOCUS_DOWN));
        });
    }

    private String buildContextPrompt(String userQuestion) {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        String userId = currentUser != null ? currentUser.getUid() : "guest";

        SharedPreferences prefs = getSharedPreferences("WellnessPrefs", MODE_PRIVATE);
        String defaultName = currentUser != null && currentUser.getDisplayName() != null ? currentUser.getDisplayName() : "Friend";
        String name = prefs.getString("name_" + userId, defaultName);
        String gender = prefs.getString("gender_" + userId, "Not set");
        String weightStr = prefs.getString("weight_" + userId, "70");
        String heightStr = prefs.getString("height_" + userId, "175");
        String ageStr = prefs.getString("age_" + userId, "25");

        int stepGoal = prefs.getInt("step_goal_" + userId, 10000);
        int currentSteps = prefs.getInt("current_steps_" + userId, 0);
        int proteinTarget = prefs.getInt("protein_target_" + userId, 140);
        int carbTarget = prefs.getInt("carb_target_" + userId, 250);
        int fatTarget = prefs.getInt("fat_target_" + userId, 70);

        return "You are Wellness AI Advisor, a health assistant for an Android app.\n" +
                "User Profile Data:\n" +
                "- Name: " + name + "\n" +
                "- Gender: " + gender + "\n" +
                "- Age: " + ageStr + " years old\n" +
                "- Height: " + heightStr + " cm\n" +
                "- Weight: " + weightStr + " kg\n" +
                "- Today's Steps: " + currentSteps + " / Goal: " + stepGoal + "\n" +
                "- Daily Targets: Protein: " + proteinTarget + "g, Carbs: " + carbTarget + "g, Fats: " + fatTarget + "g\n\n" +
                "User Question: " + userQuestion + "\n\n" +
                "Answer directly, definitively, and helpful in plain text. If relevant, incorporate the user's data naturally.";
    }

    private void fetchGeminiResponse(String prompt, String rawQuestion, GeminiCallback callback) {
        Executors.newSingleThreadExecutor().execute(() -> {
            if (TextUtils.isEmpty(GEMINI_API_KEY) || GEMINI_API_KEY.equals("YOUR_GEMINI_API_KEY")) {
                // Fallback to local response generator if Gemini key is not configured yet
                String localResponse = generateLocalAiResponse(rawQuestion);
                runOnUiThread(() -> callback.onSuccess(localResponse));
                return;
            }

            try {
                URL url = new URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + GEMINI_API_KEY);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);

                JSONObject part = new JSONObject();
                part.put("text", prompt);

                JSONArray parts = new JSONArray();
                parts.put(part);

                JSONObject content = new JSONObject();
                content.put("parts", parts);

                JSONArray contents = new JSONArray();
                contents.put(content);

                JSONObject requestJson = new JSONObject();
                requestJson.put("contents", contents);

                OutputStream os = conn.getOutputStream();
                os.write(requestJson.toString().getBytes("UTF-8"));
                os.close();

                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
                    StringBuilder builder = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        builder.append(line);
                    }
                    reader.close();

                    JSONObject responseJson = new JSONObject(builder.toString());
                    JSONArray candidates = responseJson.getJSONArray("candidates");
                    JSONObject firstCandidate = candidates.getJSONObject(0);
                    JSONObject candidateContent = firstCandidate.getJSONObject("content");
                    JSONArray responseParts = candidateContent.getJSONArray("parts");
                    String geminiText = responseParts.getJSONObject(0).getString("text").trim();

                    runOnUiThread(() -> callback.onSuccess(geminiText));
                } else {
                    String localResponse = generateLocalAiResponse(rawQuestion);
                    runOnUiThread(() -> callback.onSuccess(localResponse));
                }
            } catch (Exception e) {
                String localResponse = generateLocalAiResponse(rawQuestion);
                runOnUiThread(() -> callback.onSuccess(localResponse));
            }
        });
    }

    private void addUserMessage(String text) {
        TextView textView = new TextView(this);
        textView.setText(text);
        textView.setTextSize(15);
        textView.setTextColor(ContextCompat.getColor(this, R.color.white));
        textView.setBackgroundResource(R.drawable.bg_user_bubble);
        textView.setPadding(dpToPx(14), dpToPx(12), dpToPx(14), dpToPx(12));

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.gravity = Gravity.END;
        params.topMargin = dpToPx(8);
        params.leftMargin = dpToPx(48);

        textView.setLayoutParams(params);
        llChatContainer.addView(textView);
    }

    private TextView addLoadingAiMessage() {
        TextView textView = new TextView(this);
        textView.setText("Gemini is thinking... 🤖");
        textView.setTextSize(15);
        textView.setTextColor(ContextCompat.getColor(this, R.color.textSecondary));
        textView.setBackgroundResource(R.drawable.bg_ai_bubble);
        textView.setPadding(dpToPx(14), dpToPx(12), dpToPx(14), dpToPx(12));
        textView.setElevation(dpToPx(2));

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.gravity = Gravity.START;
        params.topMargin = dpToPx(8);
        params.rightMargin = dpToPx(40);

        textView.setLayoutParams(params);
        llChatContainer.addView(textView);
        return textView;
    }

    private String generateLocalAiResponse(String question) {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        String userId = currentUser != null ? currentUser.getUid() : "guest";

        SharedPreferences prefs = getSharedPreferences("WellnessPrefs", MODE_PRIVATE);
        String defaultName = currentUser != null && currentUser.getDisplayName() != null ? currentUser.getDisplayName() : "Friend";
        String name = prefs.getString("name_" + userId, defaultName);
        String lastName = prefs.getString("last_name_" + userId, "");
        String gender = prefs.getString("gender_" + userId, "Not set");
        String weightStr = prefs.getString("weight_" + userId, "70");
        String heightStr = prefs.getString("height_" + userId, "175");
        String ageStr = prefs.getString("age_" + userId, "25");

        int stepGoal = prefs.getInt("step_goal_" + userId, 10000);
        int currentSteps = prefs.getInt("current_steps_" + userId, 0);
        int calorieTarget = prefs.getInt("calorie_target_" + userId, 2100);
        int carbTarget = prefs.getInt("carb_target_" + userId, 289);
        int fatTarget = prefs.getInt("fat_target_" + userId, 64);
        int proteinTarget = prefs.getInt("protein_target_" + userId, 118);
        int totalMacroTarget = prefs.getInt("total_macro_target_" + userId, carbTarget + fatTarget + proteinTarget);

        String q = question.toLowerCase(Locale.US);

        if (q.contains("my step") || q.contains("steps today") || q.contains("how many steps")) {
            int remaining = stepGoal - currentSteps;
            if (remaining > 0) {
                return name + ", you have completed " + currentSteps + " steps out of your daily goal of " + stepGoal + " steps today. You need " + remaining + " more steps to reach your target!";
            } else {
                return "Awesome work, " + name + "! You have already logged " + currentSteps + " steps today, exceeding your step goal of " + stepGoal + " steps!";
            }
        } else if (q.contains("my protein") || (q.contains("protein") && q.contains("my"))) {
            return "Hello " + name + "! Based on population reference standards for your profile, your daily protein target is " + proteinTarget + "g. Excellent sources include chicken breast, eggs, salmon, tofu, lentils, and Greek yogurt!";
        } else if (q.contains("my water") || (q.contains("water") && q.contains("my"))) {
            double weightNum = 70.0;
            try {
                weightNum = Double.parseDouble(weightStr);
            } catch (NumberFormatException ignored) {}
            double liters = (weightNum * 0.035);
            return "Hi " + name + "! Based on your profile (" + weightStr + " kg), you should aim to drink around " + String.format(Locale.US, "%.1f", liters) + " liters (8-10 glasses) of water daily to maintain optimal hydration.";
        } else if (q.contains("my macro") || q.contains("my weight") || q.contains("my diet") || q.contains("my calorie") || q.contains("my carb") || q.contains("my fat") || q.contains("אבות מזון") || q.contains("ערך תזונתי")) {
            return "תוצאות חישוב ייחוס גיל עבור " + name + " (גיל " + ageStr + ", מין " + gender + "):\n\n" +
                    "• סך אבות מזון: " + totalMacroTarget + " גרם\n" +
                    "• פחמימות: " + carbTarget + " גרם\n" +
                    "• שומנים: " + fatTarget + " גרם\n" +
                    "• חלבונים: " + proteinTarget + " גרם\n\n" +
                    "• יעד קלוריות יומי: " + calorieTarget + " קק\"ל";
        } else if (q.contains("my profile") || q.contains("my details") || q.contains("my data") || q.contains("my info") || q.contains("who am i")) {
            return "Here is your saved profile information, " + name + ":\n\n" +
                    "• Name: " + name + " " + lastName + "\n" +
                    "• Gender: " + gender + "\n" +
                    "• Age: " + ageStr + " years\n" +
                    "• Height: " + heightStr + " cm\n" +
                    "• Weight: " + weightStr + " kg\n" +
                    "• Step Goal: " + stepGoal + " steps\n" +
                    "• Daily Calorie Target: " + calorieTarget + " kcal\n" +
                    "• Total Macro Target: " + totalMacroTarget + " g (" + carbTarget + "g carbs, " + fatTarget + "g fats, " + proteinTarget + "g protein)";
        }

        if (q.contains("snack")) {
            return "Here are 5 healthy & nutrient-dense snack recommendations for you, " + name + ":\n\n" +
                    "1. 🥣 Plain Greek yogurt with fresh berries & a drizzle of honey.\n" +
                    "2. 🍏 Apple or banana slices with natural almond/peanut butter.\n" +
                    "3. 🥜 A handful of raw mixed nuts (almonds, walnuts, cashews).\n" +
                    "4. 🥚 Hard-boiled eggs with a pinch of sea salt & black pepper.\n" +
                    "5. 🥕 Hummus paired with fresh cucumber and carrot sticks.";
        } else if (q.contains("breakfast")) {
            return "Here are energizing & healthy breakfast food recommendations:\n\n" +
                    "1. 🌾 Warm Rolled Oats cooked with milk, topped with chia seeds, banana, and blueberries.\n" +
                    "2. 🍳 Scrambled eggs or egg whites with spinach, tomatoes, and whole grain toast.\n" +
                    "3. 🥤 High-Protein Smoothie: Greek yogurt, frozen berries, spinach, and almond milk.";
        } else if (q.contains("healthy food") || q.contains("food recommendation") || q.contains("what to eat") || q.contains("food suggest") || q.contains("recommend food") || q.contains("eat healthy")) {
            return "Here are excellent healthy food recommendations categorized by nutrition goals:\n\n" +
                    "🥩 Lean Proteins:\n" +
                    "• Chicken breast, turkey, wild salmon, eggs, tofu, Greek yogurt, and red lentils.\n\n" +
                    "🥑 Healthy Fats:\n" +
                    "• Avocados, extra virgin olive oil, almonds, walnuts, and chia/flax seeds.\n\n" +
                    "🌾 Complex Carbohydrates:\n" +
                    "• Rolled oats, quinoa, sweet potatoes, brown rice, and whole grain bread.\n\n" +
                    "🫐 Fruits & Vegetables:\n" +
                    "• Spinach, kale, broccoli, bell peppers, blueberries, apples, and bananas.\n\n" +
                    "Tip for " + name + ": Aim for a balanced plate with 1 portion of protein, 1 portion of complex carbs, and plenty of colorful veggies!";
        }

        if (q.contains("water") || q.contains("hydrat") || q.contains("drink")) {
            return "Staying hydrated is vital for energy, digestion, and performance. Adults generally require 2 to 3 liters (8-10 glasses) of water daily. Increase your intake during intense physical activity or hot weather.";
        } else if (q.contains("protein")) {
            return "Protein provides essential amino acids needed to build and repair body tissues. Excellent protein sources include chicken breast, fish, eggs, tofu, cottage cheese, beans, and Greek yogurt. Aim to include a protein source in every main meal!";
        } else if (q.contains("vitamin c") || q.contains("ascorbic")) {
            return "Vitamin C (Ascorbic Acid) is a powerful antioxidant that supports immune health, collagen production, and iron absorption. Great sources include oranges, bell peppers, strawberries, kiwi, and broccoli.";
        } else if (q.contains("vitamin d")) {
            return "Vitamin D supports bone strength, calcium absorption, and immune function. You can obtain Vitamin D through sunlight exposure, fatty fish (salmon, tuna), egg yolks, and fortified foods.";
        } else if (q.contains("iron")) {
            return "Iron helps red blood cells transport oxygen throughout the body. Rich dietary sources include red meat, spinach, lentils, beans, pumpkin seeds, and fortified cereals.";
        } else if (q.contains("creatine")) {
            return "Creatine increases phosphocreatine stores in muscle cells, aiding ATP production for enhanced muscle strength, power, and high-intensity workout performance.";
        } else if (q.contains("green tea") || q.contains("matcha")) {
            return "Green tea contains EGCG antioxidants and L-theanine, which support brain function, fat metabolism, and gentle alertness without caffeine jitters.";
        } else if (q.contains("pushup") || q.contains("push up")) {
            return "Push-ups build upper body strength targeting the chest, shoulders, and triceps. Keep your body in a straight plank line and lower your chest under control.";
        } else if (q.contains("squat")) {
            return "Squats strengthen your quads, glutes, hamstrings, and core. Keep your feet shoulder-width apart, push your hips back, and drive through your heels.";
        } else if (q.contains("bmr") || q.contains("basal metabolic")) {
            return "Basal Metabolic Rate (BMR) is the baseline number of calories your body burns at rest to maintain essential vital functions like breathing and circulation.";
        } else if (q.contains("blood pressure") || q.contains("hypertension")) {
            return "Blood pressure measures the force of blood against artery walls. Manage it by lowering sodium, eating potassium-rich foods, exercising regularly, and keeping stress low.";
        } else if (q.contains("electrolyte") || q.contains("potassium") || q.contains("sodium")) {
            return "Electrolytes (sodium, potassium, magnesium, calcium) regulate fluid balance and muscle contractions. Hydrate with electrolyte-rich foods/drinks after heavy exercise.";
        } else if (q.contains("fasting") || q.contains("intermittent")) {
            return "Intermittent Fasting alternates periods of eating and fasting (e.g., 16:8). It can help control overall calorie intake and support insulin sensitivity.";
        } else if (q.contains("sleep")) {
            return "Quality sleep (7-9 hours per night) is crucial for physical recovery, hormone regulation, cognitive function, and muscle repair.";
        } else if (q.contains("hello") || q.contains("hi") || q.contains("hey")) {
            return "Hello " + name + "! I am your Wellness AI Advisor powered by Gemini. How can I assist you today? Ask me any question about your fitness, nutrition, or health!";
        } else {
            return "Regarding your inquiry about \"" + question + "\":\n\n" +
                    "For optimal wellness, focus on nutrient-rich whole foods, consistent daily physical movement, proper hydration, and restful sleep. Let me know if you would like specific food recommendations, workout tips, or your profile stats!";
        }
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round((float) dp * density);
    }
}