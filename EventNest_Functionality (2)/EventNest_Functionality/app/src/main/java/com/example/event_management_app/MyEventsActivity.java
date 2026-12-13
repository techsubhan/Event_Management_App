package com.example.event_management_app;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

// My Events screen: only the events published by the user,
// with Edit and Delete buttons on every card.
public class MyEventsActivity extends AppCompatActivity {

    private MyEventsAdapter adapter;
    private TextView tvNoMyEvents;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EventData.init(this);
        TicketData.init(this);
        setContentView(R.layout.activity_my_events);

        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        tvNoMyEvents = findViewById(R.id.tvNoMyEvents);
        RecyclerView rvMyEvents = findViewById(R.id.rvMyEvents);
        rvMyEvents.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MyEventsAdapter(this, EventData.getMyEvents(), new Runnable() {
            @Override
            public void run() {
                refresh();
            }
        });
        rvMyEvents.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        List<EventItem> mine = EventData.getMyEvents();
        adapter.setEvents(mine);
        tvNoMyEvents.setVisibility(mine.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
