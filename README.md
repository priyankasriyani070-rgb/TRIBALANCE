# TRIBALANCE

A new Android application project for a Sri Lankan dual-SIM balance dashboard.

## Current status
This archive contains the initial Android Studio project scaffold and a dashboard UI preview.
Network selection, SIM selection controls, and refresh button are UI-only at this stage.
**No live Dialog, Mobitel, or Hutch balance retrieval is implemented.** No balance values are fabricated.

## Technical setup
- Kotlin
- Jetpack Compose
- Android Gradle Plugin 8.7.3
- Kotlin 2.0.21
- Compile SDK 35
- Minimum SDK 26 (Android 8.0)
- Package: `com.tribalance.app`

## Build
Open this project in Android Studio, install Android SDK 35 and JDK 17, then run:
`gradle :app:assembleDebug`

The debug APK is normally created at:
`app/build/outputs/apk/debug/app-debug.apk`

## GitHub Actions
Push this repository to GitHub. The workflow in `.github/workflows/android.yml` builds a debug APK and uploads it as an artifact.

## Important limitations
- SIM selection is not yet connected to Android SubscriptionManager.
- Official operator USSD codes/API endpoints have not yet been verified and integrated.
- USSD reply capture depends on Android version, device manufacturer, carrier support, and permissions.
- The app does not read or send SMS.
- This is a starting project scaffold, not a completed live-balance application.
