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


public class F_MangeAddress extends Fragment {
    private LinearLayout ABack;
    private Button Save;
    private EditText Eaddress;
    private EditText City;
    private EditText State;
    private EditText CodePostal;

    private Address Uaddress;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_f_mange_address, container, false);

        ABack = view.findViewById(R.id.ABack);

        Save = view.findViewById(R.id.Save);
        Eaddress = view.findViewById(R.id.Eaddress);
        City = view.findViewById(R.id.City);
        State = view.findViewById(R.id.State);
        CodePostal = view.findViewById(R.id.CodePostal);

        Home.home.showNav(false);
        Home.home.show(false);
        Address.get(FirebaseAuth.getInstance().getUid(), new Address.GetAddress() {
            @Override
            public void get(Address address) {
                if (address!=null) {Uaddress=address;
                    Eaddress.setText(Uaddress.getAddress());
                    City.setText(Uaddress.getCity());
                    State.setText(Uaddress.getState());
                    CodePostal.setText(Uaddress.getCodePostal());
                }
                else Uaddress = new Address();
                Home.home.show(true);
            }
        });

        Save.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Uaddress.setAddress(Eaddress.getText().toString());
                Uaddress.setCity(City.getText().toString());
                Uaddress.setState(State.getText().toString());
                Uaddress.setCodePostal(CodePostal.getText().toString());
                Address.save(FirebaseAuth.getInstance().getUid(), Uaddress, new Status() {
                    @Override
                    public void getStatus(boolean status) {
                        if (status) Home.home.showText("Address updated successfully");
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