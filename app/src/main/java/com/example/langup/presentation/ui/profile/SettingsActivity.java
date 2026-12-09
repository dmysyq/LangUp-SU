package com.example.langup.presentation.ui.profile;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.widget.SwitchCompat;

import com.example.langup.data.local.ActivityTracker;
import com.example.langup.notifications.ReminderNotifier;
import com.example.langup.notifications.ReminderScheduler;
import com.example.langup.presentation.util.Anim;

import com.example.langup.R;
import com.example.langup.presentation.base.BaseActivity;
import com.example.langup.presentation.adapter.LanguageSpinnerAdapter;
import com.example.langup.domain.utils.LocaleManager;

public class SettingsActivity extends BaseActivity {
    private SharedPreferences preferences;
    private SwitchCompat soundEffectsSwitch;
    private SwitchCompat vibrationSwitch;
    private Spinner languageSpinner;
    private ImageButton backButton;
    private View aboutAuthorsButton;
    private SwitchCompat remindersSwitch;
    private ActivityTracker tracker;
    private Button saveButton;
    private LocaleManager localeManager;

    @Override
    protected int getLayoutResourceId() {
        return R.layout.activity_settings;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        preferences = getSharedPreferences("LangUpSettings", MODE_PRIVATE);
        localeManager = new LocaleManager();
        tracker = new ActivityTracker(this);
        initializeViews();
        setupSpinner();
        loadSettings();
        setupListeners();
        setupReminders();

        if (savedInstanceState == null) {
            Anim.staggerChildren(findViewById(R.id.settingsContent), 40, 60);
        }
    }

    private void initializeViews() {
        soundEffectsSwitch = findViewById(R.id.soundEffectsSwitch);
        vibrationSwitch = findViewById(R.id.vibrationSwitch);
        languageSpinner = findViewById(R.id.languageSpinner);
        backButton = findViewById(R.id.backButton);
        aboutAuthorsButton = findViewById(R.id.aboutAuthorsButton);
        saveButton = findViewById(R.id.saveButton);
    }

    private void setupSpinner() {
        String[] languages = getResources().getStringArray(R.array.languages);
        LanguageSpinnerAdapter adapter = new LanguageSpinnerAdapter(this, java.util.Arrays.asList(languages));
        languageSpinner.setAdapter(adapter);
    }

    private void loadSettings() {
        soundEffectsSwitch.setChecked(preferences.getBoolean("sound_effects", true));
        vibrationSwitch.setChecked(preferences.getBoolean("vibration", true));
        
        // The interface language lives in LocaleManager; show that one, not a stale copy.
        String currentLanguage = LocaleManager.getInstance(this).getCurrentLanguage();
        if (currentLanguage == null) currentLanguage = preferences.getString("language", "en");
        int position = 0;
        
        switch (currentLanguage) {
            case "ru":
                position = 1;
                break;
            case "fr":
                position = 2;
                break;
            case "es":
                position = 3;
                break;
            case "kk":
                position = 4;
                break;
        }
        
        languageSpinner.setSelection(position);
    }

    private void setupListeners() {
        backButton.setOnClickListener(v -> onBackPressed());
        aboutAuthorsButton.setOnClickListener(v ->
                startActivity(new Intent(SettingsActivity.this, AboutAuthorsActivity.class)));
        saveButton.setOnClickListener(v -> saveSettings());
    }

    private void setupReminders() {
        remindersSwitch = findViewById(R.id.remindersSwitch);
        remindersSwitch.setChecked(tracker.areRemindersEnabled());
        remindersSwitch.setOnCheckedChangeListener((button, checked) -> {
            tracker.setRemindersEnabled(checked);
            if (checked) {
                ReminderScheduler.schedule(this);
            } else {
                ReminderScheduler.cancel(this);
            }
        });

        findViewById(R.id.testReminderButton).setOnClickListener(v -> {
            if (ReminderNotifier.show(this, tracker)) {
                Toast.makeText(this, R.string.reminder_sent, Toast.LENGTH_SHORT).show();
            } else {
                Anim.shake(v);
                Toast.makeText(this, R.string.notif_permission_denied, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void saveSettings() {
        SharedPreferences.Editor editor = preferences.edit();

        editor.putBoolean("sound_effects", soundEffectsSwitch.isChecked());

        editor.putBoolean("vibration", vibrationSwitch.isChecked());

        String languageCode;
        switch (languageSpinner.getSelectedItemPosition()) {
            case 1:
                languageCode = "ru";
                break;
            case 2:
                languageCode = "fr"; // французский
                break;
            case 3:
                languageCode = "es"; // испанский
                break;
            case 4:
                languageCode = "kk"; // казахский
                break;
            default:
                languageCode = "en";
                break;
        }
        editor.putString("language", languageCode);
        super.updateLocale(languageCode);

        editor.apply();
        Toast.makeText(this, R.string.settings_saved, Toast.LENGTH_SHORT).show();
    }
}
