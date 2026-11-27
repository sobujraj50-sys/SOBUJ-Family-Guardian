# Security

## Current posture (Phase 02)

| Area | State |
|---|---|
| Runtime permissions | **None requested.** QR scanning uses the Google Play services scanner, which runs in its own UI, so the app has no CAMERA permission. |
| Network access | `INTERNET` and `ACCESS_NETWORK_STATE` (added by the Firebase SDK) |
| Authentication | Firebase Auth, email + password (min. 8 characters). Password reset does not reveal whether an account exists. |
| Authorization | `firebase/database.rules.json`, deny-by-default, tested in the emulator on every push (`security-rules` CI job) |
| Stored data | See [PRIVACY.md](PRIVACY.md) |
| Backup | `allowBackup=false`; cloud backup and device transfer excluded |
| Secrets | None in the repository. `.gitignore` blocks `google-services.json`, keystores and `.env` |
| Release build | R8 minification and resource shrinking enabled; signing deferred to Phase 10 |

## Rules for all phases

1. **No secrets in source.** Firebase config, signing keys and server credentials stay out of Git.
   FCM server credentials are never embedded in the app.
2. **Least privilege.** Each permission is added only in the phase that needs it, with an
   in-app explanation shown before the system dialog.
3. **Server-side authorization.** Firebase Security Rules enforce family isolation and roles.
   The client is never trusted to grant itself a role.
4. **Typed, allowlisted commands only.** Remote commands carry issuer, target, expiry and are
   acknowledged by the receiving device. No shell commands, no remote code execution.
5. **No permission bypass.** No accessibility-service abuse, no hiding the app icon, no suppressing
   Android privacy indicators.
6. **Android Keystore** for any key material on the device (from Phase 02).
7. **Security rules are tested** with the Firebase Emulator Suite before real devices connect.

## Database authorization model

| Path | Who can read | Who can write |
|---|---|---|
| `users/{uid}` | that user | that user; `familyId` only for a family they belong to |
| `families/{id}` | members of that family | creator (as guardian) on create; guardians on update |
| `familyMembers/{id}/{uid}` | members of that family | self on create — as guardian only when creating a new family, otherwise only with a valid, unused, unexpired invite of the same role and recorded consent; guardian may remove members; members may leave; **no updates** (no self-promotion) |
| `invites/{code}` | any signed-in user who knows the code (no listing) | guardians create (max 24 h validity); redeemer marks it used once; guardians delete |

Invite codes: 8 characters from a 32-symbol alphabet (~1.1 × 10¹² combinations), 12-hour validity,
single use. Known limitation: Realtime Database rules cannot rate-limit guesses; App Check is planned
for Phase 10.

## Reporting

This is a private family project. Report issues to the repository owner directly; do not open
public issues containing family data.
