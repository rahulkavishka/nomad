package com.example.travelplannerapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Filter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.travelplannerapp.DestinationExplore;

import java.util.ArrayList;
import java.util.List;

public class SearchSuggestionAdapter extends ArrayAdapter<DestinationExplore> {

    private List<DestinationExplore> destinationsFull;
    private List<DestinationExplore> destinationsFiltered;

    public SearchSuggestionAdapter(@NonNull Context context, @NonNull List<DestinationExplore> destinations) {
        super(context, android.R.layout.simple_dropdown_item_1line, destinations);
        this.destinationsFull = new ArrayList<>(destinations);
        this.destinationsFiltered = new ArrayList<>(destinations);
    }

    @NonNull
    @Override
    public Filter getFilter() {
        return destinationFilter;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(
                    android.R.layout.simple_dropdown_item_1line, parent, false
            );
        }

        TextView textView = convertView.findViewById(android.R.id.text1);
        DestinationExplore destination = getItem(position);

        if (destination != null) {
            textView.setText(destination.getFullName());
        }

        return convertView;
    }

    private Filter destinationFilter = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            FilterResults results = new FilterResults();
            List<DestinationExplore> suggestions = new ArrayList<>();

            if (constraint == null || constraint.length() == 0) {
                suggestions.addAll(destinationsFull);
            } else {
                String filterPattern = constraint.toString().toLowerCase().trim();

                for (DestinationExplore destination : destinationsFull) {
                    if (destination.getName().toLowerCase().contains(filterPattern) ||
                            destination.getCountry().toLowerCase().contains(filterPattern)) {
                        suggestions.add(destination);
                    }
                }
            }

            results.values = suggestions;
            results.count = suggestions.size();
            return results;
        }

        @Override
        protected void publishResults(CharSequence constraint, FilterResults results) {
            clear();
            if (results.values != null) {
                addAll((List<DestinationExplore>) results.values);
                notifyDataSetChanged();
            }
        }

        @Override
        public CharSequence convertResultToString(Object resultValue) {
            return ((DestinationExplore) resultValue).getFullName();
        }
    };

    public void updateDestinations(List<DestinationExplore> newDestinations) {
        destinationsFull.clear();
        destinationsFull.addAll(newDestinations);
        notifyDataSetChanged();
    }
}