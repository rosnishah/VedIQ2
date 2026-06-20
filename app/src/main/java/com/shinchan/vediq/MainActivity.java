package com.shinchan.vediq;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private boolean isLoggedIn = false;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);

        // 1. Session Check
        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE);
        isLoggedIn = sharedPreferences.contains("userEmail");

        // 2. Toolbar & Drawer Setup
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // 3. Update Nav Header (Merging your snippets here)
        updateNavHeader(navigationView, sharedPreferences);

        // 4. Initialize Cards
        setupSubjectCards();
    }

    private void updateNavHeader(NavigationView navigationView, SharedPreferences sp) {
        View headerView = navigationView.getHeaderView(0);
        TextView navName = headerView.findViewById(R.id.tvNavName);
        TextView navEmail = headerView.findViewById(R.id.tvNavEmail);

        String email = sp.getString("userEmail", "Welcome!");
        navEmail.setText(email);

        // Database se user ka real name nikalne ka logic
        String name = dbHelper.getUserName(email);
        if (name != null) {
            navName.setText(name);
        } else {
            navName.setText("Guest User");
        }
    }

    private void setupSubjectCards() {
        int[] cardIds = {R.id.cardGK, R.id.cardScience, R.id.cardMath, R.id.cardCS,
                R.id.cardLogic, R.id.cardEnglish, R.id.cardTech, R.id.cardCurrent};

        String[] subjects = {"General Knowledge", "Science", "Mathematics", "Computer Science",
                "Logical Reasoning", "English", "Technology & AI", "Current Affairs"};

        for (int i = 0; i < cardIds.length; i++) {
            final String subject = subjects[i];
            View card = findViewById(cardIds[i]);
            if (card != null) {
                card.setOnClickListener(v -> {
                    if (isLoggedIn) {
                        Intent intent = new Intent(MainActivity.this, QuizInfoActivity.class);
                        intent.putExtra("SUBJECT", subject);
                        startActivity(intent);
                    } else {
                        Toast.makeText(this, "Please Login first!", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(MainActivity.this, LoginActivity.class));
                    }
                });
            }
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_home) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else if (id == R.id.nav_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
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
    }

    private void performLogout() {
        SharedPreferences sp = getSharedPreferences("UserSession", MODE_PRIVATE);
        sp.edit().clear().apply();

        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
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
}