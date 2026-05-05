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

public class vetchatadapter  extends RecyclerView.Adapter<vetchatadapter.myViewHolder>{

    android.content.Context context;
    ArrayList<VetHelperclass> vetHelperclassArrayList;
    String theLastMsg;
    private boolean ischat;

    public void setFilteredList(ArrayList<VetHelperclass> filteredList){
        this.vetHelperclassArrayList = filteredList;
        notifyDataSetChanged();
    }

    public vetchatadapter(Context context, ArrayList<VetHelperclass> vetHelperclassArrayList, boolean ischat) {
        this.context = context;
        this.vetHelperclassArrayList = vetHelperclassArrayList;
        this.ischat = ischat;

    }


    @NonNull
    @Override
    public vetchatadapter.myViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.chat_listview,parent,false);

        return new myViewHolder(v);    }

    @Override
    public void onBindViewHolder(@NonNull vetchatadapter.myViewHolder holder, int position) {

        VetHelperclass vets = vetHelperclassArrayList.get(position);
        holder.vetname.setText(vets.getFirstname());

        // Set the last message for this chat
        lastmessage(vets.getVetid(), holder.lastmsg);


        if (ischat){
            lastmessage(vets.getVetid(), holder.lastmsg);
        }else {
            holder.lastmsg.setVisibility(View.GONE);
        }

      /**  if (ischat){
            if(vets.getStatus().equals("online")){
                holder.on.setVisibility(View.VISIBLE);
                holder.off.setVisibility(View.GONE);
            }else {
                holder.on.setVisibility(View.GONE);
                holder.off.setVisibility(View.VISIBLE);
            }
        }else {
            holder.on.setVisibility(View.GONE);
            holder.off.setVisibility(View.GONE);
        }**/



        if (!TextUtils.isEmpty(vets.getProfilepicture())) {
            Picasso.get().load(vets.getProfilepicture()).into(holder.vet_pic);
        } else {
            Picasso.get().load(R.drawable.profile).into(holder.vet_pic);
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                // Create an Intent to open the pet_profile activity
                Intent intent = new Intent(v.getContext(), Opened_chat.class);

                // Pass the selected data to the vet_clicked activity
                intent.putExtra("username", vets.getUsername());
                intent.putExtra("firstname", vets.getFirstname());
                intent.putExtra("lastname", vets.getLastname());
                intent.putExtra("kvbno", vets.getKvbno());
                intent.putExtra("emailcreate", vets.getEmailcreate());
                intent.putExtra("phoneno" , vets.getPhoneno());
                intent.putExtra("profilepicture" , vets.getProfilepicture());
                intent.putExtra("location" , vets.getLocation());
                intent.putExtra("vetid" , vets.getVetid());


                // Start the pet_profile activity
                v.getContext().startActivity(intent);
            }

        });


    }

    @Override
    public int getItemCount() {
        return vetHelperclassArrayList.size();
    }

    public static class myViewHolder extends RecyclerView.ViewHolder{

        TextView vetname;
        TextView lastmsg;
        CircleImageView vet_pic;
        ImageView on;
        ImageView off;



        public myViewHolder(@NonNull View itemView) {
            super(itemView);
            vetname = itemView.findViewById(R.id.chatname);
            vet_pic= itemView.findViewById(R.id.picture);
            lastmsg= itemView.findViewById(R.id.recentmsg);
            on= itemView.findViewById(R.id.img_on);
            off= itemView.findViewById(R.id.img_off);

        }
    }

    //check for last message
    private void lastmessage(String vetuid, TextView lastmsg){

        theLastMsg = "default";
        FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
        DatabaseReference reference = FirebaseDatabase.getInstance().getReference("chats");

        reference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot dataSnapshot :snapshot.getChildren()){
                    ChatroomModel chatroomModel = dataSnapshot.getValue(ChatroomModel.class);
                    if (chatroomModel.getReceiver().equals(firebaseUser.getUid()) && chatroomModel.getSender().equals(vetuid) ||
                    chatroomModel.getReceiver().equals(vetuid) && chatroomModel.getSender().equals(firebaseUser.getUid())){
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
