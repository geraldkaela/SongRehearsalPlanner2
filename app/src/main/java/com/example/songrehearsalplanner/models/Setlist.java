package com.example.songrehearsalplanner.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Entity representing a setlist.
 */
@Entity(tableName = "setlists")
public class Setlist {
    @PrimaryKey(autoGenerate = true)
    private long id;
    private String name;
    private String date;

    public Setlist(String name, String date) {
        this.name = name;
        this.date = date;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }
}
