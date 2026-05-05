package com.example.pawpet;

import androidx.appcompat.app.AppCompatActivity;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

public class ResultDialog extends Dialog {

    private final String message;
    private final Game game;
    public ResultDialog(@NonNull Context context, String message, Game game) {
        super(context);
        this.message = message;
        this.game = game;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result_dialog);


        TextView messageText = findViewById(R.id.messageText);
        Button startAgainButton = findViewById(R.id.startagain);
        messageText.setText(message);
        startAgainButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                game.restartMatch();
                dismiss();
            }
        });

    }
}