package com.example.songrehearsalplanner.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.songrehearsalplanner.R;
import com.example.songrehearsalplanner.models.Setlist;
import java.util.ArrayList;
import java.util.List;

public class SetlistListAdapter extends RecyclerView.Adapter<SetlistListAdapter.SetlistViewHolder> {

    private List<Setlist> setlists;

    public SetlistListAdapter() {
        this.setlists = new ArrayList<>();
    }

    public void setSetlists(List<Setlist> setlists) {
        this.setlists = setlists != null ? setlists : new ArrayList<>();
        notifyDataSetChanged();
    }

    public List<Setlist> getSetlists() {
        return new ArrayList<>(setlists);
    }

    @NonNull
    @Override
    public SetlistViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_setlist, parent, false);
        return new SetlistViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SetlistViewHolder holder, int position) {
        Setlist setlist = setlists.get(position);
        holder.bind(setlist);
    }

    @Override
    public int getItemCount() {
        return setlists.size();
    }

    static class SetlistViewHolder extends RecyclerView.ViewHolder {
        private TextView textViewName;
        private TextView textViewDate;

        public SetlistViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewName = itemView.findViewById(R.id.textViewName);
            textViewDate = itemView.findViewById(R.id.textViewDate);
        }

        public void bind(Setlist setlist) {
            textViewName.setText(setlist.getName());
            textViewDate.setText(setlist.getDate());
        }
    }
}
