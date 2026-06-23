package com.qorix.taskmanager.ui.activities;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.qorix.taskmanager.R;
import com.qorix.taskmanager.ui.fragments.NotificationsFragment;
import com.qorix.taskmanager.ui.fragments.SettingsFragment;
import com.qorix.taskmanager.ui.fragments.TasksFragment;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;
    private TextView tvTitle;
    private ImageView ivNotifications;

    private final ActivityResultLauncher<String> notificationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupBottomNavigation();
        requestNotificationPermissionIfNeeded();

        if (savedInstanceState == null) {
            loadFragment(new TasksFragment(), "Мои задачи");
        }
    }

    private void initViews() {
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        tvTitle = findViewById(R.id.tvTitle);
        ivNotifications = findViewById(R.id.ivNotifications);

        ivNotifications.setOnClickListener(v ->
                loadFragment(new NotificationsFragment(), "Уведомления"));
    }

    private void setupBottomNavigation() {
        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment fragment = null;
            String title = "";

            if (item.getItemId() == R.id.nav_tasks) {
                fragment = new TasksFragment();
                title = "Мои задачи";
            } else if (item.getItemId() == R.id.nav_settings) {
                fragment = new SettingsFragment();
                title = "Настройки";
            }

            if (fragment != null) {
                loadFragment(fragment, title);
                return true;
            }
            return false;
        });
    }

    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }

    private void loadFragment(Fragment fragment, String title) {
        tvTitle.setText(title);
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}
