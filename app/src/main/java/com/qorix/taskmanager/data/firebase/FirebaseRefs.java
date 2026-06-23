package com.qorix.taskmanager.data.firebase;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public final class FirebaseRefs {

    private static FirebaseDatabase database;
    private static DatabaseReference usersRef;
    private static DatabaseReference tasksRef;
    private static DatabaseReference notificationsRef;
    private static DatabaseReference employeesRef;
    private static DatabaseReference clientsRef;
    private static boolean initialized;

    private FirebaseRefs() {
    }

    public static void initialize() {
        if (initialized) {
            return;
        }
        database = FirebaseDatabase.getInstance();
        usersRef = database.getReference("users");
        tasksRef = database.getReference("tasks");
        notificationsRef = database.getReference("notifications");
        employeesRef = database.getReference("employees");
        clientsRef = database.getReference("clients");
        initialized = true;
    }

    public static DatabaseReference users() {
        ensureInitialized();
        return usersRef;
    }

    public static DatabaseReference tasks() {
        ensureInitialized();
        return tasksRef;
    }

    public static DatabaseReference notifications() {
        ensureInitialized();
        return notificationsRef;
    }

    public static DatabaseReference employees() {
        ensureInitialized();
        return employeesRef;
    }

    public static DatabaseReference clients() {
        ensureInitialized();
        return clientsRef;
    }

    public static DatabaseReference user(String userId) {
        return users().child(userId);
    }

    public static DatabaseReference task(String taskId) {
        return tasks().child(taskId);
    }

    public static DatabaseReference userNotifications(String userId) {
        return notifications().child(userId);
    }

    public static FirebaseDatabase database() {
        ensureInitialized();
        return database;
    }

    private static void ensureInitialized() {
        if (!initialized) {
            initialize();
        }
    }
}
