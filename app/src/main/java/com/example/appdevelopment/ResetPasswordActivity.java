package com.example.appdevelopment;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ResetPasswordActivity extends AppCompatActivity {

    TextView tvEmailInfo;
    EditText etNewPassword, etConfirm;
    Button btnReset;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        tvEmailInfo = findViewById(R.id.tvEmailInfo);
        etNewPassword = findViewById(R.id.etNewPassword);
        etConfirm = findViewById(R.id.etConfirm);
        btnReset = findViewById(R.id.btnReset);

        // receive the email sent from the previous screen
        String email = getIntent().getStringExtra("email");
        tvEmailInfo.setText(email);

        btnReset.setOnClickListener(v -> {
            String newPass = etNewPassword.getText().toString().trim();
            String confirm = etConfirm.getText().toString().trim();

            if (newPass.length() < 6) {
                etNewPassword.setError(getString(R.string.error_password));
                return;
            }
            if (!newPass.equals(confirm)) {
                etConfirm.setError(getString(R.string.error_confirm));
                return;
            }

            Toast.makeText(this, R.string.reset_success, Toast.LENGTH_SHORT).show();

            // go back to Login and clear the screens in between
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }
}