package com.example.travelplannerapp;

public class Destination {
    private String name;
    private String country;
    private String imageUrl;
    private double rating;
    private String description;

    public Destination() {
    }

    public Destination(String name, String country, String imageUrl, double rating, String description) {
        this.name = name;
        this.country = country;
        this.imageUrl = imageUrl;
        this.rating = rating;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getFullName() {
        return name + ", " + country;
    }
}
