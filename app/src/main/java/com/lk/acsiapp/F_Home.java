package com.lk.acsiapp;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;

import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;


public class F_Home extends Fragment {

    private RecyclerView recyclerViewCategories;
    private CustomAdapterCategories customAdapterCategories;

    ArrayList<mCategory> categories;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_f_home, container, false);

        recyclerViewCategories = view.findViewById(R.id.recyclerViewCategories);
        recyclerViewCategories.setLayoutManager(new LinearLayoutManager(getActivity()));

        mCategory.getAllCategories(new mCategory.GetCategories() {
            @Override
            public void getAll(ArrayList<mCategory> categories) {
                F_Home.this.categories = categories;
                customAdapterCategories = new CustomAdapterCategories();
                recyclerViewCategories.setAdapter(customAdapterCategories);
            }
        });


        return view;
    }
    public class CustomAdapterCategories extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

        public class ViewHolder extends RecyclerView.ViewHolder {
            private final androidx.cardview.widget.CardView categoryCard;
            private final ImageView categoryImg;
            private final TextView categoryName;

            public ViewHolder(View view) {
                super(view);
                categoryCard = view.findViewById(R.id.categoryCard);
                categoryImg = view.findViewById(R.id.categoryImg);
                categoryName = view.findViewById(R.id.categoryName);
            }

            public CardView getCategoryCard() {
                return categoryCard;
            }

            public ImageView getCategoryImg() {
                return categoryImg;
            }

            public TextView getCategoryName() {
                return categoryName;
            }
        }

        public CustomAdapter() {

        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            return new CustomAdapterCategories.ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.view_medicine_category, parent, false));
        }
        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder Holder,final int position) {
            ViewHolder viewHolder = (ViewHolder) Holder;
            viewHolder.getCategoryName().setText(categories.get(Holder.getAdapterPosition()).getName());

            mCategory.getCategoryImg(categories.get(Holder.getAdapterPosition()).getImgName(), new mCategory.GetImage() {
                        @Override
                        public void Image(Bitmap bitmap) {
                            viewHolder.getCategoryImg().setImageBitmap(bitmap);
                        }
                    }

                    viewHolder.getCategoryCard().setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {

                        }
                    });
        }
        @Override
        public int getItemCount() {
            return categories.size();
        }
    }

}