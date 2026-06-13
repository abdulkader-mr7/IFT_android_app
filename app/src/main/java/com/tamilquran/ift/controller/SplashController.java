package com.tamilquran.ift.controller;

import android.content.Context;

import com.tamilquran.ift.AppContainer;
import com.tamilquran.ift.model.database.QuranDatabase;
import com.tamilquran.ift.model.database.DatabaseBootstrap;
import com.tamilquran.ift.interfaces.SplashView;

import java.util.concurrent.Executors;

public class SplashController {

    private final Context context;
    private final SplashView view;

    public SplashController(Context context, SplashView view) {
        this.context = context.getApplicationContext();
        this.view = view;
    }

    public void startBootstrap() {
        view.showLoading(true);
        // Do not touch AppContainer/Room until bootstrap finishes — early Room open
        // creates an empty database and blocks the real alquran.zip install.
        Executors.newSingleThreadExecutor().execute(() ->
                DatabaseBootstrap.bootstrap(context, new DatabaseBootstrap.BootstrapCallback() {
                    @Override
                    public void onSuccess() {
                        try {
                            QuranDatabase.getInstance(context);
                            AppContainer.getInstance(context);
                        } catch (Exception e) {
                            view.post(() -> {
                                view.showLoading(false);
                                view.showError(e.getMessage() != null
                                        ? e.getMessage()
                                        : "Database initialization failed.");
                            });
                            return;
                        }
                        view.post(() -> {
                            view.showLoading(false);
                            view.navigateToMain();
                        });
                    }

                    @Override
                    public void onInsufficientStorage() {
                        view.post(() -> {
                            view.showLoading(false);
                            view.showStorageError();
                        });
                    }

                    @Override
                    public void onError(String message) {
                        view.post(() -> {
                            view.showLoading(false);
                            view.showError(message);
                        });
                    }
                })
        );
    }
}
