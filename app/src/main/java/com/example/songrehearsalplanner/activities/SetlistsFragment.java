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
import com.example.songrehearsalplanner.adapters.SetlistListAdapter;
import com.example.songrehearsalplanner.data.SetlistDao;
import com.example.songrehearsalplanner.models.Setlist;
import java.util.List;

public class SetlistsFragment extends Fragment {

    private RecyclerView recyclerView;
    private TextView textViewEmpty;
    private SetlistListAdapter setlistAdapter;
    private SetlistDao setlistDao;

    public static SetlistsFragment newInstance() {
        return new SetlistsFragment();
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getActivity() instanceof DatabaseViewActivity) {
            DatabaseViewActivity activity = (DatabaseViewActivity) getActivity();
            setlistDao = activity.getSetlistDao();
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_database_list, container, false);

        recyclerView = view.findViewById(R.id.recyclerView);
        textViewEmpty = view.findViewById(R.id.textViewEmpty);

        setlistAdapter = new SetlistListAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(setlistAdapter);

        loadSetlists();

        return view;
    }

    private void loadSetlists() {
        if (setlistDao == null) {
            return;
        }
        new Thread(() -> {
            List<Setlist> setlists = setlistDao.getAllSetlistsSync();
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    setlistAdapter.setSetlists(setlists);
                    updateUI();
                });
            }
        }).start();
    }

    private void updateUI() {
        if (setlistAdapter.getSetlists().isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            textViewEmpty.setVisibility(View.VISIBLE);
            textViewEmpty.setText("No setlists in database");
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            textViewEmpty.setVisibility(View.GONE);
        }
    }
}
