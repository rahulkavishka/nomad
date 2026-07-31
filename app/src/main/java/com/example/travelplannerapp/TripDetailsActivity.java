package com.example.travelplannerapp;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import android.content.Intent;

import com.example.travelplannerapp.DatabaseHelper;
import com.example.travelplannerapp.Trip;


public class TripDetailsActivity extends AppCompatActivity {

    private TextView tvDetailDestination, tvDetailDates;
    private ImageView ivBackButton, imgTripHeader;
    private long tripId;

    private DatabaseHelper dbHelper;

    private TabLayout tabLayout;
    private ViewPager2 viewPager;
    private ViewPagerAdapter viewPagerAdapter;

    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trip_details);

        tvDetailDestination = findViewById(R.id.tv_destination_name);
        tvDetailDates = findViewById(R.id.tvDetailDates);
        imgTripHeader = findViewById(R.id.imgTripHeader);
        ivBackButton = findViewById(R.id.ivBackButton);

        tabLayout = findViewById(R.id.tabLayout);
        viewPager = findViewById(R.id.viewPager);

        bottomNavigation = findViewById(R.id.bottomNavigation);

        dbHelper = DatabaseHelper.getInstance(this);

        ivBackButton.setOnClickListener(v -> {
            finish();
        });

        tripId = getIntent().getLongExtra("TRIP_ID", -1);
        if (tripId == -1) {
            Toast.makeText(this, "Error: No trip ID found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadTripDetails();

        setupTabs();

        setupBottomNavigation();
    }

    private void setupTabs() {
        viewPagerAdapter = new ViewPagerAdapter(this, tripId);

        viewPager.setAdapter(viewPagerAdapter);

        new TabLayoutMediator(tabLayout, viewPager,
                (tab, position) -> {
                    switch (position) {
                        case 0:
                            tab.setText("Itinerary");
                            break;
                        case 1:
                            tab.setText("Expenses");
                            break;
                        case 2:
                            tab.setText("Packing");
                            break;
                        case 3:
                            tab.setText("Weather");
                            break;
                    }
                }
        ).attach();
    }

    private void loadTripDetails() {

        Trip trip = dbHelper.getTripById(tripId);

        if (trip != null) {
            tvDetailDestination.setText(trip.getDestination());
            tvDetailDates.setText(trip.getFormattedDateRange());

            Glide.with(this)
                    .load(trip.getImageUrl())
                    .placeholder(R.drawable.ic_destination_placeholder)
                    .error(R.drawable.ic_destination_placeholder)
                    .into(imgTripHeader);
        } else {
            Toast.makeText(this, "Error: Trip not found in database", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupBottomNavigation() {
        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                Intent intent = new Intent(TripDetailsActivity.this, MainActivity.class);
                startActivity(intent);
                overridePendingTransition(0, 0);
                return true;

            } else if (itemId == R.id.nav_explore) {
                Intent intent = new Intent(TripDetailsActivity.this, ExploreActivity.class);
                startActivity(intent);
                overridePendingTransition(0, 0);
                return true;

            } else if (itemId == R.id.nav_stats) {
                Intent statsIntent = new Intent(TripDetailsActivity.this, StatisticsActivity.class);
                startActivity(statsIntent);
                overridePendingTransition(0, 0);
                return true;

            } else if (itemId == R.id.nav_profile) {
                Intent intent = new Intent(TripDetailsActivity.this, ProfileActivity.class);
                startActivity(intent);
                overridePendingTransition(0, 0);
                return true;
            }
            return false;
        });
    }

}