# StudyMate

StudyMate is an educational quiz application for university-level learners. It supports memory retention and problem-solving through short multiple-choice quizzes while demonstrating modern Android development practices.

## Core screens
- Landing Page: app purpose, privacy information and shortcuts.
- Activity Screen: interactive multiple-choice quiz with feedback.
- Settings Screen: difficulty, quiz length, sound preference and dark mode.
- User Statistics Screen: accuracy, completed quizzes, question totals and recent results.

## Technology
- Kotlin
- Jetpack Compose + Material Design 3
- Navigation Compose
- MVVM-style ViewModels + Repository pattern
- Hilt dependency injection
- Retrofit + OkHttp for HTTPS networking
- Open Trivia DB for online questions
- Room database for quiz results and mistakes
- DataStore Preferences for settings
- JUnit model tests + Android Room instrumentation test

## Ethical and professional design
- No account is required.
- No name, email, location or advertising identifier is collected by StudyMate.
- Learning history is stored locally and can be deleted by the user.
- Network requests use HTTPS.
- Online question loading has an offline fallback so learning is not blocked by connectivity.
- The app avoids forced notifications, streak pressure, advertisements and manipulative dark patterns.
- Clear feedback, readable typography and Material components support accessibility.

## Architecture
`Compose UI -> ViewModel -> Repository -> Retrofit / Room`

Settings use `Compose UI -> SettingsViewModel -> SettingsRepository -> DataStore`.

## Run in Android Studio
1. Open the `StudyMate` folder in Android Studio.
2. Allow Gradle sync to finish.
3. Install Android SDK 35 if Android Studio requests it.
4. Run the `app` configuration on an emulator or Android device (API 26+).

## Testing
Run local unit tests:
`./gradlew test`

Run Android instrumentation tests on an emulator/device:
`./gradlew connectedAndroidTest`

## API
StudyMate uses Open Trivia DB (`https://opentdb.com/`) for external quiz content. If the request fails, the repository returns bundled educational questions so the activity remains usable offline.
