package com.example.travelplannerapp;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.example.travelplannerapp.R;
import com.example.travelplannerapp.DestinationAdapter;
import com.example.travelplannerapp.DatabaseHelper;
import com.example.travelplannerapp.FirebaseHelper;
import com.example.travelplannerapp.Destination;
import com.example.travelplannerapp.Trip;
import com.example.travelplannerapp.Constants;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AddTripActivity extends AppCompatActivity {

    private AutoCompleteTextView etDestination;
    private TextInputEditText etStartDate, etEndDate, etBudget, etNotes;
    private Button btnSolo, btnCouple, btnFamily, btnFriends, btnBusiness, btnGroup;
    private Button btnSaveTrip;
    private ImageView ivBack;

    private DatabaseHelper databaseHelper;
    private FirebaseHelper firebaseHelper;

    private String selectedTripType = "";
    private String selectedDestinationImageUrl = "";
    private Calendar startDateCalendar = Calendar.getInstance();
    private Calendar endDateCalendar = Calendar.getInstance();
    private SimpleDateFormat dateFormatter = new SimpleDateFormat("MM/dd/yyyy", Locale.US);

    private DestinationAdapter destinationAdapter;
    private List<Destination> destinationList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_trip);

        initializeViews();
        setupDatabase();
        loadDestinationsFromFirebase();
        setupListeners();
    }

    private void initializeViews() {
        etDestination = findViewById(R.id.etDestination);
        etStartDate = findViewById(R.id.etStartDate);
        etEndDate = findViewById(R.id.etEndDate);
        etBudget = findViewById(R.id.etBudget);
        etNotes = findViewById(R.id.etNotes);

        btnSolo = findViewById(R.id.btnSolo);
        btnCouple = findViewById(R.id.btnCouple);
        btnFamily = findViewById(R.id.btnFamily);
        btnFriends = findViewById(R.id.btnFriends);
        btnBusiness = findViewById(R.id.btnBusiness);
        btnGroup = findViewById(R.id.btnGroup);

        btnSaveTrip = findViewById(R.id.btnSaveTrip);
        ivBack = findViewById(R.id.ivBack);

        destinationList = new ArrayList<>();
    }

    private void setupDatabase() {
        databaseHelper = DatabaseHelper.getInstance(this);
        firebaseHelper = FirebaseHelper.getInstance();
    }

    private void loadDestinationsFromFirebase() {
        android.util.Log.d("AddTrip", "Loading destinations from Firebase...");

        firebaseHelper.getAllDestinations(new FirebaseHelper.OnDestinationsLoadedListener() {
            @Override
            public void onDestinationsLoaded(List<Destination> destinations) {
                android.util.Log.d("AddTrip", "Loaded " + destinations.size() + " destinations");

                destinationList.clear();
                destinationList.addAll(destinations);

                destinationAdapter = new DestinationAdapter(AddTripActivity.this, destinationList);
                etDestination.setAdapter(destinationAdapter);

                etDestination.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                    @Override
                    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                        Destination selectedDestination = (Destination) parent.getItemAtPosition(position);
                        selectedDestinationImageUrl = selectedDestination.getImageUrl();
                        android.util.Log.d("AddTrip", "Selected destination: " + selectedDestination.getName() +
                                " | Image: " + selectedDestinationImageUrl);
                    }
                });
            }

            @Override
            public void onError(String error) {
                android.util.Log.e("AddTrip", "Error loading destinations: " + error);
                Toast.makeText(AddTripActivity.this,
                        "Could not load destinations",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupListeners() {
        ivBack.setOnClickListener(v -> finish());

        etStartDate.setOnClickListener(v -> showDatePicker(true));
        etEndDate.setOnClickListener(v -> showDatePicker(false));

        View.OnClickListener tripTypeListener = v -> {
            resetTripTypeButtons();
            v.setSelected(true);
            ((Button) v).setBackgroundColor(getColor(R.color.blue_primary));
            ((Button) v).setTextColor(getColor(R.color.text_white));

            if (v.getId() == R.id.btnSolo) {
                selectedTripType = Constants.TYPE_SOLO;
            } else if (v.getId() == R.id.btnCouple) {
                selectedTripType = Constants.TYPE_COUPLE;
            } else if (v.getId() == R.id.btnFamily) {
                selectedTripType = Constants.TYPE_FAMILY;
            } else if (v.getId() == R.id.btnFriends) {
                selectedTripType = Constants.TYPE_FRIENDS;
            } else if (v.getId() == R.id.btnBusiness) {
                selectedTripType = Constants.TYPE_BUSINESS;
            } else if (v.getId() == R.id.btnGroup) {
                selectedTripType = Constants.TYPE_GROUP;
            }
        };

        btnSolo.setOnClickListener(tripTypeListener);
        btnCouple.setOnClickListener(tripTypeListener);
        btnFamily.setOnClickListener(tripTypeListener);
        btnFriends.setOnClickListener(tripTypeListener);
        btnBusiness.setOnClickListener(tripTypeListener);
        btnGroup.setOnClickListener(tripTypeListener);

        btnSaveTrip.setOnClickListener(v -> saveTrip());
    }

    private void showDatePicker(boolean isStartDate) {
        Calendar calendar = isStartDate ? startDateCalendar : endDateCalendar;

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(Calendar.YEAR, year);
                    calendar.set(Calendar.MONTH, month);
                    calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);

                    String formattedDate = dateFormatter.format(calendar.getTime());
                    if (isStartDate) {
                        etStartDate.setText(formattedDate);
                    } else {
                        etEndDate.setText(formattedDate);
                    }
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        datePickerDialog.show();
    }

    private void resetTripTypeButtons() {
        Button[] buttons = {btnSolo, btnCouple, btnFamily, btnFriends, btnBusiness, btnGroup};
        for (Button button : buttons) {
            button.setSelected(false);
            button.setBackgroundColor(getColor(R.color.white));
            button.setTextColor(getColor(R.color.blue_primary));
        }
    }

    private void saveTrip() {
        String destination = etDestination.getText().toString().trim();
        String startDate = etStartDate.getText().toString().trim();
        String endDate = etEndDate.getText().toString().trim();
        String budgetStr = etBudget.getText().toString().trim();
        String notes = etNotes.getText().toString().trim();

        if (destination.isEmpty()) {
            etDestination.setError("Please enter destination");
            etDestination.requestFocus();
            return;
        }

        if (startDate.isEmpty()) {
            Toast.makeText(this, "Please select start date", Toast.LENGTH_SHORT).show();
            return;
        }

        if (endDate.isEmpty()) {
            Toast.makeText(this, "Please select end date", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            Calendar startCal = Calendar.getInstance();
            Calendar endCal = Calendar.getInstance();
            startCal.setTime(dateFormatter.parse(startDate));
            endCal.setTime(dateFormatter.parse(endDate));

            if (endCal.before(startCal)) {
                Toast.makeText(this, "End date must be after start date", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (Exception e) {
            Toast.makeText(this, "Invalid date format", Toast.LENGTH_SHORT).show();
            return;
        }

        if (budgetStr.isEmpty()) {
            etBudget.setError("Please enter budget");
            etBudget.requestFocus();
            return;
        }

        if (selectedTripType.isEmpty()) {
            Toast.makeText(this, "Please select trip type", Toast.LENGTH_SHORT).show();
            return;
        }

        double budget;
        try {
            budget = Double.parseDouble(budgetStr);
        } catch (NumberFormatException e) {
            etBudget.setError("Invalid budget amount");
            etBudget.requestFocus();
            return;
        }

        btnSaveTrip.setEnabled(false);
        btnSaveTrip.setText("Saving...");

        String status = determineStatus(startDate, endDate);

        Trip trip = new Trip();
        trip.setDestination(destination);
        trip.setStartDate(startDate);
        trip.setEndDate(endDate);
        trip.setBudget(budget);
        trip.setSpent(0.0);
        trip.setTripType(selectedTripType);
        trip.setNotes(notes);
        trip.setStatus(status);
        trip.setImageUrl(selectedDestinationImageUrl); // Use selected image
        trip.setCreatedAt(System.currentTimeMillis());

        android.util.Log.d("AddTrip", "Saving trip: " + destination + " | Status: " + status + " | Image: " + selectedDestinationImageUrl);

        long tripId = databaseHelper.addTrip(trip);

        if (tripId > 0) {
            trip.setId(tripId);
            android.util.Log.d("AddTrip", "Trip saved with ID: " + tripId);

            syncTripToFirebase(trip);

            runOnUiThread(() -> {
                Toast.makeText(this, "Trip saved successfully!", Toast.LENGTH_SHORT).show();
                finish();
            });
        } else {
            android.util.Log.e("AddTrip", "Failed to save trip");
            runOnUiThread(() -> {
                btnSaveTrip.setEnabled(true);
                btnSaveTrip.setText("Save Trip");
                Toast.makeText(this, "Failed to save trip", Toast.LENGTH_SHORT).show();
            });
        }
    }

    private void syncTripToFirebase(Trip trip) {
        new Thread(() -> {
            try {
                String firebaseKey = firebaseHelper.saveTrip(trip, new FirebaseHelper.OnCompleteListener() {
                    @Override
                    public void onSuccess() {
                        android.util.Log.d("AddTrip", "Trip synced to Firebase");
                    }

                    @Override
                    public void onFailure(String error) {
                        android.util.Log.e("AddTrip", "Firebase sync failed: " + error);
                    }
                });

                if (firebaseKey != null) {
                    trip.setFirebaseKey(firebaseKey);
                    databaseHelper.updateTrip(trip);
                }
            } catch (Exception e) {
                android.util.Log.e("AddTrip", "Exception syncing to Firebase: " + e.getMessage());
            }
        }).start();
    }

    private String determineStatus(String startDate, String endDate) {
        try {
            Calendar startDateCalendar = Calendar.getInstance();
            Calendar endDateCalendar = Calendar.getInstance();
            Calendar today = Calendar.getInstance();

            startDateCalendar.setTime(dateFormatter.parse(startDate));
            endDateCalendar.setTime(dateFormatter.parse(endDate));

            today.set(Calendar.HOUR_OF_DAY, 0);
            today.set(Calendar.MINUTE, 0);
            today.set(Calendar.SECOND, 0);
            today.set(Calendar.MILLISECOND, 0);

            startDateCalendar.set(Calendar.HOUR_OF_DAY, 0);
            startDateCalendar.set(Calendar.MINUTE, 0);
            startDateCalendar.set(Calendar.SECOND, 0);
            startDateCalendar.set(Calendar.MILLISECOND, 0);

            endDateCalendar.set(Calendar.HOUR_OF_DAY, 0);
            endDateCalendar.set(Calendar.MINUTE, 0);
            endDateCalendar.set(Calendar.SECOND, 0);
            endDateCalendar.set(Calendar.MILLISECOND, 0);

            if (endDateCalendar.before(today)) {
                return Constants.STATUS_COMPLETED;
            }

            if (startDateCalendar.after(today)) {
                return Constants.STATUS_UPCOMING;
            }

            if (!startDateCalendar.after(today) && !endDateCalendar.before(today)) {
                return Constants.STATUS_UPCOMING;
            }

            return Constants.STATUS_PLANNING;

        } catch (Exception e) {
            android.util.Log.e("AddTrip", "Error determining status: " + e.getMessage());
            return Constants.STATUS_PLANNING;
        }
    }
}