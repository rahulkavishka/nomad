package com.example.travelplannerapp;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.widget.ImageViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class CategorySpendingAdapter extends RecyclerView.Adapter<CategorySpendingAdapter.ViewHolder> {

    private List<CategorySpending> itemList;
    private Context context;
    private double totalOverallSpent;

    public CategorySpendingAdapter(Context context, List<CategorySpending> itemList, double totalOverallSpent) {
        this.context = context;
        this.itemList = itemList;
        this.totalOverallSpent = totalOverallSpent;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_category_spending, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CategorySpending item = itemList.get(position);

        holder.tvCategoryName.setText(item.getCategory());

        NumberFormat formatter = NumberFormat.getCurrencyInstance(Locale.US);
        holder.tvCategoryTotal.setText(formatter.format(item.getTotalAmount()));

        String colorHex;
        switch (item.getCategory()) {
            case "Accommodation":
                colorHex = "#34A853"; // Green
                break;
            case "Transport":
                colorHex = "#FBBC05"; // Yellow
                break;
            case "Food":
                colorHex = "#7C4DFF"; // Purple
                break;
            case "Activities":
                colorHex = "#4285F4"; // Blue
                break;
            default:
                colorHex = "#9E9E9E"; // Grey
                break;
        }

        int color = Color.parseColor(colorHex);
        holder.pbCategory.setProgressTintList(ColorStateList.valueOf(color));

        if (totalOverallSpent > 0) {
            int progress = (int) ((item.getTotalAmount() / totalOverallSpent) * 100);
            holder.pbCategory.setProgress(progress);
        } else {
            holder.pbCategory.setProgress(0);
        }
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategoryName, tvCategoryTotal;
        ProgressBar pbCategory;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategoryName = itemView.findViewById(R.id.tvCategoryName);
            tvCategoryTotal = itemView.findViewById(R.id.tvCategoryTotal);
            pbCategory = itemView.findViewById(R.id.pbCategory);
        }
    }
}