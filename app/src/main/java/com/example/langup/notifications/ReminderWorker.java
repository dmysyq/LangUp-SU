package com.example.langup.notifications;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.example.langup.data.local.ActivityTracker;

import java.time.LocalTime;
import java.util.concurrent.TimeUnit;

/**
 * Runs periodically in the background. If the user has not opened the app for
 * {@link #INACTIVITY_HOURS} hours, it shows a friendly reminder — at most once
 * every {@link #MIN_HOURS_BETWEEN_REMINDERS} hours and never at night.
 */
public class ReminderWorker extends Worker {
    static final long INACTIVITY_HOURS = 22;
    static final long MIN_HOURS_BETWEEN_REMINDERS = 20;
    private static final int QUIET_FROM_HOUR = 22;
    private static final int QUIET_UNTIL_HOUR = 9;

    public ReminderWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context context = getApplicationContext();
        ActivityTracker tracker = new ActivityTracker(context);

        if (!tracker.areRemindersEnabled()) return Result.success();
        if (isQuietHours()) return Result.success();

        long now = System.currentTimeMillis();
        long lastOpen = tracker.getLastOpenMillis();
        if (lastOpen == 0) return Result.success();

        boolean inactiveLongEnough = now - lastOpen >= TimeUnit.HOURS.toMillis(INACTIVITY_HOURS);
        boolean notSpamming = now - tracker.getLastReminderMillis()
                >= TimeUnit.HOURS.toMillis(MIN_HOURS_BETWEEN_REMINDERS);

        if (inactiveLongEnough && notSpamming) {
            ReminderNotifier.show(context, tracker);
        }
        return Result.success();
    }

    private static boolean isQuietHours() {
        int hour = LocalTime.now().getHour();
        return hour >= QUIET_FROM_HOUR || hour < QUIET_UNTIL_HOUR;
    }
}
