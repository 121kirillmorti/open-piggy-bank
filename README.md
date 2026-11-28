<div align="center">
  <img src="assets/logo.png" alt="Open Piggy Bank logo" width="180" />
  <h1>Open Piggy Bank</h1>
  <p>A simple, beautiful Android piggy bank app built with Kotlin, Jetpack Compose, and Material 3 / Material You.</p>

  <p>
    <a href="README.ru.md">Русский</a> · <a href="#features">Features</a> · <a href="#build">Build</a> · <a href="#project-structure">Structure</a>
  </p>
</div>

## Features

- **Savings tracking** — set your current savings and your goal amount.
- **Quick deposits** — add money with quick buttons (`+100 / +500 / +1000`) or enter a custom amount.
- **Progress overview** — animated progress ring, percentage, goal, and remaining amount.
- **Reminders** — daily notification to check your piggy bank, with a configurable time.
- **Deposit notifications** — get a notification after topping up, including progress toward the goal.
- **In-app language switch** — switch between **English** and **Russian** directly in the app.
- **Material 3 / Material You** — modern Compose UI with dynamic colors on Android 12+ and dark theme support.
- **Local persistence** — all data is stored locally with DataStore Preferences.

## Screenshots

> You can add screenshots to `assets/` and reference them here after running the app.

## Tech Stack

- Kotlin
- Jetpack Compose
- Material 3 / Material You (Dynamic Color)
- DataStore Preferences
- WorkManager
- Android Notification API

## Build

### Requirements

- Android Studio (latest stable recommended)
- JDK 17
- Android SDK 35

### Run locally

1. Open the `piggy-bank` project in Android Studio.
2. Let Gradle sync finish.
3. Run the `app` configuration on a device or emulator (Android 8.0+, `minSdk 26`).

### Build debug APK

```bash
./gradlew :app:assembleDebug
```

On Windows:

```powershell
.\gradlew :app:assembleDebug
```

The APK will be generated at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## GitHub Actions

The repository includes a workflow at `.github/workflows/build.yml` that builds a debug APK and uploads it as an artifact.

## Project Structure

```text
app/src/main/java/com/example/piggybank/
├── MainActivity.kt                 # App entry point, theme, notification permission
├── data/
│   ├── PiggyBankRepository.kt      # DataStore persistence
│   └── PiggyBankState.kt           # UI/state model
├── notifications/
│   ├── NotificationHelper.kt       # Notification channels and messages
│   ├── ReminderScheduler.kt        # WorkManager scheduling
│   └── ReminderWorker.kt           # Daily reminder worker
└── ui/
    ├── AppStrings.kt               # EN/RU in-app strings
    ├── PiggyBankScreen.kt          # Main Compose screen
    ├── PiggyBankViewModel.kt       # Screen logic
    └── theme/                      # Material 3 theme
```

## Permissions

- `POST_NOTIFICATIONS` — used for deposit notifications and daily reminders on Android 13+.

## License

This project is provided as-is. Add a license file if you plan to distribute it publicly.
