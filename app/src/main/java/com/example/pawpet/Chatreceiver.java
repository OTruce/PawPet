package com.example.pawpet;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class Chatreceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String senderName = intent.getStringExtra("firstname");
        String message = intent.getStringExtra("message");
        String senderImage = intent.getStringExtra("profilepicture");



        // Modify the notification message to include the pet's name
        String notificationMessage = message;

        ChatNotificationHelper.createChatNotificationChannel(context);
        ChatNotificationHelper.showChatNotification(context, senderName, notificationMessage, senderImage);
    }
}
