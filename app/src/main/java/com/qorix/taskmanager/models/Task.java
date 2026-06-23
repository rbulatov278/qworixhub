package com.qorix.taskmanager.models;

import java.util.ArrayList;
import java.util.List;

public class Task {
    private String id;
    private String title;
    private String description;
    private String service;
    private String employeeId;
    private String employeeName;
    private String clientId;
    private String clientName;
    private long deadline;
    private int progress;
    private String status;

    private long createdAt;
    private long updatedAt;
    private String createdBy;
    private List<ChangeHistory> history;
    private List<Notification> notifications;

    public Task() {
        this.history = new ArrayList<>();
        this.notifications = new ArrayList<>();
    }

    public Task(String id, String title, String service, long deadline) {
        this.id = id;
        this.title = title;
        this.service = service;
        this.deadline = deadline;
        this.progress = 0;
        this.status = "new";
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
        this.history = new ArrayList<>();
        this.notifications = new ArrayList<>();
    }


    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getService() { return service; }
    public void setService(String service) { this.service = service; }

    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }

    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }

    public String getClientId() { return clientId; }
    public void setClientId(String clientId) { this.clientId = clientId; }

    public String getClientName() { return clientName; }
    public void setClientName(String clientName) { this.clientName = clientName; }

    public long getDeadline() { return deadline; }
    public void setDeadline(long deadline) { this.deadline = deadline; }

    public int getProgress() { return progress; }
    public void setProgress(int progress) { this.progress = progress; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }



    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    public List<ChangeHistory> getHistory() { return history; }
    public void setHistory(List<ChangeHistory> history) { this.history = history; }

    public List<Notification> getNotifications() { return notifications; }
    public void setNotifications(List<Notification> notifications) {
        this.notifications = notifications;
    }

    public void addHistory(ChangeHistory change) {
        if (this.history == null) {
            this.history = new ArrayList<>();
        }
        this.history.add(change);
        this.updatedAt = System.currentTimeMillis();
    }

    public void addNotification(Notification notification) {
        if (this.notifications == null) {
            this.notifications = new ArrayList<>();
        }
        this.notifications.add(notification);
    }
}