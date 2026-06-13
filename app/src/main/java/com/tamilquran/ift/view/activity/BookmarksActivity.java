package com.tamilquran.ift.view.activity;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.tamilquran.ift.AppContainer;
import com.tamilquran.ift.R;
import com.tamilquran.ift.controller.BookmarkController;
import com.tamilquran.ift.controller.NavigationController;
import com.tamilquran.ift.controller.SuraController;
import com.tamilquran.ift.model.entity.VerseRow;
import com.tamilquran.ift.model.preference.PreferencesRepository;
import com.tamilquran.ift.view.adapter.VerseListAdapter;

import com.tamilquran.ift.utils.ShareUtils;

import java.util.List;

public class BookmarksActivity extends BaseDrawerActivity {

    private BookmarkController bookmarkController;
    private NavigationController navigationController;
    private VerseListAdapter adapter;
    private List<VerseRow> favorites;
    private PreferencesRepository.DisplaySettings displaySettings;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        inflateContent(R.layout.suradetail);

        AppContainer container = AppContainer.getInstance(this);
        bookmarkController = new BookmarkController(container.getQuranRepository());
        navigationController = new NavigationController(this);
        displaySettings = container.getQuranRepository().getPreferencesRepository().getDisplaySettings();

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("பிடித்தவை");
        }

        RecyclerView recyclerView = findViewById(R.id.suradetail_list);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new VerseListAdapter();
        adapter.setFontSizes(displaySettings.tamilFontSize, displaySettings.arabicFontSize);
        adapter.setOnVerseInteractionListener(new VerseListAdapter.OnVerseInteractionListener() {
            @Override
            public void onVerseClick(int position, VerseRow row) {
                Toast.makeText(BookmarksActivity.this, R.string.ayah_hint, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onVerseLongClick(int position, VerseRow row) {
                showFavoriteActions(row);
            }
        });
        recyclerView.setAdapter(adapter);
        reloadFavorites();
    }

    @Override
    protected void onResume() {
        super.onResume();
        PreferencesRepository.DisplaySettings latest =
                AppContainer.getInstance(this).getQuranRepository()
                        .getPreferencesRepository().getDisplaySettings();
        if (latest.tamilFontSize != displaySettings.tamilFontSize
                || latest.arabicFontSize != displaySettings.arabicFontSize
                || latest.showArabic != displaySettings.showArabic
                || latest.showTamil != displaySettings.showTamil) {
            displaySettings = latest;
            adapter.setFontSizes(latest.tamilFontSize, latest.arabicFontSize);
            reloadFavorites();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.bookmarksmenu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.menu_add) {
            showAddFavoriteDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void reloadFavorites() {
        bookmarkController.loadFavoritesAsync(new com.tamilquran.ift.model.Callback<List<VerseRow>>() {
            @Override
            public void onResult(List<VerseRow> rows) {
                if (isFinishing()) {
                    return;
                }
                favorites = rows;
                adapter.submitList(rows);
                View empty = findViewById(R.id.empty_favorites);
                if (empty != null) {
                    empty.setVisibility(rows.isEmpty() ? View.VISIBLE : View.GONE);
                }
            }

            @Override
            public void onError(Throwable error) {
                if (!isFinishing()) {
                    Toast.makeText(BookmarksActivity.this,
                            "Failed to load favorites", Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    private void showAddFavoriteDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.alert_dialog_text_entry, null, false);
        EditText suraInput = dialogView.findViewById(R.id.surano);
        EditText ayahInput = dialogView.findViewById(R.id.ayahno);
        new AlertDialog.Builder(this)
                .setTitle(R.string.menu_enter_sura_ayah)
                .setView(dialogView)
                .setPositiveButton(R.string.ok, (dialog, which) -> {
                    SuraController.QuickGotoResult result = bookmarkController.validateManualFavorite(
                            suraInput.getText().toString(),
                            ayahInput.getText().toString()
                    );
                    if (!result.valid) {
                        Toast.makeText(this, result.error, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    bookmarkController.addFavoriteAsync(result.sura, result.ayah, new com.tamilquran.ift.model.Callback<Void>() {
                        @Override
                        public void onResult(Void ignored) {
                            if (!isFinishing()) {
                                Toast.makeText(BookmarksActivity.this,
                                        R.string.added_favourite, Toast.LENGTH_SHORT).show();
                                reloadFavorites();
                            }
                        }

                        @Override
                        public void onError(Throwable error) {
                            if (!isFinishing()) {
                                Toast.makeText(BookmarksActivity.this,
                                        "Failed to save favorite", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void showFavoriteActions(VerseRow row) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.menu_action_title)
                .setItems(R.array.favorite_actions, (dialog, which) -> {
                    switch (which) {
                        case 0:
                            bookmarkController.removeFavoriteAsync(row.sura, row.ayah, new com.tamilquran.ift.model.Callback<Void>() {
                                @Override
                                public void onResult(Void ignored) {
                                    if (!isFinishing()) {
                                        Toast.makeText(BookmarksActivity.this,
                                                R.string.deleted, Toast.LENGTH_SHORT).show();
                                        reloadFavorites();
                                    }
                                }

                                @Override
                                public void onError(Throwable error) {
                                    if (!isFinishing()) {
                                        Toast.makeText(BookmarksActivity.this,
                                                "Failed to delete favorite", Toast.LENGTH_SHORT).show();
                                    }
                                }
                            });
                            break;
                        case 1:
                            navigationController.openSuraDetailAtAyah(row.sura, row.ayah);
                            break;
                        case 2:
                            bookmarkController.getCopyTextAsync(row.sura, row.ayah, this::shareText);
                            break;
                        case 3:
                            bookmarkController.getCopyTextAsync(row.sura, row.ayah, this::copyText);
                            break;
                        default:
                            break;
                    }
                })
                .show();
    }

    private void shareText(String text) {
        ShareUtils.shareText(this, text);
    }

    private void copyText(String text) {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        clipboard.setPrimaryClip(ClipData.newPlainText("Quran Ayah", text));
        Toast.makeText(this, R.string.copied, Toast.LENGTH_SHORT).show();
    }
}
