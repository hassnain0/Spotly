package com.example.spotmate.models;

import java.util.Date;

public class BookingData {
    private ParkingLot selectedParkingLot;
    private Vehicle selectedCar;
    private Date startDate;
    private Date endDate;
    private String startTime;
    private String endTime;
    private double totalFee;
    private ParkingSpot selectedParkingSpot;
    private PaymentMethod selectedPaymentMethod;

    public ParkingLot getSelectedParkingLot() {
        return selectedParkingLot;
    }

    public void setSelectedParkingLot(ParkingLot selectedParkingLot) {
        this.selectedParkingLot = selectedParkingLot;
    }

    public Vehicle getSelectedCar() {
        return selectedCar;
    }

    public void setSelectedCar(Vehicle selectedCar) {
        this.selectedCar = selectedCar;
    }

    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public double getTotalFee() {
        return totalFee;
    }

    public void setTotalFee(double totalFee) {
        this.totalFee = totalFee;
    }

    public ParkingSpot getSelectedParkingSpot() {
        return selectedParkingSpot;
    }

    public void setSelectedParkingSpot(ParkingSpot selectedParkingSpot) {
        this.selectedParkingSpot = selectedParkingSpot;
    }

    public PaymentMethod getSelectedPaymentMethod() {
        return selectedPaymentMethod;
    }

    public void setSelectedPaymentMethod(PaymentMethod selectedPaymentMethod) {
        this.selectedPaymentMethod = selectedPaymentMethod;
    }
}

