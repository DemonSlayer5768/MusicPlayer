package com.ldt.musicr.ui.nowplaying;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class NowPlayingScrollPolicyTest {
    @Test
    public void songChangeScrollsDuringLayerTransition() {
        assertTrue(NowPlayingScrollPolicy.shouldScroll(0.5f, true));
    }

    @Test
    public void ordinaryLayoutUpdateWaitsUntilLayerIsAtAnEndpoint() {
        assertFalse(NowPlayingScrollPolicy.shouldScroll(0.5f, false));
        assertTrue(NowPlayingScrollPolicy.shouldScroll(0f, false));
        assertTrue(NowPlayingScrollPolicy.shouldScroll(1f, false));
    }
}
