package com.example.spotmate.models;

public class TemporaryBooking {
    private String userId;
    private String parkingLotId;
    private long selectedDate;
    private String selectedVehicleId;
    private int duration;

    private String formattedDate;
    private long startTime;
    private long endTime;
    private int totalCost;

    // Default constructor for Firebase
    public TemporaryBooking() {}

    // Parametrized constructor
    public TemporaryBooking(String userId, String parkingLotId, String selectedVehicleId, long selectedDate,String formattedDate, int duration, long startTime, long endTime, int totalCost) {
        this.userId = userId;
        this.parkingLotId = parkingLotId;
        this.selectedVehicleId=selectedVehicleId;
        this.selectedDate = selectedDate;
        this.duration = duration;
        this.formattedDate=formattedDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.totalCost = totalCost;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getParkingLotId() {
        return parkingLotId;
    }

    public void setParkingLotId(String parkingLotId) {
        this.parkingLotId = parkingLotId;
    }

    public long getSelectedDate() {
        return selectedDate;
    }

    public void setSelectedDate(long selectedDate) {
        this.selectedDate = selectedDate;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public long getEndTime() {
        return endTime;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    public int getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(int totalCost) {
        this.totalCost = totalCost;
    }

    public String getFormattedTime() {
        return formattedDate;
    }

    public void setFormattedDate(String formattedDate) {
        this.formattedDate = formattedDate;

    }

    public String getSelectedVehicleId() {
        return selectedVehicleId;
    }

    public void setSelectedVehicleId(String selectedVehicleId) {
        this.selectedVehicleId = selectedVehicleId;
    }
}
