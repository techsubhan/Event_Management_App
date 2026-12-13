package com.example.event_management_app;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.util.Base64;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Online database (Firebase, free plan).
// - Login with email and password (password is kept safe by Google).
// - Published events are saved online, so every user sees them.
// - Tickets are saved under the user's own account only.
// If Firebase is not set up yet, the app keeps working on the phone only.
public class FirebaseManager {

    public interface Callback {
        void onResult(boolean success, String message);
    }

    private static boolean available = false;
    public static boolean eventsLoadedOnline = false;
    public static boolean ticketsLoadedOnline = false;
    private static Context appContext;

    public static void init(Context context) {
        appContext = context.getApplicationContext();
        try {
            FirebaseApp.initializeApp(appContext);
            available = FirebaseAuth.getInstance() != null;
        } catch (Exception e) {
            available = false;
        }
    }

    public static boolean isAvailable() {
        return available;
    }

    public static String currentUid() {
        if (!available) return null;
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        return user == null ? null : user.getUid();
    }

    public static boolean isLoggedIn() {
        return currentUid() != null;
    }

    public static void signIn(String email, String password, final Callback callback) {
        if (!available) {
            callback.onResult(false, "online-off");
            return;
        }
        FirebaseAuth.getInstance().signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        callback.onResult(true, "ok");
                    } else {
                        callback.onResult(false, friendlyError(task.getException()));
                    }
                });
    }

    public static void signUp(String email, String password, final Callback callback) {
        if (!available) {
            callback.onResult(false, "online-off");
            return;
        }
        FirebaseAuth.getInstance().createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        callback.onResult(true, "ok");
                    } else {
                        callback.onResult(false, friendlyError(task.getException()));
                    }
                });
    }

    public static void sendPasswordReset(String email, final Callback callback) {
        if (!available) {
            callback.onResult(false, "online-off");
            return;
        }
        FirebaseAuth.getInstance().sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> callback.onResult(
                        task.isSuccessful(),
                        task.isSuccessful() ? "ok" : friendlyError(task.getException())));
    }

    public static void signOut() {
        eventsLoadedOnline = false;
        ticketsLoadedOnline = false;
        if (available) {
            FirebaseAuth.getInstance().signOut();
        }
    }

    private static String friendlyError(Exception e) {
        String message = e == null ? "" : String.valueOf(e.getMessage());
        if (message.contains("password is invalid")
                || message.contains("no user record")
                || message.contains("INVALID_LOGIN_CREDENTIALS")) {
            return "Email or password is wrong.";
        }
        if (message.contains("email address is already in use")) {
            return "already-exists";
        }
        if (message.contains("network")) {
            return "No internet connection. Please try again.";
        }
        return "Something went wrong. Please try again.";
    }

    // ---------- Events ----------

    private static Map<String, Object> eventToMap(EventItem event) {
        Map<String, Object> map = new HashMap<>();
        map.put("title", event.title);
        map.put("category", event.category);
        map.put("date", event.date);
        map.put("time", event.time);
        map.put("venue", event.venue);
        map.put("price", event.price);
        map.put("description", event.description);
        map.put("organiser", event.organiser);
        map.put("inviteOnly", event.inviteOnly);
        map.put("ownerId", currentUid());
        map.put("photo", encodePhoto(event.imageUri));
        map.put("totalSeats", event.totalSeats);
        map.put("bookedSeats", event.bookedSeats);
        return map;
    }

    // Publish or update my event online.
    public static void saveEventOnline(final EventItem event) {
        if (!available || !isLoggedIn()) return;
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        if (event.remoteId == null) {
            db.collection("events").add(eventToMap(event))
                    .addOnSuccessListener(ref -> {
                        event.remoteId = ref.getId();
                        EventData.saveMyEventsPublic();
                    });
        } else {
            db.collection("events").document(event.remoteId).set(eventToMap(event));
        }
    }

    public static void deleteEventOnline(EventItem event) {
        if (!available || !isLoggedIn() || event.remoteId == null) return;
        FirebaseFirestore.getInstance().collection("events")
                .document(event.remoteId).delete();
    }

    // Load every user's published events.
    public static void loadEventsOnline(final Callback callback) {
        if (!available || !isLoggedIn()) {
            callback.onResult(false, "online-off");
            return;
        }
        FirebaseFirestore.getInstance().collection("events").get()
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful() || task.getResult() == null) {
                        callback.onResult(false, "load-failed");
                        return;
                    }
                    List<EventItem> remote = new ArrayList<>();
                    for (DocumentSnapshot doc : task.getResult().getDocuments()) {
                        EventItem event = new EventItem(
                                text(doc, "title"), text(doc, "category"),
                                text(doc, "date"), text(doc, "time"),
                                text(doc, "venue"),
                                doc.getLong("price") == null ? 0
                                        : doc.getLong("price").intValue(),
                                R.drawable.photo_neon_nights);
                        event.description = text(doc, "description");
                        event.organiser = text(doc, "organiser");
                        event.inviteOnly = Boolean.TRUE.equals(doc.getBoolean("inviteOnly"));
                        event.ownerId = text(doc, "ownerId");
                        event.remoteId = doc.getId();
                        event.isMine = event.ownerId != null
                                && event.ownerId.equals(currentUid());
                        String photo = text(doc, "photo");
                        if (photo != null && !photo.isEmpty()) {
                            event.imageUri = "base64:" + photo;
                        }
                        if (doc.getLong("totalSeats") != null) {
                            event.totalSeats = doc.getLong("totalSeats").intValue();
                        }
                        if (doc.getLong("bookedSeats") != null) {
                            event.bookedSeats = doc.getLong("bookedSeats").intValue();
                        }
                        remote.add(event);
                    }
                    EventData.mergeRemoteEvents(remote);
                    eventsLoadedOnline = true;
                    callback.onResult(true, "ok");
                });
    }

    // ---------- Tickets (only the owner can see them) ----------

    public static void saveTicketOnline(Ticket ticket) {
        if (!available || !isLoggedIn()) return;
        Map<String, Object> map = new HashMap<>();
        map.put("eventTitle", ticket.eventTitle);
        map.put("date", ticket.date);
        map.put("time", ticket.time);
        map.put("venue", ticket.venue);
        map.put("bookingId", ticket.bookingId);
        map.put("guests", ticket.guests);
        map.put("photo", encodePhoto(ticket.imageUri));
        map.put("guestName", ticket.guestName);
        map.put("seatNumbers", ticket.seatNumbers);
        FirebaseFirestore.getInstance().collection("users")
                .document(currentUid()).collection("tickets")
                .document(ticket.bookingId).set(map);
    }

    public static void deleteTicketOnline(Ticket ticket) {
        if (!available || !isLoggedIn()) return;
        FirebaseFirestore.getInstance().collection("users")
                .document(currentUid()).collection("tickets")
                .document(ticket.bookingId).delete();
    }

    public static void loadTicketsOnline(final Callback callback) {
        if (!available || !isLoggedIn()) {
            callback.onResult(false, "online-off");
            return;
        }
        FirebaseFirestore.getInstance().collection("users")
                .document(currentUid()).collection("tickets").get()
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful() || task.getResult() == null) {
                        callback.onResult(false, "load-failed");
                        return;
                    }
                    List<Ticket> remote = new ArrayList<>();
                    for (DocumentSnapshot doc : task.getResult().getDocuments()) {
                        Ticket ticket = new Ticket(
                                text(doc, "eventTitle"), text(doc, "date"),
                                text(doc, "time"), text(doc, "venue"),
                                text(doc, "bookingId"), text(doc, "guests"),
                                R.drawable.photo_neon_nights);
                        String photo = text(doc, "photo");
                        if (photo != null && !photo.isEmpty()) {
                            ticket.imageUri = "base64:" + photo;
                        }
                        remote.add(ticket);
                    }
                    TicketData.mergeRemoteTickets(remote);
                    ticketsLoadedOnline = true;
                    callback.onResult(true, "ok");
                });
    }

    // Save this booking under the event so the organiser sees attendees,
    // and increase the booked seats count.
    public static void saveAttendeeOnline(String remoteId, Ticket ticket, int seats) {
        if (!available || !isLoggedIn() || remoteId == null) return;
        Map<String, Object> map = new HashMap<>();
        map.put("bookingId", ticket.bookingId);
        map.put("guestName", ticket.guestName);
        map.put("seatNumbers", ticket.seatNumbers);
        map.put("seats", seats);
        map.put("userId", currentUid());
        map.put("checkedIn", false);
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("events").document(remoteId)
                .collection("bookings").document(ticket.bookingId).set(map);
        db.collection("events").document(remoteId).update(
                "bookedSeats",
                com.google.firebase.firestore.FieldValue.increment(seats));
    }

    public interface AttendeesCallback {
        void onResult(java.util.List<String> lines);
    }

    public static void loadAttendeesOnline(String remoteId,
                                           final AttendeesCallback callback) {
        if (!available || !isLoggedIn() || remoteId == null) {
            callback.onResult(new ArrayList<>());
            return;
        }
        FirebaseFirestore.getInstance().collection("events").document(remoteId)
                .collection("bookings").get()
                .addOnCompleteListener(task -> {
                    java.util.List<String> lines = new ArrayList<>();
                    if (task.isSuccessful() && task.getResult() != null) {
                        int number = 1;
                        for (DocumentSnapshot doc : task.getResult().getDocuments()) {
                            lines.add(number + ". " + text(doc, "guestName")
                                    + "  ·  Seats: " + text(doc, "seatNumbers")
                                    + "  ·  " + text(doc, "bookingId")
                                    + (Boolean.TRUE.equals(doc.getBoolean("checkedIn"))
                                            ? "  ·  Checked in" : ""));
                            number++;
                        }
                    }
                    callback.onResult(lines);
                });
    }

    // QR scan: find this booking in any of my events and mark checked in.
    public static void verifyTicketOnline(final String bookingId,
                                          final Callback callback) {
        if (!available || !isLoggedIn()) {
            callback.onResult(false, "online-off");
            return;
        }
        FirebaseFirestore.getInstance().collection("events")
                .whereEqualTo("ownerId", currentUid()).get()
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful() || task.getResult() == null
                            || task.getResult().isEmpty()) {
                        callback.onResult(false, "You have no online events.");
                        return;
                    }
                    final int[] remaining = {task.getResult().size()};
                    final boolean[] done = {false};
                    for (DocumentSnapshot eventDoc : task.getResult().getDocuments()) {
                        eventDoc.getReference().collection("bookings")
                                .document(bookingId).get()
                                .addOnCompleteListener(bookingTask -> {
                                    if (done[0]) return;
                                    if (bookingTask.isSuccessful()
                                            && bookingTask.getResult() != null
                                            && bookingTask.getResult().exists()) {
                                        done[0] = true;
                                        DocumentSnapshot booking =
                                                bookingTask.getResult();
                                        boolean already = Boolean.TRUE.equals(
                                                booking.getBoolean("checkedIn"));
                                        booking.getReference()
                                                .update("checkedIn", true);
                                        callback.onResult(true,
                                                text(eventDoc, "title") + "\n"
                                                + "Guest: " + text(booking, "guestName")
                                                + "\nSeats: "
                                                + text(booking, "seatNumbers")
                                                + "\nBooking ID: " + bookingId
                                                + (already
                                                        ? "\nAlready checked in."
                                                        : "\nChecked in successfully."));
                                        return;
                                    }
                                    remaining[0]--;
                                    if (remaining[0] == 0) {
                                        callback.onResult(false,
                                                "Ticket not found for your events.");
                                    }
                                });
                    }
                });
    }

    private static String text(DocumentSnapshot doc, String field) {
        String value = doc.getString(field);
        return value == null ? "" : value;
    }

    // Small compressed copy of the picked photo, saved inside the database
    // document so other users can see it on the free plan.
    private static String encodePhoto(String uriText) {
        if (uriText == null || uriText.isEmpty() || appContext == null) return "";
        if (uriText.startsWith("base64:")) return uriText.substring(7);
        try {
            InputStream input = appContext.getContentResolver()
                    .openInputStream(Uri.parse(uriText));
            Bitmap bitmap = BitmapFactory.decodeStream(input);
            if (input != null) input.close();
            if (bitmap == null) return "";
            int maxSide = 700;
            float scale = Math.min(1f, (float) maxSide
                    / Math.max(bitmap.getWidth(), bitmap.getHeight()));
            if (scale < 1f) {
                bitmap = Bitmap.createScaledBitmap(bitmap,
                        Math.round(bitmap.getWidth() * scale),
                        Math.round(bitmap.getHeight() * scale), true);
            }
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 65, output);
            return Base64.encodeToString(output.toByteArray(), Base64.NO_WRAP);
        } catch (Exception e) {
            return "";
        }
    }
}
