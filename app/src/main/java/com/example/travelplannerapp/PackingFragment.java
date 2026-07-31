package com.example.travelplannerapp;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PackingFragment extends Fragment implements PackingAdapter.OnItemCheckListener, PackingAdapter.OnItemLongClickListener {

    private long tripId;
    private DatabaseHelper dbHelper;

    // UI
    private RecyclerView rvPackingList;
    private PackingAdapter adapter;
    private List<Object> listItems;
    private ProgressBar pbPacking;
    private TextView tvProgressText;

    private int totalItems = 0;
    private int packedItems = 0;

    public static PackingFragment newInstance(long tripId) {
        PackingFragment fragment = new PackingFragment();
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
        listItems = new ArrayList<>();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_packing, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvPackingList = view.findViewById(R.id.rvPackingList);
        pbPacking = view.findViewById(R.id.pbPacking);
        tvProgressText = view.findViewById(R.id.tvProgressText);

        rvPackingList.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new PackingAdapter(getContext(), listItems, this, this);
        rvPackingList.setAdapter(adapter);

        FloatingActionButton fab = view.findViewById(R.id.fabAddPackingItem);
        fab.setOnClickListener(v -> showAddItemDialog());
    }

    @Override
    public void onResume() {
        super.onResume();
        loadPackingList();
    }

    private void showAddItemDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Add Packing Item");

        View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_packing_item, null);
        builder.setView(view);

        Spinner spinnerCategory = view.findViewById(R.id.spinnerPackingCategory);
        EditText etItemName = view.findViewById(R.id.etPackingItemName);

        ArrayAdapter<CharSequence> spinnerAdapter = ArrayAdapter.createFromResource(
                getContext(),
                R.array.packing_categories,
                android.R.layout.simple_spinner_item
        );
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(spinnerAdapter);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String category = spinnerCategory.getSelectedItem().toString();
            String itemName = etItemName.getText().toString().trim();

            if (itemName.isEmpty()) {
                Toast.makeText(getContext(), "Please enter an item name", Toast.LENGTH_SHORT).show();
            } else {
                saveNewItem(category, itemName);
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.create().show();
    }

    private void saveNewItem(String category, String itemName) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_TRIP_ID, tripId);
        values.put(DatabaseHelper.COLUMN_PACK_CATEGORY, category);
        values.put(DatabaseHelper.COLUMN_PACK_ITEM_NAME, itemName);
        values.put(DatabaseHelper.COLUMN_PACK_IS_PACKED, 0);

        long newRowId = db.insert(DatabaseHelper.TABLE_PACKING, null, values);
        if (newRowId != -1) {
            Toast.makeText(getContext(), "Item added", Toast.LENGTH_SHORT).show();
            loadPackingList();
        } else {
            Toast.makeText(getContext(), "Error adding item", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadPackingList() {
        listItems.clear();
        totalItems = 0;
        packedItems = 0;
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Map<String, List<PackingItem>> categoryMap = new LinkedHashMap<>();
        for (String category : getResources().getStringArray(R.array.packing_categories)) {
            categoryMap.put(category, new ArrayList<>());
        }

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_PACKING,
                null,
                DatabaseHelper.COLUMN_TRIP_ID + " = ?",
                new String[]{String.valueOf(tripId)},
                null, null, null
        );

        while (cursor.moveToNext()) {
            long id = cursor.getLong(cursor.getColumnIndexOrThrow(Constants.COLUMN_ID));
            String category = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PACK_CATEGORY));
            String itemName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PACK_ITEM_NAME));
            boolean isPacked = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PACK_IS_PACKED)) == 1;

            totalItems++;
            if (isPacked) packedItems++;

            PackingItem item = new PackingItem(id, category, itemName, isPacked);

            if (categoryMap.containsKey(category)) {
                categoryMap.get(category).add(item);
            }
        }
        cursor.close();

        for (Map.Entry<String, List<PackingItem>> entry : categoryMap.entrySet()) {
            if (!entry.getValue().isEmpty()) {
                listItems.add(entry.getKey());
                listItems.addAll(entry.getValue());
            }
        }

        adapter.setItems(listItems);
        updateProgress();
    }

    private void updateProgress() {
        tvProgressText.setText(packedItems + "/" + totalItems);
        if (totalItems > 0) {
            pbPacking.setProgress((packedItems * 100) / totalItems);
        } else {
            pbPacking.setProgress(0);
        }
    }

    @Override
    public void onItemCheck(PackingItem item, boolean isChecked) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_PACK_IS_PACKED, isChecked ? 1 : 0);

        String selection = Constants.COLUMN_ID + " = ?";
        String[] selectionArgs = { String.valueOf(item.getId()) };

        db.update(DatabaseHelper.TABLE_PACKING, values, selection, selectionArgs);

        if (isChecked) {
            packedItems++;
        } else {
            packedItems--;
        }
        updateProgress();
    }

    @Override
    public void onItemLongClick(PackingItem item) {
        new AlertDialog.Builder(getContext())
                .setTitle("Delete Item")
                .setMessage("Are you sure you want to delete '" + item.getItemName() + "'?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    deletePackingItem(item);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deletePackingItem(PackingItem item) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        String selection = Constants.COLUMN_ID + " = ?";
        String[] selectionArgs = { String.valueOf(item.getId()) };

        int deletedRows = db.delete(DatabaseHelper.TABLE_PACKING, selection, selectionArgs);

        if (deletedRows > 0) {
            Toast.makeText(getContext(), "Item deleted", Toast.LENGTH_SHORT).show();
            loadPackingList();
        } else {
            Toast.makeText(getContext(), "Error deleting item", Toast.LENGTH_SHORT).show();
        }
    }
}