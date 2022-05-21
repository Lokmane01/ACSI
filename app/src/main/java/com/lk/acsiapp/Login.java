package com.lk.acsiapp;

import android.content.Intent;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Objects;

public class Login {
    private String email;
    private String pass;

    public Login(String email, String pass) {
        this.email = email;
        this.pass = pass;
    }


    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPass() {
        return pass;
    }

    public void setPass(String pass) {
        this.pass = pass;
    }

    interface Status{
        void isSuccessful(Boolean b);
    }

    public static void signIn(String email,String pass, Status status){
        FirebaseAuth auth= FirebaseAuth.getInstance();
        auth.signInWithEmailAndPassword(email,pass)
            .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                @Override
                public void onComplete(@NonNull Task<AuthResult> task) {
                    if(task.isSuccessful()) {
                        status.isSuccessful(true);
                    }

                    else
                        status.isSuccessful(false);
                }
            });

    }
    public static void signUp(String email,String pass, String firstName, String lastName, String phoneNumber, Status status){
        FirebaseAuth auth= FirebaseAuth.getInstance();
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference().child("users");
        Client client = new Client(email, firstName, lastName, phoneNumber);
        auth.createUserWithEmailAndPassword(email,pass)
                .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if(task.isSuccessful()){
                            ref.child(Objects.requireNonNull(auth.getCurrentUser()).getUid()).child("profile").setValue(client);
                            status.isSuccessful(true);
                        }
                        else
                            status.isSuccessful(false);
                    }
                });
    }
}
