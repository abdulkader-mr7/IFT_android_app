package com.tamilquran.ift.view.activity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.tamilquran.ift.AppContainer;
import com.tamilquran.ift.R;
import com.tamilquran.ift.audio.AudioPlaybackMode;
import com.tamilquran.ift.audio.AudioReciter;
import com.tamilquran.ift.audio.AudioSettings;
import com.tamilquran.ift.controller.SettingsController;
import com.tamilquran.ift.model.preference.PreferencesRepository;
import com.tamilquran.ift.model.preference.ThemePreferences;
import com.tamilquran.ift.utils.ThemeHelper;
import com.tamilquran.ift.utils.FontManager;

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
    private Spinner audioReciterSpinner;
    private Spinner audioModeSpinner;
    private boolean suppressThemeCallback;
    private boolean suppressAudioCallback;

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
        audioReciterSpinner = findViewById(R.id.audioReciterSpinner);
        audioModeSpinner = findViewById(R.id.audioModeSpinner);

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
        setupAudioSpinners();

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
        suppressThemeCallback = true;
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.settings_theme_modes, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        themeModeSpinner.setAdapter(adapter);
        themeModeSpinner.setSelection(themeModeIndex(themePreferences.getThemeMode()));
        suppressThemeCallback = false;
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

    private void setupAudioSpinners() {
        suppressAudioCallback = true;
        ArrayAdapter<AudioReciter> reciterAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                settingsController.getAudioReciters());
        reciterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        audioReciterSpinner.setAdapter(reciterAdapter);

        ArrayAdapter<CharSequence> modeAdapter = ArrayAdapter.createFromResource(
                this, R.array.settings_audio_modes, android.R.layout.simple_spinner_item);
        modeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        audioModeSpinner.setAdapter(modeAdapter);

        AudioSettings settings = settingsController.getAudioSettings();
        audioReciterSpinner.setSelection(AudioReciter.indexOfFolder(settings.reciterFolder));
        audioModeSpinner.setSelection(audioModeIndex(settings.playbackMode));
        suppressAudioCallback = false;

        audioReciterSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (suppressAudioCallback) {
                    return;
                }
                AudioReciter reciter = (AudioReciter) parent.getItemAtPosition(position);
                settingsController.setAudioReciterFolder(reciter.getFolder());
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        audioModeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (suppressAudioCallback) {
                    return;
                }
                settingsController.setAudioPlaybackMode(audioModeFromIndex(position));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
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

    private int audioModeIndex(String mode) {
        if (AudioPlaybackMode.STREAM_ONLY.equals(mode)) {
            return 1;
        }
        return 0;
    }

    private String audioModeFromIndex(int index) {
        if (index == 1) {
            return AudioPlaybackMode.STREAM_ONLY;
        }
        return AudioPlaybackMode.STREAM_CACHE;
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
}
