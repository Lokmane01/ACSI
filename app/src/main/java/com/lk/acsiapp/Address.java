package com.lk.acsiapp;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Objects;

public class Address {
    private String address;
    private String city;
    private String state;
    private String zip;

    public Address(String address, String city, String state, String zip) {
        this.address = address;
        this.city = city;
        this.state = state;
        this.zip = zip;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getZip() {
        return zip;
    }

    public void setZip(String zip) {
        this.zip = zip;
    }

    public void save(String id, String address, String city, String state, String zip){
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference().child("users");
        ref.child(id).child('Address').setValue(new Address(String address, String city, String state, String zip));
    }

}
