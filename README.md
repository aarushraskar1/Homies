# HOMIES — Fitness, made consistent.

HOMIES is an Android-first fitness companion with a focused training experience, local workout tracking and a subscription-ready backend foundation.

![HOMIES dashboard preview](screenshots/dashboard.svg)

## Product highlights
- Personal daily mission and training dashboard
- Workout library with session durations and premium gating
- Workout completion logging and local streak / activity stats
- Progress overview
- Google Play Billing integration foundation (monthly and yearly Homies Pro)
- Backend subscription verification and Google Play RTDN foundation
- Dark, high-contrast interface with a restrained lime accent

## Screenshots

| Today dashboard | Training library |
|---|---|
| ![Today](screenshots/dashboard.svg) | ![Training](screenshots/training.svg) |

## Technology

### Android app
- Kotlin
- Jetpack Compose + Material 3
- AndroidX Activity Compose
- DataStore for local persistence
- Kotlin Coroutines + Flow
- Google Play Billing Library

### Subscription backend
- Node.js + TypeScript
- PostgreSQL schema
- Google Play Developer API verification
- Real-time Developer Notifications (RTDN)
- Environment-based secrets configuration

This is a pragmatic modern stack: native Android performance and platform APIs for the app, with a typed service for subscription lifecycle operations. No stack is universally “best”; this combination is selected for a polished Android product and maintainable backend.

## Run locally

Requirements: Android Studio with Android SDK 36 and a compatible JDK; Node.js 20+ for the backend.

```bash
# Android
gradle assembleDebug

# Backend
cd backend
cp .env.example .env
npm install
npm run build
npm start
```

## Google Play setup
Create subscription products `homies_premium_monthly` and `homies_premium_yearly` in Play Console. Configure the service account and Pub/Sub RTDN endpoint before production testing.

## Production checklist
- Replace the development user header with verified user authentication.
- Configure production PostgreSQL credentials and migrations.
- Add privacy policy, terms, account deletion and data export flows.
- Add automated unit, UI and API tests.
- Verify subscription purchase, acknowledgement, restore and expiry with Play license testers.
- Capture device screenshots from release builds before publishing.

## Screenshots note
The SVG screens are design previews for repository documentation, not captured emulator screenshots. Replace them with device captures after running the app on an emulator or phone.
