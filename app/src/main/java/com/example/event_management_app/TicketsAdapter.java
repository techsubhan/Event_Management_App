package com.example.event_management_app;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

// Adapter for the ticket list on the My Tickets screen.
// Each ticket uses the item_ticket layout.
public class TicketsAdapter extends RecyclerView.Adapter<TicketsAdapter.ViewHolder> {

    private final Context context;
    private final List<Ticket> tickets;

    public TicketsAdapter(Context context, List<Ticket> tickets) {
        this.context = context;
        this.tickets = tickets;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_ticket, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Ticket ticket = tickets.get(position);
        holder.imgTicketEvent.setImageResource(ticket.image);
        holder.tvTicketEventTitle.setText(ticket.eventTitle);
        holder.tvTicketDate.setText(ticket.date);
        holder.tvTicketTime.setText(ticket.time);
        holder.tvTicketVenue.setText(ticket.venue);
        holder.tvBookingId.setText(ticket.bookingId);
        holder.tvTicketSeats.setText(ticket.guests);
    }

    @Override
    public int getItemCount() {
        return tickets.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgTicketEvent;
        TextView tvTicketEventTitle;
        TextView tvTicketDate;
        TextView tvTicketTime;
        TextView tvTicketVenue;
        TextView tvBookingId;
        TextView tvTicketSeats;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgTicketEvent = itemView.findViewById(R.id.imgTicketEvent);
            tvTicketEventTitle = itemView.findViewById(R.id.tvTicketEventTitle);
            tvTicketDate = itemView.findViewById(R.id.tvTicketDate);
            tvTicketTime = itemView.findViewById(R.id.tvTicketTime);
            tvTicketVenue = itemView.findViewById(R.id.tvTicketVenue);
            tvBookingId = itemView.findViewById(R.id.tvBookingId);
            tvTicketSeats = itemView.findViewById(R.id.tvTicketSeats);
        }
    }
}
