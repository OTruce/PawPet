package com.example.pawpet;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.viewpager.widget.ViewPager;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.SearchView;

import com.google.android.material.tabs.TabItem;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.messaging.FirebaseMessaging;

import java.util.HashMap;

public class Chats extends AppCompatActivity {
    TabLayout tabLayout;
    TabItem mchat, mcall;
    ViewPager viewPager;
    VetHelperclass vetHelperclass;
    PagerAdapter pagerAdapter;
    FirebaseUser fuser;
    String userID;
    FirebaseAuth auth;
    FirebaseUser user;
    DatabaseReference database;
    Toolbar mtoolbar;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chats);

        // Create the chat notification channel
        ChatNotificationHelper.createChatNotificationChannel(this);


        tabLayout = findViewById(R.id.include);
        mchat = findViewById(R.id.chatstab);
       // mcall = findViewById(R.id.callstab);
        mtoolbar = findViewById(R.id.toolbarchat);
        viewPager = findViewById(R.id.fragmentcontainer);


        setSupportActionBar(mtoolbar);

        auth = FirebaseAuth.getInstance();
        user = auth.getCurrentUser();

        userID = auth.getCurrentUser().getUid();
        database = FirebaseDatabase.getInstance().getReference("users").child(userID);

        pagerAdapter = new PagerAdapter(getSupportFragmentManager(), tabLayout.getTabCount());
        viewPager.setAdapter(pagerAdapter);

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbarchat);

        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });


        tabLayout.setOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                viewPager.setCurrentItem(tab.getPosition());

                if(tab.getPosition()==0 || tab.getPosition()==1){
                    pagerAdapter.notifyDataSetChanged();
                }

            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {

            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {

            }
        });

        viewPager.addOnPageChangeListener(new TabLayout.TabLayoutOnPageChangeListener(tabLayout));

    }





    /**private void status(String status){
        DatabaseReference reference = FirebaseDatabase.getInstance().getReference("vets").child(vetHelperclass.getVetid());

        HashMap<String, Object>hashMap = new HashMap<>();
        hashMap.put("status", status);

        reference.updateChildren(hashMap);

    }

    @Override
    protected void onResume(){
        super.onResume();
        status("online");
    }

    @Override
    protected void onPause(){
        super.onPause();
        status("offline");
    }**/


}