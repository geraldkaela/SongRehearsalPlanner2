package com.example.songrehearsalplanner.models;

import com.google.gson.annotations.SerializedName;

/**
 * API Setlist model class for Retrofit integration.
 * Matches the Spring Boot API response format exactly.
 */
public class ApiSetlist {
    @SerializedName("id")
    private Long id;

    @SerializedName("name")
    private String name;

    @SerializedName("date")
    private String date;

    // Default constructor
    public ApiSetlist() {}

    // Constructor with all fields
    public ApiSetlist(Long id, String name, String date) {
        this.id = id;
        this.name = name;
        this.date = date;
    }

    // Constructor without ID (for creating new setlists)
    public ApiSetlist(String name, String date) {
        this.name = name;
        this.date = date;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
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

    @Override
    public String toString() {
        return "ApiSetlist{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", date='" + date + '\'' +
                '}';
    }
}
