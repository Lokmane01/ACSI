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



    interface GetcItems{
        void getAll(ArrayList<Order> items,HashMap<String, ArrayList<String>> cart);
    }
    public static void getCartItems(String userId, GetcItems getcItems){
        Cart.getCart(userId, new Cart.GetCart() {
            @Override
            public void getAll(HashMap<String, ArrayList<String>> cart) {
                ArrayList<Order> cItems = new ArrayList<Order>();
                if(cart.isEmpty()) getcItems.getAll(cItems,cart);
                else
                    for (String k:cart.keySet()) {
                        DatabaseReference ref = FirebaseDatabase.getInstance().getReference().child("mCategories").child(k).child("items");
                        ref.get().addOnCompleteListener(new OnCompleteListener<DataSnapshot>() {
                            @Override
                            public void onComplete(@NonNull Task<DataSnapshot> task) {
                                if(task.isSuccessful())
                                    for(DataSnapshot ds:task.getResult().getChildren()){
                                        mItem item = ds.getValue(mItem.class);
                                        if(cart.get(k).contains(item.getId()))
                                            cItems.add(new Order(k ,item.getId(), item.getName(), item.getImgName(), item.getPrice(), 1));
                                    }
                                getcItems.getAll(cItems,cart);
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
