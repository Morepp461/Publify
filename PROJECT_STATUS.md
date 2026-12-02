# Publify — Project Status

**Tagline:** ONE PLATFORM. EVERY CHANNEL. COMPLETE CONTROL.
**Target Runtime in Workspace:** Native Android (Kotlin + Jetpack Compose + Material 3) backed by Firebase (`Auth`, `Cloud Firestore`, `App Check`, `Firebase AI Logic`).

## 1. Summary Status
- **Android Application Core:** `IMPLEMENTED` — Complete Material 3 Compose application with adaptive navigation (`NavigationBar` on compact screens, `NavigationRail` on expanded `>= 840.dp`), Ocean Blue `#168BDB` default theme, 10 preset themes (Light / Dark / System), and 9 PRD languages (`en`, `id`, `es`, `pt`, `fr`, `de`, `ja`, `ko`, `zh`).
- **Firebase Cloud Backend (Android):** `IMPLEMENTED & RULES DEPLOYED` — Provisioned Firebase project `vreeo-assistant` with Google Sign-In (`CredentialManager`), named Cloud Firestore database (`ai-studio-android-publify-a9553e46-2e90-4c4a-b486-dd702f8b7764`), zero-trust `firestore.rules` (6/6 emulator rules tests passed + deployed), and Firebase AI Logic (`gemini-3.8-flash`, `gemini-3.5-flash-lite`) protected by Play Integrity / Debug App Check.
- **External SaaS Infrastructure (Outside Container):** `BLOCKED / EXTERNAL SETUP REQUIRED` — Next.js Web application, Cloudflare Workers/Pages/R2/Queues/Cron, Supabase PostgreSQL, Midtrans Snap/Core production server settlement, and third-party Social Platform Developer App Reviews (Meta, TikTok, Google/YouTube, X, LinkedIn, Pinterest, Snapchat, Telegram, WhatsApp Cloud API). See `KNOWN_LIMITATIONS.md` for details.

## 2. Module Status Breakdown
| Domain | Android + Firebase Status | External Web / Server Status | Notes |
| --- | --- | --- | --- |
| Google Auth & Multi-Workspace | `IMPLEMENTED` | `OUT_OF_CONTAINER` | Credential Manager Google Sign-In + Firestore workspace/member isolation |
| Pro 7-Member Cap & RBAC | `IMPLEMENTED` | `OUT_OF_CONTAINER` | Owner + up to 6 invited members enforced in app logic + Firestore rules |
| 11 Social Channels Registry | `IMPLEMENTED` | `BLOCKED_APP_REVIEW` | Channel management, API capability matrix, sync/reconnect state in Firestore; real OAuth callbacks require platform developer approvals + server redirect URIs |
| Composer, Calendar & Approvals | `IMPLEMENTED` | `OUT_OF_CONTAINER` | Multi-platform composer, Photo Picker, SAF Google Drive picker, draft/schedule/approval/retry flows |
| Monday-Style Projects & Tasks | `IMPLEMENTED` | `OUT_OF_CONTAINER` | Kanban, List, Timeline views + checklists + post linking |
| AI Assistant (`Firebase.ai`) | `IMPLEMENTED` | `OUT_OF_CONTAINER` | Streaming chat, structured JSON captions, sentiment classification, quota & opt-in PAYG cap checks |
| Read-Only Unified Inbox | `IMPLEMENTED` | `WEBHOOK_REQUIRED` | Read-only inbox + sentiment/intent badges; zero DM/comment reply controls per PRD |
| Analytics, Campaigns & PDF/CSV Reports | `IMPLEMENTED` | `OUT_OF_CONTAINER` | Live workspace/channel metrics, campaign tracker, local Android `PdfDocument` & CSV export via `FileProvider` |
| Billing Plans, PAYG & Super Admin | `IMPLEMENTED` | `MIDTRANS_SERVER_REQUIRED` | Plan catalog (`Free`, `Pro`, `Business`, `Enterprise`), ad-free flag, PAYG cap controls, Super Admin workspace overview |
