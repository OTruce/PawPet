package com.example.pawpet;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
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

public class CreateAcc extends AppCompatActivity {
    Button regbtn;


    TextInputLayout usernamecr,email, pass, firstname, lastname, dob, phone;

    FirebaseDatabase rootNode;
    DatabaseReference reference;
    FirebaseAuth mAuth;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_acc);

        mAuth = FirebaseAuth.getInstance();
        usernamecr = findViewById(R.id.username_create);
        pass = findViewById(R.id.password_create);
        email = findViewById(R.id.email_create);
        firstname = findViewById(R.id.firstname);
        lastname = findViewById(R.id.lastname);
        phone = findViewById(R.id.number);

        dob = findViewById(R.id.birthday);
       /** dob.getEditText().setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showDatePickerDialog(dob);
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
                reference = rootNode.getReference("users");

                // Declare and show a progress dialog
                final ProgressDialog progressDialog = new ProgressDialog(CreateAcc.this, R.style.CustomProgressDialogStyle);
                progressDialog.setMessage("Creating your account – almost there!");
                progressDialog.show();

                if (!validateuname() | !validatepass() | !validatefirstname() | !validatelastname() | !validatephone() | !validatedob() | !validateemail())
                    return;

                final String userEmail = email.getEditText().getText().toString();
                final String username = usernamecr.getEditText().getText().toString();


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
                                        // If Email doesn't exist, proceed with account creation
                                        mAuth.createUserWithEmailAndPassword(userEmail, pass.getEditText().getText().toString())
                                                .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                                                    @Override
                                                    public void onComplete(@android.support.annotation.NonNull Task<AuthResult> task) {
                                                        if (task.isSuccessful()) {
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

                                                            // Get the user's unique ID
                                                            String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

                                                            //Save them as user
                                                            String userRole = "PetOwner";

                                                            // Create a reference to the "user" node in the database
                                                            DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("users");

                                                            // Create a UserHelperclass instance with user data
                                                            UserHelperclass user = new UserHelperclass(
                                                                    username,
                                                                    userEmail,
                                                                    firstname.getEditText().getText().toString(),
                                                                    lastname.getEditText().getText().toString(),
                                                                    formattedDateOfBirth,  // Save the Date object
                                                                    phone.getEditText().getText().toString(),
                                                                    "",
                                                                    userId,
                                                                    userRole
                                                            );

                                                            // Use the user ID as the key to store user data
                                                            userRef.child(userId).setValue(user);

                                                           /** if (isUserBirthdayToday(dob.getEditText().getText().toString())) {
                                                                sendBirthdayNotification(firstname.getEditText().getText().toString());
                                                            }else {
                                                               // return false;
                                                            } **/

                                                            Toast.makeText(CreateAcc.this, "Authentication passed.", Toast.LENGTH_SHORT).show();

                                                            // After successfully creating the account, you can navigate to another activity
                                                            Intent show = new Intent(getApplicationContext(), Log_In_pg.class);
                                                            startActivity(show);
                                                            Toast.makeText(CreateAcc.this, "Account Created", Toast.LENGTH_SHORT).show();
                                                            finish();
                                                        } else {
                                                            // If sign-up fails, display a message to the user.
                                                            Toast.makeText(CreateAcc.this, "Authentication failed.", Toast.LENGTH_SHORT).show();
                                                        }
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
                        // Handle database error
                        Toast.makeText(CreateAcc.this, "Database error", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });



    }

    // Helper function to check if it's the user's birthday today
  /**  private boolean isUserBirthdayToday(String dob) {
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
**/


    private void showDatePickerDialog(TextInputLayout dob) {
        DatePickerDialog datePickerDialog = new DatePickerDialog(this, new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                String formattedDate = String.format(Locale.US, "%d/%02d/%02d", year, monthOfYear + 1, dayOfMonth);
                dob.getEditText().setText(formattedDate);
            }
        }, 2000, 0, 1); // Set initial date values as needed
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



    private boolean validateemail() {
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
            phone.setError("Invalid Phone Number. Use 07/01");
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