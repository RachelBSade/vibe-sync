# VibeSync — Automated UI Testing

Deterministic end-to-end tests that walk both user journeys and can be run on a
real device in Firebase Test Lab, producing a video recording of every step.

## What is covered

| Test class | Persona | Steps verified |
|---|---|---|
| `auth/LoginFlowTest` | — | App starts on the login screen; empty-field, malformed-email and short-password validation; login ⇄ register navigation; mismatched-password rejection |
| `dj/DjJourneyTest` | DJ | Login → routed **straight to the request queue** (no role selection, because the profile already has `role: "dj"`) → incoming request streams in over Realtime Database → **Accept** flips it to ACCEPTED → analytics dashboard with both charts |
| `requests/SendRequestTest` | Clubber | Login → routed to **DJ discovery** → open a DJ profile → send a song request through the bottom sheet → request appears in the public queue; empty form is rejected |

Together these prove the fix for the original bug from both sides: the app now
reaches the login screen, and each role lands on its own home screen.

## Self-provisioning

`util/FirebaseTestEnv` creates everything the tests need, so a clean device with
no manual setup works:

- Accounts `dj.test@vibesync.app` and `clubber.test@vibesync.app` (password `Test123456`), created on first run and reused afterwards
- `users/{uid}` profiles carrying the correct `role` — written while signed in as that user
- The DJ's own `djs/{uid}` profile — written while signed in as that DJ
- One PENDING song request in the DJ's Realtime Database queue

All writes are idempotent, so the suite can be re-run safely.

`util/UiTestHelpers.waitUntilDisplayed()` polls assertions instead of using
IdlingResource, because Espresso cannot see Firebase's internal threads.

## Prerequisites

1. **Email/Password** enabled in Firebase Console → Authentication → Sign-in method
2. The project's **existing production Firestore rules** — no changes needed.

The suite is written to satisfy those rules rather than requiring them to be
weakened:

| Rule | How the tests stay inside it |
|---|---|
| `users/{userId}` — own document only | Each profile is written while signed in as that user |
| `djs/{djId}` — writable only by that DJ | Only the DJ account's own profile is written, and only while signed in as the DJ |
| `clubs/{clubId}` — `allow write: if false` | Club seeding is best-effort; a rejection is logged and ignored, and no assertion depends on it |

The Realtime Database rules must let an authenticated user write to
`requests/{djId}` — that is the app's own core flow (a clubber posting to a
DJ's queue), so if the feature works in the app, the tests work too.

## Running locally

```powershell
.\gradlew connectedAndroidTest
```

Reports land in `app\build\reports\androidTests\connected\index.html`.

## Running on Firebase Test Lab (recommended)

Test Lab runs the suite on a real physical device and records video.

### Build the two APKs

```powershell
.\gradlew assembleDebug assembleDebugAndroidTest
```

- App APK: `app\build\outputs\apk\debug\app-debug.apk`
- Test APK: `app\build\outputs\apk\androidTest\debug\app-debug-androidTest.apk`

### Upload

Firebase Console → **Test Lab** → **Run a test** → **Instrumentation test**,
then upload both APKs. Pick a device with **API 30+** (the app requires API 26+).

### What to look for in the results

- **Video** — the recording of every step, in order. This is the artefact worth
  attaching to a project submission.
- **Test cases** — each `stepN_...` method listed with pass/fail.
- **Logs** — filter for `AuthViewModel` to see the auth decisions.

Method names are prefixed `step1_`, `step2_`, … and the classes use
`@FixMethodOrder(NAME_ASCENDING)`, so the video plays back as a coherent story
rather than in random order.

## Known limitations

**Google Sign-In cannot be tested in Test Lab.** Its devices have no Google
account signed in, so Credential Manager has nothing to return. That path needs
a physical phone with a Google account. Everything else is covered.

**First run is slower.** Accounts and seed data are created on the first
execution; later runs reuse them.
