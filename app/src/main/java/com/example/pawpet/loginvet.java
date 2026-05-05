package com.example.pawpet;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

public class loginvet extends AppCompatActivity {

    Button button_home_page;
    Button link_createacc;
    Button forgot_password;
    TextInputLayout emaillogin, password;
    FirebaseAuth mAuth;





    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_loginvet);

        emaillogin = findViewById(R.id.username);
        password = findViewById(R.id.password);
        mAuth = FirebaseAuth.getInstance();


        forgot_password = findViewById(R.id.forgot_pass);
        forgot_password.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent show = new Intent(getApplicationContext(),
                        Forgotpassvet.class);
                startActivity(show);
            }
        });


        link_createacc = findViewById(R.id.signup);
        link_createacc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent show = new Intent(getApplicationContext(),
                        Createacc_Vet.class);
                startActivity(show);
            }
        });

        button_home_page = findViewById(R.id.signin);
        button_home_page.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                String email, pass;
                email = String.valueOf(emaillogin.getEditText().getText());
                pass = String.valueOf(password.getEditText().getText());

                if (!validateusername() | !validatepassword())
                    return;


                mAuth.signInWithEmailAndPassword(email, pass)
                        .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                            @Override
                            public void onComplete(@NonNull Task<AuthResult> task) {
                                if (task.isSuccessful()) {
                                    isUser();
                                    Intent show = new Intent(getApplicationContext(),
                                            Homepage_vet.class);
                                    startActivity(show);
                                    finish();

                                } else {
                                    Toast.makeText(loginvet.this, "Authentication failed.",
                                            Toast.LENGTH_SHORT).show();
                                }
                            }
                        });



            }
        });
    }

    private void isUser() {
        final String userEnteredEmail = emaillogin.getEditText().getText().toString().trim();

        DatabaseReference reference = FirebaseDatabase.getInstance().getReference("vets");

        Query checkUser = reference.orderByChild("emailcreate").equalTo(userEnteredEmail);

        checkUser.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    emaillogin.setError(null);
                    emaillogin.setErrorEnabled(false);

                    for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                        String usernameFromDB = dataSnapshot.child("username").getValue(String.class);
                        String emailFromDB = dataSnapshot.child("emailcreate").getValue(String.class);
                        String birthdayFromDB = dataSnapshot.child("birthday").getValue(String.class);
                        String firstnameFromDB = dataSnapshot.child("firstname").getValue(String.class);
                        String lastnameFromDB = dataSnapshot.child("lastname").getValue(String.class);
                        String kvbFromDB = dataSnapshot.child("kvbno").getValue(String.class);
                        String mottoFromDB = dataSnapshot.child("motto").getValue(String.class);
                        String phonenoFromDB = dataSnapshot.child("phoneno").getValue(String.class);

                        Intent intent = new Intent(getApplicationContext(), Homepage_vet.class);
                        intent.putExtra("emailcreate", emailFromDB);
                        intent.putExtra("username", usernameFromDB);
                        intent.putExtra("firstname", firstnameFromDB);
                        intent.putExtra("lastname", lastnameFromDB);
                        intent.putExtra("kvbno", kvbFromDB);
                        intent.putExtra("motto", mottoFromDB);
                        intent.putExtra("birthday", birthdayFromDB);
                        intent.putExtra("phoneno", phonenoFromDB);
                        startActivity(intent);
                        finish();
                    }
                } else {
                    emaillogin.setError("Email not found");
                    emaillogin.setErrorEnabled(true);
                    emaillogin.requestFocus();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
    }









    //Validation
    private Boolean validateusername() {
        String val = emaillogin.getEditText().getText().toString();
        if (val.isEmpty()) {
            emaillogin.setError("Field cannot be empty!");
            return false;
        }else {
            emaillogin.setError(null);
            return true;
        }

    }

    private Boolean validatepassword() {
        String val = password.getEditText().getText().toString();

        if (val.isEmpty()) {
            password.setError("Field cannot be empty!");
            return false;

        }else{
            password.setError(null);
            return true;
        }
    }
}