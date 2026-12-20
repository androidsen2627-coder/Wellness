package com.example.wellness1;

import org.json.JSONException;
import org.json.JSONObject;

public class FoodItem {
    private String id;
    private String name;
    private String category;
    private int calories;
    private int carbs;
    private int fats;
    private int proteins;
    private long timestamp;

    public FoodItem(String id, String name, String category, int calories, int carbs, int fats, int proteins, long timestamp) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.calories = calories;
        this.carbs = carbs;
        this.fats = fats;
        this.proteins = proteins;
        this.timestamp = timestamp;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public int getCalories() { return calories; }
    public int getCarbs() { return carbs; }
    public int getFats() { return fats; }
    public int getProteins() { return proteins; }
    public long getTimestamp() { return timestamp; }

    public JSONObject toJSONObject() {
        JSONObject obj = new JSONObject();
        try {
            obj.put("id", id);
            obj.put("name", name);
            obj.put("category", category);
            obj.put("calories", calories);
            obj.put("carbs", carbs);
            obj.put("fats", fats);
            obj.put("proteins", proteins);
            obj.put("timestamp", timestamp);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return obj;
    }

    public static FoodItem fromJSONObject(JSONObject obj) {
        try {
            return new FoodItem(
                    obj.optString("id"),
                    obj.optString("name"),
                    obj.optString("category"),
                    obj.optInt("calories"),
                    obj.optInt("carbs"),
                    obj.optInt("fats"),
                    obj.optInt("proteins"),
                    obj.optLong("timestamp")
            );
        } catch (Exception e) {
            return null;
        }
    }
}
