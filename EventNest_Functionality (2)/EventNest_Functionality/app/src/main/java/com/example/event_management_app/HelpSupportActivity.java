package com.example.event_management_app;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

// Help and Support screen with common questions and contact buttons.
public class HelpSupportActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_help_support);

        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Email button -> open email app
        findViewById(R.id.btnEmailSupport).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_SENDTO);
                intent.setData(Uri.parse("mailto:support@eventnest.pk"));
                intent.putExtra(Intent.EXTRA_SUBJECT, "EventNest Help");
                startActivity(intent);
            }
        });

        // Call button -> open dialer
        findViewById(R.id.btnCallSupport).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:03001234567"));
                startActivity(intent);
            }
        });
    }
}
