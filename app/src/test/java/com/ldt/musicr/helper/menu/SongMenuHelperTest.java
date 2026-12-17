package com.ldt.musicr.helper.menu;

import com.ldt.musicr.R;

import org.junit.Test;

import static org.junit.Assert.assertArrayEquals;

public class SongMenuHelperTest {
    @Test
    public void favoriteMenuShowsRemoveOptionForFavoriteSong() {
        int[] options = {R.string.play_next, R.string.add_to_favorites};

        assertArrayEquals(
                new int[]{R.string.play_next, R.string.remove_from_favorites},
                SongMenuHelper.resolveFavoriteOptions(options, true));
    }

    @Test
    public void favoriteMenuKeepsAddOptionForNonFavoriteSong() {
        int[] options = {R.string.play_next, R.string.add_to_favorites};

        assertArrayEquals(options, SongMenuHelper.resolveFavoriteOptions(options, false));
    }
}
