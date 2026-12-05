# SpendAni — Smart Money. Better Life.

**Version 1.0.1** — new logo and launcher icon, Sora (English) and Hind Siliguri (Bengali) fonts, Neon Red + Black theme.

A native Android expense tracker built with Kotlin, Jetpack Compose and Material 3, in a Neon Red + Black theme. English and Bengali (বাংলা) interface, default currency BDT (৳).

| | |
|---|---|
| Package | `com.sid.spendani` |
| Min / target SDK | 24 / 35 (compileSdk 35) |
| Language / UI | Kotlin 2.0.21 · Jetpack Compose (BOM 2024.12.01) · Material 3 |
| Build | Gradle 8.14.3 (wrapper) · Android Gradle Plugin 8.7.3 · JDK 17 |
| Backend | Firebase Authentication (Email/Password) + Cloud Firestore — **Spark (free) plan only** |

## Features

- Dashboard: total balance, this month's income and expense, budget progress, top spending categories, recent transactions
- Add, edit and delete income/expense transactions (date picker, category, note)
- Transaction history with text search plus type and category filters
- Monthly budget: total limit and per-category limits with progress bars
- 9 expense and 5 income categories
- English / Bengali switch (Settings or login screen), Bengali digits when Bengali is selected
- Offline use: Firestore's local cache is on by default; changes sync when you are online again
- Email/Password sign-up, sign-in, password reset
- Per-user data isolation: data is stored under `users/{uid}/...` and protected by `firestore.rules`

## Architecture

MVVM + Repository. `data/` has the Firebase repositories (Flows built on snapshot listeners),
`ui/*/…ViewModel.kt` expose `StateFlow` UI state (loading / error / data), screens are Compose,
navigation is Compose Navigation with a bottom bar. Dependencies are wired by hand in
`SpendAniApp.kt` (no DI framework).

```
app/src/main/java/com/sid/spendani/
  MainActivity.kt, SpendAniApp.kt
  data/   Models, AuthRepository, TransactionRepository, BudgetRepository
  util/   Format (BDT, Bengali digits, dates), Stats
  ui/     theme, components, auth, dashboard, transactions, budget, settings, SpendAniRoot (nav)
```

## 1. Firebase setup (required for login and sync)

This repository deliberately contains **no** `google-services.json`. It is specific to your own Firebase
project and must come from you.

1. Go to <https://console.firebase.google.com> and create a project. Stay on the **Spark** plan (no billing needed).
2. In the project, click **Add app → Android**. Package name must be exactly `com.sid.spendani`. Register the app.
3. Download **`google-services.json`**.
4. Put it at **`app/google-services.json`** (inside the `app` folder, next to `app/build.gradle.kts`).
5. **Build → Authentication → Get started → Sign-in method → Email/Password → Enable.**
6. **Build → Firestore Database → Create database** (production mode, any region).
   Then open the **Rules** tab, paste the whole content of `firestore.rules` from this repo, and **Publish**.
   The rules allow a signed-in user to read/write only `users/{their own uid}/…`; everything else is denied.

Without the file the app still builds and installs, but shows a "Firebase is not configured" screen.

Spark plan notes: Authentication email/password and Firestore are free within the Spark quotas. The app uses nothing that
needs Blaze (no Cloud Functions, no phone auth, no Storage).

## 2. Build with Android Studio

1. Install Android Studio (a recent stable version) with JDK 17+ (the bundled JDK is fine).
2. **Open** the `SpendAni` folder. Let Gradle sync (it downloads Gradle 8.14.3 and the Android SDK 35 platform when asked).
3. Add `app/google-services.json` (section 1), then press Run, or use the terminal below.

## 3. Build from the command line

```bash
./gradlew assembleDebug        # Windows: gradlew.bat assembleDebug
```

Output: `app/build/outputs/apk/debug/app-debug.apk`. Needs JDK 17+ and the Android SDK
(`ANDROID_HOME` or `local.properties` with `sdk.dir=...`).

## 4. Build with GitHub Actions (no computer needed)

The workflow `.github/workflows/build-apk.yml` builds the debug APK on every push and can be started manually.

1. Create a GitHub repository and upload everything in this folder (keep the folder structure and the hidden `.github` folder).
2. Provide the Firebase file, either:
   - **A.** upload `google-services.json` into the `app/` folder of the repo (the file only identifies your Firebase project; your data is protected by the security rules, not by hiding this file), or
   - **B.** repository **Settings → Secrets and variables → Actions → New repository secret**, name `GOOGLE_SERVICES_JSON`, value = the full text of the file.
3. Open the **Actions** tab → **Build SpendAni APK** → **Run workflow** (or just push a commit).
4. When it finishes, open the run and download the **SpendAni-debug-apk** artifact (a zip containing `app-debug.apk`).
5. On your phone, unzip it, open `app-debug.apk` and allow "install from this source" when asked.

The debug APK is signed with the default debug key. For a Play Store release you would create your own signing key.

## Known limitations

- Debug builds succeed on GitHub Actions. Release signing is not configured.
- No automated tests are included yet.
- The budget screen manages the current calendar month only.
- Passwords are handled entirely by Firebase Authentication; there is no email verification step.

## Website (GitHub Pages)

The download website lives in `docs/` (plain HTML, CSS and JS, English + Bengali). Publish it with
**Settings → Pages → Build and deployment → Source: Deploy from a branch → Branch: `main`, folder `/docs` → Save**
(the repository must be public). The download button links to `releases/latest/download/SpendAni.apk`,
which the GitHub Actions workflow refreshes on every push to `main`.
