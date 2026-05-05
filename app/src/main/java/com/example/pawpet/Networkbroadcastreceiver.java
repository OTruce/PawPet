package com.example.pawpet;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.widget.Toast;

public class Networkbroadcastreceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (isOnline(context)) {
            // Do something when connected to the internet
           // Toast.makeText(context, "You are online", Toast.LENGTH_SHORT).show();
        } else {
            // Do something when not connected to the internet
            Toast.makeText(context, "You seem to be offline :( " +
                    "Connect to the internet to continue using the application.", Toast.LENGTH_LONG).show();
        }
    }

    public boolean isOnline(Context context) {
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo netInfo = cm.getActiveNetworkInfo();
        return netInfo != null && netInfo.isConnectedOrConnecting();
    }
}

