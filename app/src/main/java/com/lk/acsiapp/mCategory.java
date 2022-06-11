package com.lk.acsiapp;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Log;
import android.widget.ImageView;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.ArrayList;

public class mCategory {
    private String id;
    private String name;
    private String imgName;
    private int position;
    private ArrayList<mItem> items;

    public mCategory() {
    }

    public mCategory(String id, String name, String imgName, int position) {
        this.id = id;
        this.name = name;
        this.imgName = imgName;
        this.position = position;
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

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    public ArrayList<mItem> getItems() {
        return items;
    }

    public void setItems(ArrayList<mItem> items) {
        this.items = items;
    }

    interface GetCategories{
        void getAll(ArrayList<mCategory> categories);
    }
    public static void getAllCategories(GetCategories getCategories){
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference().child("mCategories");
        ArrayList<mCategory> mCategories = new ArrayList<mCategory>();
        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                mCategories.clear();
                if(snapshot.hasChildren())
                    for(DataSnapshot ds:snapshot.getChildren()){
                        mCategory m = new mCategory(ds.child("id").getValue(String.class), ds.child("name").getValue(String.class), ds.child("imgName").getValue(String.class), ds.child("position").getValue(int.class));
                        if(ds.child("items").hasChildren()) mItem.getCategoryItems(m.getId(), new mItem.GetItems() {
                            @Override
                            public void getAll(ArrayList<mItem> items) {
                                m.setItems(items);
                                mCategories.add(m);
                                if(mCategories.size()==snapshot.getChildrenCount())
                                    getCategories.getAll(mCategories);
                            }
                        });
                        else{
                            ArrayList<mItem> items = new ArrayList<mItem>();
                            mCategories.add(m);
                            m.setItems(items);
                        }
                    }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });

    }

    interface GetImage{
        void Image(Bitmap bitmap);
    }
    public static void getCategoryImg(String imgName, GetImage getImage){
        StorageReference islandRef = FirebaseStorage.getInstance().getReference().child("images/categories/"+imgName);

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
