# SGA Timetable — Shri Gurukula Academy

Android app to create and manage weekly timetables for Shri Gurukula Academy (Integrated PU College — PU Board & KCET/NEET).

## Sections

| Code | Stream focus |
|------|----------------|
| SSR  | Physics        |
| BTS  | Maths          |
| VR   | Chemistry      |
| VB   | Biology        |

**Daily schedule:** 8:30 AM – 5:30 PM (8 teaching periods + break + lunch + KCET/NEET coaching blocks)

## Features

- **Admin:** Master data (sections, subjects, teachers, rooms, time slots) and weekly timetable editor
- **Conflict detection:** Teacher and room double-booking alerts
- **Teacher view:** Personal weekly schedule across sections
- **Section view:** Read-only student timetable (SSR / BTS / VR / VB)
- **Export:** Share timetable as PDF via Android share sheet
- **Local storage:** Room database — works fully offline

## Tech stack

- Kotlin, Jetpack Compose, Material 3
- Room, Hilt, Navigation Compose, MVVM

## Install APK (share with team)

A ready-to-install APK is available at:

**`release/SGA-Timetable-v1.0.0.apk`**

### How to install on Android phones

1. Copy the APK to the phone (WhatsApp, Google Drive, USB, etc.).
2. Open the file on the phone and tap **Install**.
3. If prompted, enable **Install unknown apps** for your file manager or browser.
4. Open **SGA Timetable** from the app drawer.

> This is a debug build for internal academy use. No Play Store required.

## Build from source

1. Open the project folder in **Android Studio** (Ladybug or newer recommended).
2. Let Gradle sync and download dependencies.
3. Run on an emulator or device (min SDK 26).

```bash
gradlew.bat assembleDebug
gradlew.bat test
```

The APK output is at `app/build/outputs/apk/debug/app-debug.apk`.

## Pre-seeded data

On first launch the app creates:

- 4 sections (SSR, BTS, VR, VB)
- Subjects: Physics, Chemistry, Biology, Maths, English, Kannada
- Sample teachers including codes **DB** (English) and **RAvi** (Kannada)
- Rooms 1–4 and Physics/Chemistry/Biology/Computer labs
- Standard PU time slots from 8:30 to 5:30

## Project structure

```
app/src/main/java/com/sga/timetable/
├── data/local/       # Room entities, DAOs, pre-seed
├── data/repository/  # TimetableRepository, ConflictChecker
├── domain/model/     # Domain models
├── ui/               # Compose screens & components
└── di/               # Hilt modules
```
