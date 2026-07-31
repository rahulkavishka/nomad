package com.example.travelplannerapp;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class StatisticsActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;

    private TextView tvCountriesCount, tvTotalTrips, tvTotalBudget, tvTotalSpent;
    private RecyclerView rvSpendingCategories;
    private BarChart barChart;
    private BottomNavigationView bottomNavigation;

    private CategorySpendingAdapter categoryAdapter;
    private List<CategorySpending> categoryList;
    private double totalSpent = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

        dbHelper = DatabaseHelper.getInstance(this);

        initializeViews();
        setupListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        bottomNavigation.setSelectedItemId(R.id.nav_stats);
        loadStatistics();
    }

    private void initializeViews() {
        tvCountriesCount = findViewById(R.id.tvCountriesCount);
        tvTotalTrips = findViewById(R.id.tvTotalTrips);
        tvTotalBudget = findViewById(R.id.tvTotalBudget);
        tvTotalSpent = findViewById(R.id.tvTotalSpent);
        rvSpendingCategories = findViewById(R.id.rvSpendingCategories);
        barChart = findViewById(R.id.barChart);
        bottomNavigation = findViewById(R.id.bottomNavigation);
    }

    private void setupListeners() {
        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                startActivity(new Intent(StatisticsActivity.this, MainActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (itemId == R.id.nav_explore) {
                startActivity(new Intent(StatisticsActivity.this, ExploreActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (itemId == R.id.nav_stats) {
                return true; // Already here
            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(StatisticsActivity.this, ProfileActivity.class));
                overridePendingTransition(0, 0);
                return true;
            }
            return false;
        });
    }

   private void loadStatistics() {
        categoryList = dbHelper.getSpendingByCategory();

        double calculatedTotalSpent = 0;
        for (CategorySpending item : categoryList) {
            calculatedTotalSpent += item.getTotalAmount();
        }
        this.totalSpent = calculatedTotalSpent;

        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.US);
        currencyFormat.setMaximumFractionDigits(0);

        double totalBudget = dbHelper.getTotalBudget();
        int totalTrips = dbHelper.getTotalTripsCount();
        int countriesCount = dbHelper.getCountriesVisitedCount();

        tvTotalSpent.setText(currencyFormat.format(totalSpent));
        tvTotalBudget.setText(currencyFormat.format(totalBudget));
        tvTotalTrips.setText(String.valueOf(totalTrips));
        tvCountriesCount.setText(String.valueOf(countriesCount));

        categoryAdapter = new CategorySpendingAdapter(this, categoryList, totalSpent);
        rvSpendingCategories.setLayoutManager(new LinearLayoutManager(this));
        rvSpendingCategories.setAdapter(categoryAdapter);
        rvSpendingCategories.setNestedScrollingEnabled(false);

        setupBarChart();
    }

    private void setupBarChart() {
        float[] monthlyTotals = new float[12];

        Cursor cursor = dbHelper.getAllExpensesForChart();
        SimpleDateFormat parser = new SimpleDateFormat("MM/dd/yyyy", Locale.US);
        Calendar calendar = Calendar.getInstance();

        if (cursor.moveToFirst()) {
            do {
                String dateStr = cursor.getString(0);
                double price = cursor.getDouble(1);
                try {
                    calendar.setTime(parser.parse(dateStr));
                    int month = calendar.get(Calendar.MONTH);
                    monthlyTotals[month] += (float) price;
                } catch (Exception e) {
                    Log.e("StatsActivity", "Error parsing date: " + dateStr);
                }
            } while (cursor.moveToNext());
        }
        cursor.close();

        ArrayList<BarEntry> entries = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            entries.add(new BarEntry(i, monthlyTotals[i]));
        }

        BarDataSet dataSet = new BarDataSet(entries, "Monthly Spending");
        dataSet.setColor(getColor(R.color.blue_primary));
        dataSet.setValueTextColor(getColor(R.color.text_primary));
        dataSet.setValueTextSize(10f);

        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.7f);

        barChart.setData(barData);
        barChart.getDescription().setEnabled(false);
        barChart.getLegend().setEnabled(false);
        barChart.setDrawValueAboveBar(true);
        barChart.setFitBars(true);

        barChart.getAxisRight().setEnabled(false);
        barChart.getAxisLeft().setEnabled(false);
        barChart.getAxisLeft().setAxisMinimum(0f);
        barChart.getAxisRight().setAxisMinimum(0f);
        barChart.getXAxis().setDrawGridLines(false);

        String[] months = new String[]{"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        XAxis xAxis = barChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(months));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setGranularityEnabled(true);
        xAxis.setDrawAxisLine(false);

        barChart.invalidate();
    }
}