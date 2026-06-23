package com.qorix.taskmanager.ui.fragments;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;
import com.qorix.taskmanager.R;
import com.qorix.taskmanager.data.SessionManager;
import com.qorix.taskmanager.data.firebase.FirebaseRefs;
import com.qorix.taskmanager.data.repository.TaskRepository;
import com.qorix.taskmanager.domain.TaskStatusResolver;
import com.qorix.taskmanager.domain.TaskValidator;
import com.qorix.taskmanager.managers.NotificationScheduler;
import com.qorix.taskmanager.models.ChangeHistory;
import com.qorix.taskmanager.models.Task;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public class AddEditTaskFragment extends Fragment {

    private EditText etTaskTitle, etDescription;
    private Spinner spinnerService, spinnerEmployee, spinnerClient;
    private TextView tvDeadline, tvProgressValue;
    private TextView tvErrorTitle, tvErrorService, tvErrorEmployee, tvErrorClient, tvErrorDeadline;
    private ImageView ivCalendar;
    private SeekBar seekBarProgress;
    private Button btnCancel, btnSave;
    private TextView tvTitle;

    private DatabaseReference employeesRef;
    private DatabaseReference clientsRef;
    private TaskRepository taskRepository;
    private SessionManager sessionManager;
    private NotificationScheduler notificationScheduler;
    private ValueEventListener employeesListener;
    private ValueEventListener clientsListener;

    private Calendar selectedDate;
    private SimpleDateFormat dateFormat;

    private String taskId;
    private Task existingTask;
    private Button btnAddClient, btnSaveClient, btnCancelClient;
    private LinearLayout llNewClient;
    private EditText etNewClientName, etNewClientContact, etNewClientPhone, etNewClientEmail;

    private List<String> serviceList;
    private List<String> employeeNames;
    private List<String> employeeIds;
    private List<String> clientNames;
    private List<String> clientIds;

    private boolean employeesLoaded;
    private boolean clientsLoaded;

    public AddEditTaskFragment() {
    }

    public static AddEditTaskFragment newInstance(String taskId) {
        AddEditTaskFragment fragment = new AddEditTaskFragment();
        Bundle args = new Bundle();
        args.putString("task_id", taskId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FirebaseRefs.initialize();
        employeesRef = FirebaseRefs.employees();
        clientsRef = FirebaseRefs.clients();
        taskRepository = new TaskRepository();
        notificationScheduler = new NotificationScheduler(requireContext());

        if (getArguments() != null) {
            taskId = getArguments().getString("task_id");
        }

        selectedDate = Calendar.getInstance();
        dateFormat = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_add_edit_task, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sessionManager = new SessionManager(requireContext());
        initViews(view);
        initSpinners();
        setupListeners();

        if (taskId != null) {
            tvTitle.setText("Редактирование задачи");
            btnSave.setText("Сохранить");
            loadTaskData();
        } else {
            tvTitle.setText("Новая задача");
            btnSave.setText("Создать");
        }
    }

    private void initViews(View view) {
        tvTitle = view.findViewById(R.id.tvTitle);
        etTaskTitle = view.findViewById(R.id.etTaskTitle);
        etDescription = view.findViewById(R.id.etDescription);
        spinnerService = view.findViewById(R.id.spinnerService);
        spinnerEmployee = view.findViewById(R.id.spinnerEmployee);
        spinnerClient = view.findViewById(R.id.spinnerClient);
        tvDeadline = view.findViewById(R.id.tvDeadline);
        tvProgressValue = view.findViewById(R.id.tvProgressValue);
        ivCalendar = view.findViewById(R.id.ivCalendar);
        seekBarProgress = view.findViewById(R.id.seekBarProgress);
        btnCancel = view.findViewById(R.id.btnCancel);
        btnSave = view.findViewById(R.id.btnSave);
        btnAddClient = view.findViewById(R.id.btnAddClient);
        btnSaveClient = view.findViewById(R.id.btnSaveClient);
        btnCancelClient = view.findViewById(R.id.btnCancelClient);
        llNewClient = view.findViewById(R.id.llNewClient);
        etNewClientName = view.findViewById(R.id.etNewClientName);
        etNewClientContact = view.findViewById(R.id.etNewClientContact);
        etNewClientPhone = view.findViewById(R.id.etNewClientPhone);
        etNewClientEmail = view.findViewById(R.id.etNewClientEmail);

        tvErrorTitle = view.findViewById(R.id.tvErrorTitle);
        tvErrorService = view.findViewById(R.id.tvErrorService);
        tvErrorEmployee = view.findViewById(R.id.tvErrorEmployee);
        tvErrorClient = view.findViewById(R.id.tvErrorClient);
        tvErrorDeadline = view.findViewById(R.id.tvErrorDeadline);
    }

    private void initSpinners() {
        serviceList = new ArrayList<>();
        serviceList.add("Разработка");
        serviceList.add("Продвижение");
        serviceList.add("Обслуживание");
        serviceList.add("Доработка");
        serviceList.add("Корпоративный сайт");
        serviceList.add("SEO оптимизация");
        serviceList.add("Контекстная реклама");
        serviceList.add("Интернет-магазин");
        serviceList.add("Одностраничный сайт");
        serviceList.add("Реклама в Авито");
        serviceList.add("Сайт-каталог");
        serviceList.add("Настройка Битрикс24");

        ArrayAdapter<String> serviceAdapter = new ArrayAdapter<>(
                requireContext(), R.layout.spinner_item, serviceList);
        serviceAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spinnerService.setAdapter(serviceAdapter);

        employeeNames = new ArrayList<>();
        employeeIds = new ArrayList<>();
        clientNames = new ArrayList<>();
        clientIds = new ArrayList<>();

        loadEmployees();
        loadClients();
    }

    private void loadEmployees() {
        employeesListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!isAdded()) {
                    return;
                }
                employeeNames.clear();
                employeeIds.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    String id = data.child("id").getValue(String.class);
                    String name = data.child("fullName").getValue(String.class);
                    if (id != null && name != null) {
                        employeeIds.add(id);
                        employeeNames.add(name);
                    }
                }
                ArrayAdapter<String> adapter = new ArrayAdapter<>(
                        requireContext(), R.layout.spinner_item, employeeNames);
                adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
                spinnerEmployee.setAdapter(adapter);
                employeesLoaded = true;
                tryApplyTaskToForm();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                if (isAdded()) {
                    Toast.makeText(requireContext(), "Ошибка загрузки сотрудников",
                            Toast.LENGTH_SHORT).show();
                }
            }
        };
        employeesRef.addValueEventListener(employeesListener);
    }

    private void loadClients() {
        clientsListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!isAdded()) {
                    return;
                }
                clientNames.clear();
                clientIds.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    String id = data.child("id").getValue(String.class);
                    String name = data.child("name").getValue(String.class);
                    if (id != null && name != null) {
                        clientIds.add(id);
                        clientNames.add(name);
                    }
                }
                ArrayAdapter<String> adapter = new ArrayAdapter<>(
                        requireContext(), R.layout.spinner_item, clientNames);
                adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
                spinnerClient.setAdapter(adapter);
                clientsLoaded = true;
                tryApplyTaskToForm();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                if (isAdded()) {
                    Toast.makeText(requireContext(), "Ошибка загрузки клиентов",
                            Toast.LENGTH_SHORT).show();
                }
            }
        };
        clientsRef.addValueEventListener(clientsListener);
    }

    private void saveNewClient() {
        String name = etNewClientName.getText().toString().trim();
        String contact = etNewClientContact.getText().toString().trim();
        String phone = etNewClientPhone.getText().toString().trim();
        String email = etNewClientEmail.getText().toString().trim();

        if (name.isEmpty()) {
            etNewClientName.setError("Введите название клиента");
            return;
        }

        String newClientId = clientsRef.push().getKey();
        if (newClientId == null) {
            return;
        }

        Map<String, Object> clientData = new HashMap<>();
        clientData.put("id", newClientId);
        clientData.put("name", name);
        clientData.put("contactPerson", contact);
        clientData.put("phone", phone);
        clientData.put("email", email);

        clientsRef.child(newClientId).setValue(clientData)
                .addOnSuccessListener(aVoid -> {
                    if (isAdded()) {
                        Toast.makeText(requireContext(), "Клиент добавлен", Toast.LENGTH_SHORT).show();
                        clearNewClientFields();
                        llNewClient.setVisibility(View.GONE);
                    }
                })
                .addOnFailureListener(e -> {
                    if (isAdded()) {
                        Toast.makeText(requireContext(), "Ошибка: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void clearNewClientFields() {
        etNewClientName.setText("");
        etNewClientContact.setText("");
        etNewClientPhone.setText("");
        etNewClientEmail.setText("");
    }

    private void setupListeners() {
        btnAddClient.setOnClickListener(v -> llNewClient.setVisibility(View.VISIBLE));
        btnSaveClient.setOnClickListener(v -> saveNewClient());
        btnCancelClient.setOnClickListener(v -> {
            llNewClient.setVisibility(View.GONE);
            clearNewClientFields();
        });

        ivCalendar.setOnClickListener(v -> showDatePicker());
        tvDeadline.setOnClickListener(v -> showDatePicker());

        seekBarProgress.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvProgressValue.setText(progress + "%");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        btnCancel.setOnClickListener(v -> requireActivity().getSupportFragmentManager().popBackStack());
        btnSave.setOnClickListener(v -> saveTask());
    }

    private void showDatePicker() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                requireContext(),
                (view, year, month, dayOfMonth) -> {
                    selectedDate.set(year, month, dayOfMonth);
                    tvDeadline.setText(dateFormat.format(selectedDate.getTime()));
                    tvDeadline.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary));
                },
                selectedDate.get(Calendar.YEAR),
                selectedDate.get(Calendar.MONTH),
                selectedDate.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private void loadTaskData() {
        taskRepository.loadTask(taskId, new TaskRepository.TaskCallback() {
            @Override
            public void onTaskLoaded(@Nullable Task task) {
                if (!isAdded()) {
                    return;
                }
                if (task != null) {
                    existingTask = task;
                    tryApplyTaskToForm();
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

    private void tryApplyTaskToForm() {
        if (existingTask == null || !employeesLoaded || !clientsLoaded) {
            return;
        }
        etTaskTitle.setText(existingTask.getTitle());
        etDescription.setText(existingTask.getDescription());

        int servicePos = serviceList.indexOf(existingTask.getService());
        if (servicePos >= 0) {
            spinnerService.setSelection(servicePos);
        }

        int empPos = employeeIds.indexOf(existingTask.getEmployeeId());
        if (empPos >= 0) {
            spinnerEmployee.setSelection(empPos);
        }

        int clientPos = clientIds.indexOf(existingTask.getClientId());
        if (clientPos >= 0) {
            spinnerClient.setSelection(clientPos);
        }

        selectedDate.setTimeInMillis(existingTask.getDeadline());
        tvDeadline.setText(dateFormat.format(selectedDate.getTime()));
        tvDeadline.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary));
        seekBarProgress.setProgress(existingTask.getProgress());
        tvProgressValue.setText(existingTask.getProgress() + "%");
    }

    private void saveTask() {
        clearErrors();

        String title = etTaskTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String service = spinnerService.getSelectedItem() != null
                ? spinnerService.getSelectedItem().toString() : "";
        int empPos = spinnerEmployee.getSelectedItemPosition();
        int clientPos = spinnerClient.getSelectedItemPosition();

        TaskValidator.Result validation = TaskValidator.validate(
                title, service, empPos, clientPos,
                employeeIds.size(), clientIds.size(), selectedDate);

        if (!validation.isValid()) {
            if (validation.getTitleError() != null) {
                showError(etTaskTitle, tvErrorTitle, validation.getTitleError());
            }
            if (validation.getServiceError() != null) {
                showError(null, tvErrorService, validation.getServiceError());
            }
            if (validation.getEmployeeError() != null) {
                showError(null, tvErrorEmployee, validation.getEmployeeError());
            }
            if (validation.getClientError() != null) {
                showError(null, tvErrorClient, validation.getClientError());
            }
            if (validation.getDeadlineError() != null) {
                showError(null, tvErrorDeadline, validation.getDeadlineError());
            }
            return;
        }

        String employeeId = employeeIds.get(empPos);
        String employeeName = employeeNames.get(empPos);
        String clientId = clientIds.get(clientPos);
        String clientName = clientNames.get(clientPos);
        int progress = seekBarProgress.getProgress();

        if (taskId == null) {
            createTask(title, description, service, employeeId, employeeName,
                    clientId, clientName, progress);
        } else {
            updateTask(title, description, service, employeeId, employeeName,
                    clientId, clientName, progress);
        }
    }

    private void createTask(String title, String description, String service,
                            String employeeId, String employeeName,
                            String clientId, String clientName, int progress) {
        String newTaskId = taskRepository.generateTaskId();
        Task task = new Task(newTaskId, title, service, selectedDate.getTimeInMillis());
        task.setDescription(description);
        task.setEmployeeId(employeeId);
        task.setEmployeeName(employeeName);
        task.setClientId(clientId);
        task.setClientName(clientName);
        task.setProgress(progress);
        task.setCreatedBy(sessionManager.getUserId());
        task.setStatus(TaskStatusResolver.resolve(progress, selectedDate.getTimeInMillis()));

        ChangeHistory history = new ChangeHistory(
                "hist_" + System.currentTimeMillis(),
                sessionManager.getUserId(),
                sessionManager.getUserName(),
                "all", "", "Создана задача", "create"
        );
        task.addHistory(history);

        taskRepository.saveTask(task)
                .addOnSuccessListener(aVoid -> {
                    if (!isAdded()) {
                        return;
                    }
                    notificationScheduler.sendTaskAssignedNotification(
                            employeeId, newTaskId, title,
                            "Вам назначена новая задача: " + title);
                    notificationScheduler.scheduleDeadlineReminder(
                            newTaskId, title, employeeId, selectedDate.getTimeInMillis());
                    Toast.makeText(requireContext(), "Задача создана", Toast.LENGTH_SHORT).show();
                    requireActivity().getSupportFragmentManager().popBackStack();
                })
                .addOnFailureListener(e -> {
                    if (isAdded()) {
                        Toast.makeText(requireContext(), "Ошибка: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void updateTask(String title, String description, String service,
                            String employeeId, String employeeName,
                            String clientId, String clientName, int progress) {
        if (existingTask == null) {
            return;
        }

        String oldTitle = existingTask.getTitle();
        String oldDescription = existingTask.getDescription();
        String oldService = existingTask.getService();
        long oldDeadline = existingTask.getDeadline();
        int oldProgress = existingTask.getProgress();
        String oldEmployeeId = existingTask.getEmployeeId();
        long newDeadline = selectedDate.getTimeInMillis();

        existingTask.setTitle(title);
        existingTask.setDescription(description);
        existingTask.setService(service);
        existingTask.setEmployeeId(employeeId);
        existingTask.setEmployeeName(employeeName);
        existingTask.setClientId(clientId);
        existingTask.setClientName(clientName);
        existingTask.setDeadline(newDeadline);
        existingTask.setProgress(progress);
        existingTask.setUpdatedAt(System.currentTimeMillis());
        existingTask.setStatus(TaskStatusResolver.resolve(progress, newDeadline));

        if (!Objects.equals(oldTitle, title)) {
            existingTask.addHistory(new ChangeHistory(
                    "hist_" + System.currentTimeMillis(),
                    sessionManager.getUserId(), sessionManager.getUserName(),
                    "title", oldTitle, title, "update"));
        }
        if (!Objects.equals(oldDescription, description)) {
            existingTask.addHistory(new ChangeHistory(
                    "hist_" + System.currentTimeMillis(),
                    sessionManager.getUserId(), sessionManager.getUserName(),
                    "description", oldDescription, description, "update"));
        }
        if (!Objects.equals(oldService, service)) {
            existingTask.addHistory(new ChangeHistory(
                    "hist_" + System.currentTimeMillis(),
                    sessionManager.getUserId(), sessionManager.getUserName(),
                    "service", oldService, service, "update"));
        }
        if (oldDeadline != newDeadline) {
            existingTask.addHistory(new ChangeHistory(
                    "hist_" + System.currentTimeMillis(),
                    sessionManager.getUserId(), sessionManager.getUserName(),
                    "deadline",
                    dateFormat.format(oldDeadline),
                    dateFormat.format(newDeadline),
                    "update"));
        }
        if (oldProgress != progress) {
            existingTask.addHistory(new ChangeHistory(
                    "hist_" + System.currentTimeMillis(),
                    sessionManager.getUserId(), sessionManager.getUserName(),
                    "progress", oldProgress + "%", progress + "%", "update"));
        }

        taskRepository.saveTask(existingTask)
                .addOnSuccessListener(aVoid -> {
                    if (!isAdded()) {
                        return;
                    }
                    if (oldDeadline != newDeadline || !Objects.equals(oldEmployeeId, employeeId)) {
                        notificationScheduler.cancelDeadlineReminder(taskId);
                        notificationScheduler.scheduleDeadlineReminder(
                                taskId, title, employeeId, newDeadline);
                    }
                    if (!Objects.equals(oldEmployeeId, employeeId)) {
                        notificationScheduler.sendTaskAssignedNotification(
                                employeeId, taskId, title,
                                "Вам назначена задача: " + title);
                    }
                    Toast.makeText(requireContext(), "Задача обновлена", Toast.LENGTH_SHORT).show();
                    requireActivity().getSupportFragmentManager().popBackStack();
                })
                .addOnFailureListener(e -> {
                    if (isAdded()) {
                        Toast.makeText(requireContext(), "Ошибка: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void showError(View view, TextView errorText, String message) {
        if (view instanceof EditText) {
            ((EditText) view).setBackground(
                    ContextCompat.getDrawable(requireContext(), R.drawable.input_rounded_error));
        }
        errorText.setText(message);
        errorText.setVisibility(View.VISIBLE);
    }

    private void clearErrors() {
        tvErrorTitle.setVisibility(View.GONE);
        tvErrorService.setVisibility(View.GONE);
        tvErrorEmployee.setVisibility(View.GONE);
        tvErrorClient.setVisibility(View.GONE);
        tvErrorDeadline.setVisibility(View.GONE);
        etTaskTitle.setBackground(
                ContextCompat.getDrawable(requireContext(), R.drawable.input_rounded));
    }

    @Override
    public void onDestroyView() {
        if (employeesRef != null && employeesListener != null) {
            employeesRef.removeEventListener(employeesListener);
        }
        if (clientsRef != null && clientsListener != null) {
            clientsRef.removeEventListener(clientsListener);
        }
        super.onDestroyView();
    }
}
