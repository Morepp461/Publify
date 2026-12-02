# Publify — Environment Variables

## Android Application (Current Repository)
Publify Android uses **Firebase Auto-Configuration** (`app/google-services.json` and `app/src/main/res/values/firebase_applet_config.xml`) rather than client-side API secrets:
- **Firebase AI Logic (`Firebase.ai`)** requires **NO** client `GEMINI_API_KEY`; all requests are authenticated through Firebase App Check (`PlayIntegrityAppCheckProviderFactory` in release, `DebugAppCheckProviderFactory` in debug).
- **Google Sign-In (`CredentialManager`)** reads `default_web_client_id` generated from `app/google-services.json` during `processDebugGoogleServices`.
- **Release Signing (CI/CD only):**
  - `KEYSTORE_PATH`: Path to upload `.jks` keystore.
  - `STORE_PASSWORD`: Keystore password.
  - `KEY_PASSWORD`: Key password for `upload` alias.

## External Web & Worker Stack (Future / Separate Deployment)
If deploying the companion Next.js / Cloudflare Workers backend, configure these secrets exclusively server-side (never in Android):
- `SUPABASE_URL`, `SUPABASE_SERVICE_ROLE_KEY`
- `MIDTRANS_SERVER_KEY`, `MIDTRANS_CLIENT_KEY`
- `META_APP_ID`, `META_APP_SECRET`, `TIKTOK_CLIENT_KEY`, `TIKTOK_CLIENT_SECRET`, `YOUTUBE_OAUTH_CLIENT_SECRET`, `X_CLIENT_SECRET`, `LINKEDIN_CLIENT_SECRET`, `PINTEREST_APP_SECRET`, `TELEGRAM_BOT_TOKEN`, `WHATSAPP_CLOUD_TOKEN`, `SNAPCHAT_CLIENT_SECRET`
- `TOKEN_ENCRYPTION_KEY_AES256`
