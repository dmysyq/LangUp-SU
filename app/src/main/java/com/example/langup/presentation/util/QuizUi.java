package com.example.langup.presentation.util;

import android.app.Activity;
import android.view.View;
import android.widget.TextView;

import com.example.langup.R;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.progressindicator.LinearProgressIndicator;

/** Shared UI for the quiz-like screens (Questions and Grammar): progress bar and result panel. */
public final class QuizUi {

    private QuizUi() {
    }

    public static void updateProgress(Activity activity, int answered, int total) {
        LinearProgressIndicator progress = activity.findViewById(R.id.progressIndicator);
        TextView counter = activity.findViewById(R.id.answeredCounter);
        View resultButton = activity.findViewById(R.id.resultButton);

        int percent = total > 0 ? answered * 100 / total : 0;
        progress.setProgressCompat(percent, true);
        counter.setText(activity.getString(R.string.answered_progress, answered, total));

        boolean ready = answered == total && total > 0;
        if (ready && !resultButton.isEnabled()) {
            Anim.pulse(resultButton);
        }
        resultButton.setEnabled(ready);
    }

    public static void showResult(Activity activity, int correct, int total) {
        int percent = total > 0 ? (100 * correct / total) : 0;

        View panel = activity.findViewById(R.id.resultPanel);
        View bottomBar = activity.findViewById(R.id.bottomBar);
        CircularProgressIndicator ring = activity.findViewById(R.id.resultRing);
        TextView percentText = activity.findViewById(R.id.resultPercent);
        TextView title = activity.findViewById(R.id.resultTitle);
        TextView details = activity.findViewById(R.id.resultDetails);

        int titleRes = percent >= 80 ? R.string.result_great
                : percent >= 50 ? R.string.result_good : R.string.result_practice;
        title.setText(titleRes);
        details.setText(activity.getString(R.string.correct_answers_count, correct, total));

        bottomBar.animate().alpha(0f).setDuration(200)
                .withEndAction(() -> bottomBar.setVisibility(View.GONE)).start();

        panel.setVisibility(View.VISIBLE);
        panel.setAlpha(0f);
        panel.animate().alpha(1f).setDuration(250).start();

        ring.setProgressCompat(0, false);
        ring.postDelayed(() -> ring.setProgressCompat(percent, true), 200);
        Anim.countUp(percentText, percent, "%d%%");
        Anim.popIn(percentText, 100);
        Anim.stagger(250, 90, title, details, activity.findViewById(R.id.backToSceneButton));

        activity.findViewById(R.id.backToSceneButton).setOnClickListener(v -> activity.finish());
    }
}
