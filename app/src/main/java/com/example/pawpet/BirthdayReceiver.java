package com.example.pawpet;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class BirthdayReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String title = intent.getStringExtra("title");

        // Retrieve the pet's name from the intent
        String user = intent.getStringExtra("firstname");

        // Modify the notification message to include the pet's name
        String notificationMessage = "🎉 Happy Birthday" + user +"!" + "🎂"+ "May your day be filled with love, laughter, and unforgettable moments! 🎂";

        Birthdaynotificationhelper.createNotificationChannel(context);
        Birthdaynotificationhelper.showNotification(context, title, notificationMessage);
    }
}
