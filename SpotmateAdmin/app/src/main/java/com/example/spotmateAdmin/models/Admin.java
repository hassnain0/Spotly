package com.example.spotmateAdmin.models;

public class Admin {
    public String fullname;
    public String cnic;

    public String email;

    public Admin() {
        // Default constructor required for calls to DataSnapshot.getValue(User.class)
    }
    public Admin(String fullname,String cnic, String email) {
this.fullname=fullname;
        this.cnic = cnic;
        this.email = email;

    }



    public String getCnic() {
        return cnic;
    }
    public String getEmail() {
        return email;
    }

}