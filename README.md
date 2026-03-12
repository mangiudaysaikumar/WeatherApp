# Android Weather App

A simple Android weather app demonstrating MVVM architecture, Jetpack Compose, and Retrofit network calls using the [Open-Meteo REST API](https://open-meteo.com/).

## Features

- **MVVM Architecture:** Clean separation of UI, Data, and Network layers.
- **Jetpack Compose UI:** 100% Kotlin Compose for the user interface.
- **State Management:** Loading, Success, and Error states cleanly handled.
- **Pull To Refresh:** Simple mechanism to re-fetch network data.
- **Coroutines & Flow:** Asynchronous data handling.

## Requirements

- Android Studio Iguana / Jellyfish (or newer)
- JDK 17 (embedded with modern Android Studio)

## How to Run

1. **Clone the Repo:**
   ```bash
   git clone <repo_url>
   ```
2. **Open in Android Studio:**
   Select `Open` and navigate to the project root folder.
3. **Sync Gradle:** Let Android Studio download all required build tools and dependencies.
4. **Run on Emulator / Device:** Hit the Run module button.

## API Note

This project uses the purely open `Open-Meteo` API which *does not* require an API Key. No token registration is needed to run the app. Just open, sync, and play!
