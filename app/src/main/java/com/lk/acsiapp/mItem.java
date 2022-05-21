package com.lk.acsiapp;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Log;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.ArrayList;
import java.util.HashMap;

public class mItem {
    private String id;
    private String name;
    private String imgName;
    private float price;
    private int orderNumber;
    private int availableNumber;

    public mItem() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public int getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(int orderNumber) {
        this.orderNumber = orderNumber;
    }

    public int getAvailableNumber() {
        return availableNumber;
    }

    public void setAvailableNumber(int availableNumber) {
        this.availableNumber = availableNumber;
    }

    interface GetItems{
        void getAll(ArrayList<mItem> items);
    }
    public static void getCategoryItems(String categoryId, mItem.GetItems getItems){
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference().child("mCategories").child(categoryId).child("items");
        ArrayList<mItem> mItems = new ArrayList<mItem>();
        ref.get().addOnCompleteListener(new OnCompleteListener<DataSnapshot>() {
            @Override
            public void onComplete(@NonNull Task<DataSnapshot> task) {
                if(task.isSuccessful())
                    for(DataSnapshot ds:task.getResult().getChildren()){
                        mItems.add(ds.getValue(mItem.class));
                    }
                getItems.getAll(mItems);
            }
        });
    }


    interface Getc{
        void getAll(HashMap<String, ArrayList<String>> cart);
    }
    public static void getCart(String userId, Getc getc){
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
                        getc.getAll(cart);
                    }
            }
        });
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


    interface GetcItems{
        void getAll(ArrayList<Order> items);
    }
    public static void getCartItems(String userId, GetcItems getcItems){
        getCart(userId, new Getc() {
            @Override
            public void getAll(HashMap<String, ArrayList<String>> cart) {
                ArrayList<Order> cItems = new ArrayList<Order>();
                for (String k:cart.keySet()) {
                    DatabaseReference ref = FirebaseDatabase.getInstance().getReference().child("mCategories").child(k).child("items");
                    ref.get().addOnCompleteListener(new OnCompleteListener<DataSnapshot>() {
                        @Override
                        public void onComplete(@NonNull Task<DataSnapshot> task) {
                            if(task.isSuccessful())
                                for(DataSnapshot ds:task.getResult().getChildren()){
                                    mItem item = ds.getValue(mItem.class);
                                    if(cart.get(k).contains(item.getId()))
                                        cItems.add(new Order(item.getName(), item.getImgName(), item.getPrice(), 0));
                                }
                            getcItems.getAll(cItems);
                        }
                    });
                }
            }
        });
    }

    interface GetImage{
        void Image(Bitmap bitmap);
    }
    public static void getItemImg(String imgName, GetImage getImage){
        StorageReference islandRef = FirebaseStorage.getInstance().getReference().child("images/items/"+imgName);

        final long ONE_MEGABYTE = 1024 * 1024;
        islandRef.getBytes(ONE_MEGABYTE).addOnSuccessListener(new OnSuccessListener<byte[]>() {
            @Override
            public void onSuccess(byte[] bytes) {
                Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                getImage.Image(bitmap);

            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception exception) {
                // Handle any errors
            }
        });
    }
}
