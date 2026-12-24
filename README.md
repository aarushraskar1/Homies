# HOMIES — Fitness, made consistent.

HOMIES is an Android-first fitness companion built around a calm, premium training experience: charcoal surfaces, restrained lime accents, strong typography and focused workout cards.

![HOMIES dashboard preview](screenshots/dashboard.svg)

## Implemented in the Android app
- HOMIES dashboard with daily mission and matching charcoal/lime visual system
- Bottom navigation: Today, Train and Progress
- Workout library with Push, Pull, Legs, Conditioning and Mobility sessions
- Workout detail flow with exercise checklist, sets/reps guidance and session completion
- Persistent workout count, training minutes and consecutive-day streak using DataStore
- Progress overview and weekly four-session target indicator
- Homies Pro gating for premium workout plans
- Google Play Billing integration foundation (monthly and yearly subscription product IDs)

## Screenshots

| Today dashboard | Training library |
|---|---|
| ![Today](screenshots/dashboard.svg) | ![Training](screenshots/training.svg) |

The SVGs are design previews of the Android UI. They are not screenshots captured from a running emulator. Capture device screenshots from a release build before store submission.

## Technology

### Android
- Kotlin
- Jetpack Compose + Material 3
- AndroidX Activity Compose and Navigation components
- DataStore Preferences for local workout history and stats
- Kotlin Coroutines + Flow
- Google Play Billing Library

### Subscription service foundation
- Node.js + TypeScript + Express
- PostgreSQL entitlement schema
- Google Play Developer API verification
- Google Play Real-time Developer Notifications (RTDN)

This is a pragmatic modern stack for an Android-first fitness product. Native Android provides platform integration and responsive UI; TypeScript keeps the subscription service maintainable.

## Run locally

Requirements: Android Studio, Android SDK 36, compatible JDK and Gradle.

```bash
gradle assembleDebug
```

Install the generated APK from `app/build/outputs/apk/debug/app-debug.apk`.

Backend:

```bash
cd backend
cp .env.example .env
npm install
npm run build
npm start
```

## Google Play setup
Create subscription products `homies_premium_monthly` and `homies_premium_yearly` in Play Console and configure the backend service account and Pub/Sub RTDN before production testing.

## Before public launch
- Implement verified user authentication and connect billing receipts to the signed-in account.
- Persist workout history records, not only aggregate counters.
- Add nutrition logging, profile/onboarding and gym owner/trainer administration if those modules are in launch scope.
- Add unit, UI and API tests and run an Android release build on physical devices.
- Add privacy policy, terms, account deletion and data export flows.
- Verify purchases, acknowledgement, restore, renewal and expiry with Play license testers.
- Configure production database migrations, monitoring and deployment secrets.

**Status:** Interactive Android MVP foundation. The repository has been updated, but a successful emulator/device build and production deployment have not been verified from this environment.
