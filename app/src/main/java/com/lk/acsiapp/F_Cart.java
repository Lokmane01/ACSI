package com.lk.acsiapp;

import android.graphics.Bitmap;
import android.os.Bundle;

import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;

public class F_Cart extends Fragment {
    private RecyclerView recyclerViewCartItems;
    private CustomAdapter CustomAdapterCartItems;

    private Button BTNOrder;
    private TextView Total;

    ArrayList<Order> items;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_f_cart, container, false);

        BTNOrder = view.findViewById(R.id.BTNOrder);
        Total = view.findViewById(R.id.Total);

        recyclerViewCartItems = view.findViewById(R.id.recyclerViewCartItems);
        recyclerViewCartItems.setLayoutManager(new LinearLayoutManager(getActivity()));

        mItem.getCartItems(FirebaseAuth.getInstance().getUid(), new mItem.GetcItems() {
            @Override
            public void getAll(ArrayList<Order> items) {
                F_Cart.this.items = items;
                CustomAdapterCartItems = new CustomAdapter();
                recyclerViewCartItems.setAdapter(CustomAdapterCartItems);
            }
        });

        BTNOrder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                for (Order o:items) {
                    o.setTimeStamp(System.currentTimeMillis()/1000);
                }
                Order.addOrders(FirebaseAuth.getInstance().getUid(), items, new Order.Status() {
                    @Override
                    public void getStatus(boolean status) {

                    }
                });
            }
        });

        return view;
    }
    private float sum(){
        float s = 0;
        for (Order o:items) {
            s+=o.getPrice()*o.getQuantity();
        }
        return s;
    }
    public class CustomAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

        public class ViewHolder extends RecyclerView.ViewHolder {
            private final ImageView cItemImg;
            private final TextView cItemName;
            private final TextView cItemPrice;
            private final TextView cItemQuantity;
            private final ImageButton cItemQuantityRemove;
            private final ImageButton cItemQuantityAdd;

            public ViewHolder(View view) {
                super(view);
                cItemImg = view.findViewById(R.id.cItemImg);
                cItemName = view.findViewById(R.id.cItemName);
                cItemPrice = view.findViewById(R.id.cItemPrice);
                cItemQuantity = view.findViewById(R.id.cItemQuantity);
                cItemQuantityRemove = view.findViewById(R.id.cItemQuantityRemove);
                cItemQuantityAdd = view.findViewById(R.id.cItemQuantityAdd);
            }

            public ImageView getcItemImg() {
                return cItemImg;
            }

            public TextView getcItemName() {
                return cItemName;
            }

            public TextView getcItemPrice() {
                return cItemPrice;
            }

            public TextView getcItemQuantity() {
                return cItemQuantity;
            }

            public ImageButton getcItemQuantityRemove() {
                return cItemQuantityRemove;
            }

            public ImageButton getcItemQuantityAdd() {
                return cItemQuantityAdd;
            }
        }
        public CustomAdapter() {
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            return new CustomAdapter.ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.view_cart_item, parent, false));
        }
        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder Holder,final int position) {
            CustomAdapter.ViewHolder viewHolder = (CustomAdapter.ViewHolder) Holder;
            viewHolder.getcItemName().setText(items.get(Holder.getAdapterPosition()).getName());
            viewHolder.getcItemPrice().setText("DZD "+items.get(Holder.getAdapterPosition()).getPrice());

            mItem.getItemImg(items.get(Holder.getAdapterPosition()).getImgName(), new mItem.GetImage() {
                @Override
                public void Image(Bitmap bitmap) {
                    viewHolder.getcItemImg().setImageBitmap(bitmap);
                }
            });

            viewHolder.getcItemQuantityAdd().setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    items.get(Holder.getAdapterPosition()).setQuantity(items.get(Holder.getAdapterPosition()).getQuantity()+1);
                    viewHolder.getcItemQuantity().setText(""+items.get(Holder.getAdapterPosition()).getQuantity());
                    Total.setText("DZD "+sum());
                }
            });
            viewHolder.getcItemQuantityRemove().setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if(items.get(Holder.getAdapterPosition()).getQuantity()>0) {
                        items.get(Holder.getAdapterPosition()).setQuantity(items.get(Holder.getAdapterPosition()).getQuantity() - 1);
                        viewHolder.getcItemQuantity().setText("" + items.get(Holder.getAdapterPosition()).getQuantity());
                        Total.setText("DZD "+sum());
                    }
                }
            });
        }
        @Override
        public int getItemCount() {
                return items.size();
            }
        }


}