package com.lk.acsiapp;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;

public class signUp extends AppCompatActivity {
    private EditText firstName;
    private EditText lastName;
    private EditText email;
    private EditText phoneNumber;
    private EditText pass;
    Button signUp;
    TextView signIn;
    FirebaseAuth auth;

    DatabaseReference ref;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);


        firstName = findViewById(R.id.firstName);
        lastName = findViewById(R.id.lastName);
        email = findViewById(R.id.email);
        phoneNumber = findViewById(R.id.phoneNumber);
        pass = findViewById(R.id.pass);
        signUp = findViewById(R.id.signUp);
        signIn = findViewById(R.id.signIn);

        auth=FirebaseAuth.getInstance();

        signUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(Patterns.EMAIL_ADDRESS.matcher(email.getText().toString()).matches()) {
                    Client client=new Client(email.getText().toString(), firstName.getText().toString(), lastName.getText().toString(), phoneNumber.getText().toString());
                    Login.signUp(client, pass.getText().toString(), new Login.Status() {
                        @Override
                        public void isSuccessful(Boolean b) {
                            if (b) {
                                startActivity(new Intent(signUp.this, MainActivity.class));
                                finish();
                            } else
                                Toast.makeText(signUp.this, "Error", Toast.LENGTH_LONG).show();

                        }
                    });
                }else
                    Toast.makeText(signUp.this,"invalid email",Toast.LENGTH_LONG).show();
            }
        });

        signIn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(signUp.this, MainActivity.class));
                finish();
            }
        });
    }
}