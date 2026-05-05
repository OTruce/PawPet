package com.example.pawpet;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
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
import com.google.firebase.storage.UploadTask;
import com.squareup.picasso.Picasso;

import java.io.IOException;
import java.util.UUID;

import de.hdodenhof.circleimageview.CircleImageView;

public class Vetprofile extends AppCompatActivity {

    TextInputLayout prof_username, prof_firstname, prof_lastname,prof_kvb, prof_phoneno, prof_birthday, prof_email, prof_motto;
    String user_user, user_first, user_last, kvb, user_phone, user_birth, user_email, vetmotto, userID;

    CircleImageView profilepic;
    FirebaseAuth auth;
    Button edit;
    private Uri imagePath;



    DatabaseReference reference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vetprofile);

        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        ((Window) window).setStatusBarColor(ContextCompat.getColor(this, R.color.teal));

        prof_username = findViewById(R.id.user_username);
        prof_firstname = findViewById(R.id.user_firstname);
        prof_lastname = findViewById(R.id.user_lastname);
        prof_kvb = findViewById(R.id.user_kvbno);
        prof_phoneno = findViewById(R.id.user_phoneno);
        prof_birthday = findViewById(R.id.user_birthday);
        prof_email = findViewById(R.id.user_email);
        profilepic = findViewById(R.id.profile_picture_human);
        prof_motto = findViewById(R.id.motto);
        edit = findViewById(R.id.savebtn);

        prof_username.setEnabled(false);
        prof_birthday.setEnabled(false);
        prof_email.setEnabled(false);
        prof_kvb.setEnabled(false);
        // Change the text color for the disabled state
        ColorStateList colorStateList = ColorStateList.valueOf(getResources().getColor(R.color.gray));
        prof_username.getEditText().setTextColor(colorStateList);
        prof_birthday.getEditText().setTextColor(colorStateList);
        prof_email.getEditText().setTextColor(colorStateList);
        prof_kvb.getEditText().setTextColor(colorStateList);


        auth = FirebaseAuth.getInstance();
        userID = auth.getCurrentUser().getUid();
        reference =  FirebaseDatabase.getInstance().getReference("vets").child(userID);
        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("vets").child(userID);
        userRef.child("profilepicture").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    String profilePictureUrl = dataSnapshot.getValue(String.class);

                    if (profilePictureUrl != null && !profilePictureUrl.isEmpty()) {
                        // Load the profile picture into the ImageView using Picasso
                        Picasso.get().load(profilePictureUrl).into(profilepic);
                    } else {
                        // If profilePictureUrl is empty or null, load a default profile picture
                        Picasso.get().load(R.drawable.profile).into(profilepic);
                    }

                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle errors, if any
            }
        });

        showAllUserData();

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbarprof);

        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });


        profilepic.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent photoIntent = new Intent(Intent.ACTION_PICK);
                photoIntent.setType("image/*");
                startActivityForResult(photoIntent, 1);            }
        });


        edit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                if (imagePath != null) {
                    uploadimage();
                    Toast.makeText(Vetprofile.this, "Image Uploaded", Toast.LENGTH_SHORT).show();
                }else if(isNameChanged() || isPhoneChanged() || isFirstnameChanged() || isLastnameChanged() ||
                        isBirthdayChanged() || iskvbChanged() || ismottochanged()){
                    Toast.makeText(Vetprofile.this, "Change Successful", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(Vetprofile.this, "No Changes Made", Toast.LENGTH_SHORT).show();

                    }
                }

            private boolean ismottochanged() {
                if(!vetmotto.equals(prof_motto.getEditText().getText().toString())){
                    reference.child("motto").setValue(prof_motto.getEditText().getText().toString());
                    vetmotto = prof_motto.getEditText().getText().toString();
                    return true;
                }else {
                    return false;
                }
            }


            private boolean isBirthdayChanged() {
                if(!user_birth.equals(prof_birthday.getEditText().getText().toString())){
                    reference.child("birthday").setValue(prof_birthday.getEditText().getText().toString());
                    user_birth = prof_birthday.getEditText().getText().toString();
                    return true;
                }else {
                    return false;
                }
            }

            private boolean isLastnameChanged() {
                if(!user_last.equals(prof_lastname.getEditText().getText().toString())){
                    reference.child("lastname").setValue(prof_lastname.getEditText().getText().toString());
                    user_last = prof_lastname.getEditText().getText().toString();
                    return true;
                }else {
                    return false;
                }
            }

            private boolean isFirstnameChanged() {
                if(!user_first.equals(prof_firstname.getEditText().getText().toString())){
                    reference.child("firstname").setValue(prof_firstname.getEditText().getText().toString());
                    user_first = prof_firstname.getEditText().getText().toString();
                    return true;
                }else {
                    return false;
                }
            }

            private boolean isPhoneChanged() {
                if(!user_phone.equals(prof_phoneno.getEditText().getText().toString())){
                    reference.child("phoneno").setValue(prof_phoneno.getEditText().getText().toString());
                    user_phone = prof_phoneno.getEditText().getText().toString();


                    return true;
                }else {
                    return false;
                }
            }


             private boolean isNameChanged() {

             if(!user_user.equals(prof_username.getEditText().getText().toString())){
             reference.child("username").setValue(prof_username.getEditText().getText().toString());
             user_user = prof_username.getEditText().getText().toString();
             return true;
             }else {
             return false;
             }

             }

            private boolean iskvbChanged() {
                if(!kvb.equals(prof_kvb.getEditText().getText().toString())){
                    reference.child("kvbno").setValue(prof_kvb.getEditText().getText().toString());
                    kvb = prof_kvb.getEditText().getText().toString();


                    return true;
                }else {
                    return false;
                }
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
        DatabaseReference ownerRef = FirebaseDatabase.getInstance().getReference("vets")
                .child(userID); // Specify the correct child path

        ownerRef.child("profilepicture").setValue(url);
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
        profilepic.setImageBitmap(bitmap);
    }


    private void showAllUserData() {
        Intent intent =  getIntent();


        user_user = intent.getStringExtra("username");
        user_first = intent.getStringExtra("firstname");
        user_last = intent.getStringExtra("lastname");
        kvb = intent.getStringExtra("kvbno");
        user_phone = intent.getStringExtra("phoneno");
        user_birth = intent.getStringExtra("dateofbirth");
        user_email = intent.getStringExtra("emailcreate");
        vetmotto = intent.getStringExtra("motto");


        prof_username.getEditText().setText(user_user);
        prof_firstname.getEditText().setText(user_first);
        prof_lastname.getEditText().setText(user_last);
        prof_kvb.getEditText().setText(kvb);
        prof_phoneno.getEditText().setText(user_phone);
        prof_birthday.getEditText().setText(user_birth);
        prof_email.getEditText().setText(user_email);
        prof_motto.getEditText().setText(vetmotto);

    }
}