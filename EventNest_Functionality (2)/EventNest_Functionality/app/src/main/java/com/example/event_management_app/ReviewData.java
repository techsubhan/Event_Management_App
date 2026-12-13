package com.example.event_management_app;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

// Reviews of events. A few sample reviews are shown for every event,
// and reviews written by the user are saved in the phone.
public class ReviewData {

    public static class Review {
        public String name;
        public int stars;
        public String text;

        public Review(String name, int stars, String text) {
            this.name = name;
            this.stars = stars;
            this.text = text;
        }
    }

    private static Context appContext = null;

    public static void init(Context context) {
        if (appContext == null) {
            appContext = context.getApplicationContext();
        }
    }

    // User reviews first, then sample reviews.
    public static List<Review> getReviews(String eventTitle) {
        return getReviews(eventTitle, false);
    }

    // For an event created by the user there are no sample reviews,
    // only real reviews written in the app.
    public static List<Review> getReviews(String eventTitle, boolean isMine) {
        List<Review> reviews = new ArrayList<>(loadUserReviews(eventTitle));
        if (isMine) {
            return reviews;
        }
        reviews.add(new Review("Ahmed Raza", 5,
                "Best event in Lahore this year. Sound, lights and management were amazing."));
        reviews.add(new Review("Fatima Khan", 4,
                "Great event. The entry line was a bit long but it was worth it."));
        reviews.add(new Review("Usman Ali", 5,
                "Booked from the app, QR scan at the gate took only a few seconds."));
        return reviews;
    }

    public static void addReview(String eventTitle, int stars, String text) {
        List<Review> mine = loadUserReviews(eventTitle);
        mine.add(0, new Review(UserData.name + " (You)", stars, text));
        saveUserReviews(eventTitle, mine);
    }

    private static SharedPreferences prefs() {
        return appContext.getSharedPreferences("eventnest", Context.MODE_PRIVATE);
    }

    private static List<Review> loadUserReviews(String eventTitle) {
        List<Review> reviews = new ArrayList<>();
        if (appContext == null || eventTitle == null) {
            return reviews;
        }
        String saved = prefs().getString("reviews_" + eventTitle, "");
        if (saved == null || saved.isEmpty()) {
            return reviews;
        }
        try {
            JSONArray array = new JSONArray(saved);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                reviews.add(new Review(obj.getString("name"),
                        obj.getInt("stars"), obj.getString("text")));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return reviews;
    }

    private static void saveUserReviews(String eventTitle, List<Review> reviews) {
        if (appContext == null || eventTitle == null) {
            return;
        }
        try {
            JSONArray array = new JSONArray();
            for (Review review : reviews) {
                JSONObject obj = new JSONObject();
                obj.put("name", review.name);
                obj.put("stars", review.stars);
                obj.put("text", review.text);
                array.put(obj);
            }
            prefs().edit().putString("reviews_" + eventTitle, array.toString()).apply();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}
