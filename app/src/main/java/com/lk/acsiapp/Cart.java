package com.lk.acsiapp;

import android.util.Log;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.HashMap;

public class Cart {
    String items;

    public Cart() {
    }

    public String getItems() {
        return items;
    }

    public void setItems(String items) {
        this.items = items;
    }

    interface GetCart{
        void getAll(HashMap<String, ArrayList<String>> cart);
    }
    public static void getCart(String userId, GetCart getCart){
        HashMap<String, ArrayList<String>> cart = new HashMap<String, ArrayList<String>>();
        DatabaseReference refO = FirebaseDatabase.getInstance().getReference().child("users").child(userId).child("cart");
        refO.get().addOnCompleteListener(new OnCompleteListener<DataSnapshot>() {
            @Override
            public void onComplete(@NonNull Task<DataSnapshot> task) {
                if(task.isSuccessful())
                    if(task.getResult().getValue(String.class)!=null){
                        String s = task.getResult().getValue(String.class);
                        if(!s.equals("")) {
                            String[] os = s.split(",");
                            for (String o : os) {
                                if (cart.get(o.split("-")[0]) == null) {
                                    ArrayList<String> i = new ArrayList<String>();
                                    i.add(o.split("-")[1]);
                                    cart.put(o.split("-")[0], i);
                                } else cart.get(o.split("-")[0]).add(o.split("-")[1]);
                            }
                        }
                    }
                getCart.getAll(cart);
            }
        });
    }
    public static void emptyCart(String userId){
        String s="";
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference().child("users").child(userId).child("cart");
        ref.setValue(s);
    }
    public static void addToCart(String userId ,String cId, String iId, HashMap<String, ArrayList<String>> cart){
        if(cart.get(cId)!=null) {
            if (!cart.get(cId).contains(iId)) cart.get(cId).add(iId);
        } else{
            cart.put(cId,new ArrayList<String>());
            cart.get(cId).add(iId);
        }
        String s="";
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference().child("users").child(userId).child("cart");
        for (String k:cart.keySet()) {
            for (String id:cart.get(k)) {
                s+=k+"-"+id+",";
            }
        }
        s = s.substring(0,s.length()-1);
        ref.setValue(s);
    }
    public static void removeFromCart(String userId ,String cId, String iId, HashMap<String, ArrayList<String>> cart){
        if(cart.get(cId)!=null) {
            Log.d("lok01lk", "0: "+cart.toString());
            if (cart.get(cId).contains(iId)) cart.get(cId).remove(iId);
            Log.d("lok01lk", "1: "+cart.toString());
        }
        String s="";
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference().child("users").child(userId).child("cart");
        for (String k:cart.keySet()) {
            for (String id:cart.get(k)) {
                s+=k+"-"+id+",";
            }
        }
        if(!s.equals("")) s = s.substring(0,s.length()-1);
        ref.setValue(s);
    }

}
