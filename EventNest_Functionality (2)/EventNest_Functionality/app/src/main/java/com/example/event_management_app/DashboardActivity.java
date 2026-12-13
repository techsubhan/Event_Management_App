package com.example.event_management_app;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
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
        EventData.init(this);
        TicketData.init(this);
        setContentView(R.layout.activity_dashboard);

        // User name on the dashboard
        TextView tvUserName = findViewById(R.id.tvUserName);
        tvUserName.setText(UserData.name);

        // Upcoming Events list: first 3 events from the main list
        RecyclerView rvEvents = findViewById(R.id.rvEvents);
        rvEvents.setLayoutManager(new LinearLayoutManager(this));
        List<EventItem> upcoming = new ArrayList<>();
        List<EventItem> all = EventData.getAll();
        for (int i = 0; i < all.size() && i < 3; i++) {
            upcoming.add(all.get(i));
        }
        rvEvents.setAdapter(new UpcomingEventsAdapter(this, upcoming));

        // See all -> Events screen
        findViewById(R.id.tvSeeAll).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openEvents(null);
            }
        });

        // Category chips -> Events screen with that category selected
        int[] chipIds = {R.id.chipAll, R.id.chipMusic, R.id.chipTech,
                R.id.chipFood, R.id.chipWeddings};
        final String[] categories = {"All", "Music", "Tech", "Food", "Weddings"};
        for (int i = 0; i < chipIds.length; i++) {
            final String category = categories[i];
            findViewById(chipIds[i]).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openEvents(category);
                }
            });
        }

        // Featured event -> Event Details with featured event data
        View.OnClickListener featuredClick = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                EventItem event = EventData.getAll().get(0);
                Intent intent = new Intent(DashboardActivity.this, EventDetailsActivity.class);
                intent.putExtra("title", event.title);
                intent.putExtra("category", event.category);
                intent.putExtra("date", event.date);
                intent.putExtra("time", event.time);
                intent.putExtra("venue", event.venue);
                intent.putExtra("price", event.price);
                intent.putExtra("image", event.image);
                intent.putExtra("imageUri", event.imageUri);
                intent.putExtra("gallery", event.gallery);
                intent.putStringArrayListExtra("imageUris",
                        new java.util.ArrayList<>(event.imageUris));
                intent.putExtra("description", event.description);
                intent.putExtra("organiser", event.organiser);
                intent.putExtra("isMine", event.isMine);
                intent.putExtra("inviteOnly", event.inviteOnly);
                startActivity(intent);
            }
        };
        findViewById(R.id.imgFeaturedEvent).setOnClickListener(featuredClick);
        findViewById(R.id.tvFeaturedTitle).setOnClickListener(featuredClick);

        // Bell icon -> notifications list
        findViewById(R.id.btnNotifications).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new AlertDialog.Builder(DashboardActivity.this)
                        .setTitle("Notifications")
                        .setMessage("1. Neon Nights Music Fest is coming on Sat, Nov 14.\n\n"
                                + "2. New events are added in the Events tab.")
                        .setPositiveButton("OK", null)
                        .show();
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
                    openEvents(null);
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

    private void openEvents(String category) {
        Intent intent = new Intent(DashboardActivity.this, EventListActivity.class);
        if (category != null) {
            intent.putExtra("category", category);
        }
        startActivity(intent);
        finish();
    }
}
