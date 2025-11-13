package com.example.songrehearsalplanner.utils;

import com.example.songrehearsalplanner.models.RehearsalPlan;
import com.example.songrehearsalplanner.receivers.RehearsalNotificationReceiver;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Helper class for scheduling rehearsal notifications.
 */
public class NotificationHelper {

    /**
     * Schedule a notification for a rehearsal plan.
     * Notification will be triggered 1 hour before the rehearsal date at 9:00 AM.
     */
    public static void scheduleRehearsalNotification(Context context, RehearsalPlan plan) {
        if (plan == null || plan.getDate() == null) {
            return;
        }

        try {
            // Parse the plan date
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date planDate = dateFormat.parse(plan.getDate());
            
            if (planDate == null) {
                return;
            }

            // Set notification time to 9:00 AM on the rehearsal date
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(planDate);
            calendar.set(Calendar.HOUR_OF_DAY, 9);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);

            // Only schedule if the time is in the future
            if (calendar.getTimeInMillis() > System.currentTimeMillis()) {
                scheduleNotification(context, plan, calendar.getTimeInMillis());
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }
    }

    private static void scheduleNotification(Context context, RehearsalPlan plan, long triggerTime) {
        Intent intent = new Intent(context, RehearsalNotificationReceiver.class);
        intent.putExtra("plan_name", plan.getName());
        intent.putExtra("plan_date", plan.getDate());
        intent.putExtra("plan_id", plan.getId());

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                (int) plan.getId(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        
        if (alarmManager != null) {
            try {
                // Check if we can schedule exact alarms (Android 12+)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (alarmManager.canScheduleExactAlarms()) {
                        scheduleExactAlarm(alarmManager, triggerTime, pendingIntent);
                    } else {
                        // Fallback to inexact alarm if permission not granted
                        alarmManager.set(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
                    }
                } else {
                    scheduleExactAlarm(alarmManager, triggerTime, pendingIntent);
                }
            } catch (SecurityException e) {
                // Handle SecurityException - fallback to inexact alarm
                e.printStackTrace();
                try {
                    alarmManager.set(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        }
    }

    private static void scheduleExactAlarm(AlarmManager alarmManager, long triggerTime, PendingIntent pendingIntent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
            );
        } else {
            alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
            );
        }
    }

    /**
     * Cancel a scheduled notification for a rehearsal plan.
     */
    public static void cancelRehearsalNotification(Context context, long planId) {
        Intent intent = new Intent(context, RehearsalNotificationReceiver.class);
        
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                (int) planId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        
        if (alarmManager != null) {
            alarmManager.cancel(pendingIntent);
        }
    }
}
