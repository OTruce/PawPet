package com.example.pawpet;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class Createacc_Vet extends AppCompatActivity {
    Button regbtn;


    TextInputLayout usernamecr,email, pass, firstname, lastname, dob, phone, vetno, motto;

    FirebaseDatabase rootNode;
    DatabaseReference reference;
    FirebaseAuth mAuth;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_createacc_vet);

        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        ((Window) window).setStatusBarColor(ContextCompat.getColor(this, R.color.teal));

        mAuth = FirebaseAuth.getInstance();
        usernamecr = findViewById(R.id.username_create);
        pass = findViewById(R.id.password_create);
        email = findViewById(R.id.email_create);
        firstname = findViewById(R.id.firstname);
        lastname = findViewById(R.id.lastname);
        phone = findViewById(R.id.number);
        vetno = findViewById(R.id.kvb);
        motto = findViewById(R.id.quotevet);

        dob = findViewById(R.id.birthday);
        /**dob.getEditText().setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showDatePickerDialog();
            }
        }); **/

        dob.getEditText().setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    showDatePickerDialog(dob);
                }
            }
        });

        regbtn = findViewById(R.id.next);
        regbtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                rootNode = FirebaseDatabase.getInstance();
                reference = rootNode.getReference("vets");

                // Declare and show a progress dialog
                final ProgressDialog progressDialog = new ProgressDialog(Createacc_Vet.this, R.style.CustomProgressDialogStyle);
                progressDialog.setMessage("Creating your account – almost there!");
                progressDialog.show();

                if (!validateuname() | !validateemail() | !validatepass() | !validatefirstname() | !validatelastname() | !validatekvb() | !validatephone() | !validatedob())
                    return;

                final String userEmail = email.getEditText().getText().toString();
                final String username = usernamecr.getEditText().getText().toString();
                final String kvb = vetno.getEditText().getText().toString();


                reference.orderByChild("emailcreate").equalTo(userEmail).addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@androidx.annotation.NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            // If Email exists
                            email.setError("Email already exists");
                        } else {
                            reference.orderByChild("username").equalTo(username).addListenerForSingleValueEvent(new ValueEventListener() {
                                @Override
                                public void onDataChange(@NonNull DataSnapshot snapshot) {
                                    if (snapshot.exists()){
                                        usernamecr.setError("Username already exists");
                                    }else{
                                        reference.orderByChild("kvbno").equalTo(kvb).addListenerForSingleValueEvent(new ValueEventListener() {
                                            @Override
                                            public void onDataChange(@NonNull DataSnapshot snapshot) {
                                                if (snapshot.exists()){
                                                    vetno.setError("KVB number already exists");
                                                }else{
                                                    mAuth.createUserWithEmailAndPassword(
                                                                    String.valueOf(email.getEditText().getText()),
                                                                    String.valueOf(pass.getEditText().getText()))
                                                            .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                                                                @Override
                                                                public void onComplete(@android.support.annotation.NonNull Task<AuthResult> task) {
                                                                    if (task.isSuccessful()) {
                                                                        // Get the user's unique ID
                                                                        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
                                                                        if (user != null) {
                                                                            String userId = user.getUid();

                                                                            // Parse the date of birth string to a Date object
                                                                            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd");
                                                                            Date dateOfBirth = null;
                                                                            try {
                                                                                dateOfBirth = dateFormat.parse(dob.getEditText().getText().toString());
                                                                            } catch (ParseException e) {
                                                                                throw new RuntimeException(e);
                                                                            }

                                                                            // Format the Date object to your desired format
                                                                            String formattedDateOfBirth = dateFormat.format(dateOfBirth);

                                                                            //Save them as user
                                                                            String userRole = "Vet";

                                                                            // Create a reference to the "vets" node in the database
                                                                            DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("vets");

                                                                            // Create a VetHelperclass instance with user data
                                                                            VetHelperclass vet = new VetHelperclass(
                                                                                    usernamecr.getEditText().getText().toString(),
                                                                                    String.valueOf(email.getEditText().getText()),
                                                                                    firstname.getEditText().getText().toString(),
                                                                                    lastname.getEditText().getText().toString(),
                                                                                    vetno.getEditText().getText().toString(),
                                                                                    formattedDateOfBirth,  // Save the Date object
                                                                                    phone.getEditText().getText().toString(),
                                                                                    "",
                                                                                    "",
                                                                                    userId,
                                                                                    "",
                                                                                    userRole,
                                                                                    motto.getEditText().getText().toString()
                                                                            );

                                                                            // Use the user ID as the key to store user data under an "id" node
                                                                            userRef.child(userId).setValue(vet);

                                                                            if (isUserBirthdayToday(dob.getEditText().getText().toString())) {
                                                                                sendBirthdayNotification(firstname.getEditText().getText().toString());
                                                                            }

                                                                            Toast.makeText(Createacc_Vet.this, "Authentication passed.", Toast.LENGTH_SHORT).show();
                                                                        }
                                                                    } else {
                                                                        // If sign-in fails, display a message to the user.
                                                                        Toast.makeText(Createacc_Vet.this, "Authentication failed.", Toast.LENGTH_SHORT).show();
                                                                    }
                                                                }
                                                            });


                                                    Intent show = new Intent(getApplicationContext(), loginvet.class);
                                                    startActivity(show);
                                                    Toast.makeText(Createacc_Vet.this, "Account Created", Toast.LENGTH_SHORT).show();
                                                    finish();
                                                }
                                            }

                                            @Override
                                            public void onCancelled(@NonNull DatabaseError error) {

                                            }
                                        });
                                    }
                                }

                                @Override
                                public void onCancelled(@NonNull DatabaseError error) {

                                }
                            });

                            // Dismiss the progress dialog when needed
                            progressDialog.dismiss();
                        }

                    }

                    @Override
                    public void onCancelled(@androidx.annotation.NonNull DatabaseError error) {
                        Toast.makeText(Createacc_Vet.this, "Database error", Toast.LENGTH_SHORT).show();

                    }
                });

            }
        });

    }



    // Helper function to check if it's the user's birthday today
    private boolean isUserBirthdayToday(String dob) {
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd", Locale.US);
            Date birthDate = dateFormat.parse(dob);

            Calendar birthCalendar = Calendar.getInstance();
            birthCalendar.setTime(birthDate);

            // Get the current date
            Calendar currentCalendar = Calendar.getInstance();

            // Compare the month and day of birth with the current date
            return (birthCalendar.get(Calendar.MONTH) == currentCalendar.get(Calendar.MONTH)
                    && birthCalendar.get(Calendar.DAY_OF_MONTH) == currentCalendar.get(Calendar.DAY_OF_MONTH));
        } catch (Exception e) {
            e.printStackTrace();
            return false; // Handle exceptions or return false if there's an issue with date parsing
        }
    }

    // Helper function to send a birthday notification
    private void sendBirthdayNotification(String userFirstName) {
        String title = "Happy Birthday!";
        String notificationMessage = "🎉 Happy Birthday " + userFirstName + "! May your day be filled with love, laughter, and unforgettable moments! 🎂";

        Birthdaynotificationhelper.createNotificationChannel(getApplicationContext());
        Birthdaynotificationhelper.showNotification(getApplicationContext(), title, notificationMessage);
    }

    private boolean validatekvb() {
        String val = vetno.getEditText().getText().toString();
        String noWhiteSpace = "\\A\\w{4,20}\\z";
        if (val.isEmpty()) {
            vetno.setError("Field cannot be empty!");
            return false;
        } else if (!val.matches(noWhiteSpace)) {
            vetno.setError("White Spaces are not allowed");
            return false;
        } else {
            vetno.setError(null);
            return true;
        }
    }


    private void showDatePickerDialog(TextInputLayout dob) {
        DatePickerDialog datePickerDialog = new DatePickerDialog(this, new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                String formattedDate = String.format(Locale.US, "%d/%02d/%02d", year, monthOfYear + 1, dayOfMonth);
                Createacc_Vet.this.dob.getEditText().setText(formattedDate);
            }
        }, 1990, 0, 1); // Set initial date values as needed
        datePickerDialog.show();
    }



    //Validation
    private Boolean validateuname() {
        final String val = usernamecr.getEditText().getText().toString();
        String noWhiteSpace = "\\A\\w{4,20}\\z";
        if (val.isEmpty()) {
            usernamecr.setError("Field cannot be empty!");
            return false;
        } else if (!val.matches(noWhiteSpace)) {
            usernamecr.setError("White Spaces are not allowed");
            return false;
        } else {
            return true;
        }
    }



    private Boolean validateemail() {
        String val = email.getEditText().getText().toString();
        String emailPattern = "[a-zA-Z0-9._-]+@[a-z]+\\.+[a-z]+";

        if (val.isEmpty()) {
            email.setError("Email field cannot be empty.");
            return false;
        }

        if (!val.matches(emailPattern)) {
            email.setError("Invalid email format.");
            return false;
        }

        email.setError(null);
        return true;
    }


    private Boolean validatepass() {
        String val = pass.getEditText().getText().toString();

        if (val.isEmpty()) {
            pass.setError("Field cannot be empty!");
            return false;
        }

        if (val.length() < 6) {
            pass.setError("Password should be at least 6 characters");
            return false;
        }

        if (!val.matches(".*\\d.*")) {
            pass.setError("Password requires at least one digit");
            return false;
        }

        if (!val.matches(".*[a-z].*")) {
            pass.setError("Password should have at least one lowercase letter");
            return false;
        }

        if (!val.matches(".*[A-Z].*")) {
            pass.setError("Password should have at least one uppercase letter");
            return false;
        }

        if (!val.matches(".*[a-zA-Z].*")) {
            pass.setError("Password should have at least one letter");
            return false;
        }

        if (val.contains(" ")) {
            pass.setError("Password should have no white spaces");
            return false;
        }

        if (val.length() > 12) {
            pass.setError("Password is too long");
            return false;
        }

        // All validations passed.
        pass.setError(null);
        return true;
    }



    private Boolean validatefirstname() {
        String val = firstname.getEditText().getText().toString();
        if(val.isEmpty()){
            firstname.setError("Field cannot be empty!");
            return false;
        }else{
            firstname.setError(null);
            return true;
        }
    }

    private Boolean validatelastname() {
        String val = lastname.getEditText().getText().toString();
        if(val.isEmpty()){
            lastname.setError("Field cannot be empty!");
            return false;
        }else{
            lastname.setError(null);
            return true;
        }
    }

    private Boolean validatedob() {
        String val = dob.getEditText().getText().toString();
        if (val.isEmpty()) {
            dob.setError("Field cannot be empty!");
            return false;
        } else {
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd", Locale.US);
            dateFormat.setLenient(false); // Disable leniency to enforce strict date format

            try {
                dateFormat.parse(val);
                dob.setError(null); // Clear any previous error
                return true;
            } catch (ParseException e) {
                // Invalid date format
                dob.setError("Invalid date format (yyyy/MM/dd)");
                return false;
            }
        }
    }



    private Boolean validatephone() {
        String val = phone.getEditText().getText().toString();
        if(val.isEmpty()){
            phone.setError("Field cannot be empty!");
            return false;
        }else if(val.length()!=10){
            phone.setError("Invalid Phone Number. Use 07 or 01");
            return false;
        } else if (!val.matches("^[0-9]+$")) {
            phone.setError("Invalid Phone Number Format.");
            return false;
        } else{
            phone.setError(null);
            return true;
        }
    }
}