package com.example.pawpet;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.OnProgressListener;
import com.google.firebase.storage.UploadTask;
import com.squareup.picasso.Picasso;

import java.io.IOException;
import java.util.UUID;

import de.hdodenhof.circleimageview.CircleImageView;

public class Edit_pet_acc extends AppCompatActivity {

    TextInputLayout nameofpet, ageofpet, typeofpet, breedofpet, genderofpet, petsidenote, ageinwks;
    CircleImageView petpicture;
    String user_petname, user_petage, user_pettype, user_petbreed, user_petgender, user_petsidenote, user_weeks;
    Button editpet;
    String userID;
    FirebaseAuth auth;
    DatabaseReference reference;
    private Uri imagePath;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_pet_acc);



        nameofpet = findViewById(R.id.pet_name_edit);
        ageofpet = findViewById(R.id.age_edit);
        typeofpet = findViewById(R.id.type_edit);
        breedofpet = findViewById(R.id.breed_edit);
        genderofpet = findViewById(R.id.gender_edit);
        petsidenote = findViewById(R.id.sidenote_edit);
        petpicture = findViewById(R.id.editpetpic);


        showAllPetData();

        nameofpet.setEnabled(false);
        ageofpet.setEnabled(false);
        typeofpet.setEnabled(false);
        genderofpet.setEnabled(false);
        // Change the text color for the disabled state
        ColorStateList colorStateList = ColorStateList.valueOf(getResources().getColor(R.color.gray));
        nameofpet.getEditText().setTextColor(colorStateList);
        ageofpet.getEditText().setTextColor(colorStateList);
        typeofpet.getEditText().setTextColor(colorStateList);
        genderofpet.getEditText().setTextColor(colorStateList);


        auth = FirebaseAuth.getInstance(); // Initialize FirebaseAuth
        userID = auth.getCurrentUser().getUid();
        reference = FirebaseDatabase.getInstance().getReference("users").child(userID).child("Pets");

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbareditpet);

        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });



        // Retrieve the profile picture URL from the database
        DatabaseReference petRef = reference.child(user_petname); // Make sure petKey is the correct key for the pet
        petRef.child("petpicture").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    String profilePictureUrl = dataSnapshot.getValue(String.class);

                    // Load the profile picture into the ImageView using Picasso
                    Picasso.get().load(profilePictureUrl).into(petpicture);
                }else{
                    Picasso.get().load(R.drawable.pet_icon).into(petpicture);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle errors, if any
            }
        });

        petpicture.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent photoIntent = new Intent(Intent.ACTION_PICK);
                photoIntent.setType("image/*");
                startActivityForResult(photoIntent, 1);
            }
        });




        editpet = findViewById(R.id.editpetaddbtn);
        editpet.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (imagePath != null) {
                    // No changes made
                    uploadimage();
                    Toast.makeText(Edit_pet_acc.this, "Image Changed", Toast.LENGTH_SHORT).show();
                } else if(isAnyFieldChanged()){
                    Toast.makeText(Edit_pet_acc.this, "Changes Saved Successfully", Toast.LENGTH_SHORT).show();
                    finish();
                }else{
                    Toast.makeText(Edit_pet_acc.this, "No Changes Made", Toast.LENGTH_SHORT).show();

                }
            }

            private boolean isAnyFieldChanged() {
                boolean anyFieldChanged = false;

                // Check if any field has changed and update it
                String newAge = ageofpet.getEditText().getText().toString();
                String newType = typeofpet.getEditText().getText().toString();
                String newBreed = breedofpet.getEditText().getText().toString();
                String newGender = genderofpet.getEditText().getText().toString();
                String newSidenote = petsidenote.getEditText().getText().toString();

                if (!user_petage.equals(newAge)) {
                    reference.child(user_petname).child("age").setValue(newAge);
                    user_petage = newAge;
                    anyFieldChanged = true;
                }

                if (!user_pettype.equals(newType)) {
                    reference.child(user_petname).child("type").setValue(newType);
                    user_pettype = newType;
                    anyFieldChanged = true;
                }

                if (!user_petbreed.equals(newBreed)) {
                    reference.child(user_petname).child("breed").setValue(newBreed);
                    user_petbreed = newBreed;
                    anyFieldChanged = true;
                }

                if (!user_petgender.equals(newGender)) {
                    reference.child(user_petname).child("gender").setValue(newGender);
                    user_petgender = newGender;
                    anyFieldChanged = true;
                }

                if (!user_petsidenote.equals(newSidenote)) {
                    reference.child(user_petname).child("sidenote").setValue(newSidenote);
                    user_petsidenote = newSidenote;
                    anyFieldChanged = true;
                }

                return anyFieldChanged;
            }
        });


    }
    private void uploadimage() {


        FirebaseStorage.getInstance().getReference("images/"+ UUID.randomUUID().toString()).putFile(imagePath).addOnCompleteListener(new OnCompleteListener<UploadTask.TaskSnapshot>() {
            @Override
            public void onComplete(@NonNull Task<UploadTask.TaskSnapshot> task) {
                if (task.isSuccessful()){
                    task.getResult().getStorage().getDownloadUrl().addOnCompleteListener(new OnCompleteListener<Uri>() {
                        @Override
                        public void onComplete(@NonNull Task<Uri> task) {
                            if (task.isSuccessful()){
                                updateprofilepicture(task.getResult().toString());
                            }
                        }
                    });
                }
            }
        });

    }

    private void updateprofilepicture(String url) {
        DatabaseReference petRef = FirebaseDatabase.getInstance().getReference("users")
                .child(userID)
                .child("Pets")
                .child(user_petname); // Specify the correct child path

        // Update the petpicture value
        petRef.child("petpicture").setValue(url);
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 1 && resultCode == RESULT_OK && data!= null){
            imagePath = data.getData();
            getImageInImageView();
        }
    }

    private void getImageInImageView() {
        Bitmap bitmap = null;
        try {
            bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imagePath);
        } catch (IOException e) {
            e.printStackTrace();
        }
        petpicture.setImageBitmap(bitmap);
    }



    private void showAllPetData() {
        Intent intent =  getIntent();

        user_petname = intent.getStringExtra("petname");
        user_petage = intent.getStringExtra("age");
        user_pettype = intent.getStringExtra("type");
        user_petbreed = intent.getStringExtra("breed");
        user_petgender = intent.getStringExtra("gender");
        user_petsidenote = intent.getStringExtra("sidenote");

        if (user_petbreed == null || user_petbreed.isEmpty()) {
            user_petbreed = "-";
        }

        if (user_petsidenote == null || user_petsidenote.isEmpty()) {
            user_petsidenote = "-";
        }

        nameofpet.getEditText().setText(user_petname);
        ageofpet.getEditText().setText(user_petage);
        typeofpet.getEditText().setText(user_pettype);
        breedofpet.getEditText().setText(user_petbreed);
        genderofpet.getEditText().setText(user_petgender);
        petsidenote.getEditText().setText(user_petsidenote);



    }
}