package com.example.event_management_app;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

// Sign Up screen with checking of name, email and password.
public class SignupActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        final EditText etFullName = findViewById(R.id.etFullName);
        final EditText etEmail = findViewById(R.id.etEmail);
        final EditText etPassword = findViewById(R.id.etPassword);
        final EditText etConfirmPassword = findViewById(R.id.etConfirmPassword);
        final CheckBox cbTerms = findViewById(R.id.cbTerms);

        // Back arrow -> previous screen
        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Sign Up: check everything, then go to Dashboard
        findViewById(R.id.btnSignUp).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = etFullName.getText().toString().trim();
                String email = etEmail.getText().toString().trim();
                String password = etPassword.getText().toString();
                String confirm = etConfirmPassword.getText().toString();

                if (name.isEmpty()) {
                    etFullName.setError("Please enter your full name");
                    etFullName.requestFocus();
                    return;
                }
                if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    etEmail.setError("Please enter a correct email");
                    etEmail.requestFocus();
                    return;
                }
                if (password.length() < 6) {
                    etPassword.setError("Password must be at least 6 characters");
                    etPassword.requestFocus();
                    return;
                }
                if (!password.equals(confirm)) {
                    etConfirmPassword.setError("Passwords do not match");
                    etConfirmPassword.requestFocus();
                    return;
                }
                if (!cbTerms.isChecked()) {
                    Toast.makeText(SignupActivity.this,
                            "Please accept the Terms and Conditions",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                UserData.name = name;
                UserData.email = email;
                Toast.makeText(SignupActivity.this,
                        "Account created successfully", Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(SignupActivity.this, DashboardActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            }
        });

        // Bottom Sign In link -> Sign In screen
        findViewById(R.id.tvGoToSignIn).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(SignupActivity.this, LoginActivity.class));
            }
        });

        // Google button
        findViewById(R.id.btnGoogle).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(SignupActivity.this,
                        "Google sign-in needs Google setup. Please sign up with email.",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}
