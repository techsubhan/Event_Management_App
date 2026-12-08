package com.example.event_management_app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ForgotPasswordActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        TextView tvResetSent = findViewById(R.id.tvResetSent);

        // Back arrow -> previous screen
        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Send Reset Link -> shows the confirmation message below
        findViewById(R.id.btnSendResetLink).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                tvResetSent.setVisibility(View.VISIBLE);
            }
        });

        // Back to Sign In -> Sign In screen
        findViewById(R.id.tvBackToSignIn).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(ForgotPasswordActivity.this, LoginActivity.class));
                finish();
            }
        });
    }
}
