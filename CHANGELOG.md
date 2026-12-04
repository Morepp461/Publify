# Changelog

## PRD v1.0 architecture migration — 4 December 2026
- Closed the legacy Firestore security PR as superseded by the approved PRD architecture.
- Created the PRD migration branch feat/prd-v1-platform-foundation and draft PR #2.
- Added the Next.js web shell, Supabase SSR session client, login action, and Next.js 16 proxy session refresh.
- Added the Expo SDK 58 Android shell and SecureStore-backed Supabase client factory.
- Added shared TypeScript domain types for plan tiers, workspace roles, content statuses, permissions, and supported social providers.
- Added GitHub Actions workspace typecheck and web production-build workflow.
- Rewrote architecture, status, feature matrix, roadmap, security, QA, and deployment documentation to reflect verified state and outstanding blockers.

This entry records repository changes, not a production release. Supabase schema/RLS, Cloudflare job processing, social provider integrations, Midtrans settlement, and production deployment remain incomplete.
