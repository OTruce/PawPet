package com.example.pawpet;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Picasso;

import de.hdodenhof.circleimageview.CircleImageView;

public class vet_clicked extends AppCompatActivity {

    Button sendmsg;
    CircleImageView imageView;
    TextView name, phone, mail, last, location, motto;

    String nameofvet, lastnameofvet, phoneofvet, mailofvet, locationofvet, mottoofvet;

    DatabaseReference reference;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vet_clicked);

        imageView=findViewById(R.id.vetimage);
        name=findViewById(R.id.vetname);
        last = findViewById(R.id.vetlastname);
        phone=findViewById(R.id.vetno);
        mail=findViewById(R.id.vetmail);
        motto=findViewById(R.id.vetquote);
        location=findViewById(R.id.vetlocation);

        showvetdetails();

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbarvetclicked);

        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        reference = FirebaseDatabase.getInstance().getReference("vets");
        Query vetQuery = reference.orderByChild("emailcreate").equalTo(mailofvet);

        vetQuery.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                // Check if dataSnapshot has data for the specific vet
                if (dataSnapshot.exists()) {
                    // Retrieve the vet's data
                    DataSnapshot vetSnapshot = dataSnapshot.getChildren().iterator().next(); // Assuming there is only one vet with the given email
                    String vetUid = vetSnapshot.getKey(); // Get the vet's UID

                    // Now, use the vetUid to fetch the vet's profile picture or other data
                    DatabaseReference vetRef = reference.child(vetUid);
                    // Retrieve the profile picture URL from the database
                    vetRef.child("profilepicture").addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                            if (dataSnapshot.exists()) {
                                String profilePictureUrl = dataSnapshot.getValue(String.class);

                                if (profilePictureUrl != null && !profilePictureUrl.isEmpty()) {
                                    // Load the profile picture into the ImageView using Picasso
                                    Picasso.get().load(profilePictureUrl).into(imageView);
                                } else {
                                    // If profilePictureUrl is empty or null, load a default profile picture
                                    Picasso.get().load(R.drawable.profile).into(imageView);
                                }
                            }
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError databaseError) {
                            // Handle errors, if any
                        }
                    });
                } else {
                    // Handle the case where the vet with the specified email is not found

                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle errors, if any
            }
        });




        sendmsg = findViewById(R.id.button2);
        sendmsg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent show = new Intent(getApplicationContext(),
                        Opened_chat.class);

                // Retrieve data from the current activity (pet_profile) as needed
                String vetname = getIntent().getStringExtra("firstname");
                String vetnametwo = getIntent().getStringExtra("lastname");
                String vetphone = getIntent().getStringExtra("phoneno");
                String vetemail = getIntent().getStringExtra("emailcreate");
                String vetkvb = getIntent().getStringExtra("kvbno");
                String vetpic = getIntent().getStringExtra("profilepicture");


                // Pass the data to the PetData activity
                show.putExtra("firstname", vetname);
                show.putExtra("lastname", vetnametwo);
                show.putExtra("phoneno", vetphone);
                show.putExtra("emailcreate", vetemail);
                show.putExtra("kvbno", vetkvb);
                show.putExtra("profilepicture", vetpic);

                startActivity(show);

            }
        });

    }

    private void showvetdetails() {
        Intent intent =  getIntent();

        nameofvet = intent.getStringExtra("firstname");
        lastnameofvet = intent.getStringExtra("lastname");
        phoneofvet = intent.getStringExtra("phoneno");
        mailofvet = intent.getStringExtra("emailcreate");
        locationofvet = intent.getStringExtra("location");
        mottoofvet = intent.getStringExtra("motto");

        name.setText(nameofvet);
        last.setText(lastnameofvet);
        phone.setText(phoneofvet);
        mail.setText(mailofvet);
        location.setText(locationofvet);
        motto.setText(mottoofvet);
    }
}