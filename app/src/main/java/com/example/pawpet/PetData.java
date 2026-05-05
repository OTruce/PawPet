package com.example.pawpet;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Picasso;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;

public class PetData extends AppCompatActivity {

    ImageView owner, petpicture;
    TextView ownername, ownernumber, petnamedoc, ageofpetdoc, typeofpetdoc, breedofpetdoc, genderofpetdoc;
    Button download;
    String nameofowner, numberofowner;
    //For deworming
    EditText dewormingdate, dewormingmedic, dewormingnext;

    //For Parvo
    EditText parvodate, parvomedic, parvonext;

    //For Rabies
    EditText rabiesdate, rabiesmedic, rabiesnext;

    //For DHLP
    EditText dateadministered, medicname, nextduedate;

    //For other medication
    EditText othersdate, othersmedic, othersnext;

    String nameofpet , ageofpet, typeofpet, breedofpet, genderofpet;
    String userID;
    FirebaseAuth auth;
    TableLayout dewormingTable, rabiesTable, dhlpTable, parvoTable, othersTable;

    DatabaseReference reference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pet_data);

        //owner = findViewById(R.id.imagepetowner);
        petpicture = findViewById(R.id.imagepet);
        //ownername = findViewById(R.id.names);
        //ownernumber = findViewById(R.id.number);
        petnamedoc = findViewById(R.id.pet);
        ageofpetdoc = findViewById(R.id.age);
        typeofpetdoc = findViewById(R.id.species);
        breedofpetdoc = findViewById(R.id.breed);
        genderofpetdoc = findViewById(R.id.gender);
        dewormingTable = findViewById(R.id.dewormingtable);
        rabiesTable = findViewById(R.id.rabiestable);
        dhlpTable = findViewById(R.id.dhlptable);
        parvoTable = findViewById(R.id.parvotable);
        othersTable = findViewById(R.id.otherstable);
        dateadministered = findViewById(R.id.dateadmindhlp);
        medicname = findViewById(R.id.mednamedhlp);
        nextduedate= findViewById(R.id.nextdatedhlp);
        dewormingdate= findViewById(R.id.dateadmin);
        dewormingmedic= findViewById(R.id.medname);
        dewormingnext= findViewById(R.id.nextdate);
        parvodate= findViewById(R.id.dateadminpar);
        parvomedic= findViewById(R.id.mednamepar);
        parvonext= findViewById(R.id.nextdatepar);
        rabiesdate= findViewById(R.id.dateadminrab);
        rabiesmedic= findViewById(R.id.mednamerab);
        rabiesnext= findViewById(R.id.nextdaterab);
        othersdate= findViewById(R.id.dateadminother);
        othersmedic= findViewById(R.id.mednameother);
        othersnext= findViewById(R.id.nextdateother);
        download = findViewById(R.id.finaldownload);

        showpetdetails();




        // Initialize Firebase
        FirebaseApp.initializeApp(this);
        auth = FirebaseAuth.getInstance(); // Initialize FirebaseAuth
        userID = auth.getCurrentUser().getUid();
        reference = FirebaseDatabase.getInstance().getReference("users").child(userID).child("Pets");




        // Retrieve the profile picture URL from the database
        DatabaseReference petRef = reference.child(nameofpet); // Make sure petKey is the correct key for the pet
        petRef.child("petpicture").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    String profilePictureUrl = dataSnapshot.getValue(String.class);

                    if (profilePictureUrl != null && !profilePictureUrl.isEmpty()) {
                        // Load the profile picture into the ImageView using Picasso
                        Picasso.get().load(profilePictureUrl).into(petpicture);
                    } else {
                        // If profilePictureUrl is empty or null, load a default profile picture
                        Picasso.get().load(R.drawable.pet_icon).into(petpicture);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle errors, if any
            }
        });



        showdewormingdetails();
        showrabiesdetails();
        showdhlpdetails();
        showparvodetails();
        showothermedsdetails();


        download.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                converttopdf();
            }
        });
    }

    private void converttopdf() {
        // Create a new PDF document
        PdfDocument pdfDocument = new PdfDocument();

        // Create a PageInfo with the desired page size (adjust as needed)
        int pageWidth = 600; // Example page width
        int pageHeight = 800; // Example page height
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create();

        // Start a new page for the main pet details
        PdfDocument.Page mainPage = pdfDocument.startPage(pageInfo);
        Canvas mainCanvas = mainPage.getCanvas();

        // Capture the data for the main page
        String petName = petnamedoc.getText().toString();
        String age = ageofpetdoc.getText().toString();
        String type = typeofpetdoc.getText().toString();
        String breed = breedofpetdoc.getText().toString();
        String gender = genderofpetdoc.getText().toString();

        // Load the pet picture from the ImageView
        petpicture.setDrawingCacheEnabled(true);
        Bitmap petPictureBitmap = Bitmap.createBitmap(petpicture.getDrawingCache());
        petpicture.setDrawingCacheEnabled(false);

        // Draw the pet picture on the main page
        int x = 50; // Adjust the X position as needed
        int y = 100; // Adjust the Y position as needed
        mainCanvas.drawBitmap(petPictureBitmap, x, y, null);

        // Adjust the Y position for drawing other text
        y += petPictureBitmap.getHeight() + 30;

        // Draw the pet details on the main page
        Paint paint = new Paint();
        paint.setTextSize(24); // Adjust the text size as needed
        mainCanvas.drawText("Pet Name: " + petName, x, y, paint);
        y += 30; // Adjust for the next line
        mainCanvas.drawText("Age: " + age, x, y, paint);
        y += 30;
        mainCanvas.drawText("Type: " + type, x, y, paint);
        y += 30;
        mainCanvas.drawText("Breed: " + breed, x, y, paint);
        y += 30;
        mainCanvas.drawText("Gender: " + gender, x, y, paint);

        // Finish the main page
        pdfDocument.finishPage(mainPage);

        // Create additional pages for each medication table
        // For example, create pages for deworming, rabies, dhlp, and others
        drawMedicationTable(pdfDocument, "Deworming", dewormingTable);
        drawMedicationTablerab(pdfDocument, "Rabies", rabiesTable);
        drawMedicationTabledhlp(pdfDocument, "DHLP", dhlpTable);
        drawMedicationTableparvo(pdfDocument, "parvo", parvoTable);
        drawMedicationTableothers(pdfDocument, "Others", othersTable);

        // Finish and save the PDF
        finishAndSavePdf(pdfDocument);

    }

    private void finishAndSavePdf(PdfDocument pdfDocument) {
        File downloadDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        String fileName = nameofpet + " details.pdf";
        File file = new File(downloadDir, fileName);
        try {
            FileOutputStream fos = new FileOutputStream(file);
            pdfDocument.writeTo(fos);
            pdfDocument.close();
            fos.close();
            Toast.makeText(this, "Download Successful", Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            Log.d("mylog", "Error" + e.toString());
            throw new RuntimeException(e);
        } catch (WindowManager.InvalidDisplayException e) {
            throw new RuntimeException(e);
        }
    }

    private void drawMedicationTableothers(PdfDocument pdfDocument, String others, TableLayout othersTable) {
       reference = FirebaseDatabase.getInstance().getReference("users")
               .child(userID)
               .child("Pets")
               .child(nameofpet)
               .child("Medication")
               .child("dhlp");

       // Define your page width and height here (in points, 1 inch = 72 points)
       int pageWidth = 612; // 8.5 inches x 72 points per inch
       int pageHeight = 792; // 11 inches x 72 points per inch
       PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pdfDocument.getPages().size() + 1).create();
       PdfDocument.Page page = pdfDocument.startPage(pageInfo);
       Canvas canvas = page.getCanvas();
       Paint paint = new Paint();

       // Define table column widths and heights
       int col1Width = 150;
       int col2Width = 200;
       int col3Width = 150;
       int rowHeight = 60;

       // Draw the table header
       int x = 50;
       int y = 100;
       paint.setColor(Color.parseColor("#96c896"));
       paint.setStyle(Paint.Style.FILL);
       canvas.drawRect(x, y, x + col1Width + col2Width + col3Width, y + rowHeight, paint);

       paint.setColor(Color.WHITE);
       paint.setTextSize(20);
       paint.setTextAlign(Paint.Align.CENTER);
       canvas.drawText("Date Administered", x + col1Width / 2, y + rowHeight / 2 + 10, paint);
       canvas.drawText("DHLP", x + col1Width + col2Width / 2, y + rowHeight / 2 + 10, paint);
       canvas.drawText("Next Due Date", x + col1Width + col2Width + col3Width / 2, y + rowHeight / 2 + 10, paint);

       // Draw the table data
       y += rowHeight;
       paint.setColor(Color.BLACK);
       paint.setTextSize(20);
       paint.setTextAlign(Paint.Align.CENTER);

       TableRow tableRow = dhlpTable.findViewById(R.id.emptyrow);


       reference.addListenerForSingleValueEvent(new ValueEventListener() {
           @Override
           public void onDataChange(@android.support.annotation.NonNull DataSnapshot dataSnapshot) {
               // Clear existing table rows except for the header row
               int rowCount = dhlpTable.getChildCount();
               dhlpTable.removeViews(1, rowCount - 1);

               int y = 100; // Initial Y position for drawing data

               for (DataSnapshot medicationSnapshot : dataSnapshot.getChildren()) {
                   String dateAdminText = medicationSnapshot.child("dateAdministered").getValue(String.class);
                   String medNameText = medicationSnapshot.child("medicationName").getValue(String.class);
                   String nextDateText = medicationSnapshot.child("nextDueDate").getValue(String.class);

                   // Draw the data on the canvas for each row
                   paint.setColor(Color.BLACK);
                   paint.setTextSize(20);
                   paint.setTextAlign(Paint.Align.CENTER);

                   canvas.drawText(dateAdminText, x + col1Width / 2, y + rowHeight / 2 + 10, paint);
                   canvas.drawText(medNameText, x + col1Width + col2Width / 2, y + rowHeight / 2 + 10, paint);
                   canvas.drawText(nextDateText, x + col1Width + col2Width + col3Width / 2, y + rowHeight / 2 + 10, paint);

                   // Increase the Y position for the next row
                   y += rowHeight;
               }



           }

           @Override
           public void onCancelled(@android.support.annotation.NonNull DatabaseError databaseError) {
               Toast.makeText(PetData.this, "Failed to retrieve medications", Toast.LENGTH_SHORT).show();
           }
       });
       // Finish the page after all data is drawn
        pdfDocument.finishPage(page);
    }

    private void drawMedicationTableparvo(PdfDocument pdfDocument, String parvo, TableLayout parvoTable) {
        reference = FirebaseDatabase.getInstance().getReference("users")
                .child(userID)
                .child("Pets")
                .child(nameofpet)
                .child("Medication")
                .child("parvo");

        // Define your page width and height here (in points, 1 inch = 72 points)
        int pageWidth = 612; // 8.5 inches x 72 points per inch
        int pageHeight = 792; // 11 inches x 72 points per inch
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pdfDocument.getPages().size() + 1).create();
        PdfDocument.Page page = pdfDocument.startPage(pageInfo);
        Canvas canvas = page.getCanvas();
        Paint paint = new Paint();

        // Define table column widths and heights
        int col1Width = 150;
        int col2Width = 200;
        int col3Width = 150;
        int rowHeight = 60;

        // Draw the table header
        int x = 50;
        int y = 100;
        paint.setColor(Color.parseColor("#96c896"));
        paint.setStyle(Paint.Style.FILL);
        canvas.drawRect(x, y, x + col1Width + col2Width + col3Width, y + rowHeight, paint);

        paint.setColor(Color.WHITE);
        paint.setTextSize(20);
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("Date Administered", x + col1Width / 2, y + rowHeight / 2 + 10, paint);
        canvas.drawText("parvo", x + col1Width + col2Width / 2, y + rowHeight / 2 + 10, paint);
        canvas.drawText("Next Due Date", x + col1Width + col2Width + col3Width / 2, y + rowHeight / 2 + 10, paint);

        // Draw the table data
        y += rowHeight;
        paint.setColor(Color.BLACK);
        paint.setTextSize(20);
        paint.setTextAlign(Paint.Align.CENTER);

        TableRow tableRow = parvoTable.findViewById(R.id.emptyrow);


        reference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@android.support.annotation.NonNull DataSnapshot dataSnapshot) {
                // Clear existing table rows except for the header row
                int rowCount = parvoTable.getChildCount();
                parvoTable.removeViews(1, rowCount - 1);

                int y = 100; // Initial Y position for drawing data

                for (DataSnapshot medicationSnapshot : dataSnapshot.getChildren()) {
                    String dateAdminText = medicationSnapshot.child("dateAdministered").getValue(String.class);
                    String medNameText = medicationSnapshot.child("medicationName").getValue(String.class);
                    String nextDateText = medicationSnapshot.child("nextDueDate").getValue(String.class);

                    // Draw the data on the canvas for each row
                    paint.setColor(Color.BLACK);
                    paint.setTextSize(20);
                    paint.setTextAlign(Paint.Align.CENTER);

                    canvas.drawText(dateAdminText, x + col1Width / 2, y + rowHeight / 2 + 10, paint);
                    canvas.drawText(medNameText, x + col1Width + col2Width / 2, y + rowHeight / 2 + 10, paint);
                    canvas.drawText(nextDateText, x + col1Width + col2Width + col3Width / 2, y + rowHeight / 2 + 10, paint);

                    // Increase the Y position for the next row
                    y += rowHeight;
                }



            }

            @Override
            public void onCancelled(@android.support.annotation.NonNull DatabaseError databaseError) {
                Toast.makeText(PetData.this, "Failed to retrieve medications", Toast.LENGTH_SHORT).show();
            }
        });
        // Finish the page after all data is drawn
        pdfDocument.finishPage(page);
    }

    private void drawMedicationTabledhlp(PdfDocument pdfDocument, String dhlp, TableLayout dhlpTable) {
        reference = FirebaseDatabase.getInstance().getReference("users")
                .child(userID)
                .child("Pets")
                .child(nameofpet)
                .child("Medication")
                .child("dhlp");

        // Define your page width and height here (in points, 1 inch = 72 points)
        int pageWidth = 612; // 8.5 inches x 72 points per inch
        int pageHeight = 792; // 11 inches x 72 points per inch
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pdfDocument.getPages().size() + 1).create();
        PdfDocument.Page page = pdfDocument.startPage(pageInfo);
        Canvas canvas = page.getCanvas();
        Paint paint = new Paint();

        // Define table column widths and heights
        int col1Width = 150;
        int col2Width = 200;
        int col3Width = 150;
        int rowHeight = 60;

        // Draw the table header
        int x = 50;
        int y = 100;
        paint.setColor(Color.parseColor("#96c896"));
        paint.setStyle(Paint.Style.FILL);
        canvas.drawRect(x, y, x + col1Width + col2Width + col3Width, y + rowHeight, paint);

        paint.setColor(Color.WHITE);
        paint.setTextSize(20);
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("Date Administered", x + col1Width / 2, y + rowHeight / 2 + 10, paint);
        canvas.drawText("Deworming", x + col1Width + col2Width / 2, y + rowHeight / 2 + 10, paint);
        canvas.drawText("Next Due Date", x + col1Width + col2Width + col3Width / 2, y + rowHeight / 2 + 10, paint);

        // Draw the table data
        y += rowHeight;
        paint.setColor(Color.BLACK);
        paint.setTextSize(20);
        paint.setTextAlign(Paint.Align.CENTER);

        TableRow tableRow = dhlpTable.findViewById(R.id.emptyrow);


        reference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@android.support.annotation.NonNull DataSnapshot dataSnapshot) {
                // Clear existing table rows except for the header row
                int rowCount = dhlpTable.getChildCount();
                dhlpTable.removeViews(1, rowCount - 1);

                int y = 100; // Initial Y position for drawing data

                for (DataSnapshot medicationSnapshot : dataSnapshot.getChildren()) {
                    String dateAdminText = medicationSnapshot.child("dateAdministered").getValue(String.class);
                    String medNameText = medicationSnapshot.child("medicationName").getValue(String.class);
                    String nextDateText = medicationSnapshot.child("nextDueDate").getValue(String.class);

                    // Draw the data on the canvas for each row
                    paint.setColor(Color.BLACK);
                    paint.setTextSize(20);
                    paint.setTextAlign(Paint.Align.CENTER);

                    canvas.drawText(dateAdminText, x + col1Width / 2, y + rowHeight / 2 + 10, paint);
                    canvas.drawText(medNameText, x + col1Width + col2Width / 2, y + rowHeight / 2 + 10, paint);
                    canvas.drawText(nextDateText, x + col1Width + col2Width + col3Width / 2, y + rowHeight / 2 + 10, paint);

                    // Increase the Y position for the next row
                    y += rowHeight;
                }



            }

            @Override
            public void onCancelled(@android.support.annotation.NonNull DatabaseError databaseError) {
                Toast.makeText(PetData.this, "Failed to retrieve medications", Toast.LENGTH_SHORT).show();
            }
        });
        // Finish the page after all data is drawn
        pdfDocument.finishPage(page);
    }

    private void drawMedicationTablerab(PdfDocument pdfDocument, String rabies, TableLayout rabiesTable) {
        reference = FirebaseDatabase.getInstance().getReference("users")
                .child(userID)
                .child("Pets")
                .child(nameofpet)
                .child("Medication")
                .child("rabies");

        // Define your page width and height here (in points, 1 inch = 72 points)
        int pageWidth = 612; // 8.5 inches x 72 points per inch
        int pageHeight = 792; // 11 inches x 72 points per inch
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pdfDocument.getPages().size() + 1).create();
        PdfDocument.Page page = pdfDocument.startPage(pageInfo);
        Canvas canvas = page.getCanvas();
        Paint paint = new Paint();

        // Define table column widths and heights
        int col1Width = 150;
        int col2Width = 200;
        int col3Width = 150;
        int rowHeight = 60;

        // Draw the table header
        int x = 50;
        int y = 100;
        paint.setColor(Color.parseColor("#96c896"));
        paint.setStyle(Paint.Style.FILL);
        canvas.drawRect(x, y, x + col1Width + col2Width + col3Width, y + rowHeight, paint);

        paint.setColor(Color.WHITE);
        paint.setTextSize(20);
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("Date Administered", x + col1Width / 2, y + rowHeight / 2 + 10, paint);
        canvas.drawText("Rabies", x + col1Width + col2Width / 2, y + rowHeight / 2 + 10, paint);
        canvas.drawText("Next Due Date", x + col1Width + col2Width + col3Width / 2, y + rowHeight / 2 + 10, paint);

        // Draw the table data
        y += rowHeight;
        paint.setColor(Color.BLACK);
        paint.setTextSize(20);
        paint.setTextAlign(Paint.Align.CENTER);

        TableRow tableRow = rabiesTable.findViewById(R.id.emptyrow);


        reference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@android.support.annotation.NonNull DataSnapshot dataSnapshot) {
                // Clear existing table rows except for the header row
                int rowCount = rabiesTable.getChildCount();
                rabiesTable.removeViews(1, rowCount - 1);

                int y = 100; // Initial Y position for drawing data

                for (DataSnapshot medicationSnapshot : dataSnapshot.getChildren()) {
                    String dateAdminText = medicationSnapshot.child("dateAdministered").getValue(String.class);
                    String medNameText = medicationSnapshot.child("medicationName").getValue(String.class);
                    String nextDateText = medicationSnapshot.child("nextDueDate").getValue(String.class);

                    // Draw the data on the canvas for each row
                    paint.setColor(Color.BLACK);
                    paint.setTextSize(20);
                    paint.setTextAlign(Paint.Align.CENTER);

                    canvas.drawText(dateAdminText, x + col1Width / 2, y + rowHeight / 2 + 10, paint);
                    canvas.drawText(medNameText, x + col1Width + col2Width / 2, y + rowHeight / 2 + 10, paint);
                    canvas.drawText(nextDateText, x + col1Width + col2Width + col3Width / 2, y + rowHeight / 2 + 10, paint);

                    // Increase the Y position for the next row
                    y += rowHeight;
                }



            }

            @Override
            public void onCancelled(@android.support.annotation.NonNull DatabaseError databaseError) {
                Toast.makeText(PetData.this, "Failed to retrieve medications", Toast.LENGTH_SHORT).show();
            }
        });
        // Finish the page after all data is drawn
        pdfDocument.finishPage(page);
    }

    private void drawMedicationTable(PdfDocument pdfDocument, String deworming, TableLayout dewormingTable) {

        reference = FirebaseDatabase.getInstance().getReference("users")
                .child(userID)
                .child("Pets")
                .child(nameofpet)
                .child("Medication")
                .child("deworming");

        // Define your page width and height here (in points, 1 inch = 72 points)
        int pageWidth = 612; // 8.5 inches x 72 points per inch
        int pageHeight = 792; // 11 inches x 72 points per inch
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pdfDocument.getPages().size() + 1).create();
        PdfDocument.Page page = pdfDocument.startPage(pageInfo);
        Canvas canvas = page.getCanvas();
        Paint paint = new Paint();

        // Define table column widths and heights
        int col1Width = 150;
        int col2Width = 200;
        int col3Width = 150;
        int rowHeight = 60;

        // Draw the table header
        int x = 50;
        int y = 100;
        paint.setColor(Color.parseColor("#96c896"));
        paint.setStyle(Paint.Style.FILL);
        canvas.drawRect(x, y, x + col1Width + col2Width + col3Width, y + rowHeight, paint);

        paint.setColor(Color.WHITE);
        paint.setTextSize(20);
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("Date Administered", x + col1Width / 2, y + rowHeight / 2 + 10, paint);
        canvas.drawText("Deworming", x + col1Width + col2Width / 2, y + rowHeight / 2 + 10, paint);
        canvas.drawText("Next Due Date", x + col1Width + col2Width + col3Width / 2, y + rowHeight / 2 + 10, paint);

        // Draw the table data
        y += rowHeight;
        paint.setColor(Color.BLACK);
        paint.setTextSize(20);
        paint.setTextAlign(Paint.Align.CENTER);

        TableRow tableRow = dewormingTable.findViewById(R.id.emptyrow);


        reference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@android.support.annotation.NonNull DataSnapshot dataSnapshot) {
                // Clear existing table rows except for the header row
                int rowCount = dewormingTable.getChildCount();
                dewormingTable.removeViews(1, rowCount - 1);

                int y = 100; // Initial Y position for drawing data

                for (DataSnapshot medicationSnapshot : dataSnapshot.getChildren()) {
                    String dateAdminText = medicationSnapshot.child("dateAdministered").getValue(String.class);
                    String medNameText = medicationSnapshot.child("medicationName").getValue(String.class);
                    String nextDateText = medicationSnapshot.child("nextDueDate").getValue(String.class);

                    // Draw the data on the canvas for each row
                    paint.setColor(Color.BLACK);
                    paint.setTextSize(20);
                    paint.setTextAlign(Paint.Align.CENTER);

                    canvas.drawText(dateAdminText, x + col1Width / 2, y + rowHeight / 2 + 10, paint);
                    canvas.drawText(medNameText, x + col1Width + col2Width / 2, y + rowHeight / 2 + 10, paint);
                    canvas.drawText(nextDateText, x + col1Width + col2Width + col3Width / 2, y + rowHeight / 2 + 10, paint);

                    // Increase the Y position for the next row
                    y += rowHeight;
                }



            }

            @Override
            public void onCancelled(@android.support.annotation.NonNull DatabaseError databaseError) {
                Toast.makeText(PetData.this, "Failed to retrieve medications", Toast.LENGTH_SHORT).show();
            }
        });
        // Finish the page after all data is drawn
        pdfDocument.finishPage(page);
    }



    private void showothermedsdetails() {
        reference = FirebaseDatabase.getInstance().getReference("users")
                .child(userID)
                .child("Pets")
                .child(nameofpet)
                .child("Medication")
                .child("othermedication");

        reference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@android.support.annotation.NonNull DataSnapshot dataSnapshot) {
                // Clear existing table rows except for the header row
                int rowCount = othersTable.getChildCount();
                othersTable.removeViews(1, rowCount - 1);

                for (DataSnapshot medicationSnapshot : dataSnapshot.getChildren()) {
                    String dateAdministered = medicationSnapshot.child("dateAdministered").getValue(String.class);
                    String medicationName = medicationSnapshot.child("medicationName").getValue(String.class);
                    String nextdate = medicationSnapshot.child("nextDueDate").getValue(String.class);
                    String kvbnumber = medicationSnapshot.child("KVBnumber").getValue(String.class);

                    // Create a new table row
                    TableRow row = new TableRow(PetData.this);
                    row.setLayoutParams(new TableRow.LayoutParams(
                            TableRow.LayoutParams.MATCH_PARENT,
                            TableRow.LayoutParams.WRAP_CONTENT
                    ));

                    // Create EditText views for medication name and date administered
                    EditText dateAdministeredEditText = new EditText(PetData.this);
                    dateAdministeredEditText.setText(dateAdministered);
                    dateAdministeredEditText.setTextColor(getResources().getColor(R.color.black)); // Change text color to match the header
                    dateAdministeredEditText.setTextSize(20); // Set text size to match the header


                    EditText medNameEditText = new EditText(PetData.this);
                    medNameEditText.setText(medicationName);
                    medNameEditText.setTextColor(getResources().getColor(R.color.black)); // Change text color to match the header
                    medNameEditText.setTextSize(20);// Set text size to match the header


                    EditText nextdueEditText = new EditText(PetData.this);
                    nextdueEditText.setText(nextdate);
                    nextdueEditText.setTextColor(getResources().getColor(R.color.black)); // Change text color to match the header
                    nextdueEditText.setTextSize(20);// Set text size to match the header


                    EditText kvbEditText = new EditText(PetData.this);
                    kvbEditText.setText(kvbnumber);
                    kvbEditText.setTextColor(getResources().getColor(R.color.black)); // Change text color to match the header
                    kvbEditText.setTextSize(20);// Set text size to match the header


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
                    othersTable.addView(row);
                }
            }

            @Override
            public void onCancelled(@android.support.annotation.NonNull DatabaseError databaseError) {
                Toast.makeText(PetData.this, "Failed to retrieve medications", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showparvodetails() {
        reference = FirebaseDatabase.getInstance().getReference("users")
                .child(userID)
                .child("Pets")
                .child(nameofpet)
                .child("Medication")
                .child("parvo");

        reference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@android.support.annotation.NonNull DataSnapshot dataSnapshot) {
                // Clear existing table rows except for the header row
                int rowCount = parvoTable.getChildCount();
                parvoTable.removeViews(1, rowCount - 1);

                for (DataSnapshot medicationSnapshot : dataSnapshot.getChildren()) {
                    String dateAdministered = medicationSnapshot.child("dateAdministered").getValue(String.class);
                    String medicationName = medicationSnapshot.child("medicationName").getValue(String.class);
                    String nextdate = medicationSnapshot.child("nextDueDate").getValue(String.class);
                    String kvbnumber = medicationSnapshot.child("KVBnumber").getValue(String.class);

                    // Create a new table row
                    TableRow row = new TableRow(PetData.this);
                    row.setLayoutParams(new TableRow.LayoutParams(
                            TableRow.LayoutParams.MATCH_PARENT,
                            TableRow.LayoutParams.WRAP_CONTENT
                    ));

                    // Create EditText views for medication name and date administered
                    EditText dateAdministeredEditText = new EditText(PetData.this);
                    dateAdministeredEditText.setText(dateAdministered);
                    dateAdministeredEditText.setTextColor(getResources().getColor(R.color.black)); // Change text color to match the header
                    dateAdministeredEditText.setTextSize(20); // Set text size to match the header


                    EditText medNameEditText = new EditText(PetData.this);
                    medNameEditText.setText(medicationName);
                    medNameEditText.setTextColor(getResources().getColor(R.color.black)); // Change text color to match the header
                    medNameEditText.setTextSize(20);// Set text size to match the header


                    EditText nextdueEditText = new EditText(PetData.this);
                    nextdueEditText.setText(nextdate);
                    nextdueEditText.setTextColor(getResources().getColor(R.color.black)); // Change text color to match the header
                    nextdueEditText.setTextSize(20);// Set text size to match the header


                    EditText kvbEditText = new EditText(PetData.this);
                    kvbEditText.setText(kvbnumber);
                    kvbEditText.setTextColor(getResources().getColor(R.color.black)); // Change text color to match the header
                    kvbEditText.setTextSize(20);// Set text size to match the header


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
                    parvoTable.addView(row);
                }
            }

            @Override
            public void onCancelled(@android.support.annotation.NonNull DatabaseError databaseError) {
                Toast.makeText(PetData.this, "Failed to retrieve medications", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showdhlpdetails() {
        reference = FirebaseDatabase.getInstance().getReference("users")
                .child(userID)
                .child("Pets")
                .child(nameofpet)
                .child("Medication")
                .child("dhlp");

        reference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@android.support.annotation.NonNull DataSnapshot dataSnapshot) {
                // Clear existing table rows except for the header row
                int rowCount = dhlpTable.getChildCount();
                dhlpTable.removeViews(1, rowCount - 1);

                for (DataSnapshot medicationSnapshot : dataSnapshot.getChildren()) {
                    String dateAdministered = medicationSnapshot.child("dateAdministered").getValue(String.class);
                    String medicationName = medicationSnapshot.child("medicationName").getValue(String.class);
                    String nextdate = medicationSnapshot.child("nextDueDate").getValue(String.class);
                    String kvbnumber = medicationSnapshot.child("KVBnumber").getValue(String.class);

                    // Create a new table row
                    TableRow row = new TableRow(PetData.this);
                    row.setLayoutParams(new TableRow.LayoutParams(
                            TableRow.LayoutParams.MATCH_PARENT,
                            TableRow.LayoutParams.WRAP_CONTENT
                    ));

                    // Create EditText views for medication name and date administered
                    EditText dateAdministeredEditText = new EditText(PetData.this);
                    dateAdministeredEditText.setText(dateAdministered);
                    dateAdministeredEditText.setTextColor(getResources().getColor(R.color.black)); // Change text color to match the header
                    dateAdministeredEditText.setTextSize(20); // Set text size to match the header


                    EditText medNameEditText = new EditText(PetData.this);
                    medNameEditText.setText(medicationName);
                    medNameEditText.setTextColor(getResources().getColor(R.color.black)); // Change text color to match the header
                    medNameEditText.setTextSize(20);// Set text size to match the header


                    EditText nextdueEditText = new EditText(PetData.this);
                    nextdueEditText.setText(nextdate);
                    nextdueEditText.setTextColor(getResources().getColor(R.color.black)); // Change text color to match the header
                    nextdueEditText.setTextSize(20);// Set text size to match the header


                    EditText kvbEditText = new EditText(PetData.this);
                    kvbEditText.setText(kvbnumber);
                    kvbEditText.setTextColor(getResources().getColor(R.color.black)); // Change text color to match the header
                    kvbEditText.setTextSize(20);// Set text size to match the header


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
                    dhlpTable.addView(row);
                }
            }

            @Override
            public void onCancelled(@android.support.annotation.NonNull DatabaseError databaseError) {
                Toast.makeText(PetData.this, "Failed to retrieve medications", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showrabiesdetails() {
        reference = FirebaseDatabase.getInstance().getReference("users")
                .child(userID)
                .child("Pets")
                .child(nameofpet)
                .child("Medication")
                .child("rabies");

        reference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@android.support.annotation.NonNull DataSnapshot dataSnapshot) {
                // Clear existing table rows except for the header row
                int rowCount = rabiesTable.getChildCount();
                rabiesTable.removeViews(1, rowCount - 1);

                for (DataSnapshot medicationSnapshot : dataSnapshot.getChildren()) {
                    String dateAdministered = medicationSnapshot.child("dateAdministered").getValue(String.class);
                    String medicationName = medicationSnapshot.child("medicationName").getValue(String.class);
                    String nextdate = medicationSnapshot.child("nextDueDate").getValue(String.class);
                    String kvbnumber = medicationSnapshot.child("KVBnumber").getValue(String.class);

                    // Create a new table row
                    TableRow row = new TableRow(PetData.this);
                    row.setLayoutParams(new TableRow.LayoutParams(
                            TableRow.LayoutParams.MATCH_PARENT,
                            TableRow.LayoutParams.WRAP_CONTENT
                    ));

                    // Create EditText views for medication name and date administered
                    EditText dateAdministeredEditText = new EditText(PetData.this);
                    dateAdministeredEditText.setText(dateAdministered);
                    dateAdministeredEditText.setTextColor(getResources().getColor(R.color.black)); // Change text color to match the header
                    dateAdministeredEditText.setTextSize(20); // Set text size to match the header


                    EditText medNameEditText = new EditText(PetData.this);
                    medNameEditText.setText(medicationName);
                    medNameEditText.setTextColor(getResources().getColor(R.color.black)); // Change text color to match the header
                    medNameEditText.setTextSize(20);// Set text size to match the header


                    EditText nextdueEditText = new EditText(PetData.this);
                    nextdueEditText.setText(nextdate);
                    nextdueEditText.setTextColor(getResources().getColor(R.color.black)); // Change text color to match the header
                    nextdueEditText.setTextSize(20);// Set text size to match the header


                    EditText kvbEditText = new EditText(PetData.this);
                    kvbEditText.setText(kvbnumber);
                    kvbEditText.setTextColor(getResources().getColor(R.color.black)); // Change text color to match the header
                    kvbEditText.setTextSize(20);// Set text size to match the header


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
                    rabiesTable.addView(row);
                }
            }

            @Override
            public void onCancelled(@android.support.annotation.NonNull DatabaseError databaseError) {
                Toast.makeText(PetData.this, "Failed to retrieve medications", Toast.LENGTH_SHORT).show();
            }
        });
    }

            private void showpetdetails() {
                Intent intent = getIntent();

                nameofpet = intent.getStringExtra("petname");
                ageofpet = intent.getStringExtra("age");
                typeofpet = intent.getStringExtra("type");
                breedofpet = intent.getStringExtra("breed");
                genderofpet = intent.getStringExtra("gender");

                petnamedoc.setText(nameofpet);
                ageofpetdoc.setText(ageofpet);
                typeofpetdoc.setText(typeofpet);
                breedofpetdoc.setText(breedofpet);
                genderofpetdoc.setText(genderofpet);


            }

            private void showdewormingdetails() {
                reference = FirebaseDatabase.getInstance().getReference("users")
                        .child(userID)
                        .child("Pets")
                        .child(nameofpet)
                        .child("Medication")
                        .child("deworming");

                reference.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@android.support.annotation.NonNull DataSnapshot dataSnapshot) {
                        // Clear existing table rows except for the header row
                        int rowCount = dewormingTable.getChildCount();
                        dewormingTable.removeViews(1, rowCount - 1);

                        for (DataSnapshot medicationSnapshot : dataSnapshot.getChildren()) {
                            String dateAdministered = medicationSnapshot.child("dateAdministered").getValue(String.class);
                            String medicationName = medicationSnapshot.child("medicationName").getValue(String.class);
                            String nextdate = medicationSnapshot.child("nextDueDate").getValue(String.class);

                            // Create a new table row
                            TableRow row = new TableRow(PetData.this);
                            row.setLayoutParams(new TableRow.LayoutParams(
                                    TableRow.LayoutParams.MATCH_PARENT,
                                    TableRow.LayoutParams.WRAP_CONTENT
                            ));

                            // Create EditText views for medication name and date administered
                            TextView dateAdministeredEditText = new EditText(PetData.this);
                            dateAdministeredEditText.setText(dateAdministered);
                            dateAdministeredEditText.setTextColor(getResources().getColor(R.color.black)); // Change text color to match the header
                            dateAdministeredEditText.setTextSize(20); // Set text size to match the header


                            TextView medNameEditText = new EditText(PetData.this);
                            medNameEditText.setText(medicationName);
                            medNameEditText.setTextColor(getResources().getColor(R.color.black)); // Change text color to match the header
                            medNameEditText.setTextSize(20);// Set text size to match the header


                            TextView nextdueEditText = new EditText(PetData.this);
                            nextdueEditText.setText(nextdate);
                            nextdueEditText.setTextColor(getResources().getColor(R.color.black)); // Change text color to match the header
                            nextdueEditText.setTextSize(20);// Set text size to match the header

                            // Disable EditTexts for display purposes
                            dateAdministeredEditText.setEnabled(false);
                            medNameEditText.setEnabled(false);
                            nextdueEditText.setEnabled(false);

                            // Add EditText views to the table row
                            row.addView(dateAdministeredEditText);
                            row.addView(medNameEditText);
                            row.addView(nextdueEditText);

                            // Add the row to the table layout
                            dewormingTable.addView(row);
                        }
                    }

                    @Override
                    public void onCancelled(@android.support.annotation.NonNull DatabaseError databaseError) {
                        Toast.makeText(PetData.this, "Failed to retrieve medications", Toast.LENGTH_SHORT).show();
                    }
                });
            }



}