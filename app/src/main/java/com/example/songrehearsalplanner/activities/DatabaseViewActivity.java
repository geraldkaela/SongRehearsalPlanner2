package com.example.songrehearsalplanner.activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.room.Room;
import androidx.viewpager2.widget.ViewPager2;
import com.example.songrehearsalplanner.R;
import com.example.songrehearsalplanner.data.AppDatabase;
import com.example.songrehearsalplanner.data.SetlistDao;
import com.example.songrehearsalplanner.data.SetlistItemDao;
import com.example.songrehearsalplanner.data.SongDao;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import android.os.Bundle;

public class DatabaseViewActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private TabLayout tabLayout;
    private ViewPager2 viewPager;
    private AppDatabase database;
    private SongDao songDao;
    private SetlistDao setlistDao;
    private SetlistItemDao setlistItemDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_database_view);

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

        tabLayout = findViewById(R.id.tabLayout);
        viewPager = findViewById(R.id.viewPager);

        // Set up ViewPager with adapter
        DatabaseViewPagerAdapter adapter = new DatabaseViewPagerAdapter(this);
        viewPager.setAdapter(adapter);

        // Connect TabLayout with ViewPager
        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            switch (position) {
                case 0:
                    tab.setText("Songs");
                    break;
                case 1:
                    tab.setText("Setlists");
                    break;
                case 2:
                    tab.setText("Setlist Items");
                    break;
            }
        }).attach();
    }

    public SongDao getSongDao() {
        return songDao;
    }

    public SetlistDao getSetlistDao() {
        return setlistDao;
    }

    public SetlistItemDao getSetlistItemDao() {
        return setlistItemDao;
    }
}
