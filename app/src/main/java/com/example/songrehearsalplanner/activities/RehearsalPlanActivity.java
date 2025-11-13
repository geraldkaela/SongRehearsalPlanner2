package com.example.songrehearsalplanner.activities;

import com.example.songrehearsalplanner.R;
import com.example.songrehearsalplanner.adapters.SongAdapter;
import com.example.songrehearsalplanner.models.Song;
import com.example.songrehearsalplanner.models.RehearsalPlan;
import com.example.songrehearsalplanner.utils.NotificationHelper;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.room.Room;
import com.example.songrehearsalplanner.data.AppDatabase;
import com.example.songrehearsalplanner.data.SongDao;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * Controller: RehearsalPlanActivity
 * Manages rehearsal plans and practice timer.

 */
public class RehearsalPlanActivity extends AppCompatActivity {

    private static final String KEY_TIMER_SECONDS = "timer_seconds";
    private static final String KEY_TIMER_RUNNING = "timer_running";
    private static final String KEY_TIMER_PAUSED = "timer_paused";
    private static final String KEY_TIMER_PAUSED_AT = "timer_paused_at";
    private static final String KEY_CURRENT_PLAN = "current_plan";

    private Toolbar toolbar;
    private TextView textViewPlanName;
    private TextView textViewPlanDate;
    private TextView textViewTimer;
    private Button buttonStartTimer;
    private Button buttonPauseTimer;
    private Button buttonRestartTimer;
    private RecyclerView recyclerViewPlanSongs;
    private TextView textViewEmptyPlan;
    private FloatingActionButton fabAddSongToPlan;

    private boolean isTimerRunning = false;
    private boolean isTimerPaused = false;
    private long timerSeconds = 0;
    private long timerPausedAt = 0;
    private Handler timerHandler;
    private Runnable timerRunnable;

    private SongAdapter songAdapter;
    private List<Song> availableSongs;
    private List<Song> planSongs;
    private RehearsalPlan currentPlan;
    private AppDatabase database;
    private SongDao songDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rehearsal_plan);

        // Initialize database
        database = Room.databaseBuilder(getApplicationContext(), AppDatabase.class, "song-rehearsal-db")
                .build();
        songDao = database.songDao();

        // Initialize views
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        textViewPlanName = findViewById(R.id.textViewPlanName);
        textViewPlanDate = findViewById(R.id.textViewPlanDate);
        textViewTimer = findViewById(R.id.textViewTimer);
        buttonStartTimer = findViewById(R.id.buttonStartTimer);
        buttonPauseTimer = findViewById(R.id.buttonPauseTimer);
        buttonRestartTimer = findViewById(R.id.buttonRestartTimer);
        recyclerViewPlanSongs = findViewById(R.id.recyclerViewPlanSongs);
        textViewEmptyPlan = findViewById(R.id.textViewEmptyPlan);
        fabAddSongToPlan = findViewById(R.id.fabAddSongToPlan);

        // Initialize data
        availableSongs = getIntent().getParcelableArrayListExtra("songs");
        if (availableSongs == null) {
            availableSongs = new ArrayList<>();
        }
        planSongs = new ArrayList<>();

        // Setup RecyclerView FIRST
        songAdapter = new SongAdapter();
        recyclerViewPlanSongs.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewPlanSongs.setAdapter(songAdapter);
        songAdapter.setOnSongLongClickListener(this::removeSongFromPlan);

        // Restore state or show create plan dialog (skip if we already have a sample plan)
        if (savedInstanceState != null) {
            timerSeconds = savedInstanceState.getLong(KEY_TIMER_SECONDS, 0);
            isTimerRunning = savedInstanceState.getBoolean(KEY_TIMER_RUNNING, false);
            isTimerPaused = savedInstanceState.getBoolean(KEY_TIMER_PAUSED, false);
            timerPausedAt = savedInstanceState.getLong(KEY_TIMER_PAUSED_AT, 0);
            currentPlan = savedInstanceState.getParcelable(KEY_CURRENT_PLAN);
            if (currentPlan != null) {
                displayPlanInfo();
            }
        } else if (currentPlan == null) {
            try {
                showCreatePlanDialog();
            } catch (Exception e) {
                Log.e("RehearsalPlanActivity", "Error showing create plan dialog", e);
                Toast.makeText(this, "Error creating rehearsal plan", Toast.LENGTH_SHORT).show();
                finish();
            }
        }

        // Setup timer
        timerHandler = new Handler(Looper.getMainLooper());
        timerRunnable = new Runnable() {
            @Override
            public void run() {
                if (isTimerRunning) {
                    timerSeconds++;
                    updateTimerDisplay();
                    timerHandler.postDelayed(this, 1000);
                }
            }
        };

        updateTimerDisplay();
        updateTimerButtons();

        if (isTimerRunning && !isTimerPaused) {
            startTimer();
        }

        // Button listeners
        buttonStartTimer.setOnClickListener(v -> {
            if (isTimerRunning) {
                stopTimer();
            } else {
                startTimer();
            }
        });

        buttonPauseTimer.setOnClickListener(v -> pauseTimer());

        buttonRestartTimer.setOnClickListener(v -> restartTimer());

        fabAddSongToPlan.setOnClickListener(v -> showAddSongDialog());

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

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putLong(KEY_TIMER_SECONDS, timerSeconds);
        outState.putBoolean(KEY_TIMER_RUNNING, isTimerRunning);
        outState.putBoolean(KEY_TIMER_PAUSED, isTimerPaused);
        outState.putLong(KEY_TIMER_PAUSED_AT, timerPausedAt);
        if (currentPlan != null) {
            outState.putParcelable(KEY_CURRENT_PLAN, currentPlan);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timerHandler != null) {
            timerHandler.removeCallbacks(timerRunnable);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void showCreatePlanDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_create_plan, null);

        TextInputEditText editTextPlanName = dialogView.findViewById(R.id.editTextPlanName);
        TextInputEditText editTextPlanDate = dialogView.findViewById(R.id.editTextPlanDate);

        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

        // Date picker
        editTextPlanDate.setOnClickListener(v -> {
            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    this,
                    (view, year, month, dayOfMonth) -> {
                        calendar.set(year, month, dayOfMonth);
                        editTextPlanDate.setText(dateFormat.format(calendar.getTime()));
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            );
            datePickerDialog.show();
        });

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .setCancelable(false)
                .create();

        Button buttonCreate = dialogView.findViewById(R.id.buttonCreate);
        Button buttonCancel = dialogView.findViewById(R.id.buttonCancel);

        buttonCreate.setOnClickListener(v -> {
            String planName = editTextPlanName.getText().toString().trim();
            String planDate = editTextPlanDate.getText().toString().trim();

            if (TextUtils.isEmpty(planName)) {
                editTextPlanName.setError(getString(R.string.error_plan_name_required));
                return;
            }

            if (TextUtils.isEmpty(planDate)) {
                editTextPlanDate.setError(getString(R.string.error_plan_date_required));
                return;
            }

            currentPlan = new RehearsalPlan(planName, planDate);
            displayPlanInfo();
            
            // Schedule notification for rehearsal
            NotificationHelper.scheduleRehearsalNotification(this, currentPlan);
            
            Toast.makeText(this, R.string.plan_created, Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });

        buttonCancel.setOnClickListener(v -> {
            dialog.dismiss();
            finish();
        });

        dialog.show();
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
                .setTitle("Add Song to Plan")
                .setItems(songTitles, (dialog, which) -> {
                    Song selectedSong = availableSongs.get(which);
                    if (!isSongInPlan(selectedSong)) {
                        planSongs.add(selectedSong);
                        if (currentPlan != null) {
                            currentPlan.addSong(selectedSong.getId());
                        }
                        songAdapter.addSong(selectedSong);
                        updateUI();
                        Toast.makeText(this, "Song added to plan", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Song already in plan", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void removeSongFromPlan(Song song, int position) {
        new AlertDialog.Builder(this)
                .setTitle("Remove Song")
                .setMessage("Remove \"" + song.getTitle() + "\" from plan?")
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    planSongs.remove(position);
                    currentPlan.removeSong(song.getId());
                    songAdapter.removeSong(position);
                    updateUI();
                    Toast.makeText(this, "Song removed from plan", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private boolean isSongInPlan(Song song) {
        if (song == null || planSongs == null) {
            return false;
        }

        for (Song s : planSongs) {
            if (s != null && s.getId() == song.getId()) {
                return true;
            }
        }
        return false;
    }

    private void displayPlanInfo() {
        if (currentPlan != null) {
            textViewPlanName.setText(currentPlan.getName());
            textViewPlanDate.setText("Date: " + currentPlan.getDate());
        }
    }

    private void startTimer() {
        isTimerRunning = true;
        isTimerPaused = false;
        buttonStartTimer.setText("Stop Timer");
        updateTimerButtons();
        timerHandler.post(timerRunnable);
    }

    private void pauseTimer() {
        if (isTimerRunning) {
            isTimerRunning = false;
            isTimerPaused = true;
            timerPausedAt = timerSeconds;
            buttonStartTimer.setText(R.string.start_rehearsal);
            updateTimerButtons();
            timerHandler.removeCallbacks(timerRunnable);
        }
    }

    private void restartTimer() {
        isTimerRunning = false;
        isTimerPaused = false;
        timerSeconds = 0;
        timerPausedAt = 0;
        buttonStartTimer.setText(R.string.start_rehearsal);
        updateTimerButtons();
        updateTimerDisplay();
        timerHandler.removeCallbacks(timerRunnable);
    }

    private void stopTimer() {
        isTimerRunning = false;
        isTimerPaused = false;
        buttonStartTimer.setText(R.string.start_rehearsal);
        updateTimerButtons();
        timerHandler.removeCallbacks(timerRunnable);
        if (currentPlan != null) {
            currentPlan.setTotalPracticeTime(timerSeconds * 1000);
        }
    }

    private void updateTimerButtons() {
        if (isTimerRunning) {
            // Running state: show pause and restart buttons
            buttonPauseTimer.setVisibility(View.VISIBLE);
            buttonRestartTimer.setVisibility(View.VISIBLE);
        } else if (isTimerPaused) {
            // Paused state: show start and restart buttons
            buttonPauseTimer.setVisibility(View.GONE);
            buttonRestartTimer.setVisibility(View.VISIBLE);
            buttonStartTimer.setText(R.string.resume_timer);
        } else if (timerSeconds > 0) {
            // Stopped but has time: show start and restart buttons
            buttonPauseTimer.setVisibility(View.GONE);
            buttonRestartTimer.setVisibility(View.VISIBLE);
        } else {
            // Fresh start: hide pause and restart buttons
            buttonPauseTimer.setVisibility(View.GONE);
            buttonRestartTimer.setVisibility(View.GONE);
        }
    }

    private void updateTimerDisplay() {
        long hours = timerSeconds / 3600;
        long minutes = (timerSeconds % 3600) / 60;
        long seconds = timerSeconds % 60;
        String timeString = String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds);
        textViewTimer.setText(timeString);
    }

    private void updateUI() {
        if (planSongs.isEmpty()) {
            showEmptyState();
        } else {
            showPlanSongs();
        }
    }

    private void showEmptyState() {
        recyclerViewPlanSongs.setVisibility(View.GONE);
        textViewEmptyPlan.setVisibility(View.VISIBLE);
    }

    private void showPlanSongs() {
        recyclerViewPlanSongs.setVisibility(View.VISIBLE);
        textViewEmptyPlan.setVisibility(View.GONE);
    }
}
