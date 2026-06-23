package com.qorix.taskmanager.domain;

import com.qorix.taskmanager.models.Task;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class TaskFilter {

    private TaskFilter() {
    }

    public static List<Task> forUser(List<Task> tasks, String userId) {
        if (userId == null || userId.isEmpty()) {
            return new ArrayList<>();
        }
        List<Task> filtered = new ArrayList<>();
        for (Task task : tasks) {
            if (belongsToUser(task, userId)) {
                filtered.add(task);
            }
        }
        return filtered;
    }

    public static boolean belongsToUser(Task task, String userId) {
        if (task == null || userId == null || userId.isEmpty()) {
            return false;
        }
        return Objects.equals(userId, task.getCreatedBy())
                || Objects.equals(userId, task.getEmployeeId());
    }
}
