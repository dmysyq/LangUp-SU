package com.example.langup.presentation.ui.main;

import android.app.Application;
import android.content.Context;
import android.content.res.Configuration;

import com.example.langup.domain.utils.LocaleManager;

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
    }

}