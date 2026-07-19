package com.tamilquran.ift.audio;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class AyahAudioUrlBuilderTest {

    @Test
    public void buildUrl_formatsAyahFiles() {
        assertEquals(
                "https://everyayah.com/data/Abdul_Basit_Murattal_192kbps/001001.mp3",
                AyahAudioUrlBuilder.buildUrl(1, 1));
        assertEquals(
                "https://everyayah.com/data/Abdul_Basit_Murattal_192kbps/002001.mp3",
                AyahAudioUrlBuilder.buildUrl(2, 1));
        assertEquals(
                "https://everyayah.com/data/Abdul_Basit_Murattal_192kbps/002000.mp3",
                AyahAudioUrlBuilder.buildUrl(2, 0));
    }

    @Test
    public void buildUrl_usesSelectedReciter() {
        assertEquals(
                "https://everyayah.com/data/Husary_128kbps/002255.mp3",
                AyahAudioUrlBuilder.buildUrl("Husary_128kbps", 2, 255));
    }

    @Test
    public void buildCacheKey_separatesRecitersAndAyahs() {
        assertEquals(
                "Abdul_Basit_Murattal_192kbps/001001.mp3",
                AyahAudioUrlBuilder.buildCacheKey("Abdul_Basit_Murattal_192kbps", 1, 1));
        assertEquals(
                "Husary_128kbps/001001.mp3",
                AyahAudioUrlBuilder.buildCacheKey("Husary_128kbps", 1, 1));
    }

    @Test(expected = IllegalArgumentException.class)
    public void buildUrl_rejectsInvalidSura() {
        AyahAudioUrlBuilder.buildUrl(0, 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void buildUrl_rejectsInvalidAyah() {
        AyahAudioUrlBuilder.buildUrl(1, -1);
    }
}
