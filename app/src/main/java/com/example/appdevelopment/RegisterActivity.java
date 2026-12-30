package com.example.appdevelopment;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.appdevelopment.db.CloudNetworkSyncEngine;
import com.example.appdevelopment.db.DatabaseHelper;
import com.example.appdevelopment.model.User;

public class RegisterActivity extends AppCompatActivity {

    private EditText etName, etEmail, etPassword, etConfirm;
    private Spinner spGender;
    private CheckBox cbTerms;
    private Button btnRegister;
    private TextView tvLogin;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        dbHelper = DatabaseHelper.getInstance(this);

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirm = findViewById(R.id.etConfirm);
        spGender = findViewById(R.id.spGender);
        cbTerms = findViewById(R.id.cbTerms);
        btnRegister = findViewById(R.id.btnRegister);
        tvLogin = findViewById(R.id.tvLogin);

        btnRegister.setOnClickListener(v -> performRegistration());

        tvLogin.setOnClickListener(v -> finish());
    }

    private void performRegistration() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirm = etConfirm.getText().toString().trim();
        String role = "Student"; // Standard user registrations are always Student accounts

        if (name.isEmpty()) {
            etName.setError(getString(R.string.error_name));
            etName.requestFocus();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError(getString(R.string.error_email));
            etEmail.requestFocus();
            return;
        }

        // Check mandatory database registration constraint locally
        if (dbHelper.checkUserExists(email)) {
            etEmail.setError(getString(R.string.error_email_registered));
            etEmail.requestFocus();
            Toast.makeText(this, R.string.error_email_registered, Toast.LENGTH_LONG).show();
            return;
        }

        if (password.length() < 6) {
            etPassword.setError(getString(R.string.error_password));
            etPassword.requestFocus();
            return;
        }
        if (!password.equals(confirm)) {
            etConfirm.setError(getString(R.string.error_confirm));
            etConfirm.requestFocus();
            return;
        }
        if (spGender.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please select gender", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!cbTerms.isChecked()) {
            Toast.makeText(this, R.string.error_terms, Toast.LENGTH_SHORT).show();
            return;
        }

        String gender = spGender.getSelectedItem().toString();

        User newUser = new User(name, email, password, gender, role);
        long result = dbHelper.registerUser(newUser);

        if (result != -1) {
            // Push user registration to Cloud Network Sync Engine (Multi-Device Sync)
            CloudNetworkSyncEngine.getInstance().registerUserOnCloud(this, newUser, null);

            Toast.makeText(this, R.string.register_success, Toast.LENGTH_LONG).show();
            finish(); // Go back to Login with account registered
        } else {
            Toast.makeText(this, "Failed to register user. Try again.", Toast.LENGTH_SHORT).show();
        }
    }
}
