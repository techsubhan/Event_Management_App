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
        EventItem event = events.get(position);
        holder.tvRowTitle.setText(event.title);
        holder.tvRowMeta.setText(event.meta);
        holder.imgRowEvent.setImageResource(event.image);

        // Click on a row -> Event Details screen
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                context.startActivity(new Intent(context, EventDetailsActivity.class));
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
