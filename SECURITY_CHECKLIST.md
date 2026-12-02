# Publify — Security Checklist

- [x] **No Hardcoded Secrets in Client Code**: No API keys, OAuth client secrets, or service account credentials in Kotlin source, XML, or `.env.example`.
- [x] **Firebase AI Logic via App Check**: Gemini models run through `Firebase.ai` with App Check initialized via `configureAppCheck(this)` synchronously in `MainActivity.onCreate()`.
- [x] **Zero-Trust Google Sign-In**: Uses Jetpack `CredentialManager` (`GetSignInWithGoogleOption`) + Firebase Auth. Anonymous auth (`signInAnonymously()`) and legacy email/password auth are disabled and unused.
- [ ] **Firestore P0 hardening (draft PR #1, not deployed)**:
  - Client writes to plan entitlements, member roster, AI usage logs, and workspace membership lifecycle are denied.
  - Role-aware write restrictions cover posts, projects, tasks, campaigns, automations, brands, social metadata, reports, and notifications.
  - Approval attribution and publication-state transitions are restricted to authorized roles.
  - Emulator tests were expanded, but have NOT been executed after these changes. Existing QA claims are historical and do not verify this branch.
  - Production Firestore rules have NOT been deployed from this branch.
- [x] **Google Play Policy Compliance**:
  - Uses zero-permission Android Photo Picker (`PickVisualMedia`) instead of broad storage permissions (`READ_EXTERNAL_STORAGE`, `READ_MEDIA_IMAGES`, `READ_MEDIA_VIDEO`).
  - Only `android.permission.INTERNET` declared in `AndroidManifest.xml`.
  - Exports PDF/CSV reports safely via scoped `FileProvider` (`${applicationId}.fileprovider`).
- [ ] **AI cost protection**: Client-side quota and estimated cost checks are not authoritative. Do not enable paid PAYG until a trusted server proxy validates consent, plan eligibility, provider/model selection, actual provider usage, idempotent ledger entries, and daily/monthly caps.
- [ ] **External Server Security (Out of Container)**: Web OAuth token encryption (AES-256-GCM at rest) and Midtrans SHA-512 webhook signature verification must be audited when deploying external backend workers.

- [ ] **Billing and entitlement backend**: No payment-verified subscription lifecycle or Midtrans webhook settlement has been implemented or tested.
- [ ] **Invitation lifecycle**: No secure expiring invitation token, email delivery, verified-email acceptance, UID binding, or server-side role/revocation endpoint is implemented.
- [ ] **Server-side AI metering**: No authoritative provider usage and PAYG transaction ledger exists yet.
