# Publify — Project Status

**Tagline:** ONE PLATFORM. EVERY CHANNEL. COMPLETE CONTROL.
**Target Runtime in Workspace:** Native Android (Kotlin + Jetpack Compose + Material 3) backed by Firebase (`Auth`, `Cloud Firestore`, `App Check`, `Firebase AI Logic`).

## 1. Summary Status
- **Android Application Core:** `IMPLEMENTED` — Complete Material 3 Compose application with adaptive navigation (`NavigationBar` on compact screens, `NavigationRail` on expanded `>= 840.dp`), Ocean Blue `#168BDB` default theme, 10 preset themes (Light / Dark / System), and 9 PRD languages (`en`, `id`, `es`, `pt`, `fr`, `de`, `ja`, `ko`, `zh`).
- **Firebase Android foundation:** `PARTIALLY IMPLEMENTED` — Google Sign-In, named Cloud Firestore database, Firebase AI Logic, and App Check are present. However, the repository has no trusted application backend for payment-verified entitlements, membership lifecycle, or authoritative AI metering. The current P0 rules hardening exists only in draft PR #1 and has not been deployed or emulator-verified.
- **External SaaS Infrastructure (Outside Container):** `BLOCKED / EXTERNAL SETUP REQUIRED` — Next.js Web application, Cloudflare Workers/Pages/R2/Queues/Cron, Supabase PostgreSQL, Midtrans Snap/Core production server settlement, and third-party Social Platform Developer App Reviews (Meta, TikTok, Google/YouTube, X, LinkedIn, Pinterest, Snapchat, Telegram, WhatsApp Cloud API). See `KNOWN_LIMITATIONS.md` for details.

## 2. Module Status Breakdown
| Domain | Android + Firebase Status | External Web / Server Status | Notes |
| --- | --- | --- | --- |
| Google Auth & Multi-Workspace | `IMPLEMENTED` | `OUT_OF_CONTAINER` | Credential Manager Google Sign-In + Firestore workspace/member isolation |
| Pro 7-Member Cap & RBAC | `PARTIAL / P0 OPEN` | `BACKEND REQUIRED` | Role-aware Firestore restrictions are being hardened in draft PR #1; secure server-side invitations, authoritative membership lifecycle, and verified plan limits are not implemented |
| 11 Social Channels Registry | `IMPLEMENTED` | `BLOCKED_APP_REVIEW` | Channel management, API capability matrix, sync/reconnect state in Firestore; real OAuth callbacks require platform developer approvals + server redirect URIs |
| Composer, Calendar & Approvals | `IMPLEMENTED` | `OUT_OF_CONTAINER` | Multi-platform composer, Photo Picker, SAF Google Drive picker, draft/schedule/approval/retry flows |
| Monday-Style Projects & Tasks | `IMPLEMENTED` | `OUT_OF_CONTAINER` | Kanban, List, Timeline views + checklists + post linking |
| AI Assistant (`Firebase.ai`) | `CLIENT FOUNDATION ONLY` | `SERVER METERING REQUIRED` | Generation UI exists, but client-side quota checks and estimated costs are not authoritative; PAYG must remain disabled until server proxy, provider usage metering, and spend ledger exist |
| Read-Only Unified Inbox | `IMPLEMENTED` | `WEBHOOK_REQUIRED` | Read-only inbox + sentiment/intent badges; zero DM/comment reply controls per PRD |
| Analytics, Campaigns & PDF/CSV Reports | `IMPLEMENTED` | `OUT_OF_CONTAINER` | Live workspace/channel metrics, campaign tracker, local Android `PdfDocument` & CSV export via `FileProvider` |
| Billing Plans, PAYG & Super Admin | `UI / CATALOG ONLY` | `P0 BACKEND REQUIRED` | Plan catalog and controls exist; no verified Midtrans settlement or server-owned subscription/entitlement lifecycle |

## 3. P0 Security Remediation Status

Draft PR: https://github.com/Morepp461/Publify/pull/1

The branch tightens client Firestore writes for entitlements, membership, AI logs, content approvals, publishing state, workspace modules, and inbox ingestion. It is not deployed and is not a complete remediation. Trusted backend endpoints for billing, invitations, workspace provisioning, and AI metering are still absent. Do not treat the app as production-ready for paid subscriptions, team invitations, or PAYG.

The PRD v1.0 target stack (Next.js, React Native/Expo, Supabase, Cloudflare Workers/Queues/Cron) also remains different from the current Android/Firebase repository implementation.
