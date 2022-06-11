package com.lk.acsiapp;

import android.graphics.Bitmap;
import android.os.Bundle;

import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.HashMap;

public class F_Cart extends Fragment {
    private RecyclerView recyclerViewCartItems;
    private CustomAdapter CustomAdapterCartItems;

    private LinearLayout cEmpty;
    private ScrollView cartSV;

    private Button BTNOrder;
    private TextView Total;

    ArrayList<Order> items;
    HashMap<String, ArrayList<String>> cart;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_f_cart, container, false);

        cEmpty = view.findViewById(R.id.cEmpty);
        cartSV = view.findViewById(R.id.cartSV);

        BTNOrder = view.findViewById(R.id.BTNOrder);
        Total = view.findViewById(R.id.Total);

        recyclerViewCartItems = view.findViewById(R.id.recyclerViewCartItems);
        recyclerViewCartItems.setLayoutManager(new LinearLayoutManager(getActivity()));

        Home.home.show(false);
        mItem.getCartItems(FirebaseAuth.getInstance().getUid(), new mItem.GetcItems() {
            @Override
            public void getAll(ArrayList<Order> items,HashMap<String, ArrayList<String>> cart) {
                F_Cart.this.items = items;
                F_Cart.this.cart = cart;
                Home.home.show(true);
                up();
                Total.setText("DZD "+sum());
                CustomAdapterCartItems = new CustomAdapter();
                recyclerViewCartItems.setAdapter(CustomAdapterCartItems);
            }
        });

        BTNOrder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Home.home.show(false);
                for (Order o:items) {
                    o.setTimeStamp(System.currentTimeMillis()/1000);
                }
                Order.addOrders(FirebaseAuth.getInstance().getUid(), items, new Status() {
                    @Override
                    public void getStatus(boolean status) {
                        if(status) {
                            for(int i=0;i<items.size();i++) {
                                int finalI = i;
                                mCategory category = Home.categories.stream().filter(mCategory -> items.get(finalI).getcId().equals(mCategory.getId())).findFirst().orElse(null);
                                mItem item = category.getItems().stream().filter(mItem -> items.get(finalI).getiId().equals(mItem.getId())).findFirst().orElse(null);
                                DatabaseReference ref = FirebaseDatabase.getInstance().getReference().child("mCategories").child(category.getId()).child("items").child(items.get(i).getiId());
                                ref.child("availableNumber").setValue(item.getAvailableNumber()-items.get(i).getQuantity());
                                ref.child("orderNumber").setValue(item.getOrderNumber()+items.get(i).getQuantity());
                            }

                            Cart.emptyCart(FirebaseAuth.getInstance().getUid());
                            cart.clear();
                            items.clear();
                            Home.home.show(true);
                            up();
                        }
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
    private void up(){
        if(items.size()==0){
            cEmpty.setVisibility(View.VISIBLE);
            cartSV.setVisibility(View.INVISIBLE);
        }else{
            cEmpty.setVisibility(View.INVISIBLE);
            cartSV.setVisibility(View.VISIBLE);
        }
    }
    public class CustomAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

        public class ViewHolder extends RecyclerView.ViewHolder {
            private final ImageView cItemImg;
            private final TextView cItemName;
            private final TextView cItemPrice;
            private final TextView cItemQuantity;
            private final ImageButton cItemQuantityRemove;
            private final ImageButton cItemQuantityAdd;
            private final LinearLayout cItemRemove;

            public ViewHolder(View view) {
                super(view);
                cItemImg = view.findViewById(R.id.cItemImg);
                cItemName = view.findViewById(R.id.cItemName);
                cItemPrice = view.findViewById(R.id.cItemPrice);
                cItemQuantity = view.findViewById(R.id.cItemQuantity);
                cItemQuantityRemove = view.findViewById(R.id.cItemQuantityRemove);
                cItemQuantityAdd = view.findViewById(R.id.cItemQuantityAdd);
                cItemRemove = view.findViewById(R.id.cItemRemove);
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

            public LinearLayout getcItemRemove() {
                return cItemRemove;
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
            viewHolder.getcItemQuantity().setText(""+items.get(Holder.getAdapterPosition()).getQuantity());

            mItem.getItemImg(items.get(Holder.getAdapterPosition()).getImgName(), new GetImage() {
                @Override
                public void Image(Bitmap bitmap) {
                    viewHolder.getcItemImg().setImageBitmap(bitmap);
                }
            });

            viewHolder.getcItemQuantityAdd().setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    mCategory category = Home.categories.stream().filter(mCategory -> items.get(Holder.getAdapterPosition()).getcId().equals(mCategory.getId())).findFirst().orElse(null);
                    mItem item = category.getItems().stream().filter(mItem -> items.get(Holder.getAdapterPosition()).getiId().equals(mItem.getId())).findFirst().orElse(null);
                    if(item.getAvailableNumber()>items.get(Holder.getAdapterPosition()).getQuantity()) {
                        items.get(Holder.getAdapterPosition()).setQuantity(items.get(Holder.getAdapterPosition()).getQuantity() + 1);
                        viewHolder.getcItemQuantity().setText("" + items.get(Holder.getAdapterPosition()).getQuantity());
                        Total.setText("DZD " + sum());
                    }
                }
            });
            viewHolder.getcItemQuantityRemove().setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if(items.get(Holder.getAdapterPosition()).getQuantity()>1) {
                        items.get(Holder.getAdapterPosition()).setQuantity(items.get(Holder.getAdapterPosition()).getQuantity() - 1);
                        viewHolder.getcItemQuantity().setText("" + items.get(Holder.getAdapterPosition()).getQuantity());
                        Total.setText("DZD "+sum());
                    }
                }
            });

            viewHolder.getcItemRemove().setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Cart.removeFromCart(FirebaseAuth.getInstance().getUid(), items.get(Holder.getAdapterPosition()).getcId() , items.get(Holder.getAdapterPosition()).getiId(), cart);
                    items.remove(Holder.getAdapterPosition());
                    notifyItemRemoved(Holder.getAdapterPosition());
                    notifyItemRangeChanged(Holder.getAdapterPosition(), items.size());
                    up();
                }
            });
        }
        @Override
        public int getItemCount() {
                return items.size();
            }
        }


}