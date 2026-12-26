# Flight Search App

An Android development project demonstrating a searchable airport directory, route selection and favorite destination pairs.

## Implemented features

- Search airports by name or IATA code.
- Display airport suggestions and select a departure airport.
- Browse destination airports and toggle favorite route pairs.
- Display saved favorites when no search is entered.
- Handle back navigation and the empty-results state.

## Technical approach

- **Kotlin and Jetpack Compose:** declarative Material UI.
- **ViewModel and coroutines:** UI state and asynchronous application logic.
- **Room (SQLite):** local database layer for airport and favorite data.
- **DataStore:** preferences dependency in the app configuration.
- **AndroidX / JUnit:** test infrastructure.

This is a learning project, not a live airline booking or real-time flight availability service.

## Run locally

1. Clone the repository and open it in Android Studio.
2. Install Android SDK 36 and sync Gradle.
3. Choose an Android emulator or device (API 24+).
4. Run the app module.

A fresh build and runtime test were not performed for this documentation update.

## Portfolio focus

Database-backed search, application state, data modeling, reactive UI and mobile development.
