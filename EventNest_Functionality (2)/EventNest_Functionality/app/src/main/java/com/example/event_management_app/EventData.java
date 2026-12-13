package com.example.event_management_app;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

// All events of the app are kept here in one list.
// Events created by the user are saved in the phone, so they stay
// even after closing the app. In the database task this will move
// to a proper database.
public class EventData {

    private static List<EventItem> events = null;
    private static Context appContext = null;

    // Call this first from any screen. Safe to call many times.
    public static void init(Context context) {
        if (appContext == null) {
            appContext = context.getApplicationContext();
        }
        getAll();
    }

    public static List<EventItem> getAll() {
        if (events == null) {
            events = new ArrayList<>();
            events.addAll(loadMyEvents());
            events.add(new EventItem("Neon Nights Music Fest", "Music", "Sat, Nov 14", "7:00 PM", "Alhamra Arts Council, Lahore", 1500, R.drawable.photo_neon_nights));
            events.add(new EventItem("DJ Night Live", "Music", "Fri, Nov 20", "9:00 PM", "Cafe Zouk, Gulberg", 2000, R.drawable.photo_dj_night));
            events.add(new EventItem("Tech Summit 2026", "Tech", "Sat, Nov 21", "9:00 AM", "Expo Centre, Lahore", 2000, R.drawable.photo_tech_summit));
            events.add(new EventItem("City Marathon Lahore", "Sports", "Sun, Nov 22", "6:00 AM", "Liberty Chowk, Gulberg", 1000, R.drawable.photo_marathon));
            events.add(new EventItem("DevFest Lahore 2026", "Tech", "Sat, Nov 28", "10:00 AM", "University of Lahore", 500, R.drawable.photo_devfest));
            events.add(new EventItem("Lahore Food Street Festival", "Food", "Sun, Nov 29", "5:00 PM", "Fort Road, Lahore", 300, R.drawable.photo_food_festival));
            events.add(new EventItem("AI & Startups Meetup", "Tech", "Wed, Dec 2", "5:00 PM", "National Incubation Center, Lahore", 0, R.drawable.photo_ai_meetup));
            events.add(new EventItem("Lahore Wedding Expo 2026", "Weddings", "Sat, Dec 5", "11:00 AM", "Expo Centre, Lahore", 500, R.drawable.photo_wedding_expo));
            events.add(new EventItem("Qalandars Fan Fest", "Sports", "Sat, Dec 5", "3:00 PM", "Gaddafi Stadium, Lahore", 800, R.drawable.photo_stadium));
            events.add(new EventItem("Desi Nashta Morning", "Food", "Sun, Dec 6", "8:00 AM", "Gawalmandi Food Street, Lahore", 800, R.drawable.photo_food_festival));
            events.add(new EventItem("BBQ & Grill Night", "Food", "Fri, Dec 11", "7:00 PM", "MM Alam Road, Gulberg", 1999, R.drawable.photo_bbq_night));
            events.add(new EventItem("Rock the City", "Music", "Sat, Dec 12", "6:30 PM", "Fortress Square, Lahore", 1800, R.drawable.photo_rock_concert));
            events.add(new EventItem("Bridal Couture Week", "Weddings", "Sat, Dec 12", "7:00 PM", "PC Hotel, Lahore", 2500, R.drawable.photo_bridal_show));
            events.add(new EventItem("Mehndi & Dholki Night", "Weddings", "Thu, Dec 17", "7:00 PM", "Royal Palm, Lahore", 1000, R.drawable.photo_walima));
            events.add(new EventItem("Cyber Security Workshop", "Tech", "Sat, Dec 19", "11:00 AM", "Arfa Technology Park, Lahore", 3000, R.drawable.photo_cyber_workshop));
            events.add(new EventItem("Inter-University Cricket Final", "Sports", "Sat, Dec 19", "1:00 PM", "LCCA Ground, Lahore", 500, R.drawable.photo_stadium));
            events.add(new EventItem("Strings & Beats Unplugged", "Music", "Sun, Dec 20", "7:30 PM", "The Music Room, Gulberg", 1200, R.drawable.photo_neon_nights));
            events.add(new EventItem("Sweet Tooth Dessert Festival", "Food", "Sat, Dec 26", "4:00 PM", "Packages Mall, Lahore", 600, R.drawable.photo_dessert_festival));
            events.add(new EventItem("Ayesha & Daniyal - Walima", "Weddings", "Sun, Dec 27", "8:00 PM", "The Nishat Hotel, Gulberg", -1, R.drawable.photo_walima));
            events.add(new EventItem("Badminton Open Championship", "Sports", "Sun, Dec 27", "10:00 AM", "Punjab Stadium, Lahore", 400, R.drawable.photo_stadium));
            // Give every sample event 2 extra photos of its category,
            // so the details screen can swipe between 3 photos.
            for (EventItem e : events) {
                if (e.isMine) continue;
                if (e.category.equals("Music")) {
                    e.gallery = new int[]{R.drawable.photo_dj_night, R.drawable.photo_rock_concert};
                } else if (e.category.equals("Tech")) {
                    e.gallery = new int[]{R.drawable.photo_devfest, R.drawable.photo_ai_meetup};
                } else if (e.category.equals("Food")) {
                    e.gallery = new int[]{R.drawable.photo_bbq_night, R.drawable.photo_dessert_festival};
                } else if (e.category.equals("Weddings")) {
                    e.gallery = new int[]{R.drawable.photo_bridal_show, R.drawable.photo_wedding_expo};
                } else {
                    e.gallery = new int[]{R.drawable.photo_marathon, R.drawable.photo_stadium};
                }
            }
        }
        return events;
    }

    // Only the events created by the user.
    public static List<EventItem> getMyEvents() {
        List<EventItem> mine = new ArrayList<>();
        for (EventItem event : getAll()) {
            if (event.isMine) {
                mine.add(event);
            }
        }
        return mine;
    }

    public static EventItem findById(long id) {
        for (EventItem event : getAll()) {
            if (event.id == id) {
                return event;
            }
        }
        return null;
    }

    // Add a new event created by the user and save it in the phone.
    public static void addEvent(EventItem event) {
        event.isMine = true;
        getAll().add(0, event);
        saveMyEvents();
    }

    // Save changes after editing an event.
    public static void updateEvent() {
        saveMyEvents();
    }

    public static void deleteEvent(EventItem event) {
        getAll().remove(event);
        saveMyEvents();
    }

    // True when the event date has passed. Dates look like "Sat, Nov 14".
    public static boolean isPastDate(String date) {
        if (date == null) return false;
        try {
            java.text.SimpleDateFormat format =
                    new java.text.SimpleDateFormat("EEE, MMM d yyyy", java.util.Locale.ENGLISH);
            java.util.Date eventDate = format.parse(date + " 2026");
            java.util.Calendar today = java.util.Calendar.getInstance();
            today.set(java.util.Calendar.HOUR_OF_DAY, 0);
            today.set(java.util.Calendar.MINUTE, 0);
            today.set(java.util.Calendar.SECOND, 0);
            today.set(java.util.Calendar.MILLISECOND, 0);
            return eventDate != null && eventDate.before(today.getTime());
        } catch (Exception e) {
            return false;
        }
    }

    private static SharedPreferences prefs() {
        return appContext.getSharedPreferences("eventnest", Context.MODE_PRIVATE);
    }

    private static void saveMyEvents() {
        if (appContext == null) {
            return;
        }
        try {
            JSONArray array = new JSONArray();
            for (EventItem event : getAll()) {
                if (!event.isMine) {
                    continue;
                }
                JSONObject obj = new JSONObject();
                obj.put("id", event.id);
                obj.put("title", event.title);
                obj.put("category", event.category);
                obj.put("date", event.date);
                obj.put("time", event.time);
                obj.put("venue", event.venue);
                obj.put("price", event.price);
                obj.put("image", event.image);
                obj.put("imageUri", event.imageUri == null ? "" : event.imageUri);
                JSONArray uris = new JSONArray();
                for (String u : event.imageUris) uris.put(u);
                obj.put("imageUris", uris);
                obj.put("description", event.description);
                obj.put("organiser", event.organiser);
                obj.put("inviteOnly", event.inviteOnly);
                array.put(obj);
            }
            prefs().edit().putString("my_events", array.toString()).apply();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private static List<EventItem> loadMyEvents() {
        List<EventItem> mine = new ArrayList<>();
        if (appContext == null) {
            return mine;
        }
        String text = prefs().getString("my_events", "");
        if (text == null || text.isEmpty()) {
            return mine;
        }
        try {
            JSONArray array = new JSONArray(text);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                EventItem event = new EventItem(
                        obj.getString("title"),
                        obj.getString("category"),
                        obj.getString("date"),
                        obj.getString("time"),
                        obj.getString("venue"),
                        obj.getInt("price"),
                        obj.getInt("image"));
                event.id = obj.getLong("id");
                String uri = obj.optString("imageUri", "");
                event.imageUri = uri.isEmpty() ? null : uri;
                JSONArray uris = obj.optJSONArray("imageUris");
                if (uris != null) {
                    for (int j = 0; j < uris.length(); j++) {
                        event.imageUris.add(uris.getString(j));
                    }
                }
                event.description = obj.optString("description", event.description);
                event.organiser = obj.optString("organiser", UserData.name);
                event.isMine = true;
                event.inviteOnly = obj.optBoolean("inviteOnly", false);
                mine.add(event);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return mine;
    }
}
