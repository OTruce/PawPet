package com.example.pawpet;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager.widget.ViewPager;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

import com.google.android.material.tabs.TabItem;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class chatvetmain extends AppCompatActivity {

    TabLayout tabLayout;
    TabItem mchat, mcall;
    ViewPager viewPager;
    VetPagerAdapter pagerAdapter;
    String userID;
    FirebaseAuth auth;
    FirebaseUser user;
    DatabaseReference database;
    Toolbar mtoolbar;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chatvetmain);

        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        ((Window) window).setStatusBarColor(ContextCompat.getColor(this, R.color.teal));

        tabLayout = findViewById(R.id.include);
        mchat = findViewById(R.id.chatstab);
        //mcall = findViewById(R.id.callstab);
        mtoolbar = findViewById(R.id.toolbarchat);
        viewPager = findViewById(R.id.fragmentcontainer);

        setSupportActionBar(mtoolbar);

        auth = FirebaseAuth.getInstance();
        user = auth.getCurrentUser();

        userID = auth.getCurrentUser().getUid();
        database = FirebaseDatabase.getInstance().getReference("vets").child(userID);

        pagerAdapter = new VetPagerAdapter(getSupportFragmentManager(), tabLayout.getTabCount());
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
}