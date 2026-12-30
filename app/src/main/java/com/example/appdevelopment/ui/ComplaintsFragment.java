package com.example.appdevelopment.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appdevelopment.ComplaintDetailActivity;
import com.example.appdevelopment.LandingActivity;
import com.example.appdevelopment.R;
import com.example.appdevelopment.adapter.ComplaintAdapter;
import com.example.appdevelopment.db.CloudNetworkSyncEngine;
import com.example.appdevelopment.db.DatabaseHelper;
import com.example.appdevelopment.model.Complaint;
import com.example.appdevelopment.utils.FileManager;

import java.util.List;

public class ComplaintsFragment extends Fragment implements ComplaintAdapter.OnComplaintClickListener,
        ComplaintAdapter.OnComplaintMenuClickListener {

    private static final String ARG_EMAIL = "user_email";
    private static final String ARG_ROLE = "user_role";

    private String userEmail;
    private String userRole;

    private Spinner spFilterStatus;
    private RecyclerView rvComplaints;
    private LinearLayout llEmptyState;
    private ComplaintAdapter adapter;
    private DatabaseHelper dbHelper;

    private String currentStatusFilter = "All";
    private String currentSearchQuery = "";

    public static ComplaintsFragment newInstance(String email, String role) {
        ComplaintsFragment fragment = new ComplaintsFragment();
        Bundle args = new Bundle();
        args.putString(ARG_EMAIL, email);
        args.putString(ARG_ROLE, role);
        fragment.setArguments(args);
        return fragment;
    }

    public static ComplaintsFragment newInstance(String email) {
        return newInstance(email, "Student");
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true);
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
        return inflater.inflate(R.layout.fragment_complaints, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        spFilterStatus = view.findViewById(R.id.spFilterStatus);
        rvComplaints = view.findViewById(R.id.rvComplaints);
        llEmptyState = view.findViewById(R.id.llEmptyState);

        rvComplaints.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ComplaintAdapter(requireContext(), null, this, this);
        rvComplaints.setAdapter(adapter);

        // Default ArrayAdapter for Spinner
        ArrayAdapter<CharSequence> filterAdapter = ArrayAdapter.createFromResource(
                requireContext(),
                R.array.filter_status_options,
                android.R.layout.simple_spinner_item
        );
        filterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spFilterStatus.setAdapter(filterAdapter);

        spFilterStatus.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selected = parent.getItemAtPosition(position).toString();
                if (position == 0) {
                    currentStatusFilter = "All";
                } else {
                    currentStatusFilter = selected;
                }
                loadComplaints();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        // Sync complaints from Cloud Network when fragment opens
        syncComplaintsFromCloud();
    }

    @Override
    public void onResume() {
        super.onResume();
        syncComplaintsFromCloud();
    }

    private void syncComplaintsFromCloud() {
        CloudNetworkSyncEngine.getInstance().syncComplaintsFromCloud(requireContext(), new CloudNetworkSyncEngine.SyncCallback<List<Complaint>>() {
            @Override
            public void onSuccess(List<Complaint> result) {
                loadComplaints();
            }

            @Override
            public void onError(String errorMessage) {
                loadComplaints();
            }
        });
    }

    public void loadComplaints() {
        List<Complaint> list = dbHelper.getComplaintsFiltered(userEmail, userRole, currentStatusFilter, currentSearchQuery);
        if (list.isEmpty()) {
            llEmptyState.setVisibility(View.VISIBLE);
            rvComplaints.setVisibility(View.GONE);
        } else {
            llEmptyState.setVisibility(View.GONE);
            rvComplaints.setVisibility(View.VISIBLE);
            adapter.updateList(list);
        }
    }

    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
        inflater.inflate(R.menu.menu_complaints_toolbar, menu);
        MenuItem searchItem = menu.findItem(R.id.action_search);
        if (searchItem != null) {
            SearchView searchView = (SearchView) searchItem.getActionView();
            if (searchView != null) {
                searchView.setQueryHint("Search title, category, student...");
                searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                    @Override
                    public boolean onQueryTextSubmit(String query) {
                        currentSearchQuery = query;
                        loadComplaints();
                        return true;
                    }

                    @Override
                    public boolean onQueryTextChange(String newText) {
                        currentSearchQuery = newText;
                        loadComplaints();
                        return true;
                    }
                });
            }
        }
        super.onCreateOptionsMenu(menu, inflater);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_export) {
            List<Complaint> list = dbHelper.getComplaintsFiltered(userEmail, userRole, "All", null);
            boolean success = FileManager.exportComplaintsToJson(requireContext(), list);
            if (success) {
                Toast.makeText(requireContext(), R.string.export_success, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(requireContext(), R.string.export_failed, Toast.LENGTH_SHORT).show();
            }
            return true;
        } else if (id == R.id.action_refresh) {
            currentSearchQuery = "";
            currentStatusFilter = "All";
            spFilterStatus.setSelection(0);
            syncComplaintsFromCloud();
            Toast.makeText(requireContext(), R.string.action_refresh, Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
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
        loadComplaints();
        Toast.makeText(requireContext(), "Complaint deleted", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onChangeStatus(Complaint complaint, String newStatus) {
        dbHelper.updateComplaintStatus(complaint.getId(), newStatus);
        loadComplaints();
        Toast.makeText(requireContext(), "Status updated to " + newStatus, Toast.LENGTH_SHORT).show();
    }
}
