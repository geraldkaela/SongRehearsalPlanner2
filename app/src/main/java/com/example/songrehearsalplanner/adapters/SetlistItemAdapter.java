package com.example.songrehearsalplanner.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.songrehearsalplanner.R;
import com.example.songrehearsalplanner.models.SetlistItem;
import java.util.ArrayList;
import java.util.List;

public class SetlistItemAdapter extends RecyclerView.Adapter<SetlistItemAdapter.SetlistItemViewHolder> {

    private List<SetlistItem> setlistItems;

    public SetlistItemAdapter() {
        this.setlistItems = new ArrayList<>();
    }

    public void setSetlistItems(List<SetlistItem> items) {
        this.setlistItems = items != null ? items : new ArrayList<>();
        notifyDataSetChanged();
    }

    public List<SetlistItem> getSetlistItems() {
        return new ArrayList<>(setlistItems);
    }

    @NonNull
    @Override
    public SetlistItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_setlist_item, parent, false);
        return new SetlistItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SetlistItemViewHolder holder, int position) {
        SetlistItem item = setlistItems.get(position);
        holder.bind(item);
    }

    @Override
    public int getItemCount() {
        return setlistItems.size();
    }

    static class SetlistItemViewHolder extends RecyclerView.ViewHolder {
        private TextView textViewSetlistId;
        private TextView textViewSongId;
        private TextView textViewOrderIndex;

        public SetlistItemViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewSetlistId = itemView.findViewById(R.id.textViewSetlistId);
            textViewSongId = itemView.findViewById(R.id.textViewSongId);
            textViewOrderIndex = itemView.findViewById(R.id.textViewOrderIndex);
        }

        public void bind(SetlistItem item) {
            textViewSetlistId.setText("Setlist ID: " + item.getSetlistId());
            textViewSongId.setText("Song ID: " + item.getSongId());
            textViewOrderIndex.setText("Order: " + item.getOrderIndex());
        }
    }
}
