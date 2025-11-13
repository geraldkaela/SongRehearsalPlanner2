package com.example.songrehearsalplanner.api;

import com.example.songrehearsalplanner.models.ApiSong;
import com.example.songrehearsalplanner.models.ApiSetlist;
import com.example.songrehearsalplanner.models.ApiSetlistItem;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

/**
 * Retrofit API service interface for Song Rehearsal Planner API.
 * Defines all CRUD endpoints for songs, setlists, and setlist items.
 */
public interface SongRehearsalApiService {

    // ================================
    // SONGS CRUD OPERATIONS
    // ================================

    /**
     * Get all songs from the API
     */
    @GET("songs")
    Call<List<ApiSong>> getAllSongs();

    /**
     * Get a specific song by ID
     */
    @GET("songs/{id}")
    Call<ApiSong> getSongById(@Path("id") Long id);

    /**
     * Create a new song
     */
    @POST("songs")
    Call<ApiSong> createSong(@Body ApiSong song);

    /**
     * Update an existing song
     */
    @PUT("songs/{id}")
    Call<ApiSong> updateSong(@Path("id") Long id, @Body ApiSong song);

    /**
     * Delete a song
     */
    @DELETE("songs/{id}")
    Call<Void> deleteSong(@Path("id") Long id);

    // ================================
    // SETLISTS CRUD OPERATIONS
    // ================================

    /**
     * Get all setlists from the API
     */
    @GET("setlists")
    Call<List<ApiSetlist>> getAllSetlists();

    /**
     * Get a specific setlist by ID
     */
    @GET("setlists/{id}")
    Call<ApiSetlist> getSetlistById(@Path("id") Long id);

    /**
     * Create a new setlist
     */
    @POST("setlists")
    Call<ApiSetlist> createSetlist(@Body ApiSetlist setlist);

    /**
     * Update an existing setlist
     */
    @PUT("setlists/{id}")
    Call<ApiSetlist> updateSetlist(@Path("id") Long id, @Body ApiSetlist setlist);

    /**
     * Delete a setlist
     */
    @DELETE("setlists/{id}")
    Call<Void> deleteSetlist(@Path("id") Long id);

    // ================================
    // SETLIST ITEMS CRUD OPERATIONS
    // ================================

    /**
     * Get all setlist items from the API
     */
    @GET("setlist-items")
    Call<List<ApiSetlistItem>> getAllSetlistItems();

    /**
     * Get a specific setlist item by ID
     */
    @GET("setlist-items/{id}")
    Call<ApiSetlistItem> getSetlistItemById(@Path("id") Long id);

    /**
     * Create a new setlist item
     */
    @POST("setlist-items")
    Call<ApiSetlistItem> createSetlistItem(@Body ApiSetlistItem setlistItem);

    /**
     * Update an existing setlist item
     */
    @PUT("setlist-items/{id}")
    Call<ApiSetlistItem> updateSetlistItem(@Path("id") Long id, @Body ApiSetlistItem setlistItem);

    /**
     * Delete a setlist item
     */
    @DELETE("setlist-items/{id}")
    Call<Void> deleteSetlistItem(@Path("id") Long id);
}
