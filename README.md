# Stock Price Widgets

A personal Android project that brings a stock quote to the home screen. Choose a US ticker and an accent color; the widget displays its latest price and daily percentage change.

## Features

- Per-widget ticker and accent-color configuration
- Responsive home-screen widget built with Jetpack Glance
- Quote loading, unavailable, and error states
- Cached quotes with background refresh scheduling
- Finnhub quote integration

## Tech Stack

- Kotlin
- Jetpack Compose and Material 3 for the app and configuration screen
- Jetpack Glance for Android home-screen widgets
- WorkManager for background quote refreshes
- SharedPreferences for per-widget settings and cached quote data
- JUnit and Robolectric for unit and widget UI tests

## Build and Run

Requirements: Android Studio, JDK 17, and the Android SDK configured for this project.

The app reads `FINNHUB_API_KEY` from the build environment. Set your own key locally, then build or install:

```powershell
$env:FINNHUB_API_KEY = "your-finnhub-api-key"
.\gradlew.bat testDebugUnitTest assembleDebug
.\gradlew.bat installDebug
```

Add the widget from your launcher's widget picker, enter a ticker, and choose an accent color.

**Credential note:** Gradle injects the API key into the app at build time, so it can be extracted from the resulting APK. Never commit a real key or distribute an APK containing a personal key. For a production app, keep provider credentials on a backend and have the app call that service. Anyone building this project needs to supply their own key and follow Finnhub's terms.

## Tests

```powershell
.\gradlew.bat testDebugUnitTest
```

This is a portfolio project; no license is currently specified.
