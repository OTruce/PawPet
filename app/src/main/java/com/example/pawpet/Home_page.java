package com.example.pawpet;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.media.MediaCas;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodSession;
import android.widget.AbsoluteLayout;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;


import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.shape.CornerFamily;
import com.google.android.material.shape.MaterialShapeDrawable;
import com.google.android.material.shape.ShapeAppearanceModel;
import com.google.android.material.textfield.TextInputLayout;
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

import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.EventListener;
import java.util.EventListenerProxy;

import de.hdodenhof.circleimageview.CircleImageView;

public class Home_page extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private TextView greetingTextView;

    DrawerLayout drawerLayout;
    NavigationView navigationView;

    CircleImageView profilepic;

    BottomNavigationView navbtm;
    Toolbar toolbar;
    RecyclerView recyclerView;
    SearchView searchView;

    TextView username;
    String nameofuser;

    String userID;
    FirebaseAuth auth;
    FirebaseUser user;
   ArrayList<Pets> petsArrayList;
    myAdapter myAdapter;

    DatabaseReference database;

    private Networkbroadcastreceiver networkbroadcastreceiver;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home_page);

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
        ((Window) window).setStatusBarColor(ContextCompat.getColor(this, R.color.salmon));

        auth = FirebaseAuth.getInstance();
        user = auth.getCurrentUser();



        // Initialize the SearchView
        searchView = findViewById(R.id.searchhome);
        searchView.clearFocus();
        // Get the SearchAutoComplete component
        SearchView.SearchAutoComplete searchAutoComplete = searchView.findViewById(androidx.appcompat.R.id.search_src_text);
        // Create a Spannable to change the hint color
        Spannable hintSpannable = new SpannableString("Search Pet");
        hintSpannable.setSpan(new ForegroundColorSpan(Color.BLACK), 0, hintSpannable.length(), 0);
        // Set the Spannable as the hint
        searchAutoComplete.setHint(hintSpannable);
        // Set the text color to black
        searchAutoComplete.setTextColor(Color.BLACK);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                // Handle query submission if needed
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                // Handle search query text changes
                performSearch(newText); // Call your search function here
                return true;
            }
        });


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



        FloatingActionButton floatingActionButton = findViewById(R.id.addpetsbtm);


        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        toolbar = findViewById(R.id.toolbar);

        username = findViewById(R.id.usernamelogged);
        shownameofuser();


        userID = auth.getCurrentUser().getUid();
        database = FirebaseDatabase.getInstance().getReference("users").child(userID).child("Pets");

        recyclerView = findViewById(R.id.recycler_home);
        recyclerView.setHasFixedSize(true);
        recyclerView.setBackgroundColor(Color.TRANSPARENT); // Set the background color to transparent
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        petsArrayList = new ArrayList<>();

        myAdapter = new myAdapter(Home_page.this, petsArrayList);
        recyclerView.setAdapter(myAdapter);

        profilepic = findViewById(R.id.userpic);

        // Load the user's profile picture using Picasso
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




        //Bottom Navigation Intents
        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.chatbtm) {
                Intent intent = new Intent(Home_page.this, Chats.class);
                startActivity(intent);
                return true;
            } else if (itemId == R.id.vetbtm) {
                Intent intent = new Intent(Home_page.this, vetsidentified.class);
                startActivity(intent);
                return true;
            } else {
                return false;
            }
        });






        database.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                petsArrayList.clear();

                for(DataSnapshot dataSnapshot : snapshot.getChildren()){

                    Pets pets = dataSnapshot.getValue(Pets.class);
                    petsArrayList.add(pets);

                }
                myAdapter.notifyDataSetChanged(); // Notify the adapter that the dataset has changed
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });



        setSupportActionBar(toolbar);
        navigationView.bringToFront();
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
        navigationView.setNavigationItemSelectedListener(this);



        greetingTextView = findViewById(R.id.greeting);
        String greeting = getGreeting();
        greetingTextView.setText(greeting);





        floatingActionButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(),
                        Add_pet.class);
                startActivity(intent);
            }
        });

        profilepic.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent = new Intent(getApplicationContext(),
                        MainActivity2.class);

                String username = getIntent().getStringExtra("username");
                intent.putExtra("username", username);

                startActivity(intent);
            }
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

    private void performSearch(String text) {
        ArrayList<Pets> filteredList = new ArrayList<>();

            for (Pets pet : petsArrayList) {
                if (pet.getPetname().toLowerCase().contains(text.toLowerCase())) {
                    filteredList.add(pet);
                }
            }

            if (filteredList.isEmpty()) {
            }else{
                myAdapter.setFilteredList(filteredList);
            }

    }



    // Show firstname of the user after "Hi"
    private void shownameofuser() {
        Intent intent =  getIntent();

        nameofuser = intent.getStringExtra("firstname");

        username.setText(nameofuser + ",");

    }


    private String getGreeting() {
        Calendar calendar = Calendar.getInstance();
        int timeOfDay = calendar.get(Calendar.HOUR_OF_DAY);

        if (timeOfDay >= 0 && timeOfDay < 12) {
            return "Good Morning, ";
        } else if (timeOfDay >= 12 && timeOfDay < 17) {
            return "Good Afternoon, ";
        } else {
            return "Good Evening, ";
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


    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem menuItem) {

        int itemId = menuItem.getItemId();
        if (itemId == R.id.prof) {
            getuserData();

        } else if (itemId == R.id.vets) {
            Intent intent = new Intent(Home_page.this, vetsidentified.class);
            startActivity(intent);
        } else if (itemId == R.id.chat) {
            Intent intent = new Intent(Home_page.this, Chats.class);
            startActivity(intent);
        } else if (itemId == R.id.games) {
            Intent intent = new Intent(Home_page.this, AddPlayers.class);
            startActivity(intent);
        } else if (itemId == R.id.logout) {
            signout();
        } else if (itemId == R.id.delete) {
            deleteAccountbox();
        }
        return true;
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
            DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("users").child(userID);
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
                                Toast.makeText(Home_page.this, "Account deleted successfully", Toast.LENGTH_SHORT).show();
                                startActivity(show);
                                finish();
                            } else {
                                // Failed to delete the account
                                Toast.makeText(Home_page.this, "Failed to delete account", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
        }
    }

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

        DatabaseReference reference = FirebaseDatabase.getInstance().getReference("users");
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
                        String usernameFromDB = dataSnapshot.child("username").getValue(String.class);

                        Intent intent = new Intent(getApplicationContext(), Pet_owner_profile.class);
                        intent.putExtra("username", usernameFromDB);
                        intent.putExtra("emailcreate", emailFromDB);
                        intent.putExtra("firstname", firstnameFromDB);
                        intent.putExtra("lastname", lastnameFromDB);
                        intent.putExtra("dateofbirth", birthdayFromDB);
                        intent.putExtra("phoneno", phonenoFromDB);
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
