package com.qorix.taskmanager.data;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    public static final String PREFS_NAME = "QorixPrefs";
    private static final String KEY_USER_ID = "current_user_id";
    private static final String KEY_USER_NAME = "current_user_name";
    private static final String KEY_USER_LOGIN = "current_user_login";
    private static final String KEY_USER_POSITION = "current_user_position";
    private static final String KEY_USER_EMAIL = "current_user_email";
    private static final String KEY_USER_PHONE = "current_user_phone";
    private static final String KEY_NOTIFICATIONS_ENABLED = "notifications_enabled";
    private static final String KEY_REMINDERS_ENABLED = "reminders_enabled";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public boolean isLoggedIn() {
        return getUserId() != null;
    }

    public String getUserId() {
        return prefs.getString(KEY_USER_ID, null);
    }

    public String getUserName() {
        return prefs.getString(KEY_USER_NAME, "");
    }

    public String getUserLogin() {
        return prefs.getString(KEY_USER_LOGIN, "");
    }

    public String getUserPosition() {
        return prefs.getString(KEY_USER_POSITION, "");
    }

    public String getUserEmail() {
        return prefs.getString(KEY_USER_EMAIL, "");
    }

    public String getUserPhone() {
        return prefs.getString(KEY_USER_PHONE, "");
    }

    public boolean areNotificationsEnabled() {
        return prefs.getBoolean(KEY_NOTIFICATIONS_ENABLED, true);
    }

    public boolean areRemindersEnabled() {
        return prefs.getBoolean(KEY_REMINDERS_ENABLED, true);
    }

    public void saveUserSession(String userId, String fullName, String login, String position) {
        prefs.edit()
                .putString(KEY_USER_ID, userId)
                .putString(KEY_USER_NAME, fullName)
                .putString(KEY_USER_LOGIN, login)
                .putString(KEY_USER_POSITION, position)
                .apply();
    }

    public void saveProfile(String fullName, String email, String phone) {
        prefs.edit()
                .putString(KEY_USER_NAME, fullName)
                .putString(KEY_USER_EMAIL, email)
                .putString(KEY_USER_PHONE, phone)
                .apply();
    }

    public void setNotificationsEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_NOTIFICATIONS_ENABLED, enabled).apply();
    }

    public void setRemindersEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_REMINDERS_ENABLED, enabled).apply();
    }

    public void clear() {
        prefs.edit().clear().apply();
    }
}
