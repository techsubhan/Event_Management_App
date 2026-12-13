package com.example.event_management_app;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

// Shows reviews in a list.
public class ReviewsAdapter extends RecyclerView.Adapter<ReviewsAdapter.ReviewHolder> {

    private final Context context;
    private List<ReviewData.Review> reviews;

    public ReviewsAdapter(Context context, List<ReviewData.Review> reviews) {
        this.context = context;
        this.reviews = reviews;
    }

    public void setReviews(List<ReviewData.Review> reviews) {
        this.reviews = reviews;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ReviewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_review, parent, false);
        return new ReviewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReviewHolder holder, int position) {
        ReviewData.Review review = reviews.get(position);
        holder.tvReviewerName.setText(review.name);
        StringBuilder stars = new StringBuilder();
        for (int i = 1; i <= 5; i++) {
            stars.append(i <= review.stars ? "★" : "☆");
        }
        holder.tvReviewStars.setText(stars.toString());
        holder.tvReviewText.setText(review.text);
    }

    @Override
    public int getItemCount() {
        return reviews.size();
    }

    static class ReviewHolder extends RecyclerView.ViewHolder {
        TextView tvReviewerName, tvReviewStars, tvReviewText;

        ReviewHolder(View itemView) {
            super(itemView);
            tvReviewerName = itemView.findViewById(R.id.tvReviewerName);
            tvReviewStars = itemView.findViewById(R.id.tvReviewStars);
            tvReviewText = itemView.findViewById(R.id.tvReviewText);
        }
    }
}
