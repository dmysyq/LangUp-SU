package com.example.langup.notifications;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.example.langup.R;
import com.example.langup.data.local.ActivityTracker;
import com.example.langup.presentation.ui.auth.StartupActivity;

/** Builds and shows the "come back and practise" notifications. */
public final class ReminderNotifier {
    public static final String CHANNEL_ID = "learning_reminders";
    private static final int NOTIFICATION_ID = 4201;

    private ReminderNotifier() {
    }

    public static void createChannel(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notif_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT);
        channel.setDescription(context.getString(R.string.notif_channel_desc));
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager != null) manager.createNotificationChannel(channel);
    }

    public static boolean canNotify(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return false;
        }
        return NotificationManagerCompat.from(context).areNotificationsEnabled();
    }

    /**
     * Picks a message that fits the situation — a streak about to be lost,
     * a long absence, or a friendly generic nudge — and shows it.
     *
     * @return true if the notification was posted.
     */
    public static boolean show(Context context, ActivityTracker tracker) {
        if (!canNotify(context)) return false;
        createChannel(context);

        int daysInactive = tracker.getDaysInactive();
        int streakAtRisk = tracker.getStreakAtRisk();

        String title;
        String text;
        if (streakAtRisk > 0) {
            title = context.getString(R.string.notif_title_2);
            text = context.getString(R.string.notif_text_2, streakAtRisk);
        } else if (daysInactive >= 3) {
            title = context.getString(R.string.notif_title_long);
            text = context.getString(R.string.notif_text_long, daysInactive);
        } else if (daysInactive % 2 == 0) {
            title = context.getString(R.string.notif_title_1);
            text = context.getString(R.string.notif_text_1);
        } else {
            title = context.getString(R.string.notif_title_3);
            text = context.getString(R.string.notif_text_3);
        }

        Intent open = new Intent(context, StartupActivity.class)
                .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pending = PendingIntent.getActivity(context, 0, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stat_langup)
                .setColor(ContextCompat.getColor(context, R.color.primary))
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(text))
                .setContentIntent(pending)
                .addAction(0, context.getString(R.string.notif_action), pending)
                .setAutoCancel(true)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, builder.build());
        } catch (SecurityException e) {
            return false;
        }
        tracker.markReminderSent();
        return true;
    }
}
