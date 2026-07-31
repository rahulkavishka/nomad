# Nomad: Android Travel Planner ✈️📍

**Nomad** is a comprehensive, all-in-one Android travel planning application built with Java and Android Jetpack. It empowers users to manage trips, create day-to-day itineraries, track expenses, manage packing checklists, monitor real-time weather forecasts, explore popular travel destinations, and interact with an AI-powered travel assistant named **"Nora"**.

<p float="left">
  <img src="https://res.cloudinary.com/dagj9begy/image/upload/f_auto,q_auto/v1766152362/no1_c6ipom.png" width="600" />
  <img src="https://res.cloudinary.com/dagj9begy/image/upload/f_auto,q_auto/v1766152367/no2_bjcwmu.png" width="600" />
  <img src="https://res.cloudinary.com/dagj9begy/image/upload/f_auto,q_auto/v1766152369/no3_eg9pcy.png" width="600" />
</p>

---

## 🌟 Core Features

### 1. User Onboarding & Home Dashboard
* **Splash Screen**: Seamless launch routing first-time users to onboarding or returning users to the dashboard.
* **User Onboarding**: One-time profile setup storing user name, email, and age into `SharedPreferences`.
* **Home Dashboard**: Displays overview cards summarizing total trips, upcoming journeys, and total money spent alongside a list of active trips.
* **Bottom Navigation Bar**: Persistent navigation across Home, Explore, Statistics, and Profile sections.

### 2. Full Trip Management (CRUD)
* **Add Trip**: Select from valid destinations fetched dynamically from Firebase Realtime Database or add custom entries. Saved locally in SQLite and synchronized to the cloud.
* **View & Delete Trips**: Interactive `CardView` list of all planned trips with options to delete entries locally and in the cloud.
* **Dynamic Spent Tracker**: Automatically calculates and aggregates total expenditure across all trip expenses.

### 3. Comprehensive Trip Detail System (4-Tab Layout)
Tapping any trip opens `TripDetailsActivity` with a 4-tab interface:
* 🗺️ **Itinerary**: Day-by-day itinerary planner with Google Places location picking via `MapPickerActivity`.
* 💰 **Expenses**: Expense tracking with category breakdown (Food, Transport, Lodging, etc.) and a real-time budget progress bar.
* 📋 **Packing**: Interactive checklist grouped by category with item progress bars and auto-strikethrough formatting.
* ☀️ **Weather**: Current weather conditions and a 5-day forecast powered by OpenWeatherMap API.

### 4. App-Wide Features
* 🔍 **Explore Screen**: Displays curated popular destinations loaded from Firebase in a grid layout.
* 📊 **Statistics Dashboard**: Visual analytics featuring trip counters, expenditure breakdown by category, and monthly spending charts using `MPAndroidChart`.
* 🤖 **"Nora" AI Travel Assistant**: Full-screen AI chat assistant powered by OpenAI (`gpt-3.5-turbo`) to answer travel-related questions and provide itinerary recommendations.

---

## 🛠️ Tech Stack & Dependencies

* **Language**: Java 11 / 21
* **Platform**: Android SDK (minSdk: 28, targetSdk: 36)
* **Local Database**: SQLite (`SQLiteOpenHelper`)
* **Cloud Infrastructure**: Firebase Realtime Database & Storage
* **APIs**:
  * Google Maps & Places API (`play-services-maps`, `places`)
  * OpenWeatherMap API
  * OpenAI API (`gpt-3.5-turbo`)
* **Libraries**:
  * `Glide` (Image loading & caching)
  * `Volley` (HTTP networking)
  * `MPAndroidChart` (Data visualization)
  * `Material Components` for Android

---

## 🔐 Environment Setup & Secrets Configuration

API keys are securely managed via `local.properties` and injected into the app using Gradle's `BuildConfig` and `manifestPlaceholders`.

### 1. Configure `local.properties`
Create or update `local.properties` in the root directory with your secret keys:

```properties
sdk.dir=C\:\\Users\\Admin\\AppData\\Local\\Android\\Sdk

MAPS_API_KEY=YOUR_GOOGLE_MAPS_API_KEY
WEATHER_API_KEY=YOUR_OPENWEATHERMAP_API_KEY
OPENAI_API_KEY=YOUR_OPENAI_API_KEY
```

### 2. Firebase Configuration
Ensure your `google-services.json` file is placed inside the `app/` directory (`app/google-services.json`).

---

## 🚀 Building & Running

### Prerequisites
* Android Studio Ladybug / Jellyfish or later
* JDK 17 or JDK 21
* Android Emulator or physical device (API Level 28+)

### Command Line Build
```bash
# Clone the repository
git clone https://github.com/your-org/TravelPlannerApp.git
cd TravelPlannerApp

# Assemble Debug APK
./gradlew assembleDebug

# Install on connected emulator or device
./gradlew installDebug
```

---

## 📁 Repository Structure

```
TravelPlannerApp/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/travelplannerapp/   # Application source code
│   │   ├── res/                                 # Layouts, drawables, values, & strings
│   │   └── AndroidManifest.xml                  # App manifest
│   ├── build.gradle.kts                         # App module Gradle configuration
│   └── google-services.json                     # Firebase configuration
├── gradle/                                      # Gradle wrapper files
├── build.gradle.kts                             # Root Gradle configuration
├── local.properties                             # Secret keys & SDK paths (ignored by Git)
├── gradle.properties                            # Project build settings
└── README.md                                    # Project documentation
```
