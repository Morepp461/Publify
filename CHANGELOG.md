# Changelog

## PRD v1.0 architecture migration — 4 December 2026
- Closed the legacy Firestore security PR as superseded by the approved PRD architecture.
- Created the PRD migration branch feat/prd-v1-platform-foundation and draft PR #2.
- Added the Next.js web shell with Supabase SSR, email/password login and registration, Google OAuth initiation, password recovery, callback exchange, and sign-out actions.
- Added the Expo SDK 58 Android shell with email/password authentication UI and SecureStore-backed Supabase session storage.
- Added shared TypeScript domain types for plan tiers, workspace roles, content statuses, permission vocabulary, and social providers.
- Added a Cloudflare Worker health endpoint as the first infrastructure scaffold; no job queues or cron tasks are enabled.
- Added GitHub Actions checks for dependency installation, shared/web/mobile/worker typechecks, and Next.js production build. Run 47277128922 passed.
- Rewrote architecture, status, feature matrix, roadmap, security, QA, and deployment documentation to reflect verified state and outstanding blockers.

This entry records repository changes, not a production release. Supabase schema/RLS, Cloudflare job processing, social provider integrations, Midtrans settlement, AI/PAYG ledger, and production deployment remain incomplete.
