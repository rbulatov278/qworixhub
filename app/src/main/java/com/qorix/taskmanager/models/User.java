package com.qorix.taskmanager.models;

public class User {
    private String id;
    private String login;
    private String password;
    private String fullName;
    private String email;
    private String phone;
    private String position;

    private long createdAt;
    private long lastLogin;
    private boolean notificationsEnabled;
    private boolean remindersEnabled;

    public User() {

    }

    public User(String id, String login, String fullName) {
        this.id = id;
        this.login = login;
        this.fullName = fullName;
        this.createdAt = System.currentTimeMillis();
        this.notificationsEnabled = true;
        this.remindersEnabled = true;
    }


    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }



    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getLastLogin() { return lastLogin; }
    public void setLastLogin(long lastLogin) { this.lastLogin = lastLogin; }

    public boolean isNotificationsEnabled() { return notificationsEnabled; }
    public void setNotificationsEnabled(boolean notificationsEnabled) {
        this.notificationsEnabled = notificationsEnabled;
    }

    public boolean isRemindersEnabled() { return remindersEnabled; }
    public void setRemindersEnabled(boolean remindersEnabled) {
        this.remindersEnabled = remindersEnabled;
    }
}