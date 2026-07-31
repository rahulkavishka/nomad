package com.example.travelplannerapp;

public class ExpenseItem {
    private long id;
    private String type;
    private String description;
    private String date;
    private double price;

    public ExpenseItem(long id, String type, String description, String date, double price) {
        this.id = id;
        this.type = type;
        this.description = description;
        this.date = date;
        this.price = price;
    }

    public long getId() { return id; }
    public String getType() { return type; }
    public String getDescription() { return description; }
    public String getDate() { return date; }
    public double getPrice() { return price; }
}