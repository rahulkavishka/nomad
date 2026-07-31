package com.example.travelplannerapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.example.travelplannerapp.R;
import com.example.travelplannerapp.Destination;

import java.util.ArrayList;
import java.util.List;

public class DestinationAdapter extends ArrayAdapter<Destination> implements Filterable {

    private List<Destination> destinationListFull;
    private List<Destination> destinationListFiltered;
    private Context context;

    public DestinationAdapter(@NonNull Context context, @NonNull List<Destination> destinations) {
        super(context, 0, destinations);
        this.context = context;
        this.destinationListFull = new ArrayList<>(destinations);
        this.destinationListFiltered = new ArrayList<>(destinations);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_destination_dropdown, parent, false);
        }

        Destination destination = getItem(position);

        if (destination != null) {
            ImageView ivDestinationIcon = convertView.findViewById(R.id.ivDestinationIcon);
            TextView tvDestinationName = convertView.findViewById(R.id.tvDestinationName);
            TextView tvDestinationCountry = convertView.findViewById(R.id.tvDestinationCountry);

            tvDestinationName.setText(destination.getName());
            tvDestinationCountry.setText(destination.getCountry());

            if (destination.getImageUrl() != null && !destination.getImageUrl().isEmpty()) {
                Glide.with(context)
                        .load(destination.getImageUrl())
                        .placeholder(R.drawable.ic_destination_placeholder)
                        .error(R.drawable.ic_destination_placeholder)
                        .centerCrop()
                        .into(ivDestinationIcon);
            } else {
                ivDestinationIcon.setImageResource(R.drawable.ic_destination_placeholder);
            }
        }

        return convertView;
    }

    @NonNull
    @Override
    public Filter getFilter() {
        return destinationFilter;
    }

    private Filter destinationFilter = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            FilterResults results = new FilterResults();
            List<Destination> suggestions = new ArrayList<>();

            if (constraint == null || constraint.length() == 0) {
                suggestions.addAll(destinationListFull);
            } else {
                String filterPattern = constraint.toString().toLowerCase().trim();

                for (Destination destination : destinationListFull) {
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
                addAll((List<Destination>) results.values);
                notifyDataSetChanged();
            }
        }

        @Override
        public CharSequence convertResultToString(Object resultValue) {
            return ((Destination) resultValue).getName();
        }
    };

    public void updateDestinations(List<Destination> newDestinations) {
        destinationListFull.clear();
        destinationListFull.addAll(newDestinations);
        destinationListFiltered.clear();
        destinationListFiltered.addAll(newDestinations);
        notifyDataSetChanged();
    }
}