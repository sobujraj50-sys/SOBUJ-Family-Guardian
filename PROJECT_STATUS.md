# Project Status

**Version:** 0.1.0-phase01 · **Phase:** 01 — Project Foundation

## Verification

| Check | Result |
|---|---|
| Source written | Done |
| Gradle build (`assembleDebug`) | **Passed** on GitHub Actions run #1 (2m 54s), debug APK 9.91 MB |
| Unit tests (`testDebugUnitTest`) | **Passed** on GitHub Actions run #1 (9 tests) |
| Instrumented tests | **Not yet run** — 2 tests written; need a device or emulator |
| Real-device check | **Pending** |

Phase 01 passes its acceptance gate after the real-device check below is completed.

## Working in Phase 01

- Role preview screen (clearly labeled, in-memory only)
- Guardian shell: 5-tab bottom navigation, home with empty family state and command-center tiles
- Family member shell: 5-tab bottom navigation, supervision status card, SOS screen
- **Call 999** button opens the system dialer (real, permission-free)
- Theme selection (System / Light / Dark / AMOLED), persisted with DataStore
- Bengali and English strings; per-app language via system settings on Android 13+
- Hilt dependency injection, unit-test and UI-test infrastructure

## Planned (labeled in the UI, not functional)

Live map, safe zones, controls, screen time, bedtime, automation, guardian SOS alerts, safety checks,
schedule, reports, security center. Each shows the phase that will implement it.

## Known limitations

- Gradle wrapper (8.9) is included; the first build downloads Gradle and dependencies (internet needed once).
- Theme may briefly show the system default on cold start before the stored preference loads.
- Below Android 13 the language follows the device language only.
- Dependency versions are a known-compatible set; Android Studio may suggest upgrades — upgrade
  only after a green build.
