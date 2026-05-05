package com.example.pawpet;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import androidx.work.WorkRequest;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.view.Window;
import android.view.WindowManager;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity {
    private static int SPLASH_SCREEN = 3000;
    VetHelperclass vet;
    UserHelperclass user;
    String uid;
    FirebaseDatabase rootNode;
    DatabaseReference reference;
    DatabaseReference databaseReference;
    FirebaseAuth auth;
    private static final String PREFS_NAME = "PetAgePrefs";
    private static final String KEY_WORKER_SCHEDULED = "workerScheduled";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_main);


        // Check if the worker has already been scheduled
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        boolean isWorkerScheduled = prefs.getBoolean(KEY_WORKER_SCHEDULED, false);

        if (!isWorkerScheduled) {
            // Schedule the worker to run every 7 days
            WorkRequest updatePetAgeRequest =
                    new PeriodicWorkRequest.Builder(work_schedule_class.class, 7, TimeUnit.DAYS)
                            .build();
            WorkManager.getInstance(this).enqueue(updatePetAgeRequest);

            // Mark the worker as scheduled
            SharedPreferences.Editor editor = prefs.edit();
            editor.putBoolean(KEY_WORKER_SCHEDULED, true);
            editor.apply();
        }


        if (!isOnline()) {
            showOfflineNotification();
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            ((Window) window).setStatusBarColor(ContextCompat.getColor(this, R.color.salmon));
            //((Window) window).setNavigationBarColor(ContextCompat.getColor(this, R.color.salmon));
        }

        rootNode = FirebaseDatabase.getInstance();
        auth = FirebaseAuth.getInstance(); // Initialize Firebase Auth

        if (auth.getCurrentUser() == null) {
            // User not logged in, navigate to login or registration page
            Intent intent = new Intent(MainActivity.this, Roles.class); // Replace with your login activity
            startActivity(intent);
            finish();
        } else {
            uid = auth.getCurrentUser().getUid();
            reference = rootNode.getReference("users");
            databaseReference = rootNode.getReference("vets");

            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    getRole(uid);
                }
            }, SPLASH_SCREEN);
        }

    }

    public boolean isOnline() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo netInfo = cm.getActiveNetworkInfo();
        return netInfo != null && netInfo.isConnectedOrConnecting();
    }

    public void showOfflineNotification() {
        new AlertDialog.Builder(this)
                .setTitle("No Internet Connection")
                .setMessage("You seem to be offline :(  Connect to the internet to continue using the application.")
                .setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        // Continue with the action
                    }
                })
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

    private void getRole(String uid) {
        DatabaseReference usersRef = reference.child(uid);
        DatabaseReference vetsRef = databaseReference.child(uid);

        usersRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    // The UID exists in the "users" section, so it's a regular user
                    String birthdayFromDB = dataSnapshot.child("dateofbirth").getValue(String.class);
                    String firstnameFromDB = dataSnapshot.child("firstname").getValue(String.class);
                    String lastnameFromDB = dataSnapshot.child("lastname").getValue(String.class);
                    String phonenoFromDB = dataSnapshot.child("phoneno").getValue(String.class);
                    String emailFromDB = dataSnapshot.child("emailcreate").getValue(String.class);
                    String usernameFromDB = dataSnapshot.child("username").getValue(String.class);
                    String useridFromDB = dataSnapshot.child("userid").getValue(String.class);

                    Intent intent = new Intent(MainActivity.this, Home_page.class); // Replace with your user activity
                    intent.putExtra("username", usernameFromDB);
                    intent.putExtra("emailcreate", emailFromDB);
                    intent.putExtra("firstname", firstnameFromDB);
                    intent.putExtra("lastname", lastnameFromDB);
                    intent.putExtra("dateofbirth", birthdayFromDB);
                    intent.putExtra("phoneno", phonenoFromDB);
                    intent.putExtra("userid", useridFromDB);
                    startActivity(intent);
                    finish();
                } else {
                    // The UID doesn't exist in the "users" section, check in the "vets" section
                    vetsRef.addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(DataSnapshot dataSnapshot) {
                            if (dataSnapshot.exists()) {
                                // The UID exists in the "vets" section, so it's a vet
                                String birthdayFromDB = dataSnapshot.child("dateofbirth").getValue(String.class);
                                String firstnameFromDB = dataSnapshot.child("firstname").getValue(String.class);
                                String lastnameFromDB = dataSnapshot.child("lastname").getValue(String.class);
                                String phonenoFromDB = dataSnapshot.child("phoneno").getValue(String.class);
                                String emailFromDB = dataSnapshot.child("emailcreate").getValue(String.class);
                                String kvbFromDB = dataSnapshot.child("kvbno").getValue(String.class);
                                String usernameFromDB = dataSnapshot.child("username").getValue(String.class);
                                String vetidFromDB = dataSnapshot.child("vetid").getValue(String.class);

                                Intent intent = new Intent(MainActivity.this, Homepage_vet.class); // Replace with your vet activity
                                intent.putExtra("username", usernameFromDB);
                                intent.putExtra("emailcreate", emailFromDB);
                                intent.putExtra("firstname", firstnameFromDB);
                                intent.putExtra("lastname", lastnameFromDB);
                                intent.putExtra("kvbno", kvbFromDB);
                                intent.putExtra("dateofbirth", birthdayFromDB);
                                intent.putExtra("phoneno", phonenoFromDB);
                                intent.putExtra("vetid", vetidFromDB);
                                startActivity(intent);
                                finish();
                            } else {
                                // The UID doesn't exist in either section, navigate to the roles activity
                                Intent intent = new Intent(MainActivity.this, Roles.class);
                                startActivity(intent);
                                finish();
                            }
                        }

                        @Override
                        public void onCancelled(DatabaseError databaseError) {
                            // Handle database error
                        }
                    });
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                // Handle database error
            }
        });
    }

}