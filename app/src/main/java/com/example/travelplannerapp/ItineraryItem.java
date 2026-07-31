package com.example.travelplannerapp;

public class ItineraryItem {
    private long id;
    private String date;
    private String time;
    private String activity;
    private String location;
    private String notes;

    public ItineraryItem(long id, String date, String time, String activity, String location, String notes) {
        this.id = id;
        this.date = date;
        this.time = time;
        this.activity = activity;
        this.location = location;
        this.notes = notes;
    }

    public long getId() { return id; }
    public String getDate() { return date; }
    public String getTime() { return time; }
    public String getActivity() { return activity; }
    public String getLocation() { return location; }
    public String getNotes() { return notes; }
}