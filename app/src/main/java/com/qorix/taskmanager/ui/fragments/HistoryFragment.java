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
import com.qorix.taskmanager.adapters.HistoryAdapter;
import com.qorix.taskmanager.data.repository.TaskRepository;
import com.qorix.taskmanager.models.ChangeHistory;
import com.qorix.taskmanager.models.Task;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HistoryFragment extends Fragment {

    private RecyclerView rvHistory;
    private LinearLayout emptyState;
    private HistoryAdapter adapter;
    private TaskRepository taskRepository;
    private String taskId;

    public HistoryFragment() {
    }

    public static HistoryFragment newInstance(String taskId) {
        HistoryFragment fragment = new HistoryFragment();
        Bundle args = new Bundle();
        args.putString("task_id", taskId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            taskId = getArguments().getString("task_id");
        }
        taskRepository = new TaskRepository();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_history, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        setupRecyclerView();
        loadHistory();
    }

    private void initViews(View view) {
        rvHistory = view.findViewById(R.id.rvHistory);
        emptyState = view.findViewById(R.id.emptyState);
    }

    private void setupRecyclerView() {
        adapter = new HistoryAdapter();
        rvHistory.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvHistory.setAdapter(adapter);
    }

    private void loadHistory() {
        taskRepository.loadTask(taskId, new TaskRepository.TaskCallback() {
            @Override
            public void onTaskLoaded(@Nullable Task task) {
                if (!isAdded()) {
                    return;
                }
                if (task != null && task.getHistory() != null) {
                    List<ChangeHistory> history = new ArrayList<>(task.getHistory());
                    Collections.reverse(history);
                    adapter.submitList(history);
                    updateEmptyState(history.isEmpty());
                } else {
                    updateEmptyState(true);
                }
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
        rvHistory.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }
}
