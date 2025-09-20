package com.example.spotmate.models;


public class ParkingLot {
    private String id;

    String name;
    String address;
    String PhoneNumber;
    private boolean isSaved;

    String perHourRate;
    String description;
    String imageUrl;
    String adminUid;
    double longitude;
    double latitude;

    public ParkingLot()
    {}
    public ParkingLot(String name, String address, String phoneNumber, String perHourRate, String description, String imageUrl, String adminUid, double longitude, double latitude) {
        this.name = name;
        this.address = address;
        this.PhoneNumber = phoneNumber;
        this.perHourRate = perHourRate;
        this.description = description;
        this.imageUrl = imageUrl;
        this.adminUid = adminUid;
        this.longitude = longitude;
        this.latitude = latitude;
    }


    public double getLongitude() {
        return longitude;
    }

    public double getLatitude() {
        return latitude;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public String getPerHourRate() {
        return perHourRate;
    }

    public String getDescription() {
        return description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getAdminUid() {
        return adminUid;
    }

    public boolean isSaved() {
        return isSaved;
    }


    public void setSaved(boolean saved) {
        this.isSaved = saved;
    }

    public boolean getisSaved() {
       return this.isSaved ;
    }

    public String getPhoneNumber() {
        return PhoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.PhoneNumber = phoneNumber;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

}