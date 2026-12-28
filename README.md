<p align="center">
  <img src="fastlane/metadata/android/en-US/images/icon.png" alt="Presently logo" width="120" />
</p>

<h1 align="center">Presently</h1>

An offline-first Android student attendance app built with **Kotlin**, **Jetpack Compose**, **Material 3**, **MVVM**, **Room**, **AlarmManager**, **Navigation Compose**, and **Glance**, styled with the **Aurora** dark frosted-glass design system.

## Screenshots

<p align="center">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.jpeg" alt="Home screen" width="180" />
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2.jpeg" alt="Subjects screen" width="180" />
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/3.jpeg" alt="Bunk Calculator" width="180" />
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/4.jpeg" alt="Test Marks" width="180" />
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/5.jpeg" alt="Exams" width="180" />
</p>

## Aurora Design System

- **Background:** `#0D0B21` with soft ambient violet (`#7C4DFF`) and teal (`#00BFA5`) glows
- **Glass Surfaces:** Frosted glass cards powered by **Haze** (`dev.chrisbanes.haze`) with a crisp translucent fallback on Android < 12
- **Accents:** Teal `#5EF2D6` (on track / attended), Amber `#FFC86B` (low attendance warning), Rose `#FF6B8A` (missed / destructive)
- **Typography:** Bundled offline **Space Grotesk** (headings & stats) and **Inter** (body & labels) with dynamic `LocalContentColor` contrast for buttons, pickers, and dialogs
- **Adaptive Layouts:** Floating bottom bar on phones (`< 600dp`), scrollable side navigation rail on landscape/tablets (`>= 600dp`), multi-column weekly timetable grid on tablets, responsive `DatePickerDialog` (input mode below `360dp`), and large-font-safe wrapping across every screen
- **Launch & Brand:** Adaptive/monochrome vector launcher icon (with legacy Android 7+ PNGs), crisp white notification icon, and animated SplashScreen launch (< 1s, respects reduced animation settings)

## Features

- **Subjects & Timetable:** Add, edit, and delete subjects with color tags, optional custom attendance targets, multi-day weekly class slots, overlap validation, phone timeline, and tablet weekly grid
- **Smart Notifications:** Class-time reminders with instant **Attended**, **Not attended**, and **Cancelled** actions that save without opening the app, customizable **Morning Digest** (skips holidays and free days), reboot/update/time-change rescheduling, permission checks, and battery optimisation guide
- **One-Tap Attendance States:** Both **Attended** and **Not attended** buttons start outlined; after marking (in-app or from a notification), only the selected action fills (**Marked attended** in teal or **Marked absent** in amber with a check icon) while the other stays outlined and tappable to update the same record
- **Calendar & Bunk Calculator:** Overall and per-subject monthly calendar with past-record editing and holiday toggles; adjustable-target bunk calculator with skip/must-attend counts and a what-if simulator
- **Marks, Exams & Assignments:** Subject-wise test marks with percentages and validation, exam countdowns, and assignment deadlines with completion toggles and reminder alarms
- **Widget, PDF, Backup & About:** Glance home screen widget showing today's classes, printable/shareable multi-page PDF attendance report, validated JSON backup & restore with overwrite confirmation, and an **About Presently** page (accessible from **Settings**, top-right gear icon on Home) with app version, developer contact, verified privacy notes, and open-source/font licences

## Tech Stack

- **Package:** `com.example.presently`
- **Min SDK:** 24 (Android 7.0+) with core library desugaring for `java.time`
- **Architecture:** MVVM + Repository pattern + unidirectional StateFlow
- **Database:** Room v3 (KSP, exported schemas `1.json`–`3.json`, non-destructive migrations)
- **Navigation:** Navigation Compose
- **Widget:** Jetpack Glance
- **UI:** Jetpack Compose, Material 3, Haze frosted glass

## Build Roadmap

- [x] **Phase 1:** Room database, subjects CRUD with weekly schedules, input validation, Home dashboard with attendance ring & quick mark buttons, weekly Timetable (phone timeline & tablet grid), Aurora theme, `.gitignore` & `README.md`.
- [x] **Phase 2:** Class-time notifications with "Attended" / "Not attended" / "Cancelled" actions, morning class-list notification (skipping holidays & free days), cancelled & holiday management, notification & exact alarm permissions, reboot/update/time-change rescheduling, battery optimisation guide.
- [x] **Phase 3:** Monthly calendar per subject and overall with editing of past records & holiday toggles, interactive bunk calculator with adjustable target & what-if simulator, test marks per subject with percentages and validation (Room migration v1 → v2).
- [x] **Phase 4:** Exam countdowns and assignment deadlines with reminders (Room migration v2 → v3, disjoint AlarmManager request codes, reboot/update/time-change rescheduling).
- [x] **Phase 5:** Glance home screen widget, PDF attendance report export/share, atomic backup & restore with validation and overwrite confirmation, custom Aurora adaptive/monochrome/legacy app icon, and animated SplashScreen launch.
- [x] **Phase 6:** Final UI polish — dynamic button/dialog text contrast, outlined-then-filled attendance buttons synced with notifications, status bar insets on all screens, top-right Settings shortcut with PDF report/backup/restore at the top and **About Presently** page, large-font/small-screen/landscape/tablet responsiveness, smooth progress & card transitions, friendly empty states, removal of test notification button, and lint/warning cleanup.

## Building & Running

Open the project in Android Studio or build from the command line:

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat testDebugUnitTest
.\gradlew.bat lintDebug
```

To install on a connected device:

```powershell
.\gradlew.bat installDebug
```
