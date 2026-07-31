package com.example.travelplannerapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ItineraryAdapter extends RecyclerView.Adapter<ItineraryAdapter.ViewHolder> {

    private List<ItineraryItem> itemList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onEditClick(ItineraryItem item);
        void onDeleteClick(ItineraryItem item);
    }

    public ItineraryAdapter(List<ItineraryItem> itemList, OnItemClickListener listener) {
        this.itemList = itemList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_itinerary, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ItineraryItem item = itemList.get(position);

        holder.tvDate.setText(item.getDate());
        holder.tvTime.setText(item.getTime());
        holder.tvActivity.setText(item.getActivity());
        holder.tvLocation.setText(item.getLocation());

        if (item.getNotes() != null && !item.getNotes().isEmpty()) {
            holder.tvNotes.setText(item.getNotes());
            holder.tvNotes.setVisibility(View.VISIBLE);
        } else {
            holder.tvNotes.setVisibility(View.GONE);
        }

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditClick(item);
            }
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    public void setItems(List<ItineraryItem> itemList) {
        this.itemList = itemList;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvTime, tvActivity, tvLocation, tvNotes;
        ImageButton btnEdit, btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tvItineraryDate);
            tvTime = itemView.findViewById(R.id.tvItineraryTime);
            tvActivity = itemView.findViewById(R.id.tvItineraryActivity);
            tvLocation = itemView.findViewById(R.id.tvItineraryLocation);
            tvNotes = itemView.findViewById(R.id.tvItineraryNotes);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}