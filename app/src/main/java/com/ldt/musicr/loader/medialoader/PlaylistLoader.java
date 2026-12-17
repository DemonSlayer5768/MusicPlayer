package com.ldt.musicr.loader.medialoader;

import android.content.Context;
import android.database.Cursor;
import android.provider.BaseColumns;
import android.provider.MediaStore;
import android.provider.MediaStore.Audio.PlaylistsColumns;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import android.util.Log;

import com.ldt.musicr.R;
import com.ldt.musicr.model.Playlist;

import java.util.ArrayList;

public class PlaylistLoader {
    private static final String TAG = "PlaylistLoader";
    public static final int ID_LAST_ADDED = -1;
    public static final int ID_RECENTLY_PLAYED = -2;
    public static final int ID_FAVORITES = -4;


    @NonNull
    public static ArrayList<Playlist> getAllPlaylists(@NonNull final Context context) {
        return getAllPlaylists(makePlaylistCursor(context, null, null));
    }

    public static ArrayList<Playlist> getAllPlaylistsWithAuto(@NonNull final  Context context) {
        ArrayList<Playlist> playlists = new ArrayList<>();
        playlists.add(new Playlist(ID_LAST_ADDED, context.getString(R.string.playlist_last_added)));
        playlists.add(new Playlist(ID_FAVORITES, context.getString(R.string.favorites)));
        playlists.add(new Playlist(ID_RECENTLY_PLAYED, context.getString(R.string.playlist_recently_played)));
        String favoritesName = context.getString(R.string.favorites);
        for (Playlist playlist : getAllPlaylists(context)) {
            if (!favoritesName.equals(playlist.name)) {
                playlists.add(playlist);
            }
        }
        for (Playlist p :
                playlists) {
            Log.d(TAG, "getAllPlaylistsWithAuto: id = "+p.id+", name = "+p.name);
        }
        return playlists;
    }

    @NonNull
    public static Playlist getPlaylist(@NonNull final Context context, final int playlistId) {
        return getPlaylist(makePlaylistCursor(
                context,
                BaseColumns._ID + "=?",
                new String[]{
                        String.valueOf(playlistId)
                }
        ));
    }

    @NonNull
    public static Playlist getPlaylist(@NonNull final Context context, final String playlistName) {
        return getPlaylist(makePlaylistCursor(
                context,
                PlaylistsColumns.NAME + "=?",
                new String[]{
                        playlistName
                }
        ));
    }

    @NonNull
    public static Playlist getPlaylist(@Nullable final Cursor cursor) {
        Playlist playlist = new Playlist();

        if (cursor != null && cursor.moveToFirst()) {
            playlist = getPlaylistFromCursorImpl(cursor);
        }
        if (cursor != null)
            cursor.close();
        return playlist;
    }

    @NonNull
    public static ArrayList<Playlist> getAllPlaylists(@Nullable final Cursor cursor) {
        ArrayList<Playlist> playlists = new ArrayList<>();

        if (cursor != null && cursor.moveToFirst()) {
            do {
                playlists.add(getPlaylistFromCursorImpl(cursor));
            } while (cursor.moveToNext());
        }
        if (cursor != null)
            cursor.close();
        return playlists;
    }

    @NonNull
    private static Playlist getPlaylistFromCursorImpl(@NonNull final Cursor cursor) {
        final int id = cursor.getInt(0);
        final String name = cursor.getString(1);
        return new Playlist(id, name);
    }

    @Nullable
    public static Cursor makePlaylistCursor(@NonNull final Context context, final String selection, final String[] values) {
        try {
            return context.getContentResolver().query(MediaStore.Audio.Playlists.EXTERNAL_CONTENT_URI,
                    new String[]{
                        /* 0 */
                            BaseColumns._ID,
                        /* 1 */
                            PlaylistsColumns.NAME
                    }, selection, values, MediaStore.Audio.Playlists.DEFAULT_SORT_ORDER);
        } catch (Exception e) {
            return null;
        }
    }
}