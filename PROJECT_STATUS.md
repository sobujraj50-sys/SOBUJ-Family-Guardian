# Project Status

**Version:** 0.2.0-phase02 · **Phase:** 02 — Authentication & Family Enrollment

## Verification

| Check | Result |
|---|---|
| Phase 01 build + unit tests | Passed (GitHub Actions run #1) |
| Phase 02 build (`assembleDebug`) | Passed on GitHub Actions (branch `phase-02`) |
| Phase 02 unit tests | Passed on GitHub Actions — totals shown as a run annotation |
| Security rules tests (emulator) | Passed on GitHub Actions — totals shown as a run annotation |
| Instrumented UI tests | Not run in CI (need a device/emulator) |
| Real-device check with a real Firebase project | **Pending** — needs the owner to create the Firebase project (docs/FIREBASE_SETUP.md) |

## Working in Phase 02

- Email/password sign-up, sign-in, password reset, sign-out
- Create a family (creator becomes guardian)
- Guardian invites: 8-character code + QR, 12-hour validity, single use, share via any app
- Join by typing or scanning the code (Play services scanner, no camera permission)
- Consent screen on the member device; consent version and time recorded
- Role comes only from server-validated membership; the preview role screen is removed
- Guardian sees members live and can remove a member; members can leave
- "Firebase is not set up" screen when the build has no config; 999 reachable on every screen
- Server-side security rules with emulator tests in CI

## Not in this phase (moved)

- Guardian PIN and biometric app lock (Engine 01) → Phase 02.2, before location sharing in Phase 03
- Email verification, account deletion → Phase 02.2
- App Check (abuse protection) → Phase 10

## Known limitations

- Offline: writes wait for the server for up to 20 s, then show a connection error. The write may
  still complete when the connection returns.
- After being removed, a member's own `users/{uid}/familyId` still points at the old family;
  the app treats them as not linked because the rules deny the membership read.
- Below Android 13 the language follows the device language only.
