> 🌐 **Language:** **English** · [Español](README.es.md)

# PULSO · Android

**A 100% offline, privacy-first personal organizer for habits, daily routines, learning logs, and monthly goals — built with Kotlin, Jetpack Compose, and Material 3.**

[![Build PULSO APK](https://github.com/AlekJulM/pulso-android/actions/workflows/build-apk.yml/badge.svg?branch=main)](https://github.com/AlekJulM/pulso-android/actions/workflows/build-apk.yml)
![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Android](https://img.shields.io/badge/Android-API%2024%2B-3DDC84?logo=android&logoColor=black)
![Offline First](https://img.shields.io/badge/Offline--First-0%20Permissions-1D824C)
![License](https://img.shields.io/badge/License-MIT-blue)

---

## Overview

**PULSO** is a native Android application built with **Kotlin, Jetpack Compose, and Material 3** for sustaining daily consistency with zero accounts, zero trackers, and **zero runtime or network permissions** (not even `INTERNET`). It ships with a clean, editable default template (habits, monthly goals, weekday schedule, and study plan) that you can customize completely from day one.

> **Looking for the offline Web (PWA) companion?** It lives on the [`web`](https://github.com/AlekJulM/pulso-android/tree/web) branch of this repository and shares the exact same **JSON v2** backup format.

---

## Core Modules

| Module | Highlights |
|---|---|
| **Dashboard** | 4 live KPIs (monthly adherence, completed checks, learning time, and synced daily steps), interactive habit-by-day matrix with auto-scroll to today, monthly donut chart, Top-10 podium, weekly breakdown, 6-month trend comparison, goals, and autosaved notes. |
| **Schedule** | Editable Mon–Fri routine automatically sorted by start time with native Material 3 24-hour `TimePicker` / `TimeInput`, plus an editable evening study plan with automatic weekly target calculation. |
| **Study** | Learning session log by area, weekly minutes chart, and independent XP progression (`+5 XP` per 15 minutes logged). |
| **Goals** | Independent monthly goals per month/year with progress bar, completion donut, and quick notes. |
| **Settings** | Instant switching across **3 built-in themes**, profile customization (avatar, name, workspace title, tagline, daily step goal), Android Auto Backup, and JSON export/import via Android Storage Access Framework (SAF). |

### 3 Built-in Visual Themes

| Theme | Style |
|---|---|
| **Dark** | Deep, calm palette with soft mint accent for long focus sessions. |
| **Neutral Light** | Clean, minimalist high-contrast daytime palette. |
| **Rose** | Warm editorial palette with raspberry accents. |

---

## Architecture

PULSO follows **Unidirectional Data Flow (UDF)**, keeping domain calculations pure and deterministic for fast JVM unit testing while isolating crash-resilient storage inside `PulsoRepository`.

```mermaid
flowchart LR
    UI["Jetpack Compose UI\n(5 Screens + Saveable Dialogs)"] --> VM["PulsoViewModel\n(StateFlow + Sequential Save Queue)"]
    VM --> ENG["PulsoEngine\n(Metrics, Streaks, XP, Calendar)"]
    VM --> REPO["PulsoRepository\n(Mutex + Atomic Write + .bak)"]
    REPO --> CODEC["PulsoJsonCodec\n(Schema v2 + v1 Migration)"]
    REPO --> DISK["App-Private Storage\n(pulso_personal_v2.json / .bak)"]
    DISK --> BACKUP["Android Auto Backup\n& SAF JSON Export"]
```

### Engineering Highlights

- **Crash-resilient persistence:** Atomic writes using `fd.sync()`, rotating `.bak` backups before every update, preservation of unreadable files as `.corrupt`, and automatic recovery in `PulsoRepository`.
- **Serialized write queue:** `PulsoViewModel` funnels all mutations through a conflated `MutableSharedFlow` guarded by `NonCancellable` and a `Mutex`, eliminating race conditions.
- **Scoped derived state:** Monthly/weekly stats, streaks, and XP/level are recomputed only when relevant inputs change (editing notes, goals, routine, or theme skips matrix recomputation).
- **Rotation resilience:** Dialog state lives in `PulsoViewModel` and forms use `rememberSaveable` so unsaved drafts survive configuration changes.
- **JSON v1 → v2 compatibility:** Exported backups are 100% interoperable with the `web` PWA branch and automatically migrate legacy v1 backups.

---

## Privacy & Security

- **Zero invasive permissions:** Does not request `INTERNET`, location, contacts, or legacy external storage access (uses Android SAF for user-initiated export/import).
- **Defensive JSON validation:** `PulsoJsonCodec` validates structure, types, real calendar dates, and strict bounds, and rejects reserved keys (`__proto__`, `constructor`, `prototype`). Imports stream in 8 KB chunks with a hard **10 MB** cap.
- **Scoped system backups:** `backup_rules.xml` and `data_extraction_rules.xml` whitelist only `pulso_personal_v2.json` and `pulso_personal_v2.bak`.
- See [SECURITY.md](SECURITY.md) for full details and vulnerability reporting.

---

## Download APK

1. Download the prebuilt APK from [**GitHub Releases**](https://github.com/AlekJulM/pulso-android/releases) (or from the latest green run in **Actions → Build PULSO APK → Artifacts → `PULSO-APK`**).
2. Install **`PULSO-debug.apk`** on Android 7.0+ (API 24+).

> **Optional persistent signing key for in-place updates from your own fork:**
> Base64-encode your `debug.keystore` and store it in **Settings → Secrets and variables → Actions** as `PULSO_DEBUG_KEYSTORE_BASE64`.

---

## Building & Testing Locally

Requirements: **JDK 21**, **Android SDK (API 36.1)**, and **Gradle 9.3.1** (or latest Android Studio).

```bash
# Run all JVM unit tests and Robolectric storage recovery tests
gradle testDebugUnitTest

# Build debug APK
gradle assembleDebug
```

The built APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

### Test Coverage

- **`PulsoModelTest` (17 tests):** Calendar/leap-year math, rest-day exclusion, bidirectional step ↔ habit sync, weekly filtering, month isolation, XP/level calculations, cross-month streaks, v2 export/import round-trips, v1 → v2 migration, and rejection of 19 malformed/corrupt JSON payloads.
- **`PulsoRepositoryTest` (2 Robolectric tests):** Rotating `.bak` writes, `.corrupt` preservation, and automatic recovery from primary file corruption.

---

## Project Layout

```text
.
├── .github/workflows/build-apk.yml   # CI: unit tests + signed debug APK build
├── app/
│   ├── build.gradle.kts              # Android / Jetpack Compose / Kotlin config
│   ├── proguard-rules.pro            # Minification keep rules
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/example/
│       │   │   ├── MainActivity.kt
│       │   │   ├── data/             # PulsoJsonCodec, PulsoRepository (.bak + SAF)
│       │   │   ├── domain/           # PulsoModels, PulsoEngine
│       │   │   └── ui/
│       │   │       ├── PulsoApp.kt
│       │   │       ├── components/   # Habit matrix, charts, chrome, dialogs
│       │   │       ├── screens/      # Dashboard, Schedule, Study, Goals, Settings
│       │   │       ├── state/        # PulsoViewModel, PulsoUiState, PulsoDialog
│       │   │       └── theme/        # 3 themes (Dark, Neutral Light, Rose) & type
│       │   └── res/xml/              # backup_rules.xml & data_extraction_rules.xml
│       └── test/java/com/example/    # PulsoModelTest (17) + PulsoRepositoryTest (2)
├── gradle/libs.versions.toml         # Centralized version catalog
├── CONTRIBUTING.md
├── LICENSE
├── SECURITY.md
├── README.md
└── README.es.md
```

---

## Contributing

Contributions, bug reports, and UI/accessibility improvements are welcome — see [CONTRIBUTING.md](CONTRIBUTING.md).

## License

Licensed under the [MIT License](LICENSE).
