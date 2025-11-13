package com.example.songrehearsalplanner.data;

import androidx.room.Database;
import androidx.room.RoomDatabase;
import com.example.songrehearsalplanner.models.Song;
import com.example.songrehearsalplanner.models.Setlist;
import com.example.songrehearsalplanner.models.SetlistItem;

/**
 * Room database for the Song Rehearsal Planner app.
 */
@Database(entities = {Song.class, Setlist.class, SetlistItem.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract SongDao songDao();
    public abstract SetlistDao setlistDao();
    public abstract SetlistItemDao setlistItemDao();
}
