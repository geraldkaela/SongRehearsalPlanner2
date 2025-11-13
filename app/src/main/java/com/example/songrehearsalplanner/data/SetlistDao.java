package com.example.songrehearsalplanner.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;
import androidx.lifecycle.LiveData;
import com.example.songrehearsalplanner.models.Setlist;
import java.util.List;

/**
 * DAO for Setlist entity.
 */
@Dao
public interface SetlistDao {

    @Insert
    long insert(Setlist setlist);

    @Update
    void update(Setlist setlist);

    @Delete
    void delete(Setlist setlist);

    @Query("SELECT * FROM setlists ORDER BY date DESC")
    LiveData<List<Setlist>> getAllSetlists();

    @Query("SELECT * FROM setlists ORDER BY date DESC")
    List<Setlist> getAllSetlistsSync();

    @Query("SELECT * FROM setlists WHERE id = :id")
    Setlist getSetlistById(long id);

    @Query("SELECT * FROM setlists WHERE date >= :currentDate ORDER BY date LIMIT 1")
    Setlist getNextRehearsal(String currentDate);
}
