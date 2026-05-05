package com.example.pawpet;

import androidx.appcompat.app.AppCompatActivity;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.Toast;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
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

public class Parvo extends AppCompatActivity {

    private static final int NOTIFICATION_ID = 1; // Define the notification ID

    private static final String CHANNEL_ID = "deworming_channel";

    Button add, save;
    FloatingActionButton plus;
    String nameofpet, userID;
    int age;
    EditText date, name, next, number;
    FirebaseDatabase rootNode;
    FirebaseAuth auth;
    Pets pets;
    private TableLayout medicationTable;
    private TableRow emptyRow; // Reference to the empty row template


    DatabaseReference reference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_parvo);

        // Initialize the cells
        date = findViewById(R.id.dateadmin);
        name = findViewById(R.id.medname);
        next = findViewById(R.id.nextdate);
        number = findViewById(R.id.kvb);
        //add = findViewById(R.id.addMedicationButton);
        save = findViewById(R.id.saveparvo); // Initialize the save button
        plus = findViewById(R.id.addmedsbtn);

        medicationTable = findViewById(R.id.parvotable);
        emptyRow = findViewById(R.id.emptyrow);


        getpetdata();

        auth = FirebaseAuth.getInstance(); // Initialize FirebaseAuth
        userID = auth.getCurrentUser().getUid();
        reference = FirebaseDatabase.getInstance().getReference("users").child(userID).child("Pets");

        // Initialize the "Add Medication" button
        plus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                addEmptyMedicationRow();
            }
        });

        // Load and display medications from Firebase
        displayMedications();

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar2);

        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });


        save.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Get user input
                String dateAdministered = date.getText().toString();
                String medicationName = name.getText().toString();
                String nextDueDate = next.getText().toString(); // Get the calculated "Next Due Date"
                String kvbno = number.getText().toString();

                if (dateAdministered.isEmpty() || medicationName.isEmpty() || nextDueDate.isEmpty()) {
                    Toast.makeText(Parvo.this, "Please fill out all fields", Toast.LENGTH_SHORT).show();
                } else {
                    // Update the Firebase reference to include the specific pet's name
                    reference = FirebaseDatabase.getInstance().getReference("users")
                            .child(userID) // Use the user's ID as the reference
                            .child("Pets")
                            .child(nameofpet) // Use the pet's name as the reference
                            .child("Medication")
                            .child("parvo")
                            .push(); // Generate a unique key for each deworming record

                    // Set the values directly in Firebase, including the "Next Due Date"
                    reference.child("dateAdministered").setValue(dateAdministered);
                    reference.child("medicationName").setValue(medicationName);
                    reference.child("nextDueDate").setValue(nextDueDate); // Save the "Next Due Date"
                    reference.child("KVBnumber").setValue(kvbno);

                    Toast.makeText(Parvo.this, "Changes Saved Successfully", Toast.LENGTH_SHORT).show();

                    // Schedule notifications after saving deworming information
                    scheduleNotifications(dateAdministered, nextDueDate);


                    finish();
                }
            }
        });
    }

    private void scheduleNotifications(String dateAdministered, String nextDueDate) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd", Locale.US);
        try {
            Date administeredDate = sdf.parse(dateAdministered);
            Date nextDate = sdf.parse(nextDueDate);

            // Calculate notification times
            scheduleNotification(this, "7 days before Parvo Vaccine", nextDate, -7);
            scheduleNotification(this, "3 days before Parvo Vaccine", nextDate, -3);
            scheduleNotification(this, "1 day before Parvo Vaccine", nextDate, -1);
        } catch (ParseException e) {
            e.printStackTrace();
        }
    }

    private void scheduleNotification(Context context, String title, Date nextDueDate, int daysBefore) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(nextDueDate);
        calendar.add(Calendar.DAY_OF_MONTH, daysBefore);

        long notificationTime = calendar.getTimeInMillis();

        Intent notificationIntent = new Intent(context, NotificationReceiver.class);
        notificationIntent.putExtra("title", title);
        notificationIntent.putExtra("nextDueDate", nextDueDate.toString());
        // Add the pet's name as an extra
        notificationIntent.putExtra("petname", nameofpet);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                NOTIFICATION_ID,
                notificationIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE  // Add FLAG_IMMUTABLE
        );

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        alarmManager.setExact(AlarmManager.RTC_WAKEUP, notificationTime, pendingIntent);
    }

    private void showDatePickerDialog(EditText date) {
        DatePickerDialog datePickerDialog = new DatePickerDialog(this, new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                String formattedDate = String.format(Locale.US, "%d/%02d/%02d", year, monthOfYear + 1, dayOfMonth);
                Parvo.this.date.setText(formattedDate);
            }
        }, 2024, 0, 1); // Set initial date values as needed
        datePickerDialog.show();
    }

    private void displayMedications() {
        reference = FirebaseDatabase.getInstance().getReference("users")
                .child(userID)
                .child("Pets")
                .child(nameofpet)
                .child("Medication")
                .child("parvo");

        reference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                // Clear existing table rows except for the header row
                int rowCount = medicationTable.getChildCount();
                medicationTable.removeViews(1, rowCount - 1);

                for (DataSnapshot medicationSnapshot : dataSnapshot.getChildren()) {
                    String dateAdministered = medicationSnapshot.child("dateAdministered").getValue(String.class);
                    String medicationName = medicationSnapshot.child("medicationName").getValue(String.class);
                    String nextdate = medicationSnapshot.child("nextDueDate").getValue(String.class);
                    String kvbnumber = medicationSnapshot.child("KVBnumber").getValue(String.class);

                    // Create a new table row
                    TableRow row = new TableRow(Parvo.this);

                    // Create TableRow.LayoutParams with margins
                    TableLayout.LayoutParams params = new TableLayout.LayoutParams(
                            TableLayout.LayoutParams.MATCH_PARENT,
                            TableLayout.LayoutParams.WRAP_CONTENT
                    );
                    params.setMargins(10, 10, 10, 10); // Set the margins (left, top, right, bottom) in pixels
                    row.setLayoutParams(params);

                    // Create EditText views for medication name and date administered
                    EditText dateAdministeredEditText = new EditText(Parvo.this);
                    dateAdministeredEditText.setText(dateAdministered);
                    dateAdministeredEditText.setTextColor(getResources().getColor(R.color.black)); // Change text color to match the header
                    dateAdministeredEditText.setTextSize(18); // Set text size to match the header
                    dateAdministeredEditText.setPadding(20,10,20,10);
                    dateAdministeredEditText.setGravity(Gravity.CENTER);
                    dateAdministeredEditText.setLayoutParams(new TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1f));


                    EditText medNameEditText = new EditText(Parvo.this);
                    medNameEditText.setText(medicationName);
                    medNameEditText.setTextColor(getResources().getColor(R.color.black)); // Change text color to match the header
                    medNameEditText.setTextSize(18);// Set text size to match the header
                    medNameEditText.setPadding(20,10,20,10);
                    medNameEditText.setGravity(Gravity.CENTER);
                    medNameEditText.setLayoutParams(new TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1f));


                    EditText nextdueEditText = new EditText(Parvo.this);
                    nextdueEditText.setText(nextdate);
                    nextdueEditText.setTextColor(getResources().getColor(R.color.black)); // Change text color to match the header
                    nextdueEditText.setTextSize(18);// Set text size to match the header
                    nextdueEditText.setPadding(20,10,20,10);
                    nextdueEditText.setGravity(Gravity.CENTER);
                    nextdueEditText.setLayoutParams(new TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1f));


                    EditText kvbEditText = new EditText(Parvo.this);
                    kvbEditText.setText(kvbnumber);
                    kvbEditText.setTextColor(getResources().getColor(R.color.black)); // Change text color to match the header
                    kvbEditText.setTextSize(18);// Set text size to match the header
                    kvbEditText.setPadding(20,10,20,10);
                    kvbEditText.setGravity(Gravity.CENTER);
                    kvbEditText.setLayoutParams(new TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1f));


                    // Disable EditTexts for display purposes
                    dateAdministeredEditText.setEnabled(false);
                    medNameEditText.setEnabled(false);
                    nextdueEditText.setEnabled(false);
                    kvbEditText.setEnabled(false);

                    // Add EditText views to the table row
                    row.addView(dateAdministeredEditText);
                    row.addView(medNameEditText);
                    row.addView(nextdueEditText);
                    row.addView(kvbEditText);

                    // Add the row to the table layout
                    medicationTable.addView(row, params);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(Parvo.this, "Failed to retrieve medications", Toast.LENGTH_SHORT).show();
            }
        });
    }






    private void addEmptyMedicationRow() {
        // Create a new table row
        TableRow newRow = new TableRow(Parvo.this);
        newRow.setLayoutParams(new TableRow.LayoutParams(
                TableRow.LayoutParams.MATCH_PARENT,
                TableRow.LayoutParams.WRAP_CONTENT
        ));

        // Create EditText views for medication input
        date = new EditText(Parvo.this);
        date.setLayoutParams(new TableRow.LayoutParams(
                0,
                TableRow.LayoutParams.WRAP_CONTENT,
                4
        )); // Set layout params for dateEditText
        date.setHint("Date Administered");
        date.setHintTextColor(getResources().getColor(R.color.black)); // Change hint color
        date.setTextColor(getResources().getColor(R.color.black)); // Change text color
        date.setInputType(InputType.TYPE_CLASS_DATETIME); // For date and time input

        // Add an OnClickListener to open the date picker dialog
        date.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    showDatePickerDialog(date); // Pass the EditText as an argument
                }
            }
        });

        name = new EditText(Parvo.this);
        name.setLayoutParams(new TableRow.LayoutParams(
                0,
                TableRow.LayoutParams.WRAP_CONTENT,
                4
        )); // Set layout params for medNameEditText
        name.setHint("Medication Name");
        name.setHintTextColor(getResources().getColor(R.color.black)); // Change hint color
        name.setTextColor(getResources().getColor(R.color.black)); // Change text color

        next = new EditText(Parvo.this);
        next.setLayoutParams(new TableRow.LayoutParams(
                0,
                TableRow.LayoutParams.WRAP_CONTENT,
                4
        )); // Set layout params for nextDateEditText
        next.setHint("Next Due Date");
        next.setHintTextColor(getResources().getColor(R.color.black)); // Change hint color
        next.setTextColor(getResources().getColor(R.color.black)); // Change text color
        next.setInputType(InputType.TYPE_CLASS_DATETIME); // For date and time input

        // Make the "Next Due Date" EditText non-editable
        next.setEnabled(false);


        number = new EditText(Parvo.this);
        number.setLayoutParams(new TableRow.LayoutParams(
                0,
                TableRow.LayoutParams.WRAP_CONTENT,
                4
        )); // Set layout params for medNameEditText
        number.setHint("Vet KVB Number");
        number.setHintTextColor(getResources().getColor(R.color.black)); // Change hint color
        number.setTextColor(getResources().getColor(R.color.black)); // Change text color

        // Add EditText views to the new row
        newRow.addView(date);
        newRow.addView(name);
        newRow.addView(next);
        newRow.addView(number);

        // Add the new row to the table layout
        medicationTable.addView(newRow);

        // Add a TextWatcher to calculate "Next Due Date" in real-time
        date.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                // Not needed for this implementation
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                String dateAdministered = charSequence.toString();
                if (!dateAdministered.isEmpty()) {
                    try {
                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd", Locale.US);
                        Date administeredDate = sdf.parse(dateAdministered);

                        Calendar calendar = Calendar.getInstance();
                        calendar.setTime(administeredDate);

                        if (age < 20) {
                            // If the age is less than 20 weeks, set the "Next Due Date" to 3 weeks after the date administered
                            calendar.add(Calendar.WEEK_OF_YEAR, 3);
                        } else {
                            // If the age is 20 weeks or more, set the "Next Due Date" to 1 year after the date administered
                            calendar.add(Calendar.YEAR, 1);
                        }

                        //calendar.add(Calendar.YEAR, 1);

                        SimpleDateFormat sdfResult = new SimpleDateFormat("yyyy/MM/dd", Locale.US);
                        String nextDueDate = sdfResult.format(calendar.getTime());

                        // Set the "Next Due Date" EditText with the calculated date
                        next.setText(nextDueDate);
                    } catch (ParseException e) {
                        // Handle parsing errors
                        e.printStackTrace();
                    }
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {
                // Not needed for this implementation
            }
        });
    }






    private void getpetdata() {
        Intent intent =  getIntent();

        nameofpet = intent.getStringExtra("petname");
        age = intent.getIntExtra("ageofpet", 0);



    }
}