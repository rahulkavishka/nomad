package com.example.travelplannerapp;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.Set;

public class UserProgressTracker {

    private static final String PREFS_NAME = "NomadPrefs";
    private static final String KEY_VISITED_DESTINATIONS = "visitedDestinations";
    private static final String KEY_COUNTRIES_VISITED = "countriesVisited";
    private static final String KEY_NOTIFICATION_COUNT = "notificationCount";

    /**
     * Mark a destination as visited
     */
    public static void markDestinationVisited(Context context, String destinationName, String country) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        Set<String> visitedDestinations = new HashSet<>(
                prefs.getStringSet(KEY_VISITED_DESTINATIONS, new HashSet<>())
        );

        boolean isNewCountry = visitedDestinations.add(country);

        if (isNewCountry) {
            SharedPreferences.Editor editor = prefs.edit();
            editor.putStringSet(KEY_VISITED_DESTINATIONS, visitedDestinations);
            editor.putInt(KEY_COUNTRIES_VISITED, visitedDestinations.size());
            editor.apply();

            addNotification(context, "New country visited: " + country + "!");
        }
    }

    /**
     * Get count of countries visited
     */
    public static int getCountriesVisitedCount(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(KEY_COUNTRIES_VISITED, 0);
    }

    /**
     * Add a notification
     */
    public static void addNotification(Context context, String message) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        int currentCount = prefs.getInt(KEY_NOTIFICATION_COUNT, 0);

        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt(KEY_NOTIFICATION_COUNT, currentCount + 1);
        editor.apply();
    }

    /**
     * Clear notifications
     */
    public static void clearNotifications(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt(KEY_NOTIFICATION_COUNT, 0);
        editor.apply();
    }

    /**
     * Get notification count
     */
    public static int getNotificationCount(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(KEY_NOTIFICATION_COUNT, 0);
    }
}