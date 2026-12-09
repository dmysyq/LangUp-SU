package com.example.langup.presentation.ui.main;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.langup.R;
import com.example.langup.data.local.ActivityTracker;
import com.example.langup.data.local.JsonLoader;
import com.example.langup.data.repository.SubscriptionManager;
import com.example.langup.domain.model.Series;
import com.example.langup.domain.model.Subscription;
import com.example.langup.presentation.adapter.SeriesAdapter;
import com.example.langup.presentation.base.BaseActivity;
import com.example.langup.presentation.ui.auth.WelcomeActivity;
import com.example.langup.presentation.ui.dialogs.SearchFilterDialog;
import com.example.langup.presentation.ui.level.LevelSelectionActivity;
import com.example.langup.presentation.ui.premium.SubscribeActivity;
import com.example.langup.presentation.ui.profile.SettingsActivity;
import com.example.langup.presentation.ui.profile.UserProfileActivity;
import com.example.langup.presentation.util.Anim;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Home screen: greeting + streak, a short "how it works" hint, the language
 * the user is learning and the grid of scenes to study.
 */
public class MainActivity extends BaseActivity implements SeriesAdapter.OnSeriesClickListener,
        SearchFilterDialog.OnSearchFilterListener {
    private static final String TAG = "MainActivity";
    private static final int REQUEST_SUBSCRIBE = 102;
    private static final int REQUEST_NOTIFICATIONS = 103;
    private static final String PREF_ASKED_NOTIFICATIONS = "asked_notifications";

    private static final String[] LANG_CODES = {"en", "es", "fr", "ru", "kk"};
    private static final int[] LANG_NAMES = {R.string.lang_name_en, R.string.lang_name_es,
            R.string.lang_name_fr, R.string.lang_name_ru, R.string.lang_name_kk};
    private static final int[] LANG_FLAGS = {R.drawable.ic_flag_us, R.drawable.ic_flag_es,
            R.drawable.ic_flag_fr, R.drawable.ic_flag_ru, R.drawable.ic_flag_kk};

    private SeriesAdapter adapter;
    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private TextView sceneCount;
    private TextView emptyText;
    private MaterialButton filterButton;
    private BottomNavigationView bottomNav;
    private ActivityTracker tracker;
    private SubscriptionManager subscriptionManager;

    private List<Series> allSeries = new ArrayList<>();
    private int selectedDifficulty = 0;
    private String selectedAccent = "";
    private String selectedSource = "";
    private String currentLanguage = "en";

    @Override
    protected int getLayoutResourceId() {
        return R.layout.activity_main;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            startActivity(new Intent(this, WelcomeActivity.class));
            finish();
            return;
        }

        tracker = new ActivityTracker(this);
        subscriptionManager = new SubscriptionManager(this);

        initializeViews();
        setupHeader();
        setupLanguageChips();
        setupNavigation();
        loadSeries();
        maybeAskForNotifications();

        if (savedInstanceState == null) {
            Anim.staggerChildren(findViewById(R.id.header), 60, 70);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (bottomNav != null) {
            bottomNav.getMenu().findItem(R.id.nav_home).setChecked(true);
        }
        updateStreak();
    }

    private void initializeViews() {
        recyclerView = findViewById(R.id.recyclerView);
        progressBar = findViewById(R.id.progressBar);
        sceneCount = findViewById(R.id.sceneCount);
        emptyText = findViewById(R.id.emptyText);
        filterButton = findViewById(R.id.filterButton);
        bottomNav = findViewById(R.id.bottomNav);

        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        adapter = new SeriesAdapter(new ArrayList<>(), this);
        recyclerView.setAdapter(adapter);

        filterButton.setOnClickListener(v -> showSearchFilterDialog());
    }

    private void setupHeader() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        String name = null;
        if (user != null) {
            name = user.getDisplayName();
            if (TextUtils.isEmpty(name) && user.getEmail() != null) {
                // "aruzhan.k@mail.com" -> "Aruzhan"
                String local = user.getEmail().split("@")[0].split("[._+\\-]")[0];
                name = local.isEmpty() ? null
                        : Character.toUpperCase(local.charAt(0)) + local.substring(1);
            }
        }
        TextView greeting = findViewById(R.id.greetingText);
        if (!TextUtils.isEmpty(name)) {
            String firstName = name.trim().split("\\s+")[0];
            greeting.setText(getString(R.string.home_greeting, firstName));
        }

        View howCard = findViewById(R.id.howItWorksCard);
        if (tracker.isHowItWorksSeen()) {
            howCard.setVisibility(View.GONE);
        }
        findViewById(R.id.howItWorksDismiss).setOnClickListener(v -> {
            tracker.setHowItWorksSeen();
            howCard.animate().alpha(0f).translationY(-howCard.getHeight() / 4f).setDuration(220)
                    .withEndAction(() -> howCard.setVisibility(View.GONE)).start();
        });

        findViewById(R.id.streakPill).setOnClickListener(v -> Anim.pulse(v));
    }

    private void updateStreak() {
        if (tracker == null) return;
        TextView streakText = findViewById(R.id.streakText);
        Anim.countUp(streakText, tracker.getStreak(), "%d");
        Anim.pulse(findViewById(R.id.streakIcon));
    }

    private void setupLanguageChips() {
        ChipGroup group = findViewById(R.id.languageChips);
        for (int i = 0; i < LANG_CODES.length; i++) {
            Chip chip = new Chip(this);
            chip.setId(View.generateViewId());
            chip.setTag(LANG_CODES[i]);
            chip.setText(LANG_NAMES[i]);
            chip.setCheckable(true);
            chip.setChipIconResource(LANG_FLAGS[i]);
            chip.setChipIconVisible(true);
            chip.setChipIconTint(null);
            chip.setChipIconSize(getResources().getDisplayMetrics().density * 18);
            chip.setIconStartPadding(getResources().getDisplayMetrics().density * 6);
            group.addView(chip, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            if (LANG_CODES[i].equals(currentLanguage)) {
                chip.setChecked(true);
            }
        }
        group.setOnCheckedStateChangeListener((g, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            Chip chip = g.findViewById(checkedIds.get(0));
            currentLanguage = (String) chip.getTag();
            if (!"en".equals(currentLanguage)) {
                selectedDifficulty = 0;
                selectedAccent = "";
                selectedSource = "";
            }
            updateFilterButtonState();
            applyFilters();
        });
        updateFilterButtonState();
    }

    private void setupNavigation() {
        bottomNav.setSelectedItemId(R.id.nav_home);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_profile) {
                startActivity(new Intent(this, UserProfileActivity.class));
                return false;
            } else if (id == R.id.nav_settings) {
                startActivity(new Intent(this, SettingsActivity.class));
                return false;
            }
            recyclerView.smoothScrollToPosition(0);
            return true;
        });
        bottomNav.setOnItemReselectedListener(item -> recyclerView.smoothScrollToPosition(0));
    }

    private void updateFilterButtonState() {
        boolean isEnglish = "en".equals(currentLanguage);
        filterButton.setVisibility(isEnglish ? View.VISIBLE : View.GONE);
    }

    private void loadSeries() {
        progressBar.setVisibility(View.VISIBLE);

        JsonLoader jsonLoader = new JsonLoader(this);
        jsonLoader.loadSeries(new JsonLoader.SeriesCallback() {
            @Override
            public void onSuccess(List<Series> series) {
                if (isFinishing() || isDestroyed()) return;
                allSeries = series;
                Log.d(TAG, "Loaded " + series.size() + " series");
                applyFilters();
                progressBar.setVisibility(View.GONE);
            }

            @Override
            public void onError(String error) {
                if (isFinishing() || isDestroyed()) return;
                Log.e(TAG, "Error loading series: " + error);
                Toast.makeText(MainActivity.this, R.string.error_loading_series, Toast.LENGTH_SHORT).show();
                progressBar.setVisibility(View.GONE);
            }
        });
    }

    private void applyFilters() {
        boolean isEnglish = "en".equals(currentLanguage);
        List<Series> filtered = allSeries.stream()
                .filter(series -> {
                    String lang = series.getMetadata().getLang();
                    if (lang == null || !lang.equals(currentLanguage)) return false;
                    if (!isEnglish) return true;
                    return (selectedDifficulty == 0 || series.getMetadata().getDifficulty() == selectedDifficulty)
                            && (selectedAccent.isEmpty() || selectedAccent.equals(series.getMetadata().getAccent()))
                            && (selectedSource.isEmpty() || selectedSource.equals(series.getMetadata().getSource()));
                })
                .collect(Collectors.toList());

        adapter.updateSeries(filtered);
        recyclerView.scheduleLayoutAnimation();
        sceneCount.setText(getString(R.string.home_scene_count, filtered.size()));
        emptyText.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);

        boolean filtersActive = selectedDifficulty != 0 || !selectedAccent.isEmpty() || !selectedSource.isEmpty();
        filterButton.setIconTintResource(filtersActive ? R.color.accent_dark : R.color.on_primary_container);
    }

    private void showSearchFilterDialog() {
        SearchFilterDialog dialog = new SearchFilterDialog(this, this);
        dialog.show();
        Objects.requireNonNull(dialog.getWindow()).setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private void maybeAskForNotifications() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return;
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED) return;
        SharedPreferences prefs = getSharedPreferences("langup_activity", MODE_PRIVATE);
        if (prefs.getBoolean(PREF_ASKED_NOTIFICATIONS, false)) return;
        prefs.edit().putBoolean(PREF_ASKED_NOTIFICATIONS, true).apply();
        requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQUEST_NOTIFICATIONS);
    }

    @Override
    public void onSeriesClick(Series series) {
        if (series.getMetadata().isPremium()) {
            subscriptionManager.checkSubscription(new SubscriptionManager.SubscriptionCallback() {
                @Override
                public void onSuccess(Subscription subscription) {
                    startSeriesActivity(series);
                }

                @Override
                public void onError(String error) {
                    Toast.makeText(MainActivity.this, R.string.premium_content_requires_subscription,
                            Toast.LENGTH_SHORT).show();
                    openSubscribeActivity();
                }
            });
        } else {
            startSeriesActivity(series);
        }
    }

    private void startSeriesActivity(Series series) {
        Intent intent = new Intent(this, LevelSelectionActivity.class);
        intent.putExtra("series_id", series.getId());
        intent.putExtra("title", series.getMetadata().getTitle());
        intent.putExtra("description", series.getMetadata().getDescription());
        intent.putExtra("difficulty", series.getMetadata().getDifficulty());
        intent.putExtra("accent", series.getMetadata().getAccent());
        intent.putExtra("video_url", series.getMetadata().getVideoUrl());
        intent.putExtra("image_url", series.getMetadata().getImageUrl());
        intent.putExtra("source", series.getMetadata().getSource());

        String transcript = "";
        if (series.getContent() != null && series.getContent().getTranscript() != null) {
            transcript = series.getContent().getTranscript().getFull();
        }
        intent.putExtra("transcript", transcript);

        if (series.getContent() != null) {
            intent.putExtra("vocabulary", new Gson().toJson(series.getContent().getVocabulary()));
            intent.putExtra("questions", new Gson().toJson(series.getContent().getQuestions()));
            intent.putExtra("grammar", new Gson().toJson(series.getContent().getGrammar()));
        } else {
            intent.putExtra("vocabulary", "[]");
            intent.putExtra("questions", "[]");
            intent.putExtra("grammar", "[]");
        }
        startActivity(intent);
    }

    private void openSubscribeActivity() {
        Intent intent = new Intent(this, SubscribeActivity.class);
        startActivityForResult(intent, REQUEST_SUBSCRIBE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_SUBSCRIBE && resultCode == RESULT_OK) {
            Log.d(TAG, "Subscription successful, returning from SubscribeActivity");
        }
    }

    @Override
    public void onSearchFilter(int difficultyLevel, String accent, String source) {
        selectedDifficulty = difficultyLevel;
        selectedAccent = accent;
        selectedSource = source;
        applyFilters();
    }

    @Override
    public void onResetFilters() {
        selectedDifficulty = 0;
        selectedAccent = "";
        selectedSource = "";
        applyFilters();
    }
}
