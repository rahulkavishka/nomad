package com.example.travelplannerapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.travelplannerapp.R;
import com.example.travelplannerapp.DestinationExplore;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class DestinationCardAdapter extends RecyclerView.Adapter<DestinationCardAdapter.ViewHolder> {

    private Context context;
    private List<DestinationExplore> destinationList;
    private OnDestinationClickListener listener;
    private Set<String> favoriteDestinations;

    public interface OnDestinationClickListener {
        void onDestinationClick(DestinationExplore destination);
        void onFavoriteClick(DestinationExplore destination, boolean isFavorite);
    }

    public DestinationCardAdapter(Context context, List<DestinationExplore> destinationList, OnDestinationClickListener listener) {
        this.context = context;
        this.destinationList = destinationList;
        this.listener = listener;
        this.favoriteDestinations = new HashSet<>();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_destination_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DestinationExplore destination = destinationList.get(position);
        String destinationKey = destination.getName() + "_" + destination.getCountry();

        holder.tvDestinationName.setText(destination.getFullName());
        holder.tvRating.setText(String.format("%.1f", destination.getRating()));

        if (destination.getCategory() != null && !destination.getCategory().isEmpty()) {
            holder.tvCategory.setText(destination.getCategory());
            holder.tvCategory.setVisibility(View.VISIBLE);
        } else {
            holder.tvCategory.setVisibility(View.GONE);
        }

        if (destination.getImageUrl() != null && !destination.getImageUrl().isEmpty()) {
            Glide.with(context)
                    .load(destination.getImageUrl())
                    .placeholder(R.drawable.ic_destination_placeholder)
                    .error(R.drawable.ic_destination_placeholder)
                    .centerCrop()
                    .into(holder.ivDestinationImage);
        } else {
            holder.ivDestinationImage.setImageResource(R.drawable.ic_destination_placeholder);
        }

        boolean isFavorite = favoriteDestinations.contains(destinationKey);
        updateFavoriteButton(holder.btnFavorite, isFavorite);

        holder.cardDestination.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDestinationClick(destination);
            }
        });

        holder.btnFavorite.setOnClickListener(v -> {
            boolean newFavoriteState = !favoriteDestinations.contains(destinationKey);

            if (newFavoriteState) {
                favoriteDestinations.add(destinationKey);
            } else {
                favoriteDestinations.remove(destinationKey);
            }

            updateFavoriteButton(holder.btnFavorite, newFavoriteState);

            v.performHapticFeedback(android.view.HapticFeedbackConstants.CONTEXT_CLICK);

            if (listener != null) {
                listener.onFavoriteClick(destination, newFavoriteState);
            }
        });
    }

    private void updateFavoriteButton(ImageButton button, boolean isFavorite) {
        if (isFavorite) {
            button.setImageResource(R.drawable.ic_favorite_filled);
            button.setColorFilter(ContextCompat.getColor(context, R.color.red_favorite));
        } else {
            button.setImageResource(R.drawable.ic_favorite_border);
            button.setColorFilter(ContextCompat.getColor(context, R.color.white));
        }
    }

    @Override
    public int getItemCount() {
        return destinationList.size();
    }

    public void updateDestinations(List<DestinationExplore> newDestinations) {
        this.destinationList = newDestinations;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardDestination;
        ImageView ivDestinationImage;
        TextView tvDestinationName;
        TextView tvRating;
        TextView tvCategory;
        ImageButton btnFavorite;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardDestination = itemView.findViewById(R.id.cardDestination);
            ivDestinationImage = itemView.findViewById(R.id.ivDestinationImage);
            tvDestinationName = itemView.findViewById(R.id.tvDestinationName);
            tvRating = itemView.findViewById(R.id.tvRating);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            btnFavorite = itemView.findViewById(R.id.btnFavorite);
        }
    }
}