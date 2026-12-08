package com.example.event_management_app;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

public class EventListActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_list);

        // Click on any event card -> Event Details screen
        LinearLayout llEventsList = findViewById(R.id.llEventsList);
        for (int i = 0; i < llEventsList.getChildCount(); i++) {
            View card = llEventsList.getChildAt(i);
            card.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    startActivity(new Intent(EventListActivity.this, EventDetailsActivity.class));
                }
            });
        }

        // Filter button: real filtering comes in the functionality step
        findViewById(R.id.btnFilter).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(EventListActivity.this,
                        "Filters will work in the functionality step",
                        Toast.LENGTH_SHORT).show();
            }
        });

        // Bottom navigation
        BottomNavigationView bottomNavigation = findViewById(R.id.bottomNavigation);
        bottomNavigation.setSelectedItemId(R.id.nav_events);
        bottomNavigation.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int id = item.getItemId();
                if (id == R.id.nav_events) {
                    return true;
                } else if (id == R.id.nav_home) {
                    startActivity(new Intent(EventListActivity.this, DashboardActivity.class));
                    finish();
                } else if (id == R.id.nav_tickets) {
                    startActivity(new Intent(EventListActivity.this, MyTicketsActivity.class));
                    finish();
                } else if (id == R.id.nav_profile) {
                    startActivity(new Intent(EventListActivity.this, ProfileActivity.class));
                    finish();
                }
                return true;
            }
        });
    }
}
