# Firebase setup (free Spark plan, no billing)

Phase 02 uses **Firebase Authentication** (email/password) and **Realtime Database**.
Both are free on the Spark plan. Do **not** enable billing.

## 1. Create the project

1. Open <https://console.firebase.google.com> → **Create a project**.
2. Name: `sobuj-family-guardian` (any name works). Google Analytics: **off** (not needed).

## 2. Turn on email sign-in

**Build → Authentication → Get started → Sign-in method → Email/Password → Enable → Save.**

## 3. Create the Realtime Database — before downloading the config

**Build → Realtime Database → Create database**

- Location: **Singapore (asia-southeast1)** — closest to Bangladesh.
- Security rules: **Start in locked mode**.

Then open the **Rules** tab, replace everything with the contents of
[`firebase/database.rules.json`](../firebase/database.rules.json), and press **Publish**.

> Order matters: the database URL is written into `google-services.json` only if the database
> exists when you download it. If you created the database later, download the file again.

## 4. Register the Android app

**Project settings (gear) → Your apps → Android icon**

- Package name: `com.sobuj.familyguardian`
- Nickname: Family Guardian
- SHA-1: not needed for email sign-in

Download **`google-services.json`**.

## 5. Give the config to the build

The file is secret-ish (it identifies your project) and is blocked by `.gitignore`. **Never commit it.**

**GitHub Actions (recommended):**
Repository → **Settings → Secrets and variables → Actions → New repository secret**

- Name: `GOOGLE_SERVICES_JSON`
- Value: paste the **entire contents** of `google-services.json`

The next build produces an APK connected to your Firebase project.

**Local build:** copy the file to `app/google-services.json`.

Without the file the app still builds and shows a "Firebase is not set up" screen.
Emergency calling (999) works either way.

## 6. Keep the rules in sync

Whenever `firebase/database.rules.json` changes, paste it into the console Rules tab again
(or run `npx firebase-tools deploy --only database` from the `firebase/` folder after `firebase login`).
The rules are tested automatically on every push by the `security-rules` CI job.

## Local emulator (optional, for developers)

```bash
cd firebase
npm install
npx firebase-tools@13 emulators:start --only auth,database --project demo-guardian
```

Build the app with `./gradlew assembleDebug -Pguardian.useEmulator=true` to point a debug build
on the Android emulator at `10.0.2.2:9099` (Auth) and `10.0.2.2:9000` (Database).
