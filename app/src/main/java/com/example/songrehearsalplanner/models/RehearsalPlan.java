package com.example.songrehearsalplanner.models;

import android.os.Parcel;
import android.os.Parcelable;

import java.util.ArrayList;
import java.util.List;

/**
 * Model class representing a rehearsal plan.
 * Implements Parcelable for passing between activities.
 */
public class RehearsalPlan implements Parcelable {
    private long id;
    private String name;
    private String date; // Format: yyyy-MM-dd
    private List<Long> songIds;
    private long totalPracticeTime; // in milliseconds

    // Constructor
    public RehearsalPlan(long id, String name, String date, List<Long> songIds, long totalPracticeTime) {
        this.id = id;
        this.name = name;
        this.date = date;
        this.songIds = songIds != null ? songIds : new ArrayList<>();
        this.totalPracticeTime = totalPracticeTime;
    }

    // Constructor without ID (for new plans)
    public RehearsalPlan(String name, String date) {
        this(System.currentTimeMillis(), name, date, new ArrayList<>(), 0);
    }

    // Parcelable implementation
    protected RehearsalPlan(Parcel in) {
        id = in.readLong();
        name = in.readString();
        date = in.readString();
        songIds = new ArrayList<>();
        in.readList(songIds, Long.class.getClassLoader());
        totalPracticeTime = in.readLong();
    }

    public static final Creator<RehearsalPlan> CREATOR = new Creator<RehearsalPlan>() {
        @Override
        public RehearsalPlan createFromParcel(Parcel in) {
            return new RehearsalPlan(in);
        }

        @Override
        public RehearsalPlan[] newArray(int size) {
            return new RehearsalPlan[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeLong(id);
        dest.writeString(name);
        dest.writeString(date);
        dest.writeList(songIds);
        dest.writeLong(totalPracticeTime);
    }

    // Getters and Setters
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

    public List<Long> getSongIds() {
        return songIds;
    }

    public void setSongIds(List<Long> songIds) {
        this.songIds = songIds;
    }

    public long getTotalPracticeTime() {
        return totalPracticeTime;
    }

    public void setTotalPracticeTime(long totalPracticeTime) {
        this.totalPracticeTime = totalPracticeTime;
    }

    // Helper methods
    public void addSong(long songId) {
        if (!songIds.contains(songId)) {
            songIds.add(songId);
        }
    }

    public void removeSong(long songId) {
        songIds.remove(songId);
    }

    public int getSongCount() {
        return songIds.size();
    }

    @Override
    public String toString() {
        return "RehearsalPlan{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", date='" + date + '\'' +
                ", songCount=" + songIds.size() +
                ", totalPracticeTime=" + totalPracticeTime +
                '}';
    }
}
