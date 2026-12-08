package com.example.langup.presentation.ui.profile;

import android.content.Intent;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import com.example.langup.R;
import com.example.langup.presentation.base.BaseActivity;

public class AboutAuthorsActivity extends BaseActivity {

    private static final String DENIS_GITHUB_URL = "https://github.com/dmysyq";
    private static final String OLZHAS_GITHUB_URL = "https://github.com/swag2044";

    @Override
    protected int getLayoutResourceId() {
        return R.layout.activity_about_authors;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ImageButton backButton = findViewById(R.id.backButton);
        backButton.setOnClickListener(v -> onBackPressed());

        TextView denisLink = findViewById(R.id.authorDenisLink);
        TextView olzhasLink = findViewById(R.id.authorOlzhasLink);
        denisLink.setPaintFlags(denisLink.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        olzhasLink.setPaintFlags(olzhasLink.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);

        View denisContainer = findViewById(R.id.authorDenisContainer);
        View olzhasContainer = findViewById(R.id.authorOlzhasContainer);
        denisContainer.setOnClickListener(v -> openUrl(DENIS_GITHUB_URL));
        olzhasContainer.setOnClickListener(v -> openUrl(OLZHAS_GITHUB_URL));
    }

    private void openUrl(String url) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        startActivity(intent);
    }
}
