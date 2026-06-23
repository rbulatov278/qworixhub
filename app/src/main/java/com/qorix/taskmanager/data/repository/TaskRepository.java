package com.qorix.taskmanager.data.repository;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;
import com.qorix.taskmanager.data.firebase.FirebaseRefs;
import com.qorix.taskmanager.domain.TaskFilter;
import com.qorix.taskmanager.models.Task;

import java.util.ArrayList;
import java.util.List;

public class TaskRepository {

    private final DatabaseReference tasksRef;

    public TaskRepository() {
        FirebaseRefs.initialize();
        tasksRef = FirebaseRefs.tasks();
    }

    public interface TasksCallback {
        void onTasksLoaded(List<Task> tasks);

        void onError(String message);
    }

    public interface TaskCallback {
        void onTaskLoaded(@Nullable Task task);

        void onError(String message);
    }

    public void observeTasksForUser(String userId, @NonNull ValueEventListener listener) {
        tasksRef.addValueEventListener(listener);
    }

    public void removeListener(@NonNull ValueEventListener listener) {
        tasksRef.removeEventListener(listener);
    }

    public void loadTasksForUser(String userId, @NonNull TasksCallback callback) {
        tasksRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Task> tasks = parseTasks(snapshot);
                callback.onTasksLoaded(TaskFilter.forUser(tasks, userId));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onError("Ошибка загрузки задач");
            }
        });
    }

    public void loadTask(String taskId, @NonNull TaskCallback callback) {
        tasksRef.child(taskId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Task task = snapshot.exists() ? snapshot.getValue(Task.class) : null;
                callback.onTaskLoaded(task);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onError("Ошибка загрузки");
            }
        });
    }

    public com.google.android.gms.tasks.Task<Void> saveTask(Task task) {
        return tasksRef.child(task.getId()).setValue(task);
    }

    public com.google.android.gms.tasks.Task<Void> deleteTask(String taskId) {
        return tasksRef.child(taskId).removeValue();
    }

    public String generateTaskId() {
        String id = tasksRef.push().getKey();
        return id != null ? id : "task_" + System.currentTimeMillis();
    }

    public static List<Task> parseTasks(DataSnapshot snapshot) {
        List<Task> tasks = new ArrayList<>();
        for (DataSnapshot data : snapshot.getChildren()) {
            Task task = data.getValue(Task.class);
            if (task != null) {
                tasks.add(task);
            }
        }
        return tasks;
    }
}
