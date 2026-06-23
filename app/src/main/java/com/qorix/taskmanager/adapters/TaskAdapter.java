package com.qorix.taskmanager.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.qorix.taskmanager.R;
import com.qorix.taskmanager.models.Task;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;

public class TaskAdapter extends ListAdapter<Task, TaskAdapter.TaskViewHolder> {

    public interface OnTaskActionListener {
        void onEditClick(Task task);

        void onDeleteClick(Task task);

        void onHistoryClick(Task task);

        void onTaskClick(Task task);
    }

    private static final DiffUtil.ItemCallback<Task> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Task>() {
                @Override
                public boolean areItemsTheSame(@NonNull Task oldItem, @NonNull Task newItem) {
                    return Objects.equals(oldItem.getId(), newItem.getId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull Task oldItem, @NonNull Task newItem) {
                    return Objects.equals(oldItem.getTitle(), newItem.getTitle())
                            && Objects.equals(oldItem.getDescription(), newItem.getDescription())
                            && Objects.equals(oldItem.getService(), newItem.getService())
                            && Objects.equals(oldItem.getClientName(), newItem.getClientName())
                            && Objects.equals(oldItem.getEmployeeName(), newItem.getEmployeeName())
                            && oldItem.getDeadline() == newItem.getDeadline()
                            && oldItem.getProgress() == newItem.getProgress()
                            && Objects.equals(oldItem.getStatus(), newItem.getStatus());
                }
            };

    private final OnTaskActionListener listener;
    private final SimpleDateFormat dateFormat;

    public TaskAdapter(OnTaskActionListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
        this.dateFormat = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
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
        holder.bind(getItem(position));
    }

    class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView tvTaskTitle, tvDescription, tvService, tvClient, tvDeadline;
        TextView tvProgressPercent, tvEmployee;
        ImageView ivEdit, ivDelete;
        Button btnHistory;
        ProgressBar progressBar;

        TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTaskTitle = itemView.findViewById(R.id.tvTaskTitle);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvService = itemView.findViewById(R.id.tvService);
            tvClient = itemView.findViewById(R.id.tvClient);
            tvDeadline = itemView.findViewById(R.id.tvDeadline);
            tvProgressPercent = itemView.findViewById(R.id.tvProgressPercent);
            tvEmployee = itemView.findViewById(R.id.tvEmployee);
            ivEdit = itemView.findViewById(R.id.ivEdit);
            ivDelete = itemView.findViewById(R.id.ivDelete);
            btnHistory = itemView.findViewById(R.id.btnHistory);
            progressBar = itemView.findViewById(R.id.progressBar);
        }

        void bind(Task task) {
            tvTaskTitle.setText(task.getTitle());

            if (task.getDescription() != null && !task.getDescription().isEmpty()) {
                tvDescription.setText(task.getDescription());
                tvDescription.setVisibility(View.VISIBLE);
            } else {
                tvDescription.setVisibility(View.GONE);
            }

            tvService.setText(task.getService());
            tvClient.setText(task.getClientName());
            tvDeadline.setText(dateFormat.format(new Date(task.getDeadline())));
            tvEmployee.setText(task.getEmployeeName());
            tvProgressPercent.setText(task.getProgress() + "%");
            progressBar.setProgress(task.getProgress());

            ivEdit.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEditClick(task);
                }
            });
            ivDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDeleteClick(task);
                }
            });
            btnHistory.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onHistoryClick(task);
                }
            });
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onTaskClick(task);
                }
            });
        }
    }
}
