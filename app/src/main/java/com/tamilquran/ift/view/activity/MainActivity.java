package com.tamilquran.ift.view.activity;

import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentTransaction;

import com.tamilquran.ift.R;
import com.tamilquran.ift.view.fragment.HomeFragment;

public class MainActivity extends BaseDrawerActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setupBottomNavigation(R.id.bottom_home);
        if (savedInstanceState == null) {
            FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
            transaction.replace(R.id.activity_frame, new HomeFragment());
            transaction.commit();
        }
        setToolbarTitle(getString(R.string.app_name));
    }

    @Override
    protected boolean isTopLevelScreen() {
        return true;
    }
}
