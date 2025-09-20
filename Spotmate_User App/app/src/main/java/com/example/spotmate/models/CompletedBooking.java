package com.example.spotmate.models;


public class CompletedBooking {
    public long duration;
    public long endTime;
    public String parkingLotId;
    public String scanStatus;
    public long selectedDate;
    public String selectedSlotId;
    public String selectedVehicleId;
    public long startTime;
    public String status;
    public double totalCost;
    public String userId;
    private String bookingId;

    public CompletedBooking() {
        // Default constructor required for calls to DataSnapshot.getValue(CompletedBooking.class)
    }

    public CompletedBooking(long duration, long endTime, String parkingLotId, String scanStatus, long selectedDate, String selectedSlotId, String selectedVehicleId, long startTime, String status, double totalCost, String userId) {
        this.duration = duration;
        this.endTime = endTime;
        this.parkingLotId = parkingLotId;
        this.scanStatus = scanStatus;
        this.selectedDate = selectedDate;
        this.selectedSlotId = selectedSlotId;
        this.selectedVehicleId = selectedVehicleId;
        this.startTime = startTime;
        this.status = status;
        this.totalCost = totalCost;
        this.userId = userId;
    }

    public long getDuration() {
        return duration;
    }

    public void setDuration(long duration) {
        this.duration = duration;
    }

    public long getEndTime() {
        return endTime;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    public String getParkingLotId() {
        return parkingLotId;
    }

    public void setParkingLotId(String parkingLotId) {
        this.parkingLotId = parkingLotId;
    }

    public String getScanStatus() {
        return scanStatus;
    }

    public void setScanStatus(String scanStatus) {
        this.scanStatus = scanStatus;
    }

    public long getSelectedDate() {
        return selectedDate;
    }

    public void setSelectedDate(long selectedDate) {
        this.selectedDate = selectedDate;
    }

    public String getSelectedSlotId() {
        return selectedSlotId;
    }

    public void setSelectedSlotId(String selectedSlotId) {
        this.selectedSlotId = selectedSlotId;
    }

    public String getSelectedVehicleId() {
        return selectedVehicleId;
    }

    public void setSelectedVehicleId(String selectedVehicleId) {
        this.selectedVehicleId = selectedVehicleId;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(double totalCost) {
        this.totalCost = totalCost;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getBookingId() {
        return bookingId;
    }

    public void setBookingId(String bookingId) {
        this.bookingId = bookingId;
    }
}
