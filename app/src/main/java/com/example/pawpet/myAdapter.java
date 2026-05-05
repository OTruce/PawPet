package com.example.pawpet;

import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Filterable;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import android.widget.Filter;

import com.squareup.picasso.Picasso;

import de.hdodenhof.circleimageview.CircleImageView;

public class myAdapter extends RecyclerView.Adapter<myAdapter.myViewHolder> {

    android.content.Context context;
    ArrayList<Pets> petsArrayList;
    // ArrayList<Pets> filteredList;

    public void setFilteredList(ArrayList<Pets> filteredList){
        this.petsArrayList = filteredList;
        notifyDataSetChanged();
    }

    public myAdapter(Context context, ArrayList<Pets> petsArrayList) {
        this.context = context;
        this.petsArrayList = petsArrayList;

        // this.filteredList = new ArrayList<>(petsArrayList);
    }

    @NonNull
    @Override
    public myAdapter.myViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {


        View v = LayoutInflater.from(context).inflate(R.layout.item_new,parent,false);

        return new myViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull myAdapter.myViewHolder holder, int position) {

        Pets pets = petsArrayList.get(position);
        holder.pet_name.setText(pets.getPetname());

        // Load the pet's image using Picasso
        if (!TextUtils.isEmpty(pets.getPetpicture())) {
            Picasso.get().load(pets.getPetpicture()).into(holder.pet_pic);
        } else {
            Picasso.get().load(R.drawable.pet_icon).into(holder.pet_pic);
        }


        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                // Create an Intent to open the pet_profile activity
                Intent intent = new Intent(v.getContext(), pet_profile.class);

                // Pass the selected pet's name to the pet_profile activity
                intent.putExtra("petname", pets.getPetname());
                intent.putExtra("age", pets.getAge());
                intent.putExtra("type", pets.getType());
                intent.putExtra("breed", pets.getBreed());
                intent.putExtra("gender", pets.getGender());
                // Pass the selected pet's sidenotes to the pet_profile activity
                intent.putExtra("sidenote" , pets.getSidenote());
                intent.putExtra("petpicture" , pets.getPetpicture());
                intent.putExtra("ageofpet" , pets.getAgeofpet());


                // Start the pet_profile activity
                v.getContext().startActivity(intent);
            }

        });



    }

    @Override
    public int getItemCount() {
        return petsArrayList.size();
    }

    public static class myViewHolder extends RecyclerView.ViewHolder{

        TextView pet_name;
        CircleImageView pet_pic;



        public myViewHolder(@NonNull View itemView) {
            super(itemView);
            pet_pic = itemView.findViewById(R.id.pet_pic_recycler);
            pet_name= itemView.findViewById(R.id.pet_name_recycler);

        }
    }


}
