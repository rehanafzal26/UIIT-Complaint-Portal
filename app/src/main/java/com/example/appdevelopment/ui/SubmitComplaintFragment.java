package com.example.appdevelopment.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.appdevelopment.LandingActivity;
import com.example.appdevelopment.R;
import com.example.appdevelopment.db.CloudNetworkSyncEngine;
import com.example.appdevelopment.db.DatabaseHelper;
import com.example.appdevelopment.model.Complaint;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class SubmitComplaintFragment extends Fragment {

    private static final String ARG_EMAIL = "user_email";
    private static final String ARG_ROLE = "user_role";

    private String userEmail;
    private String userRole;

    private EditText etTitle, etDescription;
    private Spinner spCategory, spPriority;
    private DatabaseHelper dbHelper;

    public static SubmitComplaintFragment newInstance(String email, String role) {
        SubmitComplaintFragment fragment = new SubmitComplaintFragment();
        Bundle args = new Bundle();
        args.putString(ARG_EMAIL, email);
        args.putString(ARG_ROLE, role);
        fragment.setArguments(args);
        return fragment;
    }

    public static SubmitComplaintFragment newInstance(String email) {
        return newInstance(email, "Student");
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            userEmail = getArguments().getString(ARG_EMAIL);
            userRole = getArguments().getString(ARG_ROLE);
        }
        if (userEmail == null || userEmail.isEmpty()) {
            userEmail = "student@uiit.edu.pk";
        }
        if (userRole == null || userRole.isEmpty()) {
            userRole = "Student";
        }
        dbHelper = DatabaseHelper.getInstance(requireContext());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_submit_complaint, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        etTitle = view.findViewById(R.id.etTitle);
        etDescription = view.findViewById(R.id.etDescription);
        spCategory = view.findViewById(R.id.spCategory);
        spPriority = view.findViewById(R.id.spPriority);

        // Default ArrayAdapter for Category Spinner
        ArrayAdapter<CharSequence> catAdapter = ArrayAdapter.createFromResource(
                requireContext(),
                R.array.category_options,
                android.R.layout.simple_spinner_item
        );
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(catAdapter);

        // Default ArrayAdapter for Priority Spinner
        ArrayAdapter<CharSequence> prioAdapter = ArrayAdapter.createFromResource(
                requireContext(),
                R.array.priority_options,
                android.R.layout.simple_spinner_item
        );
        prioAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spPriority.setAdapter(prioAdapter);

        view.findViewById(R.id.btnSubmit).setOnClickListener(v -> submitComplaint());
    }

    private void submitComplaint() {
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        if (title.isEmpty()) {
            etTitle.setError("Title is required");
            etTitle.requestFocus();
            return;
        }

        if (spCategory.getSelectedItemPosition() == 0) {
            Toast.makeText(requireContext(), "Please select a category", Toast.LENGTH_SHORT).show();
            return;
        }

        String category = spCategory.getSelectedItem().toString();
        String priority = spPriority.getSelectedItem().toString();

        if (description.isEmpty()) {
            etDescription.setError("Description is required");
            etDescription.requestFocus();
            return;
        }

        String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        Complaint complaint = new Complaint(
                title,
                category,
                description,
                "Pending",
                priority,
                currentDate,
                userEmail
        );

        long result = dbHelper.insertComplaint(complaint);
        if (result != -1) {
            // Push complaint to Cloud Network Sync Engine (Multi-Device Sync)
            CloudNetworkSyncEngine.getInstance().submitComplaintToCloud(requireContext(), complaint, null);

            Toast.makeText(requireContext(), "Complaint submitted successfully!", Toast.LENGTH_SHORT).show();
            etTitle.setText("");
            etDescription.setText("");
            spCategory.setSelection(0);
            spPriority.setSelection(0);

            if (getActivity() instanceof LandingActivity) {
                ((LandingActivity) getActivity()).navigateToTab(R.id.nav_complaints);
            }
        } else {
            Toast.makeText(requireContext(), "Failed to submit complaint", Toast.LENGTH_SHORT).show();
        }
    }
}
