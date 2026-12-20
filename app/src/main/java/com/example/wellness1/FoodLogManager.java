package com.example.wellness1;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class FoodLogManager {
    private static final String PREF_NAME = "WellnessFoodPrefs";
    private static final String KEY_FOOD_LIST = "food_list_";

    public static void addFoodItem(Context context, String userId, FoodItem item) {
        List<FoodItem> items = getFoodItems(context, userId);
        items.add(0, item);
        saveFoodItems(context, userId, items);
    }

    public static void removeFoodItem(Context context, String userId, String foodId) {
        List<FoodItem> items = getFoodItems(context, userId);
        items.removeIf(item -> item.getId().equals(foodId));
        saveFoodItems(context, userId, items);
    }

    public static void updateFoodItem(Context context, String userId, FoodItem updatedItem) {
        List<FoodItem> items = getFoodItems(context, userId);
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getId().equals(updatedItem.getId())) {
                items.set(i, updatedItem);
                break;
            }
        }
        saveFoodItems(context, userId, items);
    }

    public static List<FoodItem> getFoodItems(Context context, String userId) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String jsonStr = prefs.getString(KEY_FOOD_LIST + userId, "[]");
        List<FoodItem> list = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(jsonStr);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                FoodItem item = FoodItem.fromJSONObject(obj);
                if (item != null) {
                    list.add(item);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public static void saveFoodItems(Context context, String userId, List<FoodItem> items) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        JSONArray arr = new JSONArray();
        for (FoodItem item : items) {
            arr.put(item.toJSONObject());
        }
        prefs.edit().putString(KEY_FOOD_LIST + userId, arr.toString()).apply();
    }
}
