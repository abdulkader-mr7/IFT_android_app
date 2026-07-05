package com.tamilquran.ift.utils;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.view.View;
import android.view.Window;

import androidx.annotation.ColorInt;
import androidx.annotation.ColorRes;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;

import com.tamilquran.ift.R;
import com.tamilquran.ift.model.preference.PreferencesRepository;
import com.tamilquran.ift.model.preference.ThemePreferences;

public final class ThemeHelper {

    private static ThemePalette palette;

    private ThemeHelper() {
    }

    public static void applyNightMode(@NonNull Context context) {
        applyNightMode(new PreferencesRepository(context.getApplicationContext()));
    }

    public static void applyNightMode(@NonNull PreferencesRepository repository) {
        ThemePreferences themePrefs = repository.getThemePreferences();
        AppCompatDelegate.setDefaultNightMode(nightModeFlag(themePrefs.getThemeMode()));
    }

    public static void refreshPalette(@NonNull Context context) {
        ThemePreferences themePrefs = preferences(context).getThemePreferences();
        int primary = resolveColor(context, themePrefs.getCustomPrimaryHex(), R.color.ift_primary);
        int secondary = resolveColor(context, themePrefs.getCustomSecondaryHex(), R.color.ift_secondary);
        int background = resolveColor(context, themePrefs.getCustomBackgroundHex(), R.color.ift_background);
        palette = new ThemePalette(primary, secondary, background);
    }

    public static void applyToActivity(@NonNull Activity activity) {
        refreshPalette(activity);
        Window window = activity.getWindow();
        WindowCompat.setDecorFitsSystemWindows(window, false);
        boolean lightBackground = ColorUtils.isLight(palette.background);
        WindowCompat.getInsetsController(window, window.getDecorView())
                .setAppearanceLightStatusBars(lightBackground);
        WindowCompat.getInsetsController(window, window.getDecorView())
                .setAppearanceLightNavigationBars(lightBackground);

        View decor = activity.getWindow().getDecorView();
        decor.setBackgroundColor(palette.background);

        View toolbar = activity.findViewById(R.id.toolbar);
        if (toolbar != null) {
            toolbar.setBackgroundColor(palette.primary);
        }
        View bottomNav = activity.findViewById(R.id.bottomNav);
        if (bottomNav != null) {
            bottomNav.setBackgroundColor(palette.primary);
        }
        View content = activity.findViewById(R.id.activity_frame);
        if (content != null) {
            content.setBackgroundColor(palette.background);
        }
        View coordinator = activity.findViewById(R.id.mainCoordinator);
        if (coordinator != null) {
            coordinator.setBackgroundColor(palette.background);
        }
        applyToolbarStyle(activity);
    }

    @ColorInt
    public static int onPrimary(@NonNull Context context) {
        ensurePalette(context);
        return ColorUtils.isLight(palette.primary) ? 0xFF1A1A1A : 0xFFFFFFFF;
    }

    public static void applyToolbarStyle(@NonNull Activity activity) {
        View toolbarView = activity.findViewById(R.id.toolbar);
        if (!(toolbarView instanceof androidx.appcompat.widget.Toolbar)) {
            return;
        }
        androidx.appcompat.widget.Toolbar toolbar = (androidx.appcompat.widget.Toolbar) toolbarView;
        int onPrimary = onPrimary(activity);
        toolbar.setTitleTextColor(onPrimary);
        android.view.Menu menu = toolbar.getMenu();
        for (int i = 0; i < menu.size(); i++) {
            android.view.MenuItem item = menu.getItem(i);
            if (item.getIcon() != null) {
                android.graphics.drawable.Drawable icon = androidx.core.graphics.drawable.DrawableCompat
                        .wrap(item.getIcon()).mutate();
                androidx.core.graphics.drawable.DrawableCompat.setTint(icon, onPrimary);
                item.setIcon(icon);
            }
        }
    }

    @ColorInt
    public static int primary(@NonNull Context context) {
        ensurePalette(context);
        return palette.primary;
    }

    @ColorInt
    public static int secondary(@NonNull Context context) {
        ensurePalette(context);
        return palette.secondary;
    }

    @ColorInt
    public static int background(@NonNull Context context) {
        ensurePalette(context);
        return palette.background;
    }

    @ColorInt
    public static int onSurface(@NonNull Context context) {
        return ContextCompat.getColor(context, R.color.ift_on_surface);
    }

    public static boolean parseHexColor(String hex, @NonNull int[] outColor) {
        if (hex == null || hex.trim().isEmpty()) {
            return false;
        }
        String normalized = hex.trim();
        if (!normalized.startsWith("#")) {
            normalized = "#" + normalized;
        }
        if (normalized.length() != 7 && normalized.length() != 9) {
            return false;
        }
        try {
            outColor[0] = Color.parseColor(normalized);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public static String toHex(@ColorInt int color) {
        return String.format("#%06X", (0xFFFFFF & color));
    }

    private static void ensurePalette(Context context) {
        if (palette == null) {
            refreshPalette(context);
        }
    }

    @ColorInt
    private static int resolveColor(Context context, String customHex, @ColorRes int defaultRes) {
        int[] parsed = new int[1];
        if (parseHexColor(customHex, parsed)) {
            return parsed[0];
        }
        return ContextCompat.getColor(context, defaultRes);
    }

    private static int nightModeFlag(String mode) {
        if (ThemePreferences.MODE_LIGHT.equals(mode)) {
            return AppCompatDelegate.MODE_NIGHT_NO;
        }
        if (ThemePreferences.MODE_DARK.equals(mode)) {
            return AppCompatDelegate.MODE_NIGHT_YES;
        }
        return AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
    }

    private static PreferencesRepository preferences(Context context) {
        return com.tamilquran.ift.AppContainer.getInstance(context)
                .getQuranRepository()
                .getPreferencesRepository();
    }

    public static final class ThemePalette {
        public final int primary;
        public final int secondary;
        public final int background;

        ThemePalette(int primary, int secondary, int background) {
            this.primary = primary;
            this.secondary = secondary;
            this.background = background;
        }
    }
}
