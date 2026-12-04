# Environment Variables

## Web
- NEXT_PUBLIC_SUPABASE_URL: public Publify project URL.
- NEXT_PUBLIC_SUPABASE_PUBLISHABLE_KEY: publishable key only.

## Android
- EXPO_PUBLIC_SUPABASE_URL: public Publify project URL.
- EXPO_PUBLIC_SUPABASE_PUBLISHABLE_KEY: publishable key only.

## Server-only secrets
Configure secrets in the hosting provider's encrypted secret store. Never put them in NEXT_PUBLIC_* or EXPO_PUBLIC_* variables and never commit them.
- Supabase secret/service-role key.
- Cloudflare Worker secrets and queue configuration.
- Midtrans server key and webhook configuration.
- Social provider client secrets and OAuth token-encryption key.
- AI provider keys.
- Sentry server credentials and email provider credentials.

Do not send secrets in chat.
