package com.example.recipenook.activities;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputLayout;
import com.example.recipenook.R;
import com.example.recipenook.database.AppDatabase;
import com.example.recipenook.models.User;

public class LoginActivity extends AppCompatActivity {
    private AppDatabase db;
    private EditText etEmail, etPassword, etName;
    private MaterialButton btnLogin, btnRegister;
    private TextView tvSwitchMode;
    private TextInputLayout tilName;
    private boolean isLoginMode = true;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        db = AppDatabase.getInstance(this);
        sharedPreferences = getSharedPreferences("user_session", Context.MODE_PRIVATE);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etName = findViewById(R.id.etName);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);
        tvSwitchMode = findViewById(R.id.tvSwitchMode);
        tilName = findViewById(R.id.tilName);

        // Если уже есть сохранённая сессия — закрываем окно входа
        String savedEmail = sharedPreferences.getString("current_user", null);
        if (savedEmail != null) {
            MainActivity.currentUserEmail = savedEmail;
            finish();
            return;
        }

        btnLogin.setOnClickListener(v -> {
            if (isLoginMode) {
                login();
            } else {
                register();
            }
        });

        btnRegister.setOnClickListener(v -> {
            isLoginMode = false;
            tilName.setVisibility(View.VISIBLE);
            btnLogin.setText("Зарегистрироваться");
            btnRegister.setVisibility(View.GONE);
            tvSwitchMode.setText("Уже есть аккаунт? Войти");
        });

        tvSwitchMode.setOnClickListener(v -> {
            isLoginMode = true;
            tilName.setVisibility(View.GONE);
            btnLogin.setText("Войти");
            btnRegister.setVisibility(View.VISIBLE);
            tvSwitchMode.setText("Нет аккаунта? Зарегистрироваться");
        });
    }

    private void login() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        User user = db.userDao().login(email, password);
        if (user != null) {
            MainActivity.currentUserEmail = email;
            sharedPreferences.edit().putString("current_user", email).apply();
            Toast.makeText(this, "Добро пожаловать, " + user.name, Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Неверный email или пароль", Toast.LENGTH_SHORT).show();
        }
    }

    private void register() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String name = etName.getText().toString().trim();
        if (email.isEmpty() || password.isEmpty() || name.isEmpty()) {
            Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }
        if (db.userDao().getUserByEmail(email) != null) {
            Toast.makeText(this, "Пользователь уже существует", Toast.LENGTH_SHORT).show();
            return;
        }
        User user = new User(email, password, name);
        db.userDao().insert(user);
        Toast.makeText(this, "Регистрация успешна! Теперь войдите", Toast.LENGTH_SHORT).show();
        isLoginMode = true;
        tilName.setVisibility(View.GONE);
        btnLogin.setText("Войти");
        btnRegister.setVisibility(View.VISIBLE);
        tvSwitchMode.setText("Нет аккаунта? Зарегистрироваться");
        etEmail.setText("");
        etPassword.setText("");
        etName.setText("");
    }
}