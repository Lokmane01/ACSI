package com.lk.acsiapp;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Objects;

public class Address {
    private String address;
    private String city;
    private String state;
    private String CodePostal;

    public Address() {
    }
    public Address(String address, String city, String state, String CodePostal) {
        this.address = address;
        this.city = city;
        this.state = state;
        this.CodePostal = CodePostal;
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

    public String getCodePostal() {
        return CodePostal;
    }

    public void setCodePostal(String CodePostal) {
        this.CodePostal = CodePostal;
    }

    interface GetAddress{
        void get(Address address);
    }
    public static void get(String userId, GetAddress getAddress){
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference().child("users");
        ref.child(userId).child("Address").get().addOnCompleteListener(new OnCompleteListener<DataSnapshot>() {
            @Override
            public void onComplete(@NonNull Task<DataSnapshot> task) {
                if (task.isSuccessful()) getAddress.get(task.getResult().getValue(Address.class));
                else getAddress.get(null);
            }
        });
    }
    public static void save(String userId, Address address, Status status){
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference().child("users");
        ref.child(userId).child("Address").setValue(address).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                status.getStatus(task.isSuccessful());
            }
        });
    }

}
