package com.example.langup.presentation.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.langup.R;
import com.example.langup.presentation.base.BaseActivity;
import com.example.langup.presentation.util.Anim;

/**
 * First screen for new users: explains in three short steps what LangUp is
 * and offers one clear primary action ("Get started") plus a secondary one ("I have an account").
 */
public class WelcomeActivity extends BaseActivity {

    @Override
    protected int getLayoutResourceId() {
        return R.layout.activity_welcome;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        bindStep(findViewById(R.id.step1), R.drawable.ic_movie,
                R.string.welcome_step1_title, R.string.welcome_step1_desc);
        bindStep(findViewById(R.id.step2), R.drawable.ic_play_circle,
                R.string.welcome_step2_title, R.string.welcome_step2_desc);
        bindStep(findViewById(R.id.step3), R.drawable.ic_trending_up,
                R.string.welcome_step3_title, R.string.welcome_step3_desc);

        findViewById(R.id.signInButton).setOnClickListener(v ->
                startActivity(new Intent(this, LoginActivity.class)));
        findViewById(R.id.getStartedButton).setOnClickListener(v ->
                startActivity(new Intent(this, SignUpActivity.class)));

        if (savedInstanceState == null) {
            playEntrance();
        }
    }

    private void bindStep(View step, int icon, int title, int desc) {
        ((ImageView) step.findViewById(R.id.stepIcon)).setImageResource(icon);
        ((TextView) step.findViewById(R.id.stepTitle)).setText(title);
        ((TextView) step.findViewById(R.id.stepDesc)).setText(desc);
    }

    private void playEntrance() {
        Anim.popIn(findViewById(R.id.logoImage), 80);
        Anim.stagger(220, 90,
                findViewById(R.id.brandText),
                findViewById(R.id.titleTextView),
                findViewById(R.id.subtitleTextView));
        Anim.staggerChildren(findViewById(R.id.stepsContainer), 520, 110);
        Anim.fadeUp(findViewById(R.id.stepsContainer), 480);
        Anim.fadeUp(findViewById(R.id.buttonsContainer), 860);
    }
}
