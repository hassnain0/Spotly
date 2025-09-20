package com.example.spotmateAdmin.models;

public class Vehicle {
    String userId;
    private int icon;
    private String name;
    private String number;
    private String registrationYear;
    private String brandName;
    // No-argument constructor
    public Vehicle() {
    }
    public Vehicle(int icon, String name, String number,String brandName, String registrationYear) {
        this.icon = icon;
        this.name = name;
        this.number = number;
        this.brandName=brandName;
        this.registrationYear=registrationYear;
    }

    public int getIcon() {
        return icon;
    }

    public String getName() {
        return name;
    }

    public String getNumber() {
        return number;
    }
    public String getUserId() {
        return userId;
    }


    public String getRegistrationYear(){
        return registrationYear;
    }
    public String getBrandName()
    {
        return brandName;
    }

    public void setUserId(String userId) {
        this.userId=userId;
    }
}
