package com.example.pawpet;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.database.DatabaseError;


public class work_schedule_class extends Worker {

    public work_schedule_class(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {

        // Get a reference to the Firebase database
        DatabaseReference database = FirebaseDatabase.getInstance().getReference();

        // Get all users from the database
        database.child("users").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot userSnapshot : snapshot.getChildren()) {
                    // Iterate over each user's pets
                    DatabaseReference petsRef = userSnapshot.child("Pets").getRef();
                    petsRef.addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot petsSnapshot) {
                            for (DataSnapshot petSnapshot : petsSnapshot.getChildren()) {
                                // Get the current age in weeks
                                Long ageInWeeks = petSnapshot.child("ageofpet").getValue(Long.class);

                                if (ageInWeeks != null) {
                                    // Increment the age in weeks by 1
                                    ageInWeeks += 1;

                                    // Update age in weeks for each pet
                                    petSnapshot.getRef().child("ageofpet").setValue(ageInWeeks);
                                }
                            }
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {
                            // Handle possible errors.
                        }
                    });
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle possible errors.
            }
        });

        return Result.success();
    }
}
