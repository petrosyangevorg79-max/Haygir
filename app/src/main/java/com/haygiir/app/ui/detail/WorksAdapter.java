package com.haygiir.app.ui.detail;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.haygiir.app.R;

import java.util.ArrayList;
import java.util.List;

public class WorksAdapter extends RecyclerView.Adapter<WorksAdapter.WorkViewHolder> {
    private List<String> works = new ArrayList<>();

    public void setWorks(List<String> works) {
        this.works = works;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public WorkViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_work, parent, false);
        return new WorkViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull WorkViewHolder holder, int position) {
        holder.textViewWorkName.setText(works.get(position));
    }

    @Override
    public int getItemCount() {
        return works.size();
    }

    static class WorkViewHolder extends RecyclerView.ViewHolder {
        TextView textViewWorkName;

        public WorkViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewWorkName = itemView.findViewById(R.id.textViewWorkName);
        }
    }
}