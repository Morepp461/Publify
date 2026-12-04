# Publify Feature Matrix

Status values: NOT_STARTED, SCAFFOLD, IN_PROGRESS, BLOCKED_EXTERNAL_SETUP, VERIFIED.

| PRD domain | Current status | Completion evidence required |
|---|---|---|
| Web application | SCAFFOLD | Production build, responsive E2E, accessibility checks |
| Android application | SCAFFOLD | Expo Android build, device tests, navigation and lifecycle |
| Shared backend | BLOCKED_EXTERNAL_SETUP | Dedicated Supabase project, schema, migrations, RLS tests |
| Auth and account security | SCAFFOLD | Email/password, Google OAuth, verification, recovery, MFA, sessions, export/deletion |
| Workspaces and agency | NOT_STARTED | Membership lifecycle, scoped client access, cross-tenant RLS tests |
| Brands | NOT_STARTED | CRUD, membership, social-account assignment |
| Social integrations (11) | NOT_STARTED | Official capability proof, OAuth, refresh, revoke, health |
| Composer and content lifecycle | NOT_STARTED | Validation, per-platform variants, approval history, safe transitions |
| Calendar and scheduling | NOT_STARTED | Timezone correctness, queue controls, idempotent jobs |
| Google Drive and Canva | NOT_STARTED | Authorized OAuth, minimum scopes, picker/import/export tests |
| AI and PAYG | NOT_STARTED | Consent, provider/model selection, real usage, cost ledger, caps, stop behavior |
| Analytics and insights | NOT_STARTED | Authorized data sync, timestamps, metric definitions, historical tests |
| Reporting and exports | NOT_STARTED | PDF, Excel, CSV, PowerPoint and scheduled delivery tests |
| Team, chat and activity | NOT_STARTED | Server-side roles, invitations, message authorization, audit trail |
| Projects and campaigns | NOT_STARTED | Kanban/List/Calendar/Timeline, tasks, campaign linkage |
| Unified Inbox and listening | NOT_STARTED | Read-only enforcement and authorized-source ingestion |
| Automation | NOT_STARTED | Trigger/action permission checks, loop prevention, retries, idempotency |
| Notifications | NOT_STARTED | In-app, web push, Android push, email and preferences |
| Plans, billing and ads | NOT_STARTED | Server entitlements, signed payment webhook, renewals, invoices, limits |
| Super Admin | NOT_STARTED | Restricted admin access, audited overrides, support impersonation controls |
| Monitoring | NOT_STARTED | Sentry, PostHog privacy controls, queue and cost telemetry |
| Public API and webhooks | NOT_STARTED | Scoped keys, signatures, rate limits, retries, audit |
| CI/CD and deployment | SCAFFOLD | Passing CI, migrations, deployments, health and smoke tests |
