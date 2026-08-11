# VibeSync (djconnect) — Project Overview

Java · MVVM · Navigation Component · Firebase (Auth, Firestore, Realtime Database) · Room

All paths are relative to the project root `vibe-sync/`.

---

## 1. Architecture in one picture

```
Fragment (UI only)
   ↕ observes LiveData / calls methods
ViewModel (state + business logic)
   ↕
Repository  ──► Room (offline cache)
   └────────►  Firebase (Firestore / Realtime DB / Auth)
```

One Activity (`MainActivity`) hosts every screen; the screens themselves are
Fragments swapped by the Navigation Component. Fragments never talk to Firebase
directly — they observe a ViewModel.

---

## 2. Application & navigation shell

| Path | What it does |
|---|---|
| `app/src/main/java/com/djconnect/DjConnectApplication.java` | Application subclass that runs once at process start. Registers Material 3 dynamic colour before any Activity is created. |
| `app/src/main/java/com/djconnect/ui/discover/MainActivity.java` | The single Activity and navigation shell — wires the `NavController`, bottom navigation, connectivity Snackbar and FCM token refresh. Contains no auth or business logic by design. |
| `app/src/main/AndroidManifest.xml` | Declares the app class, the one exported launcher Activity, permissions (internet, location) and the Maps API key placeholder. |
| `app/src/main/res/navigation/nav_graph.xml` | The whole navigation map: 7 destinations and the actions between them, starting at `loginFragment`. Auth screens are popped off the back stack after login so Back exits the app instead of returning to the form. |
| `app/src/main/res/layout/activity_main.xml` | Holds the `FragmentContainerView` (the NavHost) plus the `BottomNavigationView`. |
| `app/src/main/res/menu/bottom_nav_menu.xml` | Three bottom-nav items whose IDs match nav-graph destination IDs, which is what lets `NavigationUI` wire them up automatically. |

---

## 3. Model layer (plain data objects)

| Path | What it does |
|---|---|
| `app/src/main/java/com/djconnect/model/User.java` | The user profile stored at `users/{uid}` in Firestore, carrying email, display name, FCM token and `role`. The role field is what drives which home screen a user lands on. |
| `app/src/main/java/com/djconnect/model/Dj.java` | A DJ profile: name, bio, genre list, rating, live flag and current club. Implements `Serializable` so it can be passed between fragments in a `Bundle`. |
| `app/src/main/java/com/djconnect/model/Club.java` | A venue with name, address and latitude/longitude. The coordinates feed both the map markers and the distance sorting. |
| `app/src/main/java/com/djconnect/model/SongRequest.java` | One song request: title, artist, genre, timestamp, status and vote count. Shared by the clubber who sends it and the DJ who accepts it. |
| `app/src/main/java/com/djconnect/model/Vote.java` | Records that a given user voted for a given request, used to stop double-voting. |

All models use `@PropertyName` so Java camelCase maps to snake_case database fields.

---

## 4. Data layer

| Path | What it does |
|---|---|
| `app/src/main/java/com/djconnect/repository/DjRepository.java` | The single source of truth for DJ data — fetches from Firestore, caches into Room, and merges both into one `LiveData`. Also computes distance from the user to each DJ's club and sorts by it. |
| `app/src/main/java/com/djconnect/data/local/AppDatabase.java` | The Room database singleton (`vibe_sync_db`). Exists so the Discover tab still works with no signal. |
| `app/src/main/java/com/djconnect/data/local/DjDao.java` | Room DAO with three operations: read all DJs as `LiveData`, bulk insert, delete all. |
| `app/src/main/java/com/djconnect/data/local/DjEntity.java` | The Room table row for a DJ, with the genre list flattened to a comma-joined string. |

---

## 5. ViewModels (business logic)

| Path | What it does |
|---|---|
| `app/src/main/java/com/djconnect/viewmodel/AuthViewModel.java` | Owns everything authentication: email/password sign-in and registration, Google token exchange, password reset, role saving, and Firebase error translation. Decides where the user goes next and publishes it as a one-shot navigation event. |
| `app/src/main/java/com/djconnect/viewmodel/DjViewModel.java` | Exposes the DJ list (plain or distance-sorted) and a loading flag to `DjListFragment`. An `AndroidViewModel` because the repository needs a Context for Room. |
| `app/src/main/java/com/djconnect/viewmodel/RequestViewModel.java` | Subscribes to the live song-request queue in Realtime Database and pushes updates as `LiveData`. Also handles accept/decline status changes and vote transactions. |
| `app/src/main/java/com/djconnect/viewmodel/AnalyticsViewModel.java` | Aggregates a DJ's requests into two statistics: count per genre and count per hour. Emits them as maps the chart fragment renders. |

---

## 6. UI — Fragments

### Authentication

| Path | What it does |
|---|---|
| `app/src/main/java/com/djconnect/ui/auth/LoginFragment.java` | The app's start destination — validates input, calls `AuthViewModel`, and routes a returning user straight to their role's home screen. Also runs the Google Credential Manager flow. |
| `app/src/main/java/com/djconnect/ui/auth/RegisterFragment.java` | Email/password sign-up with confirm-password matching. On success the ViewModel creates the UID-keyed Firestore profile and sends the user to role selection. |
| `app/src/main/java/com/djconnect/ui/auth/RoleSelectionFragment.java` | Three tappable cards — Partygoer, DJ, Club Owner. Saves the choice to `users/{uid}` and navigates to the matching home screen. |

### Discovery (clubber side)

| Path | What it does |
|---|---|
| `app/src/main/java/com/djconnect/ui/discover/DjListFragment.java` | The DJ discovery screen; requests location permission and shows DJs sorted by distance, falling back to an unsorted list if location is unavailable. Handles loading and empty states. |
| `app/src/main/java/com/djconnect/ui/discover/DjDetailFragment.java` | A single DJ's profile with photo, bio, genre chips and their public song queue. The floating action button opens the send-request sheet. |
| `app/src/main/java/com/djconnect/ui/discover/ClubMapFragment.java` | Google Map with a marker per club loaded from Firestore. Centres on the user's location when permission is granted. |
| `app/src/main/java/com/djconnect/ui/discover/DjAdapter.java` | RecyclerView adapter for the DJ list — binds photo, name, current club and builds a genre chip per genre. Exposes a click listener used to open the detail screen. |

### Requests (DJ side)

| Path | What it does |
|---|---|
| `app/src/main/java/com/djconnect/ui/requests/RequestQueueFragment.java` | The DJ's live queue, updating in real time as clubbers send requests. Also holds the "check in to a club" action that marks the DJ live at a venue. |
| `app/src/main/java/com/djconnect/ui/requests/SendRequestFragment.java` | A bottom sheet where a clubber enters song, artist, genre and an optional message. Writes the request to `requests/{djId}` in Realtime Database. |
| `app/src/main/java/com/djconnect/ui/requests/RequestAdapter.java` | RecyclerView adapter used by both sides — a `isDjView` flag switches between Accept/Decline buttons and the vote control. Binds title, artist, status and relative time. |

### Analytics

| Path | What it does |
|---|---|
| `app/src/main/java/com/djconnect/ui/analytics/AnalyticsFragment.java` | Renders the two MPAndroidChart views from `AnalyticsViewModel` data. Pure presentation — all aggregation happens in the ViewModel. |

---

## 7. Utilities

| Path | What it does |
|---|---|
| `app/src/main/java/com/djconnect/util/Event.java` | A one-shot LiveData wrapper so navigation and error events fire once instead of re-firing on rotation. |
| `app/src/main/java/com/djconnect/util/NetworkMonitor.java` | Wraps `ConnectivityManager` as a `LiveData<Boolean>` of online status, which `MainActivity` turns into the offline Snackbar. |

---

## 8. Layouts

| Path | What it does |
|---|---|
| `app/src/main/res/layout/activity_main.xml` | NavHost + bottom navigation, the frame every screen lives in. |
| `app/src/main/res/layout/fragment_login.xml` | Branded login screen: logo, outlined email/password fields with icons, forgot-password, Google button and a blocking loading overlay. |
| `app/src/main/res/layout/fragment_register.xml` | Sign-up form with password and confirm-password fields, both with visibility toggles. |
| `app/src/main/res/layout/fragment_role_selection.xml` | Three Material cards with icon, title and description for the three roles. |
| `app/src/main/res/layout/fragment_dj_list.xml` | **Contains the DJ list RecyclerView**, plus a loading spinner and an empty-state `ViewStub`. |
| `app/src/main/res/layout/item_dj.xml` | **The row layout for one DJ** — card with photo, name, current club and a genre chip group. |
| `app/src/main/res/layout/fragment_dj_detail.xml` | Collapsing toolbar with the DJ photo, bio, genre chips, **the public request RecyclerView**, and the send-request FAB. |
| `app/src/main/res/layout/fragment_request_queue.xml` | **The DJ's queue RecyclerView**, check-in button, loader and empty-state stub. |
| `app/src/main/res/layout/item_request.xml` | **The row layout for one song request** — title, artist, status, time, plus either Accept/Decline or the vote control. |
| `app/src/main/res/layout/fragment_send_request.xml` | The bottom-sheet form: song, artist, genre dropdown, optional message, submit button. |
| `app/src/main/res/layout/fragment_club_map.xml` | Full-screen `SupportMapFragment` with a "my location" FAB. |
| `app/src/main/res/layout/fragment_analytics.xml` | Two cards holding a pie chart (genres) and a bar chart (requests per hour). |
| `app/src/main/res/layout/layout_empty_state.xml` | Shared "nothing here yet" block, inflated lazily by `ViewStub` in the two list screens. |
| `app/src/main/res/layout/activity_login.xml`, `activity_register.xml` | Legacy layouts from the pre-Navigation version. Dead code — safe to delete. |

---

## 9. Other resources

| Path | What it does |
|---|---|
| `app/src/main/res/values/strings.xml` | Every user-facing string, including all validation and error messages. |
| `app/src/main/res/values/colors.xml` | The Material 3 colour tokens (primary, surface, error and their "on" pairs). |
| `app/src/main/res/values/themes.xml` + `values-night/themes.xml` | Base theme on `Theme.Material3.DayNight.NoActionBar`, so light/dark follow the system. |
| `app/src/main/res/drawable/ic_logo_music.xml`, `ic_email.xml`, `ic_lock.xml`, `ic_default_dj.xml`, `bg_circle_primary_container.xml` | Vector icons and the circular background used behind the logo and role icons. |

---

## 10. Tests

| Path | What it does |
|---|---|
| `app/src/androidTest/java/com/djconnect/auth/LoginFlowTest.java` | Six UI tests for the login/register screens — start destination, validation, navigation. No network, so it is fast and stable. |
| `app/src/androidTest/java/com/djconnect/dj/DjJourneyTest.java` | The full DJ journey: login → queue → accept a request → analytics. |
| `app/src/androidTest/java/com/djconnect/requests/SendRequestTest.java` | The full clubber journey: login → DJ list → profile → send a request. |
| `app/src/androidTest/java/com/djconnect/util/FirebaseTestEnv.java` | Creates the test accounts and seed data, staying inside the production security rules. |
| `app/src/androidTest/java/com/djconnect/util/UiTestHelpers.java` | Polling assertions and a click-child-in-row action, needed because Espresso cannot see Firebase's threads. |
| `app/src/test/java/com/djconnect/repository/DjRepositoryTest.java` | JVM unit tests for the repository using Mockito — no device required. |

---

## 11. Lists — where they are

**Yes, the app is built around lists.** There are **three RecyclerViews**, each
with its own row layout and adapter. There is no `ListView` anywhere; everything
uses RecyclerView, which is the modern, recycling-based approach.

| # | List | Layout file & view id | Row layout | Adapter | Data source |
|---|---|---|---|---|---|
| 1 | DJ discovery | `fragment_dj_list.xml` → `@+id/rvDjs` | `item_dj.xml` | `DjAdapter` | Firestore `djs` + Room cache |
| 2 | DJ's live request queue | `fragment_request_queue.xml` → `@+id/rvRequests` | `item_request.xml` | `RequestAdapter` (`isDjView = true`) | Realtime DB `requests/{djId}` |
| 3 | Public queue on a DJ profile | `fragment_dj_detail.xml` → `@+id/rvDjDetailRequests` | `item_request.xml` | `RequestAdapter` (`isDjView = false`) | Realtime DB `requests/{djId}` |

Note that lists 2 and 3 reuse the *same* row layout and the *same* adapter — the
boolean flag switches between Accept/Decline buttons and the vote button. That
is the clearest example of reuse in the project.

### Other list-style UI

| Where | Widget | Notes |
|---|---|---|
| `item_dj.xml` → `@+id/cgGenres` | `ChipGroup` | A chip is created per genre in `DjAdapter.bind()` — a dynamic, wrapping list. |
| `fragment_dj_detail.xml` → `@+id/cgDetailGenres` | `ChipGroup` | Same idea on the profile screen, built in `DjDetailFragment.setupViews()`. |
| `fragment_send_request.xml` → `@+id/actvGenre` | `AutoCompleteTextView` | A dropdown list fed by an `ArrayAdapter` of the DJ's genres. |
| `RequestQueueFragment.showClubSelectionDialog()` | `AlertDialog.setItems()` | A club picker list built in code, so it has no layout file. |
| `bottom_nav_menu.xml` | `BottomNavigationView` | A three-item menu list: Discover, Requests, Profile. |

### `List<>` in the Java code

The `java.util.List` type appears throughout the data path:

- `Dj.genres` is a `List<String>`
- `DjDao.getAllDjs()` returns `LiveData<List<DjEntity>>`
- `DjRepository` converts `List<DjEntity>` ⇄ `List<Dj>` and sorts with `Collections.sort()`
- `DjViewModel` and `RequestViewModel` expose `LiveData<List<...>>`
- `DjAdapter` and `RequestAdapter` each hold a backing `List` and report `list.size()` as the item count
- `AnalyticsFragment` builds `List<PieEntry>` and `List<BarEntry>` for the charts

So the chain is consistently: **database → `List` → `LiveData` → adapter → RecyclerView**.
