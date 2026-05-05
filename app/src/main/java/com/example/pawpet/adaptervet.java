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

import com.squareup.picasso.Picasso;

import java.util.ArrayList;

import de.hdodenhof.circleimageview.CircleImageView;

public class adaptervet  extends RecyclerView.Adapter<adaptervet.myViewHolder>{

    android.content.Context context;
    ArrayList<VetHelperclass> vetHelperclassArrayList;

   public void setFilteredList(ArrayList<VetHelperclass> filteredList){
        this.vetHelperclassArrayList = filteredList;
        notifyDataSetChanged();
    }

    public adaptervet(Context context, ArrayList<VetHelperclass> vetHelperclassArrayList) {
        this.context = context;
        this.vetHelperclassArrayList = vetHelperclassArrayList;

    }


    @NonNull
    @Override
    public adaptervet.myViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.vets_listview,parent,false);

        return new myViewHolder(v);    }

    @Override
    public void onBindViewHolder(@NonNull adaptervet.myViewHolder holder, int position) {

        VetHelperclass vets = vetHelperclassArrayList.get(position);
        holder.vetname.setText(vets.getFirstname());


        if (!TextUtils.isEmpty(vets.getProfilepicture())) {
            Picasso.get().load(vets.getProfilepicture()).into(holder.vet_pic);
        } else {
            Picasso.get().load(R.drawable.profile).into(holder.vet_pic);
        }


        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                // Create an Intent to open the pet_profile activity
                Intent intent = new Intent(v.getContext(), vet_clicked.class);

                // Pass the selected data to the vet_clicked activity
                intent.putExtra("username", vets.getUsername());
                intent.putExtra("firstname", vets.getFirstname());
                intent.putExtra("lastname", vets.getLastname());
                intent.putExtra("kvbno", vets.getKvbno());
                intent.putExtra("emailcreate", vets.getEmailcreate());
                intent.putExtra("phoneno" , vets.getPhoneno());
                intent.putExtra("profilepicture" , vets.getProfilepicture());
                intent.putExtra("location" , vets.getLocation());
                intent.putExtra("motto" , vets.getMotto());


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
        CircleImageView vet_pic;



        public myViewHolder(@NonNull View itemView) {
            super(itemView);
            vetname = itemView.findViewById(R.id.vetnamelist);
            vet_pic= itemView.findViewById(R.id.vetpic);

        }
    }
}
