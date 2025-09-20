package com.example.spotmateAdmin.models;

public class ParkingLot {
        private String id;
        String name;
        String address;
        String PhoneNumber;

        String perHourRate;
        String description;
        String imageUrl;
        String adminUid;
        double longitude;
        double latitude;
        // Fields for storing the calculated counts
        private int availableCount;
        private int occupiedCount;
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

        public String getId() {
                return id;
        }

        public void setId(String id) {
                this.id = id;
        }
        public double getLongitude() {
                return longitude;
        }

        public String getPhoneNumber(){
                return PhoneNumber;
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
        // Getters for the counts
        public int getAvailableCount() {
                return availableCount;
        }

        public int getOccupiedCount() {
                return occupiedCount;
        }
        // Methods to set the counts (if you decide to calculate these counts outside of ParkingLot class)
        public void setAvailableCount(int availableCount) {
                this.availableCount = availableCount;
        }

        public void setOccupiedCount(int occupiedCount) {
                this.occupiedCount = occupiedCount;
        }
}