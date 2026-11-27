# Architecture

## Overview

Clean Architecture + MVVM, single activity, Jetpack Compose UI.

```
UI (Compose screens)  →  ViewModel (StateFlow)  →  Repository interface  →  Data source
                                                    (core/data)              (DataStore now;
                                                                              Room + Firebase later)
```

- **UI** observes `StateFlow` with `collectAsStateWithLifecycle()` and sends events to the ViewModel.
- **ViewModels** depend only on repository interfaces, so they are tested with fakes on the JVM.
- **Repositories** hide the storage technology. Phase 01 has one: `SettingsRepository` (DataStore).
- **Hilt** wires implementations to interfaces in `di/AppModule.kt`.

## Decisions (Phase 01)

| # | Decision | Reason |
|---|---|---|
| A1 | Single `:app` module; packages mirror future modules (`core/*`, `feature/*`) | Avoid empty Gradle modules. Split into modules when a package grows real code (expected Phase 03+). |
| A2 | Gradle Kotlin DSL + version catalog (`gradle/libs.versions.toml`) | One place for versions; Android Studio upgrade assistant understands it. |
| A3 | KSP (not kapt) for Hilt | Faster builds, kapt is in maintenance mode. |
| A4 | String routes for Navigation Compose | No extra serialization plugin in Phase 01. Can migrate to type-safe routes later. |
| A5 | ~~Preview role screen~~ → role from server-validated membership (Phase 02) | The client is never trusted to choose its role. |
| A11 | Realtime Database rules as the only authorization layer (no Cloud Functions) | Cloud Functions need the paid Blaze plan; rules + multi-path writes cover enrollment securely. |
| A12 | Play services code scanner for QR | No CAMERA permission and no camera code in the app. |
| A13 | No debug `applicationIdSuffix` | One Firebase Android app registration covers all builds. |
| A6 | `ACTION_DIAL` for 999, not `ACTION_CALL` | Works with no permission; user confirms the call. Safer and always available. |
| A7 | Extended semantic colors (warning, emergency) via `CompositionLocal` | Material 3 has no warning/emergency roles. |
| A8 | Per-app language via `localeConfig` + system settings (Android 13+) | No AppCompat dependency; older Android follows device language. |
| A9 | `allowBackup=false` and data-extraction rules excluding everything | Family safety data must not leave the device through system backup. |
| A10 | minSdk 26, target/compile SDK 35 | Covers nearly all active phones in Bangladesh; adaptive icons and modern APIs. |

## Session and navigation (Phase 02)

`SessionManager` (singleton) combines the Firebase auth state with the user's family membership
into one `AppState`, which drives the root screen:

```
GuardianRoot ── AppState
├── FirebaseMissing  → FirebaseSetupRequiredScreen (999 still available)
├── Loading          → LoadingScreen
├── SignedOut        → AuthScreen (sign in / register / reset)
├── NeedsFamily      → FamilySetupScreen (create · join by code/QR · consent)
└── Ready(role)
    ├── GUARDIAN      → ParentShell   Home · Map · Controls · Alerts · Settings
    └── FAMILY_MEMBER → MemberShell   Home · Safety · Schedule · SOS · Profile
```

The role is read from `familyMembers/{familyId}/{uid}/role`; if a member is removed, the rules deny
that read and the app returns to family setup.

## Data layer (Phase 02)

| Interface | Firebase implementation | Notes |
|---|---|---|
| `AuthRepository` | `FirebaseAuthRepository` | Email/password |
| `FamilyRepository` | `FirebaseFamilyRepository` | Realtime Database, offline persistence on |
| `SettingsRepository` | `DataStoreSettingsRepository` | Device-only |

Multi-path `updateChildren` writes make family creation and invite redemption atomic, and the
security rules validate the whole post-write state. Firebase is optional at build time: the
google-services plugin is applied only if `app/google-services.json` exists.

Both shells use `TopLevelScaffold`, which saves and restores each tab's state.

## Planned growth

| Phase | Adds |
|---|---|
| 02 | Firebase Auth, Realtime Database, family/invite model, security rules, emulator tests |
| 03 | Room, location foreground service, MapLibre, offline event queue |
| 04 | Geofencing API, journey model |
| 05 | UsageStatsManager, DevicePolicyManager (only where provisioned) |
| 06 | Typed command protocol with acknowledgement and expiry |
| 07 | SOS, safety checks; WebRTC only after cost validation |

See [ROADMAP.md](ROADMAP.md).
