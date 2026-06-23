package com.qorix.taskmanager.models;

public class ChangeHistory {
    private String id;
    private long timestamp;
    private String changedBy;
    private String changedByUser;
    private String field;
    private String oldValue;
    private String newValue;
    private String changeType;

    public ChangeHistory() {

    }

    public ChangeHistory(String id, String changedBy, String changedByUser,
                         String field, String oldValue, String newValue, String changeType) {
        this.id = id;
        this.timestamp = System.currentTimeMillis();
        this.changedBy = changedBy;
        this.changedByUser = changedByUser;
        this.field = field;
        this.oldValue = oldValue;
        this.newValue = newValue;
        this.changeType = changeType;
    }


    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public String getChangedBy() { return changedBy; }
    public void setChangedBy(String changedBy) { this.changedBy = changedBy; }

    public String getChangedByUser() { return changedByUser; }
    public void setChangedByUser(String changedByUser) { this.changedByUser = changedByUser; }

    public String getField() { return field; }
    public void setField(String field) { this.field = field; }

    public String getOldValue() { return oldValue; }
    public void setOldValue(String oldValue) { this.oldValue = oldValue; }

    public String getNewValue() { return newValue; }
    public void setNewValue(String newValue) { this.newValue = newValue; }

    public String getChangeType() { return changeType; }
    public void setChangeType(String changeType) { this.changeType = changeType; }
}