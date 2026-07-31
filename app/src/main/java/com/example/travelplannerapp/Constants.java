package com.example.travelplannerapp;

public class Constants {
    public static final String DATABASE_NAME = "TravelManager.db";
    public static final int DATABASE_VERSION = 1;

    public static final String TABLE_TRIPS = "trips";

    public static final String COLUMN_ID = "id";
    public static final String COLUMN_FIREBASE_KEY = "firebase_key";
    public static final String COLUMN_DESTINATION = "destination";
    public static final String COLUMN_START_DATE = "start_date";
    public static final String COLUMN_END_DATE = "end_date";
    public static final String COLUMN_BUDGET = "budget";
    public static final String COLUMN_SPENT = "spent";
    public static final String COLUMN_TRIP_TYPE = "trip_type";
    public static final String COLUMN_NOTES = "notes";
    public static final String COLUMN_STATUS = "status";
    public static final String COLUMN_IMAGE_URL = "image_url";
    public static final String COLUMN_CREATED_AT = "created_at";

    public static final String STATUS_UPCOMING = "Upcoming";
    public static final String STATUS_PLANNING = "Planning";
    public static final String STATUS_COMPLETED = "Completed";

    public static final String TYPE_SOLO = "Solo";
    public static final String TYPE_COUPLE = "Couple";
    public static final String TYPE_FAMILY = "Family";
    public static final String TYPE_FRIENDS = "Friends";
    public static final String TYPE_BUSINESS = "Business";
    public static final String TYPE_GROUP = "Group";

    public static final String FIREBASE_TRIPS = "trips";
    public static final String FIREBASE_DESTINATIONS = "destinations";
}