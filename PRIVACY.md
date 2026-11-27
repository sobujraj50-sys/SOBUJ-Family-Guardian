# Privacy

## Commitments

SOBUJ Family Guardian is a **transparent** supervision app. These commitments apply to every phase
and are not configurable:

- The family member can always see that supervision is active and exactly what is shared.
- **No covert camera or microphone use.** Media is captured only in visible, user-approved
  emergency sessions with a clear recording indicator and a stop control.
- **No reading of private messages** from other apps, no keystroke logging, no call interception
  or secret call recording.
- **No hidden tracking.** Location sharing shows a persistent notification and an in-app status.
- **The app is never hidden** from the launcher or settings.
- Emergency calling remains reachable at all times, including during any restriction.
- Data is collected only when a feature needs it, kept for a configurable period, and deletable.

## What the app collects now (Phase 02)

| Data | Where | Who can see it | Purpose |
|---|---|---|---|
| Email + password hash | Firebase Authentication | Nobody in the family | Sign-in |
| Display name | Realtime Database `users/`, `familyMembers/` | You; your family members | Show who is in the family |
| Family membership and role | Realtime Database | Your family members | Enrollment and authorization |
| Consent record (version + time) | Realtime Database | Your family members | Proof the member agreed before joining |
| Invite codes | Realtime Database | Anyone who knows the code | Joining; expire after 12 hours, single use |
| Theme preference | On device only | Nobody else | Remember the chosen theme |

No location, messages, contacts, photos, camera, microphone, call or app-usage data is collected.

## Consent before joining

The family member device shows, before joining: who invited them, which family, what is shared now,
what is never shared, and that later features will ask first. Joining requires ticking an explicit
"I understand and agree" box. The database rules reject a member enrollment without a consent record.

## Planned data (later phases)

Each item below will be added only with visible status on the family member device:

| Data | Phase | Visibility to family member |
|---|---|---|
| Location (live + history) | 03 | Persistent notification + status card |
| Safe-zone arrival/departure events | 04 | Event list on own device |
| App usage durations (not content) | 05 | Own usage summary |
| SOS events, emergency media they approve | 07 | Incident timeline |

## Age-appropriate enrollment

The initial family includes members aged 12 and 15. Enrollment (Phase 02) requires explicit
confirmation on the family member device, with a plain-language explanation of what will be shared.
