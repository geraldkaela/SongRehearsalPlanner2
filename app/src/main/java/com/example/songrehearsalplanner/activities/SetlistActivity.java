package com.example.songrehearsalplanner.activities;

import com.example.songrehearsalplanner.R;
import com.example.songrehearsalplanner.adapters.SetlistAdapter;
import com.example.songrehearsalplanner.models.Song;
import com.example.songrehearsalplanner.models.Setlist;
import com.example.songrehearsalplanner.models.SetlistItem;
import com.example.songrehearsalplanner.utils.SetlistItemTouchHelper;
import com.example.songrehearsalplanner.data.AppDatabase;
import com.example.songrehearsalplanner.data.SongDao;
import com.example.songrehearsalplanner.data.SetlistDao;
import com.example.songrehearsalplanner.data.SetlistItemDao;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;

import android.app.AlertDialog;
import android.content.Intent;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;
import android.util.Log;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Controller: SetlistActivity
 * Manages setlist with drag-and-drop reordering and export functionality.
 * Week 3: Integrated with Room database for persistence.
 */
public class SetlistActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private RecyclerView recyclerViewSetlist;
    private TextView textViewEmptySetlist;
    private Button buttonSaveSetlist;
    private Button buttonExportSetlist;

    private SetlistAdapter setlistAdapter;
    private List<Song> availableSongs;
    private List<SetlistItem> setlistItems;
    private ItemTouchHelper itemTouchHelper;
    private AppDatabase database;
    private SongDao songDao;
    private SetlistDao setlistDao;
    private SetlistItemDao setlistItemDao;
    private long currentSetlistId = -1; // -1 means new setlist

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setlist);

        // Initialize database
        database = Room.databaseBuilder(getApplicationContext(), AppDatabase.class, "song-rehearsal-db")
                .build();
        songDao = database.songDao();
        setlistDao = database.setlistDao();
        setlistItemDao = database.setlistItemDao();

        // Initialize views
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        recyclerViewSetlist = findViewById(R.id.recyclerViewSetlist);
        textViewEmptySetlist = findViewById(R.id.textViewEmptySetlist);
        buttonSaveSetlist = findViewById(R.id.buttonSaveSetlist);
        buttonExportSetlist = findViewById(R.id.buttonExportSetlist);

        // Initialize data
        availableSongs = getIntent().getParcelableArrayListExtra("songs");
        if (availableSongs == null) {
            availableSongs = new ArrayList<>();
        }
        setlistItems = new ArrayList<>();

        // Setup RecyclerView with adapter FIRST
        setlistAdapter = new SetlistAdapter();
        recyclerViewSetlist.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewSetlist.setAdapter(setlistAdapter);

        // Setup ItemTouchHelper for drag-and-drop
        SetlistItemTouchHelper touchHelperCallback = new SetlistItemTouchHelper(setlistAdapter);
        itemTouchHelper = new ItemTouchHelper(touchHelperCallback);
        itemTouchHelper.attachToRecyclerView(recyclerViewSetlist);

        // Set drag listener
        setlistAdapter.setOnStartDragListener(viewHolder -> {
            itemTouchHelper.startDrag(viewHolder);
        });

        // Button listeners
        buttonSaveSetlist.setOnClickListener(v -> saveSetlist());

        buttonExportSetlist.setOnClickListener(v -> exportSetlist());

        // FAB to add songs
        findViewById(R.id.fabAddToSetlist).setOnClickListener(v -> showAddSongDialog());

        updateUI();

        // Load available songs if not provided
        if (availableSongs.isEmpty()) {
            loadSongsFromDatabase();
        }
    }

    private void loadSongsFromDatabase() {
        new Thread(() -> {
            List<Song> songs = songDao.getAllSongsSync();
            runOnUiThread(() -> {
                availableSongs.clear();
                availableSongs.addAll(songs);
            });
        }).start();
    }

    private void saveSetlist() {
        if (setlistItems.isEmpty()) {
            Toast.makeText(this, "Setlist is empty", Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> {
            try {
                // Ensure all Songs are in the database
                for (Song song : availableSongs) {
                    if (songDao.getSongById(song.getId()) == null) {
                        songDao.insert(song);
                    }
                }

                Setlist setlist = new Setlist("My Setlist", new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date()));
                long setlistId = setlistDao.insert(setlist);

                for (SetlistItem item : setlistItems) {
                    item.setSetlistId(setlistId);
                    setlistItemDao.insert(item);
                }

                runOnUiThread(() -> Toast.makeText(this, "Setlist saved", Toast.LENGTH_SHORT).show());
            } catch (Exception e) {
                Log.e("SetlistActivity", "Error saving setlist", e);
                runOnUiThread(() -> Toast.makeText(this, "Error saving setlist: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private void showAddSongDialog() {
        if (availableSongs.isEmpty()) {
            Toast.makeText(this, R.string.no_songs_available, Toast.LENGTH_SHORT).show();
            return;
        }

        String[] songTitles = new String[availableSongs.size()];
        for (int i = 0; i < availableSongs.size(); i++) {
            Song song = availableSongs.get(i);
            songTitles[i] = song.getNumber() + ". " + song.getTitle() + " (" + song.getKey() + ")";
        }

        new AlertDialog.Builder(this)
                .setTitle(R.string.add_to_setlist)
                .setItems(songTitles, (dialog, which) -> {
                    Song selectedSong = availableSongs.get(which);
                    if (!isSongInSetlist(selectedSong)) {
                        SetlistItem item = new SetlistItem(-1, selectedSong.getId(), setlistItems.size());
                        item.setSong(selectedSong);
                        setlistItems.add(item);
                        setlistAdapter.addItem(item);
                        updateUI();
                        Toast.makeText(this, "Song added to setlist", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, R.string.error_duplicate_in_setlist, Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_setlist, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_share) {
            shareSetlist();
            return true;
        } else if (id == R.id.action_export) {
            exportSetlist();
            return true;
        } else if (id == android.R.id.home) {
            finish();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private boolean isSongInSetlist(Song song) {
        if (song == null || setlistItems == null) {
            return false;
        }

        for (SetlistItem item : setlistItems) {
            if (item != null && item.getSongId() == song.getId()) {
                return true;
            }
        }
        return false;
    }

    private void exportSetlist() {
        if (setlistItems.isEmpty()) {
            Toast.makeText(this, R.string.error_empty_setlist, Toast.LENGTH_SHORT).show();
            return;
        }

        String setlistText = generateSetlistText();
        shareSetlistText(setlistText);
    }

    private void shareSetlist() {
        if (setlistItems.isEmpty()) {
            Toast.makeText(this, R.string.error_empty_setlist, Toast.LENGTH_SHORT).show();
            return;
        }

        String setlistText = generateSetlistText();
        shareSetlistText(setlistText);
    }

    private String generateSetlistText() {
        StringBuilder sb = new StringBuilder();

        // Header
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String currentDate = dateFormat.format(new Date());
        sb.append("SETLIST - ").append(currentDate).append("\n");
        sb.append("=".repeat(40)).append("\n\n");

        // Songs
        List<SetlistItem> items = setlistAdapter.getSetlistItems();
        for (int i = 0; i < items.size(); i++) {
            SetlistItem item = items.get(i);
            Song song = item.getSong();
            if (song != null) {
                sb.append(String.format(Locale.getDefault(), "%d. %s (Key: %s)\n",
                        i + 1, song.getTitle(), song.getKey()));

                if (song.getNotes() != null && !song.getNotes().isEmpty()) {
                    sb.append("   Notes: ").append(song.getNotes()).append("\n");
                }
            }
        }

        sb.append("\n").append("=".repeat(40)).append("\n");
        sb.append("Total Songs: ").append(items.size()).append("\n");

        return sb.toString();
    }

    private void shareSetlistText(String text) {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "My Setlist");
        shareIntent.putExtra(Intent.EXTRA_TEXT, text);
        startActivity(Intent.createChooser(shareIntent, getString(R.string.share_setlist)));

        Toast.makeText(this, R.string.setlist_exported, Toast.LENGTH_SHORT).show();
    }

    private void updateUI() {
        if (setlistItems.isEmpty()) {
            showEmptyState();
        } else {
            showSetlist();
        }
    }

    private void showEmptyState() {
        recyclerViewSetlist.setVisibility(View.GONE);
        textViewEmptySetlist.setVisibility(View.VISIBLE);
        buttonExportSetlist.setEnabled(false);
    }

    private void showSetlist() {
        recyclerViewSetlist.setVisibility(View.VISIBLE);
        textViewEmptySetlist.setVisibility(View.GONE);
        buttonExportSetlist.setEnabled(true);
    }
}
