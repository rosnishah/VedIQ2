package com.shinchan.vediq;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;

public class LeaderboardActivity extends AppCompatActivity {

    private ListView lvLeaderboard;
    private DatabaseHelper dbHelper;
    private ArrayList<String> rankList;
    private ArrayAdapter<String> adapter;
    private DrawerLayout drawerLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leaderboard);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Leaderboard");
        }

        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);

        dbHelper = new DatabaseHelper(this);
        SharedPreferences sp = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        updateNavHeader(navigationView, sp);

        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(this, MainActivity.class));
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
            } else if (id == R.id.nav_progress) {
                startActivity(new Intent(this, ProgressActivity.class));
            } else if (id == R.id.nav_leaderboard) {
                drawerLayout.closeDrawer(GravityCompat.START);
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
        // dbHelper = new DatabaseHelper(this); // Moved up

        loadLeaderboardData();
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
        android.view.View headerView = navigationView.getHeaderView(0);
        android.widget.TextView navName = headerView.findViewById(R.id.tvNavName);
        android.widget.TextView navEmail = headerView.findViewById(R.id.tvNavEmail);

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
        lvLeaderboard = findViewById(R.id.lvLeaderboard);
        rankList = new ArrayList<>();
    }

    private void loadLeaderboardData() {
        Cursor cursor = dbHelper.getLeaderboard();

        if (cursor != null && cursor.getCount() > 0) {
            int rank = 1;
            while (cursor.moveToNext()) {
                // Maan lete hain: index 0 user email hai, index 1 sum of scores
                String email = cursor.getString(0);
                int totalPoints = cursor.getInt(1);

                // Thoda spacing ke saath formatting
                // Tip: Agar email bahut bada hai toh substring use kar sakte hain
                String shortEmail = email.split("@")[0]; // Sirf username dikhane ke liye

                String entry = String.format(" #%d \t\t %-15s \t\t %d pts", rank, shortEmail, totalPoints);

                rankList.add(entry);
                rank++;
            }
            cursor.close();
        } else {
            Toast.makeText(this, "No scores yet. Be the first!", Toast.LENGTH_LONG).show();
            rankList.add("No data available");
        }

        // Custom Layout use karna simple_list_item_1 se better hai
        adapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, rankList) {
            @NonNull
            @Override
            public android.view.View getView(int position, android.view.View convertView, @NonNull android.view.ViewGroup parent) {
                android.view.View view = super.getView(position, convertView, parent);
                android.widget.TextView textView = view.findViewById(android.R.id.text1);
                textView.setTextColor(android.graphics.Color.BLACK);
                textView.setTextSize(16);
                return view;
            }
        };
        lvLeaderboard.setAdapter(adapter);
    }
}