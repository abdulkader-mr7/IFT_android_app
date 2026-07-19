package com.tamilquran.ift.view.activity;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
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
import com.tamilquran.ift.utils.ShareUtils;
import com.tamilquran.ift.view.adapter.VerseListAdapter;
import com.tamilquran.ift.view.dialog.DialogUtils;

public class BookmarksActivity extends BaseDrawerActivity {

    private BookmarkController bookmarkController;
    private NavigationController navigationController;
    private VerseListAdapter adapter;
    private PreferencesRepository.DisplaySettings displaySettings;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setAllowExitDialog(false);
        setupBottomNavigation(R.id.bottom_bookmarks);
        inflateContent(R.layout.suradetail);

        AppContainer container = AppContainer.getInstance(this);
        bookmarkController = new BookmarkController(container.getQuranRepository());
        navigationController = new NavigationController(this);
        displaySettings = container.getQuranRepository().getPreferencesRepository().getDisplaySettings();

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.menu_bookmark);
        }

        RecyclerView recyclerView = findViewById(R.id.suradetail_list);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new VerseListAdapter();
        adapter.setFontSizes(displaySettings.tamilFontSize, displaySettings.arabicFontSize);
        adapter.setVerseActions(false, true, true, false, true, true, false);
        adapter.setOnVerseActionListener(this::performVerseAction);
        adapter.setOnVerseInteractionListener(new VerseListAdapter.OnVerseInteractionListener() {
            @Override
            public void onVerseClick(int position, VerseRow row) {
                navigationController.openSuraDetailAtAyah(row.sura, row.ayah);
            }

            @Override
            public void onVerseLongClick(int position, VerseRow row) {
                showBookmarkActions(row);
            }
        });
        recyclerView.setAdapter(adapter);
        reloadBookmarks();
    }

    @Override
    protected boolean shouldConfirmExit() {
        return false;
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
            reloadBookmarks();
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
            showAddBookmarkDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void reloadBookmarks() {
        bookmarkController.loadBookmarksAsync(new com.tamilquran.ift.model.Callback<>() {
            @Override
            public void onResult(java.util.List<VerseRow> rows) {
                if (isFinishing()) {
                    return;
                }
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
                            "Failed to load bookmarks", Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    private void showAddBookmarkDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.alert_dialog_text_entry, null, false);
        EditText suraInput = dialogView.findViewById(R.id.surano);
        EditText ayahInput = dialogView.findViewById(R.id.ayahno);
        new AlertDialog.Builder(this)
                .setTitle(R.string.menu_enter_sura_ayah)
                .setView(dialogView)
                .setPositiveButton(R.string.ok, (dialog, which) -> {
                    SuraController.QuickGotoResult result = bookmarkController.validateManualBookmark(
                            suraInput.getText().toString(),
                            ayahInput.getText().toString()
                    );
                    if (!result.valid) {
                        Toast.makeText(this, result.error, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    addBookmark(result.sura, result.ayah);
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void addBookmark(int sura, int ayah) {
        bookmarkController.addBookmarkAsync(sura, ayah, new com.tamilquran.ift.model.Callback<>() {
            @Override
            public void onResult(Boolean added) {
                if (isFinishing()) {
                    return;
                }
                Toast.makeText(BookmarksActivity.this,
                        added ? R.string.bookmark_saved : R.string.bookmark_already_saved,
                        Toast.LENGTH_SHORT).show();
                if (added) {
                    reloadBookmarks();
                }
            }

            @Override
            public void onError(Throwable error) {
                if (!isFinishing()) {
                    Toast.makeText(BookmarksActivity.this,
                            "Failed to save bookmark", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void performVerseAction(int action, int position, VerseRow row) {
        switch (action) {
            case VerseListAdapter.ACTION_REMOVE:
                removeBookmark(row);
                break;
            case VerseListAdapter.ACTION_EDIT:
                showEditBookmarkNameDialog(row);
                break;
            case VerseListAdapter.ACTION_GOTO:
                navigationController.openSuraDetailAtAyah(row.sura, row.ayah);
                break;
            case VerseListAdapter.ACTION_SHARE:
                bookmarkController.getCopyTextAsync(row.sura, row.ayah, this::shareText);
                break;
            case VerseListAdapter.ACTION_COPY:
                bookmarkController.getCopyTextAsync(row.sura, row.ayah, this::copyText);
                break;
            default:
                break;
        }
    }

    private void showEditBookmarkNameDialog(VerseRow row) {
        DialogUtils.showBookmarkNameDialog(
                this,
                bookmarkController,
                row.sura,
                row.ayah,
                row.bookmarkName,
                this::reloadBookmarks);
    }

    private void removeBookmark(VerseRow row) {
        bookmarkController.removeBookmarkAsync(row.sura, row.ayah, new com.tamilquran.ift.model.Callback<>() {
            @Override
            public void onResult(Void ignored) {
                if (!isFinishing()) {
                    Toast.makeText(BookmarksActivity.this,
                            R.string.bookmark_removed, Toast.LENGTH_SHORT).show();
                    reloadBookmarks();
                }
            }

            @Override
            public void onError(Throwable error) {
                if (!isFinishing()) {
                    Toast.makeText(BookmarksActivity.this,
                            "Failed to delete bookmark", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void showBookmarkActions(VerseRow row) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.menu_action_title)
                .setItems(R.array.favorite_actions, (dialog, which) -> {
                    switch (which) {
                        case 0:
                            bookmarkController.removeBookmarkAsync(row.sura, row.ayah,
                                    new com.tamilquran.ift.model.Callback<>() {
                                        @Override
                                        public void onResult(Void ignored) {
                                            if (!isFinishing()) {
                                                Toast.makeText(BookmarksActivity.this,
                                                        R.string.deleted, Toast.LENGTH_SHORT).show();
                                                reloadBookmarks();
                                            }
                                        }

                                        @Override
                                        public void onError(Throwable error) {
                                            if (!isFinishing()) {
                                                Toast.makeText(BookmarksActivity.this,
                                                        "Failed to delete bookmark", Toast.LENGTH_SHORT).show();
                                            }
                                        }
                                    });
                            break;
                        case 1:
                            bookmarkController.getCopyTextAsync(row.sura, row.ayah, this::shareText);
                            break;
                        case 2:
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
