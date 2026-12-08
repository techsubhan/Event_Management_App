package com.example.event_management_app;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

import java.util.ArrayList;
import java.util.List;

public class DashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // Short Upcoming Events list (the 2 events from the design)
        RecyclerView rvEvents = findViewById(R.id.rvEvents);
        rvEvents.setLayoutManager(new LinearLayoutManager(this));

        List<EventItem> upcoming = new ArrayList<>();
        upcoming.add(new EventItem("Tech Summit 2026",
                "Sat, Nov 21 · Expo Centre", R.drawable.photo_tech_summit));
        upcoming.add(new EventItem("Lahore Food Street Festival",
                "Sun, Nov 29 · Fort Road", R.drawable.photo_food_festival));
        rvEvents.setAdapter(new UpcomingEventsAdapter(this, upcoming));

        // Click on the search box -> Events screen
        findViewById(R.id.etSearch).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openEvents();
            }
        });

        // See all -> Events screen
        findViewById(R.id.tvSeeAll).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openEvents();
            }
        });

        // Click on the featured event -> Event Details screen
        View.OnClickListener featuredClick = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(DashboardActivity.this, EventDetailsActivity.class));
            }
        };
        findViewById(R.id.imgFeaturedEvent).setOnClickListener(featuredClick);
        findViewById(R.id.tvFeaturedTitle).setOnClickListener(featuredClick);

        // Bell icon -> notifications message
        findViewById(R.id.btnNotifications).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(DashboardActivity.this,
                        "You have 2 new notifications", Toast.LENGTH_SHORT).show();
            }
        });

        // Coral + button -> Create Event screen
        findViewById(R.id.fabCreateEvent).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(DashboardActivity.this, CreateEventActivity.class));
            }
        });

        // Bottom navigation
        BottomNavigationView bottomNavigation = findViewById(R.id.bottomNavigation);
        bottomNavigation.setSelectedItemId(R.id.nav_home);
        bottomNavigation.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int id = item.getItemId();
                if (id == R.id.nav_home) {
                    return true;
                } else if (id == R.id.nav_events) {
                    openEvents();
                } else if (id == R.id.nav_tickets) {
                    startActivity(new Intent(DashboardActivity.this, MyTicketsActivity.class));
                    finish();
                } else if (id == R.id.nav_profile) {
                    startActivity(new Intent(DashboardActivity.this, ProfileActivity.class));
                    finish();
                }
                return true;
            }
        });
    }

    private void openEvents() {
        startActivity(new Intent(DashboardActivity.this, EventListActivity.class));
        finish();
    }
}
