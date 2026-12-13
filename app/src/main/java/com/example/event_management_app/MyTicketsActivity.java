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


public class MyTicketsActivity extends AppCompatActivity {

    private TextView tabUpcoming;
    private TextView tabPast;
    private RecyclerView rvMyTickets;
    private TextView tvNoTickets;
    private TicketsAdapter ticketsAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EventData.init(this);
        TicketData.init(this);
        setContentView(R.layout.activity_my_tickets);

        tabUpcoming = findViewById(R.id.tabUpcoming);
        tabPast = findViewById(R.id.tabPast);
        rvMyTickets = findViewById(R.id.rvMyTickets);
        tvNoTickets = findViewById(R.id.tvNoTickets);

        // Booked tickets list. New bookings also come here.
        rvMyTickets.setLayoutManager(new LinearLayoutManager(this));
        ticketsAdapter = new TicketsAdapter(this, TicketData.getUpcoming());
        rvMyTickets.setAdapter(ticketsAdapter);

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

    @Override
    protected void onResume() {
        super.onResume();
        // Show the latest tickets, for example after a new booking
        ticketsAdapter = new TicketsAdapter(this, TicketData.getUpcoming());
        rvMyTickets.setAdapter(ticketsAdapter);
        selectTab(true);
        FirebaseManager.init(this);
        if (FirebaseManager.isLoggedIn() && !FirebaseManager.ticketsLoadedOnline) {
            FirebaseManager.loadTicketsOnline((success, message) -> {
                if (success) {
                    selectTab(true);
                }
            });
        }
    }

    // Switch the tab colours and show / hide the list
    private void selectTab(boolean upcoming) {
        tabUpcoming.setBackgroundResource(upcoming ? R.drawable.bg_chip_selected : R.drawable.bg_chip_unselected);
        tabUpcoming.setTextColor(ContextCompat.getColor(this,
                upcoming ? R.color.white : R.color.text_secondary));
        tabPast.setBackgroundResource(upcoming ? R.drawable.bg_chip_unselected : R.drawable.bg_chip_selected);
        tabPast.setTextColor(ContextCompat.getColor(this,
                upcoming ? R.color.text_secondary : R.color.white));

        java.util.List<Ticket> list = upcoming
                ? TicketData.getUpcoming() : TicketData.getPast();
        ticketsAdapter.setTickets(list);
        if (list.isEmpty()) {
            rvMyTickets.setVisibility(View.GONE);
            tvNoTickets.setText(upcoming
                    ? "You have not booked any tickets yet."
                    : "No past tickets yet.");
            tvNoTickets.setVisibility(View.VISIBLE);
        } else {
            rvMyTickets.setVisibility(View.VISIBLE);
            tvNoTickets.setVisibility(View.GONE);
        }
    }
}
