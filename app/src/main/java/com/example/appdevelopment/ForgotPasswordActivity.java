package com.example.appdevelopment;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.appdevelopment.db.DatabaseHelper;

public class ForgotPasswordActivity extends AppCompatActivity {

    private EditText etEmail;
    private Button btnContinue;
    private TextView tvBack;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        dbHelper = DatabaseHelper.getInstance(this);

        etEmail = findViewById(R.id.etEmail);
        btnContinue = findViewById(R.id.btnContinue);
        tvBack = findViewById(R.id.tvBack);

        btnContinue.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.setError(getString(R.string.error_email));
                return;
            }

            if (!dbHelper.checkUserExists(email)) {
                etEmail.setError(getString(R.string.error_not_registered));
                new AlertDialog.Builder(this)
                        .setTitle("Email Not Found")
                        .setMessage("No account found with email '" + email + "'. Please register first.")
                        .setPositiveButton("OK", null)
                        .show();
                return;
            }

            Intent intent = new Intent(this, ResetPasswordActivity.class);
            intent.putExtra("email", email);
            startActivity(intent);
        });

        tvBack.setOnClickListener(v -> finish());
    }
}
