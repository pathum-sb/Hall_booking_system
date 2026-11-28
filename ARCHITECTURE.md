# Lab & Lecture Hall Reservation System — Finalized Project Architecture

## 1. Project Overview

Develop a native Android application that allows university students and lecturers to register, log in, view lecture and laboratory schedules, filter schedules, and check reservation details. The application must be functional, responsive, maintainable, and tailored to the undergraduate assignment rubric (UI adherence, functionality, OOP/code quality, innovation via calendar & notifications, unit test bonus, and deliverables).

* **Development Time Limit:** 3 hours (180 minutes)
* **Top Priorities:** Working end-to-end functionality, visual adherence to the assignment UI mockups, clean MVVM/OOP code quality, passing unit tests, and a verified debug APK.



---

## 2. Technology Stack

| Component | Technology |
| --- | --- |
| **Platform** | Native Android |
| **IDE** | Android Studio |
| **Language** | Kotlin |
| **UI Framework** | Jetpack Compose |
| **Design System** | Material 3 |
| **Architecture** | Lightweight MVVM + Repository |
| **Database** | SQLite (`SQLiteOpenHelper`) |
| **Navigation** | Jetpack Navigation Compose |
| **State Management** | `ViewModel` + `StateFlow` |
| **Async Operations** | Kotlin Coroutines (`Dispatchers.IO`, `viewModelScope`) |
| **Session Management** | `SharedPreferences` |
| **Authentication** | Local SQLite Authentication (PBKDF2) |
| **Unit Testing** | JUnit 4 (Pure JVM) |
| **Build System** | Gradle Kotlin DSL |
| **Minimum SDK** | API 26 (Android 8.0) |

Use compatible dependency versions based on the existing Android Studio project configuration.

---

## 3. Architectural Pattern

Use a lightweight Model-View-ViewModel (MVVM) architecture with a Repository layer.

* **Data Flow:** `UI Screen → ViewModel → Repository → SQLite Database`
* **Response Flow:** `SQLite Database → Repository → ViewModel StateFlow → UI Screen`

**Presentation Layer**

* Contains Jetpack Compose screens and reusable UI components.
* Observes immutable UI state via `collectAsStateWithLifecycle()`.
* Sends user intents to ViewModels and handles screen navigation.
* Must never execute database queries or contain authentication/business logic.

**ViewModel Layer**

* Manages screen state, input validation, and user interactions.
* Exposes immutable `StateFlow` objects to the UI.
* Executes async calls inside `viewModelScope` and manages loading, success, and error states.

**Repository Layer**

* Mediates between ViewModels and `DatabaseHelper`.
* Runs all SQLite I/O on `Dispatchers.IO`.
* Maps database `Cursor` rows to immutable Kotlin data models before returning.

**Database Layer**

* Uses `SQLiteOpenHelper` to create tables, manage schema versions, and seed idempotent demo data.
* Executes parameterized queries and uses `ContentValues`.

---

## 4. Project Directory Structure

Preserve the existing package name if the project is already initialized with a different package.

```text
app/
├── src/
│   ├── main/
│   │   ├── java/com/example/hallreservation/
│   │   │   ├── MainActivity.kt
│   │   │   ├── HallReservationApp.kt
│   │   │   │
│   │   │   ├── data/
│   │   │   │   ├── local/
│   │   │   │   │   ├── DatabaseHelper.kt
│   │   │   │   │   ├── DatabaseContract.kt
│   │   │   │   │   └── SeedData.kt
│   │   │   │   ├── repository/
│   │   │   │   │   ├── AuthRepository.kt
│   │   │   │   │   └── ScheduleRepository.kt
│   │   │   │   └── session/
│   │   │   │       └── SessionManager.kt
│   │   │   │
│   │   │   ├── model/
│   │   │   │   ├── User.kt
│   │   │   │   ├── UserRole.kt
│   │   │   │   ├── Schedule.kt
│   │   │   │   ├── SessionType.kt
│   │   │   │   └── ReservationStatus.kt
│   │   │   │
│   │   │   ├── navigation/
│   │   │   │   ├── AppNavigation.kt
│   │   │   │   └── Screen.kt
│   │   │   │
│   │   │   ├── viewmodel/
│   │   │   │   ├── AuthViewModel.kt
│   │   │   │   ├── AuthUiState.kt
│   │   │   │   ├── ScheduleViewModel.kt
│   │   │   │   ├── ScheduleUiState.kt
│   │   │   │   └── AppViewModelFactory.kt
│   │   │   │
│   │   │   ├── ui/
│   │   │   │   ├── screens/
│   │   │   │   │   ├── WelcomeScreen.kt
│   │   │   │   │   ├── LoginScreen.kt
│   │   │   │   │   ├── RegisterScreen.kt
│   │   │   │   │   ├── DashboardScreen.kt
│   │   │   │   │   ├── ReservationDetailsScreen.kt
│   │   │   │   │   ├── ScheduleScreen.kt
│   │   │   │   │   ├── CalendarScreen.kt
│   │   │   │   │   └── SettingsScreen.kt
│   │   │   │   ├── components/
│   │   │   │   │   ├── PrimaryButton.kt
│   │   │   │   │   ├── AppTextField.kt
│   │   │   │   │   ├── PasswordTextField.kt
│   │   │   │   │   ├── ScheduleCard.kt
│   │   │   │   │   ├── CourseDropdown.kt
│   │   │   │   │   ├── NotificationsDialog.kt
│   │   │   │   │   ├── BottomNavigationBar.kt
│   │   │   │   │   ├── LoadingIndicator.kt
│   │   │   │   │   └── EmptyState.kt
│   │   │   │   └── theme/
│   │   │   │       ├── Color.kt
│   │   │   │       ├── Theme.kt
│   │   │   │       └── Type.kt
│   │   │   │
│   │   │   └── util/
│   │   │       ├── ValidationUtils.kt
│   │   │       ├── PasswordUtils.kt
│   │   │       └── DateTimeUtils.kt
│   │   │
│   │   ├── res/
│   │   │   ├── drawable/
│   │   │   ├── mipmap/
│   │   │   └── values/
│   │   └── AndroidManifest.xml
│   │
│   └── test/
│       └── java/com/example/hallreservation/
│           ├── ValidationUtilsTest.kt
│           └── PasswordUtilsTest.kt
│
├── build.gradle.kts
└── proguard-rules.pro

```

---

## 5. Database Architecture

* **Database Name:** `hall_reservation.db`
* **Database Version:** `1`

### 5.1 Users Table

```sql
CREATE TABLE users (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id TEXT NOT NULL UNIQUE,
    name TEXT NOT NULL,
    password_hash TEXT NOT NULL,
    password_salt TEXT NOT NULL,
    role TEXT NOT NULL CHECK (role IN ('STUDENT', 'LECTURER')),
    created_at TEXT NOT NULL
);

```

### 5.2 Schedules Table

```sql
CREATE TABLE schedules (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    subject TEXT NOT NULL,
    course TEXT NOT NULL,
    lecturer TEXT NOT NULL,
    date TEXT NOT NULL,
    start_time TEXT NOT NULL,
    end_time TEXT NOT NULL,
    hall TEXT NOT NULL,
    academic_year INTEGER NOT NULL CHECK (academic_year BETWEEN 1 AND 4),
    type TEXT NOT NULL CHECK (type IN ('LECTURE', 'LAB')),
    status TEXT NOT NULL DEFAULT 'CONFIRMED'
        CHECK (status IN ('CONFIRMED', 'PENDING', 'CANCELLED')),
    description TEXT
);

CREATE INDEX idx_schedule_date_course ON schedules(date, course);

```

### 5.3 Database & Security Rules

* Normalize User IDs (trim + uppercase) consistently before saving and querying.
* Never store plaintext passwords. Use `PBKDF2WithHmacSHA256` with a unique cryptographically random 16-byte salt per user.
* **JVM Unit-Test Compatibility:** Encode and decode hashes/salts using `java.util.Base64` (natively supported on API 26+ and standard JVM)—do **not** use `android.util.Base64`, which fails pure JUnit tests with `Method not mocked`.
* Use parameterized SQL queries and `ContentValues`; always close `Cursor` instances via Kotlin `.use { }`.
* Store dates as ISO `YYYY-MM-DD` and times as 24-hour `HH:mm`. Format for display (e.g., `8:00 AM - 10:00 AM`, `1st Year`, `JUNE / 10 / 2024`) inside `DateTimeUtils.kt`.
* Seed demo accounts and schedules idempotently (check record existence before inserting) so restarts preserve user-registered accounts.
* Never execute database queries on the main UI thread.

---

## 6. Data Models

```kotlin
enum class UserRole {
    STUDENT,
    LECTURER
}

enum class SessionType {
    LECTURE,
    LAB
}

enum class ReservationStatus {
    CONFIRMED,
    PENDING,
    CANCELLED
}

data class User(
    val id: Long = 0,
    val userId: String,
    val name: String,
    val role: UserRole,
    val createdAt: String
)

data class Schedule(
    val id: Long = 0,
    val subject: String,
    val course: String,
    val lecturer: String,
    val date: String,
    val startTime: String,
    val endTime: String,
    val hall: String,
    val academicYear: Int,
    val type: SessionType,
    val status: ReservationStatus,
    val description: String? = null
)

```

Password hashes and salts remain strictly internal to `AuthRepository` and are never exposed to ViewModels or UI screens. Both `STUDENT` and `LECTURER` roles access the same schedule dashboard.

---

## 7. Repository Layer

### 7.1 `AuthRepository`

```kotlin
suspend fun register(name: String, userId: String, password: String, role: UserRole): Result<User>
suspend fun login(userId: String, password: String): Result<User>
suspend fun getUserById(id: Long): User?
suspend fun isUserIdTaken(userId: String): Boolean

```

### 7.2 `ScheduleRepository`

```kotlin
suspend fun getAllSchedules(): List<Schedule>
suspend fun getSchedulesByDate(date: String): List<Schedule>
suspend fun getSchedulesByCourse(course: String): List<Schedule>
suspend fun getSchedulesByDateAndCourse(date: String, course: String): List<Schedule>
suspend fun getConfirmedSchedulesByDate(date: String): List<Schedule>
suspend fun getScheduleById(id: Long): Schedule?
suspend fun getCourses(): List<String>

```

All list queries must sort by `date ASC, start_time ASC`.

---

## 8. ViewModel & UI State Architecture

### 8.1 `AuthViewModel` & `AuthUiState`

Manages login/registration forms, validation, authentication execution, Remember Me session restoration, and logout.

```kotlin
data class AuthUiState(
    val currentUser: User? = null,
    val isLoading: Boolean = false,
    val isInitializing: Boolean = true,
    val errorMessage: String? = null,
    val registrationSuccess: Boolean = false
)

```

### 8.2 `ScheduleViewModel` & `ScheduleUiState`

Manages schedule loading, course/date filtering, today's confirmed notifications list, and individual reservation detail retrieval.

```kotlin
data class ScheduleUiState(
    val schedules: List<Schedule> = emptyList(),
    val todayNotifications: List<Schedule> = emptyList(),
    val courses: List<String> = emptyList(),
    val selectedCourse: String = "All Courses",
    val selectedDate: String = "",
    val selectedSchedule: Schedule? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

```

---

## 9. Manual Dependency Management

Initialize singletons inside `HallReservationApp` (`Application` subclass) using application context:

* `DatabaseHelper`
* `AuthRepository`
* `ScheduleRepository`
* `SessionManager`

Provide dependencies to ViewModels through `AppViewModelFactory`. Do **not** add Hilt, Dagger, or Koin.

---

## 10. Navigation Architecture

Single `MainActivity` using Jetpack Navigation Compose.

| Screen | Route | Bottom Nav Visible |
| --- | --- | --- |
| Welcome | `welcome` | No |
| Login | `login` | No |
| Registration | `register` | No |
| Dashboard | `dashboard` | Yes |
| Reservation Details | `reservation/{scheduleId}` | No |
| All Schedules | `schedules` | Yes |
| Calendar | `calendar` | Yes |
| Settings | `settings` | Yes |

**Navigation Rules**

* On launch, check `SessionManager`: valid persisted session routes to `dashboard`; otherwise route to `welcome`.
* Unauthenticated users cannot navigate to protected routes.
* Successful login pops the entire auth back stack (`welcome`, `login`, `register`).
* Successful registration navigates to `login` and clears `registrationSuccess`.
* Logout clears `SessionManager`, clears `AuthUiState.currentUser`, clears the entire back stack, and routes to `welcome`.
* Bottom navigation tabs use `launchSingleTop = true` to prevent duplicate back-stack destinations.

---

## 11. Functional & Mockup-Aligned Screen Specifications

### 11.1 Welcome Screen

* Light background (`#FFFFFF`).
* Local vector/drawable university or lecture hall illustration.
* Bold centered uppercase title: `LAB & LECTURE HALL RESERVATION SYSTEM`.
* Two full-width teal buttons: `LOGIN` and `REGISTER`.



### 11.2 Login Screen

* Light background (`#FFFFFF`) with bold `LOGIN` heading.
* Clean rounded container/card holding labeled `User ID` and `Password` (with visibility toggle) inputs, a full-width teal `Sign In` button, and a bottom horizontal `Row` containing underlined `Forgot password?` on the left and a teal `Remember Me` checkbox on the right (use correct spelling **"Remember Me"**, fixing the mockup typo).


* Tapping `Forgot password?` opens an `AlertDialog` instructing the user to contact the university IT/department administrator.
* Inline validation errors, generic invalid-credentials error message, and loading indicator during submission.

### 11.3 Registration Screen

* Light background (`#FFFFFF`) matching Login styling.
* Fields: Full Name, User ID, Password, Confirm Password, and Student/Lecturer role selector (segmented buttons or radio row).
* Full-width `Register` button; validates non-empty inputs, password length ($\ge 8$), matching passwords, and unique User ID before returning to `LoginScreen`.

### 11.4 Dashboard Screen

* **Top Teal Header (`#00878A`):** `Dashboard` title on the left and a notification bell `IconButton` on the right, followed by `TODAY'S SCHEDULE` subheading and the `CourseDropdown` selector (`All Courses`, `ICT`, `Engineering Technology`, `Biosystems Technology`).


* **Notification Bell Behavior:** Opens `NotificationsDialog` (a Material 3 `AlertDialog`) listing today's `CONFIRMED` schedules (subject, time, hall) or an empty-state message if none exist.
* **Dark Schedule Container (`#242424`):** Rounded top corners housing a `LazyColumn` of `ScheduleCard` items (or `EmptyState` if none match).


* **`ScheduleCard` Exact Layout (`#3D3D3D`, 16dp radius):** Two-column `Row` matching the reference mockup:
* **Left Column (Date Block):** Uppercase month (`JUNE`), large bold day (`10`), and year (`2024`) stacked vertically and centered.
* **Right Column (Details Block):** Subject name (bold white), formatted time range (`8:00 AM - 10:00 AM`), hall/lab (`SF 01`), academic year (`1st Year`), and a right-aligned teal `Check` button navigating to `reservation/{scheduleId}`.





### 11.5 Reservation Details Screen

* Displays Subject, Course, Lecturer, formatted Date, Start & End Time, Hall/Lab, Academic Year, Session Type (`LECTURE` / `LAB`), Status badge (`CONFIRMED` / `PENDING` / `CANCELLED`), and Description.
* Includes a top app bar with a Back button.

### 11.6 All Schedules Screen

* Displays all schedules sorted by date and start time, with `CourseDropdown` filtering, reusing `ScheduleCard` and `BottomNavigationBar`.

### 11.7 Calendar Screen

* Displays a Material 3 `DatePicker` (or compact date selector) allowing the user to pick any date.
* Lists matching schedules below using `ScheduleCard`, or `EmptyState` when no reservations exist for the chosen date.

### 11.8 Settings Screen

* Displays authenticated user's Name, User ID, Role, and App Version (`1.0.0`).
* Full-width `Logout` button with confirmation dialog or immediate session clear.
* *No Dark Mode toggle*—the light Auth / dark Dashboard theme split is locked to preserve exact mockup fidelity.

---

## 12. Authentication & Session Management

* **Remember Me Enabled:** Persist only the user's internal SQLite `id` (`Long`) in `SharedPreferences`. On cold start, verify that the user still exists in SQLite before restoring the session.
* **Remember Me Disabled:** Keep the user in `AuthViewModel` memory only; do not write to `SharedPreferences`.
* **Security:** Never store passwords, salts, or hashes in `SharedPreferences`.

---

## 13. Input Validation (`ValidationUtils.kt`)

* **Login:** Non-empty trimmed User ID; non-empty password.
* **Registration:** Non-empty trimmed Name; non-empty trimmed User ID; password $\ge 8$ characters (do **not** trim passwords); confirm password matches password; valid `UserRole` selected.

---

## 14. UI Design System

| Token | Hex Code | Usage |
| --- | --- | --- |
| **Primary Teal** | `#00878A` | Buttons, Dashboard header, active nav, checkboxes |
| **Dark Teal** | `#006D70` | Pressed states, secondary accents |
| **White** | `#FFFFFF` | Welcome/Auth backgrounds, primary text on dark surfaces |
| **Dark Background** | `#242424` | Dashboard, Schedules, Calendar list container |
| **Card Background** | `#3D3D3D` | `ScheduleCard` surfaces |
| **Primary Text (Light)** | `#111111` | Text on white/light surfaces |
| **Secondary Text (Dark)** | `#BDBDBD` | Metadata labels on dark cards |
| **Error** | `#D32F2F` | Validation & auth errors, `CANCELLED` badge |
| **Success** | `#2E7D32` | Success feedback, `CONFIRMED` badge |

**Typography & Spacing**

* Screen Title: `28–32sp` Bold | Section Heading: `18–20sp` SemiBold | Card Title: `16–18sp` Medium | Body: `14–16sp` | Supporting: `12–14sp`.
* Screen padding: `16dp` | Card padding: `16dp` | Item spacing: `8–12dp` | Section spacing: `24dp` | Button height: `≥ 48dp` | Card radius: `16dp` | Button radius: `8dp`.
* Support vertical scrolling (`verticalScroll` / `LazyColumn`) on small screens, handle system bar and IME keyboard insets (`imePadding()`, `statusBarsPadding()`), add `contentDescription` to icons, and avoid external image URLs.

---

## 15. Seed Data (`SeedData.kt`)

**Demo Accounts** (hashed with PBKDF2 + unique random salts at seed time):

* `ICT23001` / `Student@123` (`STUDENT`)
* `LEC001` / `Lecturer@123` (`LECTURER`)

**Sample Schedules** (seed today's date dynamically via `LocalDate.now()`, plus records for `+1 day` and `+2 days` to showcase the Calendar screen):

| Subject | Course | Hall | Time | Year | Type |
| --- | --- | --- | --- | --- | --- |
| Operating Systems | ICT | SF 01 | 08:00–10:00 | 1 | LECTURE |
| Database Systems | ICT | Lab 01 | 10:00–12:00 | 2 | LAB |
| Data Mining and Warehousing | ICT | SF 02 | 13:00–15:00 | 3 | LECTURE |
| Cryptography | ICT | Lab 02 | 15:00–17:00 | 3 | LAB |
| Software Engineering | ICT | SF 03 | 08:00–10:00 | 2 | LECTURE |
| Engineering Mathematics | Engineering Technology | SF 04 | 10:00–12:00 | 1 | LECTURE |
| Biotechnology | Biosystems Technology | Lab 03 | 13:00–15:00 | 2 | LAB |

Include realistic fictional lecturer names, descriptions, and mixed statuses (`CONFIRMED` for most, plus 1 `PENDING` and 1 `CANCELLED` on upcoming days).

---

## 16. Testing Strategy

**Pure JVM JUnit Tests (`app/src/test/`)**

* `ValidationUtilsTest.kt`: valid/empty login inputs, empty registration name, short password (<8 chars), valid password, matching/non-matching confirmation, valid/invalid full registration.
* `PasswordUtilsTest.kt`: correct password verification, wrong password rejection, distinct salts produce distinct hashes, non-empty salt and hash generation (uses `java.util.Base64`).

**Manual Functional Verification Checklist**

* Welcome → Login & Register navigation; Remember Me persistence across app kill/restart; invalid login error; duplicate User ID rejection; Dashboard today's list + course filter + Notifications dialog; `Check` → Reservation Details; All Schedules & Calendar date filtering; Settings user info + Logout back-stack reset; portrait responsiveness on compact screen.

---

## 17. Coding Standards

* Follow standard Kotlin idioms, clean separation of concerns, small reusable composables, and immutable state classes.
* Handle `SQLiteException` gracefully without crashing or logging sensitive data.
* Leave zero broken routes or placeholder/TODO screens.

---

## 18. Scope Limitations (Out of Scope)

Do not implement: Firebase, REST APIs, remote backends, cloud sync, email password reset, push notifications (use local in-app Notifications dialog instead), admin portal, RBAC reservation creation/cancellation, payment systems, Dark Mode theme toggle, DI frameworks (Hilt/Dagger/Koin), or multi-module architecture.

---

## 19. Implementation Order & 120-Minute Cut-Line

* **Phase 1 — Project Setup (15 min):** Inspect Gradle config, add Compose Navigation & Lifecycle dependencies, set up Material 3 theme (`Color`, `Type`, `Theme`), `HallReservationApp`, and verify initial build.
* **Phase 2 — Database & Data Layer (25 min):** Models/enums (`SessionType`, `UserRole`, `ReservationStatus`), `DatabaseContract`, `DatabaseHelper`, `PasswordUtils` (`java.util.Base64`), `SeedData`, `AuthRepository`, `ScheduleRepository`, `SessionManager`.
* **Phase 3 — Authentication Flow (30 min):** `ValidationUtils`, `AuthViewModel`, `WelcomeScreen`, `LoginScreen`, `RegisterScreen`, and auth navigation.
* **Phase 4 — Dashboard & Details (35 min):** `ScheduleViewModel`, two-column `ScheduleCard`, `CourseDropdown`, `NotificationsDialog`, `DashboardScreen`, `ReservationDetailsScreen`.
* **Phase 5 — Additional Screens & Polish (25 min):** `BottomNavigationBar`, `ScheduleScreen`, `CalendarScreen`, `SettingsScreen` (with Logout), responsive inset checks.
* **Phase 6 — Unit Tests & APK Build (25 min):** `ValidationUtilsTest`, `PasswordUtilsTest`, manual end-to-end verification, debug APK build.
* **Phase 7 — Submission Deliverables (25 min):** Brief Design Document (UI + navigation flow), 2-minute presentation script, emulator screenshots, zip/verify source code and APK.



> **Minute-120 Cut-Line Rule:** If Phase 5 is not finished at the 2-hour mark, freeze new UI work immediately. Keep `ScheduleScreen` and `CalendarScreen` minimal (reusing `ScheduleCard` directly) and transition immediately to **Phase 6 (Tests + APK)** and **Phase 7 (Design Doc + Presentation)**.

---

## 20. Build Verification

Run after every major phase:

```bash
# Linux / macOS
./gradlew assembleDebug
./gradlew testDebugUnitTest

# Windows
.\gradlew.bat assembleDebug
.\gradlew.bat testDebugUnitTest

```

Expected APK output: `app/build/outputs/apk/debug/app-debug.apk`.

---

## 21. Definition of Done

* Project compiles cleanly and launches without crashing.
* Welcome, Login, Register, Dashboard, Reservation Details, All Schedules, Calendar, Notifications dialog, and Settings/Logout all function end-to-end.
* SQLite persists registered users and idempotent seed data across restarts.
* UI adheres closely to the assignment reference mockups (light Auth, teal header + dark Dashboard, two-column `ScheduleCard`).


* `./gradlew testDebugUnitTest` passes with zero failures.
* `app-debug.apk`, Design Document, and 2-minute presentation script are ready for submission.



---

## 22. AI Agent Instructions

Treat this document as the strict implementation specification:

1. Inspect the existing Android Studio project and preserve working Gradle/package configurations.
2. Implement phases sequentially (Phase 1 → Phase 6) according to the directory structure above.
3. Run `./gradlew assembleDebug` (and `testDebugUnitTest` from Phase 6 onward) after every major phase and fix all errors before advancing.
4. Use `java.util.Base64` in `PasswordUtils.kt` so pure JVM JUnit tests pass without Android framework mocks.
5. Strictly match the two-column `ScheduleCard` layout and Login card layout from the reference mockups.


6. Complete every mandatory feature with real SQLite queries—no hardcoded UI stubs or placeholder screens.
7. Respect the 120-minute cut-line and scope limitations (no Room, Hilt, Firebase, or Dark Mode toggle).
8. Document any deviation from this architecture and never report a feature as complete until compiled and verified.

## 23. Implementation Priorities and Critical Corrections

### Priority Tiers
**Priority 0 — Mandatory MVP (Target: Minute 105)**
Complete and verify these before adding anything else:
- Clean Gradle build and app launch.
- SQLite initialization with rolling 7-day idempotent seed data.
- WelcomeScreen, LoginScreen (with Forgot Password administrator dialog), and RegisterScreen.
- Input validation for login and registration.
- DashboardScreen displaying today's database-backed schedules, course filter dropdown, and two-column ScheduleCard matching the reference mockups.
- ReservationDetailsScreen via the card's `Check` button.
- Core navigation between auth and dashboard screens.

**Priority 1 — Important Improvements (Target: Minute 120)**
Implement once Priority 0 works end-to-end:
- Remember Me persistence and Logout flow.
- SettingsScreen (user profile info + Logout).
- BottomNavigationBar (only showing implemented tabs).
- ScheduleScreen (All Schedules with course filter).
- Pure JVM JUnit tests (`ValidationUtilsTest`, `PasswordUtilsTest`).
- First verified Debug APK (`./gradlew assembleDebug`).

**Priority 2 — Optional Innovations (Only After First Working APK)**
Implement in this order only if time permits:
1. Notifications `AlertDialog` on the Dashboard bell icon (today's `CONFIRMED` schedules).
2. CalendarScreen with Material 3 `DatePicker`.
3. Lecturer-only reservation creation.
- Do **not** implement a global Dark Mode toggle unless all other features are finished and verified not to break the light-Auth / dark-Dashboard mockup contrast.
- Never leave visible buttons or navigation tabs wired to empty/placeholder screens; hide unimplemented destinations.

### Architecture Flexibility
- The directory structure in Section 4 is a guideline, not a rigid file-count rule. Small related enums, data classes, or lightweight UI helpers may be grouped into shared files (e.g., `Models.kt`, `CommonComponents.kt`) to save time.
- Maintain strict MVVM + Repository separation and avoid unnecessary interfaces or boilerplate.

### Database & Security Corrections
- Add a unique index to prevent duplicate schedule seeds:
  ```sql
  CREATE UNIQUE INDEX idx_unique_schedule
  ON schedules(subject, course, date, start_time, hall);