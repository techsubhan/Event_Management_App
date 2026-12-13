package com.example.event_management_app;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

// Sign Up screen with checking of name, email and password.
public class SignupActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FirebaseManager.init(this);
        setContentView(R.layout.activity_signup);

        final EditText etFullName = findViewById(R.id.etFullName);
        final EditText etEmail = findViewById(R.id.etEmail);
        final EditText etPassword = findViewById(R.id.etPassword);
        final EditText etConfirmPassword = findViewById(R.id.etConfirmPassword);

        // Password strength: bars fill as the password gets better.
        // Points: 8+ characters, small letter, capital letter,
        // number, special character.
        final View[] bars = {findViewById(R.id.barStrength1),
                findViewById(R.id.barStrength2), findViewById(R.id.barStrength3),
                findViewById(R.id.barStrength4)};
        final android.widget.TextView tvStrength =
                findViewById(R.id.tvPasswordStrength);
        etPassword.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {
            }

            @Override
            public void onTextChanged(CharSequence s, int a, int b, int c) {
                String password = s.toString();
                int points = 0;
                if (password.length() >= 8) points++;
                if (password.matches(".*[a-z].*")) points++;
                if (password.matches(".*[A-Z].*")) points++;
                if (password.matches(".*[0-9].*")) points++;
                if (password.matches(".*[^A-Za-z0-9].*")) points++;

                int filled = password.isEmpty() ? 0
                        : Math.max(1, (points * 4 + 4) / 5);
                for (int i = 0; i < bars.length; i++) {
                    bars[i].setBackgroundResource(i < filled
                            ? R.drawable.bg_strength_on
                            : R.drawable.bg_strength_off);
                }
                if (password.isEmpty()) {
                    tvStrength.setText("Use 8+ characters with small and capital "
                            + "letters, a number and a special character");
                    tvStrength.setTextColor(getResources()
                            .getColor(R.color.text_secondary, null));
                } else if (points <= 2) {
                    tvStrength.setText("Weak password");
                    tvStrength.setTextColor(getResources()
                            .getColor(R.color.colorAccent, null));
                } else if (points <= 4) {
                    tvStrength.setText("Medium password");
                    tvStrength.setTextColor(getResources()
                            .getColor(R.color.star, null));
                } else {
                    tvStrength.setText("Strong password");
                    tvStrength.setTextColor(getResources()
                            .getColor(R.color.success, null));
                }
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });
        final CheckBox cbTerms = findViewById(R.id.cbTerms);

        // Eye buttons: show / hide the passwords
        findViewById(R.id.btnTogglePassword).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                togglePassword(etPassword);
            }
        });
        findViewById(R.id.btnToggleConfirmPassword).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                togglePassword(etConfirmPassword);
            }
        });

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
                if (FirebaseManager.isAvailable()) {
                    FirebaseManager.signUp(email, password, (success, message) -> {
                        if (success) {
                            goToDashboard();
                        } else if (message.equals("already-exists")) {
                            showAlreadyExistsSheet(email);
                        } else {
                            Toast.makeText(SignupActivity.this, message,
                                    Toast.LENGTH_LONG).show();
                        }
                    });
                } else {
                    goToDashboard();
                }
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

    // This email already has an account: tell the user to sign in.
    private void showAlreadyExistsSheet(String email) {
        final com.google.android.material.bottomsheet.BottomSheetDialog sheet =
                new com.google.android.material.bottomsheet.BottomSheetDialog(this);
        android.view.View sheetView = getLayoutInflater()
                .inflate(R.layout.bottom_sheet_delete, null);
        sheet.setContentView(sheetView);
        ((android.widget.TextView) sheetView.findViewById(R.id.tvDeleteTitle))
                .setText("Account already exists");
        ((android.widget.TextView) sheetView.findViewById(R.id.tvDeleteMessage))
                .setText("An account with " + email + " is already created. "
                        + "Please sign in with your password.");
        android.widget.Button btnSignIn =
                sheetView.findViewById(R.id.btnConfirmDelete);
        btnSignIn.setText("Sign In");
        btnSignIn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sheet.dismiss();
                startActivity(new Intent(SignupActivity.this, LoginActivity.class));
                finish();
            }
        });
        android.widget.Button btnCancel =
                sheetView.findViewById(R.id.btnCancelDelete);
        btnCancel.setText("Try another email");
        btnCancel.setOnClickListener(new View.OnClickListener() {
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

    private void goToDashboard() {
        Toast.makeText(SignupActivity.this,
                "Account created successfully", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(SignupActivity.this, DashboardActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    private void togglePassword(EditText field) {
        boolean visible = field.getTransformationMethod()
                instanceof HideReturnsTransformationMethod;
        field.setTransformationMethod(visible
                ? PasswordTransformationMethod.getInstance()
                : HideReturnsTransformationMethod.getInstance());
        field.setSelection(field.getText().length());
    }
}
