package com.example.travelplannerapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.travelplannerapp.R;
import com.example.travelplannerapp.Trip;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class TripAdapter extends RecyclerView.Adapter<TripAdapter.TripViewHolder> {

    private Context context;
    private List<Trip> tripList;
    private OnTripClickListener listener;

    public interface OnTripClickListener {
        void onTripClick(Trip trip);
        void onDeleteClick(Trip trip, int position);
    }

    public TripAdapter(Context context, List<Trip> tripList, OnTripClickListener listener) {
        this.context = context;
        this.tripList = tripList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TripViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_trip, parent, false);
        return new TripViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TripViewHolder holder, int position) {
        Trip trip = tripList.get(position);

        holder.tvDestination.setText(trip.getDestination());
        holder.tvDateRange.setText(trip.getFormattedDateRange());

        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.US);
        holder.tvBudget.setText(currencyFormat.format(trip.getBudget()));
        holder.tvSpent.setText(currencyFormat.format(trip.getSpent()));

        holder.tvStatus.setText(trip.getStatus());

        if (trip.getStatus().equals("Upcoming")) {
            holder.tvStatus.setBackgroundResource(R.drawable.bg_status_upcoming);
        } else if (trip.getStatus().equals("Planning")) {
            holder.tvStatus.setBackgroundResource(R.drawable.bg_status_planning);
        } else {
            holder.tvStatus.setBackgroundResource(R.drawable.bg_status_completed);
        }

        int progress = (int) trip.getSpendingProgress();
        holder.progressBar.setProgress(progress);

        if (trip.getImageUrl() != null && !trip.getImageUrl().isEmpty()) {
            Glide.with(context)
                    .load(trip.getImageUrl())
                    .placeholder(R.drawable.ic_destination_placeholder)
                    .error(R.drawable.ic_destination_placeholder)
                    .centerCrop()
                    .into(holder.ivDestination);
        } else {
            holder.ivDestination.setImageResource(R.drawable.ic_destination_placeholder);
        }

        holder.cardView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onTripClick(trip);
            }
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                int adapterPosition = holder.getAdapterPosition();
                if (adapterPosition != RecyclerView.NO_POSITION) {
                    listener.onDeleteClick(trip, adapterPosition);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return tripList.size();
    }

    public void updateTrips(List<Trip> newTrips) {
        this.tripList = newTrips;
        notifyDataSetChanged();
    }

    public void removeTrip(int position) {
        if (position >= 0 && position < tripList.size()) {
            tripList.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, tripList.size());
        }
    }

    static class TripViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        ImageView ivDestination;
        TextView tvDestination;
        TextView tvDateRange;
        TextView tvBudget;
        TextView tvSpent;
        TextView tvStatus;
        ProgressBar progressBar;
        ImageButton btnDelete;

        public TripViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardView);
            ivDestination = itemView.findViewById(R.id.ivDestination);
            tvDestination = itemView.findViewById(R.id.tvDestination);
            tvDateRange = itemView.findViewById(R.id.tvDateRange);
            tvBudget = itemView.findViewById(R.id.tvBudget);
            tvSpent = itemView.findViewById(R.id.tvSpent);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            progressBar = itemView.findViewById(R.id.progressBar);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}