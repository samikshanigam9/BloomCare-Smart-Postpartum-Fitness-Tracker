<div align="center">

# 🌸 BloomCare
### Small steps. Gentle progress. A little care every day.

**A smart postpartum wellness tracker built with Java, Android, Firebase & Gemini.**

![Java](https://img.shields.io/badge/Java-11-D66B91?style=flat-square) ![Android](https://img.shields.io/badge/Android-Native-F2B8CF?style=flat-square) ![Firebase](https://img.shields.io/badge/Firebase-Realtime%20Database-F4C76B?style=flat-square) ![Gemini](https://img.shields.io/badge/Gemini-AI%20Logic-B9A6E5?style=flat-square)

[Explore the app](#application-showcase) · [Run locally](#local-setup) · [Architecture](docs/ARCHITECTURE.md) · [Testing](docs/TEST_PLAN.md) · [Benchmark](docs/BENCHMARK.md)

</div>

## 🌷 Why BloomCare?

Postpartum wellness can involve many small daily check-ins. BloomCare brings hydration, gentle activity, weight, recovery and personalized wellness guidance into one native Android experience.

> A portfolio wellness project, not a medical device. The recovery score is an app-defined indicator, not a clinically validated measure.

## 🎬 See BloomCare in Action

[Watch the recorded application walkthrough](https://github.com/user-attachments/assets/561dee99-06bc-4a3e-88bc-0074d2c19371)

## Download BloomCare

[![Android releases](https://img.shields.io/badge/Android-View%20APK%20Releases-D66B91?style=for-the-badge&logo=android&logoColor=white)](https://github.com/samikshanigam9/BloomCare-Smart-Postpartum-Fitness-Tracker/releases)

The signed APK is intended as a portfolio preview. Physical-device testing is pending; Firebase AI features may not work on sideloaded installations. Check the releases page for availability.

## Application Showcase

<p align="center">
<img src="screenshots/01-login.png" width="155" alt="Login">
<img src="screenshots/02-workout-planner.png" width="155" alt="Workout planner">
<img src="screenshots/03-weight-history-fixed.png" width="155" alt="Weight history">
<img src="screenshots/04-recovery-tracker.png" width="155" alt="Recovery tracker">
<img src="screenshots/05-progress-and-history.png" width="155" alt="Progress and history">
</p>

*Actual Android application screenshots. The updated weight-history implementation is available in the repository.*

## ✨ A day with BloomCare

| Step | Experience | Engineering behind it |
| --- | --- | --- |
| 01 · [Say hello](screenshots/01-login.png) | Create an account or sign in | Firebase Authentication and UID-scoped data |
| 02 · Make a daily check-in | Record hydration, sleep, energy and mood | Android input handling and cloud persistence |
| 03 · [Move gently](screenshots/02-workout-planner.png) | Select and complete a workout | Java event handling and Firebase updates |
| 04 · [Track progress](screenshots/03-weight-history-fixed.png) | Log weight and view recent changes | Numeric validation and timestamped history in the newer local build |
| 05 · [Check in with yourself](screenshots/04-recovery-tracker.png) | Calculate an app-defined wellness score | Reusable Java calculator |
| 06 · [Look back](screenshots/05-progress-and-history.png) | Review saved wellness records | Firebase data retrieval and historical views |
| 07 · Explore AI insights | Request personalized general wellness guidance | Firebase AI Logic / Gemini; live response verification pending |

## 🔎 Under the hood

| Evidence | Explore |
| --- | --- |
| Android implementation | [Java source](app/src/main/java/com/samiksha/bloomcare) |
| Interface | [XML layouts](app/src/main/res/layout) |
| Technical decisions | [Architecture and trade-offs](docs/ARCHITECTURE.md) |
| Access control | [Database rules](database.rules.json) |
| Unit test source | [Recovery calculator tests](app/src/test/java/com/samiksha/bloomcare/RecoveryScoreCalculatorTest.java) |
| Performance | [120-record historical benchmark](docs/BENCHMARK.md) |

## Try BloomCare

Clone the repository and configure your own Firebase project following [Local Setup](#local-setup). Run on an Android emulator or device. A recorded walkthrough is linked above. A browser demo and downloadable APK are not yet published.

## Engineering Highlights

- Developed a **Java Android application with 6+ wellness features**, including workout planning, hydration tracking, weight tracking, recovery monitoring, progress/history, profile management, and AI wellness insights.
- Integrated **Firebase Authentication and Firebase Realtime Database** for user-specific storage, real-time synchronization, and timestamped wellness history.
- Implemented a **modular object-oriented Java architecture** across independent Android activities and reusable recovery-score logic.
- Added **personalized AI wellness recommendations** using Firebase AI Logic / Gemini based on saved hydration, sleep, energy, recovery, workout, weight, and profile data.
- Added **Firebase App Check** and per-user Realtime Database security rules.
- Tested Firebase persistence with **120 synthetic wellness records** during development.

## Core Features

- Email/password account creation and login
- User-specific Firebase data under `users/{uid}`
- Hydration tracker
- Weight and progress tracker
- Gentle workout planner
- Recovery tracker
- Sleep, energy, mood, and discomfort inputs
- App-level recovery score
- Progress & History screen
- User profile management
- Personalized AI wellness coach
- AI insight history
- Firebase App Check
- Per-user database access rules

## Tech Stack

- Java 11
- Android Studio
- Android SDK / XML Views
- Material Components
- Firebase Authentication
- Firebase Realtime Database
- Firebase AI Logic
- Gemini
- Firebase App Check
- Google Play Integrity
- JUnit

## Architecture

```text
Login / Create Account
        |
        v
Firebase Authentication
        |
        v
users/{uid}
  |-- profile
  |-- hydration
  |-- weight
  |-- workout
  |-- recovery
  |-- ai
  `-- history
        |
        v
Dashboard + Progress History
        |
        v
Personalized Gemini wellness insight
```

## Firebase Data Model

```text
users
`-- {uid}
    |-- profile
    |   |-- name
    |   |-- age
    |   |-- height
    |   `-- email
    |-- hydration
    |   `-- currentGlasses
    |-- weight
    |   |-- currentWeight
    |   `-- previousWeight
    |-- workout
    |   |-- selectedWorkout
    |   |-- selectedDetails
    |   `-- completed
    |-- recovery
    |   |-- sleepHours
    |   |-- energyLevel
    |   |-- moodScore
    |   |-- painScore
    |   `-- recoveryScore
    |-- ai
    |   |-- latestInsight
    |   `-- generatedAt
    `-- history
        |-- hydration/{pushId}
        |-- weight/{pushId}
        |-- workout/{pushId}
        |-- recovery/{pushId}
        `-- ai/{pushId}
```

## AI Personalization

When the user taps **Generate AI Insight**, the app reads the authenticated user's currently saved wellness data and builds a constrained prompt for Gemini.

The prompt can use:
- Name, age, and height when available
- Current weight
- Hydration progress
- Sleep duration
- Energy level
- Recovery score
- Latest workout and completion status

The user's email and Firebase UID are not included in the AI prompt. The prompt explicitly instructs the model not to invent missing data, diagnose disease, prescribe medication, or represent the recovery score as a clinical measurement.

Generated output is displayed on the dashboard and persisted as the latest insight plus a timestamped AI-history entry.

## Security

Realtime Database rules are included in [`database.rules.json`](database.rules.json):

```json
{
  "rules": {
    "users": {
      "$uid": {
        ".read": "auth != null && auth.uid === $uid",
        ".write": "auth != null && auth.uid === $uid"
      }
    }
  }
}
```

App Check is initialized before other Firebase usage through `BloomCareApplication`.

- `src/debug` uses the App Check **Debug Provider** for emulator development.
- `src/release` uses **Play Integrity**.

Debug App Check tokens must never be committed to the repository.

## Local Setup

1. Clone the repository and open it in Android Studio.
2. Create a Firebase Android app with package name `com.samiksha.bloomcare`.
3. Enable **Email/Password** authentication.
4. Create a Firebase Realtime Database.
5. Enable Firebase AI Logic with the Gemini Developer API.
6. Register the Android app in Firebase App Check.
7. Copy `app/google-services.example.json` to `app/google-services.json` and replace the placeholders with your Firebase project values.
8. In `app/src/main/res/values/strings.xml`, replace the placeholder `firebase_database_url` with your Realtime Database URL.
9. Publish the rules in `database.rules.json`.
10. For emulator development, register the App Check debug token shown in Logcat. Do not commit or share it.

## Tests

The recovery-score logic is isolated in `RecoveryScoreCalculator` for unit testing.

Current tests cover:
- Strong recovery input
- The 65/100 moderate-recovery example
- Status thresholds at 80 and 60

Run locally with:

```bash
./gradlew testDebugUnitTest
```

## Benchmark

The project was tested with **120 synthetic wellness records** stored under a separate benchmark branch during development.

Observed in one Pixel 7 emulator / API 36 test run:
- Write of 120 synthetic records: **2436 ms**
- Read of 120 records: **120 ms**

These are single-run development measurements, not production latency guarantees. Network conditions, emulator/device performance, cache state, backend region, and other runtime factors can affect latency.

See [`docs/BENCHMARK.md`](docs/BENCHMARK.md) for methodology and limitations.

## Project Structure

```text
app/src/main/java/com/samiksha/bloomcare/
|-- LoginActivity.java
|-- MainActivity.java
|-- HydrationActivity.java
|-- WeightActivity.java
|-- WorkoutActivity.java
|-- RecoveryActivity.java
|-- ProfileActivity.java
|-- HistoryActivity.java
`-- RecoveryScoreCalculator.java

app/src/debug/java/com/samiksha/bloomcare/
`-- BloomCareApplication.java

app/src/release/java/com/samiksha/bloomcare/
`-- BloomCareApplication.java
```

## Resume-Ready Project Entry

**BloomCare - Smart Postpartum Fitness Tracker | Java, Android Studio, Firebase, Gemini**

- Developed a Java Android application with 6+ wellness features, including workout planning, hydration tracking, weight tracking, recovery monitoring, progress history, and personalized AI wellness insights.
- Integrated Firebase Authentication and Realtime Database for user-specific storage, real-time synchronization, and timestamped wellness records.
- Implemented personalized AI wellness recommendations using Firebase AI Logic / Gemini, with Firebase App Check and per-user database security rules.

## Current Scope

BloomCare is a portfolio/learning project focused on Android engineering, Firebase integration, data modeling, authentication, and responsible AI integration. It does not replace professional medical care and does not provide clinical recommendations.


---

## Engineering Evidence

| Evidence | Status |
|---|---|
| Android source code | Available |
| Application screenshots | Available |
| Technical architecture | Documented |
| Firebase database schema | Documented |
| Security rules | Available |
| Unit test source | Available |
| Historical benchmark | Documented |
| Local debug build and unit test task | Successful (developer-reported) |
| Video demonstration | Recorded; attachment playback not independently verified |
| Downloadable APK | Pending |
| Latest weight-history source | Synchronized |

### Technical Documentation

- [System Architecture](docs/ARCHITECTURE.md)
- [Testing and Verification Plan](docs/TEST_PLAN.md)
- [Performance Benchmark](docs/BENCHMARK.md)
- [Firebase Security Rules](database.rules.json)

BloomCare is a wellness-support engineering project, not a medical diagnostic application.

