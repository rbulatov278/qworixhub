package com.qorix.taskmanager.ui.fragments;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import com.qorix.taskmanager.R;
import com.qorix.taskmanager.adapters.TaskAdapter;
import com.qorix.taskmanager.data.SessionManager;
import com.qorix.taskmanager.data.repository.TaskRepository;
import com.qorix.taskmanager.domain.CsvExporter;
import com.qorix.taskmanager.domain.TaskFilter;
import com.qorix.taskmanager.models.Task;
import com.qorix.taskmanager.ui.dialogs.ConfirmDeleteDialog;

import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class TasksFragment extends Fragment implements TaskAdapter.OnTaskActionListener {

    private RecyclerView rvTasks;
    private LinearLayout emptyState;
    private FloatingActionButton fabAddTask;
    private FloatingActionButton fabExport;

    private TaskAdapter taskAdapter;
    private TaskRepository taskRepository;
    private SessionManager sessionManager;
    private ValueEventListener tasksListener;
    private String currentUserId;

    private List<Task> tasksToExport;
    private ActivityResultLauncher<Intent> saveFileLauncher;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_tasks, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        taskRepository = new TaskRepository();
        sessionManager = new SessionManager(requireContext());
        currentUserId = sessionManager.getUserId() != null ? sessionManager.getUserId() : "";

        initViews(view);
        setupRecyclerView();
        setupListeners();
        registerFileSaver();
        loadTasks();
    }

    private void initViews(View view) {
        rvTasks = view.findViewById(R.id.rvTasks);
        emptyState = view.findViewById(R.id.emptyState);
        fabAddTask = view.findViewById(R.id.fabAddTask);
        fabExport = view.findViewById(R.id.fabExport);
    }

    private void setupRecyclerView() {
        taskAdapter = new TaskAdapter(this);
        rvTasks.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvTasks.setAdapter(taskAdapter);
    }

    private void setupListeners() {
        fabAddTask.setOnClickListener(v -> openAddEditTask(null));
        fabExport.setOnClickListener(v -> exportTasks());
    }

    private void loadTasks() {
        tasksListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!isAdded()) {
                    return;
                }
                List<Task> allTasks = TaskRepository.parseTasks(snapshot);
                List<Task> userTasks = TaskFilter.forUser(allTasks, currentUserId);
                taskAdapter.submitList(userTasks);
                updateEmptyState(userTasks.isEmpty());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                if (isAdded()) {
                    Toast.makeText(requireContext(), "Ошибка загрузки задач", Toast.LENGTH_SHORT).show();
                }
            }
        };
        taskRepository.observeTasksForUser(currentUserId, tasksListener);
    }

    private void updateEmptyState(boolean isEmpty) {
        emptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        rvTasks.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onEditClick(Task task) {
        openAddEditTask(task.getId());
    }

    @Override
    public void onDeleteClick(Task task) {
        ConfirmDeleteDialog dialog = new ConfirmDeleteDialog(requireContext(), () ->
                deleteTask(task.getId()));
        dialog.show();
    }

    @Override
    public void onHistoryClick(Task task) {
        openHistory(task.getId());
    }

    @Override
    public void onTaskClick(Task task) {
    }

    private void openAddEditTask(String taskId) {
        AddEditTaskFragment fragment = AddEditTaskFragment.newInstance(taskId);
        requireActivity().getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit();
    }

    private void openHistory(String taskId) {
        HistoryFragment fragment = HistoryFragment.newInstance(taskId);
        requireActivity().getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit();
    }

    private void deleteTask(String taskId) {
        taskRepository.deleteTask(taskId)
                .addOnSuccessListener(aVoid -> {
                    if (isAdded()) {
                        Toast.makeText(requireContext(), "Задача удалена", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    if (isAdded()) {
                        Toast.makeText(requireContext(), "Ошибка удаления", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void registerFileSaver() {
        saveFileLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        Uri fileUri = result.getData().getData();
                        if (fileUri != null) {
                            writeCsvToFile(fileUri);
                        }
                    } else if (isAdded()) {
                        Toast.makeText(requireContext(), "Экспорт отменён", Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }

    private void exportTasks() {
        taskRepository.loadTasksForUser(currentUserId, new TaskRepository.TasksCallback() {
            @Override
            public void onTasksLoaded(List<Task> tasks) {
                if (!isAdded()) {
                    return;
                }
                if (tasks.isEmpty()) {
                    Toast.makeText(requireContext(), "Нет задач для экспорта",
                            Toast.LENGTH_SHORT).show();
                    return;
                }
                tasksToExport = tasks;
                openFilePicker();
            }

            @Override
            public void onError(String message) {
                if (isAdded()) {
                    Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void openFilePicker() {
        String fileName = "qorix_tasks_"
                + new SimpleDateFormat("yyyy-MM-dd_HH-mm", Locale.getDefault())
                .format(Calendar.getInstance().getTime()) + ".csv";

        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("text/csv");
        intent.putExtra(Intent.EXTRA_TITLE, fileName);
        saveFileLauncher.launch(intent);
    }

    private void writeCsvToFile(Uri fileUri) {
        try {
            OutputStream outputStream = requireContext().getContentResolver().openOutputStream(fileUri);
            if (outputStream == null) {
                Toast.makeText(requireContext(), "Не удалось создать файл", Toast.LENGTH_SHORT).show();
                return;
            }
            CsvExporter.writeTasks(outputStream, tasksToExport);
            Toast.makeText(requireContext(),
                    "✅ Файл сохранён! Экспортировано задач: " + tasksToExport.size(),
                    Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(requireContext(), "Ошибка сохранения: " + e.getMessage(),
                    Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        if (tasksListener != null) {
            taskRepository.removeListener(tasksListener);
            tasksListener = null;
        }
        super.onDestroyView();
    }
}
