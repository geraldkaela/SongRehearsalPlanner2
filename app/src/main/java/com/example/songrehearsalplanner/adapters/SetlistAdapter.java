package com.example.songrehearsalplanner.adapters;

import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.example.songrehearsalplanner.R;
import com.example.songrehearsalplanner.models.SetlistItem;
import com.example.songrehearsalplanner.models.Song;

/**
 * Adapter for displaying setlist items with drag-and-drop support.
 */
public class SetlistAdapter extends RecyclerView.Adapter<SetlistAdapter.SetlistViewHolder> {

    private List<SetlistItem> setlistItems;
    private OnItemRemovedListener removeListener;
    private OnStartDragListener dragListener;

    public interface OnItemRemovedListener {
        void onItemRemoved(SetlistItem item, int position);
    }

    public interface OnStartDragListener {
        void onStartDrag(RecyclerView.ViewHolder viewHolder);
    }

    public SetlistAdapter() {
        this.setlistItems = new ArrayList<SetlistItem>();
    }

    public List<SetlistItem> getSetlists() {
        return new ArrayList<>(setlistItems);
    }

    public void setSetlists(List<SetlistItem> setlists) {
        this.setlistItems = setlists != null ? setlists : new ArrayList<SetlistItem>();
        updateOrderIndices();
        notifyDataSetChanged();
    }

    public void setOnItemRemovedListener(OnItemRemovedListener listener) {
        this.removeListener = listener;
    }

    public void setOnStartDragListener(OnStartDragListener listener) {
        this.dragListener = listener;
    }

    @NonNull
    @Override
    public SetlistViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_setlist_song, parent, false);
        return new SetlistViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SetlistViewHolder holder, int position) {
        SetlistItem item = setlistItems.get(position);
        holder.bind(item, position);
    }

    @Override
    public int getItemCount() {
        return setlistItems.size();
    }

    public void addItem(SetlistItem item) {
        item.setOrderIndex(setlistItems.size());
        setlistItems.add(item);
        notifyItemInserted(setlistItems.size() - 1);
    }

    public void removeItem(int position) {
        if (position >= 0 && position < setlistItems.size()) {
            com.example.songrehearsalplanner.models.SetlistItem item = setlistItems.get(position);
            setlistItems.remove(position);
            updateOrderIndices();
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, setlistItems.size());
            
            if (removeListener != null) {
                removeListener.onItemRemoved(item, position);
            }
        }
    }

    public void moveItem(int fromPosition, int toPosition) {
        if (fromPosition < toPosition) {
            for (int i = fromPosition; i < toPosition; i++) {
                Collections.swap(setlistItems, i, i + 1);
            }
        } else {
            for (int i = fromPosition; i > toPosition; i--) {
                Collections.swap(setlistItems, i, i - 1);
            }
        }
        updateOrderIndices();
        notifyItemMoved(fromPosition, toPosition);
    }

    public List<com.example.songrehearsalplanner.models.SetlistItem> getSetlistItems() {
        return new ArrayList<com.example.songrehearsalplanner.models.SetlistItem>(setlistItems);
    }

    private void updateOrderIndices() {
        for (int i = 0; i < setlistItems.size(); i++) {
            setlistItems.get(i).setOrderIndex(i);
        }
    }

    class SetlistViewHolder extends RecyclerView.ViewHolder {
        private ImageView imageViewDragHandle;
        private TextView textViewOrderIndex;
        private TextView textViewSongTitle;
        private TextView textViewSongKey;
        private ImageView imageViewRemove;

        public SetlistViewHolder(@NonNull View itemView) {
            super(itemView);
            imageViewDragHandle = itemView.findViewById(R.id.imageViewDragHandle);
            textViewOrderIndex = itemView.findViewById(R.id.textViewOrderIndex);
            textViewSongTitle = itemView.findViewById(R.id.textViewSongTitle);
            textViewSongKey = itemView.findViewById(R.id.textViewSongKey);
            imageViewRemove = itemView.findViewById(R.id.imageViewRemove);
        }

        public void bind(com.example.songrehearsalplanner.models.SetlistItem item, int position) {
            textViewOrderIndex.setText(String.valueOf(item.getOrderIndex() + 1));
            
            Song song = item.getSong();
            if (song != null) {
                textViewSongTitle.setText(song.getTitle());
                textViewSongKey.setText("Key: " + song.getKey());
            }

            // Drag handle touch listener
            imageViewDragHandle.setOnTouchListener((v, event) -> {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    if (dragListener != null) {
                        dragListener.onStartDrag(this);
                    }
                }
                return false;
            });

            // Remove button click listener
            imageViewRemove.setOnClickListener(v -> {
                int adapterPosition = getAdapterPosition();
                if (adapterPosition != RecyclerView.NO_POSITION) {
                    removeItem(adapterPosition);
                }
            });
        }
    }
}
