# Publify — Deployment Guide (Android & Firebase)

## 1. Firebase Provisioning & Rules
- **Firebase Project:** `vreeo-assistant`
- **Cloud Firestore Database:** Named database `ai-studio-android-publify-a9553e46-2e90-4c4a-b486-dd702f8b7764`
- **Google Sign-In:** Configured via `app/google-services.json` and `app/src/main/res/values/firebase_applet_config.xml`.
- **Firestore Rules:** Deployed via `DeployRules` after passing `firestore.test.js` against the local emulator.

## 2. Android Build & Release Steps
1. **Debug / Preview Build:** Automatically built via Gradle (`compile_applet` / `gradle assembleDebug`) using the generated `debug.keystore`.
2. **Play Store Release Signing:**
   - Provide `KEYSTORE_PATH`, `STORE_PASSWORD`, and `KEY_PASSWORD` environment variables for your upload keystore.
   - Register the release SHA-1 and SHA-256 certificate fingerprints in Firebase Console so Google Sign-In and Play Integrity App Check succeed on Play Store builds.
3. **Firebase App Check (Production):**
   - Link the Google Play Console integrity project in Firebase App Check for package `com.aistudio.publify.kxqmpz`.
4. **External Web & Server Deployments (Separate Repositories):**
   - Deploy Next.js + Cloudflare Workers + Supabase + Midtrans webhooks + Social OAuth callback handlers before enabling live cross-platform publishing and server-settled payments.
