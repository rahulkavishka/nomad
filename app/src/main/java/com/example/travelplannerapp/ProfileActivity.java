package com.example.travelplannerapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.cardview.widget.CardView;
import androidx.appcompat.app.AlertDialog;
import com.google.android.material.textfield.TextInputEditText;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.example.travelplannerapp.R;
import com.example.travelplannerapp.UserProgressTracker;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvUserName, tvUserEmail, tvExplorerLevel, tvLevelProgress, tvNotificationBadge;
    private CardView cardEditProfile, cardNotifications, cardSavedPlaces;
    private SwitchCompat switchPushNotifications, switchEmailUpdates;
    private BottomNavigationView bottomNavigation;
    private SharedPreferences prefs;

    private static final String PREFS_NAME = "NomadPrefs";
    private static final String KEY_USER_NAME = "userName";
    private static final String KEY_USER_EMAIL = "userEmail";
    private static final String KEY_USER_AGE = "userAge";
    private static final String KEY_IS_REGISTERED = "isRegistered";

    private static final String KEY_PUSH_NOTIFICATIONS = "pushNotifications";
    private static final String KEY_EMAIL_UPDATES = "emailUpdates";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        initializeViews();
        loadUserData();
        setupListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUserData();
    }

    private void initializeViews() {
        tvUserName = findViewById(R.id.tvUserName);
        tvUserEmail = findViewById(R.id.tvUserEmail);
        tvExplorerLevel = findViewById(R.id.tvExplorerLevel);
        tvLevelProgress = findViewById(R.id.tvLevelProgress);
        tvNotificationBadge = findViewById(R.id.tvNotificationBadge);

        cardEditProfile = findViewById(R.id.cardEditProfile);
        cardNotifications = findViewById(R.id.cardNotifications);
        cardSavedPlaces = findViewById(R.id.cardSavedPlaces);

        switchPushNotifications = findViewById(R.id.switchPushNotifications);
        switchEmailUpdates = findViewById(R.id.switchEmailUpdates);

        bottomNavigation = findViewById(R.id.bottomNavigation);

        bottomNavigation.setSelectedItemId(R.id.nav_profile);
    }

    private void loadUserData() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        String userName = prefs.getString(KEY_USER_NAME, "Traveler");
        String userEmail = prefs.getString(KEY_USER_EMAIL, "traveler@gmail.com");
        String userAge = prefs.getString(KEY_USER_AGE, "0");

        tvUserName.setText(userName);
        tvUserEmail.setText(userEmail);

        android.util.Log.d("ProfileActivity", "Loaded Name: " + userName);
        android.util.Log.d("ProfileActivity", "Loaded Email: " + userEmail);
        android.util.Log.d("ProfileActivity", "Loaded Age: " + userAge);

        boolean pushEnabled = prefs.getBoolean(KEY_PUSH_NOTIFICATIONS, true);
        boolean emailEnabled = prefs.getBoolean(KEY_EMAIL_UPDATES, false);

        switchPushNotifications.setChecked(pushEnabled);
        switchEmailUpdates.setChecked(emailEnabled);

        int notificationCount = UserProgressTracker.getNotificationCount(this);
        if (notificationCount > 0) {
            tvNotificationBadge.setVisibility(View.VISIBLE);
            tvNotificationBadge.setText(String.valueOf(notificationCount));
        } else {
            tvNotificationBadge.setVisibility(View.GONE);
        }

        int countriesVisited = UserProgressTracker.getCountriesVisitedCount(this);
        calculateExplorerLevel(countriesVisited);
    }

    private void calculateExplorerLevel(int countriesVisited) {
        if (countriesVisited == 0) {
            tvExplorerLevel.setText("Explorer Level 1");
            tvLevelProgress.setText("Start your journey by visiting your first destination!");
            return;
        }

        int level = (countriesVisited / 5) + 1;
        int remaining = 5 - (countriesVisited % 5);

        tvExplorerLevel.setText("Explorer Level " + level);

        if (remaining == 0) {
            tvLevelProgress.setText("Congratulations! You've reached Level " + level);
        } else {
            tvLevelProgress.setText("Visit " + remaining + " more countries to reach Level " + (level + 1));
        }
    }

    private void setupListeners() {

        cardEditProfile.setOnClickListener(v -> {
            showEditProfileDialog();
        });

        cardNotifications.setOnClickListener(v -> {
            UserProgressTracker.clearNotifications(this);
            tvNotificationBadge.setVisibility(View.GONE);
            Toast.makeText(this, "Notifications cleared", Toast.LENGTH_SHORT).show();
        });

        cardSavedPlaces.setOnClickListener(v -> {
            Toast.makeText(this, "Saved Places", Toast.LENGTH_SHORT).show();
        });


        switchPushNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            SharedPreferences.Editor editor = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
            editor.putBoolean(KEY_PUSH_NOTIFICATIONS, isChecked);
            editor.apply();

            Toast.makeText(this,
                    "Push Notifications " + (isChecked ? "enabled" : "disabled"),
                    Toast.LENGTH_SHORT).show();
        });

        switchEmailUpdates.setOnCheckedChangeListener((buttonView, isChecked) -> {
            SharedPreferences.Editor editor = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
            editor.putBoolean(KEY_EMAIL_UPDATES, isChecked);
            editor.apply();

            Toast.makeText(this,
                    "Email Updates " + (isChecked ? "enabled" : "disabled"),
                    Toast.LENGTH_SHORT).show();
        });

        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                Intent intent = new Intent(ProfileActivity.this, MainActivity.class);
                startActivity(intent);
                overridePendingTransition(0, 0);
                return true;

            } else if (itemId == R.id.nav_explore) {
                Intent intent = new Intent(ProfileActivity.this, ExploreActivity.class);
                startActivity(intent);
                overridePendingTransition(0, 0);
                return true;

            } else if (itemId == R.id.nav_stats) {
                Intent statsIntent = new Intent(ProfileActivity.this, StatisticsActivity.class);
                startActivity(statsIntent);
                overridePendingTransition(0, 0);
                return true;

            } else if (itemId == R.id.nav_profile) {
                return true;
            }
            return false;
        });
    }

    private void showEditProfileDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Edit Profile");

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_edit_profile, null);
        builder.setView(view);

        TextInputEditText etEditName = view.findViewById(R.id.etEditName);
        TextInputEditText etEditEmail = view.findViewById(R.id.etEditEmail);
        TextInputEditText etEditAge = view.findViewById(R.id.etEditAge);

        etEditName.setText(prefs.getString(KEY_USER_NAME, ""));
        etEditEmail.setText(prefs.getString(KEY_USER_EMAIL, ""));
        etEditAge.setText(prefs.getString(KEY_USER_AGE, ""));

        builder.setPositiveButton("Save", (dialog, which) -> {
            String newName = etEditName.getText().toString().trim();
            String newEmail = etEditEmail.getText().toString().trim();
            String newAge = etEditAge.getText().toString().trim();

            if (newName.isEmpty() || newEmail.isEmpty() || newAge.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            } else {
                SharedPreferences.Editor editor = prefs.edit();
                editor.putString(KEY_USER_NAME, newName);
                editor.putString(KEY_USER_EMAIL, newEmail);
                editor.putString(KEY_USER_AGE, newAge);
                editor.apply();

                tvUserName.setText(newName);
                tvUserEmail.setText(newEmail);

                Toast.makeText(this, "Profile Updated!", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        builder.create().show();
    }
}
