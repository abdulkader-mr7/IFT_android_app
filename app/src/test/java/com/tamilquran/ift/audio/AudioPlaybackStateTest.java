package com.tamilquran.ift.audio;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class AudioPlaybackStateTest {

    @Test
    public void transitionsTrackCurrentAyah() {
        AudioPlaybackState state = AudioPlaybackState.loading(2, 1);
        assertEquals(AudioPlaybackState.Status.LOADING, state.getStatus());
        assertTrue(state.isActive());
        assertTrue(state.isFor(2, 1));

        state = state.playing();
        assertEquals(AudioPlaybackState.Status.PLAYING, state.getStatus());
        assertTrue(state.isFor(2, 1));

        state = state.paused();
        assertEquals(AudioPlaybackState.Status.PAUSED, state.getStatus());
        assertTrue(state.isActive());
    }

    @Test
    public void idleAndErrorAreTerminalStates() {
        AudioPlaybackState idle = AudioPlaybackState.idle();
        assertEquals(AudioPlaybackState.Status.IDLE, idle.getStatus());
        assertFalse(idle.isActive());

        AudioPlaybackState error = AudioPlaybackState.loading(1, 1).error("Failed");
        assertEquals(AudioPlaybackState.Status.ERROR, error.getStatus());
        assertEquals("Failed", error.getErrorMessage());
        assertFalse(error.isActive());
    }
}
