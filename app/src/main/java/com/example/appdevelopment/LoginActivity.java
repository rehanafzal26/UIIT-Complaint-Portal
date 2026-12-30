package com.example.appdevelopment;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.appdevelopment.db.CloudNetworkSyncEngine;
import com.example.appdevelopment.db.DatabaseHelper;
import com.example.appdevelopment.model.User;
import com.example.appdevelopment.utils.AppPreferences;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private RadioGroup rgLoginRole;
    private RadioButton rbStudent, rbAdmin;
    private CheckBox cbRememberMe;
    private Button btnLogin;
    private TextView tvForgot, tvRegister;
    private DatabaseHelper dbHelper;
    private AppPreferences appPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        dbHelper = DatabaseHelper.getInstance(this);
        appPreferences = AppPreferences.getInstance(this);

        // Auto-login session check via SharedPreferences
        if (appPreferences.isLoggedIn()) {
            Intent intent = new Intent(LoginActivity.this, LandingActivity.class);
            intent.putExtra("email", appPreferences.getUserEmail());
            intent.putExtra("role", appPreferences.getUserRole());
            intent.putExtra("name", appPreferences.getUserName());
            startActivity(intent);
            finish();
            return;
        }

        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        rgLoginRole = findViewById(R.id.rgLoginRole);
        rbStudent = findViewById(R.id.rbStudent);
        rbAdmin = findViewById(R.id.rbAdmin);
        cbRememberMe = findViewById(R.id.cbRememberMe);
        btnLogin = findViewById(R.id.btnLogin);
        tvForgot = findViewById(R.id.tvForgot);
        tvRegister = findViewById(R.id.tvRegister);

        btnLogin.setOnClickListener(v -> performLogin());

        tvRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        tvForgot.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, ForgotPasswordActivity.class);
            startActivity(intent);
        });
    }

    private void performLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String selectedRole = rbAdmin.isChecked() ? "Admin" : "Student";

        if (email.isEmpty()) {
            etEmail.setError("Email is required");
            etEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError(getString(R.string.error_email));
            etEmail.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            etPassword.setError("Password is required");
            etPassword.requestFocus();
            return;
        }

        if (password.length() < 6) {
            etPassword.setError(getString(R.string.error_password));
            etPassword.requestFocus();
            return;
        }

        // Check local SQLite first
        if (dbHelper.checkUserExists(email)) {
            authenticateAndProceed(email, password, selectedRole);
        } else {
            Toast.makeText(this, "Verifying cloud registration...", Toast.LENGTH_SHORT).show();
            // Query Cloud Network Engine for accounts registered on other devices!
            CloudNetworkSyncEngine.getInstance().syncUserFromCloud(this, email, new CloudNetworkSyncEngine.SyncCallback<User>() {
                @Override
                public void onSuccess(User cloudUser) {
                    if (cloudUser != null) {
                        // Account found on Cloud Server! Sync to local DB & authenticate
                        authenticateAndProceed(email, password, selectedRole);
                    } else {
                        // User NOT found anywhere (local or cloud)
                        showUnregisteredDialog(email);
                    }
                }

                @Override
                public void onError(String errorMessage) {
                    showUnregisteredDialog(email);
                }
            });
        }
    }

    private void authenticateAndProceed(String email, String password, String selectedRole) {
        User authenticatedUser = dbHelper.authenticateUser(email, password, selectedRole);

        if (authenticatedUser == null) {
            etPassword.setError(getString(R.string.error_invalid_credentials));
            etPassword.requestFocus();

            new AlertDialog.Builder(this)
                    .setTitle("Login Failed")
                    .setMessage("Invalid password or role selected for '" + email + "'. Please check your password and role.")
                    .setPositiveButton("OK", null)
                    .show();
            return;
        }

        // Save session state to SharedPreferences
        appPreferences.saveUserSession(
                authenticatedUser.getEmail(),
                authenticatedUser.getRole(),
                authenticatedUser.getName(),
                cbRememberMe.isChecked()
        );

        Toast.makeText(this, "Welcome " + authenticatedUser.getName() + " (" + selectedRole + ")",
                Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(LoginActivity.this, LandingActivity.class);
        intent.putExtra("email", authenticatedUser.getEmail());
        intent.putExtra("role", authenticatedUser.getRole());
        intent.putExtra("name", authenticatedUser.getName());
        startActivity(intent);
        finish();
    }

    private void showUnregisteredDialog(String email) {
        etEmail.setError(getString(R.string.error_not_registered));
        etEmail.requestFocus();

        new AlertDialog.Builder(this)
                .setTitle("Account Not Found")
                .setMessage("The email '" + email + "' is not registered in local or cloud database. Registration is mandatory before logging in.")
                .setPositiveButton("Register Now", (dialog, which) -> {
                    Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                    startActivity(intent);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
