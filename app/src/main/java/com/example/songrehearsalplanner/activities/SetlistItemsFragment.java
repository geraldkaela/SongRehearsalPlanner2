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
import com.example.songrehearsalplanner.adapters.SetlistItemAdapter;
import com.example.songrehearsalplanner.data.SetlistItemDao;
import com.example.songrehearsalplanner.models.SetlistItem;
import java.util.List;

public class SetlistItemsFragment extends Fragment {

    private RecyclerView recyclerView;
    private TextView textViewEmpty;
    private SetlistItemAdapter setlistItemAdapter;
    private SetlistItemDao setlistItemDao;

    public static SetlistItemsFragment newInstance() {
        return new SetlistItemsFragment();
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getActivity() instanceof DatabaseViewActivity) {
            DatabaseViewActivity activity = (DatabaseViewActivity) getActivity();
            setlistItemDao = activity.getSetlistItemDao();
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_database_list, container, false);

        recyclerView = view.findViewById(R.id.recyclerView);
        textViewEmpty = view.findViewById(R.id.textViewEmpty);

        setlistItemAdapter = new SetlistItemAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(setlistItemAdapter);

        loadSetlistItems();

        return view;
    }

    private void loadSetlistItems() {
        if (setlistItemDao == null) {
            return;
        }
        new Thread(() -> {
            List<SetlistItem> setlistItems = setlistItemDao.getAllSetlistItemsSync();
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    setlistItemAdapter.setSetlistItems(setlistItems);
                    updateUI();
                });
            }
        }).start();
    }

    private void updateUI() {
        if (setlistItemAdapter.getSetlistItems().isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            textViewEmpty.setVisibility(View.VISIBLE);
            textViewEmpty.setText("No setlist items in database");
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            textViewEmpty.setVisibility(View.GONE);
        }
    }
}
