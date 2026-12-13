package com.example.event_management_app;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

// Booking screen: fill name and seats, confirm, ticket is saved in My Tickets.
public class BookingActivity extends AppCompatActivity {

    private int seats = 1;
    private int price = 0;
    private TextView tvSeatCount;
    private TextView tvTotalAmount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EventData.init(this);
        TicketData.init(this);
        PaymentData.init(this);
        setContentView(R.layout.activity_booking);

        final String title = getIntent().getStringExtra("title");
        final String date = getIntent().getStringExtra("date");
        final String time = getIntent().getStringExtra("time");
        final String venue = getIntent().getStringExtra("venue");
        price = getIntent().getIntExtra("price", 0);
        final int image = getIntent().getIntExtra("image", R.drawable.photo_neon_nights);
        final String imageUri = getIntent().getStringExtra("imageUri");

        ImageView imgBookingEvent = findViewById(R.id.imgBookingEvent);
        if (imageUri != null) {
            imgBookingEvent.setImageURI(Uri.parse(imageUri));
        } else {
            imgBookingEvent.setImageResource(image);
        }

        TextView tvBookingTitle = findViewById(R.id.tvBookingTitle);
        TextView tvBookingMeta = findViewById(R.id.tvBookingMeta);
        TextView tvBookingVenue = findViewById(R.id.tvBookingVenue);
        TextView tvTicketPrice = findViewById(R.id.tvTicketPrice);
        tvSeatCount = findViewById(R.id.tvSeatCount);
        tvTotalAmount = findViewById(R.id.tvTotalAmount);

        if (title != null) tvBookingTitle.setText(title);
        tvBookingMeta.setText(date + " · " + time);
        if (venue != null) tvBookingVenue.setText(venue);
        tvTicketPrice.setText(price == 0 ? "Free" : "Rs " + String.format("%,d", price));
        updateTotal();

        final EditText etBookingName = findViewById(R.id.etBookingName);
        final EditText etBookingPhone = findViewById(R.id.etBookingPhone);
        final EditText etBookingEmail = findViewById(R.id.etBookingEmail);
        etBookingName.setText(UserData.name);
        etBookingPhone.setText(UserData.phone);
        etBookingEmail.setText(UserData.email);

        // Payment method selection. The method saved in Profile is
        // selected automatically, and it can be changed here too.
        final int[] paymentIds = {R.id.rbBookJazzCash, R.id.rbBookEasypaisa,
                R.id.rbBookBank, R.id.rbBookVenue};
        final android.widget.RadioGroup rgPayment = findViewById(R.id.rgBookingPayment);
        final EditText etAccount = findViewById(R.id.etBookingAccount);
        rgPayment.check(paymentIds[PaymentData.getMethodIndex()]);
        etAccount.setText(PaymentData.getAccount());
        updateAccountVisibility(rgPayment, etAccount, paymentIds);
        rgPayment.setOnCheckedChangeListener(new android.widget.RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(android.widget.RadioGroup group, int checkedId) {
                updateAccountVisibility(rgPayment, etAccount, paymentIds);
            }
        });

        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        findViewById(R.id.btnSeatMinus).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (seats > 1) {
                    seats--;
                    updateTotal();
                }
            }
        });

        findViewById(R.id.btnSeatPlus).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (seats < 10) {
                    seats++;
                    updateTotal();
                } else {
                    Toast.makeText(BookingActivity.this,
                            "Maximum 10 seats in one booking", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Ask for notification permission (Android 13 and above)
        if (Build.VERSION.SDK_INT >= 33
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.POST_NOTIFICATIONS}, 100);
        }

        findViewById(R.id.btnConfirmBooking).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = etBookingName.getText().toString().trim();
                String phone = etBookingPhone.getText().toString().trim();
                String email = etBookingEmail.getText().toString().trim();

                if (name.isEmpty()) {
                    etBookingName.setError("Please enter your name");
                    etBookingName.requestFocus();
                    return;
                }
                if (phone.length() < 10) {
                    etBookingPhone.setError("Please enter a correct mobile number");
                    etBookingPhone.requestFocus();
                    return;
                }
                if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    etBookingEmail.setError("Please enter a correct email");
                    etBookingEmail.requestFocus();
                    return;
                }

                // Payment method check
                int paymentIndex = 3;
                for (int i = 0; i < paymentIds.length; i++) {
                    if (paymentIds[i] == rgPayment.getCheckedRadioButtonId()) {
                        paymentIndex = i;
                    }
                }
                String account = etAccount.getText().toString().trim();
                if (paymentIndex != 3 && account.isEmpty()) {
                    etAccount.setError("Please enter your account number");
                    etAccount.requestFocus();
                    return;
                }
                PaymentData.save(paymentIndex, account);
                final String paymentMethod = PaymentData.METHODS[paymentIndex];

                // Save the ticket
                Ticket ticket = TicketData.addTicket(title, date, time, venue,
                        seats, image, imageUri);

                // Phone notification: booking confirmed
                showNotification(title, ticket.bookingId, date, time, venue);

                // Professional confirmation sheet
                showConfirmation(title, date, time, ticket.bookingId, paymentMethod);
            }
        });
    }

    private void updateAccountVisibility(android.widget.RadioGroup rgPayment,
                                         EditText etAccount, int[] paymentIds) {
        int checked = rgPayment.getCheckedRadioButtonId();
        boolean venue = checked == paymentIds[3];
        etAccount.setVisibility(venue ? View.GONE : View.VISIBLE);
        etAccount.setHint(checked == paymentIds[2]
                ? "Bank account number" : "03xx xxxxxxx");
    }

    private void showConfirmation(String title, String date, String time,
                                  String bookingId, String paymentMethod) {
        final com.google.android.material.bottomsheet.BottomSheetDialog sheet =
                new com.google.android.material.bottomsheet.BottomSheetDialog(this);
        View sheetView = getLayoutInflater().inflate(
                R.layout.bottom_sheet_booking_confirmed, null);
        sheet.setContentView(sheetView);
        sheet.setCancelable(false);

        ((TextView) sheetView.findViewById(R.id.tvConfirmedEvent)).setText(title);
        ((TextView) sheetView.findViewById(R.id.tvConfirmedBookingId)).setText(bookingId);
        ((TextView) sheetView.findViewById(R.id.tvConfirmedDateTime))
                .setText(date + " · " + time);
        ((TextView) sheetView.findViewById(R.id.tvConfirmedSeats))
                .setText(String.valueOf(seats));
        ((TextView) sheetView.findViewById(R.id.tvConfirmedPayment))
                .setText(paymentMethod);
        ((TextView) sheetView.findViewById(R.id.tvConfirmedTotal))
                .setText(price == 0 ? "Free"
                        : "Rs " + String.format("%,d", price * seats));

        sheetView.findViewById(R.id.btnViewTicket).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sheet.dismiss();
                Intent intent = new Intent(BookingActivity.this, MyTicketsActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
            }
        });
        sheetView.findViewById(R.id.btnConfirmedDone).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sheet.dismiss();
                finish();
            }
        });
        sheet.show();
    }

    private void updateTotal() {
        tvSeatCount.setText(String.valueOf(seats));
        if (price == 0) {
            tvTotalAmount.setText("Free");
        } else {
            tvTotalAmount.setText("Rs " + String.format("%,d", price * seats));
        }
    }

    private void showNotification(String eventTitle, String bookingId,
                                  String date, String time, String venue) {
        String channelId = "bookings";
        NotificationManager manager =
                (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && manager != null) {
            NotificationChannel channel = new NotificationChannel(
                    channelId, "Bookings", NotificationManager.IMPORTANCE_DEFAULT);
            manager.createNotificationChannel(channel);
        }

        // Tapping the notification opens My Tickets
        Intent openTickets = new Intent(this, MyTicketsActivity.class);
        openTickets.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        android.app.PendingIntent pendingIntent = android.app.PendingIntent.getActivity(
                this, 0, openTickets,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT
                        | android.app.PendingIntent.FLAG_IMMUTABLE);

        String message = "Your ticket for " + eventTitle + " is confirmed.\n"
                + date + " at " + time + "\n" + venue
                + "\nBooking ID: " + bookingId;
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, channelId)
                .setSmallIcon(R.drawable.ic_ticket)
                .setContentTitle("Booking Confirmed — " + eventTitle)
                .setContentText(date + " at " + time + " · " + venue)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        if (Build.VERSION.SDK_INT < 33
                || ContextCompat.checkSelfPermission(this,
                Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            NotificationManagerCompat.from(this).notify(1, builder.build());
        }
    }
}
