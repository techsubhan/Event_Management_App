package com.example.event_management_app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ForgotPasswordActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FirebaseManager.init(this);
        setContentView(R.layout.activity_forgot_password);

        final TextView tvResetSent = findViewById(R.id.tvResetSent);
        final EditText etEmail = findViewById(R.id.etEmail);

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
                String email = etEmail.getText().toString().trim();
                if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    etEmail.setError("Please enter a correct email");
                    etEmail.requestFocus();
                    return;
                }
                if (FirebaseManager.isAvailable()) {
                    FirebaseManager.sendPasswordReset(email, (success, message) -> {
                        tvResetSent.setText(success
                                ? "Reset link sent to " + email
                                : message);
                        tvResetSent.setVisibility(View.VISIBLE);
                    });
                } else {
                    tvResetSent.setText("Reset link sent to " + email);
                    tvResetSent.setVisibility(View.VISIBLE);
                }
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
