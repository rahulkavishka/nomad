package com.example.travelplannerapp;

public class PackingItem {
    private long id;
    private String category;
    private String itemName;
    private boolean isPacked;

    public PackingItem(long id, String category, String itemName, boolean isPacked) {
        this.id = id;
        this.category = category;
        this.itemName = itemName;
        this.isPacked = isPacked;
    }

    public long getId() { return id; }
    public String getCategory() { return category; }
    public String getItemName() { return itemName; }
    public boolean isPacked() { return isPacked; }

    public void setPacked(boolean packed) {
        isPacked = packed;
    }
}