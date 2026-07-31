package com.example.travelplannerapp;

public class CategorySpending {
    private String category;
    private double totalAmount;

    public CategorySpending(String category, double totalAmount) {
        this.category = category;
        this.totalAmount = totalAmount;
    }

    public String getCategory() {
        return category;
    }

    public double getTotalAmount() {
        return totalAmount;
    }
}