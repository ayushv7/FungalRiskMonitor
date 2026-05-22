# Fungal Risk Monitoring System - Android App

Real-time agricultural fungal growth risk monitoring system using AI-powered analysis and Firebase real-time database.

## Overview

This Android application monitors sensor data from ESP32 devices deployed in grain storage silos. It:

- **Receives** live environmental data (VOC, humidity, temperature) via Firebase Realtime Database
- **Analyzes** readings using Groq AI (Llama 3.3)
- **Alerts** farm operators with AI-powered risk assessments
- **Manages** data history (maintains rolling log of last 50 entries)
- **Displays** intuitive premium IoT dashboard with Glassmorphism support

## Features

✅ **Real-time Monitoring**
- Firebase real-time database listener
- Instant data visualization with Material 3 design
- Live VOC, humidity, temperature analytics

✅ **AI Risk Analysis**
- Groq AI integration for advanced fungal risk assessment
- Context-aware chatbot with multilingual support
- Speech-to-Text and Text-to-Speech for enhanced accessibility

✅ **Premium UI/UX**
- Glassmorphism theme option for a high-end IoT feel
- Light and Dark mode support
- Animated line charts for trend analysis
- Intelligent Fungal Risk Meter (1-100 score)

✅ **Reliable Notifications**
- Foreground Service for continuous background monitoring
- Priority-based alerts with direct app navigation
- Automatic history management (FIFO logic)

## Architecture

### Tech Stack

```
Language: Kotlin
IDE: Android Studio
Database: Firebase Realtime Database
AI API: Groq AI (Llama 3.3)
Networking: Retrofit + OkHttp
Async: Coroutines & Flow
UI: XML Layouts, ViewBinding, Material 3
Graphs: MPAndroidChart
Animations: Lottie
```

### Project Structure

```
com.fungalrisk.monitor/
├── data/
│   ├── model/           # Data models (SensorReading, RiskAnalysis, ChatMessage)
│   └── repository/      # Firebase & API logic (SensorRepository)
├── network/            # API services (GroqApiService)
├── service/            # Foreground monitoring service
├── ui/
│   ├── MainActivity     # Navigation host
│   ├── SplashActivity   # Theme-aware entry screen
│   ├── fragment/        # Home, Analytics, Chat, History, Settings
│   └── adapter/         # RecyclerView adapters (Readings, Chat)
└── util/              # Helpers (Notifications, ConfigManager)
```

## Setup Instructions

1. **Firebase Project**
   - Create a Firebase project at console.firebase.google.com
   - Add an Android app and download `google-services.json`
   - Place `google-services.json` in the `app/` directory
   - Enable **Realtime Database** and **Anonymous Authentication**

2. **Groq API Key**
   - Obtain an API key from Groq Console
   - Enter this key in the app's **Settings** screen

3. **Build & Run**
   - Open in Android Studio
   - Sync Gradle and run on device/emulator

## Security & Privacy

- **No Hardcoded Keys**: API keys are stored securely on the device using `EncryptedSharedPreferences`.
- **Git Safety**: `google-services.json` and `local.properties` are included in `.gitignore` to prevent accidental exposure.
- **Anonymous Auth**: Uses Firebase Anonymous Authentication for secure, sign-up-free database access.

## License

This project is provided as-is for agricultural monitoring purposes.

---

**Status:** Production Ready | **UI:** Premium Material 3 / Glassmorphism
