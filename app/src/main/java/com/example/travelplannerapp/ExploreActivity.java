package com.example.travelplannerapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.AutoCompleteTextView;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.example.travelplannerapp.R;
import com.example.travelplannerapp.DestinationCardAdapter;
import com.example.travelplannerapp.SearchSuggestionAdapter;
import com.example.travelplannerapp.FirebaseHelper;
import com.example.travelplannerapp.DestinationExplore;

import java.util.ArrayList;
import java.util.List;

public class ExploreActivity extends AppCompatActivity {

    private AutoCompleteTextView etSearch;
    private ImageButton btnFilter;
    private ChipGroup chipGroupCategories;
    private RecyclerView recyclerViewDestinations;
    private BottomNavigationView bottomNavigation;

    private FirebaseHelper firebaseHelper;
    private DestinationCardAdapter adapter;
    private SearchSuggestionAdapter suggestionAdapter;
    private List<DestinationExplore> allDestinations;
    private List<DestinationExplore> filteredDestinations;

    private String selectedCategory = "All";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_explore);

        initializeViews();
        setupRecyclerView();
        setupListeners();
        loadDestinations();
    }

    private void initializeViews() {
        etSearch = findViewById(R.id.etSearch);
        btnFilter = findViewById(R.id.btnFilter);
        chipGroupCategories = findViewById(R.id.chipGroupCategories);
        recyclerViewDestinations = findViewById(R.id.recyclerViewDestinations);
        bottomNavigation = findViewById(R.id.bottomNavigation);

        allDestinations = new ArrayList<>();
        filteredDestinations = new ArrayList<>();

        bottomNavigation.setSelectedItemId(R.id.nav_explore);
    }

    private void setupRecyclerView() {
        adapter = new DestinationCardAdapter(this, filteredDestinations, new DestinationCardAdapter.OnDestinationClickListener() {
            @Override
            public void onDestinationClick(DestinationExplore destination) {
                Toast.makeText(ExploreActivity.this,
                        "Selected: " + destination.getName(),
                        Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onFavoriteClick(DestinationExplore destination, boolean isFavorite) {
                if (isFavorite) {
                    Toast.makeText(ExploreActivity.this,
                            "Added " + destination.getName() + " to favorites",
                            Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(ExploreActivity.this,
                            "Removed " + destination.getName() + " from favorites",
                            Toast.LENGTH_SHORT).show();
                }
            }
        });

        GridLayoutManager layoutManager = new GridLayoutManager(this, 2);
        recyclerViewDestinations.setLayoutManager(layoutManager);
        recyclerViewDestinations.setAdapter(adapter);
    }

    private void setupListeners() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String searchQuery = s.toString();
                filterDestinations(searchQuery, selectedCategory);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        etSearch.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                DestinationExplore selected = (DestinationExplore) parent.getItemAtPosition(position);
                etSearch.setText(selected.getName());
                filterDestinations(selected.getName(), selectedCategory);
            }
        });

        btnFilter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(ExploreActivity.this, "Filter options", Toast.LENGTH_SHORT).show();
            }
        });

        chipGroupCategories.setOnCheckedStateChangeListener(new ChipGroup.OnCheckedStateChangeListener() {
            @Override
            public void onCheckedChanged(@NonNull ChipGroup group, @NonNull List<Integer> checkedIds) {
                if (!checkedIds.isEmpty()) {
                    int checkedId = checkedIds.get(0);
                    Chip chip = findViewById(checkedId);
                    if (chip != null) {
                        selectedCategory = chip.getText().toString();
                    }
                } else {
                    selectedCategory = "All";
                }
                String searchQuery = etSearch.getText().toString();
                filterDestinations(searchQuery, selectedCategory);
            }
        });

        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                Intent intent = new Intent(ExploreActivity.this, MainActivity.class);
                startActivity(intent);
                overridePendingTransition(0, 0);
                return true;

            } else if (itemId == R.id.nav_explore) {
                return true;

            } else if (itemId == R.id.nav_stats) {
                Intent statsIntent = new Intent(ExploreActivity.this, StatisticsActivity.class);
                startActivity(statsIntent);
                overridePendingTransition(0, 0);
                return true;

            } else if (itemId == R.id.nav_profile) {
                Intent intent = new Intent(ExploreActivity.this, ProfileActivity.class);
                startActivity(intent);
                overridePendingTransition(0, 0);
                return true;
            }
            return false;
        });
    }

    private void loadDestinations() {
        firebaseHelper = FirebaseHelper.getInstance();

        firebaseHelper.getDestinations(new FirebaseHelper.OnExploreDestinationsLoadedListener() {
            @Override
            public void onExploreDestinationsLoaded(List<DestinationExplore> destinations) {
                android.util.Log.d("ExploreActivity", "Loaded " + destinations.size() + " destinations");

                allDestinations.clear();
                allDestinations.addAll(destinations);

                suggestionAdapter = new SearchSuggestionAdapter(ExploreActivity.this, allDestinations);
                etSearch.setAdapter(suggestionAdapter);

                filterDestinations("", "All");
            }

            @Override
            public void onError(String error) {
                android.util.Log.e("ExploreActivity", "Error: " + error);
                Toast.makeText(ExploreActivity.this,
                        "Failed to load destinations",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void filterDestinations(String searchQuery, String category) {
        filteredDestinations.clear();

        for (DestinationExplore destination : allDestinations) {
            boolean matchesSearch = searchQuery.isEmpty() ||
                    destination.getName().toLowerCase().contains(searchQuery.toLowerCase()) ||
                    destination.getCountry().toLowerCase().contains(searchQuery.toLowerCase());

            boolean matchesCategory = category.equals("All") ||
                    (destination.getCategory() != null && destination.getCategory().equalsIgnoreCase(category));

            if (matchesSearch && matchesCategory) {
                filteredDestinations.add(destination);
            }
        }

        adapter.updateDestinations(filteredDestinations);

        android.util.Log.d("ExploreActivity", "Showing " + filteredDestinations.size() +
                " destinations (Category: " + category + ")");
    }
}