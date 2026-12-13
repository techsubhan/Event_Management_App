package com.example.event_management_app;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.List;

// My Events list: every event card has Edit and Delete buttons.
// Long press opens a professional sheet with Edit, Share and Delete.
public class MyEventsAdapter extends RecyclerView.Adapter<MyEventsAdapter.ViewHolder> {

    private final Context context;
    private List<EventItem> events;
    private final Runnable onChanged;

    public MyEventsAdapter(Context context, List<EventItem> events, Runnable onChanged) {
        this.context = context;
        this.events = events;
        this.onChanged = onChanged;
    }

    public void setEvents(List<EventItem> events) {
        this.events = events;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_my_event, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        final EventItem event = events.get(position);
        if (event.imageUri != null) {
            holder.imgEvent.setImageURI(Uri.parse(event.imageUri));
        } else {
            holder.imgEvent.setImageResource(event.image);
        }
        holder.tvEventDay.setText(event.day());
        holder.tvEventMonth.setText(event.month());
        holder.tvEventTitle.setText(event.title);
        holder.tvEventVenue.setText(event.venue);
        holder.tvEventTime.setText(event.date + " · " + event.time);
        holder.tvEventPrice.setText(event.inviteOnly ? "Invite Only" : event.priceText());
        holder.tvEventCategory.setText(event.category);

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openDetails(event);
            }
        });
        holder.itemView.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                showEventSheet(event);
                return true;
            }
        });
        holder.btnEditEvent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                editEvent(event);
            }
        });
        holder.btnDeleteEvent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmDelete(event);
            }
        });
    }

    private void openDetails(EventItem event) {
        Intent intent = new Intent(context, EventDetailsActivity.class);
        intent.putExtra("title", event.title);
        intent.putExtra("category", event.category);
        intent.putExtra("date", event.date);
        intent.putExtra("time", event.time);
        intent.putExtra("venue", event.venue);
        intent.putExtra("price", event.price);
        intent.putExtra("image", event.image);
        intent.putExtra("imageUri", event.imageUri);
        intent.putExtra("gallery", event.gallery);
        intent.putStringArrayListExtra("imageUris",
                new java.util.ArrayList<>(event.imageUris));
        intent.putExtra("description", event.description);
        intent.putExtra("organiser", event.organiser);
        intent.putExtra("isMine", true);
        intent.putExtra("inviteOnly", event.inviteOnly);
        context.startActivity(intent);
    }

    private void editEvent(EventItem event) {
        Intent intent = new Intent(context, CreateEventActivity.class);
        intent.putExtra("editId", event.id);
        context.startActivity(intent);
    }

    private void shareEvent(EventItem event) {
        String text = event.title + "\n" + event.date + " at " + event.time
                + "\n" + event.venue
                + "\nBook your ticket on EventNest.";
        Intent share = new Intent(Intent.ACTION_SEND);
        share.setType("text/plain");
        share.putExtra(Intent.EXTRA_TEXT, text);
        context.startActivity(Intent.createChooser(share, "Share event"));
    }

    private void confirmDelete(final EventItem event) {
        new AlertDialog.Builder(context)
                .setTitle("Delete event")
                .setMessage("Are you sure you want to delete \"" + event.title + "\"?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    EventData.deleteEvent(event);
                    events.remove(event);
                    notifyDataSetChanged();
                    if (onChanged != null) onChanged.run();
                    Toast.makeText(context, "Event deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showEventSheet(final EventItem event) {
        final BottomSheetDialog sheet = new BottomSheetDialog(context);
        View sheetView = LayoutInflater.from(context)
                .inflate(R.layout.bottom_sheet_my_event, null);
        sheet.setContentView(sheetView);
        ((TextView) sheetView.findViewById(R.id.tvSheetMyEventTitle)).setText(event.title);
        ((TextView) sheetView.findViewById(R.id.tvSheetMyEventMeta))
                .setText(event.date + " · " + event.time + " · " + event.venue);
        sheetView.findViewById(R.id.btnSheetEditEvent)
                .setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        sheet.dismiss();
                        editEvent(event);
                    }
                });
        sheetView.findViewById(R.id.btnSheetShareEvent)
                .setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        sheet.dismiss();
                        shareEvent(event);
                    }
                });
        sheetView.findViewById(R.id.btnSheetDeleteEvent)
                .setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        sheet.dismiss();
                        confirmDelete(event);
                    }
                });
        sheet.show();
    }

    @Override
    public int getItemCount() {
        return events.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgEvent;
        TextView tvEventDay, tvEventMonth, tvEventTitle, tvEventVenue,
                tvEventTime, tvEventPrice, tvEventCategory;
        View btnEditEvent, btnDeleteEvent;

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
            btnEditEvent = itemView.findViewById(R.id.btnEditEvent);
            btnDeleteEvent = itemView.findViewById(R.id.btnDeleteEvent);
        }
    }
}
