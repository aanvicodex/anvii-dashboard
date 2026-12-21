# Anvii Dashboard — Android APK

Colorful Glory Bot Dashboard app built with **Android + Chaquopy (Python)**.

## Features

- 🎨 **Colorful UI** — Anvii branded purple/pink gradient theme
- 🤖 **Bot Count Input** — default 8 (recommended)
- 🏰 **Guild ID** — optional guild setup
- 🌐 **Server / Region** — IND, BD, PK, US, EU, SG
- 🚀 **Start Background** — runs engine in **foreground service** (keeps running even when screen is off)
- ⏹ **Stop** — stops the background engine anytime
- 📊 **Live Stats** — Online bots, Offline bots, Matches complete
- 📜 **Engine Logs** — real-time console output
- 📱 **Persistent Notification** — shows engine status while running in background

## Tech Stack

- **Android** (Kotlin + Jetpack Compose + Material3)
- **Chaquopy** — Python for Android (embeds Python 3.11)
- **Engine** — recovered `.pyc` files from `/storage/emulated/0/11/Glory/`
- **GitHub Actions** — automatic APK builds

## Project Structure

```
anvii_dashboard/
├── app/
│   ├── src/main/
│   │   ├── java/com/anvii/dashboard/MainActivity.kt   <- Compose UI
│   │   ├── res/                                        <- Colors, themes, strings
│   │   ├── assets/engine/                              <- .pyc + .py engine files
│   │   │   ├── account_creator.pyc
│   │   │   ├── cookies_pool.pyc
│   │   │   ├── main.pyc
│   │   │   ├── mobile_bridge.pyc
│   │   │   ├── region_data.pyc
│   │   │   ├── runtime_guard.py
│   │   │   └── suresh_custom.py
│   │   └── python/
│   │       └── main.py                                 <- Python entry point
│   └── build.gradle
├── build.gradle                                        <- Project Gradle
├── settings.gradle
├── gradle.properties                                   <- Chaquopy Python 3.11
├── gradlew                                             <- Gradle wrapper
├── .github/workflows/build.yml                         <- CI/CD
└── README.md
```

## Local Build

```bash
cd /storage/emulated/0/11/Glory/anvii_dashboard/

# Generate Gradle wrapper (first time only)
gradle wrapper --gradle-version 8.2 --distribution-type bin

# Build debug APK
./gradlew assembleDebug

# Output APK:
# app/build/outputs/apk/debug/app-debug.apk
```

## GitHub Actions Build

1. Push this project to a GitHub repository
2. Go to **Actions** → **Build Anvii Dashboard APK** → **Run workflow**
3. Download APK from **Artifacts**

## How It Works

### Foreground Service (Background Run)

The app uses an Android **Foreground Service** (`BackgroundEngineService`) so the engine keeps running even when:
- App is minimized
- Screen is locked/off
- User switches to another app

**Flow:**
1. User taps "🚀 START BACKGROUND" — starts `BackgroundEngineService` as a foreground service
2. A persistent notification appears showing engine status
3. Chaquopy starts Python 3.11 interpreter inside the service
4. Engine creates bots in background thread
5. User can tap "⏹ STOP" anytime to stop the engine

### Normal Flow

1. Android UI (Jetpack Compose) collects bot count, guild ID, server
2. Chaquopy starts Python interpreter
3. `main.py` loads `mobile_bridge.pyc`, `account_creator.pyc` etc. from `assets/engine/`
4. Engine creates guest accounts on the selected server
5. Results display in the dashboard UI

## Requirements

- Android SDK API 24+
- JDK 17
- Chaquopy plugin (in Gradle)
- `.pyc` engine files (already included)
