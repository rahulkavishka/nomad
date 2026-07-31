package com.example.travelplannerapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = getSharedPreferences(GetUserDetailsActivity.PREFS_NAME, MODE_PRIVATE);

        boolean isRegistered = prefs.getBoolean(GetUserDetailsActivity.KEY_IS_REGISTERED, false);

        if (isRegistered) {
            Intent intent = new Intent(SplashActivity.this, MainActivity.class);
            startActivity(intent);
        } else {
            Intent intent = new Intent(SplashActivity.this, GetUserDetailsActivity.class);
            startActivity(intent);
        }

        finish();
    }
}