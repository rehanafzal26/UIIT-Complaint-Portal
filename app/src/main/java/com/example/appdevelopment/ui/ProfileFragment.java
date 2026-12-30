package com.example.appdevelopment.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.example.appdevelopment.LoginActivity;
import com.example.appdevelopment.PortalWebViewActivity;
import com.example.appdevelopment.R;
import com.example.appdevelopment.UsersActivity;
import com.example.appdevelopment.db.DatabaseHelper;
import com.example.appdevelopment.model.Complaint;
import com.example.appdevelopment.utils.AppPreferences;
import com.example.appdevelopment.utils.FileManager;

import java.util.List;

public class ProfileFragment extends Fragment {

    private static final String ARG_EMAIL = "user_email";
    private static final String ARG_ROLE = "user_role";
    private static final String ARG_NAME = "user_name";

    private String userEmail;
    private String userRole;
    private String userName;

    private TextView tvProfileName, tvProfileEmail, tvProfileRole, tvDbStats;
    private Button btnViewUsers, btnOpenMiniBrowser;
    private DatabaseHelper dbHelper;

    public static ProfileFragment newInstance(String email, String role, String name) {
        ProfileFragment fragment = new ProfileFragment();
        Bundle args = new Bundle();
        args.putString(ARG_EMAIL, email);
        args.putString(ARG_ROLE, role);
        args.putString(ARG_NAME, name);
        fragment.setArguments(args);
        return fragment;
    }

    public static ProfileFragment newInstance(String email) {
        return newInstance(email, "Student", "");
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            userEmail = getArguments().getString(ARG_EMAIL);
            userRole = getArguments().getString(ARG_ROLE);
            userName = getArguments().getString(ARG_NAME);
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
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvProfileName = view.findViewById(R.id.tvProfileName);
        tvProfileEmail = view.findViewById(R.id.tvProfileEmail);
        tvProfileRole = view.findViewById(R.id.tvProfileRole);
        tvDbStats = view.findViewById(R.id.tvDbStats);
        btnViewUsers = view.findViewById(R.id.btnViewUsers);
        btnOpenMiniBrowser = view.findViewById(R.id.btnOpenMiniBrowser);

        String name = userName;
        if (name == null || name.isEmpty()) {
            name = userEmail.contains("@") ? userEmail.substring(0, userEmail.indexOf('@')) : userEmail;
            if (!name.isEmpty()) {
                name = Character.toUpperCase(name.charAt(0)) + name.substring(1);
            }
        }

        tvProfileName.setText(name);
        tvProfileEmail.setText(userEmail);

        if ("Admin".equalsIgnoreCase(userRole)) {
            tvProfileRole.setText(R.string.role_badge_admin);
            btnViewUsers.setVisibility(View.VISIBLE);
            btnViewUsers.setOnClickListener(v -> {
                Intent intent = new Intent(requireContext(), UsersActivity.class);
                startActivity(intent);
            });
        } else {
            tvProfileRole.setText(R.string.role_badge_student);
            btnViewUsers.setVisibility(View.GONE);
        }

        btnOpenMiniBrowser.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), PortalWebViewActivity.class);
            startActivity(intent);
        });

        updateStats();

        view.findViewById(R.id.btnExportJson).setOnClickListener(v -> {
            List<Complaint> list = dbHelper.getComplaintsFiltered(userEmail, userRole, "All", null);
            boolean success = FileManager.exportComplaintsToJson(requireContext(), list);
            if (success) {
                String path = FileManager.getExportFilePath(requireContext());
                Toast.makeText(requireContext(), "Exported to " + path, Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(requireContext(), R.string.export_failed, Toast.LENGTH_SHORT).show();
            }
        });

        view.findViewById(R.id.btnImportJson).setOnClickListener(v -> {
            List<Complaint> imported = FileManager.importComplaintsFromJson(requireContext());
            if (imported.isEmpty()) {
                Toast.makeText(requireContext(), "No export file found to import", Toast.LENGTH_SHORT).show();
            } else {
                int count = 0;
                for (Complaint c : imported) {
                    if (!"Admin".equalsIgnoreCase(userRole)) {
                        c.setUserEmail(userEmail);
                    }
                    long res = dbHelper.insertComplaint(c);
                    if (res != -1) count++;
                }
                updateStats();
                Toast.makeText(requireContext(), "Imported " + count + " complaints", Toast.LENGTH_SHORT).show();
            }
        });

        view.findViewById(R.id.btnClearDb).setOnClickListener(v -> {
            new AlertDialog.Builder(requireContext())
                    .setTitle(R.string.clear_db)
                    .setMessage(R.string.clear_db_confirm)
                    .setPositiveButton("Clear", (dialog, which) -> {
                        dbHelper.clearAllComplaints(userEmail, userRole);
                        updateStats();
                        Toast.makeText(requireContext(), "Cleared complaints database", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        view.findViewById(R.id.btnLogout).setOnClickListener(v -> {
            AppPreferences.getInstance(requireContext()).clearSession();
            Toast.makeText(requireContext(), R.string.logout_done, Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(requireContext(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    private void updateStats() {
        int count = dbHelper.getTotalCount(userEmail, userRole);
        if ("Admin".equalsIgnoreCase(userRole)) {
            tvDbStats.setText("SQLite Database: " + count + " institution complaint(s)");
        } else {
            tvDbStats.setText("SQLite Database: " + count + " personal complaint(s)");
        }
    }
}
