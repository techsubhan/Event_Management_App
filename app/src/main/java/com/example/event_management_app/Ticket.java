package com.example.event_management_app;

// Details of one booked ticket.
public class Ticket {

    public String eventTitle;
    public String date;
    public String time;
    public String venue;
    public String bookingId;
    public String guests;
    public int image;
    public String imageUri;
    public String guestName;
    public String seatNumbers;
    public boolean checkedIn;

    public Ticket(String eventTitle, String date, String time, String venue,
                  String bookingId, String guests, int image) {
        this.eventTitle = eventTitle;
        this.date = date;
        this.time = time;
        this.venue = venue;
        this.bookingId = bookingId;
        this.guests = guests;
        this.image = image;
        this.imageUri = null;
    }
}
