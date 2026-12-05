package com.dayora.app;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import com.dayora.app.data.DayoraDatabase;

public final class ReminderReceiver extends BroadcastReceiver {
    private static final String CHANNEL_ID = "dayora_task_reminders";

    @Override public void onReceive(Context context, Intent intent) {
        long taskId = intent.getLongExtra("task_id", -1);
        long userId = intent.getLongExtra("user_id", -1);
        if (taskId < 1 || userId < 1) return;
        if (!context.getSharedPreferences("dayora_settings", Context.MODE_PRIVATE).getBoolean("notifications_enabled", true)) return;
        DayoraDatabase database = new DayoraDatabase(context);
        database.setActiveUserId(userId);
        DayoraDatabase.Task task = database.taskById(taskId);
        database.close();
        if (task == null || task.completed) return;
        if (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return;
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null) return;
        if (Build.VERSION.SDK_INT >= 26) manager.createNotificationChannel(new NotificationChannel(CHANNEL_ID, "Task reminders", NotificationManager.IMPORTANCE_DEFAULT));
        android.app.PendingIntent openApp = android.app.PendingIntent.getActivity(context, 0,
                context.getPackageManager().getLaunchIntentForPackage(context.getPackageName()),
                android.app.PendingIntent.FLAG_UPDATE_CURRENT | android.app.PendingIntent.FLAG_IMMUTABLE);
        NotificationCompat.Builder notification = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.logo_circle)
                .setContentTitle("Dayora task reminder")
                .setContentText(task.title)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(task.title))
                .setContentIntent(openApp)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);
        manager.notify((int) (31 * userId + taskId), notification.build());
    }
}
