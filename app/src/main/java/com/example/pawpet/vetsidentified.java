package com.example.pawpet;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class vetsidentified extends AppCompatActivity {
    RecyclerView recyclerView;
    SearchView searchView;
    ArrayList<VetHelperclass> vetHelperclassArrayList;
    adaptervet adaptervet;
    DatabaseReference database;
    String userID;
    FirebaseAuth auth;
    FirebaseUser user;

    TextView setlocation, country;
    Button locationbutton;
    FusedLocationProviderClient fusedLocationProviderClient;
    private final static int REQUEST_CODE = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vetsidentified);

        //Location
        setlocation = findViewById(R.id.petownercity);
        country = findViewById(R.id.petownercountry);
        locationbutton = findViewById(R.id.button);
        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this);

        //userID = auth.getCurrentUser().getUid();
        database = FirebaseDatabase.getInstance().getReference("vets");

        recyclerView = findViewById(R.id.recyclervets);
        recyclerView.setHasFixedSize(true);
        recyclerView.setBackgroundColor(Color.TRANSPARENT); // Set the background color to transparent
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        vetHelperclassArrayList = new ArrayList<>();

        adaptervet = new adaptervet(vetsidentified.this, vetHelperclassArrayList);
        recyclerView.setAdapter(adaptervet);

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbarvet);

        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });


        // Initialize the SearchView
        searchView = findViewById(R.id.searchvets);
        searchView.clearFocus();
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


       /** database.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                vetHelperclassArrayList.clear();

                for(DataSnapshot dataSnapshot : snapshot.getChildren()){

                    VetHelperclass vets = dataSnapshot.getValue(VetHelperclass.class);
                    vetHelperclassArrayList.add(vets);

                }
                adaptervet.notifyDataSetChanged(); // Notify the adapter that the dataset has changed
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });**/

        locationbutton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getLastLocation();

            }
        });
    }

    private void performSearch(String text) {
        ArrayList<VetHelperclass> filteredList = new ArrayList<>();

        for (VetHelperclass vets : vetHelperclassArrayList) {
            if (vets.getFirstname().toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(vets);
            }
        }

        if (filteredList.isEmpty()) {
            Toast.makeText(this, "No data found", Toast.LENGTH_SHORT).show();
        }else{
            adaptervet.setFilteredList(filteredList);
        }

    }

    private void getLastLocation() {
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED){

            fusedLocationProviderClient.getLastLocation()
                    .addOnSuccessListener(new OnSuccessListener<Location>() {
                        @Override
                        public void onSuccess(Location location) {
                            if(location != null){
                                Geocoder geocoder = new Geocoder(vetsidentified.this, Locale.getDefault());
                                List<Address> addresses = null;
                                try {
                                    addresses = geocoder.getFromLocation(location.getLatitude(), location.getLongitude(), 1);


                                    String city = addresses.get(0).getLocality();
                                    String count = addresses.get(0).getCountryName();

                                    setlocation.setText(city + ",");
                                    country.setText(count);

                                    String locate = city + ", " + count;

                                    obtainvets(locate);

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

    private void obtainvets(String locate) {
        // Clear the existing vet list
        vetHelperclassArrayList.clear();
        adaptervet.notifyDataSetChanged();

        // Query the database for vets that match the location
        Query locationQuery = database.orderByChild("location").equalTo(locate);
        locationQuery.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    VetHelperclass vet = dataSnapshot.getValue(VetHelperclass.class);
                    vetHelperclassArrayList.add(vet);
                }
                adaptervet.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle database error
            }
        });
    }

    private void askPermission() {
        ActivityCompat.requestPermissions(vetsidentified.this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION},REQUEST_CODE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {

        if(requestCode == REQUEST_CODE){

            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED){

                getLastLocation();
            } else {

                Toast.makeText(vetsidentified.this, "Please Provide the required permission",Toast.LENGTH_SHORT).show();


            }
        }

        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }

}