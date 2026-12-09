package com.example.langup.presentation.base;

import android.content.Context;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.langup.R;
import com.example.langup.domain.utils.LocaleManager;
import com.example.langup.presentation.ui.main.MainActivity;

import java.util.Objects;

public abstract class BaseActivity extends AppCompatActivity {
    protected LocaleManager localeManager;
    protected Toolbar toolbar;

    @Override
    protected void attachBaseContext(Context newBase) {
        localeManager = LocaleManager.getInstance(newBase);
        Context context = LocaleManager.onAttach(newBase);
        super.attachBaseContext(context);
    }

    protected abstract int getLayoutResourceId();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        localeManager = LocaleManager.getInstance(this);
        setContentView(getLayoutResourceId());
        setupToolbar();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Every visible screen counts as activity (used for the streak and reminders).
        new com.example.langup.data.local.ActivityTracker(this).recordVisit();
        String currentLanguage = localeManager.getCurrentLanguage();
        if (!currentLanguage.equals(getResources().getConfiguration().locale.getLanguage())) {
            localeManager.forceLocaleUpdate(this);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    protected LocaleManager getLocaleManager() {
        return localeManager;
    }

    protected void updateLocale(String language) {
        localeManager.setLocale(language);
        recreate();
    }

    private void setupToolbar() {
        toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
        }
    }
} 