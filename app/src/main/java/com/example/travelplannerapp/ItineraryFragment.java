package com.example.travelplannerapp;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.ContentValues;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Calendar;
import java.text.SimpleDateFormat;
import java.util.Locale;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class ItineraryFragment extends Fragment implements ItineraryAdapter.OnItemClickListener {

    private RecyclerView rvItinerary;
    private ItineraryAdapter adapter;
    private List<ItineraryItem> itemList;
    private DatabaseHelper dbHelper;
    private long tripId;
    private TextView tvEmptyState;
    private String tripDestinationName = "";

    private ActivityResultLauncher<Intent> placesLauncher;
    private EditText etLocationForDialog;

    public static ItineraryFragment newInstance(long tripId) {
        ItineraryFragment fragment = new ItineraryFragment();
        Bundle args = new Bundle();
        args.putLong("TRIP_ID", tripId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            tripId = getArguments().getLong("TRIP_ID");
        }
        dbHelper = DatabaseHelper.getInstance(getContext());
        itemList = new ArrayList<>();

        loadTripDestination();

        placesLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        String placeName = result.getData().getStringExtra(MapPickerActivity.RESULT_PLACE_NAME);
                        if (etLocationForDialog != null) {
                            etLocationForDialog.setText(placeName);
                        }
                    }
                });
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_itinerary, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvItinerary = view.findViewById(R.id.rvItinerary);
        tvEmptyState = view.findViewById(R.id.tvEmptyState);
        rvItinerary.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new ItineraryAdapter(itemList, this);
        rvItinerary.setAdapter(adapter);

        FloatingActionButton fab = view.findViewById(R.id.fabAddItem);
        fab.setOnClickListener(v -> {
            showAddItineraryDialog();
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        loadItineraryItems();
    }

    private void showAddItineraryDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Add Itinerary Item");

        View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_itinerary, null);
        builder.setView(view);

        final EditText etActivity = view.findViewById(R.id.etActivity);
        final EditText etLocation = view.findViewById(R.id.etLocation);
        final EditText etDate = view.findViewById(R.id.etDate);
        final EditText etTime = view.findViewById(R.id.etTime);
        final EditText etNotes = view.findViewById(R.id.etNotes);

        etDate.setOnClickListener(v -> showDatePickerDialog(etDate));
        this.etLocationForDialog = etLocation;
        etLocation.setOnClickListener(v -> launchPlacesAutocomplete(tripDestinationName));

        builder.setPositiveButton("Save", (dialog, which) -> {
            String activity = etActivity.getText().toString().trim();
            String location = etLocation.getText().toString().trim();
            String date = etDate.getText().toString().trim();
            String time = etTime.getText().toString().trim();
            String notes = etNotes.getText().toString().trim();

            if (activity.isEmpty() || location.isEmpty() || date.isEmpty() || time.isEmpty()) {
                Toast.makeText(getContext(), "Please fill all required fields", Toast.LENGTH_SHORT).show();
            } else {
                saveItineraryItem(date, time, activity, location, notes);
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.create().show();
    }

    private void showDatePickerDialog(EditText etDate) {
        Calendar calendar = Calendar.getInstance();
        String existingDate = etDate.getText().toString();
        if (!existingDate.isEmpty()) {
            try {
                SimpleDateFormat format = new SimpleDateFormat("EEE, MMM d, yyyy", Locale.US);
                calendar.setTime(format.parse(existingDate));
            } catch (Exception e) { /* Could not parse */ }
        }
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        DatePickerDialog datePickerDialog = new DatePickerDialog(getContext(), (view, selectedYear, selectedMonth, selectedDay) -> {
            Calendar newDate = Calendar.getInstance();
            newDate.set(selectedYear, selectedMonth, selectedDay);
            SimpleDateFormat sdf = new SimpleDateFormat("EEE, MMM d, yyyy", Locale.US);
            etDate.setText(sdf.format(newDate.getTime()));
        }, year, month, day);
        datePickerDialog.show();
    }

    private void saveItineraryItem(String date, String time, String activity, String location, String notes) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_TRIP_ID, tripId);
        values.put(DatabaseHelper.COLUMN_ITIN_DATE, date);
        values.put(DatabaseHelper.COLUMN_ITIN_TIME, time);
        values.put(DatabaseHelper.COLUMN_ITIN_ACTIVITY, activity);
        values.put(DatabaseHelper.COLUMN_ITIN_LOCATION, location);
        values.put(DatabaseHelper.COLUMN_ITIN_NOTES, notes);

        long newRowId = db.insert(DatabaseHelper.TABLE_ITINERARY, null, values);

        if (newRowId != -1) {
            Toast.makeText(getContext(), "Item saved!", Toast.LENGTH_SHORT).show();
            loadItineraryItems();
        } else {
            Toast.makeText(getContext(), "Error saving item", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadItineraryItems() {
        itemList.clear();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(
                DatabaseHelper.TABLE_ITINERARY,
                null,
                DatabaseHelper.COLUMN_TRIP_ID + " = ?",
                new String[]{String.valueOf(tripId)},
                null, null, null
        );
        while (cursor.moveToNext()) {
            long id = cursor.getLong(cursor.getColumnIndexOrThrow(Constants.COLUMN_ID));
            String date = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ITIN_DATE));
            String time = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ITIN_TIME));
            String activity = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ITIN_ACTIVITY));
            String location = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ITIN_LOCATION));
            String notes = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ITIN_NOTES));
            itemList.add(new ItineraryItem(id, date, time, activity, location, notes));
        }
        cursor.close();
        adapter.setItems(itemList);
        if (itemList.isEmpty()) {
            rvItinerary.setVisibility(View.GONE);
            tvEmptyState.setVisibility(View.VISIBLE);
        } else {
            rvItinerary.setVisibility(View.VISIBLE);
            tvEmptyState.setVisibility(View.GONE);
        }
    }

    @Override
    public void onEditClick(ItineraryItem item) {
        showEditItineraryDialog(item);
    }

    @Override
    public void onDeleteClick(ItineraryItem item) {
        new AlertDialog.Builder(getContext())
                .setTitle("Delete Item")
                .setMessage("Are you sure you want to delete '" + item.getActivity() + "'?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    deleteItem(item);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteItem(ItineraryItem item) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        String selection = Constants.COLUMN_ID + " = ?";
        String[] selectionArgs = { String.valueOf(item.getId()) };
        int deletedRows = db.delete(DatabaseHelper.TABLE_ITINERARY, selection, selectionArgs);
        if (deletedRows > 0) {
            Toast.makeText(getContext(), "Item deleted", Toast.LENGTH_SHORT).show();
            loadItineraryItems();
        } else {
            Toast.makeText(getContext(), "Error deleting item", Toast.LENGTH_SHORT).show();
        }
    }

    private void showEditItineraryDialog(ItineraryItem item) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Edit Itinerary Item");
        View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_itinerary, null);
        builder.setView(view);

        final EditText etActivity = view.findViewById(R.id.etActivity);
        final EditText etLocation = view.findViewById(R.id.etLocation);
        final EditText etDate = view.findViewById(R.id.etDate);
        final EditText etTime = view.findViewById(R.id.etTime);
        final EditText etNotes = view.findViewById(R.id.etNotes);

        etActivity.setText(item.getActivity());
        etLocation.setText(item.getLocation());
        etDate.setText(item.getDate());
        etTime.setText(item.getTime());
        etNotes.setText(item.getNotes());

        etDate.setOnClickListener(v -> showDatePickerDialog(etDate));
        this.etLocationForDialog = etLocation;
        etLocation.setOnClickListener(v -> launchPlacesAutocomplete(item.getLocation()));

        builder.setPositiveButton("Save", (dialog, which) -> {
            String activity = etActivity.getText().toString().trim();
            String location = etLocation.getText().toString().trim();
            String date = etDate.getText().toString().trim();
            String time = etTime.getText().toString().trim();
            String notes = etNotes.getText().toString().trim();
            if (activity.isEmpty() || location.isEmpty() || date.isEmpty() || time.isEmpty()) {
                Toast.makeText(getContext(), "Please fill all required fields", Toast.LENGTH_SHORT).show();
            } else {
                updateItem(item.getId(), date, time, activity, location, notes);
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.create().show();
    }

    private void updateItem(long id, String date, String time, String activity, String location, String notes) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_ITIN_DATE, date);
        values.put(DatabaseHelper.COLUMN_ITIN_TIME, time);
        values.put(DatabaseHelper.COLUMN_ITIN_ACTIVITY, activity);
        values.put(DatabaseHelper.COLUMN_ITIN_LOCATION, location);
        values.put(DatabaseHelper.COLUMN_ITIN_NOTES, notes);
        String selection = Constants.COLUMN_ID + " = ?";
        String[] selectionArgs = { String.valueOf(id) };

        int count = db.update(
                DatabaseHelper.TABLE_ITINERARY,
                values,
                selection,
                selectionArgs);
        if (count > 0) {
            Toast.makeText(getContext(), "Item updated", Toast.LENGTH_SHORT).show();
            loadItineraryItems();
        } else {
            Toast.makeText(getContext(), "Error updating item", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadTripDestination() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(
                Constants.TABLE_TRIPS,
                new String[]{Constants.COLUMN_DESTINATION},
                Constants.COLUMN_ID + " = ?",
                new String[]{String.valueOf(tripId)},
                null, null, null
        );
        if (cursor != null && cursor.moveToFirst()) {
            this.tripDestinationName = cursor.getString(0);
            this.tripDestinationName = this.tripDestinationName.split(",")[0].trim();
        }
        if (cursor != null) {
            cursor.close();
        }
    }

    private void launchPlacesAutocomplete(String locationName) {
        Intent intent = new Intent(getContext(), MapPickerActivity.class);
        intent.putExtra("LOCATION_NAME", locationName);
        placesLauncher.launch(intent);
    }
}