package com.example.appdevelopment.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appdevelopment.ComplaintDetailActivity;
import com.example.appdevelopment.LandingActivity;
import com.example.appdevelopment.R;
import com.example.appdevelopment.UsersActivity;
import com.example.appdevelopment.adapter.ComplaintAdapter;
import com.example.appdevelopment.db.CloudNetworkSyncEngine;
import com.example.appdevelopment.db.DatabaseHelper;
import com.example.appdevelopment.model.Complaint;
import com.example.appdevelopment.model.User;

import java.util.List;

public class HomeFragment extends Fragment implements ComplaintAdapter.OnComplaintClickListener,
        ComplaintAdapter.OnComplaintMenuClickListener {

    private static final String ARG_EMAIL = "user_email";
    private static final String ARG_ROLE = "user_role";
    private static final String ARG_NAME = "user_name";

    private String userEmail;
    private String userRole;
    private String userName;

    private TextView tvWelcomeName, tvStatTotal, tvStatPending, tvStatResolved, tvEmptyRecent, tvUsersOverviewSub;
    private View cardManageUsers, cardQuickSubmit;
    private RecyclerView rvRecentComplaints;
    private ComplaintAdapter adapter;
    private DatabaseHelper dbHelper;

    public static HomeFragment newInstance(String email, String role, String name) {
        HomeFragment fragment = new HomeFragment();
        Bundle args = new Bundle();
        args.putString(ARG_EMAIL, email);
        args.putString(ARG_ROLE, role);
        args.putString(ARG_NAME, name);
        fragment.setArguments(args);
        return fragment;
    }

    public static HomeFragment newInstance(String email) {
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
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvWelcomeName = view.findViewById(R.id.tvWelcomeName);
        tvStatTotal = view.findViewById(R.id.tvStatTotal);
        tvStatPending = view.findViewById(R.id.tvStatPending);
        tvStatResolved = view.findViewById(R.id.tvStatResolved);
        tvEmptyRecent = view.findViewById(R.id.tvEmptyRecent);
        cardManageUsers = view.findViewById(R.id.cardManageUsers);
        cardQuickSubmit = view.findViewById(R.id.cardQuickSubmit);
        tvUsersOverviewSub = view.findViewById(R.id.tvUsersOverviewSub);
        rvRecentComplaints = view.findViewById(R.id.rvRecentComplaints);

        String displayName = userName;
        if (displayName == null || displayName.isEmpty()) {
            displayName = userEmail.contains("@") ? userEmail.substring(0, userEmail.indexOf('@')) : userEmail;
            if (!displayName.isEmpty()) {
                displayName = Character.toUpperCase(displayName.charAt(0)) + displayName.substring(1);
            }
        }

        if ("Admin".equalsIgnoreCase(userRole)) {
            tvWelcomeName.setText("Admin Portal Overview");
            cardManageUsers.setVisibility(View.VISIBLE);
            cardQuickSubmit.setVisibility(View.GONE); // Admin does NOT have submit complaint option
            cardManageUsers.setOnClickListener(v -> {
                Intent intent = new Intent(requireContext(), UsersActivity.class);
                startActivity(intent);
            });
        } else {
            tvWelcomeName.setText(getString(R.string.landing_hello, displayName));
            cardManageUsers.setVisibility(View.GONE);
            cardQuickSubmit.setVisibility(View.VISIBLE);
        }

        rvRecentComplaints.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ComplaintAdapter(requireContext(), null, this, this);
        rvRecentComplaints.setAdapter(adapter);

        cardQuickSubmit.setOnClickListener(v -> {
            if (getActivity() instanceof LandingActivity) {
                ((LandingActivity) getActivity()).navigateToTab(R.id.nav_submit);
            }
        });

        view.findViewById(R.id.cardQuickList).setOnClickListener(v -> {
            if (getActivity() instanceof LandingActivity) {
                ((LandingActivity) getActivity()).navigateToTab(R.id.nav_complaints);
            }
        });

        view.findViewById(R.id.btnViewAll).setOnClickListener(v -> {
            if (getActivity() instanceof LandingActivity) {
                ((LandingActivity) getActivity()).navigateToTab(R.id.nav_complaints);
            }
        });

        syncCloudData();
    }

    @Override
    public void onResume() {
        super.onResume();
        syncCloudData();
    }

    private void syncCloudData() {
        CloudNetworkSyncEngine.getInstance().syncComplaintsFromCloud(requireContext(), new CloudNetworkSyncEngine.SyncCallback<List<Complaint>>() {
            @Override
            public void onSuccess(List<Complaint> result) {
                loadDashboardData();
            }

            @Override
            public void onError(String errorMessage) {
                loadDashboardData();
            }
        });

        if ("Admin".equalsIgnoreCase(userRole)) {
            CloudNetworkSyncEngine.getInstance().syncAllUsersFromCloud(requireContext(), new CloudNetworkSyncEngine.SyncCallback<List<User>>() {
                @Override
                public void onSuccess(List<User> result) {
                    loadDashboardData();
                }

                @Override
                public void onError(String errorMessage) {
                    loadDashboardData();
                }
            });
        }
    }

    private void loadDashboardData() {
        if (!isAdded()) return;

        int total = dbHelper.getTotalCount(userEmail, userRole);
        int pending = dbHelper.getPendingCount(userEmail, userRole);
        int resolved = dbHelper.getResolvedCount(userEmail, userRole);

        tvStatTotal.setText(String.valueOf(total));
        tvStatPending.setText(String.valueOf(pending));
        tvStatResolved.setText(String.valueOf(resolved));

        if ("Admin".equalsIgnoreCase(userRole)) {
            int usersCount = dbHelper.getUsersCount();
            tvUsersOverviewSub.setText("Manage " + usersCount + " registered user(s) in system");
        }

        List<Complaint> list = dbHelper.getComplaintsFiltered(userEmail, userRole, "All", null);
        if (list.size() > 3) {
            list = list.subList(0, 3);
        }

        if (list.isEmpty()) {
            tvEmptyRecent.setVisibility(View.VISIBLE);
            rvRecentComplaints.setVisibility(View.GONE);
        } else {
            tvEmptyRecent.setVisibility(View.GONE);
            rvRecentComplaints.setVisibility(View.VISIBLE);
            adapter.updateList(list);
        }
    }

    @Override
    public void onComplaintClick(Complaint complaint) {
        Intent intent = new Intent(requireContext(), ComplaintDetailActivity.class);
        intent.putExtra("complaint", complaint);
        startActivity(intent);
    }

    @Override
    public void onEditComplaint(Complaint complaint) {
        if (getActivity() instanceof LandingActivity) {
            ((LandingActivity) getActivity()).openEditComplaint(complaint);
        }
    }

    @Override
    public void onDeleteComplaint(Complaint complaint) {
        dbHelper.deleteComplaint(complaint.getId());
        loadDashboardData();
    }

    @Override
    public void onChangeStatus(Complaint complaint, String newStatus) {
        dbHelper.updateComplaintStatus(complaint.getId(), newStatus);
        loadDashboardData();
    }
}
