package com.example.event_management_app;

import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

// Edit Profile screen: change name, email and mobile number.
public class EditProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        final EditText etEditName = findViewById(R.id.etEditName);
        final EditText etEditEmail = findViewById(R.id.etEditEmail);
        final EditText etEditPhone = findViewById(R.id.etEditPhone);

        etEditName.setText(UserData.name);
        etEditEmail.setText(UserData.email);
        etEditPhone.setText(UserData.phone);

        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        findViewById(R.id.btnSaveProfile).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = etEditName.getText().toString().trim();
                String email = etEditEmail.getText().toString().trim();
                String phone = etEditPhone.getText().toString().trim();

                if (name.isEmpty()) {
                    etEditName.setError("Please enter your name");
                    etEditName.requestFocus();
                    return;
                }
                if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    etEditEmail.setError("Please enter a correct email");
                    etEditEmail.requestFocus();
                    return;
                }
                if (phone.length() < 10) {
                    etEditPhone.setError("Please enter a correct mobile number");
                    etEditPhone.requestFocus();
                    return;
                }

                UserData.name = name;
                UserData.email = email;
                UserData.phone = phone;

                Toast.makeText(EditProfileActivity.this,
                        "Profile updated successfully", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }
}
