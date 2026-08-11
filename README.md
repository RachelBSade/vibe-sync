# VibeSync (djconnect) 🎧

VibeSync is a modern Android application designed to bridge the gap between DJs, Club Owners, and Partygoers. It allows users to discover local DJs, see where they are playing in real-time, and request songs directly from their smartphones.

## 📚 Documentation

*   [Project Overview](PROJECT_OVERVIEW.md) — architecture and file-by-file guide
*   [Testing](TESTING.md) — automated UI test suite and how to run it

## 🚀 Features

### For Partygoers
*   **Discover DJs:** Find DJs nearby based on your current location.
*   **Club Map:** View participating clubs and venues on an interactive map.
*   **Live Requests:** Send song requests to the DJ currently performing.
*   **Vote on Songs:** Upvote requests from other users to influence the playlist.

### For DJs
*   **Live Queue Management:** Receive and manage song requests in real-time.
*   **Performance Analytics:** View stats on song popularity and audience engagement.
*   **Check-in:** Broadcast your current location/club to your followers.

### For Club Owners
*   **Venue Management:** Register your club and manage hosting events.

## 🛠 Tech Stack

*   **Language:** Java / Kotlin
*   **Architecture:** MVVM (Model-View-ViewModel)
*   **Database:** 
    *   **Firebase Firestore:** Real-time DJ and Club data.
    *   **Firebase Realtime Database:** High-speed song request queue.
    *   **Room:** Offline local caching for DJ profiles.
*   **UI/UX:** Material Design 3, Navigation Component, ViewBinding.
*   **Location Services:** Google Maps SDK & Fused Location Provider.
*   **Other Libraries:** Glide (images), Retrofit (API calls), MPAndroidChart (analytics).

## 📦 Setup & Installation

1.  **Clone the repository:**
    ```bash
    git clone https://github.com/RachelBSade/vibe-sync.git
    ```
2.  **Firebase Setup:**
    *   Create a project on the [Firebase Console](https://console.firebase.google.com/).
    *   Add your Android app with package name `com.djconnect`.
    *   Download `google-services.json` and place it in the `app/` directory.
    *   Enable Email/Password and Google Authentication.
3.  **Google Maps API:**
    *   Get an API key from [Google Cloud Console](https://console.cloud.google.com/).
    *   Add your key to `local.properties` as `MAPS_API_KEY=your_key_here`.
4.  **Build:**
    *   Open the project in Android Studio and sync Gradle.
    *   Run the app on an emulator or physical device.

## 🧪 Testing

The project includes:
*   **Unit Tests:** Repository logic and data mapping, tested with Mockito on the JVM.
*   **UI Tests:** Espresso end-to-end journeys for both personas — a DJ (login → live request queue → accept a request → analytics) and a clubber (login → DJ discovery → profile → send a song request) — plus authentication and validation coverage.

Run tests using:
```bash
./gradlew test
./gradlew connectedAndroidTest
```

The UI suite provisions its own test accounts and seed data, and can also be run on a real device in Firebase Test Lab. See [TESTING.md](TESTING.md) for details.

---
*Created as part of the Computer Science Degree project.*
