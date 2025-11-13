package com.example.songrehearsalplanner.activities;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.widget.Toolbar;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.songrehearsalplanner.adapters.SongAdapter;
import com.example.songrehearsalplanner.models.ApiSong;
import com.example.songrehearsalplanner.models.Song;
import com.example.songrehearsalplanner.api.ApiClient;
import com.example.songrehearsalplanner.api.SongRehearsalApiService;
import com.example.songrehearsalplanner.R;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.util.ArrayList;
import java.util.List;

/**
 * Controller: SongListActivity
 * Displays list of all songs with full CRUD functionality using REST API.
 * Week 3: API integration with Spring Boot backend and PostgreSQL database
 */
public class SongListActivity extends AppCompatActivity {

    private RecyclerView recyclerViewSongs;
    private TextView textViewEmpty;
    private FloatingActionButton fabAddSong;
    private Toolbar toolbar;
    private SongAdapter songAdapter;
    private List<ApiSong> apiSongList;
    private SongRehearsalApiService apiService;
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_song_list);

        // Initialize API service
        apiService = ApiClient.getApiService();
        apiSongList = new ArrayList<>();

        // Initialize progress dialog
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Loading songs...");
        progressDialog.setCancelable(false);

        // Initialize views
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        recyclerViewSongs = findViewById(R.id.recyclerViewSongs);
        textViewEmpty = findViewById(R.id.textViewEmpty);
        fabAddSong = findViewById(R.id.fabAddSong);

        // Setup RecyclerView with adapter FIRST
        songAdapter = new SongAdapter();
        recyclerViewSongs.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewSongs.setAdapter(songAdapter);

        // Load songs from API
        loadSongsFromApi();

        // Set adapter listeners
        songAdapter.setOnSongClickListener(this::showEditSongDialog);
        songAdapter.setOnSongLongClickListener(this::showDeleteConfirmation);

        // Setup FAB click listener
        fabAddSong.setOnClickListener(v -> showAddSongDialog());

        // Update UI
        updateUI();
    }

    private void loadSongsFromApi() {
        progressDialog.show();

        Call<List<ApiSong>> call = apiService.getAllSongs();
        call.enqueue(new Callback<List<ApiSong>>() {
            @Override
            public void onResponse(Call<List<ApiSong>> call, Response<List<ApiSong>> response) {
                progressDialog.dismiss();

                if (response.isSuccessful() && response.body() != null) {
                    apiSongList = response.body();
                    songAdapter.setSongs(convertApiSongsToSongs(apiSongList));
                    updateUI();
                } else {
                    Toast.makeText(SongListActivity.this, "Failed to load songs", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<ApiSong>> call, Throwable t) {
                progressDialog.dismiss();
                Toast.makeText(SongListActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Convert ApiSong objects to Song objects for the existing adapter
     */
    private List<Song> convertApiSongsToSongs(List<ApiSong> apiSongs) {
        List<Song> songs = new ArrayList<>();
        for (ApiSong apiSong : apiSongs) {
            Song song = new Song(
                apiSong.getId() != null ? apiSong.getId().longValue() : 0,
                apiSong.getTitle() != null ? apiSong.getTitle() : "",
                apiSong.getNumber() != null ? apiSong.getNumber().intValue() : 0,
                apiSong.getKey() != null ? apiSong.getKey() : "",
                apiSong.getNotes() != null ? apiSong.getNotes() : ""
            );
            songs.add(song);
        }
        return songs;
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_view_database) {
            // Navigate to Database View screen
            Intent intent = new Intent(this, DatabaseViewActivity.class);
            startActivity(intent);
            return true;
        } else if (id == R.id.action_view_plans) {
            // Navigate to Rehearsal Plan screen
            Intent intent = new Intent(this, RehearsalPlanActivity.class);
            intent.putParcelableArrayListExtra("songs", new ArrayList<Song>(convertApiSongsToSongs(apiSongList)));
            startActivity(intent);
            return true;
        } else if (id == R.id.action_view_setlist) {
            // Navigate to Setlist screen
            Intent intent = new Intent(this, SetlistActivity.class);
            intent.putParcelableArrayListExtra("songs", new ArrayList<Song>(convertApiSongsToSongs(apiSongList)));
            startActivity(intent);
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void showAddSongDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_song, null);
        
        TextInputEditText editTextTitle = dialogView.findViewById(R.id.editTextTitle);
        TextInputEditText editTextNumber = dialogView.findViewById(R.id.editTextNumber);
        TextInputEditText editTextKey = dialogView.findViewById(R.id.editTextKey);
        TextInputEditText editTextNotes = dialogView.findViewById(R.id.editTextNotes);
        
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();
        
        Button buttonSave = dialogView.findViewById(R.id.buttonSave);
        Button buttonCancel = dialogView.findViewById(R.id.buttonCancel);
        
        buttonSave.setOnClickListener(v -> {
            String title = editTextTitle.getText().toString().trim();
            String numberStr = editTextNumber.getText().toString().trim();
            String key = editTextKey.getText().toString().trim();
            String notes = editTextNotes.getText().toString().trim();

            // Validate inputs
            if (TextUtils.isEmpty(title)) {
                editTextTitle.setError(getString(R.string.error_title_required));
                return;
            }

            if (TextUtils.isEmpty(numberStr)) {
                editTextNumber.setError(getString(R.string.error_number_required));
                return;
            }

            if (TextUtils.isEmpty(key)) {
                editTextKey.setError(getString(R.string.error_key_required));
                return;
            }

            int number;
            try {
                number = Integer.parseInt(numberStr);
            } catch (NumberFormatException e) {
                editTextNumber.setError(getString(R.string.error_invalid_number));
                return;
            }

            // Check for duplicate song number via API
            checkDuplicateAndCreateSong(title, number, key, notes, dialog);
        });
        
        buttonCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    /**
     * Check for duplicate song number via API and create song if no duplicate exists
     */
    private void checkDuplicateAndCreateSong(String title, int number, String key, String notes, AlertDialog dialog) {
        progressDialog.setMessage("Creating song...");
        progressDialog.show();

        // Create API song object
        ApiSong apiSong = new ApiSong(title, number, key, notes);

        // Make API call to create song
        Call<ApiSong> call = apiService.createSong(apiSong);
        call.enqueue(new Callback<ApiSong>() {
            @Override
            public void onResponse(Call<ApiSong> call, Response<ApiSong> response) {
                progressDialog.dismiss();

                if (response.isSuccessful() && response.body() != null) {
                    // Success - add to list and update UI
                    ApiSong createdSong = response.body();
                    apiSongList.add(createdSong);
                    songAdapter.setSongs(convertApiSongsToSongs(apiSongList));
                    updateUI();
                    Toast.makeText(SongListActivity.this, R.string.song_added, Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                } else {
                    Toast.makeText(SongListActivity.this, "Failed to create song", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiSong> call, Throwable t) {
                progressDialog.dismiss();
                Toast.makeText(SongListActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showEditSongDialog(Song song, int position) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_song, null);

        TextInputEditText editTextTitle = dialogView.findViewById(R.id.editTextTitle);
        TextInputEditText editTextNumber = dialogView.findViewById(R.id.editTextNumber);
        TextInputEditText editTextKey = dialogView.findViewById(R.id.editTextKey);
        TextInputEditText editTextNotes = dialogView.findViewById(R.id.editTextNotes);

        // Pre-fill with existing data
        editTextTitle.setText(song.getTitle());
        editTextNumber.setText(String.valueOf(song.getNumber()));
        editTextKey.setText(song.getKey());
        editTextNotes.setText(song.getNotes());

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .setTitle(R.string.edit_song)
                .create();

        Button buttonSave = dialogView.findViewById(R.id.buttonSave);
        Button buttonCancel = dialogView.findViewById(R.id.buttonCancel);

        buttonSave.setText(R.string.update);

        buttonSave.setOnClickListener(v -> {
            String title = editTextTitle.getText().toString().trim();
            String numberStr = editTextNumber.getText().toString().trim();
            String key = editTextKey.getText().toString().trim();
            String notes = editTextNotes.getText().toString().trim();

            // Validate inputs
            if (TextUtils.isEmpty(title)) {
                editTextTitle.setError(getString(R.string.error_title_required));
                return;
            }

            if (TextUtils.isEmpty(numberStr)) {
                editTextNumber.setError(getString(R.string.error_number_required));
                return;
            }

            int number;
            try {
                number = Integer.parseInt(numberStr);
            } catch (NumberFormatException e) {
                editTextNumber.setError(getString(R.string.error_invalid_number));
                return;
            }

            if (TextUtils.isEmpty(key)) {
                editTextKey.setError(getString(R.string.error_key_required));
                return;
            }

            // Update song via API
            updateSongViaApi(song, title, number, key, notes, position, dialog);
        });

        buttonCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void updateSongViaApi(Song song, String title, int number, String key, String notes, int position, AlertDialog dialog) {
        progressDialog.setMessage("Updating song...");
        progressDialog.show();

        // Create updated API song object
        ApiSong apiSong = new ApiSong(song.getId(), title, number, key, notes);

        // Make API call to update song
        Call<ApiSong> call = apiService.updateSong(song.getId(), apiSong);
        call.enqueue(new Callback<ApiSong>() {
            @Override
            public void onResponse(Call<ApiSong> call, Response<ApiSong> response) {
                progressDialog.dismiss();

                if (response.isSuccessful() && response.body() != null) {
                    // Success - update local list and UI
                    ApiSong updatedSong = response.body();
                    apiSongList.set(position, updatedSong);
                    songAdapter.setSongs(convertApiSongsToSongs(apiSongList));
                    Toast.makeText(SongListActivity.this, R.string.song_updated, Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                } else {
                    Toast.makeText(SongListActivity.this, "Failed to update song", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiSong> call, Throwable t) {
                progressDialog.dismiss();
                Toast.makeText(SongListActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showDeleteConfirmation(Song song, int position) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_song)
                .setMessage(getString(R.string.delete_song_confirmation, song.getTitle()))
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    deleteSongViaApi(song, position);
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void deleteSongViaApi(Song song, int position) {
        progressDialog.setMessage("Deleting song...");
        progressDialog.show();

        // Make API call to delete song
        Call<Void> call = apiService.deleteSong(song.getId());
        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                progressDialog.dismiss();

                if (response.isSuccessful()) {
                    // Success - remove from local list and UI
                    apiSongList.remove(position);
                    songAdapter.setSongs(convertApiSongsToSongs(apiSongList));
                    updateUI();
                    Toast.makeText(SongListActivity.this, R.string.song_deleted, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(SongListActivity.this, "Failed to delete song", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                progressDialog.dismiss();
                Toast.makeText(SongListActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateUI() {
        if (songAdapter.getSongs().isEmpty()) {
            showEmptyState();
        } else {
            showSongList();
        }
    }

    private void showEmptyState() {
        recyclerViewSongs.setVisibility(View.GONE);
        textViewEmpty.setVisibility(View.VISIBLE);
    }

    private void showSongList() {
        recyclerViewSongs.setVisibility(View.VISIBLE);
        textViewEmpty.setVisibility(View.GONE);
    }
}
