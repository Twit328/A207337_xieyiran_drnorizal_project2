# 🌍 Language Learning App (Project 2 — SDG 4: Quality Education)

**Course:** TM2213 Mobile Programming  
**Student:** Xie Yiran (`A207337`)  
**Lecturer:** Dr. Norizal  
**SDG Theme:** SDG 4 — Quality Education

An Android language learning application built with **Jetpack Compose** featuring **7 UI screens** and integrating **4 core mobile programming pillars**: local database persistence, REST API networking, cloud synchronization, and hardware sensor interaction.

---

## ✨ 4 Core Technical Pillars

| Pillar | Technology | Implementation |
| :--- | :--- | :--- |
| **Local Persistence** | Room Database (`v2.7.0+`) | Stores learned vocabulary (`WordEntity`) offline with full **CRUD** operations (Create, Read, Update `isMastered` status, Delete). Data persists across app restarts. |
| **REST API Networking** | Retrofit + Gson + Free Dictionary API | Fetches live English word definitions, phonetics, and example sentences from `https://api.dictionaryapi.dev/`. Includes loading states, error handling, and one-tap save to Room. |
| **Cloud Integration** | Firebase Firestore | Real-time community word bank (`community_words` collection). Users can share saved Room words to the cloud and like community entries with live sync updates. |
| **Hardware Sensor** | Accelerometer (`Sensor.TYPE_ACCELEROMETER`) | `ShakeDetector` on the Practice screen detects phone shakes (`1.3f` threshold, `SENSOR_DELAY_GAME`) and automatically fills in a random Spanish word and meaning. |

---

## 📱 7-Screen Architecture

1. **Home** — Student profile header, daily goals, Unit 1 course progress with expandable outline, and quick navigation.
2. **Practice** — Vocabulary input form, **Shake Sensor** random word generator, and Room database save.
3. **API Dict** — Live dictionary search powered by **Retrofit** with loading spinner, error handling, and save-to-Room button.
4. **Review** — Offline **Room** vocabulary list with Master/Unmark, Delete, and **Share to Cloud** actions.
5. **Cloud** — Real-time **Firebase Firestore** community word bank with live like counter.
6. **Stats** — Real-time XP, study time, and progress calculator derived from Room records.
7. **Profile** — Student details and summary statistics (Room words saved & live cloud words).

---

## 🛠️ Tech Stack

- **Language:** Kotlin `2.2.10`
- **UI Framework:** Jetpack Compose + Material 3 + Navigation Compose
- **Local DB:** Room `2.7.0+` (`room-runtime`, `room-ktx`, `room-compiler` via KSP)
- **Networking:** Retrofit + Gson Converter
- **Cloud Backend:** Firebase Firestore (Test Mode)
- **Sensor API:** Android `SensorManager` (`TYPE_ACCELEROMETER`)
- **Build System:** Android Gradle Plugin (AGP) `9.4.1`

---

## 🚀 How to Run Locally

1. Clone this repository and open it in **Android Studio**.
2. Ensure `android.permission.INTERNET` is declared in `AndroidManifest.xml`.
3. Add your `google-services.json` from Firebase Console (with **Firestore Database** created in **Test Mode**) into the `app/` directory.
4. Confirm `gradle.properties` includes `android.disallowKotlinSourceSets=false` for KSP compatibility with AGP `9.4.1`.
5. Click **Sync Now**, then **Run** on an Android emulator or physical device.

---

## 🎥 Submission Links

- **VSR Demo Video :** https://youtu.be/kKOIcoXu--8
- **e-Portfolio:** https://twit328.github.io/eportfolio/
