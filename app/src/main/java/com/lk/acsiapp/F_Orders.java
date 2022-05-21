package com.lk.acsiapp;

import android.graphics.Bitmap;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;


public class F_Orders extends Fragment {
    private RecyclerView recyclerViewOrdersItems;
    private CustomAdapter CustomAdapterOrdersItems;

    ArrayList<Order> items;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_f_orders, container, false);

        recyclerViewOrdersItems = view.findViewById(R.id.recyclerViewOrdersItems);
        recyclerViewOrdersItems.setLayoutManager(new LinearLayoutManager(getActivity()));

        Order.getOrders(FirebaseAuth.getInstance().getUid(), new Order.GetOrders() {
            @Override
            public void getAll(ArrayList<Order> orders) {
                items = orders;
                CustomAdapterOrdersItems = new CustomAdapter();
                recyclerViewOrdersItems.setAdapter(CustomAdapterOrdersItems);
            }
        });


        return view;
    }

    public class CustomAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

        public class ViewHolder extends RecyclerView.ViewHolder {
            private final ImageView oItemImg;
            private final TextView oItemName;
            private final TextView oItemPrice;

            public ViewHolder(View view) {
                super(view);
                oItemImg = view.findViewById(R.id.oItemImg);
                oItemName = view.findViewById(R.id.oItemName);
                oItemPrice = view.findViewById(R.id.oItemPrice);
            }

            public ImageView getoItemImg() {
                return oItemImg;
            }

            public TextView getoItemName() {
                return oItemName;
            }

            public TextView getoItemPrice() {
                return oItemPrice;
            }
        }
        public CustomAdapter() {
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            return new CustomAdapter.ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.view_orders_item, parent, false));
        }
        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder Holder,final int position) {
            CustomAdapter.ViewHolder viewHolder = (CustomAdapter.ViewHolder) Holder;
            viewHolder.getoItemName().setText(items.get(Holder.getAdapterPosition()).getName());
            viewHolder.getoItemPrice().setText("DZD "+items.get(Holder.getAdapterPosition()).getPrice()*items.get(Holder.getAdapterPosition()).getQuantity());

            mItem.getItemImg(items.get(Holder.getAdapterPosition()).getImgName(), new mItem.GetImage() {
                @Override
                public void Image(Bitmap bitmap) {
                    viewHolder.getoItemImg().setImageBitmap(bitmap);
                }
            });

        }
        @Override
        public int getItemCount() {
            return items.size();
        }
    }


}