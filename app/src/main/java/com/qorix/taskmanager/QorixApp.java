package com.qorix.taskmanager;

import android.app.Application;

import com.google.firebase.database.FirebaseDatabase;
import com.qorix.taskmanager.data.firebase.FirebaseRefs;

public class QorixApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        FirebaseDatabase.getInstance().setPersistenceEnabled(true);
        FirebaseRefs.initialize();
    }
}
