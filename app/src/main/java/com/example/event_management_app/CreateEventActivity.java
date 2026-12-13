package com.example.event_management_app;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

// Create Event screen: fill the form, publish, event comes in the Events list.
public class CreateEventActivity extends AppCompatActivity {

    private EditText etEventDate;
    private EditText etEventTime;
    private String selectedPhotoUri = null;
    private final java.util.List<String> selectedPhotoUris = new java.util.ArrayList<>();

    // Photo picker: opens the gallery, user can select up to 5 photos.
    // Permission is kept, so photos still show after restarting the app.
    private final ActivityResultLauncher<String[]> photoPicker =
            registerForActivityResult(new ActivityResultContracts.OpenMultipleDocuments(),
                    uris -> {
                        if (uris != null && !uris.isEmpty()) {
                            selectedPhotoUris.clear();
                            for (Uri uri : uris) {
                                if (selectedPhotoUris.size() >= 5) break;
                                try {
                                    getContentResolver().takePersistableUriPermission(uri,
                                            Intent.FLAG_GRANT_READ_URI_PERMISSION);
                                } catch (SecurityException e) {
                                    e.printStackTrace();
                                }
                                selectedPhotoUris.add(uri.toString());
                            }
                            selectedPhotoUri = selectedPhotoUris.get(0);
                            showSelectedPhotos();
                            Toast.makeText(CreateEventActivity.this,
                                    selectedPhotoUris.size() + " photo(s) selected",
                                    Toast.LENGTH_SHORT).show();
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EventData.init(this);
        TicketData.init(this);
        setContentView(R.layout.activity_create_event);

        final EditText etEventTitle = findViewById(R.id.etEventTitle);
        final EditText etEventVenue = findViewById(R.id.etEventVenue);
        final EditText etEventPrice = findViewById(R.id.etEventPrice);
        final EditText etEventSeats = findViewById(R.id.etEventSeats);
        final EditText etEventDescription = findViewById(R.id.etEventDescription);
        etEventDate = findViewById(R.id.etEventDate);
        etEventTime = findViewById(R.id.etEventTime);

        // Category dropdown
        final Spinner spinnerCategory = findViewById(R.id.spinnerCategory);
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.event_categories, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);

        // Back arrow -> previous screen
        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Cover photo box -> open gallery
        findViewById(R.id.layoutAddPhoto).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                photoPicker.launch(new String[]{"image/*"});
            }
        });

        // Click on the date field -> calendar opens
        etEventDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Calendar calendar = Calendar.getInstance();
                DatePickerDialog dialog = new DatePickerDialog(CreateEventActivity.this,
                        new DatePickerDialog.OnDateSetListener() {
                            @Override
                            public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                                Calendar selected = Calendar.getInstance();
                                selected.set(year, month, dayOfMonth);
                                String text = new SimpleDateFormat("EEE, MMM d", Locale.US)
                                        .format(selected.getTime());
                                etEventDate.setText(text);
                            }
                        },
                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH));
                dialog.show();
            }
        });

        // Click on the time field -> clock opens
        etEventTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Calendar calendar = Calendar.getInstance();
                TimePickerDialog dialog = new TimePickerDialog(CreateEventActivity.this,
                        new TimePickerDialog.OnTimeSetListener() {
                            @Override
                            public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
                                Calendar selected = Calendar.getInstance();
                                selected.set(Calendar.HOUR_OF_DAY, hourOfDay);
                                selected.set(Calendar.MINUTE, minute);
                                String text = new SimpleDateFormat("h:mm a", Locale.US)
                                        .format(selected.getTime());
                                etEventTime.setText(text);
                            }
                        },
                        calendar.get(Calendar.HOUR_OF_DAY),
                        calendar.get(Calendar.MINUTE), false);
                dialog.show();
            }
        });

        // Edit mode: if opened from My Events, fill the form with that event
        final long editId = getIntent().getLongExtra("editId", -1);
        final EventItem editingEvent = editId == -1 ? null : EventData.findById(editId);
        if (editingEvent != null) {
            etEventTitle.setText(editingEvent.title);
            etEventVenue.setText(editingEvent.venue);
            etEventDate.setText(editingEvent.date);
            etEventTime.setText(editingEvent.time);
            etEventPrice.setText(editingEvent.price > 0
                    ? String.valueOf(editingEvent.price) : "");
            etEventDescription.setText(editingEvent.description);
            etEventSeats.setText(String.valueOf(editingEvent.totalSeats));
            selectedPhotoUri = editingEvent.imageUri;
            selectedPhotoUris.clear();
            selectedPhotoUris.addAll(editingEvent.imageUris);
            if (editingEvent.imageUri != null) {
                if (selectedPhotoUris.isEmpty()) {
                    selectedPhotoUris.add(editingEvent.imageUri);
                }
                showSelectedPhotos();
            }
            ((android.widget.CheckBox) findViewById(R.id.cbInviteOnly))
                    .setChecked(editingEvent.inviteOnly);
            String[] categories = getResources().getStringArray(R.array.event_categories);
            for (int i = 0; i < categories.length; i++) {
                if (categories[i].equals(editingEvent.category)) {
                    spinnerCategory.setSelection(i);
                }
            }
        }

        // Publish button: check the form, then add or update the event
        findViewById(R.id.btnPublishEvent).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String title = etEventTitle.getText().toString().trim();
                String venue = etEventVenue.getText().toString().trim();
                String date = etEventDate.getText().toString().trim();
                String time = etEventTime.getText().toString().trim();
                String priceText = etEventPrice.getText().toString().trim();
                String description = etEventDescription.getText().toString().trim();
                String category = spinnerCategory.getSelectedItem().toString();

                if (title.isEmpty()) {
                    etEventTitle.setError("Please enter event title");
                    etEventTitle.requestFocus();
                    return;
                }
                if (category.equals("Select category")) {
                    Toast.makeText(CreateEventActivity.this,
                            "Please select a category", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (venue.isEmpty()) {
                    etEventVenue.setError("Please enter venue");
                    etEventVenue.requestFocus();
                    return;
                }
                if (date.isEmpty()) {
                    Toast.makeText(CreateEventActivity.this,
                            "Please select a date", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (time.isEmpty()) {
                    Toast.makeText(CreateEventActivity.this,
                            "Please select a time", Toast.LENGTH_SHORT).show();
                    return;
                }

                int price = 0;
                if (!priceText.isEmpty()) {
                    try {
                        price = Integer.parseInt(priceText.replaceAll("[^0-9]", ""));
                    } catch (NumberFormatException e) {
                        etEventPrice.setError("Please enter price in numbers");
                        etEventPrice.requestFocus();
                        return;
                    }
                }

                int totalSeats = 100;
                String seatsText = etEventSeats.getText().toString().trim();
                if (!seatsText.isEmpty()) {
                    try {
                        totalSeats = Integer.parseInt(seatsText);
                        if (totalSeats < 1) totalSeats = 100;
                    } catch (NumberFormatException e) {
                        etEventSeats.setError("Please enter seats in numbers");
                        etEventSeats.requestFocus();
                        return;
                    }
                }

                if (editingEvent != null) {
                    editingEvent.title = title;
                    editingEvent.category = category;
                    editingEvent.date = date;
                    editingEvent.time = time;
                    editingEvent.venue = venue;
                    editingEvent.price = price;
                    editingEvent.totalSeats = totalSeats;
                    editingEvent.imageUri = selectedPhotoUri;
                    editingEvent.imageUris = new java.util.ArrayList<>(selectedPhotoUris);
                    editingEvent.inviteOnly = ((android.widget.CheckBox)
                            findViewById(R.id.cbInviteOnly)).isChecked();
                    if (!description.isEmpty()) {
                        editingEvent.description = description;
                    }
                    EventData.updateEvent();
                    Toast.makeText(CreateEventActivity.this,
                            "Event updated successfully", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }

                EventItem event = new EventItem(title, category, date, time, venue,
                        price, R.drawable.photo_neon_nights);
                event.imageUri = selectedPhotoUri;
                event.imageUris = new java.util.ArrayList<>(selectedPhotoUris);
                event.inviteOnly = ((android.widget.CheckBox)
                        findViewById(R.id.cbInviteOnly)).isChecked();
                if (!description.isEmpty()) {
                    event.description = description;
                }
                event.organiser = UserData.name;
                event.totalSeats = totalSeats;
                EventData.addEvent(event);

                Toast.makeText(CreateEventActivity.this,
                        "Event published successfully", Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(CreateEventActivity.this, EventListActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
            }
        });
    }

    // Show selected photos on the form right away, before publishing.
    private void showSelectedPhotos() {
        ImageView imgCoverPhoto = findViewById(R.id.imgCoverPhoto);
        if (!selectedPhotoUris.isEmpty()) {
            imgCoverPhoto.setVisibility(android.view.View.VISIBLE);
            ImageHelper.load(imgCoverPhoto, selectedPhotoUris.get(0), R.drawable.photo_neon_nights);
        }
        android.widget.LinearLayout llThumbnails = findViewById(R.id.llThumbnails);
        llThumbnails.removeAllViews();
        for (String uri : selectedPhotoUris) {
            ImageView thumb = new ImageView(this);
            int size = (int) (56 * getResources().getDisplayMetrics().density);
            int margin = (int) (8 * getResources().getDisplayMetrics().density);
            android.widget.LinearLayout.LayoutParams params =
                    new android.widget.LinearLayout.LayoutParams(size, size);
            params.setMarginEnd(margin);
            thumb.setLayoutParams(params);
            thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
            ImageHelper.load(thumb, uri, R.drawable.photo_neon_nights);
            llThumbnails.addView(thumb);
        }
        android.widget.TextView tvPhotoHint = findViewById(R.id.tvPhotoHint);
        tvPhotoHint.setText(selectedPhotoUris.size() + " of 5 photos selected. "
                + "Tap the photo to change.");
    }
}
