# Cookly Native Android Studio Project Setup

This `/android/` directory contains the native Kotlin + Jetpack Compose + Material 3 Android application for **Cookly – Discover, Cook & Enjoy** (`applicationId = com.cookly.app`).

## 1. Prerequisites
- Android Studio Ladybug (2024.2+) or newer with Android SDK 35 & JDK 17.
- Firebase project: `cookly-aebcb` (named Firestore database: `ai-studio-0a4b3de6-eb2f-4fb1-93bc-18a935fe4f22`).
- Running Cookly backend server (`server.ts` with `GEMINI_API_KEY` set server-side).

## 2. Configure Firebase (`google-services.json`) & App Check
1. Open the [Firebase Console](https://console.firebase.google.com/project/cookly-aebcb/settings/general).
2. Under **Your apps**, register an Android app with package name `com.cookly.app` (and add your debug/release SHA-1 & SHA-256 fingerprints).
3. Download `google-services.json` and place it at:
   `android/app/google-services.json`
   *(Reference `android/app/google-services.json.example` — do not commit real keys to public repos).*
4. In Firebase Console → **Authentication → Sign-in method**, enable **Email/Password** and **Google** (add your debug SHA-1 fingerprint to the Android app if you want native one-tap Credential Manager; otherwise the built-in OAuth fallback handles Google sign-in automatically).
5. In Firebase Console → **Firestore Database**, select database `ai-studio-0a4b3de6-eb2f-4fb1-93bc-18a935fe4f22` and verify `firestore.rules` is deployed (`firebase deploy --only firestore:rules`).
6. In Firebase Console → **App Check**, register `com.cookly.app` with **Play Integrity** for release builds, and register your debug secret logged in Logcat by `DebugAppCheckProviderFactory` when running debug builds locally.

## 3. Enable Cookly AI (Free — No Billing Needed)
The Android app automatically falls back to **Firebase AI Logic** (free Spark plan, no Cloud Billing required) whenever a custom backend server is not deployed:
1. Open [Firebase Console → AI Logic](https://console.firebase.google.com/project/cookly-aebcb/ailogic).
2. Click **Get started** and choose **Gemini Developer API** (free Spark tier).

*(Optional)* If you also self-host `server.ts` (e.g., locally or on Render/Cloud Run), set `COOKLY_BACKEND_URL` in `android/gradle.properties`:
- **Android Emulator** connecting to local `npm run dev` on port 3000:
  `COOKLY_BACKEND_URL=http://10.0.2.2:3000/`
- **Deployed Backend Server**:
  `COOKLY_BACKEND_URL=https://your-backend-url/`

## 4. Build, Test & Install onto an Android Phone
Run these commands from inside `android/`:

```bash
# Run unit tests (Validators & FilterRecipesUseCase)
./gradlew testDebugUnitTest

# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease

# Install debug APK onto a connected phone or emulator
adb devices
adb install -r app/build/outputs/apk/debug/app-debug.apk
```
