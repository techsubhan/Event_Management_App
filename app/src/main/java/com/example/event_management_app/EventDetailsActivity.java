package com.example.event_management_app;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.PagerSnapHelper;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

// Event Details screen. Shows the event that was clicked.
// Photos can be swiped, rating opens Reviews, location opens Google Maps.
public class EventDetailsActivity extends AppCompatActivity {

    private boolean following = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EventData.init(this);
        TicketData.init(this);
        setContentView(R.layout.activity_event_details);

        // Data of the clicked event, sent from the previous screen
        Intent intent = getIntent();
        final String title = intent.getStringExtra("title");
        final String date = intent.getStringExtra("date");
        final String time = intent.getStringExtra("time");
        final String venue = intent.getStringExtra("venue");
        final int price = intent.getIntExtra("price", 1500);
        final int image = intent.getIntExtra("image", R.drawable.photo_neon_nights);
        final String imageUri = intent.getStringExtra("imageUri");
        String description = intent.getStringExtra("description");
        String organiser = intent.getStringExtra("organiser");
        final boolean isMine = intent.getBooleanExtra("isMine", false);
        final boolean inviteOnly = intent.getBooleanExtra("inviteOnly", false) || price < 0;
        final boolean eventEnded = EventData.isPastDate(date, time);
        final int totalSeats = intent.getIntExtra("totalSeats", 100);
        final int bookedSeats = intent.getIntExtra("bookedSeats", 0);
        final String remoteId = intent.getStringExtra("remoteId");
        final int seatsLeft = Math.max(0, totalSeats - bookedSeats);
        final boolean soldOut = seatsLeft <= 0;

        // Photo gallery: swipe left/right to see all photos of the event
        List<String> photos = new ArrayList<>();
        ArrayList<String> pickedPhotos = intent.getStringArrayListExtra("imageUris");
        if (pickedPhotos != null && !pickedPhotos.isEmpty()) {
            photos.addAll(pickedPhotos);
        } else if (imageUri != null) {
            photos.add(imageUri);
        } else {
            photos.add("res:" + image);
            int[] gallery = intent.getIntArrayExtra("gallery");
            if (gallery != null) {
                for (int res : gallery) {
                    if (res != image) {
                        photos.add("res:" + res);
                    }
                }
            }
        }
        RecyclerView rvPhotos = findViewById(R.id.rvPhotos);
        rvPhotos.setLayoutManager(new LinearLayoutManager(this,
                LinearLayoutManager.HORIZONTAL, false));
        rvPhotos.setAdapter(new PhotoAdapter(this, photos));
        new PagerSnapHelper().attachToRecyclerView(rvPhotos);

        final TextView tvPhotoCount = findViewById(R.id.tvPhotoCount);
        tvPhotoCount.setText("1 / " + photos.size());
        rvPhotos.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                LinearLayoutManager manager =
                        (LinearLayoutManager) recyclerView.getLayoutManager();
                if (manager != null) {
                    int position = manager.findFirstCompletelyVisibleItemPosition();
                    if (position >= 0) {
                        tvPhotoCount.setText((position + 1) + " / " + photos.size());
                    }
                }
            }
        });

        TextView tvEventTitle = findViewById(R.id.tvEventTitle);
        TextView tvEventDate = findViewById(R.id.tvEventDate);
        TextView tvEventTime = findViewById(R.id.tvEventTime);
        TextView tvEventVenue = findViewById(R.id.tvEventVenue);
        TextView tvEventPrice = findViewById(R.id.tvEventPrice);
        TextView tvEventDescription = findViewById(R.id.tvEventDescription);
        TextView tvOrganiserName = findViewById(R.id.tvOrganiserName);

        if (title != null) tvEventTitle.setText(title);
        if (date != null) tvEventDate.setText(date);
        if (time != null) tvEventTime.setText(time);
        if (venue != null) tvEventVenue.setText(venue);
        if (description != null) tvEventDescription.setText(description);
        if (organiser != null) tvOrganiserName.setText(organiser);
        if (price < 0) {
            tvEventPrice.setText("Invite Only");
        } else if (price == 0) {
            tvEventPrice.setText("Free");
        } else {
            tvEventPrice.setText("Rs " + String.format("%,d", price));
        }

        // Organiser initials from the organiser name
        TextView tvInitials = findViewById(R.id.tvOrganiserInitials);
        if (organiser != null && !organiser.trim().isEmpty()) {
            String[] parts = organiser.trim().split("\\s+");
            String initials = parts[0].substring(0, 1).toUpperCase();
            if (parts.length > 1) {
                initials += parts[1].substring(0, 1).toUpperCase();
            }
            tvInitials.setText(initials);
        }

        // A new event created by the user has no reviews and no crowd yet.
        // Do not show fake rating, reviews or people going for it.
        if (isMine) {
            ((TextView) findViewById(R.id.tvRating)).setText("☆ New");
            ((TextView) findViewById(R.id.tvReviewsLink)).setText(" · No reviews yet ›");
            findViewById(R.id.llGoing).setVisibility(View.GONE);
            findViewById(R.id.btnFollow).setVisibility(View.GONE);
        }

        // Real people-going count from booked seats
        ((TextView) findViewById(R.id.tvGoingCount))
                .setText(String.valueOf(bookedSeats));

        // Real rating from reviews of this event
        ReviewData.init(this);
        java.util.List<ReviewData.Review> reviews =
                ReviewData.getReviews(title, isMine);
        if (!reviews.isEmpty()) {
            float sum = 0;
            for (ReviewData.Review review : reviews) sum += review.stars;
            ((TextView) findViewById(R.id.tvRating)).setText(
                    "★ " + String.format(java.util.Locale.US, "%.1f",
                            sum / reviews.size()));
            ((TextView) findViewById(R.id.tvReviewsLink)).setText(
                    " · " + reviews.size() + " reviews ›");
        }

        // Favourite heart
        final TextView btnFavourite = findViewById(R.id.btnFavourite);
        btnFavourite.setText(FavouriteData.isFavourite(this, title) ? "♥" : "♡");
        btnFavourite.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                boolean now = FavouriteData.toggle(EventDetailsActivity.this, title);
                btnFavourite.setText(now ? "♥" : "♡");
                Toast.makeText(EventDetailsActivity.this,
                        now ? "Added to favourites" : "Removed from favourites",
                        Toast.LENGTH_SHORT).show();
            }
        });

        // Share the event on WhatsApp or any other app (free)
        findViewById(R.id.btnShare).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String priceLine = inviteOnly ? "Invite Only"
                        : price == 0 ? "Free entry"
                        : "Ticket: Rs " + String.format("%,d", price) + " per person";
                ShareHelper.shareEvent(EventDetailsActivity.this, title, date,
                        time, venue, priceLine, image, imageUri);
            }
        });

        // Back button
        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Rating row -> Reviews screen
        findViewById(R.id.llRating).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent reviews = new Intent(EventDetailsActivity.this, ReviewsActivity.class);
                reviews.putExtra("title", title);
                reviews.putExtra("isMine", isMine);
                startActivity(reviews);
            }
        });

        // Location row -> open the venue in Google Maps (free, no server)
        findViewById(R.id.llVenue).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (venue == null) return;
                Uri mapsUri = Uri.parse("geo:0,0?q=" + Uri.encode(venue));
                Intent maps = new Intent(Intent.ACTION_VIEW, mapsUri);
                try {
                    startActivity(maps);
                } catch (Exception e) {
                    // No maps app: open Google Maps in the browser
                    Intent browser = new Intent(Intent.ACTION_VIEW, Uri.parse(
                            "https://www.google.com/maps/search/?api=1&query="
                                    + Uri.encode(venue)));
                    startActivity(browser);
                }
            }
        });

        // Follow / Following toggle
        final TextView btnFollow = findViewById(R.id.btnFollow);
        btnFollow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                following = !following;
                btnFollow.setText(following ? "Following" : "Follow");
                Toast.makeText(EventDetailsActivity.this,
                        following ? "You are now following the organiser"
                                : "Unfollowed the organiser",
                        Toast.LENGTH_SHORT).show();
            }
        });

        // Book Now button state: past events and invite-only events
        // cannot be booked.
        final android.widget.Button btnBook = findViewById(R.id.btnBookTicket);
        if (eventEnded) {
            btnBook.setText("Event Ended");
            btnBook.setBackgroundResource(R.drawable.bg_chip_unselected);
            btnBook.setTextColor(getResources().getColor(R.color.text_secondary, null));
        } else if (soldOut) {
            btnBook.setText("Sold Out");
            btnBook.setBackgroundResource(R.drawable.bg_chip_unselected);
            btnBook.setTextColor(getResources().getColor(R.color.text_secondary, null));
        } else if (inviteOnly) {
            btnBook.setText("Invite Only");
            btnBook.setBackgroundResource(R.drawable.bg_chip_unselected);
            btnBook.setTextColor(getResources().getColor(R.color.text_secondary, null));
            tvEventPrice.setText("Invite Only");
        }

        // Book Now -> Booking screen
        btnBook.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (eventEnded) {
                    Toast.makeText(EventDetailsActivity.this,
                            "This event has ended", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (inviteOnly) {
                    Toast.makeText(EventDetailsActivity.this,
                            "This event is invite only", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (soldOut) {
                    Toast.makeText(EventDetailsActivity.this,
                            "All seats are sold out", Toast.LENGTH_SHORT).show();
                    return;
                }
                Intent booking = new Intent(EventDetailsActivity.this, BookingActivity.class);
                booking.putExtra("title", title);
                booking.putExtra("date", date);
                booking.putExtra("time", time);
                booking.putExtra("venue", venue);
                booking.putExtra("price", price);
                booking.putExtra("image", image);
                booking.putExtra("imageUri", imageUri);
                booking.putExtra("seatsLeft", seatsLeft);
                booking.putExtra("bookedSeats", bookedSeats);
                booking.putExtra("remoteId", remoteId);
                startActivity(booking);
            }
        });
    }
}
