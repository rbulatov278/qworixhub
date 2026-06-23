package com.qorix.taskmanager.data.repository;

import androidx.annotation.NonNull;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;
import com.qorix.taskmanager.data.firebase.FirebaseRefs;
import com.qorix.taskmanager.models.User;

public class UserRepository {

    private final DatabaseReference usersRef;

    public UserRepository() {
        FirebaseRefs.initialize();
        usersRef = FirebaseRefs.users();
    }

    public interface AuthCallback {
        void onSuccess(User user);

        void onFailure(String message);
    }

    public void authenticate(String login, String password, @NonNull AuthCallback callback) {
        usersRef.orderByChild("login").equalTo(login)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (!snapshot.exists()) {
                            callback.onFailure("Неверный логин или пароль");
                            return;
                        }
                        for (DataSnapshot userSnapshot : snapshot.getChildren()) {
                            User user = userSnapshot.getValue(User.class);
                            if (user != null && password.equals(user.getPassword())) {
                                callback.onSuccess(user);
                                return;
                            }
                        }
                        callback.onFailure("Неверный логин или пароль");
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        callback.onFailure("Ошибка подключения к серверу");
                    }
                });
    }

    public com.google.android.gms.tasks.Task<Void> updateLastLogin(String userId) {
        return usersRef.child(userId).child("lastLogin")
                .setValue(System.currentTimeMillis());
    }

    public com.google.android.gms.tasks.Task<Void> updateProfile(String userId, String fullName,
                                                                 String email, String phone) {
        DatabaseReference userRef = usersRef.child(userId);
        userRef.child("fullName").setValue(fullName);
        userRef.child("email").setValue(email);
        return userRef.child("phone").setValue(phone);
    }

    public com.google.android.gms.tasks.Task<Void> updateNotificationSettings(String userId,
                                                                              boolean notifications,
                                                                              boolean reminders) {
        DatabaseReference userRef = usersRef.child(userId);
        userRef.child("notificationsEnabled").setValue(notifications);
        return userRef.child("remindersEnabled").setValue(reminders);
    }
}
