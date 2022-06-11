package com.lk.acsiapp;

import android.graphics.Bitmap;
import android.os.Bundle;

import androidx.appcompat.widget.Toolbar;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.text.format.DateFormat;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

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
            private final androidx.constraintlayout.widget.ConstraintLayout oView;
            private final androidx.appcompat.widget.Toolbar oNav;
            private final ImageView oItemImg;
            private final TextView oItemName;
            private final TextView oItemPrice;
            private final TextView oItemQuantity;
            private final TextView oItemTimeStamp;

            private final LinearLayout oEdit;
            private final ImageButton oItemQuantityRemove;
            private final TextView oItemQuantityN;
            private final ImageButton oItemQuantityAdd;
            private final Button oSave;

            public ViewHolder(View view) {
                super(view);
                oView = view.findViewById(R.id.oView);
                oNav = view.findViewById(R.id.oNav);
                oItemImg = view.findViewById(R.id.oItemImg);
                oItemName = view.findViewById(R.id.oItemName);
                oItemPrice = view.findViewById(R.id.oItemPrice);
                oItemQuantity = view.findViewById(R.id.oItemQuantity);
                oItemTimeStamp = view.findViewById(R.id.oItemTimeStamp);

                oEdit = view.findViewById(R.id.oEdit);
                oItemQuantityRemove = view.findViewById(R.id.oItemQuantityRemove);
                oItemQuantityN = view.findViewById(R.id.oItemQuantityN);
                oItemQuantityAdd = view.findViewById(R.id.oItemQuantityAdd);
                oSave = view.findViewById(R.id.oSave);
            }

            public ConstraintLayout getoView() {
                return oView;
            }

            public Toolbar getoNav() {
                return oNav;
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

            public LinearLayout getoEdit() {
                return oEdit;
            }

            public ImageButton getoItemQuantityRemove() {
                return oItemQuantityRemove;
            }

            public TextView getoItemQuantityN() {
                return oItemQuantityN;
            }

            public ImageButton getoItemQuantityAdd() {
                return oItemQuantityAdd;
            }

            public Button getoSave() {
                return oSave;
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

            mItem.getItemImg(items.get(Holder.getAdapterPosition()).getImgName(), new GetImage() {
                @Override
                public void Image(Bitmap bitmap) {
                    viewHolder.getoItemImg().setImageBitmap(bitmap);
                }
            });

            viewHolder.getoView().setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View view) {
                    viewHolder.getoNav().showOverflowMenu();
                    return false;
                }
            });
            viewHolder.getoNav().setOnMenuItemClickListener(new Toolbar.OnMenuItemClickListener() {
                @Override
                public boolean onMenuItemClick(MenuItem item) {
                    switch (item.getItemId()){
                        case R.id.Edit:
                            viewHolder.getoItemQuantityN().setText("" + items.get(Holder.getAdapterPosition()).getQuantity());
                            viewHolder.getoItemQuantity().setVisibility(View.GONE);
                            viewHolder.getoEdit().setVisibility(View.VISIBLE);
                            break;
                        case R.id.Delete:
                            Order.deleteOrder(FirebaseAuth.getInstance().getUid(), items.get(Holder.getAdapterPosition()).getId(), new Status() {
                                @Override
                                public void getStatus(boolean status) {
                                    if(status){
                                        items.remove(Holder.getAdapterPosition());
                                        notifyItemRemoved(Holder.getAdapterPosition());
                                        notifyItemRangeChanged(Holder.getAdapterPosition(), items.size());
                                    }
                                }
                            });
                            break;
                    }
                    return false;
                }
            });
            final int[] oldQ = {items.get(Holder.getAdapterPosition()).getQuantity()};
            viewHolder.getoItemQuantityAdd().setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Home.home.showText(""+ oldQ[0]);
                    mCategory category = Home.categories.stream().filter(mCategory -> items.get(Holder.getAdapterPosition()).getcId().equals(mCategory.getId())).findFirst().orElse(null);
                    mItem item = category.getItems().stream().filter(mItem -> items.get(Holder.getAdapterPosition()).getiId().equals(mItem.getId())).findFirst().orElse(null);
                    if(item.getAvailableNumber()>items.get(Holder.getAdapterPosition()).getQuantity()- oldQ[0]) {
                        items.get(Holder.getAdapterPosition()).setQuantity(items.get(Holder.getAdapterPosition()).getQuantity() + 1);
                        viewHolder.getoItemQuantityN().setText("" + items.get(Holder.getAdapterPosition()).getQuantity());
                    }
                }
            });
            viewHolder.getoItemQuantityRemove().setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if(items.get(Holder.getAdapterPosition()).getQuantity()>1) {
                        items.get(Holder.getAdapterPosition()).setQuantity(items.get(Holder.getAdapterPosition()).getQuantity() - 1);
                        viewHolder.getoItemQuantityN().setText("" + items.get(Holder.getAdapterPosition()).getQuantity());
                    }
                }
            });
            viewHolder.getoSave().setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Order.editOrder(FirebaseAuth.getInstance().getUid(), items.get(Holder.getAdapterPosition()), new Status() {
                        @Override
                        public void getStatus(boolean status) {
                            if(status){

                                mCategory category = Home.categories.stream().filter(mCategory -> items.get(Holder.getAdapterPosition()).getcId().equals(mCategory.getId())).findFirst().orElse(null);
                                mItem item = category.getItems().stream().filter(mItem -> items.get(Holder.getAdapterPosition()).getiId().equals(mItem.getId())).findFirst().orElse(null);
                                DatabaseReference ref = FirebaseDatabase.getInstance().getReference().child("mCategories").child(category.getId()).child("items").child(items.get(Holder.getAdapterPosition()).getiId());
                                ref.child("availableNumber").setValue(item.getAvailableNumber()-items.get(Holder.getAdapterPosition()).getQuantity()+ oldQ[0]);
                                ref.child("orderNumber").setValue(item.getOrderNumber()+items.get(Holder.getAdapterPosition()).getQuantity()- oldQ[0]);
                                oldQ[0] = item.getOrderNumber()+items.get(Holder.getAdapterPosition()).getQuantity()- oldQ[0];

                                viewHolder.getoItemQuantity().setText("" + items.get(Holder.getAdapterPosition()).getQuantity());
                                viewHolder.getoItemQuantity().setVisibility(View.VISIBLE);
                                viewHolder.getoEdit().setVisibility(View.GONE);
                            }
                        }
                    });
                }
            });

        }
        @Override
        public int getItemCount() {
            return items.size();
        }
    }


}