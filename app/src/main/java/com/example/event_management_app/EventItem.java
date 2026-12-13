package com.example.event_management_app;

// Details of one event.
public class EventItem {

    public String title;
    public String category;
    public String date;        // Example: Sat, Nov 14
    public String time;        // Example: 7:00 PM
    public String venue;
    public int price;          // Price in rupees. 0 means Free, -1 means Invite Only.
    public int image;          // Photo from drawable folder
    public String imageUri;    // Photo selected from gallery (only for new events)
    public String description;
    public String organiser;
    public long id;
    public boolean isMine;   // true if the user created this event
    public boolean inviteOnly; // true = only invited people can come, no booking
    public java.util.List<String> imageUris = new java.util.ArrayList<>(); // photos picked by user
    public int[] gallery = new int[0]; // extra built-in photos shown in details
    public String remoteId;  // online database id, null if only on this phone
    public String ownerId;   // online account id of the person who made it
    public int totalSeats = 100;  // total seats for this event
    public int bookedSeats = 0;   // seats already booked

    public int seatsLeft() {
        return Math.max(0, totalSeats - bookedSeats);
    }

    public EventItem(String title, String category, String date, String time,
                     String venue, int price, int image) {
        this.title = title;
        this.category = category;
        this.date = date;
        this.time = time;
        this.venue = venue;
        this.price = price;
        this.image = image;
        this.imageUri = null;
        this.description = "Join us for " + title + " at " + venue
                + ". A great event for everyone in Lahore. "
                + "Please reach on time and show your ticket at the entrance.";
        this.organiser = "Lahore Events Co.";
        this.id = System.currentTimeMillis() + title.hashCode();
        this.isMine = false;
    }

    // Price in words, like "Rs 1,500" or "Free"
    public String priceText() {
        if (price < 0) {
            return "Invite Only";
        } else if (price == 0) {
            return "Free";
        } else {
            return "Rs " + String.format("%,d", price);
        }
    }

    // Day number for the small date badge, like "14"
    public String day() {
        String digits = date.replaceAll("[^0-9]", " ").trim();
        if (digits.isEmpty()) {
            return "1";
        }
        return digits.split(" ")[0];
    }

    // Month short name for the date badge, like "Nov"
    public String month() {
        String[] months = {"Jan", "Feb", "Mar", "Apr", "May", "Jun",
                "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        for (String m : months) {
            if (date.contains(m)) {
                return m;
            }
        }
        return "Nov";
    }
}
