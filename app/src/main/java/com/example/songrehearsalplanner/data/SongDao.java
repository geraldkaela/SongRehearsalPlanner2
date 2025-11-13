package com.example.songrehearsalplanner.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;
import androidx.lifecycle.LiveData;
import com.example.songrehearsalplanner.models.Song;
import java.util.List;

/**
 * DAO for Song entity.
 */
@Dao
public interface SongDao {

    @Insert
    long insert(Song song);

    @Update
    void update(Song song);

    @Delete
    void delete(Song song);

    @Query("SELECT * FROM songs ORDER BY number")
    LiveData<List<Song>> getAllSongs();

    @Query("SELECT * FROM songs ORDER BY number")
    List<Song> getAllSongsSync();

    @Query("SELECT * FROM songs WHERE id = :id")
    Song getSongById(long id);

    @Query("SELECT COUNT(*) FROM songs WHERE number = :number")
    int getCountByNumber(int number);
}
