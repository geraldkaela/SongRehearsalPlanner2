package com.example.songrehearsalplanner.adapters;

import com.example.songrehearsalplanner.R;
import com.example.songrehearsalplanner.models.Song;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for displaying songs in a RecyclerView.
 */
public class SongAdapter extends RecyclerView.Adapter<SongAdapter.SongViewHolder> {

    private List<Song> songs;
    private OnSongClickListener clickListener;
    private OnSongLongClickListener longClickListener;

    public interface OnSongClickListener {
        void onSongClick(Song song, int position);
    }

    public interface OnSongLongClickListener {
        void onSongLongClick(Song song, int position);
    }

    public SongAdapter() {
        this.songs = new ArrayList<>();
    }

    public void setSongs(List<Song> songs) {
        this.songs = songs != null ? songs : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void setOnSongClickListener(OnSongClickListener listener) {
        this.clickListener = listener;
    }

    public void setOnSongLongClickListener(OnSongLongClickListener listener) {
        this.longClickListener = listener;
    }

    @NonNull
    @Override
    public SongViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_song, parent, false);
        return new SongViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SongViewHolder holder, int position) {
        Song song = songs.get(position);
        holder.bind(song, position);
    }

    @Override
    public int getItemCount() {
        return songs.size();
    }

    public void addSong(Song song) {
        songs.add(song);
        notifyItemInserted(songs.size() - 1);
    }

    public void updateSong(int position, Song song) {
        if (position >= 0 && position < songs.size()) {
            songs.set(position, song);
            notifyItemChanged(position);
        }
    }

    public void removeSong(int position) {
        if (position >= 0 && position < songs.size()) {
            songs.remove(position);
            notifyItemRemoved(position);
        }
    }

    public Song getSong(int position) {
        if (position >= 0 && position < songs.size()) {
            return songs.get(position);
        }
        return null;
    }

    public List<Song> getSongs() {
        return new ArrayList<>(songs);
    }

    class SongViewHolder extends RecyclerView.ViewHolder {
        private TextView textViewSongNumber;
        private TextView textViewSongTitle;
        private TextView textViewSongKey;
        private TextView textViewSongNotes;

        public SongViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewSongNumber = itemView.findViewById(R.id.textViewSongNumber);
            textViewSongTitle = itemView.findViewById(R.id.textViewSongTitle);
            textViewSongKey = itemView.findViewById(R.id.textViewSongKey);
            textViewSongNotes = itemView.findViewById(R.id.textViewSongNotes);
        }

        public void bind(Song song, int position) {
            textViewSongNumber.setText(String.valueOf(song.getNumber()));
            textViewSongTitle.setText(song.getTitle());
            textViewSongKey.setText("Key: " + song.getKey());
            
            // Show notes if available
            if (song.getNotes() != null && !song.getNotes().isEmpty()) {
                textViewSongNotes.setText(song.getNotes());
                textViewSongNotes.setVisibility(View.VISIBLE);
            } else {
                textViewSongNotes.setVisibility(View.GONE);
            }

            // Click listener
            itemView.setOnClickListener(v -> {
                if (clickListener != null) {
                    clickListener.onSongClick(song, position);
                }
            });

            // Long click listener
            itemView.setOnLongClickListener(v -> {
                if (longClickListener != null) {
                    longClickListener.onSongLongClick(song, position);
                    return true;
                }
                return false;
            });
        }
    }
}
