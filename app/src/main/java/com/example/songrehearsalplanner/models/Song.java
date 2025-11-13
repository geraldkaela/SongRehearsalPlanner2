package com.example.songrehearsalplanner.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import android.os.Parcel;
import android.os.Parcelable;
import java.util.UUID;

/**
 * Model class representing a song.
 * Implements Parcelable for passing between activities and Room entity for database.
 */
@Entity(tableName = "songs")
public class Song implements Parcelable {
    @PrimaryKey
    private long id;
    private String title;
    private int number;
    private String key;
    private String notes;

    // Constructor
    public Song(long id, String title, int number, String key, String notes) {
        this.id = id;
        this.title = title;
        this.number = number;
        this.key = key;
        this.notes = notes;
    }

    // Constructor without ID (for new songs) - using UUID for uniqueness
    @androidx.room.Ignore
    public Song(String title, int number, String key, String notes) {
        this(Math.abs(UUID.randomUUID().hashCode()), title, number, key, notes);
    }

    // Parcelable implementation
    protected Song(Parcel in) {
        id = in.readLong();
        title = in.readString();
        number = in.readInt();
        key = in.readString();
        notes = in.readString();
    }

    public static final Creator<Song> CREATOR = new Creator<Song>() {
        @Override
        public Song createFromParcel(Parcel in) {
            return new Song(in);
        }

        @Override
        public Song[] newArray(int size) {
            return new Song[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeLong(id);
        dest.writeString(title);
        dest.writeInt(number);
        dest.writeString(key);
        dest.writeString(notes);
    }

    // Getters and Setters
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    @Override
    public String toString() {
        return "Song{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", number=" + number +
                ", key='" + key + '\'' +
                ", notes='" + notes + '\'' +
                '}';
    }
}
