package com.example.pawpet;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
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
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

import de.hdodenhof.circleimageview.CircleImageView;

public class Pet_owner_profile extends AppCompatActivity {
TextInputLayout prof_username, prof_firstname, prof_lastname, prof_phoneno, prof_birthday, prof_email;
String user_user, user_first, user_last, user_phone, user_birth, user_email, userID;

CircleImageView profilepic;
FirebaseAuth auth;
Button edit;
private Uri imagePath;


DatabaseReference reference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pet_owner_profile);


        prof_username = findViewById(R.id.user_username);
        prof_firstname = findViewById(R.id.user_firstname);
        prof_lastname = findViewById(R.id.user_lastname);
        prof_phoneno = findViewById(R.id.user_phoneno);
        prof_birthday = findViewById(R.id.user_birthday);
        prof_email = findViewById(R.id.user_email);
        profilepic = findViewById(R.id.profile_picture_human);
        edit = findViewById(R.id.savebtn);

        prof_username.setEnabled(false);
        prof_birthday.setEnabled(false);
        prof_email.setEnabled(false);

        // Change the text color for the disabled state
        ColorStateList colorStateList = ColorStateList.valueOf(getResources().getColor(R.color.gray));
        prof_username.getEditText().setTextColor(colorStateList);
        prof_birthday.getEditText().setTextColor(colorStateList);
        prof_email.getEditText().setTextColor(colorStateList);

        auth = FirebaseAuth.getInstance();
        userID = auth.getCurrentUser().getUid();
        reference = FirebaseDatabase.getInstance().getReference("users").child(userID);

        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("users").child(userID);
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

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbarprof);

        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });


        showAllUserData();
        obtaindate();
        checkAndNotifyBirthday();

    /**    if (isUserBirthdayToday(prof_birthday.getEditText().getText().toString())) {
            sendBirthdayNotification(prof_firstname.getEditText().getText().toString());
        }else {
            // return false;
        } **/


        profilepic.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent photoIntent = new Intent(Intent.ACTION_PICK);
                photoIntent.setType("image/*");
                startActivityForResult(photoIntent, 1);
            }
        });


        edit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                if (imagePath != null) {
                    uploadimage();
                    Toast.makeText(Pet_owner_profile.this, "Image Uploaded", Toast.LENGTH_SHORT).show();
                } else if (isAnyFieldChanged()) {
                    Toast.makeText(Pet_owner_profile.this, "Saved", Toast.LENGTH_SHORT).show();
                }else {
                    Toast.makeText(Pet_owner_profile.this, "", Toast.LENGTH_SHORT).show();
                }



            }

            private boolean isAnyFieldChanged() {
                boolean anyFieldChanged = false;

                // Check if any field has changed and update it
                String newUsername = prof_username.getEditText().getText().toString();
                String newFirstname = prof_firstname.getEditText().getText().toString();
                String newLastname = prof_lastname.getEditText().getText().toString();
                String newPhone = prof_phoneno.getEditText().getText().toString();

                if (!user_user.equals(newUsername)) {
                    reference.child("username").setValue(newUsername);
                    user_user = newUsername;
                    anyFieldChanged = true;
                }

                if (!user_first.equals(newFirstname)) {
                    reference.child("firstname").setValue(newFirstname);
                    user_first = newFirstname;
                    anyFieldChanged = true;
                }

                if (!user_last.equals(newLastname)) {
                    reference.child("lastname").setValue(newLastname);
                    user_last = newLastname;
                    anyFieldChanged = true;
                }

                if (!user_phone.equals(newPhone)) {
                    reference.child("phoneno").setValue(newPhone);
                    user_phone = newPhone;
                    anyFieldChanged = true;
                }



                return anyFieldChanged;
            }


          /**  private boolean isBirthdayChanged() {
                if (!user_birth.equals(prof_birthday.getEditText().getText().toString())) {
                    userRef.child(user_user).child("birthday").setValue(prof_birthday.getEditText().getText().toString());
                    user_birth = prof_birthday.getEditText().getText().toString();
                    return true;
                } else {
                    return false;
                }
            }

            private boolean isLastnameChanged() {
                if (!user_last.equals(prof_lastname.getEditText().getText().toString())) {
                    userRef.child(user_user).child("lastname").setValue(prof_lastname.getEditText().getText().toString());
                    user_last = prof_lastname.getEditText().getText().toString();
                    return true;
                } else {
                    return false;
                }
            }

            private boolean isFirstnameChanged() {
                if (!user_first.equals(prof_firstname.getEditText().getText().toString())) {
                    userRef.child(user_user).child("firstname").setValue(prof_firstname.getEditText().getText().toString());
                    user_first = prof_firstname.getEditText().getText().toString();
                    return true;
                } else {
                    return false;
                }
            }

            private boolean isPhoneChanged() {
                if (!user_phone.equals(prof_phoneno.getEditText().getText().toString())) {
                    userRef.child(user_user).child("phoneno").setValue(prof_phoneno.getEditText().getText().toString());
                    user_phone = prof_phoneno.getEditText().getText().toString();


                    return true;
                } else {
                    return false;
                }
            }

            /**
             * private boolean isPasswordChanged() {
             * if(!user_email.equals(prof_email.getEditText().getText().toString())){
             * user_email = prof_email.getEditText().getText().toString();
             * reference.child(user_user).child("password").setValue(prof_email.getEditText().getText().toString());
             * return true;
             * }else {
             * return false;
             * }
             * }


            private boolean isNameChanged() {

                if (!user_user.equals(prof_username.getEditText().getText().toString())) {
                    userRef.child(user_user).child("username").setValue(prof_username.getEditText().getText().toString());
                    user_user = prof_username.getEditText().getText().toString();
                    return true;
                } else {
                    return false;
                }

            }**/
        });

      /**  Date currentDate = new Date();

        // Check if it's the user's birthday
        if (user_birth.equals(currentDate)) {
            // Trigger the birthday notification
            String title = "Birthday Reminder";
            String notificationMessage = "🎉 Happy Birthday " + user_first + "! May your day be filled with love, laughter, and unforgettable moments! 🎂";

            // Schedule the notification using AlarmManager or any other appropriate mechanism
            // Example code to schedule a one-time notification:
            Birthdaynotificationhelper.createNotificationChannel(getApplicationContext());
            Birthdaynotificationhelper.showNotification(getApplicationContext(), title, notificationMessage);
        }**/
    }

    // Method to get today's date as a string
    public String obtaindate() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("MM/dd", Locale.US); // Use the format that matches your birthday storage format
        Calendar calendar = Calendar.getInstance();
        return dateFormat.format(calendar.getTime());
    }

    // Method to check if today is the user's birthday and send a notification if true
    public void checkAndNotifyBirthday() {
        String todayDate = obtaindate(); // Get today's date

        // Get the current user's ID
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        // Create a reference to the user's birthday in the database
        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("users").child(userId);

        userRef.child("dateofbirth").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                String userBirthday = task.getResult().getValue(String.class);
                SimpleDateFormat dateFormat = new SimpleDateFormat("MM/dd", Locale.US);

                try {
                    String formattedUserBirthday = dateFormat.format(dateFormat.parse(userBirthday));
                    if (todayDate.equals(formattedUserBirthday)) {
                        sendBirthdayNotification(prof_firstname.getEditText().getText().toString()); // Call your notification method
                    }
                } catch (ParseException e) {
                    e.printStackTrace();
                }
            }
        });
    }

    // Helper function to check if it's the user's birthday today
    /**private boolean isUserBirthdayToday(String dob) {
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd", Locale.US);
            Date birthDate = dateFormat.parse(dob);

            Calendar birthCalendar = Calendar.getInstance();
            birthCalendar.setTime(birthDate);

            // Get the current date
            Calendar currentCalendar = Calendar.getInstance();

            // Compare the month and day of birth with the current date
            return (birthCalendar.get(Calendar.MONTH) == currentCalendar.get(Calendar.MONTH)
                    && birthCalendar.get(Calendar.DAY_OF_MONTH) == currentCalendar.get(Calendar.DAY_OF_MONTH));
        } catch (Exception e) {
            e.printStackTrace();
            return false; // Handle exceptions or return false if there's an issue with date parsing
        }
    }
**/
    // Helper function to send a birthday notification
    private void sendBirthdayNotification(String userFirstName) {
        String title = "Happy Birthday!";
        String notificationMessage = "🎉 Happy Birthday " + userFirstName + "! May your day be filled with love, laughter, and unforgettable moments! 🎂";

        Birthdaynotificationhelper.createNotificationChannel(getApplicationContext());
        Birthdaynotificationhelper.showNotification(getApplicationContext(), title, notificationMessage);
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
        DatabaseReference ownerRef = FirebaseDatabase.getInstance().getReference("users")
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
             user_phone = intent.getStringExtra("phoneno");
             user_birth = intent.getStringExtra("dateofbirth");
             user_email = intent.getStringExtra("emailcreate");


            prof_username.getEditText().setText(user_user);
            prof_firstname.getEditText().setText(user_first);
            prof_lastname.getEditText().setText(user_last);
            prof_phoneno.getEditText().setText(user_phone);
            prof_birthday.getEditText().setText(user_birth);
            prof_email.getEditText().setText(user_email);

    }
}