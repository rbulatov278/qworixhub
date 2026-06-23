package com.qorix.taskmanager.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SwitchCompat;
import androidx.fragment.app.Fragment;

import com.qorix.taskmanager.R;
import com.qorix.taskmanager.data.SessionManager;
import com.qorix.taskmanager.data.repository.UserRepository;
import com.qorix.taskmanager.ui.activities.LoginActivity;
import com.qorix.taskmanager.ui.dialogs.EditProfileDialog;

public class SettingsFragment extends Fragment {

    private TextView tvFullName, tvPosition, tvEmail, tvPhone;
    private Button btnEditProfile, btnLogout;
    private SwitchCompat switchNotifications, switchReminders;

    private SessionManager sessionManager;
    private UserRepository userRepository;
    private String currentUserId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sessionManager = new SessionManager(requireContext());
        userRepository = new UserRepository();
        currentUserId = sessionManager.getUserId() != null ? sessionManager.getUserId() : "";

        initViews(view);
        loadUserData();
        setupListeners();
    }

    private void initViews(View view) {
        tvFullName = view.findViewById(R.id.tvFullName);
        tvPosition = view.findViewById(R.id.tvPosition);
        tvEmail = view.findViewById(R.id.tvEmail);
        tvPhone = view.findViewById(R.id.tvPhone);
        btnEditProfile = view.findViewById(R.id.btnEditProfile);
        btnLogout = view.findViewById(R.id.btnLogout);
        switchNotifications = view.findViewById(R.id.switchNotifications);
        switchReminders = view.findViewById(R.id.switchReminders);
    }

    private void loadUserData() {
        tvFullName.setText(sessionManager.getUserName());
        tvPosition.setText(sessionManager.getUserPosition());
        tvEmail.setText(sessionManager.getUserEmail().isEmpty()
                ? "email@qorix.ru" : sessionManager.getUserEmail());
        tvPhone.setText(sessionManager.getUserPhone().isEmpty()
                ? "+7 (999) 000-00-00" : sessionManager.getUserPhone());

        switchNotifications.setChecked(sessionManager.areNotificationsEnabled());
        switchReminders.setChecked(sessionManager.areRemindersEnabled());
    }

    private void setupListeners() {
        btnEditProfile.setOnClickListener(v -> {
            EditProfileDialog dialog = new EditProfileDialog(requireContext());
            dialog.setOnDismissListener(dialogInterface -> loadUserData());
            dialog.show();
        });

        btnLogout.setOnClickListener(v -> {
            sessionManager.clear();
            Intent intent = new Intent(requireActivity(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            requireActivity().finish();
        });

        switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            sessionManager.setNotificationsEnabled(isChecked);
            userRepository.updateNotificationSettings(
                    currentUserId, isChecked, sessionManager.areRemindersEnabled());
        });

        switchReminders.setOnCheckedChangeListener((buttonView, isChecked) -> {
            sessionManager.setRemindersEnabled(isChecked);
            userRepository.updateNotificationSettings(
                    currentUserId, sessionManager.areNotificationsEnabled(), isChecked);
        });
    }
}
