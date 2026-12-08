package com.example.event_management_app;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

public class ProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Edit Profile: comes in the functionality step
        findViewById(R.id.btnEditProfile).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showMessage("Edit profile will be added in the functionality step");
            }
        });

        // Menu rows
        findViewById(R.id.menuMyEvents).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(ProfileActivity.this, EventListActivity.class));
                finish();
            }
        });
        findViewById(R.id.menuNotifications).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showMessage("You have 2 new notifications");
            }
        });
        findViewById(R.id.menuPaymentMethods).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showMessage("Payment methods will be added in the functionality step");
            }
        });
        findViewById(R.id.menuHelpSupport).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showMessage("Help & support will be added in the functionality step");
            }
        });

        // Log Out -> Sign In screen (other screens are closed)
        findViewById(R.id.menuLogOut).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            }
        });

        // Bottom navigation
        BottomNavigationView bottomNavigation = findViewById(R.id.bottomNavigation);
        bottomNavigation.setSelectedItemId(R.id.nav_profile);
        bottomNavigation.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int id = item.getItemId();
                if (id == R.id.nav_profile) {
                    return true;
                } else if (id == R.id.nav_home) {
                    startActivity(new Intent(ProfileActivity.this, DashboardActivity.class));
                    finish();
                } else if (id == R.id.nav_events) {
                    startActivity(new Intent(ProfileActivity.this, EventListActivity.class));
                    finish();
                } else if (id == R.id.nav_tickets) {
                    startActivity(new Intent(ProfileActivity.this, MyTicketsActivity.class));
                    finish();
                }
                return true;
            }
        });
    }

    private void showMessage(String message) {
        Toast.makeText(ProfileActivity.this, message, Toast.LENGTH_SHORT).show();
    }
}
