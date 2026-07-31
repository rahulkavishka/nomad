package com.example.travelplannerapp;

import android.content.Intent;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.common.api.Status;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.api.model.Place;

import com.google.android.libraries.places.api.net.FetchPlaceRequest;
import com.google.android.libraries.places.api.net.FindAutocompletePredictionsRequest;
import com.google.android.libraries.places.api.net.PlacesClient;

import com.google.android.libraries.places.widget.AutocompleteSupportFragment;
import com.google.android.libraries.places.widget.listener.PlaceSelectionListener;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class MapPickerActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private Marker selectedMarker;
    private String selectedPlaceName;
    private LatLng selectedLatLng;
    private Geocoder geocoder;
    private PlacesClient placesClient;

    public static final String RESULT_PLACE_NAME = "resultPlaceName";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map_picker);

        Button btnSelectLocation = findViewById(R.id.btnSelectLocation);
        geocoder = new Geocoder(this, Locale.getDefault());

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);

        if (!Places.isInitialized()) {
            Places.initialize(getApplicationContext(), BuildConfig.MAPS_API_KEY);
        }
        placesClient = Places.createClient(this);

        AutocompleteSupportFragment autocompleteFragment = (AutocompleteSupportFragment)
                getSupportFragmentManager().findFragmentById(R.id.autocomplete_fragment_map);

        autocompleteFragment.setPlaceFields(Arrays.asList(Place.Field.ID, Place.Field.NAME, Place.Field.LAT_LNG));
        autocompleteFragment.setHint("Search a place");

        autocompleteFragment.setOnPlaceSelectedListener(new PlaceSelectionListener() {
            @Override
            public void onPlaceSelected(@NonNull Place place) {
                selectedPlaceName = place.getName();
                selectedLatLng = place.getLatLng();

                if (selectedLatLng != null) {
                    if (selectedMarker != null) {
                        selectedMarker.remove();
                    }
                    selectedMarker = mMap.addMarker(new MarkerOptions().position(selectedLatLng).title(selectedPlaceName));
                    mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(selectedLatLng, 15));
                }
            }

            @Override
            public void onError(@NonNull Status status) {
                Log.e("MapPicker", "An error occurred: " + status);
                Toast.makeText(MapPickerActivity.this, "Error: " + status.getStatusMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        btnSelectLocation.setOnClickListener(v -> {
            if (selectedPlaceName == null) {
                Toast.makeText(this, "Please select a location first", Toast.LENGTH_SHORT).show();
            } else {
                Intent resultIntent = new Intent();
                resultIntent.putExtra(RESULT_PLACE_NAME, selectedPlaceName);
                setResult(RESULT_OK, resultIntent);
                finish();
            }
        });
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        String locationName = getIntent().getStringExtra("LOCATION_NAME");
        if (locationName == null || locationName.isEmpty()) {
            locationName = "Paris";
        }

        findAndMoveToLocation(locationName);

        mMap.setOnMapClickListener(latLng -> {
            selectedLatLng = latLng;
            getAddressFromLatLng(latLng);
        });
    }

    private void findAndMoveToLocation(String locationName) {
        FindAutocompletePredictionsRequest request = FindAutocompletePredictionsRequest.builder()
                .setQuery(locationName)
                .build();

        placesClient.findAutocompletePredictions(request).addOnSuccessListener(response -> {
            if (response.getAutocompletePredictions().isEmpty()) {
                Log.e("MapPicker", "Places API found no results for: " + locationName);
                moveToDefaultLocation();
                return;
            }

            String placeId = response.getAutocompletePredictions().get(0).getPlaceId();
            List<Place.Field> placeFields = Arrays.asList(Place.Field.LAT_LNG, Place.Field.NAME);

            FetchPlaceRequest fetchRequest = FetchPlaceRequest.builder(placeId, placeFields).build();

            placesClient.fetchPlace(fetchRequest).addOnSuccessListener(fetchResponse -> {
                Place place = fetchResponse.getPlace();
                LatLng location = place.getLatLng();
                selectedPlaceName = place.getName();
                selectedLatLng = location;

                if (location != null) {
                    selectedMarker = mMap.addMarker(new MarkerOptions().position(location).title(selectedPlaceName));
                    mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(location, 12));
                } else {
                    moveToDefaultLocation();
                }
            }).addOnFailureListener(e -> {
                Log.e("MapPicker", "Failed to fetch place details: " + e.getMessage());
                moveToDefaultLocation();
            });
        }).addOnFailureListener(e -> {
            Log.e("MapPicker", "Failed to find predictions: " + e.getMessage());
            moveToDefaultLocation();
        });
    }

    private void moveToDefaultLocation() {
        LatLng defaultLocation = new LatLng(48.8566, 2.3522);
        selectedPlaceName = "Paris, France";
        selectedMarker = mMap.addMarker(new MarkerOptions().position(defaultLocation).title(selectedPlaceName));
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 12));
    }


    private void getAddressFromLatLng(LatLng latLng) {
        try {
            List<Address> addresses = geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1);
            if (addresses != null && !addresses.isEmpty()) {
                Address address = addresses.get(0);
                selectedPlaceName = address.getFeatureName();
                if (selectedPlaceName == null) {
                    selectedPlaceName = address.getAddressLine(0);
                }
            } else {
                selectedPlaceName = "Selected Location";
            }
        } catch (IOException e) {
            selectedPlaceName = "Lat: " + String.format("%.2f", latLng.latitude) + ", Lng: " + String.format("%.2f", latLng.longitude);
            Log.e("MapPicker", "Geocoder failed", e);
        }

        if (selectedMarker != null) {
            selectedMarker.remove();
        }
        selectedMarker = mMap.addMarker(new MarkerOptions().position(latLng).title(selectedPlaceName));
        mMap.animateCamera(CameraUpdateFactory.newLatLng(latLng));
    }
}