package com.example.event_management_app;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.Set;

// Favourite events saved on this phone.
public class FavouriteData {

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("event_favourites", Context.MODE_PRIVATE);
    }

    public static boolean isFavourite(Context context, String title) {
        return prefs(context).getStringSet("titles", new HashSet<>()).contains(title);
    }

    public static boolean toggle(Context context, String title) {
        Set<String> titles = new HashSet<>(
                prefs(context).getStringSet("titles", new HashSet<>()));
        boolean nowFavourite;
        if (titles.contains(title)) {
            titles.remove(title);
            nowFavourite = false;
        } else {
            titles.add(title);
            nowFavourite = true;
        }
        prefs(context).edit().putStringSet("titles", titles).apply();
        return nowFavourite;
    }
}
