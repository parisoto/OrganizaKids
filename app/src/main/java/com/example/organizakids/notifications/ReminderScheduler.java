package com.example.organizakids.notifications;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import com.example.organizakids.data.Task;

import java.util.Calendar;

public class ReminderScheduler {

    private static PendingIntent createPI(Context ctx, Task task) {
        Intent i = new Intent(ctx, NotificationReceiver.class);
        i.putExtra(NotificationReceiver.EXTRA_TITLE, task.title);
        i.putExtra(NotificationReceiver.EXTRA_DESC, task.description);
        int reqCode = (int) (task.id ^ System.currentTimeMillis());
        return PendingIntent.getBroadcast(
                ctx,
                reqCode,
                i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
    }

    public static void scheduleDaily(Context ctx, Task task) {
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        cal.set(Calendar.HOUR_OF_DAY, task.hour);
        cal.set(Calendar.MINUTE, task.minute); // <<< cuidado: MINUTE

        if (cal.getTimeInMillis() <= System.currentTimeMillis()) {
            cal.add(Calendar.DAY_OF_YEAR, 1);
        }
        am.setRepeating(
                AlarmManager.RTC_WAKEUP,
                cal.getTimeInMillis(),
                AlarmManager.INTERVAL_DAY,
                createPI(ctx, task)
        );
    }

    public static void scheduleWeekly(Context ctx, Task task) {
        if (task.weeklyDayOfWeek == null) return;

        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        cal.set(Calendar.HOUR_OF_DAY, task.hour);
        cal.set(Calendar.MINUTE, task.minute);

        int todayDow = cal.get(Calendar.DAY_OF_WEEK);
        int targetDow = task.weeklyDayOfWeek;

        int diff = targetDow - todayDow;
        if (diff < 0 || (diff == 0 && cal.getTimeInMillis() <= System.currentTimeMillis())) {
            diff += 7;
        }
        cal.add(Calendar.DAY_OF_YEAR, diff);

        am.setRepeating(
                AlarmManager.RTC_WAKEUP,
                cal.getTimeInMillis(),
                AlarmManager.INTERVAL_DAY * 7,
                createPI(ctx, task)
        );
    }

    public static void scheduleSpecificDate(Context ctx, Task task, long dateMillisAtMidnight) {
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);

        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(dateMillisAtMidnight);
        cal.set(Calendar.HOUR_OF_DAY, task.hour);
        cal.set(Calendar.MINUTE, task.minute);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);

        if (cal.getTimeInMillis() <= System.currentTimeMillis()) return;

        am.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                cal.getTimeInMillis(),
                createPI(ctx, task)
        );
    }
}
