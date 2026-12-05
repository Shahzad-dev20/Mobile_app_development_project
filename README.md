# Mobile App Development Project 📱

This repository contains native Android mobile applications developed with Java and Material Design 3 as part of the Mobile App Development curriculum.

---

## 📂 Projects Overview

### 1. Dayora (`/Dayora`)
A native Android productivity application designed for task management, note-taking, and focus sessions.
- **Core Features**:
  - Secure local account authentication using PBKDF2 password hashing.
  - Task management with categories, priorities, due dates, and scheduled inexact alarm notifications.
  - Note-taking with search and native Android share-sheet integration.
  - Pomodoro focus timer with session history tracking.
  - Local persistence via SQLite database.

### 2. CampusNest (`/CampusNest`)
A native Android campus management application providing students with academic scheduling, course tracking, assignment management, notices, and university communications.
- **Core Features**:
  - Multi-user authentication and persistent session management (`UserStore`).
  - Student dashboard with time-aware greetings, "Up next" schedule widget, and live module counters.
  - 5 interactive campus modules (Courses, Schedule, Assignments, Messages, Notices) featuring RecyclerView lists, dialog creation, and swipe-to-delete with undo functionality (`ItemTouchHelper`, `Snackbar`).
  - Local JSON persistence via `SharedPreferences`.
  - Bilingual localization supporting English and Urdu (`values-ur`) with RTL support using the Android App Locales API (`AppCompatDelegate`).
  - Dark and Light theme switching.

---

## 🛠️ Common Tech Stack

- **Programming Language**: Java 11
- **UI Framework**: Android XML Views & Material Design Components (Material 3)
- **Architecture**: Native Android Activities, Fragments, Adapters, and Services
- **Minimum SDK**: API 24 (Android 7.0)
- **Target SDK**: API 37
- **Build System**: Gradle / Android Gradle Plugin

---

## 👤 Author & Developer

- **Developer**: Ahmed Shahzad
- **Repository**: [Mobile_app_development_project](https://github.com/Shahzad-dev20/Mobile_app_development_project)

---

## 🚀 Getting Started

1. **Clone the Repository**:
   ```bash
   git clone https://github.com/Shahzad-dev20/Mobile_app_development_project.git
   ```
2. **Open in Android Studio**:
   Open either the `Dayora` or `CampusNest` directory in Android Studio.
3. **Build and Run**:
   Sync Gradle and run the project on an emulator or physical device.
