package com.dayora.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Locale;

public final class ReminderScheduler {
    private ReminderScheduler() {}

    public static void schedule(Context context, long taskId, long userId, String title, String date, String time) {
        cancel(context, taskId, userId);
        if (date == null || date.isEmpty() || time == null || time.isEmpty()) return;
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US);
        format.setLenient(false);
        final long at;
        try { at = format.parse(date + " " + time).getTime(); }
        catch (ParseException | NullPointerException error) { return; }
        if (at <= System.currentTimeMillis()) return;
        AlarmManager alarms = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarms == null) return;
        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.putExtra("task_id", taskId);
        intent.putExtra("user_id", userId);
        PendingIntent pending = PendingIntent.getBroadcast(context, requestCode(taskId, userId), intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending);
    }

    public static void cancel(Context context, long taskId, long userId) {
        AlarmManager alarms = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarms == null) return;
        Intent intent = new Intent(context, ReminderReceiver.class);
        PendingIntent pending = PendingIntent.getBroadcast(context, requestCode(taskId, userId), intent,
                PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE);
        if (pending != null) { alarms.cancel(pending); pending.cancel(); }
    }

    private static int requestCode(long taskId, long userId) { return (int) (31 * userId + taskId); }
}
