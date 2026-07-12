package com.tamilquran.ift.view.activity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.tamilquran.ift.AppContainer;
import com.tamilquran.ift.R;
import com.tamilquran.ift.controller.SettingsController;
import com.tamilquran.ift.model.preference.PreferencesRepository;
import com.tamilquran.ift.model.preference.ThemePreferences;
import com.tamilquran.ift.utils.ThemeHelper;
import com.tamilquran.ift.utils.FontManager;
import com.tamilquran.ift.view.dialog.ColorPickerDialog;

public class SettingsActivity extends BaseDrawerActivity implements SeekBar.OnSeekBarChangeListener {

    private SettingsController settingsController;
    private ThemePreferences themePreferences;
    private Switch arabicSwitch;
    private Switch tamilSwitch;
    private SeekBar tamilSeekBar;
    private SeekBar arabicSeekBar;
    private TextView tamilPreview;
    private TextView arabicPreview;
    private Spinner themeModeSpinner;
    private boolean suppressThemeCallback;
    private ColorRow primaryRow;
    private ColorRow secondaryRow;
    private ColorRow backgroundRow;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setAllowExitDialog(false);
        setupBottomNavigation(R.id.bottom_settings);
        inflateContent(R.layout.listabout);

        settingsController = new SettingsController(
                AppContainer.getInstance(this).getQuranRepository().getPreferencesRepository()
        );
        themePreferences = settingsController.getThemePreferences();

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.menu_settings);
        }

        arabicSwitch = findViewById(R.id.arabic_switch);
        tamilSwitch = findViewById(R.id.tamil_switch);
        tamilSeekBar = findViewById(R.id.seek);
        arabicSeekBar = findViewById(R.id.seekArabic);
        tamilPreview = findViewById(R.id.progress);
        arabicPreview = findViewById(R.id.progressArabic);
        themeModeSpinner = findViewById(R.id.themeModeSpinner);

        PreferencesRepository.DisplaySettings settings = settingsController.loadSettings();
        arabicSwitch.setChecked(settings.showArabic);
        tamilSwitch.setChecked(settings.showTamil);
        tamilSeekBar.setProgress(settings.tamilFontSize);
        arabicSeekBar.setProgress(settings.arabicFontSize);

        tamilPreview.setTypeface(FontManager.getTamilTypeface(this));
        arabicPreview.setTypeface(FontManager.getArabicTypeface(this));
        tamilPreview.setTextSize(settings.tamilFontSize);
        arabicPreview.setTextSize(settings.arabicFontSize);

        tamilSeekBar.setOnSeekBarChangeListener(this);
        arabicSeekBar.setOnSeekBarChangeListener(this);

        arabicSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (!isChecked) {
                tamilSwitch.setChecked(true);
            }
            settingsController.setArabicVisible(isChecked);
        });
        tamilSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (!isChecked) {
                arabicSwitch.setChecked(true);
            }
            settingsController.setTamilVisible(isChecked);
        });

        setupThemeModeSpinner();
        setupColorRows();
        Button resetColorsButton = findViewById(R.id.resetColorsButton);
        resetColorsButton.setOnClickListener(v -> {
            settingsController.clearCustomColors();
            refreshColorRows();
            recreateForThemeChange();
        });

        Button websiteButton = findViewById(R.id.websiteButton);
        websiteButton.setOnClickListener(v ->
                openExternalUrl(getString(R.string.website_url)));

        Button feedbackButton = findViewById(R.id.feedbackButton);
        feedbackButton.setOnClickListener(v -> composeFeedbackEmail());

        Button rateButton = findViewById(R.id.Button01);
        rateButton.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("market://details?id=in.iftchennai.tamilquran"));
            startActivity(intent);
        });
    }

    private void composeFeedbackEmail() {
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("mailto:" + getString(R.string.feedback_email)));
        intent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.feedback_subject));
        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivity(intent);
        }
    }

    private void setupThemeModeSpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.settings_theme_modes, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        themeModeSpinner.setAdapter(adapter);
        themeModeSpinner.setSelection(themeModeIndex(themePreferences.getThemeMode()));
        themeModeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (suppressThemeCallback) {
                    return;
                }
                String mode = themeModeFromIndex(position);
                if (!mode.equals(themePreferences.getThemeMode())) {
                    settingsController.setThemeMode(mode);
                    recreateForThemeChange();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void setupColorRows() {
        primaryRow = bindColorRow(
                findViewById(R.id.colorPrimaryRow),
                R.string.settings_color_primary,
                themePreferences.getCustomPrimaryHex(),
                R.color.ift_primary,
                themePreferences::setCustomPrimaryHex);
        secondaryRow = bindColorRow(
                findViewById(R.id.colorSecondaryRow),
                R.string.settings_color_secondary,
                themePreferences.getCustomSecondaryHex(),
                R.color.ift_secondary,
                themePreferences::setCustomSecondaryHex);
        backgroundRow = bindColorRow(
                findViewById(R.id.colorBackgroundRow),
                R.string.settings_color_background,
                themePreferences.getCustomBackgroundHex(),
                R.color.ift_background,
                themePreferences::setCustomBackgroundHex);
    }

    private void refreshColorRows() {
        primaryRow.setHex(themePreferences.getCustomPrimaryHex(), R.color.ift_primary);
        secondaryRow.setHex(themePreferences.getCustomSecondaryHex(), R.color.ift_secondary);
        backgroundRow.setHex(themePreferences.getCustomBackgroundHex(), R.color.ift_background);
    }

    private ColorRow bindColorRow(View row, int labelRes, String savedHex, int defaultColorRes,
                                  HexSaver saver) {
        ColorRow colorRow = new ColorRow(row, labelRes, savedHex, defaultColorRes, saver);
        colorRow.bind();
        return colorRow;
    }

    private void applyThemePreview() {
        ThemeHelper.refreshPalette(this);
        ThemeHelper.applyToActivity(this);
    }

    private void recreateForThemeChange() {
        ThemeHelper.applyNightMode(
                AppContainer.getInstance(this).getQuranRepository().getPreferencesRepository());
        recreate();
    }

    private int themeModeIndex(String mode) {
        if (ThemePreferences.MODE_LIGHT.equals(mode)) {
            return 1;
        }
        if (ThemePreferences.MODE_DARK.equals(mode)) {
            return 2;
        }
        return 0;
    }

    private String themeModeFromIndex(int index) {
        if (index == 1) {
            return ThemePreferences.MODE_LIGHT;
        }
        if (index == 2) {
            return ThemePreferences.MODE_DARK;
        }
        return ThemePreferences.MODE_SYSTEM;
    }

    @Override
    protected boolean shouldConfirmExit() {
        return false;
    }

    @Override
    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
        int size = Math.max(10, progress);
        if (seekBar.getId() == R.id.seek) {
            if (progress < 10) {
                tamilSeekBar.setProgress(10);
                size = 10;
            }
            tamilPreview.setTextSize(size);
            settingsController.setTamilFontSize(size);
        } else if (seekBar.getId() == R.id.seekArabic) {
            if (progress < 10) {
                arabicSeekBar.setProgress(10);
                size = 10;
            }
            arabicPreview.setTextSize(size);
            settingsController.setArabicFontSize(size);
        }
    }

    @Override
    public void onStartTrackingTouch(SeekBar seekBar) {
    }

    @Override
    public void onStopTrackingTouch(SeekBar seekBar) {
    }

    private interface HexSaver {
        void save(String hex);
    }

    private final class ColorRow {
        private final View row;
        private final int labelRes;
        private final int defaultColorRes;
        private final HexSaver saver;
        private final TextView label;
        private final EditText hexInput;
        private final View swatch;
        private final Button pickButton;

        ColorRow(View row, int labelRes, String savedHex, int defaultColorRes, HexSaver saver) {
            this.row = row;
            this.labelRes = labelRes;
            this.defaultColorRes = defaultColorRes;
            this.saver = saver;
            label = row.findViewById(R.id.colorLabel);
            hexInput = row.findViewById(R.id.colorHexInput);
            swatch = row.findViewById(R.id.colorSwatch);
            pickButton = row.findViewById(R.id.colorPickButton);
            setHex(savedHex, defaultColorRes);
        }

        void bind() {
            label.setText(labelRes);
            pickButton.setOnClickListener(v -> {
                int current = resolveColor(hexInput.getText().toString(), defaultColorRes);
                ColorPickerDialog.show(SettingsActivity.this, current, (color, hex) -> {
                    hexInput.setText(hex);
                    applyHex(hex, false);
                });
            });
            hexInput.setOnFocusChangeListener((v, hasFocus) -> {
                if (!hasFocus) {
                    applyHex(hexInput.getText().toString(), true);
                }
            });
        }

        void setHex(String hex, int fallbackColorRes) {
            if (hex == null || hex.isEmpty()) {
                hexInput.setText("");
                hexInput.setHint(ThemeHelper.toHex(ContextCompat.getColor(
                        SettingsActivity.this, fallbackColorRes)));
            } else {
                hexInput.setText(hex);
                hexInput.setHint(null);
            }
            updateSwatch(hex == null || hex.isEmpty()
                    ? hexInput.getHint().toString()
                    : hex, fallbackColorRes);
        }

        private void applyHex(String hex, boolean showError) {
            if (hex == null || hex.trim().isEmpty()) {
                saver.save("");
                updateSwatch("", defaultColorRes);
                applyThemePreview();
                return;
            }
            int[] parsed = new int[1];
            if (!ThemeHelper.parseHexColor(hex, parsed)) {
                if (showError && hex != null && !hex.trim().isEmpty()) {
                    Toast.makeText(SettingsActivity.this,
                            R.string.settings_invalid_color, Toast.LENGTH_SHORT).show();
                }
                return;
            }
            String normalized = ThemeHelper.toHex(parsed[0]);
            hexInput.setText(normalized);
            updateSwatch(normalized, defaultColorRes);
            saver.save(normalized);
            applyThemePreview();
        }

        private void updateSwatch(String hex, int fallbackColorRes) {
            swatch.setBackgroundColor(resolveColor(hex, fallbackColorRes));
        }

        private int resolveColor(String hex, int fallbackColorRes) {
            if (hex == null || hex.isEmpty()) {
                return ContextCompat.getColor(SettingsActivity.this, fallbackColorRes);
            }
            int[] parsed = new int[1];
            if (ThemeHelper.parseHexColor(hex, parsed)) {
                return parsed[0];
            }
            return ContextCompat.getColor(SettingsActivity.this, fallbackColorRes);
        }
    }
}
