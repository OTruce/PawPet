package com.example.pawpet;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;


public class Vaccines extends AppCompatActivity {

    Button rabies, dhlp, parvo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vaccines);

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbarvaccines);

        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });


        rabies = findViewById(R.id.Rabies);
        rabies.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent show = new Intent(getApplicationContext(),
                        Rabies.class);

                // Retrieve data from the current activity as needed
                String petName = getIntent().getStringExtra("petname");
                String age = getIntent().getStringExtra("age");
                String type = getIntent().getStringExtra("type");
                String breed = getIntent().getStringExtra("breed");
                String gender = getIntent().getStringExtra("gender");
                String sidenote = getIntent().getStringExtra("sidenote");
                int weeksage = getIntent().getIntExtra("ageofpet", 0);
                String dateAdministered = getIntent().getStringExtra("dateAdministered");
                String medicationName = getIntent().getStringExtra("medicationName");
                String nextDueDate = getIntent().getStringExtra("nextDueDate");

                // Pass the data to the next activity
                show.putExtra("petname", petName);
                show.putExtra("age", age);
                show.putExtra("type", type);
                show.putExtra("breed", breed);
                show.putExtra("gender", gender);
                show.putExtra("sidenote", sidenote);
                show.putExtra("ageofpet", weeksage);
                show.putExtra("dateAdministered", dateAdministered);
                show.putExtra("medicationName", medicationName);
                show.putExtra("nextDueDate", nextDueDate);
                startActivity(show);
            }
        });

        dhlp = findViewById(R.id.dhlp);
        dhlp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent show = new Intent(getApplicationContext(),
                        DHLP.class);
                // Retrieve data from the current activity as needed
                String petName = getIntent().getStringExtra("petname");
                String age = getIntent().getStringExtra("age");
                String type = getIntent().getStringExtra("type");
                String breed = getIntent().getStringExtra("breed");
                String gender = getIntent().getStringExtra("gender");
                String sidenote = getIntent().getStringExtra("sidenote");
                int weeksage = getIntent().getIntExtra("ageofpet", 0);
                String dateAdministered = getIntent().getStringExtra("dateAdministered");
                String medicationName = getIntent().getStringExtra("medicationName");
                String nextDueDate = getIntent().getStringExtra("nextDueDate");

                // Pass the data to the activity
                show.putExtra("petname", petName);
                show.putExtra("age", age);
                show.putExtra("type", type);
                show.putExtra("breed", breed);
                show.putExtra("gender", gender);
                show.putExtra("sidenote", sidenote);
                show.putExtra("ageofpet", weeksage);
                show.putExtra("dateAdministered", dateAdministered);
                show.putExtra("medicationName", medicationName);
                show.putExtra("nextDueDate", nextDueDate);
                startActivity(show);
            }
        });

        parvo = findViewById(R.id.parvo);
        parvo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent show = new Intent(getApplicationContext(),
                        Parvo.class);
                // Retrieve data from the current activity as needed
                String petName = getIntent().getStringExtra("petname");
                String age = getIntent().getStringExtra("age");
                String type = getIntent().getStringExtra("type");
                String breed = getIntent().getStringExtra("breed");
                String gender = getIntent().getStringExtra("gender");
                String sidenote = getIntent().getStringExtra("sidenote");
                int weeksage = getIntent().getIntExtra("ageofpet", 0);
                String dateAdministered = getIntent().getStringExtra("dateAdministered");
                String medicationName = getIntent().getStringExtra("medicationName");
                String nextDueDate = getIntent().getStringExtra("nextDueDate");

                // Pass the data to the activity
                show.putExtra("petname", petName);
                show.putExtra("age", age);
                show.putExtra("type", type);
                show.putExtra("breed", breed);
                show.putExtra("gender", gender);
                show.putExtra("sidenote", sidenote);
                show.putExtra("ageofpet", weeksage);
                show.putExtra("dateAdministered", dateAdministered);
                show.putExtra("medicationName", medicationName);
                show.putExtra("nextDueDate", nextDueDate);
                startActivity(show);
            }
        });

    }
}