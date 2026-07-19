package com.tamilquran.ift.view.activity;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.snackbar.Snackbar;
import com.tamilquran.ift.AppContainer;
import com.tamilquran.ift.R;
import com.tamilquran.ift.audio.AudioPlaybackState;
import com.tamilquran.ift.audio.AudioSettings;
import com.tamilquran.ift.audio.AyahAudioUrlBuilder;
import com.tamilquran.ift.audio.QuranAudioPlayer;
import com.tamilquran.ift.controller.BookmarkController;
import com.tamilquran.ift.controller.ReadingHistoryController;
import com.tamilquran.ift.controller.SuraController;
import com.tamilquran.ift.model.entity.VerseRow;
import com.tamilquran.ift.model.preference.PreferencesRepository;
import com.tamilquran.ift.model.repository.QuranRepository;
import com.tamilquran.ift.view.adapter.VerseListAdapter;
import com.tamilquran.ift.view.dialog.DialogUtils;

import com.tamilquran.ift.utils.NetworkUtils;
import com.tamilquran.ift.utils.ShareUtils;

import java.util.Locale;
import java.util.List;

public class SuraDetailActivity extends BaseDrawerActivity {

    public static final String EXTRA_SURA_NO = "surano";
    public static final String EXTRA_AYAH_NO = "ayahno";
    public static final String EXTRA_EXPLICIT_JUMP = "explicit_jump";

    private SuraController suraController;
    private BookmarkController bookmarkController;
    private VerseListAdapter adapter;
    private RecyclerView verseList;
    private List<VerseRow> verses;
    private int suraNo;
    private int scrollPosition;
    private PreferencesRepository.DisplaySettings displaySettings;
    private PreferencesRepository preferencesRepository;
    private AudioSettings audioSettings;
    private Menu optionsMenu;
    private ReadingHistoryController.ReadingSession readingSession;
    private ReadingHistoryController.ContinueOffer pendingContinueOffer;
    private boolean explicitJump;
    private QuranAudioPlayer audioPlayer;
    private AudioPlaybackState audioState = AudioPlaybackState.idle();
    private View audioMiniPlayer;
    private ImageButton audioPreviousButton;
    private ImageButton audioPauseButton;
    private ImageButton audioCloseButton;
    private ImageButton audioNextButton;
    private TextView audioDurationText;
    private int currentAudioPosition = RecyclerView.NO_POSITION;
    private boolean currentAudioUserInitiated;
    private boolean nextSuraPromptShown;
    private final Handler audioProgressHandler = new Handler(Looper.getMainLooper());
    private final Runnable audioProgressRunnable = new Runnable() {
        @Override
        public void run() {
            updateAudioDurationText();
            if (audioState.isActive()) {
                audioProgressHandler.postDelayed(this, 1000L);
            }
        }
    };

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setAllowExitDialog(false);
        inflateContent(R.layout.suradetail);

        QuranRepository repository = AppContainer.getInstance(this).getQuranRepository();
        suraController = new SuraController(repository);
        bookmarkController = new BookmarkController(repository);
        preferencesRepository = repository.getPreferencesRepository();
        displaySettings = preferencesRepository.getDisplaySettings();
        audioSettings = preferencesRepository.getAudioSettings();

        suraNo = getIntent().getIntExtra(EXTRA_SURA_NO, 1);
        scrollPosition = getIntent().getIntExtra(EXTRA_AYAH_NO, 0);
        explicitJump = getIntent().getBooleanExtra(EXTRA_EXPLICIT_JUMP, scrollPosition > 0);
        if (suraNo < 1 || suraNo > 114) {
            suraNo = 1;
        }

        readingSession = suraController.onSuraOpened(suraNo, scrollPosition);
        pendingContinueOffer = explicitJump
                ? null
                : suraController.getContinueOffer(suraNo, scrollPosition);

        verseList = findViewById(R.id.suradetail_list);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        verseList.setLayoutManager(layoutManager);
        adapter = new VerseListAdapter();
        adapter.setShowSuraEndFooter(true);
        adapter.setCurrentSura(suraNo);
        adapter.setFontSizes(displaySettings.tamilFontSize, displaySettings.arabicFontSize);
        adapter.setVerseActions(true, false, false, false, true, true, true);
        adapter.setOnVerseActionListener(this::performVerseAction);
        adapter.setOnSuraEndActionListener(() -> switchToSura(suraNo + 1));
        adapter.setOnVerseInteractionListener(new VerseListAdapter.OnVerseInteractionListener() {
            @Override
            public void onVerseClick(int position, VerseRow row) {
                Toast.makeText(SuraDetailActivity.this, R.string.ayah_hint, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onVerseLongClick(int position, VerseRow row) {
                showVerseActionDialog(position, row);
            }
        });
        verseList.setAdapter(adapter);
        setupEndOfSuraPrompt(layoutManager);
        setupAudioPlayer();

        loadVerses(scrollPosition);
        updateTitle();
        updateNavButtons();
    }

    @Override
    protected void onPause() {
        super.onPause();
        finishCurrentSession();
        stopAudioPlayback();
    }

    @Override
    protected void onDestroy() {
        audioProgressHandler.removeCallbacks(audioProgressRunnable);
        if (audioPlayer != null) {
            audioPlayer.stop();
        }
        super.onDestroy();
    }

    private void finishCurrentSession() {
        int position = getCurrentListPosition();
        if (position >= 0 && readingSession != null) {
            suraController.onSuraPaused(suraNo, position, readingSession);
            readingSession = null;
        }
    }

    private int getCurrentListPosition() {
        LinearLayoutManager layoutManager = (LinearLayoutManager) verseList.getLayoutManager();
        if (layoutManager == null) {
            return scrollPosition;
        }
        int position = layoutManager.findFirstVisibleItemPosition();
        return position >= 0 ? position : scrollPosition;
    }

    @Override
    protected boolean shouldConfirmExit() {
        return false;
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (readingSession == null) {
            readingSession = new ReadingHistoryController.ReadingSession(
                    System.currentTimeMillis(), getCurrentListPosition());
        }
        PreferencesRepository.DisplaySettings latest =
                preferencesRepository.getDisplaySettings();
        AudioSettings latestAudioSettings = preferencesRepository.getAudioSettings();
        boolean visibilityChanged = latest.showArabic != displaySettings.showArabic
                || latest.showTamil != displaySettings.showTamil;
        boolean fontChanged = latest.tamilFontSize != displaySettings.tamilFontSize
                || latest.arabicFontSize != displaySettings.arabicFontSize;
        boolean audioChanged = !latestAudioSettings.reciterFolder.equals(audioSettings.reciterFolder)
                || !latestAudioSettings.playbackMode.equals(audioSettings.playbackMode);
        if (visibilityChanged || fontChanged) {
            displaySettings = latest;
            adapter.setFontSizes(latest.tamilFontSize, latest.arabicFontSize);
            if (visibilityChanged) {
                // Verse text content differs -> reload from the database.
                loadVerses(0);
            } else {
                // Only the font size changed -> rebind in place, no requery.
                adapter.notifyItemRangeChanged(0, adapter.getItemCount());
            }
        }
        if (audioChanged) {
            audioSettings = latestAudioSettings;
            stopAudioPlayback();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.suraactionmenu, menu);
        optionsMenu = menu;
        updateNavButtons();
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            finish();
            return true;
        }
        if (id == R.id.menu_prev) {
            switchToSura(suraNo - 1);
            return true;
        }
        if (id == R.id.menu_next) {
            switchToSura(suraNo + 1);
            return true;
        }
        if (id == R.id.menu_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showVerseActionDialog(int position, VerseRow row) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.menu_action_title)
                .setItems(R.array.verse_actions, (dialog, which) -> {
                    int action = switch (which) {
                        case 0 -> VerseListAdapter.ACTION_BOOKMARK;
                        case 1 -> VerseListAdapter.ACTION_SHARE;
                        default -> VerseListAdapter.ACTION_COPY;
                    };
                    performVerseAction(action, position, row);
                })
                .show();
    }

    private void performVerseAction(int action, int position, VerseRow row) {
        switch (action) {
            case VerseListAdapter.ACTION_BOOKMARK:
                toggleBookmark(position, row);
                break;
            case VerseListAdapter.ACTION_SHARE:
                suraController.getCopyTextAsync(suraNo, row.ayah, this::shareText);
                break;
            case VerseListAdapter.ACTION_COPY:
                suraController.getCopyTextAsync(suraNo, row.ayah, this::copyText);
                break;
            case VerseListAdapter.ACTION_PLAY_AUDIO:
                playAudioAt(position, row);
                break;
            default:
                break;
        }
    }

    private void setupAudioPlayer() {
        audioMiniPlayer = findViewById(R.id.audioMiniPlayer);
        audioPreviousButton = findViewById(R.id.audioPreviousButton);
        audioPauseButton = findViewById(R.id.audioPauseButton);
        audioCloseButton = findViewById(R.id.audioCloseButton);
        audioNextButton = findViewById(R.id.audioNextButton);
        audioDurationText = findViewById(R.id.audioDurationText);

        audioPlayer = new QuranAudioPlayer(this, new QuranAudioPlayer.Listener() {
            @Override
            public void onAudioPrepared() {
                if (isFinishing()) {
                    return;
                }
                audioState = audioState.playing();
                updateAudioMiniPlayer();
            }

            @Override
            public void onAudioCompleted() {
                if (!isFinishing() && !playNextAudio(false)) {
                    stopAudioPlayback();
                }
            }

            @Override
            public void onAudioError(Throwable error) {
                if (isFinishing()) {
                    return;
                }
                VerseRow row = getCurrentAudioRow();
                if ((row != null && row.bismillahRow || !currentAudioUserInitiated)
                        && playNextAudio(false)) {
                    return;
                }
                audioState = audioState.error(getString(R.string.audio_error));
                if (currentAudioUserInitiated) {
                    Toast.makeText(SuraDetailActivity.this,
                            R.string.audio_error, Toast.LENGTH_SHORT).show();
                }
                stopAudioPlayback();
            }
        });

        audioPreviousButton.setOnClickListener(v -> playPreviousAudio(true));
        audioPauseButton.setOnClickListener(v -> toggleAudioPause());
        audioCloseButton.setOnClickListener(v -> stopAudioPlayback());
        audioNextButton.setOnClickListener(v -> playNextAudio(true));
        updateAudioMiniPlayer();
    }

    private boolean playAudioAt(int position, VerseRow row) {
        return playAudioAt(position, row, true);
    }

    private boolean playAudioAt(int position, VerseRow row, boolean userInitiated) {
        if (!isAudioPlayable(row)) {
            return false;
        }
        String cacheKey = AyahAudioUrlBuilder.buildCacheKey(
                audioSettings.reciterFolder, row.sura, row.ayah);
        boolean networkAvailable = NetworkUtils.isNetworkAvailable(this);
        boolean canUseCache = audioSettings.usesCache();
        boolean cached = canUseCache && audioPlayer.isFullyCached(cacheKey);
        if (!networkAvailable && (!canUseCache || !cached)) {
            if (userInitiated) {
                Toast.makeText(this, R.string.no_internet, Toast.LENGTH_SHORT).show();
            }
            return false;
        }
        currentAudioPosition = position;
        currentAudioUserInitiated = userInitiated;
        audioState = AudioPlaybackState.loading(row.sura, row.ayah);
        adapter.setAudioPlaybackVerse(row.sura, row.ayah);
        updateAudioMiniPlayer();
        audioPlayer.play(
                AyahAudioUrlBuilder.buildUrl(audioSettings.reciterFolder, row.sura, row.ayah),
                cacheKey,
                canUseCache,
                networkAvailable);
        prefetchNextAudio(position, canUseCache && networkAvailable);
        return true;
    }

    private void prefetchNextAudio(int position, boolean allowPrefetch) {
        if (!allowPrefetch || verses == null || audioPlayer == null) {
            return;
        }
        for (int i = position + 1; i < verses.size(); i++) {
            VerseRow next = verses.get(i);
            if (isAudioPlayable(next)) {
                String nextCacheKey = AyahAudioUrlBuilder.buildCacheKey(
                        audioSettings.reciterFolder, next.sura, next.ayah);
                audioPlayer.prefetch(
                        AyahAudioUrlBuilder.buildUrl(audioSettings.reciterFolder, next.sura, next.ayah),
                        nextCacheKey,
                        true);
                return;
            }
        }
    }

    private void toggleAudioPause() {
        if (audioState.getStatus() == AudioPlaybackState.Status.PLAYING) {
            audioPlayer.pause();
            audioState = audioState.paused();
            updateAudioMiniPlayer();
            return;
        }
        if (audioState.getStatus() == AudioPlaybackState.Status.PAUSED) {
            audioPlayer.resume();
            audioState = audioState.playing();
            updateAudioMiniPlayer();
        }
    }

    private boolean playNextAudio(boolean showNoNext) {
        if (verses == null || verses.isEmpty()) {
            return false;
        }
        int start = Math.max(0, currentAudioPosition + 1);
        for (int i = start; i < verses.size(); i++) {
            VerseRow next = verses.get(i);
            if (isAudioPlayable(next)) {
                return playAudioAt(i, next, showNoNext);
            }
        }
        if (showNoNext) {
            Toast.makeText(this, R.string.audio_no_next, Toast.LENGTH_SHORT).show();
        }
        return false;
    }

    private boolean playPreviousAudio(boolean showNoPrevious) {
        if (verses == null || verses.isEmpty()) {
            return false;
        }
        int start = currentAudioPosition == RecyclerView.NO_POSITION
                ? verses.size() - 1
                : currentAudioPosition - 1;
        for (int i = start; i >= 0; i--) {
            VerseRow previous = verses.get(i);
            if (isAudioPlayable(previous)) {
                return playAudioAt(i, previous, showNoPrevious);
            }
        }
        if (showNoPrevious) {
            Toast.makeText(this, R.string.audio_no_previous, Toast.LENGTH_SHORT).show();
        }
        return false;
    }

    private void stopAudioPlayback() {
        if (audioPlayer != null) {
            audioPlayer.stop();
        }
        currentAudioPosition = RecyclerView.NO_POSITION;
        currentAudioUserInitiated = false;
        audioState = AudioPlaybackState.idle();
        if (adapter != null) {
            adapter.setAudioPlaybackVerse(-1, -1);
        }
        updateAudioMiniPlayer();
    }

    private boolean isAudioPlayable(VerseRow row) {
        return row != null
                && row.ayah >= 0
                && ((row.tamilText != null && !row.tamilText.isEmpty())
                || (row.arabicText != null && !row.arabicText.isEmpty()));
    }

    @Nullable
    private VerseRow getCurrentAudioRow() {
        if (verses == null || currentAudioPosition < 0 || currentAudioPosition >= verses.size()) {
            return null;
        }
        return verses.get(currentAudioPosition);
    }

    private void updateAudioMiniPlayer() {
        if (audioMiniPlayer == null) {
            return;
        }
        if (!audioState.isActive()) {
            audioMiniPlayer.setVisibility(View.GONE);
            audioProgressHandler.removeCallbacks(audioProgressRunnable);
            return;
        }

        audioMiniPlayer.setVisibility(View.VISIBLE);
        boolean paused = audioState.getStatus() == AudioPlaybackState.Status.PAUSED;
        boolean loading = audioState.getStatus() == AudioPlaybackState.Status.LOADING;
        audioPauseButton.setEnabled(!loading);
        audioPauseButton.setAlpha(loading ? 0.4f : 1f);
        audioPauseButton.setImageResource(paused ? R.drawable.ic_play_arrow : R.drawable.ic_pause);
        audioPauseButton.setContentDescription(getString(paused
                ? R.string.audio_resume
                : R.string.audio_pause));
        updateAudioDurationText();
        audioProgressHandler.removeCallbacks(audioProgressRunnable);
        if (!loading && !paused) {
            audioProgressHandler.postDelayed(audioProgressRunnable, 1000L);
        }
    }

    private void updateAudioDurationText() {
        if (audioDurationText == null) {
            return;
        }
        if (!audioState.isActive()) {
            audioDurationText.setText("");
            return;
        }
        String reference = audioState.getSura() + ":" + audioState.getAyah();
        long positionMs = audioPlayer != null ? audioPlayer.getCurrentPositionMs() : 0L;
        long durationMs = audioPlayer != null ? audioPlayer.getDurationMs() : androidx.media3.common.C.TIME_UNSET;
        audioDurationText.setText(reference + "  "
                + formatAudioTime(positionMs) + " / " + formatAudioTime(durationMs));
    }

    private String formatAudioTime(long timeMs) {
        if (timeMs <= 0 || timeMs == androidx.media3.common.C.TIME_UNSET) {
            return "00:00";
        }
        long totalSeconds = timeMs / 1000L;
        long minutes = totalSeconds / 60L;
        long seconds = totalSeconds % 60L;
        return String.format(Locale.US, "%02d:%02d", minutes, seconds);
    }

    private void toggleBookmark(int position, VerseRow row) {
        if (row.ayah <= 0) {
            Toast.makeText(this, R.string.no_bookmark, Toast.LENGTH_SHORT).show();
            return;
        }
        if (row.bookmarked) {
            bookmarkController.removeBookmarkAsync(suraNo, row.ayah, new com.tamilquran.ift.model.Callback<>() {
                @Override
                public void onResult(Void ignored) {
                    if (!isFinishing()) {
                        row.bookmarked = false;
                        adapter.notifyItemChanged(position);
                        Toast.makeText(SuraDetailActivity.this,
                                R.string.bookmark_removed, Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onError(Throwable error) {
                    if (!isFinishing()) {
                        Toast.makeText(SuraDetailActivity.this,
                                "Failed to remove bookmark", Toast.LENGTH_SHORT).show();
                    }
                }
            });
            return;
        }
        bookmarkController.addBookmarkAsync(suraNo, row.ayah, new com.tamilquran.ift.model.Callback<>() {
            @Override
            public void onResult(Boolean added) {
                if (!isFinishing()) {
                    if (added) {
                        row.bookmarked = true;
                        adapter.notifyItemChanged(position);
                    }
                    showBookmarkSavedSnackbar(suraNo, row.ayah, added);
                }
            }

            @Override
            public void onError(Throwable error) {
                if (!isFinishing()) {
                    Toast.makeText(SuraDetailActivity.this,
                            "Failed to save bookmark", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void showBookmarkSavedSnackbar(int sura, int ayah, boolean newlyAdded) {
        View anchor = verseList != null ? verseList : findViewById(android.R.id.content);
        int message = newlyAdded ? R.string.bookmark_saved : R.string.bookmark_already_saved;
        Snackbar.make(anchor, message, Snackbar.LENGTH_LONG)
                .setAction(R.string.bookmark_name_action, v ->
                        DialogUtils.showBookmarkNameDialog(
                                SuraDetailActivity.this,
                                bookmarkController,
                                sura,
                                ayah,
                                null,
                                null))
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

    private void loadVerses(int scrollTo) {
        suraController.loadSuraVersesAsync(suraNo, rows -> {
            if (isFinishing()) {
                return;
            }
            verses = rows;
            adapter.setCurrentSura(suraNo);
            adapter.submitList(rows, () -> {
                verseList.scrollToPosition(scrollTo);
                maybeShowContinueSnackbar();
            });
        });
    }

    private void switchToSura(int newSuraNo) {
        if (newSuraNo < 1 || newSuraNo > 114) {
            return;
        }
        finishCurrentSession();
        suraNo = newSuraNo;
        scrollPosition = 0;
        explicitJump = false;
        nextSuraPromptShown = false;
        readingSession = suraController.onSuraOpened(suraNo, 0);
        pendingContinueOffer = suraController.getContinueOffer(suraNo, 0);
        loadVerses(0);
        updateTitle();
        updateNavButtons();
    }

    private void maybeShowContinueSnackbar() {
        if (pendingContinueOffer == null) {
            return;
        }
        ReadingHistoryController.ContinueOffer offer = pendingContinueOffer;
        pendingContinueOffer = null;
        View anchor = verseList != null ? verseList : findViewById(android.R.id.content);
        String message = getString(R.string.continue_reading_message, offer.sura, offer.ayah);
        Snackbar.make(anchor, message, Snackbar.LENGTH_LONG)
                .setAction(R.string.continue_reading_action, v ->
                        verseList.scrollToPosition(offer.listPosition))
                .show();
    }

    private void setupEndOfSuraPrompt(LinearLayoutManager layoutManager) {
        verseList.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                if (dy <= 0 || nextSuraPromptShown || suraNo >= 114) {
                    return;
                }
                int lastVisible = layoutManager.findLastVisibleItemPosition();
                if (lastVisible >= adapter.getItemCount() - 1) {
                    nextSuraPromptShown = true;
                    showNextSuraSnackbar();
                }
            }
        });
    }

    private void showNextSuraSnackbar() {
        View anchor = verseList != null ? verseList : findViewById(android.R.id.content);
        Snackbar.make(anchor, R.string.sura_end_next_prompt, Snackbar.LENGTH_LONG)
                .setAction(R.string.sura_end_next_action, v -> switchToSura(suraNo + 1))
                .show();
    }

    private void updateTitle() {
        suraController.getSuraHeaderAsync(suraNo, header -> {
            if (!isFinishing() && header != null && getSupportActionBar() != null) {
                getSupportActionBar().setTitle(header.name);
            }
        });
    }

    private void updateNavButtons() {
        if (optionsMenu == null) {
            return;
        }
        MenuItem prev = optionsMenu.findItem(R.id.menu_prev);
        MenuItem next = optionsMenu.findItem(R.id.menu_next);
        if (prev != null) {
            prev.setEnabled(suraNo > 1);
        }
        if (next != null) {
            next.setEnabled(suraNo < 114);
        }
    }
}
