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
            events.add(new EventItem("Qalandars Fan Fest", "Sports", "Sat, Dec 5", "3:00 PM", "Gaddafi Stadium, Lahore", 800, R.drawable.photo_stadium));
            events.add(new EventItem("Desi Nashta Morning", "Food", "Sun, Dec 6", "8:00 AM", "Gawalmandi Food Street, Lahore", 800, R.drawable.photo_food_festival));
            events.add(new EventItem("BBQ & Grill Night", "Food", "Sat, Jan 9, 2027", "7:00 PM", "MM Alam Road, Gulberg", 1999, R.drawable.photo_bbq_night));
            events.add(new EventItem("Rock the City", "Music", "Sat, Jan 16, 2027", "6:30 PM", "Fortress Square, Lahore", 1800, R.drawable.photo_rock_concert));
            events.add(new EventItem("Cyber Security Workshop", "Tech", "Sat, Feb 6, 2027", "11:00 AM", "Arfa Technology Park, Lahore", 3000, R.drawable.photo_cyber_workshop));
            events.add(new EventItem("Inter-University Cricket Final", "Sports", "Sat, Feb 13, 2027", "1:00 PM", "LCCA Ground, Lahore", 500, R.drawable.photo_stadium));
            events.add(new EventItem("Strings & Beats Unplugged", "Music", "Sat, Feb 20, 2027", "7:30 PM", "The Music Room, Gulberg", 1200, R.drawable.photo_neon_nights));
            events.add(new EventItem("Sweet Tooth Dessert Festival", "Food", "Sat, Feb 27, 2027", "4:00 PM", "Packages Mall, Lahore", 600, R.drawable.photo_dessert_festival));
            events.add(new EventItem("Badminton Open Championship", "Sports", "Sat, Mar 13, 2027", "10:00 AM", "Punjab Stadium, Lahore", 400, R.drawable.photo_stadium));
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
        FirebaseManager.saveEventOnline(event);
    }

    public static void saveMyEventsPublic() {
        saveMyEvents();
    }

    // Add other users' online events to the list (mine are already here).
    public static void mergeRemoteEvents(java.util.List<EventItem> remote) {
        java.util.List<EventItem> all = getAll();
        all.removeIf(e -> e.remoteId != null && !e.isMine);
        for (EventItem event : remote) {
            if (event.isMine) {
                for (EventItem mine : all) {
                    if (mine.isMine && mine.remoteId == null
                            && mine.title.equals(event.title)
                            && mine.date.equals(event.date)) {
                        mine.remoteId = event.remoteId;
                    }
                }
            } else {
                all.add(event);
            }
        }
        saveMyEvents();
    }

    // Save changes after editing an event.
    public static void updateEvent() {
        saveMyEvents();
        for (EventItem event : getAll()) {
            if (event.isMine) {
                FirebaseManager.saveEventOnline(event);
            }
        }
    }

    public static void deleteEvent(EventItem event) {
        getAll().remove(event);
        saveMyEvents();
        FirebaseManager.deleteEventOnline(event);
    }

    // True when the event date has passed. Dates look like "Sat, Nov 14".
    // True when the event date (and time, if given) has already passed.
    // Handles dates like "Sat, Jan 9, 2027", "Tue, Dec 8" and "08/12/2026".
    public static boolean isPastDate(String date) {
        return isPastDate(date, null);
    }

    public static boolean isPastDate(String date, String time) {
        java.util.Calendar event = parseEventDateTime(date, time);
        if (event == null) return false;
        if (time == null || time.trim().isEmpty()) {
            java.util.Calendar today = java.util.Calendar.getInstance();
            today.set(java.util.Calendar.HOUR_OF_DAY, 0);
            today.set(java.util.Calendar.MINUTE, 0);
            today.set(java.util.Calendar.SECOND, 0);
            today.set(java.util.Calendar.MILLISECOND, 0);
            return event.before(today);
        }
        return event.getTimeInMillis() < System.currentTimeMillis();
    }

    public static java.util.Calendar parseEventDateTime(String date, String time) {
        if (date == null) return null;
        try {
            String text = date.trim();
            int year = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);
            int month = -1;
            int day = -1;
            java.util.regex.Matcher m = java.util.regex.Pattern.compile(
                    "(Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec)[a-z]*\\s+(\\d{1,2})(?:\\s*,?\\s*(\\d{4}))?",
                    java.util.regex.Pattern.CASE_INSENSITIVE).matcher(text);
            if (m.find()) {
                String[] names = {"jan","feb","mar","apr","may","jun",
                        "jul","aug","sep","oct","nov","dec"};
                String found = m.group(1).toLowerCase(java.util.Locale.ENGLISH);
                for (int i = 0; i < names.length; i++) {
                    if (names[i].equals(found)) month = i;
                }
                day = Integer.parseInt(m.group(2));
                if (m.group(3) != null) year = Integer.parseInt(m.group(3));
            } else {
                m = java.util.regex.Pattern.compile(
                        "(\\d{1,2})[/-](\\d{1,2})[/-](\\d{4})").matcher(text);
                if (!m.find()) return null;
                day = Integer.parseInt(m.group(1));
                month = Integer.parseInt(m.group(2)) - 1;
                year = Integer.parseInt(m.group(3));
            }
            if (month < 0 || day < 1) return null;
            java.util.Calendar event = java.util.Calendar.getInstance();
            event.set(year, month, day, 0, 0, 0);
            event.set(java.util.Calendar.MILLISECOND, 0);
            if (time != null) {
                java.util.regex.Matcher tm = java.util.regex.Pattern.compile(
                        "(\\d{1,2}):(\\d{2})\\s*([AaPp][Mm])?").matcher(time.trim());
                if (tm.find()) {
                    int hour = Integer.parseInt(tm.group(1));
                    int minute = Integer.parseInt(tm.group(2));
                    String amPm = tm.group(3);
                    if (amPm != null) {
                        if (amPm.equalsIgnoreCase("PM") && hour < 12) hour += 12;
                        if (amPm.equalsIgnoreCase("AM") && hour == 12) hour = 0;
                    }
                    event.set(java.util.Calendar.HOUR_OF_DAY, hour);
                    event.set(java.util.Calendar.MINUTE, minute);
                }
            }
            return event;
        } catch (Exception e) {
            return null;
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
                obj.put("remoteId", event.remoteId == null ? "" : event.remoteId);
                obj.put("totalSeats", event.totalSeats);
                obj.put("bookedSeats", event.bookedSeats);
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
                String remoteId = obj.optString("remoteId", "");
                event.remoteId = remoteId.isEmpty() ? null : remoteId;
                event.totalSeats = obj.optInt("totalSeats", 100);
                event.bookedSeats = obj.optInt("bookedSeats", 0);
                mine.add(event);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return mine;
    }
}
