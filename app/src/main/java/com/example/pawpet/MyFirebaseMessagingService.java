package com.example.pawpet;

import android.app.PendingIntent;
import android.content.pm.PackageManager;
import android.content.Intent;
import android.widget.RemoteViews;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.squareup.picasso.Picasso;

public class MyFirebaseMessagingService extends FirebaseMessagingService {

    @Override
    public void onMessageReceived(@NonNull RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);

        if (remoteMessage.getNotification() != null) {
            // Check if it's a general notification (like deworming date) and handle it
            String title = remoteMessage.getNotification().getTitle();
            String msg = remoteMessage.getNotification().getBody();
            getFirebaseMessage(title, msg);
        } else {
            // Handle chat messages
            // Extract the chat message data and process it
            String chatMessage = remoteMessage.getData().get("message");
            String senderName = remoteMessage.getData().get("senderName");
            String senderImage = remoteMessage.getData().get("senderImage");
            // Handle the chat message data and display a chat notification
            handleChatMessage(senderName, chatMessage, senderImage);
        }
    }

    public void getFirebaseMessage(String title, String msg) {
        // Handle general notifications here, like deworming dates
        // You can keep your existing code for general notifications.
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, "myFirebaseChannel")
                .setSmallIcon(R.drawable.paw_672675)
                .setContentTitle(title)
                .setContentText(msg)
                .setAutoCancel(true);

        NotificationManagerCompat manager = NotificationManagerCompat.from(this);
        if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            // Handle permissions if needed
        }
        manager.notify(101, builder.build());
    }

    public void handleChatMessage(String senderName, String chatMessage, String senderImage) {
        // Handle chat messages here
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, "chatChannel");

        // Create the chat notification channel
        ChatNotificationHelper.createChatNotificationChannel(this);

        // Load the sender's image using Picasso
        RemoteViews remoteViews = new RemoteViews(getPackageName(), R.layout.custom_chat_notification_layout);
        remoteViews.setTextViewText(R.id.senderName, senderName);
        remoteViews.setTextViewText(R.id.chatMessage, chatMessage);

        builder.setCustomContentView(remoteViews);

        // Set other notification properties
        builder.setSmallIcon(R.drawable.paw_672675)
                .setAutoCancel(true);

        // Load the sender's image using Picasso and set it in the custom layout
        Picasso.get()
                .load(senderImage)
                .into(remoteViews, R.id.senderImage, 102, builder.build());

        // You can also create a PendingIntent to open the chat screen
        Intent chatIntent = new Intent(this, Opened_chat.class);
        PendingIntent chatPendingIntent = PendingIntent.getActivity(this, 0, chatIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        builder.setContentIntent(chatPendingIntent);

        // Show the chat notification using the ChatNotificationHelper
        ChatNotificationHelper.showChatNotification(this, senderName, chatMessage, senderImage);

        NotificationManagerCompat manager = NotificationManagerCompat.from(this);
        if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            // Handle permissions if needed
        }
        manager.notify(102, builder.build());
    }
}
