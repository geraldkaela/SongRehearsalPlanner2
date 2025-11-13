package com.example.songrehearsalplanner.models;

import com.google.gson.annotations.SerializedName;

/**
 * API SetlistItem model class for Retrofit integration.
 * Matches the Spring Boot API response format exactly.
 */
public class ApiSetlistItem {
    @SerializedName("id")
    private Long id;

    @SerializedName("setlist")
    private ApiSetlist setlist;

    @SerializedName("song")
    private ApiSong song;

    @SerializedName("orderIndex")
    private Integer orderIndex;

    // Default constructor
    public ApiSetlistItem() {}

    // Constructor with all fields
    public ApiSetlistItem(Long id, ApiSetlist setlist, ApiSong song, Integer orderIndex) {
        this.id = id;
        this.setlist = setlist;
        this.song = song;
        this.orderIndex = orderIndex;
    }

    // Constructor without ID (for creating new setlist items)
    public ApiSetlistItem(ApiSetlist setlist, ApiSong song, Integer orderIndex) {
        this.setlist = setlist;
        this.song = song;
        this.orderIndex = orderIndex;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ApiSetlist getSetlist() {
        return setlist;
    }

    public void setSetlist(ApiSetlist setlist) {
        this.setlist = setlist;
    }

    public ApiSong getSong() {
        return song;
    }

    public void setSong(ApiSong song) {
        this.song = song;
    }

    public Integer getOrderIndex() {
        return orderIndex;
    }

    public void setOrderIndex(Integer orderIndex) {
        this.orderIndex = orderIndex;
    }

    @Override
    public String toString() {
        return "ApiSetlistItem{" +
                "id=" + id +
                ", setlist=" + setlist +
                ", song=" + song +
                ", orderIndex=" + orderIndex +
                '}';
    }
}
