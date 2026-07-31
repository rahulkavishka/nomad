package com.example.travelplannerapp;

public class DestinationExplore {
    private String name;
    private String country;
    private String imageUrl;
    private double rating;
    private String description;
    private String category;

    public DestinationExplore() {
    }

    public DestinationExplore(String name, String country, String imageUrl, double rating, String description, String category) {
        this.name = name;
        this.country = country;
        this.imageUrl = imageUrl;
        this.rating = rating;
        this.description = description;
        this.category = category;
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

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getFullName() {
        return name + ", " + country;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DestinationExplore that = (DestinationExplore) o;
        return name.equals(that.name) && country.equals(that.country);
    }

    @Override
    public int hashCode() {
        return name.hashCode() + country.hashCode();
    }
}