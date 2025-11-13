package com.example.songrehearsalplanner.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;
import androidx.room.Transaction;
import androidx.lifecycle.LiveData;
import com.example.songrehearsalplanner.models.SetlistItem;
import java.util.List;

/**
 * DAO for SetlistItem entity.
 */
@Dao
public interface SetlistItemDao {

    @Insert
    long insert(SetlistItem item);

    @Update
    void update(SetlistItem item);

    @Delete
    void delete(SetlistItem item);

    @Query("SELECT * FROM setlist_items WHERE setlistId = :setlistId ORDER BY orderIndex")
    LiveData<List<SetlistItem>> getItemsBySetlist(long setlistId);

    @Query("SELECT * FROM setlist_items ORDER BY setlistId, orderIndex")
    List<SetlistItem> getAllSetlistItemsSync();

    @Query("SELECT COUNT(*) FROM setlist_items WHERE setlistId = :setlistId AND songId = :songId")
    int getCountBySetlistAndSong(long setlistId, long songId);

    @Query("SELECT MAX(orderIndex) FROM setlist_items WHERE setlistId = :setlistId")
    Integer getMaxOrderIndex(long setlistId);

    @Query("UPDATE setlist_items SET orderIndex = orderIndex - 1 WHERE setlistId = :setlistId AND orderIndex > :position")
    void shiftOrderIndicesDown(long setlistId, int position);

    @Query("UPDATE setlist_items SET orderIndex = orderIndex + 1 WHERE setlistId = :setlistId AND orderIndex >= :position")
    void shiftOrderIndicesUp(long setlistId, int position);

    @Transaction
    default void addItemToSetlist(SetlistItem item) {
        // Check for duplicates
        if (getCountBySetlistAndSong(item.getSetlistId(), item.getSongId()) > 0) {
            throw new RuntimeException("Song already exists in setlist");
        }
        // Set order index
        Integer maxOrder = getMaxOrderIndex(item.getSetlistId());
        item.setOrderIndex(maxOrder != null ? maxOrder + 1 : 0);
        insert(item);
    }
}
