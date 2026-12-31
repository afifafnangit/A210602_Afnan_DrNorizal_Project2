# QuizShake (Project 2)

**Name:** Muhammad Afif Afnan bin Mohd Zailani  
**Matric No.:** A210602  
**Programme:** CS-NT  
**Instructor:** Dr. Norizal  
**Course:** Mobile Programming, FTSM, UKM

## Description

QuizShake is a quiz app built with Kotlin and Jetpack Compose. Project 2 extends Project 1 with live questions from the internet, local and cloud storage, and a motion sensor.

## SDG theme

**SDG 4: Quality Education.** Students need fresh questions and a reason to keep practising, and their progress should not disappear when the app closes. QuizShake loads live trivia, saves progress on the device, shares scores with a community and lets students shake the phone to continue.

## Features

- **7 screens** (Navigation Compose): Home, Subjects, Quiz, Result, Progress, Live Trivia and Leaderboard
- **Local persistence (Room):** quiz attempts and saved questions stay after the app is closed (Entity, DAO, Database, Repository)
- **Web API (Retrofit):** the Live Trivia screen loads five questions from the Open Trivia Database and the user can play them
- **Cloud (Firebase Firestore):** the Leaderboard screen shares the player's total points and reads the top 20 players in real time
- **Sensor (accelerometer):** after answering a question, shake the phone to go to the next question
- Save a question for review on the Quiz screen and see it on the Progress screen
- Custom Material 3 theme and Card layouts
- One shared `QuizViewModel` (StateFlow) with a Repository layer

## Setup

1. Install the latest stable Android Studio.
2. Clone this repository and open the project folder in Android Studio.
3. **Firebase (required, the file `../../../../../../../../../Downloads/google-services.json` is not included in this repository):**
   1. Create a project in the [Firebase console](https://console.firebase.google.com).
   2. Add an Android app with the package name `com.example.a210602_afnan_drnorizal_project2`.
   3. Download `../../../../../../../../../Downloads/google-services.json` and place it in the `app/` folder.
   4. Open **Firestore Database**, choose **Create database**, and start in **test mode**.
4. Wait for Gradle to sync, then run the app on an emulator or a device with internet access.
5. To test the shake sensor on an emulator, use Extended controls, then Virtual sensors. A physical device is easier.

## Tech stack

Kotlin, Jetpack Compose, Material Design 3, Navigation Compose, ViewModel, StateFlow, Coroutines, Room (with KSP), Retrofit and Gson, Firebase Cloud Firestore, SensorManager (accelerometer)

## Notes and limitations

- The Open Trivia API allows one request every five seconds, so loading questions too quickly shows a "Too many requests" message.
- The Firestore rules are in test mode (open access for 30 days). A real app would need sign-in and stricter rules.
- The leaderboard uses the player's name as the document id, so two players with the same name share one row.
- Live Trivia questions are not stored. They are loaded fresh each time.

## Credits

Questions from the [Open Trivia Database](https://opentdb.com), licensed under CC BY-SA 4.0.
