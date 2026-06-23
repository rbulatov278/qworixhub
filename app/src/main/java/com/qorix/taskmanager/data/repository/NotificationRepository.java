package com.qorix.taskmanager.data.repository;

import androidx.annotation.NonNull;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;
import com.qorix.taskmanager.data.firebase.FirebaseRefs;
import com.qorix.taskmanager.models.Notification;
import com.qorix.taskmanager.models.User;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;

public class NotificationRepository {

    private final DatabaseReference notificationsRef;

    public NotificationRepository() {
        FirebaseRefs.initialize();
        notificationsRef = FirebaseRefs.notifications();
    }

    public interface NotificationsCallback {
        void onNotificationsLoaded(List<Notification> notifications);

        void onError(String message);
    }

    public com.google.android.gms.tasks.Task<Void> createNotification(String userId,
                                                                      Notification notification) {
        String notifId = notificationsRef.child(userId).push().getKey();
        if (notifId == null) {
            return com.google.android.gms.tasks.Tasks.forException(
                    new IllegalStateException("Не удалось создать уведомление"));
        }
        notification.setId(notifId);
        return notificationsRef.child(userId).child(notifId).setValue(notification);
    }

    public void loadRecentNotifications(String userId, @NonNull NotificationsCallback callback) {
        notificationsRef.child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                long weekAgo = Calendar.getInstance().getTimeInMillis()
                        - (7L * 24 * 60 * 60 * 1000);
                List<Notification> notifications = new ArrayList<>();
                for (DataSnapshot data : snapshot.getChildren()) {
                    Notification notification = data.getValue(Notification.class);
                    if (notification != null && notification.getTimestamp() >= weekAgo) {
                        notifications.add(notification);
                    }
                }
                Collections.sort(notifications,
                        (a, b) -> Long.compare(b.getTimestamp(), a.getTimestamp()));
                callback.onNotificationsLoaded(notifications);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onError("Ошибка загрузки");
            }
        });
    }
}
