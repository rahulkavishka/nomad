package com.example.travelplannerapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import android.view.View;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class GetUserDetailsActivity extends AppCompatActivity {

    private EditText etUserName, etUserEmail, etUserAge;
    private Button btnProceed;

    public static final String PREFS_NAME = "NomadPrefs";
    public static final String KEY_USER_NAME = "userName";
    public static final String KEY_USER_EMAIL = "userEmail";
    public static final String KEY_USER_AGE = "userAge";
    public static final String KEY_IS_REGISTERED = "isRegistered";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_get_user_details);

        View rootView = findViewById(android.R.id.content);
        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, insets) -> {
            int imeHeight = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom;

            v.setPadding(v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight(), imeHeight);

            return insets;
        });

        etUserName = findViewById(R.id.etUserName);
        etUserEmail = findViewById(R.id.etUserEmail);
        etUserAge = findViewById(R.id.etUserAge);
        btnProceed = findViewById(R.id.btnProceed);

        btnProceed.setOnClickListener(v -> saveUserDetails());
    }

    private void saveUserDetails() {
        String name = etUserName.getText().toString().trim();
        String email = etUserEmail.getText().toString().trim();
        String age = etUserAge.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty() || age.isEmpty()) {
            Toast.makeText(this, "Please fill all details", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences.Editor editor = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();

        editor.putString(KEY_USER_NAME, name);
        editor.putString(KEY_USER_EMAIL, email);
        editor.putString(KEY_USER_AGE, age);
        editor.putBoolean(KEY_IS_REGISTERED, true);
        editor.apply();

        Intent intent = new Intent(GetUserDetailsActivity.this, MainActivity.class);
        startActivity(intent);

        finish();
    }
}