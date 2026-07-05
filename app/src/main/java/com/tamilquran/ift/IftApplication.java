package com.tamilquran.ift;

import android.app.Application;

import com.tamilquran.ift.model.preference.PreferencesRepository;
import com.tamilquran.ift.utils.ThemeHelper;

public class IftApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        ThemeHelper.applyNightMode(new PreferencesRepository(this));
    }
}
