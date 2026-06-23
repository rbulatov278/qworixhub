package com.qorix.taskmanager.ui.dialogs;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Window;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.qorix.taskmanager.R;
import com.qorix.taskmanager.data.SessionManager;
import com.qorix.taskmanager.data.repository.TaskRepository;
import com.qorix.taskmanager.models.Task;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class ExportDialog extends Dialog {

    private TextView tvDateFrom, tvDateTo;
    private LinearLayout llDateFrom, llDateTo;
    private Button btnCancel, btnExport;

    private Calendar dateFrom, dateTo;
    private SimpleDateFormat dateFormat;
    private List<Task> tasksToExport;
    private TaskRepository taskRepository;
    private SessionManager sessionManager;

    private OnFileSelectedListener fileSelectedListener;

    public interface OnFileSelectedListener {
        void onFileSelected(Uri uri);
    }

    public ExportDialog(@NonNull Context context, OnFileSelectedListener listener) {
        super(context);
        this.fileSelectedListener = listener;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_export);

        taskRepository = new TaskRepository();
        sessionManager = new SessionManager(getContext());

        dateFrom = Calendar.getInstance();
        dateFrom.set(Calendar.DAY_OF_MONTH, 1);
        dateTo = Calendar.getInstance();
        dateFormat = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());

        initViews();
        setupListeners();

        if (getWindow() != null) {
            getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            getWindow().setLayout(
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }

        setCancelable(true);
    }

    private void initViews() {
        tvDateFrom = findViewById(R.id.tvDateFrom);
        tvDateTo = findViewById(R.id.tvDateTo);
        llDateFrom = findViewById(R.id.llDateFrom);
        llDateTo = findViewById(R.id.llDateTo);
        btnCancel = findViewById(R.id.btnCancel);
        btnExport = findViewById(R.id.btnExport);

        tvDateFrom.setText(dateFormat.format(dateFrom.getTime()));
        tvDateTo.setText(dateFormat.format(dateTo.getTime()));
    }

    private void setupListeners() {
        llDateFrom.setOnClickListener(v -> showDatePicker(true));
        llDateTo.setOnClickListener(v -> showDatePicker(false));
        btnCancel.setOnClickListener(v -> dismiss());
        btnExport.setOnClickListener(v -> startExport());
    }

    private void showDatePicker(boolean isFromDate) {
        Calendar calendar = isFromDate ? dateFrom : dateTo;
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                getContext(),
                (view, year, month, dayOfMonth) -> {
                    calendar.set(year, month, dayOfMonth);
                    if (isFromDate) {
                        tvDateFrom.setText(dateFormat.format(calendar.getTime()));
                    } else {
                        tvDateTo.setText(dateFormat.format(calendar.getTime()));
                    }
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private void startExport() {
        btnExport.setEnabled(false);
        btnExport.setText("Загрузка...");

        String userId = sessionManager.getUserId() != null ? sessionManager.getUserId() : "";
        taskRepository.loadTasksForUser(userId, new TaskRepository.TasksCallback() {
            @Override
            public void onTasksLoaded(List<Task> tasks) {
                tasksToExport = new ArrayList<>();
                long fromTime = dateFrom.getTimeInMillis();
                long toTime = dateTo.getTimeInMillis();

                for (Task task : tasks) {
                    long taskTime = task.getDeadline();
                    if (taskTime >= fromTime && taskTime <= toTime) {
                        tasksToExport.add(task);
                    }
                }

                if (tasksToExport.isEmpty()) {
                    Toast.makeText(getContext(), "Нет задач за выбранный период",
                            Toast.LENGTH_SHORT).show();
                    resetButton();
                    return;
                }
                openFilePicker();
            }

            @Override
            public void onError(String message) {
                Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
                resetButton();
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

        if (fileSelectedListener != null) {
            getContext().startActivity(intent);
            dismiss();
            Toast.makeText(getContext(), "Выберите место для сохранения файла",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void resetButton() {
        btnExport.setEnabled(true);
        btnExport.setText("Экспортировать");
    }

    public List<Task> getTasksToExport() {
        return tasksToExport;
    }
}
