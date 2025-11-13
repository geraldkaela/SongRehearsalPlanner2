package com.example.songrehearsalplanner.activities;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.songrehearsalplanner.R;
import com.example.songrehearsalplanner.adapters.SongAdapter;
import com.example.songrehearsalplanner.data.SongDao;
import com.example.songrehearsalplanner.models.Song;
import java.util.List;

public class SongsFragment extends Fragment {

    private RecyclerView recyclerView;
    private TextView textViewEmpty;
    private SongAdapter songAdapter;
    private SongDao songDao;

    public static SongsFragment newInstance() {
        return new SongsFragment();
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getActivity() instanceof DatabaseViewActivity) {
            DatabaseViewActivity activity = (DatabaseViewActivity) getActivity();
            songDao = activity.getSongDao();
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_database_list, container, false);

        recyclerView = view.findViewById(R.id.recyclerView);
        textViewEmpty = view.findViewById(R.id.textViewEmpty);

        songAdapter = new SongAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(songAdapter);

        loadSongs();

        return view;
    }

    private void loadSongs() {
        if (songDao == null) {
            return;
        }
        new Thread(() -> {
            List<Song> songs = songDao.getAllSongsSync();
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    songAdapter.setSongs(songs);
                    updateUI();
                });
            }
        }).start();
    }

    private void updateUI() {
        if (songAdapter.getSongs().isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            textViewEmpty.setVisibility(View.VISIBLE);
            textViewEmpty.setText("No songs in database");
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            textViewEmpty.setVisibility(View.GONE);
        }
    }
}
