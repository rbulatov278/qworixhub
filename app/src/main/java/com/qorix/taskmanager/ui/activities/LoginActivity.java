package com.qorix.taskmanager.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.qorix.taskmanager.R;
import com.qorix.taskmanager.data.SessionManager;
import com.qorix.taskmanager.data.repository.UserRepository;
import com.qorix.taskmanager.models.User;

public class LoginActivity extends AppCompatActivity {

    private EditText etLogin, etPassword;
    private Button btnLogin;
    private ImageView ivTogglePassword;
    private TextView tvErrorLogin, tvErrorPassword, tvErrorGeneral;
    private ProgressBar progressBar;

    private boolean isPasswordVisible;
    private UserRepository userRepository;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        userRepository = new UserRepository();
        sessionManager = new SessionManager(this);

        if (sessionManager.isLoggedIn()) {
            navigateToMain();
            return;
        }

        initViews();
        setupListeners();
        setupBackNavigation();
    }

    private void initViews() {
        etLogin = findViewById(R.id.etLogin);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        ivTogglePassword = findViewById(R.id.ivTogglePassword);
        tvErrorLogin = findViewById(R.id.tvErrorLogin);
        tvErrorPassword = findViewById(R.id.tvErrorPassword);
        tvErrorGeneral = findViewById(R.id.tvErrorGeneral);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupListeners() {
        ivTogglePassword.setOnClickListener(v -> togglePasswordVisibility());
        btnLogin.setOnClickListener(v -> attemptLogin());

        etLogin.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                clearErrors();
            }
        });

        etPassword.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                clearErrors();
            }
        });
    }

    private void setupBackNavigation() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finishAffinity();
            }
        });
    }

    private void togglePasswordVisibility() {
        if (isPasswordVisible) {
            etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            ivTogglePassword.setImageResource(R.drawable.ic_visibility_off);
            isPasswordVisible = false;
        } else {
            etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            ivTogglePassword.setImageResource(R.drawable.ic_visibility);
            isPasswordVisible = true;
        }
        etPassword.setSelection(etPassword.getText().length());
    }

    private void attemptLogin() {
        clearErrors();

        String login = etLogin.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        boolean isValid = true;
        if (login.isEmpty()) {
            showError(etLogin, tvErrorLogin, "Введите логин");
            isValid = false;
        }
        if (password.isEmpty()) {
            showError(etPassword, tvErrorPassword, "Введите пароль");
            isValid = false;
        }
        if (!isValid) {
            return;
        }

        showLoading(true);
        userRepository.authenticate(login, password, new UserRepository.AuthCallback() {
            @Override
            public void onSuccess(User user) {
                if (!isActivityActive()) {
                    return;
                }
                onLoginSuccess(user);
            }

            @Override
            public void onFailure(String message) {
                if (!isActivityActive()) {
                    return;
                }
                onLoginFailed(message);
            }
        });
    }

    private void onLoginSuccess(User user) {
        sessionManager.saveUserSession(
                user.getId(),
                user.getFullName(),
                user.getLogin(),
                user.getPosition() != null ? user.getPosition() : ""
        );
        userRepository.updateLastLogin(user.getId());

        Toast.makeText(this, "Добро пожаловать, " + user.getFullName() + "!",
                Toast.LENGTH_SHORT).show();
        navigateToMain();
    }

    private void onLoginFailed(String errorMessage) {
        showLoading(false);
        tvErrorGeneral.setText(errorMessage);
        tvErrorGeneral.setVisibility(View.VISIBLE);
        etLogin.setBackground(ContextCompat.getDrawable(this, R.drawable.input_rounded_error));
        etPassword.setBackground(ContextCompat.getDrawable(this, R.drawable.input_rounded_error));
    }

    private void navigateToMain() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void showError(EditText editText, TextView errorText, String message) {
        editText.setBackground(ContextCompat.getDrawable(this, R.drawable.input_rounded_error));
        errorText.setText(message);
        errorText.setVisibility(View.VISIBLE);
    }

    private void clearErrors() {
        tvErrorLogin.setVisibility(View.GONE);
        tvErrorPassword.setVisibility(View.GONE);
        tvErrorGeneral.setVisibility(View.GONE);
        etLogin.setBackground(ContextCompat.getDrawable(this, R.drawable.input_rounded));
        etPassword.setBackground(ContextCompat.getDrawable(this, R.drawable.input_rounded));
    }

    private void showLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        btnLogin.setVisibility(isLoading ? View.GONE : View.VISIBLE);
        btnLogin.setEnabled(!isLoading);
    }

    private boolean isActivityActive() {
        return !isFinishing() && !isDestroyed();
    }
}
