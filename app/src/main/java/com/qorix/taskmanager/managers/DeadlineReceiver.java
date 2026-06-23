package com.qorix.taskmanager.managers;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import com.qorix.taskmanager.R;
import com.qorix.taskmanager.data.repository.NotificationRepository;
import com.qorix.taskmanager.models.Notification;
import com.qorix.taskmanager.ui.activities.MainActivity;

public class DeadlineReceiver extends BroadcastReceiver {

    private static final String CHANNEL_ID = "qorix_deadline_channel";

    @Override
    public void onReceive(Context context, Intent intent) {
        String taskId = intent.getStringExtra("taskId");
        String taskTitle = intent.getStringExtra("taskTitle");
        String userId = intent.getStringExtra("userId");
        String message = intent.getStringExtra("message");

        NotificationPolicy policy = new NotificationPolicy(context);
        if (policy.canSendInAppNotification() && userId != null) {
            NotificationRepository repository = new NotificationRepository();
            Notification notification = new Notification("", taskId, taskTitle, message, "deadline_soon");
            repository.createNotification(userId, notification);
        }

        if (policy.canScheduleReminder()) {
            showSystemNotification(context, taskTitle, message);
        }
    }

    private void showSystemNotification(Context context, String title, String message) {
        NotificationManager notificationManager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (notificationManager == null) {
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Дедлайны задач",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Уведомления о приближающихся дедлайнах");
            notificationManager.createNotificationChannel(channel);
        }

        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notifications)
                .setContentTitle("⏰ " + title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        notificationManager.notify((int) System.currentTimeMillis(), builder.build());
    }
}
