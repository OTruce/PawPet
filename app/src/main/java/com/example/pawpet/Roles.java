package com.example.pawpet;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;

import de.hdodenhof.circleimageview.CircleImageView;

public class Roles extends AppCompatActivity {

    CircleImageView vet, petowner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_roles);

        vet = findViewById(R.id.pawvet);
        petowner = findViewById(R.id.pawpet);

        vet.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent show = new Intent(getApplicationContext(),
                        loginvet.class);
                startActivity(show);
            }
        });

        petowner.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent show = new Intent(getApplicationContext(),
                        Log_In_pg.class);
                startActivity(show);            }
        });
    }
}