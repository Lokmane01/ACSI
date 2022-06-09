package com.lk.acsiapp;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;

import com.google.firebase.auth.FirebaseAuth;

public class F_EditProfile extends Fragment {

    private LinearLayout ABack;
    private EditText firstName;
    private EditText lastName;
    private EditText email;
    private EditText phoneNumber;

    private Button Save;

    private Client Uclient;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_f_edit_profile, container, false);

        ABack = view.findViewById(R.id.ABack);

        firstName = view.findViewById(R.id.firstName);
        lastName = view.findViewById(R.id.lastName);
        email = view.findViewById(R.id.email);
        phoneNumber = view.findViewById(R.id.phoneNumber);
        Save = view.findViewById(R.id.Save);

        Home.home.showNav(false);
        Home.home.show(false);
        Client.getProfile(FirebaseAuth.getInstance().getUid(), new Client.GetP() {
            @Override
            public void get(Client client) {
                if(client!=null){
                    Uclient = client;
                    firstName.setText(client.getFirstName());
                    lastName.setText(client.getLastName());
                    email.setText(client.getEmail());
                    phoneNumber.setText(client.getPhoneNumber());
                }
                else Uclient = new Client();
                Home.home.show(true);
            }
        });
        Save.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Uclient.setFirstName(firstName.getText().toString());
                Uclient.setLastName(lastName.getText().toString());
                Uclient.setEmail(email.getText().toString());
                Uclient.setPhoneNumber(phoneNumber.getText().toString());
                Client.updateProfile(FirebaseAuth.getInstance().getUid(), Uclient, new Status() {
                    @Override
                    public void getStatus(boolean status) {
                        if (status) Home.home.showText("Profile updated successfully");
                        else Home.home.showText("Error please try again");
                    }
                });
            }
        });

        ABack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Home.home.goTo(new F_Account());
                Home.home.showNav(true);
            }
        });
        return view;
    }
}