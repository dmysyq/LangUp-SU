package com.example.langup.presentation.ui.level;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.example.langup.R;
import com.example.langup.presentation.base.BaseActivity;
import com.example.langup.presentation.ui.grammar.GrammarActivity;
import com.example.langup.presentation.ui.questions.QuestionsActivity;
import com.example.langup.presentation.ui.transcript.TranscriptActivity;
import com.example.langup.presentation.ui.vocabulary.VocabularyActivity;
import com.example.langup.presentation.util.Anim;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

/**
 * Scene screen: shows what the scene is, tells the user exactly what to do
 * (1. watch the video, 2. do the exercises) and lists the exercises as clear cards.
 */
public class LevelSelectionActivity extends BaseActivity {
    private static final String[] CEFR = {"A1", "A2", "B1", "B2", "C1", "C2"};

    private String seriesId;
    private String title;

    @Override
    protected int getLayoutResourceId() {
        return R.layout.activity_level_selection;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Intent in = getIntent();
        seriesId = in.getStringExtra("series_id");
        title = in.getStringExtra("title");
        String description = in.getStringExtra("description");
        int difficulty = in.getIntExtra("difficulty", 0);
        String accent = in.getStringExtra("accent");
        String source = in.getStringExtra("source");
        String imageUrl = in.getStringExtra("image_url");
        String videoUrl = in.getStringExtra("video_url");
        String grammarJson = in.getStringExtra("grammar");
        String vocabularyJson = in.getStringExtra("vocabulary");
        String questionsJson = in.getStringExtra("questions");
        String transcript = in.getStringExtra("transcript");

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.scene);
        }

        ((TextView) findViewById(R.id.titleTextView)).setText(title != null ? title : "");
        setTextOrHide(R.id.descriptionTextView, description);
        String level = difficulty >= 1 && difficulty <= CEFR.length ? CEFR[difficulty - 1] : String.valueOf(difficulty);
        ((TextView) findViewById(R.id.difficultyTextView)).setText(getString(R.string.level_chip, level));
        setTextOrHide(R.id.accentTextView, accent);
        setTextOrHide(R.id.sourceTextView, source);

        ImageView banner = findViewById(R.id.bannerImage);
        if (!TextUtils.isEmpty(imageUrl)) {
            Glide.with(this)
                    .load("file:///android_asset/banner/" + imageUrl + ".png")
                    .centerCrop()
                    .transition(DrawableTransitionOptions.withCrossFade(300))
                    .into(banner);
        } else {
            findViewById(R.id.bannerCard).setVisibility(View.GONE);
        }

        View watchButton = findViewById(R.id.watchVideoButton);
        if (!TextUtils.isEmpty(videoUrl)) {
            ((TextView) findViewById(R.id.videoUrlTextView)).setText(videoUrl);
            watchButton.setOnClickListener(v -> openVideo(videoUrl));
        } else {
            watchButton.setVisibility(View.GONE);
        }

        setupExercise(R.id.vocabularyButton, R.drawable.ic_book, R.color.tile_vocab, R.color.tile_vocab_icon,
                R.string.vocabulary, R.string.exercise_vocab_desc, count(vocabularyJson, false),
                () -> open(VocabularyActivity.class, "vocabulary", vocabularyJson));
        setupExercise(R.id.questionsButton, R.drawable.ic_quiz, R.color.tile_questions, R.color.tile_questions_icon,
                R.string.questions, R.string.exercise_questions_desc, count(questionsJson, false),
                () -> open(QuestionsActivity.class, "questions", questionsJson));
        setupExercise(R.id.grammarButton, R.drawable.ic_spellcheck, R.color.tile_grammar, R.color.tile_grammar_icon,
                R.string.grammar, R.string.exercise_grammar_desc, count(grammarJson, true),
                () -> open(GrammarActivity.class, "grammar", grammarJson));
        setupExercise(R.id.transcriptButton, R.drawable.ic_subject, R.color.tile_transcript, R.color.tile_transcript_icon,
                R.string.transcript, R.string.exercise_transcript_desc,
                TextUtils.isEmpty(transcript) ? 0 : -1,
                () -> open(TranscriptActivity.class, "transcript", transcript));

        if (savedInstanceState == null) {
            Anim.staggerChildren(findViewById(R.id.sceneContent), 40, 55);
            Anim.staggerChildren(findViewById(R.id.exercisesContainer), 380, 80);
        }
    }

    private void setTextOrHide(int viewId, String text) {
        TextView view = findViewById(viewId);
        if (TextUtils.isEmpty(text)) {
            view.setVisibility(View.GONE);
        } else {
            view.setText(text);
        }
    }

    /**
     * @param count number of items to show as a badge; -1 = available without a badge; 0 = hide the card.
     */
    private void setupExercise(int id, int icon, int bg, int tint, int titleRes, int descRes, int count,
                               Runnable action) {
        View card = findViewById(id);
        if (count == 0) {
            card.setVisibility(View.GONE);
            return;
        }
        ((ImageView) card.findViewById(R.id.exerciseIcon)).setImageResource(icon);
        ((ImageView) card.findViewById(R.id.exerciseIcon))
                .setImageTintList(ContextCompat.getColorStateList(this, tint));
        card.findViewById(R.id.exerciseIconBg)
                .setBackgroundTintList(ContextCompat.getColorStateList(this, bg));
        ((TextView) card.findViewById(R.id.exerciseTitle)).setText(capitalize(getString(titleRes)));
        ((TextView) card.findViewById(R.id.exerciseDesc)).setText(descRes);
        TextView badge = card.findViewById(R.id.exerciseCount);
        if (count > 0) {
            badge.setText(String.valueOf(count));
            badge.setVisibility(View.VISIBLE);
        }
        card.setOnClickListener(v -> action.run());
    }

    private static String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    /** Counts items in a JSON array; for grammar counts exercises inside the first block. */
    private static int count(String json, boolean grammar) {
        if (json == null || json.isEmpty() || json.equals("[]") || json.equals("null")) return 0;
        try {
            JsonArray array = JsonParser.parseString(json).getAsJsonArray();
            if (!grammar) return array.size();
            if (array.size() == 0) return 0;
            JsonElement exercises = array.get(0).getAsJsonObject().get("exercises");
            return exercises != null && exercises.isJsonArray() ? exercises.getAsJsonArray().size() : -1;
        } catch (Exception e) {
            return -1;
        }
    }

    private void open(Class<?> target, String key, String payload) {
        Intent intent = new Intent(this, target);
        intent.putExtra("series_id", seriesId);
        intent.putExtra("title", title);
        intent.putExtra(key, payload);
        startActivity(intent);
    }

    private void openVideo(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, url, Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
