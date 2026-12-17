package com.ldt.musicr.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.util.Log;

import androidx.annotation.NonNull;

import com.ldt.musicr.loader.medialoader.PlaylistLoader;
import com.ldt.musicr.model.Playlist;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class PlaylistOrderUtil {
    private static final String TAG = "PlaylistOrderUtil";
    private static final String LIBRARY_ORDER_KEY = "library_playlist_order";
    private static final String LAST_OPENED_PREFIX = "playlist_last_opened_";

    private static final int[] PINNED_PLAYLIST_IDS = {
            PlaylistLoader.ID_LAST_ADDED,
            PlaylistLoader.ID_FAVORITES,
            PlaylistLoader.ID_RECENTLY_PLAYED
    };

    private PlaylistOrderUtil() {
    }

    @NonNull
    public static List<Playlist> orderForLibrary(@NonNull Context context, @NonNull List<Playlist> playlists) {
        String encodedOrder = getPreferences(context).getString(LIBRARY_ORDER_KEY, "");
        List<Integer> savedOrder = parseIds(encodedOrder);
        return orderForLibrary(playlists, savedOrder);
    }

    @NonNull
    static List<Playlist> orderForLibrary(@NonNull List<Playlist> playlists, @NonNull List<Integer> savedOrder) {
        ArrayList<Playlist> ordered = pinnedFirst(playlists);
        ArrayList<Playlist> customPlaylists = new ArrayList<>();
        Map<Integer, Playlist> customPlaylistsById = new HashMap<>();

        for (Playlist playlist : playlists) {
            if (!isPinned(playlist)) {
                customPlaylists.add(playlist);
                customPlaylistsById.put(playlist.id, playlist);
            }
        }

        Set<Integer> addedIds = new HashSet<>();
        for (Integer id : savedOrder) {
            Playlist playlist = customPlaylistsById.get(id);
            if (playlist != null && addedIds.add(id)) {
                ordered.add(playlist);
            }
        }
        for (Playlist playlist : customPlaylists) {
            if (addedIds.add(playlist.id)) {
                ordered.add(playlist);
            }
        }
        return ordered;
    }

    @NonNull
    public static List<Playlist> orderForFeatured(@NonNull Context context, @NonNull List<Playlist> playlists) {
        SharedPreferences preferences = getPreferences(context);
        Map<Integer, Long> lastOpened = new HashMap<>();
        for (Playlist playlist : playlists) {
            if (!isPinned(playlist)) {
                lastOpened.put(playlist.id, preferences.getLong(openedKey(playlist.id), 0L));
            }
        }
        return orderForFeatured(playlists, lastOpened);
    }

    @NonNull
    static List<Playlist> orderForFeatured(
            @NonNull List<Playlist> playlists,
            @NonNull Map<Integer, Long> lastOpened) {
        ArrayList<Playlist> ordered = pinnedFirst(playlists);
        ArrayList<Playlist> customPlaylists = new ArrayList<>();
        for (Playlist playlist : playlists) {
            if (!isPinned(playlist)) {
                customPlaylists.add(playlist);
            }
        }
        Collections.sort(customPlaylists, (first, second) -> Long.compare(
                getLastOpened(lastOpened, second.id),
                getLastOpened(lastOpened, first.id)));
        ordered.addAll(customPlaylists);
        return ordered;
    }

    public static void saveLibraryOrder(@NonNull Context context, @NonNull List<Playlist> playlists) {
        StringBuilder encodedOrder = new StringBuilder();
        for (Playlist playlist : playlists) {
            if (isPinned(playlist)) {
                continue;
            }
            if (encodedOrder.length() > 0) {
                encodedOrder.append(',');
            }
            encodedOrder.append(playlist.id);
        }
        getPreferences(context).edit().putString(LIBRARY_ORDER_KEY, encodedOrder.toString()).apply();
    }

    public static void recordOpened(@NonNull Context context, @NonNull Playlist playlist) {
        if (!isPinned(playlist)) {
            getPreferences(context).edit()
                    .putLong(openedKey(playlist.id), System.currentTimeMillis())
                    .apply();
        }
    }

    public static boolean canMove(@NonNull Playlist playlist) {
        return !isPinned(playlist);
    }

    private static boolean isPinned(@NonNull Playlist playlist) {
        for (int id : PINNED_PLAYLIST_IDS) {
            if (playlist.id == id) {
                return true;
            }
        }
        return false;
    }

    @NonNull
    private static ArrayList<Playlist> pinnedFirst(@NonNull List<Playlist> playlists) {
        ArrayList<Playlist> pinned = new ArrayList<>(PINNED_PLAYLIST_IDS.length);
        for (int pinnedId : PINNED_PLAYLIST_IDS) {
            for (Playlist playlist : playlists) {
                if (playlist.id == pinnedId) {
                    pinned.add(playlist);
                    break;
                }
            }
        }
        return pinned;
    }

    @NonNull
    private static List<Integer> parseIds(@NonNull String encodedOrder) {
        ArrayList<Integer> ids = new ArrayList<>();
        if (encodedOrder.isEmpty()) {
            return ids;
        }
        for (String value : encodedOrder.split(",")) {
            try {
                ids.add(Integer.parseInt(value));
            } catch (NumberFormatException exception) {
                Log.w(TAG, "Ignoring invalid playlist ID in saved order: " + value, exception);
            }
        }
        return ids;
    }

    private static String openedKey(int playlistId) {
        return LAST_OPENED_PREFIX + playlistId;
    }

    private static long getLastOpened(Map<Integer, Long> lastOpened, int playlistId) {
        Long timestamp = lastOpened.get(playlistId);
        return timestamp == null ? 0L : timestamp;
    }

    @NonNull
    private static SharedPreferences getPreferences(@NonNull Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context.getApplicationContext());
    }
}
