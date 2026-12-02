# Publify — Security Checklist

- [x] **No Hardcoded Secrets in Client Code**: No API keys, OAuth client secrets, or service account credentials in Kotlin source, XML, or `.env.example`.
- [x] **Firebase AI Logic via App Check**: Gemini models run through `Firebase.ai` with App Check initialized via `configureAppCheck(this)` synchronously in `MainActivity.onCreate()`.
- [x] **Zero-Trust Google Sign-In**: Uses Jetpack `CredentialManager` (`GetSignInWithGoogleOption`) + Firebase Auth. Anonymous auth (`signInAnonymously()`) and legacy email/password auth are disabled and unused.
- [x] **Zero-Trust Firestore Security Rules (`firestore.rules`)**:
  - Verified against Firestore Emulator (`firestore.test.js`, 6/6 tests pass).
  - Unauthenticated access denied across all collections.
  - Cross-tenant workspace and subcollection reads/writes denied (`memberUids` containment & workspace membership verification).
  - Owner-only / privileged field immutability on workspace updates (`ownerId`, `createdAt`) and role escalation prevention.
  - Admin privilege verification requires both custom claim `admin == true` with verified email and `/admins/{uid}` document.
- [x] **Google Play Policy Compliance**:
  - Uses zero-permission Android Photo Picker (`PickVisualMedia`) instead of broad storage permissions (`READ_EXTERNAL_STORAGE`, `READ_MEDIA_IMAGES`, `READ_MEDIA_VIDEO`).
  - Only `android.permission.INTERNET` declared in `AndroidManifest.xml`.
  - Exports PDF/CSV reports safely via scoped `FileProvider` (`${applicationId}.fileprovider`).
- [x] **AI Cost Protection**: Free AI quota never silently fails over to paid PAYG usage; PAYG defaults to `false` with an explicit user-configured monthly cap (`paygMonthlyCapIdr`).
- [ ] **External Server Security (Out of Container)**: Web OAuth token encryption (AES-256-GCM at rest) and Midtrans SHA-512 webhook signature verification must be audited when deploying external backend workers.
