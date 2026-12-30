package com.example.appdevelopment;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.appdevelopment.db.DatabaseHelper;
import com.example.appdevelopment.model.Complaint;
import com.google.android.material.appbar.MaterialToolbar;

public class ComplaintDetailActivity extends AppCompatActivity {

    private Complaint complaint;
    private DatabaseHelper dbHelper;

    private TextView tvDetailTitle, tvDetailCategory, tvDetailDesc, tvDetailDate,
            tvDetailStatus, tvDetailPriority;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_complaint_detail);

        dbHelper = DatabaseHelper.getInstance(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbarDetail);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Complaint Details");
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        tvDetailTitle = findViewById(R.id.tvDetailTitle);
        tvDetailCategory = findViewById(R.id.tvDetailCategory);
        tvDetailDesc = findViewById(R.id.tvDetailDesc);
        tvDetailDate = findViewById(R.id.tvDetailDate);
        tvDetailStatus = findViewById(R.id.tvDetailStatus);
        tvDetailPriority = findViewById(R.id.tvDetailPriority);

        complaint = (Complaint) getIntent().getSerializableExtra("complaint");
        if (complaint == null) {
            finish();
            return;
        }

        displayComplaintDetails();

        findViewById(R.id.btnDetailToggleStatus).setOnClickListener(v -> showStatusDialog());

        findViewById(R.id.btnDetailEdit).setOnClickListener(v -> {
            Intent intent = new Intent(this, EditComplaintActivity.class);
            intent.putExtra("complaint", complaint);
            startActivity(intent);
        });

        findViewById(R.id.btnDetailDelete).setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Delete Complaint")
                    .setMessage("Are you sure you want to delete this complaint?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        dbHelper.deleteComplaint(complaint.getId());
                        Toast.makeText(this, "Complaint deleted", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (complaint != null) {
            Complaint updated = dbHelper.getComplaintById(complaint.getId());
            if (updated != null) {
                complaint = updated;
                displayComplaintDetails();
            }
        }
    }

    private void displayComplaintDetails() {
        tvDetailTitle.setText(complaint.getTitle());
        tvDetailCategory.setText(complaint.getCategory());
        tvDetailDesc.setText(complaint.getDescription());
        tvDetailDate.setText(complaint.getDate());
        tvDetailPriority.setText(complaint.getPriority() + " Priority");

        String status = complaint.getStatus();
        tvDetailStatus.setText(status);

        if ("Resolved".equalsIgnoreCase(status)) {
            tvDetailStatus.setBackgroundResource(R.drawable.bg_status_resolved);
            tvDetailStatus.setTextColor(Color.parseColor("#388E3C"));
        } else if ("In Progress".equalsIgnoreCase(status)) {
            tvDetailStatus.setBackgroundResource(R.drawable.bg_status_in_progress);
            tvDetailStatus.setTextColor(Color.parseColor("#1976D2"));
        } else {
            tvDetailStatus.setBackgroundResource(R.drawable.bg_status_pending);
            tvDetailStatus.setTextColor(Color.parseColor("#FB8C00"));
        }
    }

    private void showStatusDialog() {
        String[] statuses = new String[]{"Pending", "In Progress", "Resolved"};
        new AlertDialog.Builder(this)
                .setTitle("Select New Status")
                .setItems(statuses, (dialog, which) -> {
                    String newStatus = statuses[which];
                    dbHelper.updateComplaintStatus(complaint.getId(), newStatus);
                    complaint.setStatus(newStatus);
                    displayComplaintDetails();
                    Toast.makeText(this, "Status updated to " + newStatus, Toast.LENGTH_SHORT).show();
                })
                .show();
    }
}
