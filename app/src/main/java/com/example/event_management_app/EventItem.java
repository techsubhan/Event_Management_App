package com.example.event_management_app;

// Basic details of one event: a title, a date/venue line and a photo.
public class EventItem {

    public String title;
    public String meta;
    public int image;

    public EventItem(String title, String meta, int image) {
        this.title = title;
        this.meta = meta;
        this.image = image;
    }
}
