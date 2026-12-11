
markdown
# Android Event Management Application

## 1. Project Overview

Event is an Android application made for the Mobile Application Development (MAD) project. In this app, users can see events in Lahore in categories like Music, Tech, Food, Weddings, and Sports. Users can open event details, book tickets, see their tickets, and also create their own events.

In Task 1, all screens were designed with XML layouts. In Task 2, Java was connected with the XML screens. In Task 3, full functionality is added, so now the app really works like a proper event booking app.

## 2. Project Information

- **Project Name:** Event (Event Management App)
- **Application Type:** Android Application
- **Development Environment:** Android Studio
- **User Interface:** XML Layouts
- **Logic:** Java
- **Operating System:** Linux
- **Submission Branch:** `master`
- **Task Identifier:** `Task_03`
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

## 4. Functionality in This Task

- Sign In, Sign Up and Forgot Password work with proper checking. Wrong email or short password shows an error. The eye button shows and hides the password.
- Dashboard shows the featured event and upcoming events. Past events do not come in the upcoming list.
- Events screen has live search. Category chips (Music, Tech, Food, Weddings, Sports) filter the events. The filter button opens price and sorting options.
- Event Details shows photos (swipe to see more), date, time, place, price and reviews. Tapping the place opens Google Maps. The share button sends event details on WhatsApp.
- Booking screen lets the user select seats and payment method (JazzCash, Easypaisa, Bank Account, or Pay at Venue). Free events do not ask for payment.
- After booking, a confirmation message shows and a notification comes on the phone.
- My Tickets shows booked tickets with a real QR code. Upcoming and Past tabs work on date. Tapping a ticket shows full details and a cancel booking option.
- Create Event lets the user add title, category, date, time, place, price, description and up to 5 photos. There is also an Invite Only option for private events like weddings.
- My Events shows the events created by the user. Events can be edited or deleted from here.
- Past events and Invite Only events cannot be booked.
- Profile shows real numbers of joined and hosted events. Edit Profile and Payment Methods can be changed and saved.
- All bookings and created events are saved on the phone, so they stay even after closing the app.

## 5. Development Requirements

- Android Studio
- Android SDK components required by the project
- Gradle build system and project dependencies
- Android Emulator or a compatible Android device

An internet connection may be required during the first Gradle synchronization to download dependencies.

## 6. Project Setup and Execution

1. Open Android Studio.
2. Select **Open** from the welcome screen or File menu.
3. Select the project root folder containing `settings.gradle.kts`.
4. Wait for Gradle Sync to complete.
5. Start an Android Virtual Device from **Tools → Device Manager**, or connect a mobile phone with USB debugging on.
6. Click **Run** to build, install, and launch the application.

## 7. Project Structure

- `app/src/main/java/` — Java activity, adapter and data classes.
- `app/src/main/res/layout/` — XML files for all screens.
- `app/src/main/res/drawable/` — icons and button backgrounds.
- `app/src/main/res/drawable-nodpi/` — event photos.
- `app/src/main/res/values/` — strings, colors, and themes.
- `app/src/main/AndroidManifest.xml` — all activities are declared here.

## 8. Testing and Verification

The app was tested on a physical Android mobile phone. Testing included:

- App starts with Splash screen and moves to Welcome.
- Sign In and Sign Up work with checking, and the password eye button works.
- Search, category chips and filter work on the Events screen.
- Booking a ticket shows confirmation, notification and QR code ticket.
- Free event booking does not ask for payment method.
- Past event shows "Event Ended" and cannot be booked.
- Creating an event with photos works, and the event comes in Events and My Events.
- Edit and delete of my events work.
- Bookings and created events stay saved after restarting the app.
- Back buttons, bottom navigation and share on WhatsApp work.

## 9. Known Limitations

- Payment is only a demo flow. No real money is transferred. Real JazzCash or Easypaisa payment needs a business account and a server.
- Google Sign In needs Google setup, so for now sign in works with email and password.
- Data is saved on one phone only. Online database will be added in the database task, so that all users can see each other's events.

## 10. Version Control and Submission

- Task 1 (XML layouts) is tagged as `Task_1`.
- Task 2 (Java with XML) is tagged as `Task_02`.
- Task 3 (Functionality) is tagged as `Task_03`.
- Each task has its own release on GitHub.

## 11. Repository

GitHub Repository: https://github.com/techsubhan/Event_Management_App

## 12. Conclusion

In Task 3, full functionality is added in the Event app. Now users can search events, book tickets with QR code, create their own events, and manage their profile. The app is tested on a mobile phone. Online database will be added in the next task.
