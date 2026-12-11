package com.example.event_management_app;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;


import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

public class ProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EventData.init(this);
        TicketData.init(this);
        setContentView(R.layout.activity_profile);

        // Edit Profile -> Edit Profile screen
        findViewById(R.id.btnEditProfile).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(ProfileActivity.this, EditProfileActivity.class));
            }
        });

        // Menu rows
        findViewById(R.id.menuMyEvents).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(ProfileActivity.this, MyEventsActivity.class));
            }
        });
        findViewById(R.id.menuNotifications).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                com.google.android.material.bottomsheet.BottomSheetDialog sheet =
                        new com.google.android.material.bottomsheet.BottomSheetDialog(
                                ProfileActivity.this);
                android.view.View sheetView = getLayoutInflater()
                        .inflate(R.layout.bottom_sheet_notifications, null);
                sheet.setContentView(sheetView);
                final com.google.android.material.bottomsheet.BottomSheetDialog finalSheet = sheet;
                sheetView.findViewById(R.id.btnNotificationsClose)
                        .setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                finalSheet.dismiss();
                            }
                        });
                sheet.show();
            }
        });
        findViewById(R.id.menuPaymentMethods).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(ProfileActivity.this, PaymentMethodsActivity.class));
            }
        });

        findViewById(R.id.menuHelpSupport).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(ProfileActivity.this, HelpSupportActivity.class));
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

    @Override
    protected void onResume() {
        // Real numbers: joined = my bookings, hosted = my events,
        // upcoming = bookings whose date has not passed
        ((TextView) findViewById(R.id.tvStatJoined))
                .setText(String.valueOf(TicketData.getAll().size()));
        ((TextView) findViewById(R.id.tvStatHosted))
                .setText(String.valueOf(EventData.getMyEvents().size()));
        ((TextView) findViewById(R.id.tvStatUpcoming))
                .setText(String.valueOf(TicketData.getUpcoming().size()));
        super.onResume();
        // Show the latest name and email, for example after editing the profile
        TextView tvUserName = findViewById(R.id.tvUserName);
        TextView tvUserEmail = findViewById(R.id.tvUserEmail);
        tvUserName.setText(UserData.name);
        tvUserEmail.setText(UserData.email);
    }
}
