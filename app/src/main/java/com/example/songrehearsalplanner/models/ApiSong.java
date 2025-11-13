package com.example.songrehearsalplanner.models;

import com.google.gson.annotations.SerializedName;

/**
 * API Song model class for Retrofit integration.
 * Matches the Spring Boot API response format exactly.
 */
public class ApiSong {
    @SerializedName("id")
    private Long id;

    @SerializedName("title")
    private String title;

    @SerializedName("number")
    private Integer number;

    @SerializedName("key")
    private String key;

    @SerializedName("notes")
    private String notes;

    // Default constructor
    public ApiSong() {}

    // Constructor with all fields
    public ApiSong(Long id, String title, Integer number, String key, String notes) {
        this.id = id;
        this.title = title;
        this.number = number;
        this.key = key;
        this.notes = notes;
    }

    // Constructor without ID (for creating new songs)
    public ApiSong(String title, Integer number, String key, String notes) {
        this.title = title;
        this.number = number;
        this.key = key;
        this.notes = notes;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getNumber() {
        return number;
    }

    public void setNumber(Integer number) {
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
        return "ApiSong{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", number=" + number +
                ", key='" + key + '\'' +
                ", notes='" + notes + '\'' +
                '}';
    }
}
