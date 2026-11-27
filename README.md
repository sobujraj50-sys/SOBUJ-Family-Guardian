# SOBUJ Family Guardian PRO

**Protect. Connect. Guide.**

A transparent, consent-based native Android family safety app. Built incrementally in 10 phases.

> **Current status: Phase 02 — Authentication & Family Enrollment.** Sign-in, family creation,
> QR/code invites with consent, and server-side security rules work. Location, geofencing, SOS alerts
> and parental controls are not implemented yet. See [PROJECT_STATUS.md](PROJECT_STATUS.md).
>
> **Firebase setup:** see [docs/FIREBASE_SETUP.md](docs/FIREBASE_SETUP.md) (free Spark plan).

## Principles

- Supervision is always **visible** to the family member. No hidden monitoring, ever.
- Camera and microphone are used only in visible, user-approved emergency sessions.
- No reading of private messages, no call interception, no hiding the app.
- Emergency calling (999) is always reachable.
- Zero mandatory infrastructure cost for the first release.

See [PRIVACY.md](PRIVACY.md) and [SECURITY.md](SECURITY.md).

## Requirements

| Tool | Version |
|---|---|
| Android Studio | Ladybug (2024.2) or newer |
| JDK | 17 (the JDK bundled with Android Studio works) |
| Android SDK | Platform 35 installed via SDK Manager |
| Device / emulator | Android 8.0 (API 26) or newer |

Stack: Kotlin 2.1 · Jetpack Compose (BOM 2025.01) · Material 3 · Hilt · Navigation Compose · DataStore · AGP 8.7 · Gradle 8.9.

## Build on GitHub (no local Android SDK needed)

Every push to `main` runs `.github/workflows/android.yml`: unit tests, then a debug APK build.
Open the **Actions** tab → latest run → **Artifacts** → download `app-debug-apk`.
Run it manually with **Run workflow** (workflow_dispatch).

## Build locally (Windows PowerShell)

```powershell
Set-Location "C:\Projects\SOBUJ-Family-Guardian"

# Debug APK
.\gradlew.bat assembleDebug

# Unit tests (JVM, no device needed)
.\gradlew.bat testDebugUnitTest

# Instrumented UI tests (device or emulator connected)
.\gradlew.bat connectedDebugAndroidTest

# Install on a connected phone
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

Or open the folder in Android Studio and press **Run**.

Without `app/google-services.json` the app builds and shows a "Firebase is not set up" screen. See docs/FIREBASE_SETUP.md.

## Project structure

```
app/src/main/java/com/sobuj/familyguardian/
├── FamilyGuardianApp.kt        Hilt application
├── MainActivity.kt             Single activity, edge-to-edge
├── core/
│   ├── common/                 Shared helpers (emergency dialer)
│   ├── data/                   Repositories (DataStore settings)
│   ├── designsystem/           Theme, colors, typography, reusable components
│   └── model/                  Domain models
├── di/                         Hilt modules
├── feature/
│   ├── common/                 Planned-feature screen
│   ├── onboarding/             Role preview (replaced in Phase 02)
│   ├── parent/                 Guardian shell + home
│   ├── member/                 Family member shell, home, SOS
│   └── settings/               Theme, language, about
└── ui/                         App root and navigation scaffold
```

Documentation: [ARCHITECTURE.md](ARCHITECTURE.md) · [ROADMAP.md](ROADMAP.md) · [PROJECT_STATUS.md](PROJECT_STATUS.md)
