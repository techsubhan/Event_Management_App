package com.example.event_management_app;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;

// Shows the event reminder notification one day before the event.
public class ReminderReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String title = intent.getStringExtra("title");
        String date = intent.getStringExtra("date");
        String time = intent.getStringExtra("time");
        String venue = intent.getStringExtra("venue");

        NotificationManager manager = (NotificationManager)
                context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null) return;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(new NotificationChannel(
                    "reminders", "Event reminders",
                    NotificationManager.IMPORTANCE_HIGH));
        }
        Intent open = new Intent(context, MyTicketsActivity.class);
        open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pending = PendingIntent.getActivity(context,
                (title == null ? 0 : title.hashCode()), open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(context, "reminders")
                        .setSmallIcon(R.drawable.ic_notifications)
                        .setContentTitle("Event reminder: " + title)
                        .setContentText(date + " at " + time + " · " + venue)
                        .setStyle(new NotificationCompat.BigTextStyle().bigText(
                                "Your event \"" + title + "\" is coming on "
                                        + date + " at " + time + ".\nVenue: " + venue
                                        + "\nKeep your QR ticket ready."))
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setContentIntent(pending)
                        .setAutoCancel(true);
        manager.notify(title == null ? 7 : title.hashCode(), builder.build());
    }
}
