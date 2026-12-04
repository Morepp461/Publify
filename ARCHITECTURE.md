# Publify Architecture (PRD v1.0)

## Non-negotiable architecture
Publify uses one shared backend for web and Android. The Kotlin/Firebase prototype is legacy-only and is not an alternate production architecture.

### Applications
- apps/web: Next.js App Router, React, TypeScript. Server Components by default.
- apps/mobile: React Native + Expo + TypeScript. Android-first delivery with native bottom navigation, push notifications, and native file/document selection.
- packages/shared: provider-neutral domain types, permission vocabulary, validation contracts, and shared business rules.

### Backend and infrastructure
- Supabase PostgreSQL is the system of record; Supabase Auth handles identity and sessions.
- RLS is mandatory for every tenant-owned table in exposed schemas.
- Database functions handle atomic operations; Supabase Edge Functions are used for trusted request boundaries where appropriate.
- Cloudflare Workers, Queues, and Cron handle publishing, retries, webhooks, synchronization, reports, and automation.
- Cloudflare provides edge delivery and security. Sentry and PostHog provide error/performance monitoring and product analytics.
- Midtrans is the initial payment provider. Firebase Cloud Messaging is used for Android push notifications.

## Trust boundaries
1. Browser and mobile clients use only a Supabase publishable key.
2. No client may set plan entitlements, payment state, AI usage/cost ledger, social access tokens, publishing outcomes, or privileged membership state.
3. Secret keys are restricted to server-side runtimes and encrypted secret stores.
4. OAuth tokens are encrypted at rest and never returned to client applications.
5. Workspace membership and role checks are enforced by PostgreSQL RLS and trusted server functions, not UI visibility.
6. Every money/usage mutation is transactional and auditable.
7. Every queued job uses idempotency keys, bounded retries, and explicit terminal states.

## Tenant model
Tenant-owned records carry a workspace foreign key. Access is granted only when the authenticated user has an active membership in that workspace and the role permits the operation. Agency/client access is modeled as explicit memberships or scoped grants.

## Provider adapters
Each social network and AI provider is isolated behind an adapter. Capability flags derive from verified official API support, app review, scopes, account eligibility, regional restrictions, and quotas. Direct publishing, assisted publishing, and read-only capabilities are distinct states.

## Data model
The PRD logical table inventory is authoritative. Physical migrations must be created through Supabase CLI, with UUID keys, foreign keys, constraints, indexes, retention, grants, and explicit RLS policies. Do not treat the inventory as a finished schema.

## Release gates
A release is complete only after unit, integration, RLS/security, E2E, mobile, migration, build, deployment, health, and post-deployment smoke checks pass.
