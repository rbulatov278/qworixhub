package com.qorix.taskmanager.models;

public class Notification {
    private String id;
    private String taskId;
    private String taskTitle;
    private String message;
    private long timestamp;
    private boolean isRead;
    private String type;

    public Notification() {

    }

    public Notification(String id, String taskId, String taskTitle, String message, String type) {
        this.id = id;
        this.taskId = taskId;
        this.taskTitle = taskTitle;
        this.message = message;
        this.timestamp = System.currentTimeMillis();
        this.isRead = false;
        this.type = type;
    }


    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTaskId() { return taskId; }
    public void setTaskId(String taskId) { this.taskId = taskId; }

    public String getTaskTitle() { return taskTitle; }
    public void setTaskTitle(String taskTitle) { this.taskTitle = taskTitle; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
}