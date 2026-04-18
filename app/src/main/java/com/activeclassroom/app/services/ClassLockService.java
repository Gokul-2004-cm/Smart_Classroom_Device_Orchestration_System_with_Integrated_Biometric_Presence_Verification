package com.activeclassroom.app.services;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import androidx.core.app.NotificationCompat;
import com.activeclassroom.app.R;
import com.activeclassroom.app.activities.student.ClassLockActivity;

public class ClassLockService extends Service {

    private static final String CHANNEL_ID    = "ClassLockChannel";
    private static final int    NOTIFICATION_ID = 101;

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        createNotificationChannel();
        startForeground(NOTIFICATION_ID, buildNotification());
        return START_STICKY;
    }

    // ── Build the persistent notification ─────────────────────
    private Notification buildNotification() {
        // Tapping notification reopens ClassLockActivity
        Intent intent = new Intent(this, ClassLockActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT
                        | PendingIntent.FLAG_IMMUTABLE);

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("🔒 Class Lock Active")
                .setContentText("Stay in app to mark attendance")
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentIntent(pendingIntent)
                .setOngoing(true) // Cannot be dismissed
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .build();
    }

    // ── Create notification channel (Android 8+) ──────────────
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Class Lock",
                    NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription(
                    "Keeps class lock active in background");

            NotificationManager manager =
                    getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }
}