package com.example.mikuy_01;

import com.google.firebase.firestore.GeoPoint;

public class Address {
    private String id;
    private String name;
    private String fullAddress;
    private GeoPoint location;
    private boolean isDefault;

    public Address() {
        // Needed for Firestore
    }

    public Address(String id, String name, String fullAddress, GeoPoint location, boolean isDefault) {
        this.id = id;
        this.name = name;
        this.fullAddress = fullAddress;
        this.location = location;
        this.isDefault = isDefault;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getFullAddress() {
        return fullAddress;
    }

    public void setFullAddress(String fullAddress) {
        this.fullAddress = fullAddress;
    }

    public GeoPoint getLocation() {
        return location;
    }

    public void setLocation(GeoPoint location) {
        this.location = location;
    }

    public boolean isDefault() {
        return isDefault;
    }

    public void setDefault(boolean aDefault) {
        isDefault = aDefault;
    }
}
