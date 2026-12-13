package com.example.event_management_app;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

// All upcoming events with their places. Tap one to open it in Google Maps.
public class EventsMapActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EventData.init(this);
        setContentView(R.layout.activity_events_map);

        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        LinearLayout list = findViewById(R.id.llMapEvents);
        for (final EventItem event : EventData.getAll()) {
            if (EventData.isPastDate(event.date, event.time)) continue;
            TextView row = new TextView(this);
            row.setText("📍  " + event.title + "\n      "
                    + event.venue + "  ·  " + event.date);
            row.setTextColor(getResources().getColor(R.color.text_primary, null));
            row.setTextSize(15);
            row.setBackgroundResource(R.drawable.bg_card);
            row.setPadding(42, 36, 42, 36);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            params.bottomMargin = 28;
            row.setLayoutParams(params);
            row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Uri mapsUri = Uri.parse("geo:0,0?q=" + Uri.encode(event.venue));
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, mapsUri));
                    } catch (Exception e) {
                        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(
                                "https://www.google.com/maps/search/?api=1&query="
                                        + Uri.encode(event.venue))));
                    }
                }
            });
            list.addView(row);
        }
    }
}
