package com.lk.acsiapp;

import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.os.Bundle;

import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.DisplayMetrics;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;


public class F_Home extends Fragment {

    private RecyclerView recyclerViewCategories;
    private RecyclerView recyclerViewItems;
    private CustomAdapter CustomAdapterCategories;
    private CustomAdapter CustomAdapterItems;

    private TextView categoryNameM;
    ArrayList<mCategory> categories;
    HashMap<String, ArrayList<String>> cart;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_f_home, container, false);

        recyclerViewCategories = view.findViewById(R.id.recyclerViewCategories);
        recyclerViewCategories.setLayoutManager(new LinearLayoutManager(getActivity(), LinearLayoutManager.HORIZONTAL, false));

        recyclerViewItems = view.findViewById(R.id.recyclerViewItems);
        recyclerViewItems.setLayoutManager(new GridLayoutManager(Home.M, 2));

        categoryNameM = view.findViewById(R.id.categoryNameM);

        Home.home.show(false);
        Cart.getCart(FirebaseAuth.getInstance().getUid(), new Cart.GetCart() {
            @Override
            public void getAll(HashMap<String, ArrayList<String>> cart) {
                F_Home.this.cart = cart;
                mCategory.getAllCategories(new mCategory.GetCategories() {
                    @Override
                    public void getAll(ArrayList<mCategory> categories) {
                        Home.home.show(true);
                        F_Home.this.categories = categories;
                        Collections.sort(F_Home.this.categories, new Comparator<mCategory>() {
                            @Override
                            public int compare(mCategory o1, mCategory o2) {
                                return o1.getPosition()-o2.getPosition();
                            }
                        });
                        CustomAdapterCategories = new CustomAdapter();
                        recyclerViewCategories.setAdapter(CustomAdapterCategories);

                        CustomAdapterItems = new CustomAdapter(0);
                        recyclerViewItems.setAdapter(CustomAdapterItems);
                    }
                });
            }
        });


        return view;
    }
    public class CustomAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

        private int selectedCategory = 0;
        private int ViewType = 0;
        private int CategoryId;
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
        public class ViewHolder1 extends RecyclerView.ViewHolder {
            private final ImageButton itemAdd;
            private final ImageView itemImg;
            private final TextView itemName;
            private final TextView itemPrice;
            private final TextView itemOrder;

            public ViewHolder1(View view) {
                super(view);
                itemAdd = view.findViewById(R.id.itemAdd);
                itemImg = view.findViewById(R.id.itemImg);
                itemName = view.findViewById(R.id.itemName);
                itemPrice = view.findViewById(R.id.itemPrice);
                itemOrder = view.findViewById(R.id.itemOrder);
            }

            public ImageButton getItemAdd() {
                return itemAdd;
            }

            public ImageView getItemImg() {
                return itemImg;
            }

            public TextView getItemName() {
                return itemName;
            }

            public TextView getItemPrice() {
                return itemPrice;
            }

            public TextView getItemOrder() {
                return itemOrder;
            }
        }

        public CustomAdapter() {
            ViewType = 0;
        }
        public CustomAdapter(int categoryId) {
            ViewType = 1;
            CategoryId = categoryId;
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            switch (ViewType){
                default:
                    return new CustomAdapter.ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.view_medicine_category, parent, false));
                case 1:
                    View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.view_medicine_item, parent, false);
                    RecyclerView.LayoutParams params = (RecyclerView.LayoutParams) view.getLayoutParams();
                    DisplayMetrics dM = Home.M.getResources().getDisplayMetrics();
                    float px = TypedValue.applyDimension(
                            TypedValue.COMPLEX_UNIT_DIP,
                            16,
                            dM);
                    params.width = (int)(dM.widthPixels/2-px);
                    view.setLayoutParams(params);
                    return new CustomAdapter.ViewHolder1(view);
            }
        }
        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder Holder,final int position) {
            switch (ViewType){
                case 0:
                    ViewHolder viewHolder = (ViewHolder) Holder;
                    viewHolder.getCategoryName().setText(categories.get(Holder.getAdapterPosition()).getName());

                    mCategory.getCategoryImg(categories.get(Holder.getAdapterPosition()).getImgName(), new mCategory.GetImage() {
                        @Override
                        public void Image(Bitmap bitmap) {
                            viewHolder.getCategoryImg().setImageBitmap(bitmap);
                        }
                    });

                    viewHolder.getCategoryCard().setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            categoryNameM.setText(categories.get(Holder.getAdapterPosition()).getName()+" Medicines");
                            CustomAdapterItems = new CustomAdapter(Holder.getAdapterPosition());
                            recyclerViewItems.setAdapter(CustomAdapterItems);
                        }
                    });
                    break;
                case 1:
                    ViewHolder1 viewHolder1 = (ViewHolder1) Holder;
                    ArrayList<mItem> mItems = categories.get(CategoryId).getItems();
                    viewHolder1.getItemName().setText(mItems.get(Holder.getAdapterPosition()).getName());
                    viewHolder1.getItemPrice().setText(mItems.get(Holder.getAdapterPosition()).getPrice()+" DZD");
                    viewHolder1.getItemOrder().setText(mItems.get(Holder.getAdapterPosition()).getOrderNumber()+" sold");

                    mItem.getItemImg(mItems.get(Holder.getAdapterPosition()).getImgName(), new mItem.GetImage() {
                        @Override
                        public void Image(Bitmap bitmap) {
                            viewHolder1.getItemImg().setImageBitmap(bitmap);
                        }
                    });

                    viewHolder1.getItemAdd().setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {

                        }
                    });


                    if(cart.get(categories.get(CategoryId).getId())!=null) {
                        if (cart.get(categories.get(CategoryId).getId()).contains(mItems.get(Holder.getAdapterPosition()).getId()))
                           viewHolder1.getItemAdd().setImageResource(R.drawable.ic_baseline_remove_shopping_cart);
                    }

                    viewHolder1.getItemAdd().setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            if(cart.get(categories.get(CategoryId).getId())!=null) {
                                if (cart.get(categories.get(CategoryId).getId()).contains(mItems.get(Holder.getAdapterPosition()).getId())) {
                                    viewHolder1.getItemAdd().setImageResource(R.drawable.ic_baseline_add_shopping_cart);
                                    Cart.removeFromCart(FirebaseAuth.getInstance().getUid(), categories.get(CategoryId).getId(), mItems.get(Holder.getAdapterPosition()).getId(), cart);
                                }else{
                                    viewHolder1.getItemAdd().setImageResource(R.drawable.ic_baseline_remove_shopping_cart);
                                    Cart.addToCart(FirebaseAuth.getInstance().getUid(), categories.get(CategoryId).getId(), mItems.get(Holder.getAdapterPosition()).getId(), cart);
                                }
                            }else{
                                viewHolder1.getItemAdd().setImageResource(R.drawable.ic_baseline_remove_shopping_cart);
                                Cart.addToCart(FirebaseAuth.getInstance().getUid(), categories.get(CategoryId).getId(), mItems.get(Holder.getAdapterPosition()).getId(), cart);
                            }
                        }
                    });

                    break;
            }
        }
        @Override
        public int getItemCount() {
            switch (ViewType){
                default:
                    return categories.size();
                case 1:
                    return categories.get(CategoryId).getItems().size();
            }
        }
    }

}