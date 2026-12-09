package com.example.langup.data.local;

import android.content.Context;
import android.content.SharedPreferences;

import java.time.LocalDate;
import java.util.concurrent.TimeUnit;

/**
 * Remembers when the user last opened the app and keeps a simple daily streak
 * (number of consecutive days with at least one visit). Used by the home screen
 * and by the inactivity reminders.
 */
public final class ActivityTracker {
    private static final String PREFS = "langup_activity";
    private static final String KEY_LAST_OPEN = "last_open_ms";
    private static final String KEY_LAST_DAY = "last_day";
    private static final String KEY_STREAK = "streak";
    private static final String KEY_LAST_REMINDER = "last_reminder_ms";
    private static final String KEY_REMINDERS_ENABLED = "reminders_enabled";
    private static final String KEY_HOW_IT_WORKS_SEEN = "how_it_works_seen";

    private final SharedPreferences prefs;

    public ActivityTracker(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** Call whenever the user actively uses the app. */
    public void recordVisit() {
        long today = LocalDate.now().toEpochDay();
        long lastDay = prefs.getLong(KEY_LAST_DAY, Long.MIN_VALUE);
        int streak = prefs.getInt(KEY_STREAK, 0);

        if (lastDay != today) {
            streak = (lastDay == today - 1) ? streak + 1 : 1;
        } else if (streak == 0) {
            streak = 1;
        }

        prefs.edit()
                .putLong(KEY_LAST_OPEN, System.currentTimeMillis())
                .putLong(KEY_LAST_DAY, today)
                .putInt(KEY_STREAK, streak)
                .apply();
    }

    /** Current streak; 0 if the user skipped more than one day. */
    public int getStreak() {
        long today = LocalDate.now().toEpochDay();
        long lastDay = prefs.getLong(KEY_LAST_DAY, Long.MIN_VALUE);
        if (lastDay < today - 1) return 0;
        return prefs.getInt(KEY_STREAK, 0);
    }

    /** Streak that is still alive today but would be lost if the user does not come back. */
    public int getStreakAtRisk() {
        long today = LocalDate.now().toEpochDay();
        long lastDay = prefs.getLong(KEY_LAST_DAY, Long.MIN_VALUE);
        return lastDay == today - 1 ? prefs.getInt(KEY_STREAK, 0) : 0;
    }

    public long getLastOpenMillis() {
        return prefs.getLong(KEY_LAST_OPEN, 0);
    }

    /** Whole days since the last visit (0 if never opened). */
    public int getDaysInactive() {
        long last = getLastOpenMillis();
        if (last == 0) return 0;
        return (int) TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis() - last);
    }

    public long getLastReminderMillis() {
        return prefs.getLong(KEY_LAST_REMINDER, 0);
    }

    public void markReminderSent() {
        prefs.edit().putLong(KEY_LAST_REMINDER, System.currentTimeMillis()).apply();
    }

    public boolean areRemindersEnabled() {
        return prefs.getBoolean(KEY_REMINDERS_ENABLED, true);
    }

    public void setRemindersEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_REMINDERS_ENABLED, enabled).apply();
    }

    public boolean isHowItWorksSeen() {
        return prefs.getBoolean(KEY_HOW_IT_WORKS_SEEN, false);
    }

    public void setHowItWorksSeen() {
        prefs.edit().putBoolean(KEY_HOW_IT_WORKS_SEEN, true).apply();
    }
}
