package com.example.event_management_app;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

// Adapter for the Upcoming Events list on the Dashboard.
// Each row uses the item_event_row layout.
public class UpcomingEventsAdapter extends RecyclerView.Adapter<UpcomingEventsAdapter.ViewHolder> {

    private final Context context;
    private final List<EventItem> events;

    public UpcomingEventsAdapter(Context context, List<EventItem> events) {
        this.context = context;
        this.events = events;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_event_row, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        final EventItem event = events.get(position);
        holder.tvRowTitle.setText(event.title);
        holder.tvRowMeta.setText(event.date + " · " + event.venue);
        if (event.imageUri != null) {
            ImageHelper.load(holder.imgRowEvent, event.imageUri, event.image);
        } else {
            holder.imgRowEvent.setImageResource(event.image);
        }

        // Click on a row -> Event Details screen
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, EventDetailsActivity.class);
                intent.putExtra("title", event.title);
                intent.putExtra("category", event.category);
                intent.putExtra("date", event.date);
                intent.putExtra("time", event.time);
                intent.putExtra("venue", event.venue);
                intent.putExtra("price", event.price);
                intent.putExtra("totalSeats", event.totalSeats);
                intent.putExtra("bookedSeats", event.bookedSeats);
                intent.putExtra("remoteId", event.remoteId);
                intent.putExtra("image", event.image);
                intent.putExtra("imageUri", event.imageUri);
                intent.putExtra("gallery", event.gallery);
                intent.putStringArrayListExtra("imageUris",
                        new java.util.ArrayList<>(event.imageUris));
                intent.putExtra("description", event.description);
                intent.putExtra("organiser", event.organiser);
                intent.putExtra("isMine", event.isMine);
                intent.putExtra("inviteOnly", event.inviteOnly);
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return events.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgRowEvent;
        TextView tvRowTitle;
        TextView tvRowMeta;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgRowEvent = itemView.findViewById(R.id.imgRowEvent);
            tvRowTitle = itemView.findViewById(R.id.tvRowTitle);
            tvRowMeta = itemView.findViewById(R.id.tvRowMeta);
        }
    }
}
