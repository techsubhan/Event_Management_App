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
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.List;

// Adapter for the ticket list on the My Tickets screen.
// Tap or long press a ticket to see its full detail sheet.
public class TicketsAdapter extends RecyclerView.Adapter<TicketsAdapter.ViewHolder> {

    private final Context context;
    private List<Ticket> tickets;

    public TicketsAdapter(Context context, List<Ticket> tickets) {
        this.context = context;
        this.tickets = tickets;
    }

    public void setTickets(List<Ticket> tickets) {
        this.tickets = tickets;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_ticket, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        final Ticket ticket = tickets.get(position);
        if (ticket.imageUri != null) {
            ImageHelper.load(holder.imgTicketEvent, ticket.imageUri, ticket.image);
        } else {
            holder.imgTicketEvent.setImageResource(ticket.image);
        }
        holder.tvTicketNumber.setText("Ticket " + (position + 1));
        holder.tvTicketEventTitle.setText(ticket.eventTitle);
        holder.tvTicketDate.setText(ticket.date);
        holder.tvTicketTime.setText(ticket.time);
        holder.tvTicketVenue.setText(ticket.venue);
        holder.tvBookingId.setText(ticket.bookingId);
        holder.tvTicketSeats.setText(ticket.guests);
        holder.tvTicketStatus.setText(TicketData.isPast(ticket) ? "Attended" : "Confirmed");

        // Real QR code of the booking id
        android.graphics.Bitmap qr = QrCode.make(
                ticket.bookingId + " | " + ticket.eventTitle, 240);
        if (qr != null) {
            holder.imgQrCode.setImageBitmap(qr);
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showTicketSheet(ticket);
            }
        });
        holder.itemView.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                showTicketSheet(ticket);
                return true;
            }
        });
    }

    // Professional ticket detail sheet with QR, Directions and Cancel.
    private void showTicketSheet(final Ticket ticket) {
        final BottomSheetDialog sheet = new BottomSheetDialog(context);
        View sheetView = LayoutInflater.from(context)
                .inflate(R.layout.bottom_sheet_ticket, null);
        sheet.setContentView(sheetView);

        ImageView imgSheetTicket = sheetView.findViewById(R.id.imgSheetTicket);
        if (ticket.imageUri != null) {
            ImageHelper.load(imgSheetTicket, ticket.imageUri, ticket.image);
        } else {
            imgSheetTicket.setImageResource(ticket.image);
        }
        ((TextView) sheetView.findViewById(R.id.tvSheetTicketTitle))
                .setText(ticket.eventTitle);
        ((TextView) sheetView.findViewById(R.id.tvSheetTicketStatus))
                .setText(TicketData.isPast(ticket) ? "Attended" : "Confirmed");
        ((TextView) sheetView.findViewById(R.id.tvSheetTicketDateTime))
                .setText(ticket.date + " · " + ticket.time);
        ((TextView) sheetView.findViewById(R.id.tvSheetTicketVenue))
                .setText(ticket.venue);
        ((TextView) sheetView.findViewById(R.id.tvSheetBookingId))
                .setText(ticket.bookingId);
        ((TextView) sheetView.findViewById(R.id.tvSheetGuests))
                .setText(ticket.guests
                        + (ticket.guestName == null || ticket.guestName.isEmpty()
                                ? "" : "  ·  " + ticket.guestName)
                        + (ticket.seatNumbers == null || ticket.seatNumbers.isEmpty()
                                ? "" : "  ·  Seats " + ticket.seatNumbers));

        android.graphics.Bitmap qr = QrCode.make(
                ticket.bookingId + " | " + ticket.eventTitle, 330);
        if (qr != null) {
            ((ImageView) sheetView.findViewById(R.id.imgSheetQr)).setImageBitmap(qr);
        }

        sheetView.findViewById(R.id.btnSheetDirections)
                .setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Uri mapsUri = Uri.parse("geo:0,0?q=" + Uri.encode(ticket.venue));
                        try {
                            context.startActivity(new Intent(Intent.ACTION_VIEW, mapsUri));
                        } catch (Exception e) {
                            context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(
                                    "https://www.google.com/maps/search/?api=1&query="
                                            + Uri.encode(ticket.venue))));
                        }
                    }
                });

        sheetView.findViewById(R.id.btnSheetShareReceipt)
                .setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        String receipt = "Event Ticket Receipt"
                                + "\n\nEvent: " + ticket.eventTitle
                                + "\nDate: " + ticket.date + " at " + ticket.time
                                + "\nVenue: " + ticket.venue
                                + "\nGuest: " + (ticket.guestName == null
                                        ? "" : ticket.guestName)
                                + "\nSeats: " + (ticket.seatNumbers == null
                                        ? ticket.guests : ticket.seatNumbers)
                                + "\nBooking ID: " + ticket.bookingId;
                        Intent share = new Intent(Intent.ACTION_SEND);
                        share.setType("text/plain");
                        share.putExtra(Intent.EXTRA_TEXT, receipt);
                        context.startActivity(
                                Intent.createChooser(share, "Share receipt"));
                    }
                });

        View btnCancel = sheetView.findViewById(R.id.btnSheetCancelBooking);
        if (TicketData.isPast(ticket)) {
            btnCancel.setVisibility(View.GONE);
        }
        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                TicketData.deleteTicket(ticket);
                tickets.remove(ticket);
                notifyDataSetChanged();
                sheet.dismiss();
                Toast.makeText(context, "Booking cancelled", Toast.LENGTH_SHORT).show();
            }
        });

        sheet.show();
    }

    @Override
    public int getItemCount() {
        return tickets.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgTicketEvent;
        ImageView imgQrCode;
        TextView tvTicketNumber;
        TextView tvTicketEventTitle;
        TextView tvTicketDate;
        TextView tvTicketTime;
        TextView tvTicketVenue;
        TextView tvBookingId;
        TextView tvTicketSeats;
        TextView tvTicketStatus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgTicketEvent = itemView.findViewById(R.id.imgTicketEvent);
            imgQrCode = itemView.findViewById(R.id.imgQrCode);
            tvTicketNumber = itemView.findViewById(R.id.tvTicketNumber);
            tvTicketEventTitle = itemView.findViewById(R.id.tvTicketEventTitle);
            tvTicketDate = itemView.findViewById(R.id.tvTicketDate);
            tvTicketTime = itemView.findViewById(R.id.tvTicketTime);
            tvTicketVenue = itemView.findViewById(R.id.tvTicketVenue);
            tvBookingId = itemView.findViewById(R.id.tvBookingId);
            tvTicketSeats = itemView.findViewById(R.id.tvTicketSeats);
            tvTicketStatus = itemView.findViewById(R.id.tvTicketStatus);
        }
    }
}
