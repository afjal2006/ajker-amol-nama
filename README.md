# আজকের আমল নামা (Ajker Amol Nama) — Native Android Studio Project

A production-structured **Kotlin + Jetpack Compose + Material 3** Islamic companion Android application (Min SDK 23 / Android 6.0, Target SDK 35).

## Architecture
- **UI Layer (`ui/`)**: Jetpack Compose Material 3 screens, Islamic green & mint theme (`Color.kt`, `Theme.kt`, `Type.kt`), 5-tab navigation (`হোম`, `ফিচার্স`, `কুরআন`, `দোয়া`, `অন্যান্য`), custom Islamic book + crescent vector logo, animated splash screen.
- **State (`ui/viewmodel/MainViewModel.kt`)**: Unidirectional `StateFlow` state management across prayer times, Quran caching, Duas, Tasbih, Amal tracking, Calendar/Reports, Qibla compass, Zakat, Reminders, and Settings.
- **Data Layer (`data/`)**:
  - `local/AppDatabase.kt`: Room entities & DAOs for daily Amal logs, cached Quran Surahs/Juz, Ayah bookmarks, Tasbih history, and scheduled reminders.
  - `local/UserPreferences.kt`: Jetpack DataStore Preferences for language (`bn` / `en` / `ar`), theme, GPS coordinates, calculation method, font size, vibration, and last-read Quran position.
  - `remote/ApiServices.kt`: Retrofit clients for **Aladhan Prayer Times API** and **AlQuran Cloud API** (`quran-uthmani` + `bn.bengali`).
  - `local/VerifiedIslamicData.kt`: Verified Duas across 10 categories, 99 Asmaul Husna, verified Hadith, Ruqyah, Umrah steps, and Islamic articles.
- **Utilities (`util/`)**:
  - `LocationHelper.kt`: FusedLocationProviderClient GPS + Geocoder.
  - `ReminderWorker.kt`: WorkManager scheduled notifications.
  - `PdfReportExporter.kt`: Native Android `PdfDocument` generator + `FileProvider` share intent.
  - `QiblaSensorHelper.kt`: Accelerometer + Magnetometer sensor fusion + Kaaba bearing calculation.

## How to Build in Android Studio
1. Open the `android-app` folder in **Android Studio Ladybug (2024.2)+** or newer.
2. Allow Gradle Sync to download dependencies (`gradle/libs.versions.toml`).
3. Click **Build > Build Bundle(s) / APK(s) > Build APK(s)** (or run `gradle assembleDebug` / `./gradlew assembleDebug` with Gradle 8.9 and JDK 17).
4. Alternatively, push this folder to GitHub and run the included **Build Ajker Amol Nama Debug APK** GitHub Action to download `app-debug.apk`.
