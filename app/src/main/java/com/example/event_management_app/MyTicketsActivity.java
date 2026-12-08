package com.example.event_management_app;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

import java.util.ArrayList;
import java.util.List;

public class MyTicketsActivity extends AppCompatActivity {

    private TextView tabUpcoming;
    private TextView tabPast;
    private RecyclerView rvMyTickets;
    private TextView tvNoTickets;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_tickets);

        tabUpcoming = findViewById(R.id.tabUpcoming);
        tabPast = findViewById(R.id.tabPast);
        rvMyTickets = findViewById(R.id.rvMyTickets);
        tvNoTickets = findViewById(R.id.tvNoTickets);

        // Booked tickets list (the 2 tickets from the design)
        rvMyTickets.setLayoutManager(new LinearLayoutManager(this));
        List<Ticket> tickets = new ArrayList<>();
        tickets.add(new Ticket("Neon Nights Music Fest", "Sat, Nov 14", "7:00 PM",
                "Alhamra Arts Council", "EVT-2026-0142", "2 · General",
                R.drawable.photo_neon_nights));
        tickets.add(new Ticket("Ayesha & Daniyal — Walima", "Sat, Dec 05", "8:00 PM",
                "The Nishat Hotel, Gulberg", "EVT-2026-0207", "4 · Family",
                R.drawable.photo_walima));
        rvMyTickets.setAdapter(new TicketsAdapter(this, tickets));

        // Tabs: Upcoming / Past
        tabUpcoming.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectTab(true);
            }
        });
        tabPast.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectTab(false);
            }
        });

        // Bottom navigation
        BottomNavigationView bottomNavigation = findViewById(R.id.bottomNavigation);
        bottomNavigation.setSelectedItemId(R.id.nav_tickets);
        bottomNavigation.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int id = item.getItemId();
                if (id == R.id.nav_tickets) {
                    return true;
                } else if (id == R.id.nav_home) {
                    startActivity(new Intent(MyTicketsActivity.this, DashboardActivity.class));
                    finish();
                } else if (id == R.id.nav_events) {
                    startActivity(new Intent(MyTicketsActivity.this, EventListActivity.class));
                    finish();
                } else if (id == R.id.nav_profile) {
                    startActivity(new Intent(MyTicketsActivity.this, ProfileActivity.class));
                    finish();
                }
                return true;
            }
        });
    }

    // Switch the tab colours and show / hide the list
    private void selectTab(boolean upcoming) {
        tabUpcoming.setBackgroundResource(upcoming ? R.drawable.bg_chip_selected : R.drawable.bg_chip_unselected);
        tabUpcoming.setTextColor(ContextCompat.getColor(this,
                upcoming ? R.color.white : R.color.text_secondary));
        tabPast.setBackgroundResource(upcoming ? R.drawable.bg_chip_unselected : R.drawable.bg_chip_selected);
        tabPast.setTextColor(ContextCompat.getColor(this,
                upcoming ? R.color.text_secondary : R.color.white));

        if (upcoming) {
            rvMyTickets.setVisibility(View.VISIBLE);
            tvNoTickets.setVisibility(View.GONE);
        } else {
            // There are no past tickets yet
            rvMyTickets.setVisibility(View.GONE);
            tvNoTickets.setText("No past tickets yet.");
            tvNoTickets.setVisibility(View.VISIBLE);
        }
    }
}
