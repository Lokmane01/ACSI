package com.lk.acsiapp;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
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

    Button signOut;
    FirebaseAuth auth;
    DatabaseReference ref;

    private static com.google.android.material.bottomnavigation.BottomNavigationView bottomNavigationView;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
        signOut = findViewById(R.id.signOut);

        bottomNavigationView=findViewById(R.id.bottomNavigationView);

        auth = FirebaseAuth.getInstance();

        signOut.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                auth.signOut();
                startActivity(new Intent(Home.this, MainActivity.class));
                finish();
            }
        });

        bottomNavigationView.setOnNavigationItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                switch (item.getItemId()) {
                    case R.id.Home:
                        getSupportFragmentManager().beginTransaction().replace(R.id.Frame, home).commit();
                        return true;
                    case R.id.:
                        getSupportFragmentManager().beginTransaction().replace(R.id.Frame, referral).commit();

                        return true;
                    case R.id.Wallet:
                        getSupportFragmentManager().beginTransaction().replace(R.id.Frame, wallet).commit();

                        return true;
                    case R.id.Settings:
                        getSupportFragmentManager().beginTransaction().replace(R.id.Frame, settings).commit();
                        return true;
                }
                return false;
            }
        });

    }
}