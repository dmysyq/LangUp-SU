package com.example.langup.presentation.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import com.example.langup.R;
import com.example.langup.data.repository.AuthManager;
import com.example.langup.presentation.base.BaseActivity;
import com.example.langup.presentation.ui.main.MainActivity;
import com.example.langup.presentation.util.Anim;

/** Short animated splash that routes to the home screen or to onboarding. */
public class StartupActivity extends BaseActivity {
    private static final long SPLASH_MS = 900;
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Anim.popIn(findViewById(R.id.splashLogo), 0);
        Anim.stagger(200, 100, findViewById(R.id.splashTitle), findViewById(R.id.splashTagline));

        handler.postDelayed(this::route, SPLASH_MS);
    }

    private void route() {
        if (isFinishing()) return;
        AuthManager authManager = new AuthManager(this);
        Class<?> target = authManager.isLoggedIn() ? MainActivity.class : WelcomeActivity.class;
        startActivity(new Intent(this, target));
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
        finish();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    @Override
    protected int getLayoutResourceId() {
        return R.layout.activity_startup;
    }
}
