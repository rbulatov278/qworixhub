package com.qorix.taskmanager.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.qorix.taskmanager.R;
import com.qorix.taskmanager.adapters.NotificationAdapter;
import com.qorix.taskmanager.data.SessionManager;
import com.qorix.taskmanager.data.repository.NotificationRepository;
import com.qorix.taskmanager.models.Notification;

import java.util.List;

public class NotificationsFragment extends Fragment {

    private RecyclerView rvNotifications;
    private LinearLayout emptyState;
    private NotificationAdapter adapter;
    private NotificationRepository notificationRepository;
    private SessionManager sessionManager;
    private String currentUserId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_notifications, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sessionManager = new SessionManager(requireContext());
        notificationRepository = new NotificationRepository();
        currentUserId = sessionManager.getUserId() != null ? sessionManager.getUserId() : "";

        initViews(view);
        setupRecyclerView();
        loadNotifications();
    }

    private void initViews(View view) {
        rvNotifications = view.findViewById(R.id.rvNotifications);
        emptyState = view.findViewById(R.id.emptyState);
    }

    private void setupRecyclerView() {
        adapter = new NotificationAdapter();
        rvNotifications.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvNotifications.setAdapter(adapter);
    }

    private void loadNotifications() {
        notificationRepository.loadRecentNotifications(currentUserId,
                new NotificationRepository.NotificationsCallback() {
                    @Override
                    public void onNotificationsLoaded(List<Notification> notifications) {
                        if (!isAdded()) {
                            return;
                        }
                        adapter.submitList(notifications);
                        updateEmptyState(notifications.isEmpty());
                    }

                    @Override
                    public void onError(String message) {
                        if (isAdded()) {
                            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private void updateEmptyState(boolean isEmpty) {
        emptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        rvNotifications.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }
}
