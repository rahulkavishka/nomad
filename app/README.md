# Nomad: App Module Documentation

This module contains the Android application code for **Nomad Travel Planner**.

For the primary repository documentation, setup guides, and secret key configurations, please refer to the [Root README.md](../README.md).

## Core Modules & Packages

* `com.example.travelplannerapp`
  * `MainActivity`: Main dashboard hosting trip lists, statistics summary, and Nora AI chatbot entrance.
  * `SplashActivity` & `GetUserDetailsActivity`: Onboarding flow.
  * `TripDetailsActivity`: 4-Tab detailed view (`ItineraryFragment`, `ExpensesFragment`, `PackingFragment`, `WeatherFragment`).
  * `ExploreActivity` & `StatisticsActivity`: Global destination discovery and spending analytics.
  * `DatabaseHelper` & `FirebaseHelper`: Data storage engines (SQLite & Firebase).