package com.example.appdevelopment;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.appdevelopment.model.Complaint;
import com.example.appdevelopment.ui.ComplaintsFragment;
import com.example.appdevelopment.ui.HomeFragment;
import com.example.appdevelopment.ui.ProfileFragment;
import com.example.appdevelopment.ui.SubmitComplaintFragment;
import com.example.appdevelopment.ui.UsersFragment;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class LandingActivity extends AppCompatActivity {

    private String userEmail;
    private String userRole;
    private String userName;
    private BottomNavigationView bottomNav;
    private MaterialToolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_landing);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

        userEmail = getIntent().getStringExtra("email");
        userRole = getIntent().getStringExtra("role");
        userName = getIntent().getStringExtra("name");

        if (userEmail == null || userEmail.isEmpty()) {
            userEmail = "student@uiit.edu.pk";
        }
        if (userRole == null || userRole.isEmpty()) {
            userRole = "Student";
        }

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.getMenu().clear();

        boolean isAdmin = "Admin".equalsIgnoreCase(userRole);
        if (isAdmin) {
            bottomNav.inflateMenu(R.menu.bottom_nav_admin_menu);
        } else {
            bottomNav.inflateMenu(R.menu.bottom_nav_menu);
        }

        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                loadFragment(HomeFragment.newInstance(userEmail, userRole, userName),
                        isAdmin ? "Admin Dashboard" : getString(R.string.landing_title));
                return true;
            } else if (itemId == R.id.nav_complaints) {
                loadFragment(ComplaintsFragment.newInstance(userEmail, userRole),
                        isAdmin ? "All Complaints (Admin)" : getString(R.string.nav_complaints));
                return true;
            } else if (itemId == R.id.nav_users) {
                loadFragment(UsersFragment.newInstance(), "Registered Users");
                return true;
            } else if (itemId == R.id.nav_submit) {
                loadFragment(SubmitComplaintFragment.newInstance(userEmail, userRole), getString(R.string.title_submit_complaint));
                return true;
            } else if (itemId == R.id.nav_profile) {
                loadFragment(ProfileFragment.newInstance(userEmail, userRole, userName), getString(R.string.profile_title));
                return true;
            }
            return false;
        });

        // Default tab: Home
        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_home);
        }
    }

    private void loadFragment(@NonNull Fragment fragment, String title) {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(title);
        }
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    public void navigateToTab(int navId) {
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(navId);
        }
    }

    public void openEditComplaint(Complaint complaint) {
        Intent intent = new Intent(this, EditComplaintActivity.class);
        intent.putExtra("complaint", complaint);
        startActivity(intent);
    }
}
