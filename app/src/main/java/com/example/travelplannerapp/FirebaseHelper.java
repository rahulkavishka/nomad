package com.example.travelplannerapp;

import androidx.annotation.NonNull;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.example.travelplannerapp.DestinationExplore;
import com.example.travelplannerapp.Destination;
import com.example.travelplannerapp.Trip;
import com.example.travelplannerapp.Constants;

import java.util.ArrayList;
import java.util.List;

public class FirebaseHelper {

    private static FirebaseHelper instance;
    private DatabaseReference databaseReference;

    private FirebaseHelper() {
        FirebaseDatabase database = FirebaseDatabase.getInstance("https://nomad-57810-default-rtdb.asia-southeast1.firebasedatabase.app/");
        databaseReference = database.getReference();
    }

    public static synchronized FirebaseHelper getInstance() {
        if (instance == null) {
            instance = new FirebaseHelper();
        }
        return instance;
    }

    public String saveTrip(Trip trip, OnCompleteListener listener) {
        String key = databaseReference.child(Constants.FIREBASE_TRIPS).push().getKey();
        if (key != null) {
            trip.setFirebaseKey(key);
            databaseReference.child(Constants.FIREBASE_TRIPS).child(key).setValue(trip)
                    .addOnSuccessListener(aVoid -> listener.onSuccess())
                    .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
        }
        return key;
    }

    public void getAllTrips(OnTripsLoadedListener listener) {
        databaseReference.child(Constants.FIREBASE_TRIPS)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        List<Trip> trips = new ArrayList<>();
                        for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                            Trip trip = dataSnapshot.getValue(Trip.class);
                            if (trip != null) {
                                trips.add(trip);
                            }
                        }
                        listener.onTripsLoaded(trips);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        listener.onError(error.getMessage());
                    }
                });
    }

    public void updateTrip(String tripId, Trip trip, OnCompleteListener listener) {
        databaseReference.child(Constants.FIREBASE_TRIPS).child(tripId).setValue(trip)
                .addOnSuccessListener(aVoid -> listener.onSuccess())
                .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }

    public void deleteTrip(String tripId, OnCompleteListener listener) {
        databaseReference.child(Constants.FIREBASE_TRIPS).child(tripId).removeValue()
                .addOnSuccessListener(aVoid -> listener.onSuccess())
                .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }

    public void getAllDestinations(OnDestinationsLoadedListener listener) {
        databaseReference.child(Constants.FIREBASE_DESTINATIONS)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        List<Destination> destinations = new ArrayList<>();
                        for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                            Destination destination = dataSnapshot.getValue(Destination.class);
                            if (destination != null) {
                                destinations.add(destination);
                            }
                        }
                        listener.onDestinationsLoaded(destinations);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        listener.onError(error.getMessage());
                    }
                });
    }

    public void saveDestination(Destination destination, OnCompleteListener listener) {
        String key = databaseReference.child(Constants.FIREBASE_DESTINATIONS).push().getKey();
        if (key != null) {
            databaseReference.child(Constants.FIREBASE_DESTINATIONS).child(key).setValue(destination)
                    .addOnSuccessListener(aVoid -> listener.onSuccess())
                    .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
        }
    }

    public void getDestinationByName(String name, OnDestinationLoadedListener listener) {
        android.util.Log.d("FirebaseHelper", "Searching for destination: " + name);

        databaseReference.child(Constants.FIREBASE_DESTINATIONS)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        android.util.Log.d("FirebaseHelper", "Destinations count: " + snapshot.getChildrenCount());

                        if (snapshot.exists()) {
                            for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                                Destination destination = dataSnapshot.getValue(Destination.class);
                                if (destination != null) {
                                    android.util.Log.d("FirebaseHelper", "Checking: " + destination.getName());

                                    if (destination.getName().equalsIgnoreCase(name)) {
                                        android.util.Log.d("FirebaseHelper", "Match found!");
                                        listener.onDestinationLoaded(destination);
                                        return;
                                    }
                                }
                            }
                        }
                        android.util.Log.d("FirebaseHelper", "No match found");
                        listener.onDestinationNotFound();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        android.util.Log.e("FirebaseHelper", "Error: " + error.getMessage());
                        listener.onError(error.getMessage());
                    }
                });
    }

    public void getDestinations(OnExploreDestinationsLoadedListener listener) {
        databaseReference.child("destinations")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        List<DestinationExplore> destinations = new ArrayList<>();
                        for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                            DestinationExplore destination = dataSnapshot.getValue(DestinationExplore.class);
                            if (destination != null) {
                                destinations.add(destination);
                            }
                        }
                        android.util.Log.d("FirebaseHelper", "Loaded " + destinations.size() + " destinations");

                        listener.onExploreDestinationsLoaded(destinations);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        android.util.Log.e("FirebaseHelper", "Error: " + error.getMessage());
                        listener.onError(error.getMessage());
                    }
                });
    }

    public interface OnCompleteListener {
        void onSuccess();
        void onFailure(String error);
    }

    public interface OnTripsLoadedListener {
        void onTripsLoaded(List<Trip> trips);
        void onError(String error);
    }

    public interface OnExploreDestinationsLoadedListener {
        void onExploreDestinationsLoaded(List<DestinationExplore> destinations);
        void onError(String error);
    }

    public interface OnDestinationsLoadedListener {
        void onDestinationsLoaded(List<Destination> destinations);
        void onError(String error);
    }

    public interface OnDestinationLoadedListener {
        void onDestinationLoaded(Destination destination);
        void onDestinationNotFound();
        void onError(String error);
    }

}