package com.example.songrehearsalplanner.activities;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import com.example.songrehearsalplanner.data.SetlistDao;
import com.example.songrehearsalplanner.data.SetlistItemDao;
import com.example.songrehearsalplanner.data.SongDao;

public class DatabaseViewPagerAdapter extends FragmentStateAdapter {

    private SongDao songDao;
    private SetlistDao setlistDao;
    private SetlistItemDao setlistItemDao;

    public DatabaseViewPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    // Constructor for backward compatibility (if needed)
    public DatabaseViewPagerAdapter(@NonNull FragmentActivity fragmentActivity, SongDao songDao, SetlistDao setlistDao, SetlistItemDao setlistItemDao) {
        super(fragmentActivity);
        this.songDao = songDao;
        this.setlistDao = setlistDao;
        this.setlistItemDao = setlistItemDao;
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return SongsFragment.newInstance();
            case 1:
                return SetlistsFragment.newInstance();
            case 2:
                return SetlistItemsFragment.newInstance();
            default:
                return SongsFragment.newInstance();
        }
    }

    @Override
    public int getItemCount() {
        return 3;
    }
}
