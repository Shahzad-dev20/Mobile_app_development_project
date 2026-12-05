# Mobile App Development Project - Dayora

Welcome to **Dayora**, a native Android application built for task management, note-taking, and focus sessions, developed as part of the Mobile App Development project.

## 👤 Author & Developer

- **Developer**: [Shahzad-dev20](https://github.com/Shahzad-dev20)
- **Repository**: [Mobile_app_development_project](https://github.com/Shahzad-dev20/Mobile_app_development_project)

## 📱 About Dayora

Dayora is a feature-rich, local-first Android productivity app built with Java, XML layouts, and SQLite. It provides a clean, modern Material Design interface to help users manage their daily tasks, notes, and productivity tracking entirely on-device with high security and privacy.

## ✨ Key Features

- **Secure Authentication**: Local account registration and sign-in using salted PBKDF2 password hashes.
- **Task Management**: Create, edit, search, complete, and delete tasks with categories, priorities, due dates/times, and scheduled inexact alarm notifications.
- **Note-Taking**: Create, edit, search, delete, and share notes instantly using the Android share-sheet.
- **Focus Timer**: Dedicated focus/pomodoro timer with saved completed sessions history.
- **Dashboard & Profile**: Comprehensive dashboard overview, customizable profile settings, and theme customization (Light/Dark/System appearance).
- **Data Privacy**: All accounts and user data are stored securely and exclusively in a local SQLite database on the device.

## 🛠️ Tech Stack

- **Language**: Java
- **UI Toolkit**: Android Views, Material Design 3 (XML Layouts)
- **Database**: SQLite (Local Database)
- **Architecture**: Native Android Architecture Components (Activities, Fragments, Adapters, Receivers)
- **Minimum SDK**: API 23 (Android 6.0)
- **Target SDK**: API 35 (Android 15)

## 🚀 Getting Started & Building

1. Clone this repository:
   `ash
   git clone https://github.com/Shahzad-dev20/Mobile_app_development_project.git
   `
2. Open the Dayora folder in **Android Studio**.
3. Let Android Studio sync Gradle and download required build tools.
4. Run the app on an emulator or physical Android device.
5. Alternatively, build via terminal:
   `ash
   cd Dayora
   ./gradlew assembleDebug
   `
   The generated APK will be available at Dayora/app/build/outputs/apk/debug/app-debug.apk.
