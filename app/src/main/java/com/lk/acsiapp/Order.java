package com.lk.acsiapp;

import android.util.Log;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;

public class Order {
    private String id;
    private String cId;
    private String iId;
    private String name;
    private String imgName;
    private float price;
    private int quantity;
    private Long timeStamp;

    public Order() {
    }

    public Order(String cId, String iId, String name, String imgName, float price, int quantity) {
        this.cId = cId;
        this.iId = iId;
        this.name = name;
        this.imgName = imgName;
        this.price = price;
        this.quantity = quantity;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getiId() {
        return iId;
    }

    public void setiId(String iId) {
        this.iId = iId;
    }

    public String getcId() {
        return cId;
    }

    public void setcId(String cId) {
        this.cId = cId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getImgName() {
        return imgName;
    }

    public void setImgName(String imgName) {
        this.imgName = imgName;
    }

    public float getPrice() {
        return price;
    }

    public void setPrice(float price) {
        this.price = price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public Long getTimeStamp() {
        return timeStamp;
    }

    public void setTimeStamp(Long timeStamp) {
        this.timeStamp = timeStamp;
    }

    interface GetOrders{
        void getAll(ArrayList<Order> orders);
    }
    public static void getOrders(String userId, GetOrders getOrders){
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference().child("orders").child(userId);
        ArrayList<Order> orders = new ArrayList<Order>();
        ref.get().addOnCompleteListener(new OnCompleteListener<DataSnapshot>() {
            @Override
            public void onComplete(@NonNull Task<DataSnapshot> task) {
                if(task.isSuccessful())
                    for(DataSnapshot ds:task.getResult().getChildren()){
                        orders.add(ds.getValue(Order.class));
                    }
                getOrders.getAll(orders);
            }
        });
    }
    interface Status{
        void getStatus(boolean status);
    }
    public static void deleteOrder(String userId, String id,  Status status){
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference().child("orders").child(userId).child(id);
        ref.removeValue().addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                if(task.isSuccessful()) status.getStatus(true);
                else status.getStatus(false);
            }
        });
    }
    public static void editOrder(String userId, Order order,  Status status){
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference().child("orders").child(userId).child(order.getId());
        ref.setValue(order).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                if(task.isSuccessful()) status.getStatus(true);
                else status.getStatus(false);
            }
        });
    }
    public static void addOrders(String userId, ArrayList<Order> orders, Status status){
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference().child("orders").child(userId);
        for (Order order:orders) {
            String key = ref.push().getKey();
            order.setId(key);
            ref.child(key).setValue(order).addOnCompleteListener(new OnCompleteListener<Void>() {
                @Override
                public void onComplete(@NonNull Task<Void> task) {
                    if(task.isSuccessful() && orders.size()-1==orders.indexOf(order))
                        status.getStatus(true);
                }
            });
        }
    }
}
