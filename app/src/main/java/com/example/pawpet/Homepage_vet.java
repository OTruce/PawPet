package com.example.pawpet;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.RecyclerView;
import android.Manifest;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;

import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.messaging.FirebaseMessaging;
import com.squareup.picasso.Picasso;

import java.io.IOException;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;

public class Homepage_vet extends AppCompatActivity {

    private TextView greetingTextView;

    TextView setlocation, country;
    Button locationbutton;
    FusedLocationProviderClient fusedLocationProviderClient;
    private final static int REQUEST_CODE = 100;
    String city, count;

    DrawerLayout drawerLayout;
    NavigationView navigationView;

    CircleImageView profilepic;

    BottomNavigationView navbtm;
    Toolbar toolbar;
    RecyclerView recyclerView;

    TextView username, quote;
    String nameofuser, locationofuser, quoteofuser;

    String userID;
    FirebaseAuth auth;
    FirebaseUser user;

    DatabaseReference database;

    private Networkbroadcastreceiver networkbroadcastreceiver;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_homepage_vet);

        // Check initial connectivity status and show offline notification if needed
        if (!isOnline()) {
            showOfflineNotification();
        }

        // Register the broadcast receiver for connectivity changes
        networkbroadcastreceiver = new Networkbroadcastreceiver();
        IntentFilter filter = new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION);
        registerReceiver(networkbroadcastreceiver, filter);


        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        ((Window) window).setStatusBarColor(ContextCompat.getColor(this, R.color.teal));
        ((Window) window).setNavigationBarColor(ContextCompat.getColor(this, R.color.teal));


        quote = findViewById(R.id.vetquote);
        setlocation = findViewById(R.id.location_vet);
        country = findViewById(R.id.location_vetcountry);
        locationbutton = findViewById(R.id.locationbtn);
        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this);


        auth = FirebaseAuth.getInstance();
        user = auth.getCurrentUser();







        //Notifications
        FirebaseMessaging.getInstance().subscribeToTopic("Daily_Tips")
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        String msg = "Done";
                        if (!task.isSuccessful()) {
                            msg = "Failed";
                        }

                    }
                });


        // Find the BottomNavigationView by its ID
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomnavview);

        // Set the background color to transparent
        bottomNavigationView.setBackgroundColor(getResources().getColor(android.R.color.transparent));

        // Remove elevation (shadow)
        bottomNavigationView.setElevation(0);

        bottomNavigationView.getMenu().getItem(3).setChecked(true);




        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        toolbar = findViewById(R.id.toolbar);

        username = findViewById(R.id.usernamelogged);
        shownameofuser();


        userID = auth.getCurrentUser().getUid();
        database = FirebaseDatabase.getInstance().getReference("vets").child(userID);



        profilepic = findViewById(R.id.userpic);

        // Load the user's profile picture using Picasso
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




        //Bottom Navigation Intents
        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.chatbtm) {
                Intent intent = new Intent(Homepage_vet.this, chatvetmain.class);
                startActivity(intent);
                return true;
            } else if (itemId == R.id.profilevet) {
                getuserData();
                return true;
            } else {
                return false;
            }
        });









        setSupportActionBar(toolbar);


        navigationView.bringToFront();
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();




        greetingTextView = findViewById(R.id.greeting);

        String greeting = getGreeting();
        greetingTextView.setText(greeting);


        navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                // Handle item selection here
                int itemId = item.getItemId();
                if (itemId == R.id.prof) {
                    getuserData();
                } else if (itemId == R.id.chat) {
                    Intent intent = new Intent(Homepage_vet.this, chatvetmain.class);
                    startActivity(intent);
                } else if (itemId == R.id.settings) {
                    Intent intent = new Intent(Homepage_vet.this, Settings.class);
                    startActivity(intent);
                } else if (itemId == R.id.games) {
                    Intent intent = new Intent(Homepage_vet.this, AddPlayers.class);
                    startActivity(intent);
                } else if (itemId == R.id.logout) {
                    signout();
                } else if (itemId == R.id.delete) {
                    deleteAccountbox();
                }
                return true;
            }
        });




        profilepic.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(),
                        Vetprofilepic.class);
                String username = getIntent().getStringExtra("username");
                intent.putExtra("username", username);
                startActivity(intent);
            }
        });


        locationbutton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {getLastLocation();}
        });

    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Unregister the broadcast receiver when the activity is destroyed
        unregisterReceiver(networkbroadcastreceiver);
    }

    public boolean isOnline() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo netInfo = cm.getActiveNetworkInfo();
        return netInfo != null && netInfo.isConnectedOrConnecting();
    }

    public void showOfflineNotification() {
        new AlertDialog.Builder(this)
                .setTitle("No Internet Connection")
                .setMessage("You seem to be offline:( " +
                        "Connect to the internet to continue using the application.")
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    // Continue with the action
                })
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

    private void deleteAccountbox() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.deleteaccdialogbox, null);

        // Set the custom dialog view
        builder.setView(dialogView);

        // Find "Yes" and "No" buttons in the custom dialog layout
        Button yesButton = dialogView.findViewById(R.id.yes_btn);
        Button noButton = dialogView.findViewById(R.id.no_btn);

        // Create the AlertDialog
        AlertDialog dialog = builder.create();

        // Set an OnClickListener for the "Yes" button
        yesButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                deleteAccount();
            }
        });

        // Set an OnClickListener for the "No" button
        noButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Dismiss the dialog
                dialog.dismiss();
            }
        });

        // Show the dialog
        dialog.show();
    }

    private void deleteAccount() {
        // Get the currently signed-in user
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user != null) {
            // Delete the user's data in Firebase (adjust the paths according to your database structure)
            String userID = user.getUid();
            DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("vets").child(userID);
            userRef.removeValue(); // Delete the user's data from the "users" node

            // Delete the user's account
            user.delete()
                    .addOnCompleteListener(new OnCompleteListener<Void>() {
                        @Override
                        public void onComplete(@NonNull Task<Void> task) {
                            if (task.isSuccessful()) {
                                // Account deleted successfully
                                // Perform the log-out action here
                                Intent show = new Intent(getApplicationContext(),
                                        Roles.class);
                                Toast.makeText(Homepage_vet.this, "Account deleted successfully", Toast.LENGTH_SHORT).show();
                                startActivity(show);
                                finish();
                            } else {
                                // Failed to delete the account
                                Toast.makeText(Homepage_vet.this, "Failed to delete account", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
        }
    }

    private void getLastLocation() {
        if (ContextCompat.checkSelfPermission(this,Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED){

            fusedLocationProviderClient.getLastLocation()
                    .addOnSuccessListener(new OnSuccessListener<Location>() {
                        @Override
                        public void onSuccess(Location location) {
                            if(location != null){
                                Geocoder geocoder = new Geocoder(Homepage_vet.this, Locale.getDefault());
                                List<Address> addresses = null;
                                try {
                                    addresses = geocoder.getFromLocation(location.getLatitude(), location.getLongitude(), 1);

                                    String city = addresses.get(0).getLocality();
                                    String count = addresses.get(0).getCountryName();

                                    setlocation.setText(city + ",");
                                    country.setText(count);

                                    String locatevet = city + ", " + count;

                                    /**setlocation.setText(addresses.get(0).getLocality() + ",");
                                    country.setText(addresses.get(0).getCountryName());

                                    double latitude = addresses.get(0).getLatitude();
                                    double longitude = addresses.get(0).getLongitude();**/

                                    
                                    //Save location to database
                                    savelocation(locatevet);
                                    
                                } catch (IOException e) {
                                    throw new RuntimeException(e);
                                }

                            }
                        }
                    });
        } else{

            askPermission();

        }
    }


    private void savelocation(String locatevet) {
        // Create a string to store the location data
        String locationData = locatevet;

        // Update the vet's location in the database
        database.child("location").setValue(locationData)
        .addOnSuccessListener(new OnSuccessListener<Void>() {
            @Override
            public void onSuccess(Void aVoid) {
                // Success: Show a success toast message
                Toast.makeText(getApplicationContext(), "Location saved successfully", Toast.LENGTH_SHORT).show();
            }
        })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        // Failure: Show a failure toast message
                        Toast.makeText(getApplicationContext(), "Location save failed", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void askPermission() {
        ActivityCompat.requestPermissions(Homepage_vet.this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION},REQUEST_CODE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {

        if(requestCode == REQUEST_CODE){

            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED){

                getLastLocation();
            } else {

                Toast.makeText(Homepage_vet.this, "Please Provide the required permission",Toast.LENGTH_SHORT).show();


            }
        }

        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }

    // Show firstname of the user after "Hi"
    private void shownameofuser() {
        Intent intent =  getIntent();

        nameofuser = intent.getStringExtra("firstname");
        quoteofuser = intent.getStringExtra("motto");

        username.setText(nameofuser + ",");
        quote.setText(quoteofuser);

    }


    private String getGreeting() {
        Calendar calendar = Calendar.getInstance();
        int timeOfDay = calendar.get(Calendar.HOUR_OF_DAY);

        if (timeOfDay >= 0 && timeOfDay < 12) {
            return "Good Morning";
        } else if (timeOfDay >= 12 && timeOfDay < 17) {
            return "Good Afternoon";
        } else {
            return "Good Evening";
        }
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }


    }


 /**   @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem menuItem) {

        int itemId = menuItem.getItemId();
        if (itemId == R.id.prof) {
            getuserData();

        } else if (itemId == R.id.vets) {
            Intent intent = new Intent(Homepage_vet.this, Vet_services.class);
            startActivity(intent);
        } else if (itemId == R.id.chat) {
            Intent intent = new Intent(Homepage_vet.this, Chats.class);
            startActivity(intent);
        } else if (itemId == R.id.settings) {
            Intent intent = new Intent(Homepage_vet.this, Settings.class);
            startActivity(intent);
        } else if (itemId == R.id.games) {
            Intent intent = new Intent(Homepage_vet.this, AddPlayers.class);
            startActivity(intent);
        } else if (itemId == R.id.logout) {
            signout();
        }
        return true;
    } **/

    private void signout() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.custom_dialog_bx, null);

        // Set the custom dialog view
        builder.setView(dialogView);

        // Find "Yes" and "No" buttons in the custom dialog layout
        Button yesButton = dialogView.findViewById(R.id.yes_btn);
        Button noButton = dialogView.findViewById(R.id.no_btn);

        // Create the AlertDialog
        AlertDialog dialog = builder.create();

        // Set an OnClickListener for the "Yes" button
        yesButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Perform the log-out action here
                Intent show = new Intent(getApplicationContext(),
                        Roles.class);
                startActivity(show);
                finish();

            }
        });

        // Set an OnClickListener for the "No" button
        noButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Dismiss the dialog
                dialog.dismiss();
            }
        });

        // Show the dialog
        dialog.show();
    }

    private void getuserData() {
        String userEnteredEmail = getIntent().getStringExtra("emailcreate");

        DatabaseReference reference = FirebaseDatabase.getInstance().getReference("vets");
        Query checkUser = reference.orderByChild("emailcreate").equalTo(userEnteredEmail);

        checkUser.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                        String birthdayFromDB = dataSnapshot.child("dateofbirth").getValue(String.class);
                        String firstnameFromDB = dataSnapshot.child("firstname").getValue(String.class);
                        String lastnameFromDB = dataSnapshot.child("lastname").getValue(String.class);
                        String phonenoFromDB = dataSnapshot.child("phoneno").getValue(String.class);
                        String emailFromDB = dataSnapshot.child("emailcreate").getValue(String.class);
                        String kvbFromDB = dataSnapshot.child("kvbno").getValue(String.class);
                        String usernameFromDB = dataSnapshot.child("username").getValue(String.class);
                        String mottoFromDB = dataSnapshot.child("motto").getValue(String.class);

                        Intent intent = new Intent(getApplicationContext(), Vetprofile.class);
                        intent.putExtra("username", usernameFromDB);
                        intent.putExtra("emailcreate", emailFromDB);
                        intent.putExtra("firstname", firstnameFromDB);
                        intent.putExtra("lastname", lastnameFromDB);
                        intent.putExtra("kvbno", kvbFromDB);
                        intent.putExtra("dateofbirth", birthdayFromDB);
                        intent.putExtra("phoneno", phonenoFromDB);
                        intent.putExtra("motto", mottoFromDB);
                        intent.putExtra("emailcreate", userEnteredEmail);
                        startActivity(intent);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
    }
}