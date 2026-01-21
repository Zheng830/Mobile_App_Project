package com.example.smartcampus2;

public class CampusBuilding {
    private String name;
    private double latitude;
    private double longitude;
    private String description;
    private String category;

    public CampusBuilding(String name, double latitude, double longitude, String description, String category) {
        this.name = name;
        this.latitude = latitude;
        this.longitude = longitude;
        this.description = description;
        this.category = category;
    }

    public String getName() { return name; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
}
