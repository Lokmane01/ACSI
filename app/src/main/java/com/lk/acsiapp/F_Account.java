package com.lk.acsiapp;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;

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
    private LinearLayout aOrders;
    private LinearLayout ManageAddress;
    private LinearLayout logOut;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_f_account, container, false);

        aImg = view.findViewById(R.id.aImg);
        aFullName = view.findViewById(R.id.aFullName);
        aPhoneNumber = view.findViewById(R.id.aPhoneNumber);

        EditProfile = view.findViewById(R.id.EditProfile);
        ManageAddress = view.findViewById(R.id.ManageAddress);
        aOrders = view.findViewById(R.id.aOrders);
        logOut = view.findViewById(R.id.logOut);

        Home.home.show(true);
        Client.getProfile(FirebaseAuth.getInstance().getUid(), new Client.GetP() {
            @Override
            public void get(Client client) {
                aFullName.setText(client.getFirstName()+" "+client.getLastName());
                aPhoneNumber.setText(client.getPhoneNumber());

                Client.getImg(client.getImgName(), new GetImage() {
                    @Override
                    public void Image(Bitmap bitmap) {
                        aImg.setImageBitmap(bitmap);
                    }
                });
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