package com.example.event_management_app;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

// Booked tickets are kept here and saved in the phone, so a booking
// stays even after closing the app. Only real bookings are shown,
// no sample tickets.
public class TicketData {

    private static List<Ticket> tickets = null;
    private static Context appContext = null;
    private static int nextNumber = 101;

    // Call this first from any screen. Safe to call many times.
    public static void init(Context context) {
        if (appContext == null) {
            appContext = context.getApplicationContext();
        }
        getAll();
    }

    public static List<Ticket> getAll() {
        if (tickets == null) {
            tickets = loadTickets();
        }
        return tickets;
    }

    // Save a new booking and give it a booking id.
    public static Ticket addTicket(String title, String date, String time, String venue,
                                   int seats, int image, String imageUri) {
        String bookingId = "EVT-2026-" + String.format("%04d", nextNumber);
        nextNumber++;
        Ticket ticket = new Ticket(title, date, time, venue, bookingId,
                seats + " · General", image);
        ticket.imageUri = imageUri;
        getAll().add(0, ticket);
        saveTickets();
        FirebaseManager.saveTicketOnline(ticket);
        return ticket;
    }

    public static void saveTicketsPublic() {
        saveTickets();
    }

    // Cancel a booking and remove its ticket.
    public static void deleteTicket(Ticket ticket) {
        getAll().remove(ticket);
        saveTickets();
        FirebaseManager.deleteTicketOnline(ticket);
    }

    // Add my online tickets that are not on this phone yet.
    public static void mergeRemoteTickets(java.util.List<Ticket> remote) {
        for (Ticket ticket : remote) {
            boolean exists = false;
            for (Ticket mine : getAll()) {
                if (mine.bookingId.equals(ticket.bookingId)) {
                    exists = true;
                    break;
                }
            }
            if (!exists) {
                getAll().add(ticket);
            }
        }
        saveTickets();
    }

    // A ticket is past when its event date has passed.
    // Dates look like "Sat, Nov 14" and events are in 2026.
    public static boolean isPast(Ticket ticket) {
        return EventData.isPastDate(ticket.date, ticket.time);
    }

    public static List<Ticket> getUpcoming() {
        List<Ticket> result = new ArrayList<>();
        for (Ticket ticket : getAll()) {
            if (!isPast(ticket)) result.add(ticket);
        }
        return result;
    }

    public static List<Ticket> getPast() {
        List<Ticket> result = new ArrayList<>();
        for (Ticket ticket : getAll()) {
            if (isPast(ticket)) result.add(ticket);
        }
        return result;
    }

    private static SharedPreferences prefs() {
        return appContext.getSharedPreferences("eventnest", Context.MODE_PRIVATE);
    }

    private static void saveTickets() {
        if (appContext == null) {
            return;
        }
        try {
            JSONArray array = new JSONArray();
            for (Ticket ticket : getAll()) {
                JSONObject obj = new JSONObject();
                obj.put("eventTitle", ticket.eventTitle);
                obj.put("date", ticket.date);
                obj.put("time", ticket.time);
                obj.put("venue", ticket.venue);
                obj.put("bookingId", ticket.bookingId);
                obj.put("guests", ticket.guests);
                obj.put("image", ticket.image);
                obj.put("imageUri", ticket.imageUri == null ? "" : ticket.imageUri);
                obj.put("guestName", ticket.guestName == null ? "" : ticket.guestName);
                obj.put("seatNumbers",
                        ticket.seatNumbers == null ? "" : ticket.seatNumbers);
                array.put(obj);
            }
            prefs().edit()
                    .putString("my_tickets", array.toString())
                    .putInt("next_booking_number", nextNumber)
                    .apply();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private static List<Ticket> loadTickets() {
        List<Ticket> loaded = new ArrayList<>();
        if (appContext == null) {
            return loaded;
        }
        nextNumber = prefs().getInt("next_booking_number", 101);
        String text = prefs().getString("my_tickets", "");
        if (text == null || text.isEmpty()) {
            return loaded;
        }
        try {
            JSONArray array = new JSONArray(text);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                Ticket ticket = new Ticket(
                        obj.getString("eventTitle"),
                        obj.getString("date"),
                        obj.getString("time"),
                        obj.getString("venue"),
                        obj.getString("bookingId"),
                        obj.getString("guests"),
                        obj.getInt("image"));
                String uri = obj.optString("imageUri", "");
                ticket.guestName = obj.optString("guestName", "");
                ticket.seatNumbers = obj.optString("seatNumbers", "");
                ticket.imageUri = uri.isEmpty() ? null : uri;
                loaded.add(ticket);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return loaded;
    }
}
