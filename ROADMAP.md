# Roadmap

| Phase | Name | Scope | Status |
|---|---|---|---|
| 01 | Project Foundation | Gradle, design system, navigation, dashboard shells, i18n, DI, tests, docs | **Done** |
| 02 | Authentication & Family | Firebase Auth, family groups, roles, expiring invites, QR pairing, security rules | **CI green — awaiting real-device check** |
| 02.2 | Account security | Guardian PIN, biometric lock, email verification, account deletion | Planned |
| 03 | GPS & Live Map | Foreground location service, MapLibre, stale-location handling, offline sync | Planned |
| 04 | Geofencing & Journey | Safe zones, arrival/departure, journey timer, late-arrival alerts | Planned |
| 05 | Parental Control | Screen time, bedtime, supported app restrictions | Planned |
| 06 | Remote Command Center | Typed commands, acknowledgement, expiry, automation rules | Planned |
| 07 | Emergency Protection | SOS, safety checks, emergency contacts, communication requests | Planned |
| 08 | Internet Safety | Family-safe DNS profiles and filtering | Planned |
| 09 | Advanced Features | Analytics, family calendar, backup/restore, diagnostics | Planned |
| 10 | Production Release | Security audit, battery testing, real-device testing, signed APK | Planned |

Each phase ends at an acceptance gate (see the master prompt, section 14) and waits for approval.

## Known infrastructure constraints

- **Background push (FCM)** needs a trusted backend to send messages. Cloud Functions require the
  Blaze plan. Alternatives will be evaluated in Phase 02/07 before any cost is introduced.
- **WebRTC** video/audio needs a TURN server for reliable connectivity, which has hosting cost.
- **Map tiles** must come from a provider whose usage policy allows this app.
- **App restrictions** beyond reminders need device-owner provisioning on each child phone.
