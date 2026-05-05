package com.example.pawpet;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;

public class Password_recovery extends AppCompatActivity {
    Button confirm;
    TextInputLayout email;
    FirebaseAuth auth;
    String stremail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pasword_recovery);

        confirm = findViewById(R.id.confirm_btn);
        email = findViewById(R.id.email_reset);

        auth = FirebaseAuth.getInstance();

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbarreset);

        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });



        confirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                 stremail = email.getEditText().getText().toString().trim();
                if (!TextUtils.isEmpty(stremail)){
                    resetpassword();
                }else{
                    email.setError("Field cannot be empty");
                }
            }
        });
    }

    private void resetpassword() {
        confirm.setVisibility(View.INVISIBLE);

        auth.sendPasswordResetEmail(stremail).addOnSuccessListener(new OnSuccessListener<Void>() {
            @Override
            public void onSuccess(Void unused) {
                Toast.makeText(Password_recovery.this, "Reset Password link has been sent to your Email", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(Password_recovery.this, Log_In_pg.class);
                startActivity(intent);
                finish();
            }
        })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(Password_recovery.this, "ERROR :-" + e.getMessage(), Toast.LENGTH_SHORT).show();
                        confirm.setVisibility(View.VISIBLE);
                    }
                });
    }
}