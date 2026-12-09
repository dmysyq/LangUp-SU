package com.example.langup.presentation.util;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.view.animation.OvershootInterpolator;
import android.widget.TextView;

import androidx.interpolator.view.animation.FastOutSlowInInterpolator;

import com.example.langup.R;

/**
 * Small collection of reusable, subtle UI animations.
 * Everything here is short (150–450 ms) so the app feels alive but never slow.
 */
public final class Anim {

    private Anim() {
    }

    /** Fades a view in while sliding it up a little. */
    public static void fadeUp(View view, long delayMs) {
        if (view == null) return;
        view.setAlpha(0f);
        view.setTranslationY(dp(view, 24));
        view.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(delayMs)
                .setDuration(420)
                .setInterpolator(new FastOutSlowInInterpolator())
                .start();
    }

    /** Fades in each view one after another. */
    public static void stagger(long startDelay, long step, View... views) {
        long delay = startDelay;
        for (View v : views) {
            if (v != null && v.getVisibility() == View.VISIBLE) {
                fadeUp(v, delay);
                delay += step;
            }
        }
    }

    /** Fades in all direct children of a container one after another. */
    public static void staggerChildren(ViewGroup group, long startDelay, long step) {
        if (group == null) return;
        long delay = startDelay;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child.getVisibility() == View.VISIBLE) {
                fadeUp(child, delay);
                delay += step;
            }
        }
    }

    /** Pops a view in from a smaller scale with a tiny overshoot. */
    public static void popIn(View view, long delayMs) {
        if (view == null) return;
        view.setAlpha(0f);
        view.setScaleX(0.6f);
        view.setScaleY(0.6f);
        view.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setStartDelay(delayMs)
                .setDuration(450)
                .setInterpolator(new OvershootInterpolator(1.6f))
                .start();
    }

    /** Short "bump" used as positive feedback (e.g. correct answer). */
    public static void pulse(View view) {
        if (view == null) return;
        view.animate().cancel();
        view.animate()
                .scaleX(1.04f)
                .scaleY(1.04f)
                .setDuration(120)
                .setInterpolator(new FastOutSlowInInterpolator())
                .withEndAction(() -> view.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(200)
                        .setInterpolator(new OvershootInterpolator(2f))
                        .start())
                .start();
    }

    /** Horizontal shake used as negative feedback (e.g. wrong answer / invalid input). */
    public static void shake(View view) {
        if (view == null) return;
        view.startAnimation(AnimationUtils.loadAnimation(view.getContext(), R.anim.shake));
    }

    /** Animates a number in a TextView from 0 to {@code target}, formatted with {@code format}. */
    public static void countUp(TextView textView, int target, String format) {
        if (textView == null) return;
        ValueAnimator animator = ValueAnimator.ofInt(0, target);
        animator.setDuration(Math.min(900, 250 + target * 40L));
        animator.setInterpolator(new FastOutSlowInInterpolator());
        animator.addUpdateListener(a ->
                textView.setText(String.format(format, (int) a.getAnimatedValue())));
        animator.start();
    }

    /** Gently floats a view up and down forever (used for the logo on the splash/welcome). */
    public static void floatForever(View view) {
        if (view == null) return;
        ObjectAnimator animator = ObjectAnimator.ofFloat(view, View.TRANSLATION_Y, 0f, -dp(view, 6), 0f);
        animator.setDuration(2600);
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.setInterpolator(new FastOutSlowInInterpolator());
        animator.start();
    }

    private static float dp(View view, int value) {
        return value * view.getResources().getDisplayMetrics().density;
    }
}
