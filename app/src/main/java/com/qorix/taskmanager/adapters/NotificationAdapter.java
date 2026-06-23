package com.qorix.taskmanager.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.qorix.taskmanager.R;
import com.qorix.taskmanager.models.Notification;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;

public class NotificationAdapter extends ListAdapter<Notification, NotificationAdapter.ViewHolder> {

    private static final DiffUtil.ItemCallback<Notification> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Notification>() {
                @Override
                public boolean areItemsTheSame(@NonNull Notification oldItem,
                                               @NonNull Notification newItem) {
                    return Objects.equals(oldItem.getId(), newItem.getId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull Notification oldItem,
                                                  @NonNull Notification newItem) {
                    return Objects.equals(oldItem.getMessage(), newItem.getMessage())
                            && Objects.equals(oldItem.getTaskTitle(), newItem.getTaskTitle())
                            && oldItem.getTimestamp() == newItem.getTimestamp()
                            && oldItem.isRead() == newItem.isRead();
                }
            };

    private final SimpleDateFormat dateFormat;

    public NotificationAdapter() {
        super(DIFF_CALLBACK);
        this.dateFormat = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_notification, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivNotifIcon;
        TextView tvNotifTitle, tvNotifMessage, tvNotifTime;
        View viewUnread;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivNotifIcon = itemView.findViewById(R.id.ivNotifIcon);
            tvNotifTitle = itemView.findViewById(R.id.tvNotifTitle);
            tvNotifMessage = itemView.findViewById(R.id.tvNotifMessage);
            tvNotifTime = itemView.findViewById(R.id.tvNotifTime);
            viewUnread = itemView.findViewById(R.id.viewUnread);
        }

        void bind(Notification notification) {
            tvNotifTitle.setText(notification.getTaskTitle());
            tvNotifMessage.setText(notification.getMessage());
            tvNotifTime.setText(dateFormat.format(new Date(notification.getTimestamp())));
            viewUnread.setVisibility(notification.isRead() ? View.GONE : View.VISIBLE);
        }
    }
}
