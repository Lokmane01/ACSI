package com.lk.acsiapp;

import android.graphics.Bitmap;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.text.format.DateFormat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Locale;


public class F_Orders extends Fragment {
    private RecyclerView recyclerViewOrdersItems;
    private CustomAdapter CustomAdapterOrdersItems;

    private LinearLayout oBack;

    ArrayList<Order> items;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_f_orders, container, false);

        Home.home.showNav(false);

        oBack = view.findViewById(R.id.oBack);

        recyclerViewOrdersItems = view.findViewById(R.id.recyclerViewOrdersItems);
        recyclerViewOrdersItems.setLayoutManager(new LinearLayoutManager(getActivity(),RecyclerView.VERTICAL,false));

        Home.home.show(false);
        Order.getOrders(FirebaseAuth.getInstance().getUid(), new Order.GetOrders() {
            @Override
            public void getAll(ArrayList<Order> orders) {
                items = orders;
                Collections.sort(items, new Comparator<Order>() {
                    @Override
                    public int compare(Order o1, Order o2) {
                        if(o1.getTimeStamp()>o2.getTimeStamp()) return -1;
                        else if(o1.getTimeStamp()<o2.getTimeStamp()) return 1;
                        else return 0;
                    }
                });
                Home.home.show(true);
                CustomAdapterOrdersItems = new CustomAdapter();
                recyclerViewOrdersItems.setAdapter(CustomAdapterOrdersItems);
            }
        });

        oBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Home.home.goTo(new F_Account());
                Home.home.showNav(true);
            }
        });
        return view;
    }

    public class CustomAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

        public class ViewHolder extends RecyclerView.ViewHolder {
            private final ImageView oItemImg;
            private final TextView oItemName;
            private final TextView oItemPrice;
            private final TextView oItemQuantity;
            private final TextView oItemTimeStamp;

            public ViewHolder(View view) {
                super(view);
                oItemImg = view.findViewById(R.id.oItemImg);
                oItemName = view.findViewById(R.id.oItemName);
                oItemPrice = view.findViewById(R.id.oItemPrice);
                oItemQuantity = view.findViewById(R.id.oItemQuantity);
                oItemTimeStamp = view.findViewById(R.id.oItemTimeStamp);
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

            public TextView getoItemQuantity() {
                return oItemQuantity;
            }

            public TextView getoItemTimeStamp() {
                return oItemTimeStamp;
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
            viewHolder.getoItemQuantity().setText(items.get(Holder.getAdapterPosition()).getQuantity()+"");

            Calendar cal = Calendar.getInstance(Locale.ENGLISH);
            cal.setTimeInMillis(items.get(Holder.getAdapterPosition()).getTimeStamp() * 1000);
            String date = DateFormat.format("dd MMMM yyyy", cal).toString();

            viewHolder.getoItemTimeStamp().setText(date);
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