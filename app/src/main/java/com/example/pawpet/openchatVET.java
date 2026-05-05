package com.example.pawpet;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class openchatVET extends AppCompatActivity {

    TextView nameone, nametwo;
    CircleImageView imageView;
    String one, two, mailofowner;
    String petownerid;
    String chatroomId;
    EditText text;
    ImageButton send;
    RecyclerView recyclerView;
    DatabaseReference reference;
    String userID;
    FirebaseAuth auth;
    FirebaseUser user;

    messageadaptervet messageAdaptervet;
    List<ChatroomModel> mchat;


    DatabaseReference database;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_openchat_vet);

        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        ((Window) window).setStatusBarColor(ContextCompat.getColor(this, R.color.teal));
        ((Window) window).setNavigationBarColor(ContextCompat.getColor(this, R.color.teal));

        nameone = findViewById(R.id.namechat);
        nametwo = findViewById(R.id.namechattwo);
        imageView = findViewById(R.id.userpicchat);
        text = findViewById(R.id.message);
        send = findViewById(R.id.send);
        auth = FirebaseAuth.getInstance();
        user = auth.getCurrentUser();

        userID = auth.getCurrentUser().getUid();
        database = FirebaseDatabase.getInstance().getReference("vets").child(userID);


        recyclerView = findViewById(R.id.recycler);
        recyclerView.setHasFixedSize(true);
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(getApplicationContext());
        linearLayoutManager.setStackFromEnd(true);
        recyclerView.setLayoutManager(linearLayoutManager);



        getdata();



        reference = FirebaseDatabase.getInstance().getReference("users");
        Query vetQuery = reference.orderByChild("emailcreate").equalTo(mailofowner);

        vetQuery.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                // Check if dataSnapshot has data for the specific vet
                if (dataSnapshot.exists()) {
                    // Retrieve the vet's data
                    DataSnapshot vetSnapshot = dataSnapshot.getChildren().iterator().next(); // Assuming there is only one vet with the given email
                    petownerid = vetSnapshot.getKey(); // Get the vet's UID

                    // Now, use the vetUid to fetch the vet's profile picture or other data
                    DatabaseReference vetRef = reference.child(petownerid);
                    // Retrieve the profile picture URL from the database
                    vetRef.child("profilepicture").addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                            if (dataSnapshot.exists()) {
                                String profilePictureUrl = dataSnapshot.getValue(String.class);

                                if (profilePictureUrl != null && !profilePictureUrl.isEmpty()) {
                                    // Load the profile picture into the ImageView using Picasso
                                    Picasso.get().load(profilePictureUrl).into(imageView);
                                } else {
                                    // If profilePictureUrl is empty or null, load a default profile picture
                                    Picasso.get().load(R.drawable.profile).into(imageView);
                                }
                                readMessages(userID, petownerid);
                            }
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError databaseError) {
                            // Handle errors, if any
                        }
                    });
                } else {
                    // Handle the case where the vet with the specified email is not found

                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle errors, if any
            }
        });

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbarchatopened);

        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });


        send.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String msg = text.getText().toString();
                if (!msg.equals("")){
                    sendMessage(userID, petownerid, msg);
                }else {
                    Toast.makeText(openchatVET.this, "Empty", Toast.LENGTH_SHORT).show();
                }
                text.setText("");
            }
        });
        // getOnCreateChatRoomModel();
    }

    private void sendMessage(String sender, String receiver, String message){

        database = FirebaseDatabase.getInstance().getReference();

        HashMap<String, Object> hashMap = new HashMap<>();
        hashMap.put("sender", sender);
        hashMap.put("receiver", receiver);
        hashMap.put("message", message);

        database.child("chats").push().setValue(hashMap);

        final DatabaseReference chatref = FirebaseDatabase.getInstance().getReference("Chatlist")
                .child(userID)
                .child(petownerid);

        chatref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if(!snapshot.exists()){
                    chatref.child("id").setValue(petownerid);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });

    }

    private void readMessages(final String uid, final String vetid){
        mchat = new ArrayList<>();

        database = FirebaseDatabase.getInstance().getReference("chats");
        database.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                mchat.clear();
                for (DataSnapshot snapshot1 : snapshot.getChildren()){
                    ChatroomModel chatroomModel = snapshot1.getValue(ChatroomModel.class);
                    if(chatroomModel.getReceiver().equals(uid) && chatroomModel.getSender().equals(vetid) ||
                            chatroomModel.getReceiver().equals(vetid) && chatroomModel.getSender().equals(uid)){
                        mchat.add(chatroomModel);
                    }
                    messageAdaptervet = new messageadaptervet(openchatVET.this, mchat);
                    recyclerView.setAdapter(messageAdaptervet);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });

    }

    // void getOnCreateChatRoomModel() {
    // }

    private void getdata() {
        Intent intent =  getIntent();

        one = intent.getStringExtra("firstname");
        two = intent.getStringExtra("lastname");
        mailofowner = intent.getStringExtra("emailcreate");


        nameone.setText(one);
        nametwo.setText(two);

    }
}