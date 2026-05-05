package com.example.pawpet;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.os.Build;
import com.squareup.picasso.Picasso;

import java.io.IOException;

public class ChatNotificationHelper {
    private static final String CHANNEL_ID = "chat_channel";
    private static final String CHANNEL_NAME = "Chat Notifications";
    private static final int NOTIFICATION_ID = 2; // Use a unique ID for chat notifications

    public static void createChatNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            channel.enableVibration(true);

            NotificationManager notificationManager = context.getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }

    public static void showChatNotification(Context context, String senderName, String chatMessage, String senderImage) {
        NotificationManager notificationManager = context.getSystemService(NotificationManager.class);

        Notification.Builder builder = null;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            builder = new Notification.Builder(context, CHANNEL_ID)
                    .setSmallIcon(R.drawable.paw_672675)
                    .setContentTitle(senderName)
                    .setContentText(chatMessage)
                    .setAutoCancel(true);

            // Load the sender's image using Picasso
            try {
                Bitmap senderImageBitmap = Picasso.get().load(senderImage).get();
                builder.setLargeIcon(senderImageBitmap);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        notificationManager.notify(NOTIFICATION_ID, builder.build());
    }
}

