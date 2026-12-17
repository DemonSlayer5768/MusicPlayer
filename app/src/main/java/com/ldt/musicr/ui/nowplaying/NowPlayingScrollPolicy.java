package com.ldt.musicr.ui.nowplaying;

final class NowPlayingScrollPolicy {
    private NowPlayingScrollPolicy() {
    }

    static boolean shouldScroll(float progress, boolean force) {
        return force || progress == 0f || progress == 1f;
    }
}
