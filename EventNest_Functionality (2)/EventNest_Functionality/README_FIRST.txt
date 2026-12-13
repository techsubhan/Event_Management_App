EventNest - Functionality Update
================================

Design, colours, icons and bottom navigation are the same as before.
Only functionality is added/fixed:

1. Home: search bar removed, tagline added.
2. Back arrows work with a bigger tap area on every screen.
3. Create Event: selected photos show immediately with thumbnails.
   Invite Only option added (only invited people, no booking).
4. New event created by you shows no fake reviews / people going.
5. Past events cannot be booked (Event Ended).
6. Booking: payment method select - JazzCash, Easypaisa,
   Bank Account, Pay at Venue. Professional confirmation sheet
   and professional phone notification.
7. Profile -> Payment Methods: add/change payment method.
8. My Tickets: tap or long press opens professional ticket sheet
   with QR, Directions and Cancel Booking. Past = Attended.
9. My Events: Edit/Delete buttons on every card, long press
   opens professional sheet with Edit, Share, Delete.
10. Share event on WhatsApp from Event Details.
11. Book Now button colour fixed, organiser initials fixed,
    no Follow button on your own event.
12. Bookings and your events are saved in the phone.

QR code line (only if not added before):
In app/build.gradle.kts inside dependencies { } add:
    implementation("com.google.zxing:core:3.5.3")
Then Sync Now.

How to add:
1. Copy the "app" folder from here.
2. Paste inside your project folder (Event_Management_App_XMl).
3. Press Replace / Merge / Replace All.
4. Sync if needed, then Run.
