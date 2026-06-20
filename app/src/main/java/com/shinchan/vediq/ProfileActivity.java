package com.shinchan.vediq;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvName, tvEmail, tvTotalQuizzes, tvTotalScore;
    private android.widget.Button btnEditProfile;
    private DatabaseHelper dbHelper;
    private DrawerLayout drawerLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("My Profile");
        }

        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);

        dbHelper = new DatabaseHelper(this);
        // Update Nav Header with user data
        SharedPreferences sp = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        updateNavHeader(navigationView, sp);

        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(this, MainActivity.class));
            } else if (id == R.id.nav_profile) {
                drawerLayout.closeDrawer(GravityCompat.START);
            } else if (id == R.id.nav_progress) {
                startActivity(new Intent(this, ProgressActivity.class));
            } else if (id == R.id.nav_leaderboard) {
                startActivity(new Intent(this, LeaderboardActivity.class));
            } else if (id == R.id.nav_about) {
                showAboutDialog();
            } else if (id == R.id.nav_logout) {
                performLogout();
            }
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        initViews();
        // dbHelper = new DatabaseHelper(this); // Already initialized above

        String email = sp.getString("userEmail", null);

        if (email != null) {
            tvEmail.setText(email);
            loadUserData(email);
            loadStats(email);
        } else {
            Toast.makeText(this, "Session Expired. Please Login.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }

    private void showAboutDialog() {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("About VedIQ");
        builder.setMessage("VedIQ is an Educational Quiz App designed to help you learn and test your knowledge across various subjects.\n\n" +
                "Version 1.0\n\n" +
                "Developed by:\n" +
                "• Rosni K. Shah\n"
        );
        builder.setPositiveButton("OK", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    private void updateNavHeader(NavigationView navigationView, SharedPreferences sp) {
        View headerView = navigationView.getHeaderView(0);
        TextView navName = headerView.findViewById(R.id.tvNavName);
        TextView navEmail = headerView.findViewById(R.id.tvNavEmail);

        String email = sp.getString("userEmail", "Welcome!");
        navEmail.setText(email);

        String name = dbHelper.getUserName(email);
        if (name != null) {
            navName.setText(name);
        } else {
            navName.setText("Guest User");
        }
    }

    private void performLogout() {
        SharedPreferences sp = getSharedPreferences("UserSession", MODE_PRIVATE);
        SharedPreferences.Editor editor = sp.edit();
        editor.clear();
        editor.apply();

        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void initViews() {
        tvName = findViewById(R.id.tvProfileName);
        tvEmail = findViewById(R.id.tvProfileEmail);
        tvTotalQuizzes = findViewById(R.id.tvTotalQuizzes);
        tvTotalScore = findViewById(R.id.tvTotalScore);
        btnEditProfile = findViewById(R.id.btnEditProfile);

        btnEditProfile.setOnClickListener(v -> {
            showEditProfileDialog();
        });
    }

    private void showEditProfileDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Edit Name");

        final android.widget.EditText input = new android.widget.EditText(this);
        input.setInputType(android.text.InputType.TYPE_CLASS_TEXT);
        input.setText(tvName.getText().toString());
        builder.setView(input);

        builder.setPositiveButton("Update", (dialog, which) -> {
            String newName = input.getText().toString().trim();
            if (!newName.isEmpty()) {
                String email = tvEmail.getText().toString();
                if (dbHelper.updateUserName(email, newName)) {
                    tvName.setText(newName);
                    Toast.makeText(this, "Profile Updated!", Toast.LENGTH_SHORT).show();
                    // Update Nav Header as well
                    NavigationView navigationView = findViewById(R.id.nav_view);
                    updateNavHeader(navigationView, getSharedPreferences("UserSession", MODE_PRIVATE));
                } else {
                    Toast.makeText(this, "Update Failed!", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Name cannot be empty!", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());

        builder.show();
    }

    private void loadUserData(String email) {
        // Method 1: Clean way to fetch name
        String name = dbHelper.getUserName(email); // DatabaseHelper mein ye method add kar lena
        if (name != null) {
            tvName.setText(name);
        } else {
            tvName.setText("Guest User");
        }
    }

    private void loadStats(String email) {
        Cursor statsCursor = dbHelper.getUserStats(email);
        if (statsCursor != null && statsCursor.moveToFirst()) {
            int count = statsCursor.getInt(0); // COUNT(*) result
            int score = statsCursor.getInt(1); // SUM(score) result

            tvTotalQuizzes.setText(String.valueOf(count));
            tvTotalScore.setText(String.valueOf(score));
            statsCursor.close();
        } else {
            tvTotalQuizzes.setText("0");
            tvTotalScore.setText("0");
        }
    }
}