package com.example.event_management_app;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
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
        FirebaseManager.init(this);
        EventData.init(this);
        TicketData.init(this);
        setContentView(R.layout.activity_dashboard);

        // User name on the dashboard
        TextView tvUserName = findViewById(R.id.tvUserName);
        tvUserName.setText(UserData.name);

        // Featured = first upcoming event, list = next upcoming events.
        // Past events are not shown on the home page.
        List<EventItem> upcomingAll = new ArrayList<>();
        for (EventItem e : EventData.getAll()) {
            if (!EventData.isPastDate(e.date, e.time)) {
                upcomingAll.add(e);
            }
        }
        final EventItem featured = upcomingAll.isEmpty()
                ? EventData.getAll().get(0) : upcomingAll.get(0);
        android.widget.ImageView imgFeatured = findViewById(R.id.imgFeaturedEvent);
        if (featured.imageUri != null) {
            ImageHelper.load(imgFeatured, featured.imageUri, featured.image);
        } else {
            imgFeatured.setImageResource(featured.image);
        }
        ((TextView) findViewById(R.id.tvFeaturedTitle)).setText(featured.title);
        ((TextView) findViewById(R.id.tvFeaturedDay)).setText(featured.day());
        ((TextView) findViewById(R.id.tvFeaturedMonth))
                .setText(featured.month().toUpperCase());
        ((TextView) findViewById(R.id.tvFeaturedVenue)).setText(featured.venue);
        ((TextView) findViewById(R.id.tvFeaturedPrice))
                .setText(featured.inviteOnly ? "Invite Only" : featured.priceText());
        ((TextView) findViewById(R.id.tvFeaturedCategory)).setText(featured.category);

        RecyclerView rvEvents = findViewById(R.id.rvEvents);
        rvEvents.setLayoutManager(new LinearLayoutManager(this));
        List<EventItem> upcoming = new ArrayList<>();
        for (int i = 1; i < upcomingAll.size() && upcoming.size() < 3; i++) {
            upcoming.add(upcomingAll.get(i));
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
                R.id.chipFood};
        final String[] categories = {"All", "Music", "Tech", "Food"};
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
                EventItem event = featured;
                Intent intent = new Intent(DashboardActivity.this, EventDetailsActivity.class);
                intent.putExtra("title", event.title);
                intent.putExtra("category", event.category);
                intent.putExtra("date", event.date);
                intent.putExtra("time", event.time);
                intent.putExtra("venue", event.venue);
                intent.putExtra("price", event.price);
                intent.putExtra("totalSeats", event.totalSeats);
                intent.putExtra("bookedSeats", event.bookedSeats);
                intent.putExtra("remoteId", event.remoteId);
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
                showNotifications();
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

    // Notifications open as a professional bottom sheet.
    private void showNotifications() {
        final com.google.android.material.bottomsheet.BottomSheetDialog sheet =
                new com.google.android.material.bottomsheet.BottomSheetDialog(this);
        View sheetView = getLayoutInflater().inflate(
                R.layout.bottom_sheet_notifications, null);
        sheet.setContentView(sheetView);
        int upcomingEvents = 0;
        for (EventItem e : EventData.getAll()) {
            if (!EventData.isPastDate(e.date, e.time)) upcomingEvents++;
        }
        int upcomingTickets = TicketData.getUpcoming().size();
        ((TextView) sheetView.findViewById(R.id.tvNotifEventsText)).setText(
                upcomingEvents + " upcoming events are available in the Events tab. "
                        + "Book your seats early.");
        ((TextView) sheetView.findViewById(R.id.tvNotifTicketsText)).setText(
                upcomingTickets == 0
                        ? "You have no upcoming tickets yet. Book an event to get your QR ticket."
                        : "You have " + upcomingTickets
                                + " upcoming ticket(s) with QR code in My Tickets.");
        sheetView.findViewById(R.id.btnNotificationsClose)
                .setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        sheet.dismiss();
                    }
                });
        sheet.getBehavior().setSkipCollapsed(true);
        sheet.getBehavior().setState(
                com.google.android.material.bottomsheet.BottomSheetBehavior.STATE_EXPANDED);
        sheet.show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (FirebaseManager.isLoggedIn() && !FirebaseManager.eventsLoadedOnline) {
            FirebaseManager.loadEventsOnline((success, message) -> {
                if (success) {
                    recreate();
                }
            });
            FirebaseManager.loadTicketsOnline((success, message) -> { });
        }
    }
}
