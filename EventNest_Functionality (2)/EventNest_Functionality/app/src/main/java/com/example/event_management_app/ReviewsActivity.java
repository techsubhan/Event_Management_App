package com.example.event_management_app;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

// Reviews screen: see reviews of an event and write your own.
public class ReviewsActivity extends AppCompatActivity {

    private int myStars = 5;
    private TextView[] starViews;
    private ReviewsAdapter adapter;
    private String eventTitle;
    private boolean isMine;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ReviewData.init(this);
        setContentView(R.layout.activity_reviews);

        eventTitle = getIntent().getStringExtra("title");
        isMine = getIntent().getBooleanExtra("isMine", false);
        TextView tvTitle = findViewById(R.id.tvReviewsEventTitle);
        if (eventTitle != null) {
            tvTitle.setText(eventTitle);
        }

        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Star picker for writing a review
        starViews = new TextView[]{
                findViewById(R.id.star1), findViewById(R.id.star2),
                findViewById(R.id.star3), findViewById(R.id.star4),
                findViewById(R.id.star5)
        };
        for (int i = 0; i < starViews.length; i++) {
            final int value = i + 1;
            starViews[i].setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    myStars = value;
                    updateStars();
                }
            });
        }
        updateStars();

        if (isMine) {
            ((TextView) findViewById(R.id.tvReviewsRating)).setText("New");
            ((TextView) findViewById(R.id.tvReviewsStars)).setText("☆☆☆☆☆");
        }

        RecyclerView rvReviews = findViewById(R.id.rvReviews);
        rvReviews.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ReviewsAdapter(this, ReviewData.getReviews(eventTitle, isMine));
        rvReviews.setAdapter(adapter);
        updateCount();

        final EditText etReviewText = findViewById(R.id.etReviewText);
        findViewById(R.id.btnPostReview).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String text = etReviewText.getText().toString().trim();
                if (text.isEmpty()) {
                    etReviewText.setError("Please write something");
                    return;
                }
                ReviewData.addReview(eventTitle, myStars, text);
                adapter.setReviews(ReviewData.getReviews(eventTitle, isMine));
                updateCount();
                etReviewText.setText("");
                Toast.makeText(ReviewsActivity.this,
                        "Review posted", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateStars() {
        for (int i = 0; i < starViews.length; i++) {
            starViews[i].setText(i < myStars ? "★" : "☆");
            starViews[i].setTextColor(ContextCompat.getColor(this, R.color.star));
        }
    }

    private void updateCount() {
        TextView tvCount = findViewById(R.id.tvReviewsCount);
        if (isMine) {
            int count = ReviewData.getReviews(eventTitle, true).size();
            tvCount.setText(count == 0 ? "No reviews yet" : count + " reviews");
        } else {
            int userReviews = ReviewData.getReviews(eventTitle, false).size() - 3;
            tvCount.setText((320 + Math.max(0, userReviews)) + " reviews");
        }
    }
}
