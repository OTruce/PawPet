package com.example.pawpet;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class AddPlayers extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_players);

        EditText playerOne = findViewById(R.id.playerone);
        EditText playerTwo = findViewById(R.id.playertwo);
        Button start = findViewById(R.id.startgame);

        start.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String getplayeronename = playerOne.getText().toString();
                String getplayertwoname = playerTwo.getText().toString();

                if(getplayeronename.isEmpty() || getplayertwoname.isEmpty()){
                    Toast.makeText(AddPlayers.this, "Please Enter Player Name", Toast.LENGTH_SHORT).show();
                } else {
                    Intent intent = new Intent(AddPlayers.this, Game.class);
                    intent.putExtra("playerOne", getplayeronename);
                    intent.putExtra("playerTwo", getplayertwoname);
                    startActivity(intent);
                }
            }
        });
    }
}