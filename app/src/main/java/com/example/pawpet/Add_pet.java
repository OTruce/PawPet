package com.example.pawpet;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.OnProgressListener;
import com.google.firebase.storage.UploadTask;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

import de.hdodenhof.circleimageview.CircleImageView;

public class Add_pet extends AppCompatActivity {

    Button newpet;

    CircleImageView pet;
    TextInputLayout name_create, age_new, type_new, breed_new, gender_new, note_create;
    Spinner typeSpinner, genderSpinner;
    FirebaseDatabase rootNode;
    DatabaseReference reference;
    String petname;
    Date dateOfBirth;
    String userID;
    FirebaseAuth auth;

    private Uri imagePath;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_pet);

        name_create = findViewById(R.id.pet_name_create);
        age_new = findViewById(R.id.age_create);
        //type_new = findViewById(R.id.type_create);
        breed_new = findViewById(R.id.breed_create);
        //gender_new = findViewById(R.id.gender_create);
        note_create = findViewById(R.id.sidenote);
        pet = findViewById(R.id.imageViewpetpic);
        auth = FirebaseAuth.getInstance(); // Initialize FirebaseAuth

        // Find the Spinner view by its ID
        typeSpinner = findViewById(R.id.species);
        genderSpinner = findViewById(R.id.gender);

        // Create an ArrayAdapter using the pet_types string array
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this, R.array.pet_types, android.R.layout.simple_spinner_item);
        ArrayAdapter<CharSequence> genderadapter = ArrayAdapter.createFromResource(this, R.array.Gender_options, android.R.layout.simple_spinner_item);

        // Specify the layout to use when the list of choices appears
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        genderadapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        // Apply the adapter to the Spinner
        typeSpinner.setAdapter(adapter);
        genderSpinner.setAdapter(genderadapter);

        pet.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent photoIntent = new Intent(Intent.ACTION_PICK);
                photoIntent.setType("image/*");
                startActivityForResult(photoIntent, 1);
            }
        });

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbarnewpet);

        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        //TextInputEditText agebirth = findViewById(R.id.petbirthday);
        age_new.getEditText().setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    showDatePickerDialog(age_new);
                }
            }
        });



        newpet = findViewById(R.id.newpetaddbtn);
        newpet.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (imagePath == null) {
                    // Pet picture is not added, display a toast message
                    Toast.makeText(Add_pet.this, "Please Add the Pet's Picture", Toast.LENGTH_SHORT).show();
                } else {
                    rootNode = FirebaseDatabase.getInstance();
                    userID = auth.getCurrentUser().getUid();
                    reference = rootNode.getReference("users").child(userID).child("Pets");

                    if (!validatename() || !validateage() || !validategender() || !validatetype()) {
                        return;
                    }


                                          SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd");
                      dateOfBirth = null;
                      try {
                          dateOfBirth = dateFormat.parse(age_new.getEditText().getText().toString());
                      } catch (ParseException e) {
                          throw new RuntimeException(e);
                     }

                      String formattedDateOfBirth = dateFormat.format(dateOfBirth);
                      petname = name_create.getEditText().getText().toString();
                      String type = typeSpinner.getSelectedItem().toString();
                      String breed = breed_new.getEditText().getText().toString();
                      String gender = genderSpinner.getSelectedItem().toString();
                      String sidenote = note_create.getEditText().getText().toString();
                      String petpicture = "";

                     // Calculate the age and update the "Ageofpet" node
                      updateAgeInDatabase(petname, dateOfBirth, formattedDateOfBirth, type, breed, gender, sidenote, petpicture);
                                     }
                                 }




        });

    }

    private void showDatePickerDialog(TextInputLayout age_new) {
        DatePickerDialog datePickerDialog = new DatePickerDialog(this, new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                String formattedDate = String.format(Locale.US, "%d/%02d/%02d", year, monthOfYear + 1, dayOfMonth);
                age_new.getEditText().setText(formattedDate);
            }
        }, 2010, 0, 1); // Set initial date values as needed
        datePickerDialog.show();
    }


    private void updateAgeInDatabase(String petname, Date dateOfBirth, String formattedDateOfBirth, String type, String breed, String gender, String sidenote, String petpicture) {
        // Calculate the age in weeks
        long currentTimeMillis = System.currentTimeMillis();
        long birthdayTimeMillis = dateOfBirth.getTime();
        long ageInMillis = currentTimeMillis - birthdayTimeMillis;
        int ageInWeeks = (int) (ageInMillis / (1000 * 60 * 60 * 24 * 7)); // Calculate weeks

        // Convert ageInWeeks to a string
        //String ageofpet = Integer.toString(ageInWeeks);

        // Pass the pet's name to the updateprofilepicture method
        uploadimage(petname, type, gender, formattedDateOfBirth,ageInWeeks);


        // Create a Pets object with all the details
        Pets pet = new Pets(petname, formattedDateOfBirth, type, breed, gender, sidenote, petpicture, ageInWeeks);

        // Update the pet information in the database
        reference.child(petname).setValue(pet);

        Toast.makeText(Add_pet.this, "Pet Added", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void uploadimage(String petname, String type, String gender, String formattedDateOfBirth,int ageInWeeks) {
        FirebaseStorage.getInstance().getReference("images/" + UUID.randomUUID().toString()).putFile(imagePath).addOnCompleteListener(new OnCompleteListener<UploadTask.TaskSnapshot>() {
            @Override
            public void onComplete(@NonNull Task<UploadTask.TaskSnapshot> task) {
                if (task.isSuccessful()) {
                    task.getResult().getStorage().getDownloadUrl().addOnCompleteListener(new OnCompleteListener<Uri>() {
                        @Override
                        public void onComplete(@NonNull Task<Uri> task) {
                            if (task.isSuccessful()) {
                                // Pass the pet's name and profile picture URL to updateprofilepicture
                                updateprofilepicture(task.getResult().toString(), petname, type, gender, formattedDateOfBirth, ageInWeeks);
                            }
                        }
                    });
                    Toast.makeText(Add_pet.this, "Image Uploaded", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(Add_pet.this, task.getException().getLocalizedMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }




    private void updateprofilepicture(String url, String petname, String type ,String gender, String formattedDateOfBirth, int ageInWeeks) {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        // Create a reference to the "Pets" node for the current user
        DatabaseReference petsRef = FirebaseDatabase.getInstance().getReference("users").child(userId).child("Pets");

        // Create a Pets object with pet information and the profile picture URL
        Pets pet = new Pets(petname, formattedDateOfBirth, type,
                breed_new.getEditText().getText().toString(), gender,
                note_create.getEditText().getText().toString(), url, ageInWeeks);

        // Save the pet information in the database under the pet's name
        petsRef.child(petname).setValue(pet);
    }



    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 1 && resultCode == RESULT_OK && data!= null){
            imagePath = data.getData();
            getImageInImageView();
        }
    }

    private void getImageInImageView() {
        Bitmap bitmap = null;
        try {
            bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imagePath);
        } catch (IOException e) {
            e.printStackTrace();
        }
        pet.setImageBitmap(bitmap);
    }



    private boolean validategender() {
        String selectedType = genderSpinner.getSelectedItem().toString();

        if (selectedType.equals("Gender")) {
            // No species is selected (hint text), so display an error
            ((TextView) genderSpinner.getSelectedView()).setError("Select a gender");
            return false;
        } else {
            // A species is selected, clear any error
            ((TextView) genderSpinner.getSelectedView()).setError(null);
            return true;
        }
    }

    private boolean validatetype() {
        String selectedType = typeSpinner.getSelectedItem().toString();

        if (selectedType.equals("Species")) {
            // No species is selected (hint text), so display an error
            ((TextView) typeSpinner.getSelectedView()).setError("Select a species");
            return false;
        } else {
            // A species is selected, clear any error
            ((TextView) typeSpinner.getSelectedView()).setError(null);
            return true;
        }
    }

    private boolean validateage() {
        String val = age_new.getEditText().getText().toString();
        if (val.isEmpty()) {
            age_new.setError("Field cannot be empty!");
            return false;
        } else {
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd", Locale.US);
            dateFormat.setLenient(false); // Disable leniency to enforce strict date format

            try {
                dateFormat.parse(val);
                age_new.setError(null); // Clear any previous error
                return true;
            } catch (ParseException e) {
                // Invalid date format
                age_new.setError("Invalid date format (yyyy/MM/dd)");
                return false;
            }
        }
    }

    private boolean validatename() {
        String val = name_create.getEditText().getText().toString();
        if (val.isEmpty()) {
            name_create.setError("Field cannot be empty!");
            return false;
        }else {
            name_create.setError(null);
            return true;
        }
    }


}