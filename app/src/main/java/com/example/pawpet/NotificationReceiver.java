package com.example.pawpet;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class NotificationReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String title = intent.getStringExtra("title");
        String nextDueDate = intent.getStringExtra("nextDueDate");

        // Retrieve the pet's name from the intent
        String petName = intent.getStringExtra("petname");

        // Modify the notification message to include the pet's name
        String notificationMessage = "Next Due Date for " + petName + ": " + nextDueDate;

        NotificationHelper.createNotificationChannel(context);
        NotificationHelper.showNotification(context, title, notificationMessage);
    }
}
