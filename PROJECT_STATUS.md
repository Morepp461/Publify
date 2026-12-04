# Publify Project Status

Baseline: PRD v1.0 (2 December 2026). Architecture decision: PRD-aligned stack. Dedicated Supabase project: awaiting owner provisioning.

## Verified state
- Existing repository was a native Kotlin + Jetpack Compose + Firebase prototype.
- The previous Firestore security PR was closed as superseded; it is not the target backend.
- Active migration branch: feat/prd-v1-platform-foundation; draft PR #2.
- Next.js web foundation includes Supabase SSR session handling, email/password sign-in and registration, Google OAuth initiation, email recovery, callback exchange, and sign-out actions.
- Expo SDK 58 Android foundation includes email/password sign-in/registration and SecureStore-backed Supabase sessions.
- Shared TypeScript domain package defines plan tiers, workspace roles, content lifecycle statuses, permission vocabulary, and provider identifiers.
- Cloudflare Worker foundation exposes a non-sensitive health endpoint only. No queues, cron jobs, or business operations are enabled.
- GitHub Actions run 47277128922 passed package install, TypeScript checks for shared/web/mobile/worker, and Next.js production build on commit 90eca8f.
- No Supabase schema or RLS migration has been applied because the dedicated project is not yet created.
- No social provider OAuth/publishing integration, Midtrans settlement, AI/PAYG ledger, or production deployment is enabled.

## Status by area
| Area | Status | Evidence / blocker |
|---|---|---|
| PRD architecture migration | IN_PROGRESS | Monorepo branch and draft PR #2 |
| Web app | SCAFFOLD | Next.js shell and Supabase SSR; auth routes require live project configuration |
| Android app | SCAFFOLD | Expo shell and SecureStore Supabase client; native build/device tests pending |
| Shared domain | FOUNDATION | Plan, role, content, permission, provider types |
| Cloudflare Worker | SCAFFOLD | Health endpoint only; queues and cron not configured |
| Supabase database/Auth/RLS | BLOCKED_EXTERNAL_SETUP | Dedicated project not yet created |
| Social integrations | NOT_IMPLEMENTED | Official credentials, scopes, reviews, and adapters required |
| AI/PAYG | NOT_IMPLEMENTED | Provider adapters, metering, consent, ledger, and caps required |
| Analytics/reporting | NOT_IMPLEMENTED | Provider sync and report pipelines required |
| Billing/Midtrans | NOT_IMPLEMENTED | Server order creation, signed webhook verification, reconciliation required |
| Super Admin | NOT_IMPLEMENTED | Admin identity and audit model required |
| CI | VERIFIED_FOUNDATION | Run 47277128922 passed current foundation checks |
| Production deployment | NOT_DEPLOYED | No production configuration or secrets |

A feature is not complete when only its screen exists. It must include backend behavior, authorization, validation, error handling, tests, and observability.
