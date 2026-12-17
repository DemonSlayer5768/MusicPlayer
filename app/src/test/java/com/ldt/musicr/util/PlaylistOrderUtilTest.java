package com.ldt.musicr.util;

import com.ldt.musicr.model.Playlist;

import org.junit.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;

public class PlaylistOrderUtilTest {
    @Test
    public void libraryOrderKeepsPinnedListsFirstAndAppliesSavedOrder() {
        List<Playlist> playlists = Arrays.asList(
                new Playlist(10, "A"),
                new Playlist(-2, "Recently Played"),
                new Playlist(20, "B"),
                new Playlist(-4, "Favorites"),
                new Playlist(30, "C"),
                new Playlist(-1, "Recently Added"));

        List<Playlist> ordered = PlaylistOrderUtil.orderForLibrary(
                playlists, Arrays.asList(20, -2, 10, -1, -4));

        assertEquals(Arrays.asList(-1, -4, -2, 20, 10, 30), playlistIds(ordered));
    }

    @Test
    public void featuredOrderKeepsPinnedListsFirstAndSortsByMostRecentOpen() {
        List<Playlist> playlists = Arrays.asList(
                new Playlist(10, "A"),
                new Playlist(-2, "Recently Played"),
                new Playlist(20, "B"),
                new Playlist(-4, "Favorites"),
                new Playlist(30, "C"),
                new Playlist(-1, "Recently Added"));
        Map<Integer, Long> lastOpened = new HashMap<>();
        lastOpened.put(10, 100L);
        lastOpened.put(20, 300L);

        List<Playlist> ordered = PlaylistOrderUtil.orderForFeatured(playlists, lastOpened);

        assertEquals(Arrays.asList(-1, -4, -2, 20, 10, 30), playlistIds(ordered));
    }

    private static List<Integer> playlistIds(List<Playlist> playlists) {
        Integer[] ids = new Integer[playlists.size()];
        for (int i = 0; i < playlists.size(); i++) {
            ids[i] = playlists.get(i).id;
        }
        return Arrays.asList(ids);
    }
}
