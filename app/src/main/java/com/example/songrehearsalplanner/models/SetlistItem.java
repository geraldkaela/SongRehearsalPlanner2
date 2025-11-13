package com.example.songrehearsalplanner.models;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Entity representing an item in a setlist, linking songs to setlists with order.
 */
@Entity(tableName = "setlist_items",
        foreignKeys = {
            @ForeignKey(entity = Setlist.class, parentColumns = "id", childColumns = "setlistId"),
            @ForeignKey(entity = Song.class, parentColumns = "id", childColumns = "songId")
        },
        indices = {
            @Index(value = "setlistId"),
            @Index(value = "songId")
        })
public class SetlistItem {
    @PrimaryKey(autoGenerate = true)
    private long id;
    private long setlistId;
    private long songId;
    private int orderIndex;

    @Ignore
    private Song song; // Transient field for display, not stored in DB

    public SetlistItem(long setlistId, long songId, int orderIndex) {
        this.setlistId = setlistId;
        this.songId = songId;
        this.orderIndex = orderIndex;
        this.song = null;
    }

    public Song getSong() {
        return song;
    }

    public void setSong(Song song) {
        this.song = song;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getSetlistId() {
        return setlistId;
    }

    public void setSetlistId(long setlistId) {
        this.setlistId = setlistId;
    }

    public long getSongId() {
        return songId;
    }

    public void setSongId(long songId) {
        this.songId = songId;
    }

    public int getOrderIndex() {
        return orderIndex;
    }

    public void setOrderIndex(int orderIndex) {
        this.orderIndex = orderIndex;
    }
}
