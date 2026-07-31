package com.example.travelplannerapp;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class ExpensesAdapter extends RecyclerView.Adapter<ExpensesAdapter.ViewHolder> {

    private List<ExpenseItem> itemList;
    private Context context;
    private OnItemLongClickListener longClickListener;
    public interface OnItemLongClickListener {
        void onItemLongClick(ExpenseItem item);
    }

    public ExpensesAdapter(Context context, List<ExpenseItem> itemList, OnItemLongClickListener longClickListener) {
        this.context = context;
        this.itemList = itemList;
        this.longClickListener = longClickListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_expense, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ExpenseItem item = itemList.get(position);

        holder.tvDescription.setText(item.getDescription());
        holder.tvCategoryDate.setText(item.getType() + " • " + item.getDate());

        NumberFormat formatter = NumberFormat.getCurrencyInstance(Locale.US);
        holder.tvPrice.setText(formatter.format(item.getPrice()));

        switch (item.getType()) {
            case "Accommodation":
                holder.ivIcon.setImageResource(R.drawable.hotel_icon);
                setIconBackground(holder.ivIcon, "#34A853"); // Green
                break;
            case "Transport":
                holder.ivIcon.setImageResource(R.drawable.flight_icon);
                setIconBackground(holder.ivIcon, "#FBBC05"); // Yellow
                break;
            case "Food":
                holder.ivIcon.setImageResource(R.drawable.food_icon);
                setIconBackground(holder.ivIcon, "#7C4DFF"); // Purple
                break;
            case "Activities":
                holder.ivIcon.setImageResource(R.drawable.activity_icon);
                setIconBackground(holder.ivIcon, "#4285F4"); // Blue
                break;
            default:
                holder.ivIcon.setImageResource(android.R.drawable.ic_menu_help);
                setIconBackground(holder.ivIcon, "#9E9E9E"); // Grey
                break;
        }

        holder.itemView.setOnLongClickListener(v -> {
            if (longClickListener != null) {
                longClickListener.onItemLongClick(item);
                return true;
            }
            return false;
        });
    }

    private void setIconColor(ImageView iv, String colorString) {
        ImageViewCompat.setImageTintList(iv, ColorStateList.valueOf(Color.parseColor(colorString)));
        iv.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(colorString + "20")));
    }

    private void setIconBackground(ImageView iv, String colorString) {
        iv.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(colorString + "20")));
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    public void setItems(List<ExpenseItem> itemList) {
        this.itemList = itemList;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivIcon;
        TextView tvDescription, tvCategoryDate, tvPrice;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivIcon = itemView.findViewById(R.id.ivExpenseIcon);
            tvDescription = itemView.findViewById(R.id.tvExpenseDescription);
            tvCategoryDate = itemView.findViewById(R.id.tvExpenseCategoryDate);
            tvPrice = itemView.findViewById(R.id.tvExpensePrice);
        }
    }
}