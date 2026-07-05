package com.tamilquran.ift.controller;

import com.tamilquran.ift.model.entity.ReadingHistory;
import com.tamilquran.ift.model.entity.SuraProgress;
import com.tamilquran.ift.model.preference.ReadingHistoryStore;
import com.tamilquran.ift.utils.VersePositionHelper;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class ReadingHistoryController {

    public static final int MIN_READING_SECONDS = 15;
    public static final int MIN_SCROLL_VERSES = 3;
    public static final int MAX_REFERENCES = 3;

    private final ReadingHistoryStore store;
    private ReadingHistory history;

    public ReadingHistoryController(ReadingHistoryStore store) {
        this.store = store;
        this.history = store.load();
    }

    public static final class ReadingSession {
        public final long startTimeMs;
        public final int startListPosition;

        public ReadingSession(long startTimeMs, int startListPosition) {
            this.startTimeMs = startTimeMs;
            this.startListPosition = startListPosition;
        }
    }

    public static final class ContinueOffer {
        public final int sura;
        public final int listPosition;
        public final int ayah;

        public ContinueOffer(int sura, int listPosition, int ayah) {
            this.sura = sura;
            this.listPosition = listPosition;
            this.ayah = ayah;
        }
    }

    public static final class HomeSlot {
        public final int sura;
        public final int listPosition;
        public final boolean primary;

        public HomeSlot(int sura, int listPosition, boolean primary) {
            this.sura = sura;
            this.listPosition = listPosition;
            this.primary = primary;
        }
    }

    public ReadingSession onSuraOpened(int suraNo, int intentListPosition) {
        addReferenceIfNeeded(suraNo, intentListPosition);
        store.save(history);
        return new ReadingSession(System.currentTimeMillis(), intentListPosition);
    }

    public ContinueOffer getContinueOffer(int suraNo, int intentListPosition) {
        if (intentListPosition > 0) {
            return null;
        }
        SuraProgress saved = history.progressBySura.get(suraNo);
        if (saved == null || saved.listPosition <= 0) {
            return null;
        }
        int ayah = VersePositionHelper.listPositionToAyah(suraNo, saved.listPosition);
        if (ayah <= 0) {
            return null;
        }
        return new ContinueOffer(suraNo, saved.listPosition, ayah);
    }

    public void onSuraPaused(int suraNo, int listPosition, ReadingSession session) {
        long now = System.currentTimeMillis();
        SuraProgress progress = new SuraProgress(suraNo, listPosition, now);
        history.progressBySura.put(suraNo, progress);

        boolean activeReading = isActiveReading(session, listPosition);
        if (activeReading) {
            history.primary = progress.copy();
            removeFromReferences(suraNo);
        } else if (history.primary != null && history.primary.sura == suraNo) {
            history.primary.listPosition = listPosition;
            history.primary.updatedAt = now;
        } else if (history.primary == null || history.primary.sura != suraNo) {
            updateReferencePosition(suraNo, listPosition, now);
        }

        store.save(history);
    }

    public List<HomeSlot> getHomeSlots() {
        history = store.load();
        List<HomeSlot> slots = new ArrayList<>();
        if (history.primary != null) {
            slots.add(new HomeSlot(
                    history.primary.sura,
                    history.primary.listPosition,
                    true));
        }
        for (SuraProgress ref : history.references) {
            if (history.primary != null && ref.sura == history.primary.sura) {
                continue;
            }
            slots.add(new HomeSlot(ref.sura, ref.listPosition, false));
            if (slots.size() >= 4) {
                break;
            }
        }
        return slots;
    }

    private boolean isActiveReading(ReadingSession session, int endListPosition) {
        if (session == null) {
            return false;
        }
        long elapsedSeconds = (System.currentTimeMillis() - session.startTimeMs) / 1000L;
        int scrollDelta = Math.abs(endListPosition - session.startListPosition);
        return elapsedSeconds >= MIN_READING_SECONDS || scrollDelta >= MIN_SCROLL_VERSES;
    }

    private void addReferenceIfNeeded(int suraNo, int listPosition) {
        if (history.primary != null && history.primary.sura == suraNo) {
            return;
        }
        long now = System.currentTimeMillis();
        removeFromReferences(suraNo);
        history.references.add(0, new SuraProgress(suraNo, listPosition, now));
        while (history.references.size() > MAX_REFERENCES) {
            history.references.remove(history.references.size() - 1);
        }
    }

    private void updateReferencePosition(int suraNo, int listPosition, long updatedAt) {
        for (SuraProgress ref : history.references) {
            if (ref.sura == suraNo) {
                ref.listPosition = listPosition;
                ref.updatedAt = updatedAt;
                return;
            }
        }
    }

    private void removeFromReferences(int suraNo) {
        Iterator<SuraProgress> iterator = history.references.iterator();
        while (iterator.hasNext()) {
            if (iterator.next().sura == suraNo) {
                iterator.remove();
            }
        }
    }
}
