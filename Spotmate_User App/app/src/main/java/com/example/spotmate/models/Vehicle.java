package com.example.spotmate.models;

public class Vehicle {

    private String id;  // Add this line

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


    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setIcon(int icon) {
        this.icon = icon;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public void setRegistrationYear(String registrationYear) {
        this.registrationYear = registrationYear;
    }

    public void setBrandName(String brandName) {
        this.brandName = brandName;
    }
}
