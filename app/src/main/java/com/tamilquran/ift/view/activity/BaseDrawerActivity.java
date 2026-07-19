package com.tamilquran.ift.view.activity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.FrameLayout;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.tamilquran.ift.R;
import com.tamilquran.ift.controller.NavigationController;
import com.tamilquran.ift.utils.ThemeHelper;
import com.tamilquran.ift.view.dialog.DialogUtils;

public abstract class BaseDrawerActivity extends BaseActivity {

    protected FrameLayout contentFrame;
    protected View bottomNav;
    private NavigationController navigationController;
    private boolean allowExitDialog = true;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        navigationController = new NavigationController(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        configureToolbarBranding();

        contentFrame = findViewById(R.id.activity_frame);
        bottomNav = findViewById(R.id.bottomNav);
        applyBottomNavInsets();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (!isTaskRoot()) {
                    finish();
                    return;
                }
                if (allowExitDialog && shouldConfirmExit()) {
                    DialogUtils.showExitDialog(BaseDrawerActivity.this,
                            BaseDrawerActivity.this::finishAffinity);
                    return;
                }
                finish();
            }
        });
    }

    private void applyBottomNavInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(bottomNav, (view, windowInsets) -> {
            Insets navBarInsets = windowInsets.getInsets(WindowInsetsCompat.Type.navigationBars());
            view.setPadding(0, 0, 0, navBarInsets.bottom);
            return windowInsets;
        });
        ViewCompat.requestApplyInsets(bottomNav);
    }

    private void configureToolbarBranding() {
        ActionBar actionBar = getSupportActionBar();
        if (actionBar == null) {
            return;
        }

        if (isTopLevelScreen()) {
            actionBar.setDisplayHomeAsUpEnabled(false);
            actionBar.setDisplayShowHomeEnabled(true);
            actionBar.setDisplayUseLogoEnabled(true);
            actionBar.setLogo(R.drawable.ic_toolbar_logo);
            actionBar.setDisplayShowTitleEnabled(true);
            actionBar.setTitle(R.string.app_name);
            return;
        }

        actionBar.setDisplayShowHomeEnabled(true);
        actionBar.setDisplayUseLogoEnabled(false);
        actionBar.setDisplayHomeAsUpEnabled(true);
        actionBar.setHomeAsUpIndicator(R.drawable.ic_toolbar_logo);
        actionBar.setDisplayShowTitleEnabled(false);
    }

    protected boolean isTopLevelScreen() {
        return false;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        ThemeHelper.applyToolbarStyle(this);
        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home && !isTopLevelScreen()) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    protected void setupBottomNavigation(int selectedItemId) {
        bottomNav.setVisibility(View.VISIBLE);
        View homeButton = findViewById(R.id.bottom_home);
        View bookmarksButton = findViewById(R.id.bottom_bookmarks);
        View settingsButton = findViewById(R.id.bottom_settings);
        updateBottomNavSelection(homeButton, bookmarksButton, settingsButton, selectedItemId);
        homeButton.setOnClickListener(v -> {
            if (selectedItemId != R.id.bottom_home) {
                navigationController.openDestination(R.id.bottom_home, true);
            }
        });
        bookmarksButton.setOnClickListener(v -> {
            if (selectedItemId != R.id.bottom_bookmarks) {
                navigationController.openDestination(R.id.bottom_bookmarks, true);
            }
        });
        settingsButton.setOnClickListener(v -> {
            if (selectedItemId != R.id.bottom_settings) {
                navigationController.openDestination(R.id.bottom_settings, true);
            }
        });
    }

    private void updateBottomNavSelection(View homeButton, View bookmarksButton,
                                          View settingsButton, int selectedItemId) {
        homeButton.setSelected(selectedItemId == R.id.bottom_home);
        bookmarksButton.setSelected(selectedItemId == R.id.bottom_bookmarks);
        settingsButton.setSelected(selectedItemId == R.id.bottom_settings);
    }

    public void setToolbarTitle(CharSequence title) {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(title);
        }
    }

    protected void inflateContent(int layoutResId) {
        getLayoutInflater().inflate(layoutResId, contentFrame, true);
    }

    protected void setAllowExitDialog(boolean allowExitDialog) {
        this.allowExitDialog = allowExitDialog;
    }

    protected boolean shouldConfirmExit() {
        return true;
    }

    protected void openExternalUrl(String url) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivity(intent);
        }
    }
}
