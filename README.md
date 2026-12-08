# Android Event Management Application

## 1. Project Overview

EventNest is an Android application developed as part of the Mobile Application Development (MAD) project. The app helps users explore events in Lahore in categories such as Music, Tech, Food, Weddings, and Sports. Users can view event details, see their booked tickets, and create new events.

In Task 1, all screens were designed with XML layouts. In Task 2, Java is connected with the XML screens, so buttons, lists, and navigation are now working.

## 2. Project Information

- **Project Name:** EventNest (Event Management App)
- **Application Type:** Android Application
- **Development Environment:** Android Studio
- **User Interface:** XML Layouts
- **Logic:** Java
- **Operating System:** Linux
- **Submission Branch:** `master`
- **Task Identifier:** `Task_02`
- **GitHub Repository:** https://github.com/techsubhan/Event_Management_App

## 3. Screens

The app has 11 screens:

1. Splash
2. Welcome
3. Sign In
4. Sign Up
5. Forgot Password
6. Dashboard
7. Events List
8. Event Details
9. Create Event
10. My Tickets
11. Profile

## 4. What Java Does in This Task

- All screens are connected with each other using Intents.
- Bottom navigation works on Dashboard, Events, Tickets, and Profile.
- Dashboard shows upcoming events in a list (RecyclerView).
- Events screen shows 20 sample events with photos, dates, places, and prices.
- My Tickets shows booked tickets with QR code. Upcoming and Past tabs work.
- Create Event screen has a category dropdown, date picker, and time picker.
- Sign In password show/hide button works.
- Follow button on Event Details changes to Following.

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

- `app/src/main/java/` — Java activity and adapter classes.
- `app/src/main/res/layout/` — XML files for all screens.
- `app/src/main/res/drawable/` — icons and button backgrounds.
- `app/src/main/res/drawable-nodpi/` — event photos.
- `app/src/main/res/values/` — strings, colors, and themes.
- `app/src/main/AndroidManifest.xml` — all activities are declared here.

## 8. Testing and Verification

The app was tested on a physical Android mobile phone. Testing included:

- App starts with Splash screen and moves to Welcome.
- Sign In opens the Dashboard.
- Bottom navigation opens Events, Tickets, and Profile screens.
- Events list shows all 20 events.
- Event Details opens from Dashboard and Events screens.
- My Tickets tabs (Upcoming / Past) work correctly.
- Create Event date and time pickers work.

## 9. Known Limitations

- Search and category filter are design only in this task. They will work in the functionality task.
- Booking is not saved yet. Book Now opens My Tickets with sample tickets.
- Google Sign In, Edit Profile, and Help & Support will be added in the functionality task.
- Data is sample data. Database will be added in the database task.

## 10. Version Control and Submission

- Task 1 (XML layouts) is tagged as `Task_1`.
- Task 2 (Java with XML) is tagged as `Task_02`.
- Each task has its own release on GitHub.

## 11. Repository

GitHub Repository: https://github.com/techsubhan/Event_Management_App

## 12. Conclusion

In Task 2, Java is connected with the XML screens of EventNest. Navigation, lists, tabs, and pickers are working, and the app is tested on a mobile phone. Search, filter, real booking, and database will be added in the next tasks.
