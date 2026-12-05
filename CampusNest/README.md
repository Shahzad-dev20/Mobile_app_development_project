# CampusNest 🎓

**CampusNest** is a native Android campus management application built with **Java** and **Material Design Components**. It provides students with a centralized platform to manage academic schedules, course materials, assignments, university notices, and direct communications, featuring local JSON persistence, multi-user authentication, dark/light theme switching, and bilingual localization (English and Urdu).

---

## 🚀 Core Functionality & Modules

### 1. Authentication & Session Management
- **Multi-User Authentication**: Secure sign-in using email/username and password.
- **Account Registration**: Form validation covering required fields, email format validation, password minimum length, and duplicate email prevention.
- **Password Recovery**: Flow for verifying registered emails and resetting account passwords.
- **Persistent Sessions**: Automatic session management (`UserStore`) preserving active login state across app restarts.

### 2. Student Dashboard
- **Time-Aware Greeting**: Automatically displays dynamic morning, afternoon, or evening greetings personalized with the user's name.
- **"Up Next" Schedule Widget**: Highlights the immediate upcoming lecture (*Machine Learning Lecture*), room assignment (*Block B, Room 204*), and time remaining.
- **Live Module Counters**: Real-time item counters for all 5 campus modules that update automatically upon returning to the dashboard.

### 3. Interactive Campus Modules (Courses, Schedule, Assignments, Messages, Notices)
Each module provides full CRUD capabilities backed by local persistence (`DataStore` via `SharedPreferences` and JSON serialization):
- **Dynamic RecyclerView Lists**: Clean card-based layout (`ItemAdapter`) displaying title, description, and metadata/tags.
- **Item Creation**: Floating Action Button (**+**) triggering a validated input dialog (`MaterialAlertDialog`) to add new entries.
- **Swipe-to-Delete with Undo**: `ItemTouchHelper` integration allowing left/right swipe removal with a `Snackbar` **Undo** recovery option.

### 4. App Preferences & Localization
- **Theme Toggling**: One-tap switching between Light and Dark modes (`AppCompatDelegate`).
- **Bilingual Localization**: Instant switching between English and Urdu (`values-ur`) with full Right-To-Left (RTL) support using the Android App Locales API.

---

## 🛠️ Technical Architecture & Tech Stack

- **Programming Language**: Java 11
- **UI Framework**: Android XML Views & Material Components (`com.google.android.material:material:1.14.0`)
- **Layout Management**: ConstraintLayout, CoordinatorLayout, LinearLayout, ScrollView, GridLayout
- **List Components**: RecyclerView, ItemTouchHelper, MaterialCardView, FloatingActionButton
- **Data Persistence**: Local JSON serialization (`JSONArray`, `JSONObject`) stored via `SharedPreferences`
- **Localization**: Android App Locales API (`AppCompatDelegate.setApplicationLocales`)
- **Animations**: Layout animations and property animators for smooth UI transitions
- **Minimum SDK**: API 24 (Android 7.0)
- **Target SDK**: API 37
- **Build System**: Gradle 9.4+ / Android Gradle Plugin 9.4.1

---

## 🔑 Demo Credentials

To test the application immediately without creating a new account:
- **Email**: `student@campusnest.com`
- **Password**: `123456`

---

## 📦 Getting Started & Building

1. **Clone the Repository**:
   ```bash
   git clone https://github.com/Shahzad-dev20/Mobile_app_development_project.git
   ```
2. **Open in Android Studio**:
   Launch Android Studio and open the `CampusNest` directory.
3. **Build and Run**:
   Sync Gradle and click **Run ▶** to deploy the app to an emulator or connected physical device (API 24+).
   Alternatively, build via terminal:
   ```bash
   ./gradlew assembleDebug
   ```

---

## 📄 License

This project is open-source and available under the [MIT License](LICENSE).
