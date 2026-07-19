package com.tamilquran.ift.audio;

import android.content.Context;
import android.net.Uri;

import androidx.media3.common.C;
import androidx.media3.common.MediaItem;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.database.StandaloneDatabaseProvider;
import androidx.media3.datasource.DataSource;
import androidx.media3.datasource.DataSpec;
import androidx.media3.datasource.DefaultDataSource;
import androidx.media3.datasource.DefaultHttpDataSource;
import androidx.media3.datasource.FileDataSource;
import androidx.media3.datasource.cache.CacheDataSink;
import androidx.media3.datasource.cache.CacheDataSource;
import androidx.media3.datasource.cache.CacheWriter;
import androidx.media3.datasource.cache.ContentMetadata;
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor;
import androidx.media3.datasource.cache.SimpleCache;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.source.ProgressiveMediaSource;

import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@UnstableApi
public final class QuranAudioPlayer {

    private static final long MAX_CACHE_BYTES = 500L * 1024L * 1024L;
    private static SimpleCache sharedCache;
    private static final ExecutorService CACHE_EXECUTOR = Executors.newFixedThreadPool(2);
    private static final Set<String> CACHE_WRITES_IN_PROGRESS =
            Collections.synchronizedSet(new HashSet<>());

    public interface Listener {
        void onAudioPrepared();

        void onAudioCompleted();

        void onAudioError(Throwable error);
    }

    private final Context appContext;
    private final Listener listener;
    private ExoPlayer player;
    private boolean preparing;
    private boolean preparedDispatched;

    public QuranAudioPlayer(Context context, Listener listener) {
        this.appContext = context.getApplicationContext();
        this.listener = listener;
    }

    public void play(String url, String cacheKey, boolean useCache, boolean allowNetwork) {
        stop();
        preparing = true;
        preparedDispatched = false;

        player = new ExoPlayer.Builder(appContext).build();
        player.addListener(new Player.Listener() {
            @Override
            public void onPlaybackStateChanged(int playbackState) {
                if (playbackState == Player.STATE_READY && !preparedDispatched) {
                    preparing = false;
                    preparedDispatched = true;
                    listener.onAudioPrepared();
                } else if (playbackState == Player.STATE_ENDED) {
                    listener.onAudioCompleted();
                }
            }

            @Override
            public void onPlayerError(PlaybackException error) {
                preparing = false;
                listener.onAudioError(error);
            }
        });

        MediaItem mediaItem = new MediaItem.Builder()
                .setUri(url)
                .setCustomCacheKey(cacheKey)
                .build();
        DataSource.Factory dataSourceFactory;
        if (useCache && allowNetwork) {
            dataSourceFactory = buildStreamOnlyDataSourceFactory();
            startFullCacheWrite(url, cacheKey);
        } else if (useCache) {
            dataSourceFactory = buildReadOnlyCacheDataSourceFactory();
        } else {
            dataSourceFactory = buildStreamOnlyDataSourceFactory();
        }
        player.setMediaSource(new ProgressiveMediaSource.Factory(dataSourceFactory)
                .createMediaSource(mediaItem));
        player.prepare();
        player.play();
    }

    public void pause() {
        if (player != null && player.isPlaying()) {
            player.pause();
        }
    }

    public void resume() {
        if (player != null) {
            player.play();
        }
    }

    public void stop() {
        preparing = false;
        preparedDispatched = false;
        if (player != null) {
            ExoPlayer currentPlayer = player;
            player = null;
            currentPlayer.release();
        }
    }

    public boolean isPreparing() {
        return preparing;
    }

    public long getCurrentPositionMs() {
        return player != null ? Math.max(0L, player.getCurrentPosition()) : 0L;
    }

    public long getDurationMs() {
        if (player == null) {
            return C.TIME_UNSET;
        }
        long duration = player.getDuration();
        return duration > 0 ? duration : C.TIME_UNSET;
    }

    public void prefetch(String url, String cacheKey, boolean allowNetwork) {
        if (allowNetwork) {
            startFullCacheWrite(url, cacheKey);
        }
    }

    public boolean isFullyCached(String cacheKey) {
        SimpleCache cache = getCache(appContext);
        long contentLength = ContentMetadata.getContentLength(cache.getContentMetadata(cacheKey));
        return contentLength != C.LENGTH_UNSET
                && contentLength > 0
                && cache.isCached(cacheKey, 0, contentLength);
    }

    private DataSource.Factory buildStreamOnlyDataSourceFactory() {
        return new DefaultDataSource.Factory(appContext, buildHttpDataSourceFactory());
    }

    private DataSource.Factory buildReadOnlyCacheDataSourceFactory() {
        return new CacheDataSource.Factory()
                .setCache(getCache(appContext))
                .setCacheReadDataSourceFactory(new FileDataSource.Factory())
                .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR);
    }

    private void startFullCacheWrite(String url, String cacheKey) {
        if (isFullyCached(cacheKey) || !CACHE_WRITES_IN_PROGRESS.add(cacheKey)) {
            return;
        }
        CACHE_EXECUTOR.execute(() -> {
            try {
                CacheDataSource cacheDataSource = new CacheDataSource.Factory()
                        .setCache(getCache(appContext))
                        .setUpstreamDataSourceFactory(buildHttpDataSourceFactory())
                        .setCacheWriteDataSinkFactory(new CacheDataSink.Factory()
                                .setCache(getCache(appContext))
                                .setFragmentSize(2L * 1024L * 1024L))
                        .createDataSource();
                DataSpec dataSpec = new DataSpec(Uri.parse(url), 0, C.LENGTH_UNSET, cacheKey);
                new CacheWriter(
                        cacheDataSource,
                        dataSpec,
                        new byte[CacheWriter.DEFAULT_BUFFER_SIZE_BYTES],
                        null).cache();
            } catch (IOException ignored) {
                // Playback already handles user-facing errors; cache failures are best-effort.
            } finally {
                CACHE_WRITES_IN_PROGRESS.remove(cacheKey);
            }
        });
    }

    private DataSource.Factory buildHttpDataSourceFactory() {
        return new DefaultHttpDataSource.Factory()
                .setAllowCrossProtocolRedirects(true);
    }

    private static synchronized SimpleCache getCache(Context context) {
        if (sharedCache == null) {
            File cacheDir = new File(context.getFilesDir(), "audio_cache");
            sharedCache = new SimpleCache(
                    cacheDir,
                    new LeastRecentlyUsedCacheEvictor(MAX_CACHE_BYTES),
                    new StandaloneDatabaseProvider(context));
        }
        return sharedCache;
    }
}
