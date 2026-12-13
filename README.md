# Android Event Management Application

## 1. Project Overview

Event is an Android application made for the Mobile Application Development (MAD) project. In this app, users can see events in Lahore in categories like Music, Tech, Food, and Sports. Users can open event details, book tickets, see their tickets, and also create their own events.

In Task 1, all screens were designed with XML layouts. In Task 2, Java was connected with the XML screens. In Task 3, full functionality was added. In Task 4, an online database (Firebase) is added, so now all users can see each other's events.

## 2. Project Information

- **Project Name:** Event (Event Management App)
- **Application Type:** Android Application
- **Development Environment:** Android Studio
- **User Interface:** XML Layouts
- **Logic:** Java
- **Database:** Firebase Authentication and Cloud Firestore
- **Operating System:** Linux
- **Submission Branch:** `master`
- **Task Identifier:** `Task_04`
- **GitHub Repository:** https://github.com/techsubhan/Event_Management_App

## 3. Screens

The app has these screens:

1. Splash
2. Welcome
3. Sign In
4. Sign Up
5. Forgot Password
6. Dashboard (Home)
7. Events List
8. Event Details
9. Reviews
10. Booking
11. Create Event
12. My Events
13. My Tickets
14. Profile
15. Edit Profile
16. Payment Methods
17. Help & Support
18. Scan Ticket QR

## 4. Database in This Task

- Firebase Authentication is used for real Sign Up, Sign In and Forgot Password. Passwords are kept safe by Google, the app does not store any password.
- If an account already exists on an email, the app tells the user to sign in directly.
- Cloud Firestore is used as the online database.
- Events created by any user are saved online and shown to all users.
- Tickets are private. Every user can see only his own tickets.
- Security rules protect the data. Only the owner can edit or delete his event. No user can see or change another user's tickets.
- Event photos are compressed and saved with the event, so other users also see the photo.
- If the internet is off, the app still shows the data saved on the phone.

## 5. Functionality

- Sign In, Sign Up and Forgot Password work with proper checking. Wrong email or short password shows an error. The eye button shows and hides the password. Password strength bars fill as the password gets better.
- Dashboard shows the featured event and upcoming events. Past events do not come in the upcoming list.
- Events screen has live search. Category chips (Music, Tech, Food, Sports, Favourites) filter the events. The filter button opens price and sorting options.
- Event Details shows photos (swipe to see more), date, time, place, price and reviews. Rating comes from real reviews. People going shows the real booked seats. Tapping the place opens Google Maps. The share button sends the event photo and details on WhatsApp. The heart button saves the event in favourites.
- Every event has a total seats limit. When seats finish, the event shows Sold Out and booking stops.
- Booking screen lets the user write guest name, select seats and payment method (JazzCash, Easypaisa, Bank Account, or Pay at Venue). Free events do not ask for payment. Seat numbers like A1, A2 are given on the ticket.
- After booking, a confirmation message shows and a notification comes on the phone. A reminder notification also comes one day before the event.
- My Tickets shows booked tickets with a real QR code, guest name and seat numbers. Upcoming and Past tabs work on date. Tapping a ticket shows full details, share receipt and a cancel booking option.
- Create Event lets the user add title, category, date, time, place, price, total seats, description and up to 5 photos. There is also an Invite Only option for private events.
- My Events shows the events created by the user. Events can be edited or deleted from here. The organiser can also see the attendees list with guest names and seat numbers.
- The organiser can scan a guest's ticket QR code. After scanning, a receipt shows and the guest is marked checked in.
- Past events, Invite Only events and Sold Out events cannot be booked.
- Profile shows real numbers of joined and hosted events. Profile photo, Edit Profile and Payment Methods can be changed and saved.

## 6. Development Requirements

- Android Studio
- Android SDK components required by the project
- Gradle build system and project dependencies
- Android Emulator or a compatible Android device
- Internet connection for Firebase database

An internet connection may be required during the first Gradle synchronization to download dependencies.

## 7. Project Setup and Execution

1. Open Android Studio.
2. Select **Open** from the welcome screen or File menu.
3. Select the project root folder containing `settings.gradle.kts`.
4. Wait for Gradle Sync to complete.
5. Start an Android Virtual Device from **Tools → Device Manager**, or connect a mobile phone with USB debugging on.
6. Click **Run** to build, install, and launch the application.

## 8. Project Structure

- `app/src/main/java/` — Java activity, adapter and data classes.
- `app/src/main/res/layout/` — XML files for all screens.
- `app/src/main/res/drawable/` — icons and button backgrounds.
- `app/src/main/res/drawable-nodpi/` — event photos.
- `app/src/main/res/values/` — strings, colors, and themes.
- `app/src/main/AndroidManifest.xml` — all activities are declared here.
- `app/google-services.json` — Firebase project connection file.

## 9. Testing and Verification

The app was tested on a physical Android mobile phone. Testing included:

- App starts with Splash screen and moves to Welcome.
- Sign Up creates a real account in Firebase. Sign In and Forgot Password work.
- Signing up again with the same email shows the account already exists message.
- An event created from one account is shown in another account.
- Tickets of one user are not shown to another user.
- Search, category chips, favourites and filter work on the Events screen.
- Booking a ticket shows confirmation, notification, seat numbers and QR code ticket.
- Free event booking does not ask for payment method.
- Past event shows "Event Ended" and cannot be booked. Sold Out event cannot be booked.
- Creating an event with photos works, and the event comes in Events and My Events.
- Attendees list shows the guests who booked the event.
- Scanning a ticket QR code verifies the ticket and shows the receipt.
- Edit and delete of my events work.
- Bookings and created events stay saved after restarting the app.
- Back buttons, bottom navigation and share on WhatsApp work.

## 10. Known Limitations

- Payment is only a demo flow. No real money is transferred. Real JazzCash or Easypaisa payment needs a business account and a server.
- Google Sign In needs Google setup, so for now sign in works with email and password.
- Firebase free plan is used, so event photos are compressed to a small size before saving online.

## 11. Version Control and Submission

- Task 1 (XML layouts) is tagged as `Task_1`.
- Task 2 (Java with XML) is tagged as `Task_02`.
- Task 3 (Functionality) is tagged as `Task_03`.
- Task 4 (Database) is tagged as `Task_04`.
- Each task has its own release on GitHub.

## 12. Repository

GitHub Repository: https://github.com/techsubhan/Event_Management_App

## 13. Conclusion

In Task 4, the Firebase online database is added in the Event app. Now users have real accounts, events are shared with all users, tickets are private, and the organiser can see attendees and scan ticket QR codes. The app is tested on a mobile phone.
