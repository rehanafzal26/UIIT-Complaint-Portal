package com.example.appdevelopment;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appdevelopment.adapter.UserAdapter;
import com.example.appdevelopment.db.CloudNetworkSyncEngine;
import com.example.appdevelopment.db.DatabaseHelper;
import com.example.appdevelopment.model.User;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;
import java.util.List;

public class UsersActivity extends AppCompatActivity implements UserAdapter.OnUserClickListener {

    private DatabaseHelper dbHelper;
    private Spinner spUserRoleFilter;
    private TextView tvTotalUsersCount;
    private RecyclerView rvUsers;
    private LinearLayout llEmptyUsers;
    private UserAdapter userAdapter;

    private String currentSearchQuery = "";
    private String currentRoleFilter = "All Roles";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_users);

        dbHelper = DatabaseHelper.getInstance(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbarUsers);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Registered Users");
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        spUserRoleFilter = findViewById(R.id.spUserRoleFilter);
        tvTotalUsersCount = findViewById(R.id.tvTotalUsersCount);
        rvUsers = findViewById(R.id.rvUsers);
        llEmptyUsers = findViewById(R.id.llEmptyUsers);

        rvUsers.setLayoutManager(new LinearLayoutManager(this));
        userAdapter = new UserAdapter(this, new ArrayList<>(), this);
        rvUsers.setAdapter(userAdapter);

        // Spinner Role Filter default Adapter
        ArrayAdapter<String> roleAdapter = new ArrayAdapter<>(
                this,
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

        // Sync all users registered across all devices from Cloud Network Engine
        syncUsersFromCloud();
    }

    private void syncUsersFromCloud() {
        CloudNetworkSyncEngine.getInstance().syncAllUsersFromCloud(this, new CloudNetworkSyncEngine.SyncCallback<List<User>>() {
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
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_complaints_toolbar, menu);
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
        return true;
    }

    @Override
    public void onUserClick(User user) {
        new AlertDialog.Builder(this)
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
            Toast.makeText(this, "Default Admin account cannot be deleted", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Delete User")
                .setMessage("Are you sure you want to delete user " + user.getName() + " (" + user.getEmail() + ")?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.deleteUser(user.getId());
                    loadUsersList();
                    Toast.makeText(this, "User deleted from database", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
