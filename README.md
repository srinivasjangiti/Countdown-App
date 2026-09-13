# Countdown App — Modern Jetpack Compose & Home Screen Widgets

[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Android%2024%2B-green.svg)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin%202.0%2B-purple.svg)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose%20%2F%20Material%203-blueviolet.svg)](https://developer.android.com/jetpack/compose)
[![Room Database](https://img.shields.io/badge/Database-Room%20(SQLite)-orange.svg)](https://developer.android.com/training/data-storage/room)
[![Roborazzi Tests](https://img.shields.io/badge/Testing-Robolectric%20%2B%20Roborazzi-brightgreen.svg)](https://github.com/takahirom/roborazzi)

> **Countdown App** is a production-grade, aesthetic Android utility application built entirely with modern Jetpack Compose, Material 3, and Kotlin Coroutines/Flow. It enables users to effortlessly track upcoming life events, deadlines, celebrations, and milestones with real-time accuracy, personalized aesthetic backdrops, and fully interactive, multi-sized Android Home Screen Widgets.

---

## Highlights & Features

- ⏱️ **Real-Time High-Precision Countdown**: Sub-second reactive ticking computing exact days, hours, minutes, and seconds remaining or time elapsed since arrival.
- 📱 **Multi-Tier Home Screen Widgets**:
  - **Small (1×1 / 2×1)**: Compact, glanceable remaining time and title display.
  - **Medium (3×2 / 2×2)**: Balanced layout displaying event title, dynamic time counter, and category styling.
  - **Large (4×3+)**: Comprehensive card featuring the exact target timestamp, custom backdrop, and a dynamic progress bar tracking the elapsed percentage of the timeline.
  - **Interactive Setup Activity**: Dedicated `CountdownWidgetConfigureActivity` providing a live widget preview and immediate event assignment.
  - **Seamless Deep Linking**: Tapping any widget directly opens `MainActivity` and navigates straight to the specific event's details.
- 🎨 **Rich Aesthetic Backdrops & Customization**:
  - **Solid Accents**: Curated category color palettes adapted for light and dark themes.
  - **Preset Gradients & Photography**: Curated collection of high-resolution nature and minimalist backdrops (Mountains, Emerald Canopy, Still Waters, Arctic Glow, Peach Sunrise).
  - **Custom Gallery Media**: Select and load any local photo or illustration via Coil with rounded corner clipping and gradient scrims.
- 🏷️ **Categorization & Quick Filter**:
  - Built-in categories: *Personal, Birthday, Vacation, Exam, Work, Holiday, Anniversary, and Custom*.
  - Instant search filtering, sorting by urgency or creation date, and one-tap event pinning to lock priority milestones to the top.
- 🗄️ **Robust Local Architecture**:
  - Unidirectional data flow (UDF) powered by ViewModel and reactive Kotlin `StateFlow`.
  - Offline-first local persistence utilizing Room (SQLite) with schema-safe DAOs and transaction management.
- 🧪 **Screenshot & Robolectric Testing**:
  - Comprehensive unit testing with Robolectric Native Graphics.
  - Visual regression and screenshot tests with [Roborazzi](https://github.com/takahirom/roborazzi).

---

## Architectural Overview

```mermaid
graph TD
    subgraph UI Layer [Jetpack Compose UI Layer]
        HS[HomeScreen]
        CS[CreateEventScreen]
        DS[DetailScreen]
        CFG[CountdownWidgetConfigureActivity]
    end

    subgraph State Management [ViewModel & State]
        VM[CountdownViewModel]
        ST[StateFlow Events / Single Event]
    end

    subgraph Data Layer [Room Database & Repository]
        REPO[EventRepository]
        DAO[EventDao]
        DB[(EventDatabase - SQLite)]
    end

    subgraph Widget System [Android AppWidget Framework]
        WP[CountdownWidget Provider]
        RV[RemoteViews: Small / Medium / Large]
        BC[Widget BroadcastReceiver onUpdate]
    end

    HS -->|User Actions| VM
    CS -->|Create / Update| VM
    DS -->|Delete / Pin| VM
    CFG -->|Select Target Event| VM
    VM -->|Flow Observation| REPO
    REPO -->|Query / Mutate| DAO
    DAO --> DB
    VM -->|State Emission| ST
    ST -->|State Collection| HS
    ST -->|State Collection| DS

    WP -->|AppWidget Update| BC
    BC -->|Query by ID| DAO
    BC -->|Render| RV
    RV -.->|Deep Link Intent| DS
```

---

## Widget Sizing & Adaptability

The app provides an adaptive `AppWidgetProvider` that dynamically resolves layout representations based on the widget dimensions requested by the Android launcher:

| Widget Size | Dimensions Range | Elements Displayed |
| :--- | :--- | :--- |
| **Small** | `minWidth <= 130` or `minHeight <= 75` | Event title & formatted countdown time. |
| **Medium** | Default (`130 < width < 240`) | Title, large countdown units, status state. |
| **Large** | `minWidth >= 240` & `minHeight >= 110` | Title, countdown timer, target date & time string, timeline progress bar, and elapsed percentage. |

---

## Project Structure

```
Countdown App/
├── app/
│   ├── build.gradle.kts                 # Android module build configuration & dependencies
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml      # App permissions, Activities & Widget Receivers
│       │   ├── java/com/example/
│       │   │   ├── MainActivity.kt      # Compose Navigation Host & Deep Link Handler
│       │   │   ├── CountdownWidget.kt   # AppWidgetProvider for home screen widgets
│       │   │   ├── CountdownWidgetConfigureActivity.kt # Interactive widget setup
│       │   │   ├── data/
│       │   │   │   ├── Event.kt         # Room Entity (id, name, targetTime, background)
│       │   │   │   ├── EventDao.kt      # Data Access Object with Kotlin Flows
│       │   │   │   ├── EventDatabase.kt # Room database singleton provider
│       │   │   │   └── EventRepository.kt # Repository abstraction layer
│       │   │   ├── ui/
│       │   │   │   ├── components/
│       │   │   │   │   ├── BackgroundHelper.kt # Presets, gradient & custom backgrounds
│       │   │   │   │   ├── CategoryHelper.kt   # Category icons, colors & tags
│       │   │   │   │   └── TimeFormatter.kt    # Days/Hours/Minutes/Seconds calculations
│       │   │   │   ├── screens/
│       │   │   │   │   ├── HomeScreen.kt       # Event feed, search, filters & cards
│       │   │   │   │   ├── CreateEventScreen.kt# Date/time pickers & styling tools
│       │   │   │   │   └── DetailScreen.kt     # Expanded view, timer ticker & actions
│       │   │   │   ├── theme/
│       │   │   │   │   └── Theme.kt            # Material 3 dynamic color theming
│       │   │   │   └── viewmodel/
│       │   │   │       └── CountdownViewModel.kt # StateFlow management & CRUD actions
│       │   └── res/
│       │       ├── drawable/            # Launcher and widget vector drawables
│       │       ├── layout/              # XML layouts for Small, Medium, and Large widgets
│       │       ├── mipmap-anydpi-v26/   # Adaptive launcher icon definitions
│       │       ├── values/              # Strings, colors, design tokens & themes.xml
│       │       ├── values-night/        # Dark mode theme overrides
│       │       └── xml/                 # Widget info, backup rules & data extraction rules
│       └── test/                        # Robolectric & Roborazzi screenshot tests
├── gradle/
│   ├── libs.versions.toml               # Centralized Gradle Version Catalog (dependencies & plugins)
│   └── wrapper/                         # Gradle 8.9 distribution wrapper configuration
├── .build-outputs/
│   └── app-debug.apk                    # Pre-built debug APK ready for device installation
├── .gitignore                           # Android Studio, Gradle, and OS ignore specifications
├── build.gradle.kts                     # Top-level root Gradle build file
├── gradle.properties                    # JVM arguments, AndroidX & optimization flags
├── gradlew / gradlew.bat                # Cross-platform Gradle wrapper execution scripts
├── LICENSE                              # MIT License
├── metadata.json                        # Project description and capability metadata
├── README.md                            # Comprehensive project documentation
└── settings.gradle.kts                  # Gradle project structure & plugin repositories
```

---

## Tech Stack & Libraries

- **Language**: Kotlin 2.0+
- **UI Framework**: [Jetpack Compose](https://developer.android.com/jetpack/compose) (BOM) & [Material Design 3](https://m3.material.io/)
- **Navigation**: AndroidX Navigation Compose
- **Database & Storage**: [Room Persistence Library](https://developer.android.com/training/data-storage/room) with KSP compiler
- **Asynchronous & Reactive**: Kotlin Coroutines & `StateFlow`
- **Image Loading**: [Coil](https://coil-kt.github.io/coil/) (Compose integration)
- **Home Screen Widgets**: Android AppWidget framework with `RemoteViews`
- **Testing**:
  - [Robolectric](https://robolectric.org/) (JVM-based Android environment testing)
  - [Roborazzi](https://github.com/takahirom/roborazzi) (Automated screenshot verification)
  - Compose Testing Rule (`androidx.compose.ui.test.junit4`)

---

## Getting Started

### Prerequisites
- **Android Studio** (Arctic Fox / Iguana / Ladybug or newer recommended)
- **JDK 11** or **JDK 17+**
- **Android SDK** with `compileSdk 36` and `minSdk 24` (Android 7.0+)

### Building from Source

1. Clone this repository:
   ```bash
   git clone https://github.com/srinivasjangiti/Countdown-App.git
   cd Countdown-App
   ```

2. Open the project in Android Studio.
3. Allow Gradle to sync dependencies.
4. Select an Android device or emulator running API 24 or higher.
5. Click **Run** (`Shift + F10`) to build and launch the app.

### Pre-Built Binary
A pre-built testing APK is available in the repository at [`.build-outputs/app-debug.apk`](.build-outputs/app-debug.apk). You can install it directly via ADB:
```bash
adb install -r .build-outputs/app-debug.apk
```

---

## Running Tests & Screenshots

To execute unit tests and generate Roborazzi verification screenshots:
```bash
# Run unit and Roborazzi screenshot tests
./gradlew testDebugUnitTest

# Verify screenshot diffs
./gradlew verifyRoborazziDebug
```

---

## License

This project is open source and available under the [MIT License](LICENSE).
Copyright (c) 2026 Srinivas Jangiti.
