package com.lk.acsiapp;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.firebase.auth.FirebaseAuth;

public class F_Account extends Fragment {
    private ImageView aImg;
    private TextView aFullName;
    private TextView aPhoneNumber;

    private Button EditProfile;
    private LinearLayout PaymentMethods;
    private LinearLayout aOrders;
    private LinearLayout ManageAddress;
    private LinearLayout logOut;


    private AlertDialog.Builder alertDialog;
    private Dialog dialog;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_f_account, container, false);

        aImg = view.findViewById(R.id.aImg);
        aFullName = view.findViewById(R.id.aFullName);
        aPhoneNumber = view.findViewById(R.id.aPhoneNumber);

        EditProfile = view.findViewById(R.id.EditProfile);
        PaymentMethods = view.findViewById(R.id.PaymentMethods);
        ManageAddress = view.findViewById(R.id.ManageAddress);
        aOrders = view.findViewById(R.id.aOrders);
        logOut = view.findViewById(R.id.logOut);

        Home.home.show(true);
        Client.getProfile(FirebaseAuth.getInstance().getUid(), new Client.GetP() {
            @Override
            public void get(Client client) {
                if(client!=null) {
                    aFullName.setText(client.getFirstName() + " " + client.getLastName());
                    aPhoneNumber.setText(client.getPhoneNumber());

                    Client.getImg(client.getImgName(), new GetImage() {
                        @Override
                        public void Image(Bitmap bitmap) {
                            aImg.setImageBitmap(bitmap);
                        }
                    });
                }
            }
        });

        EditProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Home.home.goTo(new F_EditProfile());
            }
        });
        aOrders.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Home.home.goTo(new F_Orders());
            }
        });
        ManageAddress.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Home.home.goTo(new F_MangeAddress());
            }
        });
        PaymentMethods.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                alertDialog = new AlertDialog.Builder(getActivity());
                View v = getLayoutInflater().inflate(R.layout.view_p, null);
                Button tOK = v.findViewById(R.id.tOK);
                tOK.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        dialog.dismiss();
                    }
                });
                alertDialog.setView(v);
                dialog = alertDialog.create();
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                dialog.show();
            }
        });
        logOut.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                FirebaseAuth.getInstance().signOut();
                startActivity(new Intent(Home.M, MainActivity.class));
                getActivity().finish();
            }
        });
        return view;
    }
}