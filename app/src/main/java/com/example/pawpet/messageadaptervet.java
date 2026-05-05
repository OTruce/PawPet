package com.example.pawpet;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.List;

public class messageadaptervet extends RecyclerView.Adapter<messageadaptervet.myViewHolder>{

    public static final int MSG_TYPE_LEFT = 0;
    public static final int MSG_TYPE_RIGHT = 1;
    android.content.Context context;
    List<ChatroomModel> mChat;

    FirebaseUser fuser;



    public messageadaptervet(Context context, List<ChatroomModel> mChat) {
        this.context = context;
        this.mChat = mChat;

    }


    @NonNull
    @Override
    public messageadaptervet.myViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == MSG_TYPE_RIGHT) {
            View v = LayoutInflater.from(context).inflate(R.layout.chatitemrightvet, parent, false);
            return new myViewHolder(v);
        } else {
            View v = LayoutInflater.from(context).inflate(R.layout.chatitemleftvet, parent, false);
            return new myViewHolder(v);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull messageadaptervet.myViewHolder holder, int position) {

        ChatroomModel chatroomModel = mChat.get(position);

        holder.show_message.setText(chatroomModel.getMessage());


    }

    @Override
    public int getItemCount() {
        return mChat.size();
    }

    public static class myViewHolder extends RecyclerView.ViewHolder{

        TextView show_message;



        public myViewHolder(@NonNull View itemView) {
            super(itemView);
            show_message = itemView.findViewById(R.id.show_message);

        }
    }

    @Override
    public int getItemViewType(int position) {
        fuser = FirebaseAuth.getInstance().getCurrentUser();
        if(mChat.get(position).getSender().equals(fuser.getUid())){
            return MSG_TYPE_RIGHT;
        }else {
            return MSG_TYPE_LEFT;
        }
    }
}
