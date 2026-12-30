package com.example.appdevelopment;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.appdevelopment.db.DatabaseHelper;
import com.example.appdevelopment.model.Complaint;
import com.google.android.material.appbar.MaterialToolbar;

public class EditComplaintActivity extends AppCompatActivity {

    private Complaint complaint;
    private DatabaseHelper dbHelper;

    private EditText etEditTitle, etEditDescription;
    private Spinner spEditCategory, spEditPriority, spEditStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_complaint);

        dbHelper = DatabaseHelper.getInstance(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbarEdit);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.title_edit_complaint);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        etEditTitle = findViewById(R.id.etEditTitle);
        etEditDescription = findViewById(R.id.etEditDescription);
        spEditCategory = findViewById(R.id.spEditCategory);
        spEditPriority = findViewById(R.id.spEditPriority);
        spEditStatus = findViewById(R.id.spEditStatus);

        // Spinners default Adapters
        ArrayAdapter<CharSequence> catAdapter = ArrayAdapter.createFromResource(
                this, R.array.category_options, android.R.layout.simple_spinner_item);
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spEditCategory.setAdapter(catAdapter);

        ArrayAdapter<CharSequence> prioAdapter = ArrayAdapter.createFromResource(
                this, R.array.priority_options, android.R.layout.simple_spinner_item);
        prioAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spEditPriority.setAdapter(prioAdapter);

        ArrayAdapter<CharSequence> statusAdapter = ArrayAdapter.createFromResource(
                this, R.array.filter_status_options, android.R.layout.simple_spinner_item);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spEditStatus.setAdapter(statusAdapter);

        complaint = (Complaint) getIntent().getSerializableExtra("complaint");
        if (complaint == null) {
            finish();
            return;
        }

        populateFields();

        findViewById(R.id.btnSaveEdit).setOnClickListener(v -> saveChanges());
    }

    private void populateFields() {
        etEditTitle.setText(complaint.getTitle());
        etEditDescription.setText(complaint.getDescription());

        selectSpinnerValue(spEditCategory, complaint.getCategory());
        selectSpinnerValue(spEditPriority, complaint.getPriority());
        selectSpinnerValue(spEditStatus, complaint.getStatus());
    }

    private void selectSpinnerValue(Spinner spinner, String value) {
        if (value == null) return;
        for (int i = 0; i < spinner.getCount(); i++) {
            if (spinner.getItemAtPosition(i).toString().equalsIgnoreCase(value)) {
                spinner.setSelection(i);
                break;
            }
        }
    }

    private void saveChanges() {
        String title = etEditTitle.getText().toString().trim();
        String description = etEditDescription.getText().toString().trim();

        if (title.isEmpty()) {
            etEditTitle.setError("Title is required");
            etEditTitle.requestFocus();
            return;
        }

        if (spEditCategory.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please select a category", Toast.LENGTH_SHORT).show();
            return;
        }

        if (description.isEmpty()) {
            etEditDescription.setError("Description is required");
            etEditDescription.requestFocus();
            return;
        }

        complaint.setTitle(title);
        complaint.setCategory(spEditCategory.getSelectedItem().toString());
        complaint.setPriority(spEditPriority.getSelectedItem().toString());
        String statusSelected = spEditStatus.getSelectedItem().toString();
        if (statusSelected.equalsIgnoreCase("All Statuses")) {
            statusSelected = "Pending";
        }
        complaint.setStatus(statusSelected);
        complaint.setDescription(description);

        int rows = dbHelper.updateComplaint(complaint);
        if (rows > 0) {
            Toast.makeText(this, "Complaint updated successfully", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to update complaint", Toast.LENGTH_SHORT).show();
        }
    }
}
