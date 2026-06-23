package com.qorix.taskmanager.managers;

import android.content.Context;

import com.qorix.taskmanager.data.SessionManager;

public class NotificationPolicy {

    private final SessionManager sessionManager;

    public NotificationPolicy(Context context) {
        sessionManager = new SessionManager(context);
    }

    public boolean canSendInAppNotification() {
        return sessionManager.areNotificationsEnabled();
    }

    public boolean canScheduleReminder() {
        return sessionManager.areNotificationsEnabled()
                && sessionManager.areRemindersEnabled();
    }
}
