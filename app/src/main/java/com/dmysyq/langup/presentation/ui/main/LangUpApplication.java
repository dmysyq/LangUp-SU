package com.dmysyq.langup.presentation.ui.main;

import android.app.Application;
import android.content.Context;
import android.content.res.Configuration;

import com.dmysyq.langup.data.local.ActivityTracker;
import com.dmysyq.langup.domain.utils.LocaleManager;
import com.dmysyq.langup.notifications.ReminderNotifier;
import com.dmysyq.langup.notifications.ReminderScheduler;

public class LangUpApplication extends Application {

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleManager.onAttach(base));
    }

    @Override
    public void onCreate() {
        super.onCreate();

        LocaleManager localeManager = LocaleManager.getInstance(this);

        Configuration configuration = getResources().getConfiguration();
        configuration.setLocale(localeManager.getCurrentLocale());
        getResources().updateConfiguration(configuration, getResources().getDisplayMetrics());

        // Inactivity reminders ("we miss you" notifications)
        ReminderNotifier.createChannel(this);
        if (new ActivityTracker(this).areRemindersEnabled()) {
            ReminderScheduler.schedule(this);
        }
    }
}
