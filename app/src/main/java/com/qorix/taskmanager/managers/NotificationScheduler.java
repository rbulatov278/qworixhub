package com.qorix.taskmanager.managers;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import com.qorix.taskmanager.data.SessionManager;
import com.qorix.taskmanager.data.repository.NotificationRepository;
import com.qorix.taskmanager.models.Notification;

public class NotificationScheduler {

    private static final long THREE_DAYS_MS = 3L * 24 * 60 * 60 * 1000;

    private final Context context;
    private final NotificationPolicy notificationPolicy;
    private final NotificationRepository notificationRepository;

    public NotificationScheduler(Context context) {
        this.context = context.getApplicationContext();
        notificationPolicy = new NotificationPolicy(this.context);
        notificationRepository = new NotificationRepository();
    }

    public void scheduleDeadlineReminder(String taskId, String taskTitle, String userId,
                                         long deadlineMillis) {
        cancelDeadlineReminder(taskId);

        if (!notificationPolicy.canScheduleReminder()) {
            return;
        }

        long now = System.currentTimeMillis();
        long threeDaysBefore = deadlineMillis - THREE_DAYS_MS;

        if (threeDaysBefore > now) {
            scheduleExactAlarm(taskId, taskTitle, userId,
                    "До дедлайна задачи «" + taskTitle + "» осталось 3 дня!",
                    threeDaysBefore);
        } else if (deadlineMillis > now) {
            sendInAppNotification(userId, taskId, taskTitle,
                    "До дедлайна задачи «" + taskTitle + "» осталось менее 3 дней!",
                    "deadline_soon");
        } else {
            sendInAppNotification(userId, taskId, taskTitle,
                    "Задача «" + taskTitle + "» просрочена!",
                    "deadline_overdue");
        }
    }

    public void cancelDeadlineReminder(String taskId) {
        AlarmManager alarmManager =
                (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) {
            return;
        }
        alarmManager.cancel(buildPendingIntent(taskId, "", "", ""));
    }

    private void scheduleExactAlarm(String taskId, String taskTitle, String userId,
                                    String message, long triggerAtMillis) {
        AlarmManager alarmManager =
                (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) {
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                && !alarmManager.canScheduleExactAlarms()) {
            sendInAppNotification(userId, taskId, taskTitle, message, "deadline_soon");
            return;
        }
        alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                buildPendingIntent(taskId, taskTitle, userId, message)
        );
    }

    private PendingIntent buildPendingIntent(String taskId, String taskTitle,
                                             String userId, String message) {
        Intent intent = new Intent(context, DeadlineReceiver.class);
        intent.putExtra("taskId", taskId);
        intent.putExtra("taskTitle", taskTitle);
        intent.putExtra("userId", userId);
        intent.putExtra("message", message);
        return PendingIntent.getBroadcast(
                context,
                taskId.hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
    }

    public void sendInAppNotification(String userId, String taskId, String taskTitle,
                                      String message, String type) {
        if (!notificationPolicy.canSendInAppNotification()) {
            return;
        }
        Notification notification = new Notification("", taskId, taskTitle, message, type);
        notificationRepository.createNotification(userId, notification);
    }

    public void sendTaskAssignedNotification(String userId, String taskId,
                                             String taskTitle, String message) {
        sendInAppNotification(userId, taskId, taskTitle, message, "task_assigned");
    }
}
