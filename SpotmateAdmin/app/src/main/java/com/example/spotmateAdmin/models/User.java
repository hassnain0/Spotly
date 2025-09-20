package com.example.spotmateAdmin.models;

public class User {
    public String firstName;
    public String lastName;
    public String cnic;

    public String email;
    public String phone;
    public String dateOfBirth;
    public String gender;
    public String profileImage;

    public User() {
        // Default constructor required for calls to DataSnapshot.getValue(User.class)
    }
    public User(String firstName, String lastName, String cnic, String email, String phone, String dateOfBirth, String gender) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.cnic = cnic;
        this.email = email;
        this.phone = phone;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
    }


    public String getFirstName() {
        return firstName;
    }
    public String getLastName() {
        return lastName;
    }
    public String getCnic() {
        return cnic;
    }
    public String getEmail() {
        return email;
    }
    public String getPhone() {
        return phone;
    }
    public String getGender() {
        return gender;
    }
    public String getDateOfBirth() {
        return dateOfBirth;
    }
    public String getProfileImage() {
        return profileImage;
    }
}