package com.shinchan.vediq;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RegistrationActivity extends AppCompatActivity {

    private EditText etName, etEmail, etPassword;
    private Button btnRegister;
    private TextView tvAlreadyAccount;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registration);

        // UI Initialization
        initViews();

        dbHelper = new DatabaseHelper(this);

        btnRegister.setOnClickListener(v -> handleRegistration());

        tvAlreadyAccount.setOnClickListener(v -> finish());
    }

    private void initViews() {
        etName = findViewById(R.id.etRegName);
        etEmail = findViewById(R.id.etRegEmail);
        etPassword = findViewById(R.id.etRegPassword);
        btnRegister = findViewById(R.id.btnRegister);
        tvAlreadyAccount = findViewById(R.id.tvAlreadyAccount);
    }

    private void handleRegistration() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String pass = etPassword.getText().toString().trim();

        // 1. Basic Empty Validation
        if (name.isEmpty() || email.isEmpty() || pass.isEmpty()) {
            showToast("All fields are required!");
            return;
        }

        // 2. Email Format Validation
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showToast("Please enter a valid email address!");
            return;
        }

        // 3. Password Strength (Minimum 6 chars)
        if (pass.length() < 6) {
            showToast("Password must be at least 6 characters!");
            return;
        }

        // 4. Database Operation
        boolean success = dbHelper.registerUser(name, email, pass);
        if (success) {
            showToast("Registration Successful! Please Login.");
            finish();
        } else {
            showToast("User already exists or Registration Failed!");
        }
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}