package com.example.spotmateAdmin.models;
public class ParkingSlot {
    private String slotName;
    private String status;
    String scanned;
    private String adminId;

    // Default constructor for Firebase
    public ParkingSlot() {}


    public ParkingSlot(String slotName, String status,String scanned,String adminId) {
        this.slotName = slotName;
        this.status = status;
        this.scanned = scanned;
        this.adminId=adminId;
    }

    public  String getAdminId(){
        return  adminId;
    }
    public void setAdminId(String adminId){
        this.adminId=adminId;
    }
    public String getSlotName() {
        return slotName;
    }

    public void setSlotName(String slotName) {
        this.slotName = slotName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
    public void setScanned(String scanned) {
        this.scanned = scanned;
    }

    public String retrieveName() {
        return slotName;
    }
    public String getScanned(){
        return this.scanned;
    }
}