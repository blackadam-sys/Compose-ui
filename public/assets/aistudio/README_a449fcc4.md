# Fabulous Life — Native Android Project

**Your life. Your rhythm. Your transformation.**

Fabulous Life is an original, offline-first personal development companion. It uses native Android Kotlin and Jetpack Compose; it is not a website or WebView.

## Current delivery: Stages 1–4

| Area | Current implementation |
|---|---|
| Stage 1 — Foundation | Original sunrise mark, warm Material 3 theme, light/dark/system/dynamic appearance, edge-to-edge activity, five-tab navigation, six-step onboarding, local profile persistence |
| Stage 2 — Daily life | Time-aware dashboard, database-backed daily progress, habit creation and archive, daily/weekday/weekend schedules, habit history and streak calculations, editable routine steps, reordering, routine completion and pause/resume timer |
| Stage 3 — Growth & wellness | Eight locally seeded guided journeys with persistent lesson progress, box-breathing timer, meditation timer, mood check-ins, daily reflections and session history |
| Stage 4 — Progress & reminders | Seven-day completion chart, month calendar, progress metrics, achievement milestones, JSON data export, clear-data flow, WorkManager daily reminder and Android 13+ notification permission request |

The first launch seeds starter habits, three routines, eight journeys and achievement definitions. All user-created progress is stored on-device in Room. Theme and reminder preferences use Preferences DataStore.

## Architecture

- Kotlin + Jetpack Compose + Material 3
- MVVM: Compose screens collect `StateFlow` from a shared `FabulousViewModel`; the ViewModel owns coroutine launches and delegates to the repository
- Room database with a 1 → 2 migration
- Preferences DataStore
- Navigation Compose
- WorkManager for a deferrable daily reminder
- Kotlin coroutines and Flow
- `ProgressCalculator` is a pure Kotlin utility with unit tests

Package: `com.fabulouslife.app`

## Requirements

- Android SDK platform 36 and matching build tools
- JDK 17
- Gradle 8.13
- Android 8.0 / API 26 or newer device

The project is configured with `minSdk = 26`, `compileSdk = 36`, and `targetSdk = 36`.

## Build on Android using Termux

This project includes a Termux-friendly `gradlew` launcher. It delegates to the Gradle executable installed in Termux because a standard wrapper JAR cannot be generated in this build environment.

1. Install the build tools:

   ```sh
   pkg update
   pkg install openjdk-17 gradle
   ```

2. Set the Android SDK path. Adjust this path if your SDK is stored elsewhere:

   ```sh
   export JAVA_HOME="$PREFIX/lib/jvm/java-17-openjdk"
   export ANDROID_HOME="$HOME/Android/Sdk"
   export ANDROID_SDK_ROOT="$ANDROID_HOME"
   export PATH="$PATH:$ANDROID_HOME/platform-tools:$ANDROID_HOME/cmdline-tools/latest/bin"
   ```

3. Confirm that Android 36 is installed:

   ```sh
   ls "$ANDROID_HOME/platforms/android-36"
   ```

   If it is missing and `sdkmanager` is available:

   ```sh
   sdkmanager "platforms;android-36" "build-tools;36.0.0" "platform-tools"
   ```

4. Move into the project folder and check your system Gradle:

   ```sh
   cd ~/FabulousLife-Stage1
   gradle --version
   ```

   The Android Gradle Plugin is pinned to 8.13.2 and the project uses Gradle 8.13. Generate the standard wrapper so the build uses the pinned version:

   ```sh
   gradle wrapper --gradle-version 8.13
   ```

   If the installed Gradle is too new to configure this project, generate the wrapper from a clean bootstrap folder instead:

   ```sh
   mkdir -p "$HOME/wrapper-bootstrap"
   cd "$HOME/wrapper-bootstrap"
   printf "rootProject.name='wrapper-bootstrap'\n" > settings.gradle
   gradle wrapper --gradle-version 8.13
   cp gradlew gradlew.bat "$HOME/FabulousLife-Stage1/"
   mkdir -p "$HOME/FabulousLife-Stage1/gradle/wrapper"
   cp gradle/wrapper/* "$HOME/FabulousLife-Stage1/gradle/wrapper/"
   cd "$HOME/FabulousLife-Stage1"
   chmod +x gradlew
   ```

5. Run tests and build the debug APK:

   ```sh
   ./gradlew testDebugUnitTest --no-daemon
   ./gradlew assembleDebug --no-daemon
   ```

6. The APK is created at:

   ```text
   app/build/outputs/apk/debug/app-debug.apk
   ```

   Open it from your file manager or install with ADB:

   ```sh
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```

For Android Studio, extract the ZIP, choose **Open**, select the project root, allow Gradle sync, then run the `app` configuration on a device running API 26 or newer.

## Tests

`app/src/test/java/com/fabulouslife/app/util/ProgressCalculatorTest.kt` checks:

- zero-safe completion percentages and upper bounds;
- current streaks, including a run ending yesterday;
- longest consecutive streak;
- unique active-day counting;
- seven-day history ordering;
- empty-history behavior.

The authoring container passed Kotlin source parsing (no syntax-parser errors), XML parsing for all 7 resource/manifest files, a UI-boundary audit confirming screens do not access repositories directly, and a stand-alone execution of 9 pure-Kotlin progress calculations. The Gradle unit-test task was attempted but could not start because Gradle and the Android SDK are not installed in the authoring container. This is not an APK build verification. Run `gradle testDebugUnitTest` and `gradle assembleDebug` on your Termux environment or Android Studio before installing the APK.

## Current limitations (not silently represented as complete)

- There is one configurable daily WorkManager reminder with a default quiet-hours guard. Separate per-habit, per-routine, journey and bedtime schedules are not yet exposed.
- Habit repeat presets are Daily, Weekdays and Weekends; arbitrary day combinations and individual habit reminder times are not yet exposed in the UI.
- Sleep is a preparation journal and bedtime preference only. The app does not measure sleep.
- The AI coach / Firebase AI Logic integration is not included in this delivery. Core features remain fully offline and no personal data is sent to an AI service.
- Cloud backup, restore, CSV export, and a full monthly habit-detail drill-down remain future work. JSON export shares the locally collected profile, habits, completion history, routines, journey progress, mood check-ins, reflections, achievements and wellness sessions.
- Routine timer is a simple in-app countdown, not an Android foreground service; it does not promise to keep running after the app is closed.

## Privacy

The current implementation has no network permission and no AI upload path. Profile, habit, journal, mood and progress records are stored locally. JSON export only starts when the user taps the export action and selects a sharing target. Clearing local data is destructive and asks for confirmation.
