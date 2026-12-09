package com.example.langup.notifications;

import android.content.Context;

import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import java.util.concurrent.TimeUnit;

/** Schedules / cancels the periodic inactivity check. */
public final class ReminderScheduler {
    private static final String WORK_NAME = "langup_inactivity_reminder";

    private ReminderScheduler() {
    }

    /**
     * Starts the background check that runs about every 3 hours (with a 30-minute window).
     * ReminderWorker decides whether a reminder is actually needed.
     * KEEP means calling this again does not restart an already scheduled check.
     */
    public static void schedule(Context context) {
        PeriodicWorkRequest request = new PeriodicWorkRequest.Builder(
                ReminderWorker.class, 3, TimeUnit.HOURS, 30, TimeUnit.MINUTES)
                .build();
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, request);
    }

    /** Stops the background check, e.g. when the user turns reminders off in Settings. */
    public static void cancel(Context context) {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME);
    }
}
