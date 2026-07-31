package com.example.travelplannerapp;

import android.app.Dialog;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import android.content.Intent;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.text.NumberFormat;
import java.util.Locale;

import com.example.travelplannerapp.TripAdapter;
import com.example.travelplannerapp.DatabaseHelper;
import com.example.travelplannerapp.FirebaseHelper;
import com.example.travelplannerapp.Trip;



public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerViewTrips;
    private TripAdapter tripAdapter;
    private DatabaseHelper databaseHelper;
    private FirebaseHelper firebaseHelper;
    private TextView tvTotalTripsCount;
    private TextView tvUpcomingCount;
    private TextView tvTotalSpent;
    private FloatingActionButton fabAddTrip;
    private BottomNavigationView bottomNavigation;
    private List<Trip> tripList;

    private CardView fabOpenChat;
    private RequestQueue volleyQueue;
    private List<ChatMessage> chatMessageList;
    private ChatAdapter chatAdapter;
    private static final String OPENAI_API_URL = "https://api.openai.com/v1/chat/completions";
    private static final String OPENAI_API_KEY = BuildConfig.OPENAI_API_KEY;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initializeViews();
        setupDatabase();
        setupRecyclerView();
        setupListeners();
        loadTrips();

        volleyQueue = Volley.newRequestQueue(this);
    }

    private void initializeViews() {
        recyclerViewTrips = findViewById(R.id.recyclerViewTrips);
        tvTotalTripsCount = findViewById(R.id.tvTotalTripsCount);
        tvUpcomingCount = findViewById(R.id.tvUpcomingCount);
        tvTotalSpent = findViewById(R.id.tvTotalSpent);
        fabAddTrip = findViewById(R.id.fabAddTrip);
        bottomNavigation = findViewById(R.id.bottomNavigation);

        fabOpenChat = findViewById(R.id.fabOpenChat);

        bottomNavigation.setSelectedItemId(R.id.nav_home);
    }

    private void setupDatabase() {
        databaseHelper = DatabaseHelper.getInstance(this);
        firebaseHelper = FirebaseHelper.getInstance();
    }

    private void setupRecyclerView() {
        tripList = new ArrayList<>();
        tripAdapter = new TripAdapter(this, tripList, new TripAdapter.OnTripClickListener() {

            @Override
            public void onTripClick(Trip trip) {
                Intent intent = new Intent(MainActivity.this, TripDetailsActivity.class);
                intent.putExtra("TRIP_ID", trip.getId());
                startActivity(intent);
            }

            @Override
            public void onDeleteClick(Trip trip, int position) {
                showDeleteConfirmationDialog(trip, position);
            }
        });

        recyclerViewTrips.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewTrips.setAdapter(tripAdapter);
    }

    private void setupListeners() {
        fabAddTrip.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddTripActivity.class);
            startActivity(intent);
        });

        fabOpenChat.setOnClickListener(v -> {
            showChatDialog();
        });

        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                return true;
            } else if (itemId == R.id.nav_explore) {
                Intent exploreIntent = new Intent(MainActivity.this, ExploreActivity.class);
                startActivity(exploreIntent);
                overridePendingTransition(0, 0);
                return true;
            } else if (itemId == R.id.nav_stats) {
                Intent statsIntent = new Intent(MainActivity.this, StatisticsActivity.class);
                startActivity(statsIntent);
                overridePendingTransition(0, 0);
                return true;
            } else if (itemId == R.id.nav_profile) {
                Intent profileIntent = new Intent(MainActivity.this, ProfileActivity.class);
                startActivity(profileIntent);
                overridePendingTransition(0, 0);
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTrips();
    }

    private void loadTrips() {
        tripList = databaseHelper.getAllTrips();
        tripAdapter.updateTrips(tripList);
        updateStatistics();
        syncWithFirebase();
    }

    private void syncWithFirebase() {
        for (Trip trip : tripList) {
            if (trip.getFirebaseKey() == null || trip.getFirebaseKey().isEmpty()) {
                firebaseHelper.saveTrip(trip, new FirebaseHelper.OnCompleteListener() {
                    @Override
                    public void onSuccess() {}
                    @Override
                    public void onFailure(String error) {}
                });
            }
        }
    }

    private void updateStatistics() {
        int totalTrips = databaseHelper.getTotalTripsCount();
        tvTotalTripsCount.setText(String.valueOf(totalTrips));

        int upcomingTrips = databaseHelper.getUpcomingTripsCount();
        tvUpcomingCount.setText(String.valueOf(upcomingTrips));

        double totalSpent = databaseHelper.getTotalSpent();
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.US);
        currencyFormat.setMaximumFractionDigits(0);
        tvTotalSpent.setText(currencyFormat.format(totalSpent));
    }

    private void showDeleteConfirmationDialog(Trip trip, int position) {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Delete Trip")
                .setMessage("Are you sure you want to delete this trip to " + trip.getDestination() + "?")
                .setPositiveButton("Delete", (dialog, which) -> deleteTrip(trip, position))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteTrip(Trip trip, int position) {
        databaseHelper.deleteTrip(trip.getId());
        tripAdapter.removeTrip(position);
        updateStatistics();

        if (trip.getFirebaseKey() != null && !trip.getFirebaseKey().isEmpty()) {
            firebaseHelper.deleteTrip(trip.getFirebaseKey(), new FirebaseHelper.OnCompleteListener() {
                @Override
                public void onSuccess() {}
                @Override
                public void onFailure(String error) {}
            });
        }
        Toast.makeText(this, "Trip deleted successfully", Toast.LENGTH_SHORT).show();
    }

    private void showChatDialog() {
        final Dialog dialog = new Dialog(this, R.style.Theme_Nomad_ChatDialog);
        dialog.setContentView(R.layout.dialog_chatbot);

        ImageView ivCloseChat = dialog.findViewById(R.id.ivCloseChat);
        RecyclerView rvChatMessages = dialog.findViewById(R.id.rvChatMessages);
        EditText etChatMessage = dialog.findViewById(R.id.etChatMessage);
        ImageButton btnSendMessage = dialog.findViewById(R.id.btnSendMessage);

        chatMessageList = new ArrayList<>();
        chatAdapter = new ChatAdapter(chatMessageList);

        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        rvChatMessages.setLayoutManager(layoutManager);
        rvChatMessages.setAdapter(chatAdapter);

        chatMessageList.add(new ChatMessage("Hi! I'm Nora. How can I help you plan your trip?", ChatMessage.TYPE_BOT));
        chatAdapter.notifyItemInserted(0);

        ivCloseChat.setOnClickListener(v -> dialog.dismiss());

        btnSendMessage.setOnClickListener(v -> {
            String userMessage = etChatMessage.getText().toString().trim();
            if (!userMessage.isEmpty()) {
                chatMessageList.add(new ChatMessage(userMessage, ChatMessage.TYPE_USER));
                chatAdapter.notifyItemInserted(chatMessageList.size() - 1);
                rvChatMessages.scrollToPosition(chatMessageList.size() - 1);
                etChatMessage.setText("");
                callOpenAIApi(userMessage, rvChatMessages);
            }
        });

        dialog.show();
    }

    private void callOpenAIApi(String userMessage, RecyclerView rvChatMessages) {
        chatMessageList.add(new ChatMessage("...", ChatMessage.TYPE_BOT));
        chatAdapter.notifyItemInserted(chatMessageList.size() - 1);
        rvChatMessages.scrollToPosition(chatMessageList.size() - 1);

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("model", "gpt-3.5-turbo");
            JSONArray messagesArray = new JSONArray();
            JSONObject systemMessage = new JSONObject();
            systemMessage.put("role", "system");
            systemMessage.put("content", "You are a helpful travel planning assistant for an app called Nomad. Be concise.");
            messagesArray.put(systemMessage);
            JSONObject userMsg = new JSONObject();
            userMsg.put("role", "user");
            userMsg.put("content", userMessage);
            messagesArray.put(userMsg);
            jsonBody.put("messages", messagesArray);
            jsonBody.put("max_tokens", 150);
        } catch (JSONException e) {
            Log.e("Chatbot", "JSON Error: " + e.getMessage());
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, OPENAI_API_URL, jsonBody,
                response -> {
                    try {
                        String botReply = response.getJSONArray("choices")
                                .getJSONObject(0)
                                .getJSONObject("message")
                                .getString("content");

                        chatMessageList.remove(chatMessageList.size() - 1);
                        chatMessageList.add(new ChatMessage(botReply.trim(), ChatMessage.TYPE_BOT));
                        chatAdapter.notifyDataSetChanged();
                        rvChatMessages.scrollToPosition(chatMessageList.size() - 1);
                    } catch (JSONException e) {
                        Log.e("Chatbot", "API Response Parse Error: " + e.getMessage());
                        handleChatError(rvChatMessages);
                    }
                },
                error -> {
                    Log.e("Chatbot", "Volley Error: " + error.toString());
                    handleChatError(rvChatMessages);
                }) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json");
                headers.put("Authorization", "Bearer " + OPENAI_API_KEY);
                return headers;
            }
        };

        volleyQueue.add(request);
    }

    private void handleChatError(RecyclerView rvChatMessages) {
        chatMessageList.remove(chatMessageList.size() - 1);
        chatMessageList.add(new ChatMessage("Sorry, I'm having trouble connecting.", ChatMessage.TYPE_BOT));
        chatAdapter.notifyDataSetChanged();
        rvChatMessages.scrollToPosition(chatMessageList.size() - 1);
    }
}