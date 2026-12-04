# Publify Implementation Roadmap

The PRD is the scope authority. Work proceeds in dependency order; provider capabilities are enabled only after official authorization is verified.

## Phase 0 — Architecture migration
- [x] Record PRD v1.0 as baseline.
- [x] Establish PRD-aligned monorepo branch.
- [x] Add initial Next.js, Expo, and shared TypeScript foundations.
- [x] Add initial Cloudflare Worker health service.
- [x] Add web email/password and Google OAuth initiation, registration, and password recovery flows.
- [x] Add Android email/password sign-in/registration and SecureStore-backed session storage.
- [x] Pass GitHub Actions package install, typecheck, and web production build on foundation commit.
- [ ] Generate and commit pnpm lockfile from a reviewed dependency install.
- [ ] Validate Expo Android native build and device behavior.
- [ ] Remove/archive legacy Firebase/Kotlin runtime after replacement is stable.

## Phase 1 — Supabase foundation
- [ ] Owner creates a dedicated Publify Supabase project.
- [ ] Inspect current CLI and link only the dedicated project.
- [ ] Create migrations for profiles, preferences, workspaces, memberships, invitations, roles, permissions, and settings.
- [ ] Add RLS policies and pgTAP tests for cross-workspace isolation and privilege escalation.
- [ ] Verify email/Google Auth, email verification, recovery, MFA/session controls, export, and deletion against the project.
- [ ] Verify migrations and Supabase security advisors.

## Phase 2 — Core workspace and brand operations
- [ ] Workspace creation, switching, membership, invitation accept/reject, agency/client access.
- [ ] Brands, brand members, settings, audit events.
- [ ] Central entitlement service and plan limits enforced by trusted backend.

## Phase 3 — Content and publishing foundation
- [ ] Provider capability registry and account connection lifecycle.
- [ ] Content drafts, per-platform destinations, media references, approvals, calendar and queue.
- [ ] Cloudflare queue consumer, scheduler, retries, idempotency and publishing audit.
- [ ] Google Drive and Canva integrations using approved scopes and official APIs.

## Phase 4 — Operations and collaboration
- [ ] Projects, tasks, subtasks, chat, notifications, activity logs.
- [ ] Campaigns, automation workflows, read-only inbox and social listening.
- [ ] Analytics sync and report generation/export/delivery.

## Phase 5 — AI and monetization
- [ ] Provider/model adapters, real usage/cost metering and immutable transaction ledger.
- [ ] Explicit PAYG consent, selected provider/model, daily/monthly/user/workspace caps and hard-stop behavior.
- [ ] Midtrans checkout, signed webhooks, reconciliation, invoices, renewals, grace period and refunds.
- [ ] Ads policy for Free and ad-free paid entitlements.

## Phase 6 — Super Admin, security and release
- [ ] Super Admin, audited entitlement overrides and restricted support impersonation.
- [ ] Sentry, PostHog, API/webhook observability and alerting.
- [ ] E2E, mobile, security, migration and load tests.
- [ ] Production deploy, smoke tests and post-deploy health verification.
