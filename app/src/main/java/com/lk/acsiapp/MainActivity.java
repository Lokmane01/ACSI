package com.lk.acsiapp;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends AppCompatActivity {
    TextView email;
    TextView pass;
    Button signIn;
    TextView singUp;
    FirebaseAuth auth;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        email = findViewById(R.id.email);
        pass = findViewById(R.id.pass);
        signIn = findViewById(R.id.signIn);
        singUp = findViewById(R.id.singUp);

        auth=FirebaseAuth.getInstance();
        singUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(MainActivity.this, signUp.class));
                finish();
            }
        });

        if(auth.getCurrentUser()!=null){
            startActivity(new Intent(MainActivity.this, Home.class));
            finish();
        }

        signIn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(Patterns.EMAIL_ADDRESS.matcher(email.getText().toString()).matches())
                    Login.signIn(email.getText().toString(), pass.getText().toString(), new Login.Status() {
                        @Override
                        public void isSuccessful(Boolean b) {
                            if(b) {
                                startActivity(new Intent(MainActivity.this, Home.class));
                                finish();
                            }
                            else
                                Toast.makeText(MainActivity.this,"Error",Toast.LENGTH_LONG).show();
                        }
                    });
                else
                    Toast.makeText(MainActivity.this,"invalid email",Toast.LENGTH_LONG).show();
            }
        });


    }
}