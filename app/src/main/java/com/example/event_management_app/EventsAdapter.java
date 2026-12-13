package com.example.event_management_app;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

// Shows event cards in the Events list.
public class EventsAdapter extends RecyclerView.Adapter<EventsAdapter.ViewHolder> {

    private final Context context;
    private List<EventItem> events;

    // Optional: long press on a card (used in My Events for edit/delete)
    public interface OnItemLongClick {
        void onLongClick(EventItem event);
    }

    private OnItemLongClick longClickListener;

    public void setOnItemLongClick(OnItemLongClick listener) {
        this.longClickListener = listener;
    }

    public EventsAdapter(Context context, List<EventItem> events) {
        this.context = context;
        this.events = events;
    }

    // Change the list, for example after search or filter.
    public void setEvents(List<EventItem> events) {
        this.events = events;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_event, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        final EventItem event = events.get(position);

        if (event.imageUri != null) {
            ImageHelper.load(holder.imgEvent, event.imageUri, event.image);
        } else {
            holder.imgEvent.setImageResource(event.image);
        }
        holder.tvEventDay.setText(event.day());
        holder.tvEventMonth.setText(event.month());
        holder.tvEventTitle.setText(event.title);
        holder.tvEventVenue.setText(event.venue);
        holder.tvEventTime.setText(event.date + " · " + event.time);
        holder.tvEventPrice.setText(event.priceText());
        holder.tvEventCategory.setText(event.category);

        // Click on a card -> Event Details screen with this event's data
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

        holder.itemView.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                if (longClickListener != null) {
                    longClickListener.onLongClick(event);
                    return true;
                }
                return false;
            }
        });
    }

    @Override
    public int getItemCount() {
        return events.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        ImageView imgEvent;
        TextView tvEventDay;
        TextView tvEventMonth;
        TextView tvEventTitle;
        TextView tvEventVenue;
        TextView tvEventTime;
        TextView tvEventPrice;
        TextView tvEventCategory;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgEvent = itemView.findViewById(R.id.imgEvent);
            tvEventDay = itemView.findViewById(R.id.tvEventDay);
            tvEventMonth = itemView.findViewById(R.id.tvEventMonth);
            tvEventTitle = itemView.findViewById(R.id.tvEventTitle);
            tvEventVenue = itemView.findViewById(R.id.tvEventVenue);
            tvEventTime = itemView.findViewById(R.id.tvEventTime);
            tvEventPrice = itemView.findViewById(R.id.tvEventPrice);
            tvEventCategory = itemView.findViewById(R.id.tvEventCategory);
        }
    }
}
