package com.example.pawpet;

import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

import de.hdodenhof.circleimageview.CircleImageView;

public class petowneradapter  extends RecyclerView.Adapter<petowneradapter.myViewHolder>{

    android.content.Context context;
    ArrayList<UserHelperclass> userHelperclassArrayList;

    String theLastMsg;
    private final boolean ischat;



    /** public void setFilteredList(ArrayList<VetHelperclass> filteredList){
        this.userHelperclassArrayList = filteredList;
        notifyDataSetChanged();
    }**/

    public petowneradapter(Context context, ArrayList<UserHelperclass> userHelperclassArrayList, boolean ischat) {
        this.context = context;
        this.userHelperclassArrayList = userHelperclassArrayList;
        this.ischat = ischat;

    }


    @NonNull
    @Override
    public petowneradapter.myViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.chat_listview,parent,false);

        return new myViewHolder(v);    }

    @Override
    public void onBindViewHolder(@NonNull petowneradapter.myViewHolder holder, int position) {

        UserHelperclass user = userHelperclassArrayList.get(position);
        holder.ownername.setText(user.getFirstname());

        // Set the last message for this chat
        lastmessage(user.getUserid(), holder.lastmsg);

        if (ischat){
            lastmessage(user.getUserid(), holder.lastmsg);
        }else {
            holder.lastmsg.setVisibility(View.GONE);
        }


        if (!TextUtils.isEmpty(user.getProfilepicture())) {
            Picasso.get().load(user.getProfilepicture()).into(holder.ownerpic);
        } else {
            Picasso.get().load(R.drawable.profile).into(holder.ownerpic);
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                // Create an Intent to open the pet_profile activity
                Intent intent = new Intent(v.getContext(), openchatVET.class);

                // Pass the selected data to the vet_clicked activity
                intent.putExtra("username", user.getUsername());
                intent.putExtra("firstname", user.getFirstname());
                intent.putExtra("lastname", user.getLastname());
                intent.putExtra("emailcreate", user.getEmailcreate());
                intent.putExtra("phoneno" , user.getPhoneno());
                intent.putExtra("profilepicture" , user.getProfilepicture());
                intent.putExtra("userid" , user.getUserid());



                // Start the pet_profile activity
                v.getContext().startActivity(intent);
            }

        });


    }

    @Override
    public int getItemCount() {
        return userHelperclassArrayList.size();
    }

    public static class myViewHolder extends RecyclerView.ViewHolder{

        TextView ownername;
        CircleImageView ownerpic;
        TextView lastmsg;




        public myViewHolder(@NonNull View itemView) {
            super(itemView);
            ownername = itemView.findViewById(R.id.chatname);
            ownerpic= itemView.findViewById(R.id.picture);
            lastmsg= itemView.findViewById(R.id.recentmsg);


        }
    }

    //check for last message
    private void lastmessage(String owneruid, TextView lastmsg){

        theLastMsg = "default";
        FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
        DatabaseReference reference = FirebaseDatabase.getInstance().getReference("chats");

        reference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot dataSnapshot :snapshot.getChildren()){
                    ChatroomModel chatroomModel = dataSnapshot.getValue(ChatroomModel.class);
                    if (chatroomModel.getReceiver().equals(firebaseUser.getUid()) && chatroomModel.getSender().equals(owneruid) ||
                            chatroomModel.getReceiver().equals(owneruid) && chatroomModel.getSender().equals(firebaseUser.getUid())){
                        theLastMsg= chatroomModel.getMessage();

                    }
                }

                switch (theLastMsg){
                    case "default":
                        lastmsg.setText("No Message");
                        break;

                    default:
                        lastmsg.setText(theLastMsg);
                        break;
                }
                theLastMsg = "default";
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }
}
