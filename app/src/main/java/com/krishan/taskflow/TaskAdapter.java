
package com.krishan.taskflow;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private final List<Task> tasks;
    private final Runnable saveCallback;

    public TaskAdapter(List<Task> tasks, Runnable saveCallback) {
        this.tasks = tasks;
        this.saveCallback = saveCallback;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = tasks.get(position);

        holder.checkBox.setOnCheckedChangeListener(null);
        holder.checkBox.setText(task.getTitle());
        holder.checkBox.setChecked(task.isCompleted());

        if (task.isCompleted()) {
            holder.checkBox.setPaintFlags(
                    holder.checkBox.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.checkBox.setAlpha(0.5f);
        } else {
            holder.checkBox.setPaintFlags(
                    holder.checkBox.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
            holder.checkBox.setAlpha(1f);
        }

        holder.checkBox.setOnCheckedChangeListener((button, checked) -> {
            task.setCompleted(checked);
            saveCallback.run();
            notifyItemChanged(holder.getBindingAdapterPosition());
        });

        holder.deleteButton.setOnClickListener(v -> {
            int currentPosition = holder.getBindingAdapterPosition();

            if (currentPosition != RecyclerView.NO_POSITION) {
                tasks.remove(currentPosition);
                notifyItemRemoved(currentPosition);
                saveCallback.run();
            }
        });
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        CheckBox checkBox;
        ImageButton deleteButton;

        TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            checkBox = itemView.findViewById(R.id.taskCheckBox);
            deleteButton = itemView.findViewById(R.id.deleteButton);
        }
    }
}
