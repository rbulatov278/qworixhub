package com.qorix.taskmanager.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.qorix.taskmanager.R;
import com.qorix.taskmanager.models.ChangeHistory;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;

public class HistoryAdapter extends ListAdapter<ChangeHistory, HistoryAdapter.ViewHolder> {

    private static final DiffUtil.ItemCallback<ChangeHistory> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<ChangeHistory>() {
                @Override
                public boolean areItemsTheSame(@NonNull ChangeHistory oldItem,
                                               @NonNull ChangeHistory newItem) {
                    return Objects.equals(oldItem.getId(), newItem.getId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull ChangeHistory oldItem,
                                                  @NonNull ChangeHistory newItem) {
                    return Objects.equals(oldItem.getField(), newItem.getField())
                            && Objects.equals(oldItem.getOldValue(), newItem.getOldValue())
                            && Objects.equals(oldItem.getNewValue(), newItem.getNewValue())
                            && Objects.equals(oldItem.getChangedByUser(), newItem.getChangedByUser())
                            && oldItem.getTimestamp() == newItem.getTimestamp();
                }
            };

    private final SimpleDateFormat dateFormat;

    public HistoryAdapter() {
        super(DIFF_CALLBACK);
        this.dateFormat = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvHistoryField, tvHistoryChange, tvHistoryUser, tvHistoryTime;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvHistoryField = itemView.findViewById(R.id.tvHistoryField);
            tvHistoryChange = itemView.findViewById(R.id.tvHistoryChange);
            tvHistoryUser = itemView.findViewById(R.id.tvHistoryUser);
            tvHistoryTime = itemView.findViewById(R.id.tvHistoryTime);
        }

        void bind(ChangeHistory history) {
            tvHistoryField.setText(getFieldName(history.getField()));
            tvHistoryChange.setText(history.getOldValue() + " → " + history.getNewValue());
            tvHistoryUser.setText(history.getChangedByUser());
            tvHistoryTime.setText(dateFormat.format(new Date(history.getTimestamp())));
        }

        private String getFieldName(String field) {
            switch (field) {
                case "title":
                    return "Название";
                case "description":
                    return "Описание";
                case "service":
                    return "Услуга";
                case "deadline":
                    return "Срок";
                case "progress":
                    return "Прогресс";
                case "status":
                    return "Статус";
                case "all":
                    return "Создание задачи";
                default:
                    return field;
            }
        }
    }
}
