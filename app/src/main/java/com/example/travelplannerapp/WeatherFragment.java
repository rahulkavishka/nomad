package com.example.travelplannerapp;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class WeatherFragment extends Fragment {

    private static final String API_KEY = BuildConfig.WEATHER_API_KEY;

    private long tripId;
    private DatabaseHelper dbHelper;
    private RequestQueue requestQueue;

    private TextView tvCurrentCity, tvCurrentTemp, tvCurrentCondition;
    private ImageView ivCurrentIcon;
    private LinearLayout llForecastContainer;

    public static WeatherFragment newInstance(long tripId) {
        WeatherFragment fragment = new WeatherFragment();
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
        requestQueue = Volley.newRequestQueue(getContext());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_weather, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvCurrentCity = view.findViewById(R.id.tvCurrentCity);
        tvCurrentTemp = view.findViewById(R.id.tvCurrentTemp);
        tvCurrentCondition = view.findViewById(R.id.tvCurrentCondition);
        ivCurrentIcon = view.findViewById(R.id.ivCurrentIcon);
        llForecastContainer = view.findViewById(R.id.llForecastContainer);

        loadTripDataAndFetchWeather();
    }

    private void loadTripDataAndFetchWeather() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(
                Constants.TABLE_TRIPS,
                new String[]{Constants.COLUMN_DESTINATION},
                Constants.COLUMN_ID + " = ?",
                new String[]{String.valueOf(tripId)},
                null, null, null
        );

        if (cursor != null && cursor.moveToFirst()) {
            String destination = cursor.getString(0);
            String city = destination.split(",")[0].trim();

            fetchCurrentWeather(city);
            fetch5DayForecast(city);

            cursor.close();
        }
    }

    private void fetchCurrentWeather(String city) {
        String url = "https://api.openweathermap.org/data/2.5/weather?q=" + city +
                "&units=metric&appid=" + API_KEY;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        String cityName = response.getString("name");
                        JSONObject main = response.getJSONObject("main");
                        double temp = main.getDouble("temp");
                        JSONArray weather = response.getJSONArray("weather");
                        String condition = weather.getJSONObject(0).getString("description");
                        String iconCode = weather.getJSONObject(0).getString("icon");

                        tvCurrentCity.setText(cityName);
                        tvCurrentTemp.setText(String.format(Locale.getDefault(), "%.0f°C", temp));
                        tvCurrentCondition.setText(condition.substring(0, 1).toUpperCase() + condition.substring(1));
                        ivCurrentIcon.setImageResource(getWeatherIcon(iconCode));

                    } catch (JSONException e) {
                        Log.e("WeatherFragment", "Current JSON Error: " + e.getMessage());
                    }
                },
                error -> {
                    Log.e("WeatherFragment", "Volley Error: " + error.getMessage());
                    Toast.makeText(getContext(), "Error fetching current weather", Toast.LENGTH_SHORT).show();
                });

        requestQueue.add(request);
    }

    private void fetch5DayForecast(String city) {
        String url = "https://api.openweathermap.org/data/2.5/forecast?q=" + city +
                "&units=metric&appid=" + API_KEY;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        llForecastContainer.removeAllViews();
                        JSONArray list = response.getJSONArray("list");

                        for (int i = 0; i < list.length(); i++) {
                            JSONObject item = list.getJSONObject(i);
                            String dateTime = item.getString("dt_txt");

                            if (dateTime.contains("12:00:00")) {
                                JSONObject main = item.getJSONObject("main");
                                double temp = main.getDouble("temp");
                                JSONObject weather = item.getJSONArray("weather").getJSONObject(0);
                                String iconCode = weather.getString("icon");

                                addForecastItem(dateTime, iconCode, temp);
                            }
                        }
                    } catch (JSONException e) {
                        Log.e("WeatherFragment", "Forecast JSON Error: " + e.getMessage());
                    }
                },
                error -> Toast.makeText(getContext(), "Error fetching forecast", Toast.LENGTH_SHORT).show());

        requestQueue.add(request);
    }

    private void addForecastItem(String dateTime, String iconCode, double temp) {
        View view = LayoutInflater.from(getContext()).inflate(R.layout.item_weather_forecast, llForecastContainer, false);

        TextView tvDay = view.findViewById(R.id.tvForecastDay);
        ImageView ivIcon = view.findViewById(R.id.ivForecastIcon);
        TextView tvTemp = view.findViewById(R.id.tvForecastTemp);

        tvDay.setText(formatDateToDay(dateTime));
        ivIcon.setImageResource(getWeatherIcon(iconCode));
        tvTemp.setText(String.format(Locale.getDefault(), "%.0f°C", temp));

        llForecastContainer.addView(view);
    }

    private String formatDateToDay(String dateTime) {
        try {
            SimpleDateFormat inFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            Date date = inFormat.parse(dateTime);
            SimpleDateFormat outFormat = new SimpleDateFormat("EEE", Locale.getDefault());
            return outFormat.format(date);
        } catch (ParseException e) {
            return "Day";
        }
    }

    private int getWeatherIcon(String iconCode) {
        switch (iconCode) {
            case "01d":
            case "01n":
                return R.drawable.sun;
            case "02d":
            case "02n":
            case "03d":
            case "03n":
            case "04d":
            case "04n":
                return R.drawable.cloud;
            case "09d":
            case "09n":
            case "10d":
            case "10n":
            case "11d":
            case "11n":
                return R.drawable.rain;
            default:
                return R.drawable.suncloud;
        }
    }
}