# Fabulous Life — Manual test checklist (Stages 1–4)

## Stage 1: onboarding, navigation and theme
- [ ] Fresh install opens the welcome step.
- [ ] Complete all onboarding steps; verify the name appears on Home after relaunch.
- [ ] Skip optional onboarding questions and finish with defaults.
- [ ] Switch System / Light / Dark / Dynamic in Profile and verify the theme.
- [ ] Visit each bottom navigation destination and use Android Back from Analytics and Routines.

## Stage 2: dashboard, habits and routines
- [ ] Verify Home says `0 of N` before completing anything and percentage is not hardcoded.
- [ ] Complete a habit, leave Home, return, and verify completion persists.
- [ ] Uncheck it and verify today's percentage falls.
- [ ] Create a habit and check Daily, Weekdays and Weekends schedules.
- [ ] Archive a habit and verify it disappears from the active list but remains in old history.
- [ ] Create a routine, add/edit/delete a step, and change step order with the up/down controls.
- [ ] Complete routine steps and verify the routine progress count changes.
- [ ] Start, pause and resume a routine timer.

## Stage 3: journeys and wellness
- [ ] Begin a journey; verify it becomes active without marking a lesson complete.
- [ ] Complete one lesson and verify the progress count updates after navigation/relaunch.
- [ ] Run a breathing session for a short duration; pause and resume it.
- [ ] Complete a meditation session and verify it appears in session history.
- [ ] Save a mood check-in and a reflection; verify both remain after relaunch.

## Stage 4: analytics, achievements and reminders
- [ ] Complete habits on multiple dates (or use a test clock) and verify weekly/monthly visuals reflect stored history.
- [ ] Verify achievement progress changes after relevant actions and never decreases because a day was missed.
- [ ] Enable reminders on Android 13+ and accept notification permission; verify a daily WorkManager request is scheduled.
- [ ] Deny notification permission and verify the app remains usable.
- [ ] Change the reminder time while enabled and verify the work is rescheduled.
- [ ] Export JSON and inspect the shared text for locally stored records.
- [ ] Clear all local data, confirm the warning, and verify onboarding returns.

## Empty-state checks
- [ ] First launch with no history shows zero progress without crashing.
- [ ] Empty journeys, habits, routines, mood history and analytics remain readable.
- [ ] Verify small-screen layouts and large font sizes on a physical device.

## Authoring-container checks already completed

- [x] Kotlin parser pass: no Kotlin syntax-parser errors found (Android/Compose symbols cannot be resolved without Gradle dependencies).
- [x] XML parse: all 7 manifest/resource XML files parsed successfully.
- [x] MVVM boundary audit: Compose screens no longer call `AppRepository` directly.
- [x] Stand-alone pure-Kotlin test harness: 7 progress-calculation assertions passed.
- [ ] Full Gradle/JUnit build: not run; Gradle and the Android SDK are absent from the authoring container.
- [ ] Emulator/physical-device UI and notification tests: not run in the authoring container.

## Automated unit tests

Run:

```sh
gradle testDebugUnitTest --no-daemon
```
