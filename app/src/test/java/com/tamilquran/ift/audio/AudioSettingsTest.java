package com.tamilquran.ift.audio;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class AudioSettingsTest {

    @Test
    public void defaultsUseAbdulBasitAndStreamCache() {
        AudioSettings settings = AudioSettings.defaults();

        assertEquals("Abdul_Basit_Murattal_192kbps", settings.reciterFolder);
        assertEquals(AudioPlaybackMode.STREAM_CACHE, settings.playbackMode);
        assertTrue(settings.usesCache());
    }

    @Test
    public void invalidValuesFallBackToDefaults() {
        AudioSettings settings = new AudioSettings("unknown", "bad_mode");

        assertEquals("Abdul_Basit_Murattal_192kbps", settings.reciterFolder);
        assertEquals(AudioPlaybackMode.STREAM_CACHE, settings.playbackMode);
    }

    @Test
    public void streamOnlyDoesNotUseCache() {
        AudioSettings settings = new AudioSettings(
                "Minshawy_Murattal_128kbps",
                AudioPlaybackMode.STREAM_ONLY);

        assertEquals("Minshawy_Murattal_128kbps", settings.reciterFolder);
        assertFalse(settings.usesCache());
    }
}
