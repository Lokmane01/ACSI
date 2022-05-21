package com.lk.acsiapp;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Objects;

public class Home extends AppCompatActivity {
    static String clientId;

    FirebaseAuth auth;
    DatabaseReference ref;

    public static Context M;
    public static Home home;
    private static com.google.android.material.bottomnavigation.BottomNavigationView bottomNavigationView;
    public ProgressBar progressBar;
    public FrameLayout Frame;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        M=this;
        home=Home.this;
        bottomNavigationView=findViewById(R.id.bottomNavigationView);

        progressBar=findViewById(R.id.progressBar);
        Frame=findViewById(R.id.Frame);

        auth = FirebaseAuth.getInstance();


        getSupportFragmentManager().beginTransaction().replace(R.id.Frame, new F_Home()).commit();

        bottomNavigationView.setOnNavigationItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                switch (item.getItemId()) {
                    case R.id.Home:
                        getSupportFragmentManager().beginTransaction().replace(R.id.Frame, new F_Home()).commit();
                        return true;
                    case R.id.Cart:
                        getSupportFragmentManager().beginTransaction().replace(R.id.Frame, new F_Cart()).commit();
                        return true;
                    case R.id.Account:
                        getSupportFragmentManager().beginTransaction().replace(R.id.Frame, new F_Account()).commit();
                        return true;
                }
                return false;
            }
        });

    }
    public void show(Boolean b){
        if(b){
            Frame.setVisibility(View.VISIBLE);
            progressBar.setVisibility(View.INVISIBLE);
        }else{
            Frame.setVisibility(View.INVISIBLE);
            progressBar.setVisibility(View.VISIBLE);
        }
    }

    public void showNav(Boolean b){
        if(b){
            bottomNavigationView.setVisibility(View.VISIBLE);
        }else{
            bottomNavigationView.setVisibility(View.GONE);
        }
    }
    public void goTo(Fragment fragment){
        getSupportFragmentManager().beginTransaction().replace(R.id.Frame, fragment).commit();
    }
}