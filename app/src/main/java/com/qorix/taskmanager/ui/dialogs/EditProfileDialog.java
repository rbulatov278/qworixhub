package com.qorix.taskmanager.ui.dialogs;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.qorix.taskmanager.R;
import com.qorix.taskmanager.data.SessionManager;
import com.qorix.taskmanager.data.repository.UserRepository;

public class EditProfileDialog extends Dialog {

    private EditText etFullName, etEmail, etPhone;
    private Button btnCancel, btnSave;

    private UserRepository userRepository;
    private SessionManager sessionManager;
    private String currentUserId;

    public EditProfileDialog(@NonNull Context context) {
        super(context);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_edit_profile);

        userRepository = new UserRepository();
        sessionManager = new SessionManager(getContext());
        currentUserId = sessionManager.getUserId() != null ? sessionManager.getUserId() : "";

        initViews();
        loadCurrentData();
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
        etFullName = findViewById(R.id.etFullName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        btnCancel = findViewById(R.id.btnCancel);
        btnSave = findViewById(R.id.btnSave);
    }

    private void loadCurrentData() {
        etFullName.setText(sessionManager.getUserName());
        etEmail.setText(sessionManager.getUserEmail());
        etPhone.setText(sessionManager.getUserPhone());
    }

    private void setupListeners() {
        btnCancel.setOnClickListener(v -> dismiss());
        btnSave.setOnClickListener(v -> saveProfile());
    }

    private void saveProfile() {
        String fullName = etFullName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();

        if (fullName.isEmpty()) {
            etFullName.setError("Введите ФИО");
            return;
        }

        userRepository.updateProfile(currentUserId, fullName, email, phone);
        sessionManager.saveProfile(fullName, email, phone);

        Toast.makeText(getContext(), "Профиль обновлен", Toast.LENGTH_SHORT).show();
        dismiss();
    }
}
