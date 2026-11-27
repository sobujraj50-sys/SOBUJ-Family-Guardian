# Security

## Phase 01 posture

| Area | State |
|---|---|
| Runtime permissions | **None requested** |
| Network access | **None** (no `INTERNET` permission) |
| Stored data | One local preference: theme mode. No personal data. |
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

## Reporting

This is a private family project. Report issues to the repository owner directly; do not open
public issues containing family data.
