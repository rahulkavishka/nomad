package com.example.travelplannerapp;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class PackingAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_ITEM = 1;

    private List<Object> items;
    private Context context;
    private OnItemCheckListener checkListener;
    private OnItemLongClickListener longClickListener;

    public interface OnItemCheckListener {
        void onItemCheck(PackingItem item, boolean isChecked);
    }

    public interface OnItemLongClickListener {
        void onItemLongClick(PackingItem item);
    }

    public PackingAdapter(Context context, List<Object> items, OnItemCheckListener checkListener, OnItemLongClickListener longClickListener) {
        this.context = context;
        this.items = items;
        this.checkListener = checkListener;
        this.longClickListener = longClickListener;
    }

    @Override
    public int getItemViewType(int position) {
        if (items.get(position) instanceof String) {
            return TYPE_HEADER;
        } else {
            return TYPE_ITEM;
        }
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_HEADER) {
            View view = LayoutInflater.from(context).inflate(R.layout.item_packing_header, parent, false);
            return new HeaderViewHolder(view);
        } else {
            View view = LayoutInflater.from(context).inflate(R.layout.item_packing, parent, false);
            return new ItemViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder.getItemViewType() == TYPE_HEADER) {
            HeaderViewHolder headerHolder = (HeaderViewHolder) holder;
            String headerTitle = (String) items.get(position);
            headerHolder.tvHeaderTitle.setText(headerTitle);
        } else {
            ItemViewHolder itemHolder = (ItemViewHolder) holder;
            PackingItem item = (PackingItem) items.get(position);

            itemHolder.tvItemName.setText(item.getItemName());
            itemHolder.cbItem.setChecked(item.isPacked());

            applyStrikethrough(itemHolder.tvItemName, item.isPacked());

            itemHolder.itemView.setOnClickListener(v -> {
                boolean newState = !itemHolder.cbItem.isChecked();
                itemHolder.cbItem.setChecked(newState);
                applyStrikethrough(itemHolder.tvItemName, newState);

                if (checkListener != null) {
                    checkListener.onItemCheck(item, newState);
                }
            });

            itemHolder.cbItem.setOnClickListener(v -> {
                boolean newState = itemHolder.cbItem.isChecked();
                applyStrikethrough(itemHolder.tvItemName, newState);

                if (checkListener != null) {
                    checkListener.onItemCheck(item, newState);
                }
            });

            itemHolder.itemView.setOnLongClickListener(v -> {
                if (longClickListener != null) {
                    longClickListener.onItemLongClick(item);
                    return true;
                }
                return false;
            });
        }
    }

    private void applyStrikethrough(TextView textView, boolean isChecked) {
        if (isChecked) {
            textView.setPaintFlags(textView.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            textView.setTextColor(Color.GRAY);
        } else {
            textView.setPaintFlags(textView.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            textView.setTextColor(Color.BLACK);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public void setItems(List<Object> items) {
        this.items = items;
        notifyDataSetChanged();
    }

    static class HeaderViewHolder extends RecyclerView.ViewHolder {
        TextView tvHeaderTitle;
        public HeaderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvHeaderTitle = itemView.findViewById(R.id.tvHeaderTitle);
        }
    }

    static class ItemViewHolder extends RecyclerView.ViewHolder {
        CheckBox cbItem;
        TextView tvItemName;

        public ItemViewHolder(@NonNull View itemView) {
            super(itemView);
            cbItem = itemView.findViewById(R.id.cbPackingItem);
            tvItemName = itemView.findViewById(R.id.tvItemName);
        }
    }
}