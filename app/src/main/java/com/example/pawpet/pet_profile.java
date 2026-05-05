package com.example.pawpet;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Picasso;

import de.hdodenhof.circleimageview.CircleImageView;

public class pet_profile extends AppCompatActivity {

    Button vaccines , deworm , other_meds , editpetprof, delete;
    TextView pet_nameprof , textView;
    CircleImageView picture;
    ImageButton download, place;
    String nameofpet , extranotes, species;
    String userID;
    FirebaseAuth auth;


    DatabaseReference reference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pet_profile);

        delete = findViewById(R.id.buttondelete);
        download = findViewById(R.id.imageButtondownload);
        picture = findViewById(R.id.peticon);
        pet_nameprof = findViewById(R.id.nameofpet);
        textView = findViewById(R.id.sidenoteprof);
        place  = findViewById(R.id.placeholder);

        showpetdetails();

        download.setEnabled(false); // Make the button unclickable
        place.setEnabled(false);
        download.setVisibility(View.GONE); // Make the button invisible but will not take up space

        auth = FirebaseAuth.getInstance(); // Initialize FirebaseAuth
        userID = auth.getCurrentUser().getUid();
        reference = FirebaseDatabase.getInstance().getReference("users").child(userID).child("Pets");


        // Retrieve the profile picture URL from the database
        DatabaseReference petRef = reference.child(nameofpet); // Make sure petKey is the correct key for the pet
        petRef.child("petpicture").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    String profilePictureUrl = dataSnapshot.getValue(String.class);

                    if (profilePictureUrl != null && !profilePictureUrl.isEmpty()) {
                        // Load the profile picture into the ImageView using Picasso
                        Picasso.get().load(profilePictureUrl).into(picture);
                    } else {
                        // If profilePictureUrl is empty or null, load a default profile picture
                        Picasso.get().load(R.drawable.pet_icon).into(picture);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle errors, if any
            }
        });


        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbarpet);

        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });


        delete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                deletepetprofile();
            }
        });

        download.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent show = new Intent(getApplicationContext(),
                        PetData.class);


                //Get user details
                String username = getIntent().getStringExtra("firstname");
                String usernumber = getIntent().getStringExtra("phoneno");

                //Pass that data
                show.putExtra("firstname" , username);
                show.putExtra("phoneno" , usernumber);


                // Retrieve data from the current activity (pet_profile) as needed
                String petName = getIntent().getStringExtra("petname");
                String age = getIntent().getStringExtra("age");
                String type = getIntent().getStringExtra("type");
                String breed = getIntent().getStringExtra("breed");
                String gender = getIntent().getStringExtra("gender");
                String sidenote = getIntent().getStringExtra("sidenote");
                String dateAdministered = getIntent().getStringExtra("dateAdministered");
                String medicationName = getIntent().getStringExtra("medicationName");
                String nextDueDate = getIntent().getStringExtra("nextDueDate");

                // Pass the data to the PetData activity
                show.putExtra("petname", petName);
                show.putExtra("age", age);
                show.putExtra("type", type);
                show.putExtra("breed", breed);
                show.putExtra("gender", gender);
                show.putExtra("sidenote", sidenote);
                show.putExtra("dateAdministered", dateAdministered);
                show.putExtra("medicationName", medicationName);
                show.putExtra("nextDueDate", nextDueDate);

                startActivity(show);

            }
        });




        vaccines = findViewById(R.id.vaccines);
        vaccines.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (species.equals("Dog")){
                    Intent show = new Intent(getApplicationContext(),
                            Vaccines.class);

                    // Retrieve data from the current activity (pet_profile) as needed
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

                    // Pass the data to the Deworming activity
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
                }else {
                    Intent show = new Intent(getApplicationContext(),
                            catVaccines.class);

                    // Retrieve data from the current activity (pet_profile) as needed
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

                    // Pass the data to the Deworming activity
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
            }
        });

        deworm = findViewById(R.id.deworming);
        deworm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent show = new Intent(getApplicationContext(),
                        Deworming.class);
                // Retrieve data from the current activity (pet_profile) as needed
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

                // Pass the data to the Deworming activity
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

        other_meds = findViewById(R.id.other_meds);
        other_meds.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent show = new Intent(getApplicationContext(),
                        Other_medication.class);
                // Retrieve data from the current activity (pet_profile) as needed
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

                // Pass the data to the othermeds activity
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


        editpetprof = findViewById(R.id.editpetprofilebtn);
        editpetprof.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent show = new Intent(getApplicationContext(),
                        Edit_pet_acc.class);

                // Retrieve data from the current activity (pet_profile) as needed
                String petName = getIntent().getStringExtra("petname");
                String age = getIntent().getStringExtra("age");
                String type = getIntent().getStringExtra("type");
                String breed = getIntent().getStringExtra("breed");
                String gender = getIntent().getStringExtra("gender");
                String sidenote = getIntent().getStringExtra("sidenote");
                String ageinweeks = getIntent().getStringExtra("ageofpet");

                // Pass the data to the Edit_pet_acc activity
                show.putExtra("petname", petName);
                show.putExtra("age", age);
                show.putExtra("type", type);
                show.putExtra("breed", breed);
                show.putExtra("gender", gender);
                show.putExtra("sidenote", sidenote);
                show.putExtra("ageofpet", ageinweeks);

                startActivity(show);
            }
        });
    }


    private void deletepetprofile() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.delete_dialog_box, null);

        // Set the custom dialog view
        builder.setView(dialogView);

        // Find "Yes" and "No" buttons in the delete dialog layout
        Button yesBtn = dialogView.findViewById(R.id.yes_btn);
        Button noBtn = dialogView.findViewById(R.id.no_btn);

        // Create the AlertDialog
        AlertDialog dialog = builder.create();

        // Set an OnClickListener for the "Yes" button
        yesBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Perform the delete action here
                // Get the key associated with the pet's profile from the intent
                String petKey = getIntent().getStringExtra("petname");

                // Check if petKey is not null
                if (petKey != null) {
                    // Create a reference to the specific pet's data in the database
                    DatabaseReference petRef = reference.child(petKey);

                    // Remove the pet's data from the database
                    petRef.removeValue().addOnCompleteListener(new OnCompleteListener<Void>() {
                        @Override
                        public void onComplete(@NonNull Task<Void> task) {
                            if (task.isSuccessful()) {
                                // Pet data successfully deleted
                                Toast.makeText(pet_profile.this, "Pet profile deleted", Toast.LENGTH_SHORT).show();
                                // Finish the current activity and return to the previous one
                                finish();
                            } else {
                                // Error occurred while deleting the pet data
                                Toast.makeText(pet_profile.this, "Failed to delete pet profile", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
                } else {
                    // petKey is null, handle the error or notify the user
                    Toast.makeText(pet_profile.this, "Unable to delete pet profile", Toast.LENGTH_SHORT).show();
                }

            }
        });

        // Set an OnClickListener for the "No" button
        noBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Dismiss the dialog
                dialog.dismiss();
            }
        });

        // Show the dialog
        dialog.show();

    }

    private void showpetdetails() {
        Intent intent =  getIntent();

        nameofpet = intent.getStringExtra("petname");
        extranotes = intent.getStringExtra("sidenote");
        species = intent.getStringExtra("type");

        pet_nameprof.setText(nameofpet);
        textView.setText(extranotes);

    }
}