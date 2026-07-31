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

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import android.app.DatePickerDialog;
import java.util.Calendar;
import java.text.SimpleDateFormat;
import java.util.Locale;

public class ExpensesFragment extends Fragment implements ExpensesAdapter.OnItemLongClickListener {

    private long tripId;
    private DatabaseHelper dbHelper;

    private TextView tvTotalBudget, tvSpent, tvRemaining;
    private ProgressBar pbBudget;
    private RecyclerView rvExpenses;
    private ExpensesAdapter adapter;
    private List<ExpenseItem> expenseList;
    private double totalBudget = 0;

    public static ExpensesFragment newInstance(long tripId) {
        ExpensesFragment fragment = new ExpensesFragment();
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
        expenseList = new ArrayList<>();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_expenses, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvTotalBudget = view.findViewById(R.id.tvTotalBudget);
        tvSpent = view.findViewById(R.id.tvSpent);
        tvRemaining = view.findViewById(R.id.tvRemaining);
        pbBudget = view.findViewById(R.id.pbBudget);
        rvExpenses = view.findViewById(R.id.rvExpenses);

        rvExpenses.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ExpensesAdapter(getContext(), expenseList, this);
        rvExpenses.setAdapter(adapter);

        FloatingActionButton fab = view.findViewById(R.id.fabAddExpense);
        fab.setOnClickListener(v -> showAddExpenseDialog());
    }

    private void showDatePickerDialog(EditText etDate) {
        Calendar calendar = Calendar.getInstance();
        String existingDate = etDate.getText().toString();
        if (!existingDate.isEmpty()) {
            try {
                SimpleDateFormat format = new SimpleDateFormat("MM/dd/yyyy", Locale.US);
                calendar.setTime(format.parse(existingDate));
            } catch (Exception e) { /* Could not parse */ }
        }
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        DatePickerDialog datePickerDialog = new DatePickerDialog(getContext(), (view, selectedYear, selectedMonth, selectedDay) -> {
            etDate.setText((selectedMonth + 1) + "/" + selectedDay + "/" + selectedYear);
        }, year, month, day);
        datePickerDialog.show();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        this.totalBudget = loadTripBudget();
        double totalSpent = loadExpenses();
        dbHelper.updateTripSpent(tripId, totalSpent);
        updateBudgetCard(totalSpent);
    }

    private double loadTripBudget() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(
                Constants.TABLE_TRIPS,
                new String[]{Constants.COLUMN_BUDGET},
                Constants.COLUMN_ID + " = ?",
                new String[]{String.valueOf(tripId)},
                null, null, null
        );

        double budget = 0;
        if (cursor != null && cursor.moveToFirst()) {
            budget = cursor.getDouble(0);
            cursor.close();
        }
        tvTotalBudget.setText(formatCurrency(budget));
        return budget;
    }

    private double loadExpenses() {
        expenseList.clear();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        double totalSpent = 0;

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_EXPENSES,
                null,
                DatabaseHelper.COLUMN_TRIP_ID + " = ?",
                new String[]{String.valueOf(tripId)},
                null, null, null
        );

        while (cursor.moveToNext()) {
            long id = cursor.getLong(cursor.getColumnIndexOrThrow(Constants.COLUMN_ID));
            String type = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_EXP_TYPE));
            String desc = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_EXP_DESC));
            String date = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_EXP_DATE));
            double price = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_EXP_PRICE));

            totalSpent += price;
            expenseList.add(new ExpenseItem(id, type, desc, date, price));
        }
        cursor.close();

        adapter.setItems(expenseList);
        return totalSpent;
    }

    private void updateBudgetCard(double totalSpent) {
        double remaining = totalBudget - totalSpent;
        tvSpent.setText("Spent: " + formatCurrency(totalSpent));
        tvRemaining.setText("Remaining: " + formatCurrency(remaining));
        if (totalBudget > 0) {
            int progress = (int) ((totalSpent / totalBudget) * 100);
            pbBudget.setProgress(progress);
        } else {
            pbBudget.setProgress(0);
        }
    }

    private void showAddExpenseDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Add Expense");

        View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_expense, null);
        builder.setView(view);

        Spinner spinnerType = view.findViewById(R.id.spinnerExpenseType);
        EditText etDescription = view.findViewById(R.id.etExpenseDescription);
        EditText etDate = view.findViewById(R.id.etExpenseDate);
        etDate.setOnClickListener(v -> showDatePickerDialog(etDate));
        EditText etPrice = view.findViewById(R.id.etExpensePrice);

        ArrayAdapter<CharSequence> spinnerAdapter = ArrayAdapter.createFromResource(
                getContext(),
                R.array.expense_types,
                android.R.layout.simple_spinner_item
        );
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType.setAdapter(spinnerAdapter);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String type = spinnerType.getSelectedItem().toString();
            String desc = etDescription.getText().toString().trim();
            String date = etDate.getText().toString().trim();
            String priceStr = etPrice.getText().toString().trim();

            if (desc.isEmpty() || date.isEmpty() || priceStr.isEmpty()) {
                Toast.makeText(getContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                double price = Double.parseDouble(priceStr);
                saveExpenseItem(type, desc, date, price);
            } catch (NumberFormatException e) {
                Toast.makeText(getContext(), "Invalid price format", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.create().show();
    }

    private void saveExpenseItem(String type, String desc, String date, double price) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_TRIP_ID, tripId);
        values.put(DatabaseHelper.COLUMN_EXP_TYPE, type);
        values.put(DatabaseHelper.COLUMN_EXP_DESC, desc);
        values.put(DatabaseHelper.COLUMN_EXP_DATE, date);
        values.put(DatabaseHelper.COLUMN_EXP_PRICE, price);

        long newRowId = db.insert(DatabaseHelper.TABLE_EXPENSES, null, values);
        if (newRowId != -1) {
            Toast.makeText(getContext(), "Expense saved!", Toast.LENGTH_SHORT).show();
            loadData();
        } else {
            Toast.makeText(getContext(), "Error saving expense", Toast.LENGTH_SHORT).show();
        }
    }

    private String formatCurrency(double value) {
        return NumberFormat.getCurrencyInstance(Locale.US).format(value);
    }

    @Override
    public void onItemLongClick(ExpenseItem item) {
        new AlertDialog.Builder(getContext())
                .setTitle("Delete Expense")
                .setMessage("Are you sure you want to delete '" + item.getDescription() + "'?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    deleteExpenseItem(item);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteExpenseItem(ExpenseItem item) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        String selection = Constants.COLUMN_ID + " = ?";
        String[] selectionArgs = { String.valueOf(item.getId()) };

        int deletedRows = db.delete(DatabaseHelper.TABLE_EXPENSES, selection, selectionArgs);

        if (deletedRows > 0) {
            Toast.makeText(getContext(), "Expense deleted", Toast.LENGTH_SHORT).show();
            loadData();
        } else {
            Toast.makeText(getContext(), "Error deleting expense", Toast.LENGTH_SHORT).show();
        }
    }
}