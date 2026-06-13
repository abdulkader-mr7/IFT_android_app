package com.tamilquran.ift;

import static org.junit.Assert.assertEquals;

import com.tamilquran.ift.utils.VersePositionHelper;

import org.junit.Test;

public class VersePositionHelperTest {

    @Test
    public void ayahToListPosition_sura1_mapsDirectly() {
        assertEquals(0, VersePositionHelper.ayahToListPosition(1, 1));
        assertEquals(4, VersePositionHelper.ayahToListPosition(1, 5));
    }

    @Test
    public void ayahToListPosition_sura2_accountsForBismillah() {
        assertEquals(1, VersePositionHelper.ayahToListPosition(2, 1));
        assertEquals(5, VersePositionHelper.ayahToListPosition(2, 5));
    }

    @Test
    public void listPositionToAyah_roundTrips() {
        assertEquals(5, VersePositionHelper.listPositionToAyah(1, 4));
        assertEquals(5, VersePositionHelper.listPositionToAyah(2, 5));
    }
}
