package com.example.travelplannerapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.travelplannerapp.Trip;
import com.example.travelplannerapp.Constants;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static DatabaseHelper instance;

    private static final int DATABASE_VERSION = 2;
    private static final String DATABASE_NAME = "TravelManager.db";

    public static final String TABLE_ITINERARY = "itinerary_items";
    public static final String COLUMN_TRIP_ID = "trip_id";
    public static final String COLUMN_ITIN_DATE = "date";
    public static final String COLUMN_ITIN_TIME = "time";
    public static final String COLUMN_ITIN_ACTIVITY = "activity";
    public static final String COLUMN_ITIN_LOCATION = "location";
    public static final String COLUMN_ITIN_NOTES = "notes";

    public static final String TABLE_EXPENSES = "expenses";
    public static final String COLUMN_EXP_TYPE = "type";
    public static final String COLUMN_EXP_DESC = "description";
    public static final String COLUMN_EXP_DATE = "date";
    public static final String COLUMN_EXP_PRICE = "price";

    public static final String TABLE_PACKING = "packing_items";
    public static final String COLUMN_PACK_CATEGORY = "category";
    public static final String COLUMN_PACK_ITEM_NAME = "item_name";
    public static final String COLUMN_PACK_IS_PACKED = "is_packed";


    private DatabaseHelper(Context context) {
        super(context, Constants.DATABASE_NAME, null, DATABASE_VERSION);
    }

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_TRIPS_TABLE = "CREATE TABLE " + Constants.TABLE_TRIPS + "("
                + Constants.COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + Constants.COLUMN_FIREBASE_KEY + " TEXT,"
                + Constants.COLUMN_DESTINATION + " TEXT NOT NULL,"
                + Constants.COLUMN_START_DATE + " TEXT,"
                + Constants.COLUMN_END_DATE + " TEXT,"
                + Constants.COLUMN_BUDGET + " REAL,"
                + Constants.COLUMN_SPENT + " REAL DEFAULT 0,"
                + Constants.COLUMN_TRIP_TYPE + " TEXT,"
                + Constants.COLUMN_NOTES + " TEXT,"
                + Constants.COLUMN_STATUS + " TEXT,"
                + Constants.COLUMN_IMAGE_URL + " TEXT,"
                + Constants.COLUMN_CREATED_AT + " INTEGER"
                + ")";
        db.execSQL(CREATE_TRIPS_TABLE);

        String SQL_CREATE_ITINERARY_TABLE =
                "CREATE TABLE " + TABLE_ITINERARY + " (" +
                        Constants.COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                        COLUMN_TRIP_ID + " INTEGER," +
                        COLUMN_ITIN_DATE + " TEXT," +
                        COLUMN_ITIN_TIME + " TEXT," +
                        COLUMN_ITIN_ACTIVITY + " TEXT," +
                        COLUMN_ITIN_LOCATION + " TEXT," +
                        COLUMN_ITIN_NOTES + " TEXT," +
                        " FOREIGN KEY (" + COLUMN_TRIP_ID + ") REFERENCES " +
                        Constants.TABLE_TRIPS + "(" + Constants.COLUMN_ID + "))";
        db.execSQL(SQL_CREATE_ITINERARY_TABLE);

        String SQL_CREATE_EXPENSE_TABLE =
                "CREATE TABLE " + TABLE_EXPENSES + " (" +
                        Constants.COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                        COLUMN_TRIP_ID + " INTEGER," +
                        COLUMN_EXP_TYPE + " TEXT," +
                        COLUMN_EXP_DESC + " TEXT," +
                        COLUMN_EXP_DATE + " TEXT," +
                        COLUMN_EXP_PRICE + " REAL," +
                        " FOREIGN KEY (" + COLUMN_TRIP_ID + ") REFERENCES " +
                        Constants.TABLE_TRIPS + "(" + Constants.COLUMN_ID + "))";
        db.execSQL(SQL_CREATE_EXPENSE_TABLE);

        String SQL_CREATE_PACKING_TABLE =
                "CREATE TABLE " + TABLE_PACKING + " (" +
                        Constants.COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                        COLUMN_TRIP_ID + " INTEGER," +
                        COLUMN_PACK_CATEGORY + " TEXT," +
                        COLUMN_PACK_ITEM_NAME + " TEXT," +
                        COLUMN_PACK_IS_PACKED + " INTEGER DEFAULT 0," +
                        " FOREIGN KEY (" + COLUMN_TRIP_ID + ") REFERENCES " +
                        Constants.TABLE_TRIPS + "(" + Constants.COLUMN_ID + "))";
        db.execSQL(SQL_CREATE_PACKING_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + Constants.TABLE_TRIPS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ITINERARY);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EXPENSES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PACKING);
        onCreate(db);
    }

    public long addTrip(Trip trip) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(Constants.COLUMN_DESTINATION, trip.getDestination());
        values.put(Constants.COLUMN_START_DATE, trip.getStartDate());
        values.put(Constants.COLUMN_END_DATE, trip.getEndDate());
        values.put(Constants.COLUMN_BUDGET, trip.getBudget());
        values.put(Constants.COLUMN_SPENT, trip.getSpent());
        values.put(Constants.COLUMN_TRIP_TYPE, trip.getTripType());
        values.put(Constants.COLUMN_NOTES, trip.getNotes());
        values.put(Constants.COLUMN_STATUS, trip.getStatus());
        values.put(Constants.COLUMN_IMAGE_URL, trip.getImageUrl());
        values.put(Constants.COLUMN_CREATED_AT, trip.getCreatedAt());

        long id = db.insert(Constants.TABLE_TRIPS, null, values);
        return id;
    }

    public List<Trip> getAllTrips() {
        List<Trip> tripList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + Constants.TABLE_TRIPS +
                " ORDER BY " + Constants.COLUMN_CREATED_AT + " DESC";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                Trip trip = new Trip();
                trip.setId(cursor.getLong(cursor.getColumnIndexOrThrow(Constants.COLUMN_ID)));
                trip.setDestination(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COLUMN_DESTINATION)));
                trip.setStartDate(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COLUMN_START_DATE)));
                trip.setEndDate(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COLUMN_END_DATE)));
                trip.setBudget(cursor.getDouble(cursor.getColumnIndexOrThrow(Constants.COLUMN_BUDGET)));
                trip.setSpent(cursor.getDouble(cursor.getColumnIndexOrThrow(Constants.COLUMN_SPENT)));
                trip.setTripType(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COLUMN_TRIP_TYPE)));
                trip.setNotes(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COLUMN_NOTES)));
                trip.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COLUMN_STATUS)));
                trip.setImageUrl(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COLUMN_IMAGE_URL)));
                trip.setCreatedAt(cursor.getLong(cursor.getColumnIndexOrThrow(Constants.COLUMN_CREATED_AT)));

                tripList.add(trip);
            } while (cursor.moveToNext());
        }

        cursor.close();
        return tripList;
    }

    public Trip getTripById(long id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(Constants.TABLE_TRIPS, null,
                Constants.COLUMN_ID + "=?",
                new String[]{String.valueOf(id)},
                null, null, null);

        Trip trip = null;
        if (cursor != null && cursor.moveToFirst()) {
            trip = new Trip();
            trip.setId(cursor.getLong(cursor.getColumnIndexOrThrow(Constants.COLUMN_ID)));
            trip.setDestination(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COLUMN_DESTINATION)));
            trip.setStartDate(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COLUMN_START_DATE)));
            trip.setEndDate(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COLUMN_END_DATE)));
            trip.setBudget(cursor.getDouble(cursor.getColumnIndexOrThrow(Constants.COLUMN_BUDGET)));
            trip.setSpent(cursor.getDouble(cursor.getColumnIndexOrThrow(Constants.COLUMN_SPENT)));
            trip.setTripType(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COLUMN_TRIP_TYPE)));
            trip.setNotes(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COLUMN_NOTES)));
            trip.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COLUMN_STATUS)));
            trip.setImageUrl(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COLUMN_IMAGE_URL)));
            trip.setCreatedAt(cursor.getLong(cursor.getColumnIndexOrThrow(Constants.COLUMN_CREATED_AT)));
            cursor.close();
        }

        return trip;
    }

    public int updateTrip(Trip trip) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(Constants.COLUMN_DESTINATION, trip.getDestination());
        values.put(Constants.COLUMN_START_DATE, trip.getStartDate());
        values.put(Constants.COLUMN_END_DATE, trip.getEndDate());
        values.put(Constants.COLUMN_BUDGET, trip.getBudget());
        values.put(Constants.COLUMN_SPENT, trip.getSpent());
        values.put(Constants.COLUMN_TRIP_TYPE, trip.getTripType());
        values.put(Constants.COLUMN_NOTES, trip.getNotes());
        values.put(Constants.COLUMN_STATUS, trip.getStatus());
        values.put(Constants.COLUMN_IMAGE_URL, trip.getImageUrl());

        int result = db.update(Constants.TABLE_TRIPS, values,
                Constants.COLUMN_ID + "=?",
                new String[]{String.valueOf(trip.getId())});
        return result;
    }

    public void updateTripSpent(long tripId, double totalSpent) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(Constants.COLUMN_SPENT, totalSpent);

        db.update(Constants.TABLE_TRIPS, values,
                Constants.COLUMN_ID + "=?",
                new String[]{String.valueOf(tripId)});
    }

    public void deleteTrip(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(Constants.TABLE_TRIPS,
                Constants.COLUMN_ID + "=?",
                new String[]{String.valueOf(id)});
    }

    public int getTotalTripsCount() {
        String countQuery = "SELECT * FROM " + Constants.TABLE_TRIPS;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(countQuery, null);
        int count = cursor.getCount();
        cursor.close();
        return count;
    }

    public int getUpcomingTripsCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(Constants.TABLE_TRIPS, null,
                Constants.COLUMN_STATUS + "=?",
                new String[]{Constants.STATUS_UPCOMING},
                null, null, null);
        int count = cursor.getCount();
        cursor.close();
        return count;
    }

    public double getTotalSpent() {
        double totalSpent = 0;
        String selectQuery = "SELECT SUM(" + Constants.COLUMN_SPENT + ") as total FROM " + Constants.TABLE_TRIPS;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            totalSpent = cursor.getDouble(0);
        }
        cursor.close();
        return totalSpent;
    }

    public double getTotalBudget() {
        double totalBudget = 0;
        String selectQuery = "SELECT SUM(" + Constants.COLUMN_BUDGET + ") as total FROM " + Constants.TABLE_TRIPS;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            totalBudget = cursor.getDouble(0);
        }
        cursor.close();
        return totalBudget;
    }

    public int getCountriesVisitedCount() {
        java.util.HashSet<String> countries = new java.util.HashSet<>();
        String selectQuery = "SELECT " + Constants.COLUMN_DESTINATION + " FROM " + Constants.TABLE_TRIPS;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                String destination = cursor.getString(0);
                if (destination.contains(",")) {
                    String country = destination.split(",")[1].trim();
                    countries.add(country);
                }
            } while (cursor.moveToNext());
        }
        cursor.close();
        return countries.size();
    }

    public List<CategorySpending> getSpendingByCategory() {
        List<CategorySpending> spendingList = new ArrayList<>();
        String selectQuery = "SELECT " + COLUMN_EXP_TYPE + ", SUM(" + COLUMN_EXP_PRICE + ") as total" +
                " FROM " + TABLE_EXPENSES +
                " GROUP BY " + COLUMN_EXP_TYPE;

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                String category = cursor.getString(0);
                double total = cursor.getDouble(1);
                spendingList.add(new CategorySpending(category, total));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return spendingList;
    }

    public Cursor getAllExpensesForChart() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_EXPENSES,
                new String[]{COLUMN_EXP_DATE, COLUMN_EXP_PRICE},
                null, null, null, null, null);
    }
}