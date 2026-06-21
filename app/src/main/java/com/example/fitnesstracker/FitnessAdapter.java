package com.example.fitnesstracker;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class FitnessAdapter extends RecyclerView.Adapter<FitnessAdapter.FitnessViewHolder> {

    public interface OnDeleteClickListener {
        void onDeleteClick(FitnessModel entry);
    }

    private List<FitnessModel> entryList;
    private final OnDeleteClickListener onDeleteClick;

    public FitnessAdapter(List<FitnessModel> entryList, OnDeleteClickListener onDeleteClick) {
        this.entryList = entryList;
        this.onDeleteClick = onDeleteClick;
    }

    public void updateList(List<FitnessModel> newList) {
        this.entryList = newList;
        notifyDataSetChanged();
    }

    public static class FitnessViewHolder extends RecyclerView.ViewHolder {
        TextView tvExerciseType, tvDetails;
        Button btnDelete;

        public FitnessViewHolder(@NonNull View itemView) {
            super(itemView);
            tvExerciseType = itemView.findViewById(R.id.tvExerciseType);
            tvDetails = itemView.findViewById(R.id.tvDetails);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }

    @NonNull
    @Override
    public FitnessViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_fitness, parent, false);
        return new FitnessViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FitnessViewHolder holder, int position) {
        FitnessModel entry = entryList.get(position);
        holder.tvExerciseType.setText(entry.getExerciseType());
        String details = entry.getDurationMinutes() + " min  •  " +
                entry.getCaloriesBurned() + " kcal  •  " +
                entry.getSteps() + " steps";
        holder.tvDetails.setText(details);

        holder.btnDelete.setOnClickListener(v -> onDeleteClick.onDeleteClick(entry));
    }

    @Override
    public int getItemCount() {
        return entryList.size();
    }
}