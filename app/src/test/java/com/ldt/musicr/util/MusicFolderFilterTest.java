package com.ldt.musicr.util;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class MusicFolderFilterTest {
    @Test
    public void allowsFolderAndNestedFiles() {
        assertTrue(MusicFolderFilter.isPathAllowed("/music", "/music"));
        assertTrue(MusicFolderFilter.isPathAllowed("/music", "/music/album/song.mp3"));
        assertTrue(MusicFolderFilter.isPathAllowed("/music/", "/music/album/song.mp3"));
    }

    @Test
    public void doesNotMatchSiblingFolderPrefixes() {
        assertFalse(MusicFolderFilter.isPathAllowed("/music", "/music-old/song.mp3"));
        assertFalse(MusicFolderFilter.isPathAllowed("/music", null));
    }

    @Test
    public void emptyFolderKeepsExistingLibraryBehavior() {
        assertTrue(MusicFolderFilter.isPathAllowed("", "/anywhere/song.mp3"));
    }
}
