package com.example.appdevelopment.ui;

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
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appdevelopment.R;
import com.example.appdevelopment.adapter.UserAdapter;
import com.example.appdevelopment.db.CloudNetworkSyncEngine;
import com.example.appdevelopment.db.DatabaseHelper;
import com.example.appdevelopment.model.User;

import java.util.ArrayList;
import java.util.List;

public class UsersFragment extends Fragment implements UserAdapter.OnUserClickListener {

    private DatabaseHelper dbHelper;
    private Spinner spUserRoleFilter;
    private TextView tvTotalUsersCount;
    private RecyclerView rvUsers;
    private LinearLayout llEmptyUsers;
    private UserAdapter userAdapter;

    private String currentSearchQuery = "";
    private String currentRoleFilter = "All Roles";

    public static UsersFragment newInstance() {
        return new UsersFragment();
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true);
        dbHelper = DatabaseHelper.getInstance(requireContext());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_users, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        spUserRoleFilter = view.findViewById(R.id.spUserRoleFilter);
        tvTotalUsersCount = view.findViewById(R.id.tvTotalUsersCount);
        rvUsers = view.findViewById(R.id.rvUsers);
        llEmptyUsers = view.findViewById(R.id.llEmptyUsers);

        rvUsers.setLayoutManager(new LinearLayoutManager(requireContext()));
        userAdapter = new UserAdapter(requireContext(), new ArrayList<>(), this);
        rvUsers.setAdapter(userAdapter);

        // Spinner Role Filter default Adapter
        ArrayAdapter<String> roleAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                new String[]{"All Roles", "Student", "Admin"}
        );
        roleAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spUserRoleFilter.setAdapter(roleAdapter);

        spUserRoleFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentRoleFilter = parent.getItemAtPosition(position).toString();
                loadUsersList();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        syncUsersFromCloud();
    }

    @Override
    public void onResume() {
        super.onResume();
        syncUsersFromCloud();
    }

    private void syncUsersFromCloud() {
        if (!isAdded()) return;
        CloudNetworkSyncEngine.getInstance().syncAllUsersFromCloud(requireContext(), new CloudNetworkSyncEngine.SyncCallback<List<User>>() {
            @Override
            public void onSuccess(List<User> result) {
                loadUsersList();
            }

            @Override
            public void onError(String errorMessage) {
                loadUsersList();
            }
        });
    }

    private void loadUsersList() {
        if (!isAdded()) return;
        List<User> list = dbHelper.getAllUsers(currentSearchQuery, currentRoleFilter);
        int total = list.size();
        tvTotalUsersCount.setText("Total Registered Users: " + total);

        if (list.isEmpty()) {
            llEmptyUsers.setVisibility(View.VISIBLE);
            rvUsers.setVisibility(View.GONE);
        } else {
            llEmptyUsers.setVisibility(View.GONE);
            rvUsers.setVisibility(View.VISIBLE);
            userAdapter.updateList(list);
        }
    }

    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
        inflater.inflate(R.menu.menu_complaints_toolbar, menu);
        MenuItem searchItem = menu.findItem(R.id.action_search);
        if (searchItem != null) {
            SearchView searchView = (SearchView) searchItem.getActionView();
            if (searchView != null) {
                searchView.setQueryHint("Search name, email, role...");
                searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                    @Override
                    public boolean onQueryTextSubmit(String query) {
                        currentSearchQuery = query;
                        loadUsersList();
                        return true;
                    }

                    @Override
                    public boolean onQueryTextChange(String newText) {
                        currentSearchQuery = newText;
                        loadUsersList();
                        return true;
                    }
                });
            }
        }
        super.onCreateOptionsMenu(menu, inflater);
    }

    @Override
    public void onUserClick(User user) {
        new AlertDialog.Builder(requireContext())
                .setTitle(user.getName())
                .setMessage("Email: " + user.getEmail() + "\n" +
                        "Role: " + user.getRole() + "\n" +
                        "Gender: " + user.getGender() + "\n" +
                        "Database ID: #" + user.getId())
                .setPositiveButton("OK", null)
                .show();
    }

    @Override
    public void onUserLongClick(User user) {
        if ("admin@uiit.edu.pk".equalsIgnoreCase(user.getEmail())) {
            Toast.makeText(requireContext(), "Default Admin account cannot be deleted", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(requireContext())
                .setTitle("Delete User")
                .setMessage("Are you sure you want to delete user " + user.getName() + " (" + user.getEmail() + ")?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.deleteUser(user.getId());
                    loadUsersList();
                    Toast.makeText(requireContext(), "User deleted from database", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
