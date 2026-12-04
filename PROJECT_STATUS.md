# Publify Project Status

Baseline: PRD v1.0 (2 December 2026). Architecture decision: PRD-aligned stack. Dedicated Supabase project: awaiting owner provisioning.

## Verified state
- Existing repository was a native Kotlin + Jetpack Compose + Firebase prototype.
- The previous Firestore security PR was closed as superseded; it is not the target backend.
- New branch feat/prd-v1-platform-foundation is the active PRD migration branch.
- Initial Next.js web shell, Expo Android shell, shared TypeScript domain package, and workspace CI workflow have been added on that branch.
- Supabase Auth integration code is scaffolded but cannot be connected or verified until the dedicated project and environment variables exist.
- No Supabase schema or RLS migration has been applied.
- No Cloudflare Worker has been deployed.
- No social provider OAuth/publishing integration or Midtrans settlement is enabled.

## Status by area
| Area | Status | Evidence / blocker |
|---|---|---|
| PRD architecture migration | IN_PROGRESS | Monorepo foundation branch |
| Web app | SCAFFOLD | Next.js shell and server-side Supabase client |
| Android app | SCAFFOLD | Expo shell; auth and data not connected |
| Shared domain | FOUNDATION | Plan, role, content, provider types |
| Supabase database/Auth/RLS | BLOCKED_EXTERNAL_SETUP | Dedicated project not yet created |
| Cloudflare Workers/Queues/Cron | NOT_IMPLEMENTED | Worker infrastructure phase not started |
| Social integrations | NOT_IMPLEMENTED | Official credentials, scopes, reviews, and adapters required |
| AI/PAYG | NOT_IMPLEMENTED | Provider adapters, metering, consent, ledger, and caps required |
| Analytics/reporting | NOT_IMPLEMENTED | Provider sync and report pipelines required |
| Billing/Midtrans | NOT_IMPLEMENTED | Server order creation, signed webhook verification, reconciliation required |
| Super Admin | NOT_IMPLEMENTED | Admin identity and audit model required |
| CI | ADDED_NOT_YET_VERIFIED | GitHub Actions run required |
| Production deployment | NOT_DEPLOYED | No production configuration or secrets |

A feature is not complete when only its screen exists. It must include backend behavior, authorization, validation, error handling, tests, and observability.
