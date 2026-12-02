# Publify — Implementation Roadmap

## Phase 1: Foundation, Identity & Security (`COMPLETED IN ANDROID`)
- App identity (`com.aistudio.publify.kxqmpz`), custom Ocean Blue adaptive launcher icon, bundled typography (`Plus Jakarta Sans`, `Inter`, `JetBrains Mono`), and hero banner.
- Google Sign-In via Jetpack `CredentialManager` (`GetSignInWithGoogleOption` + `GetGoogleIdOption`).
- Named Cloud Firestore database provisioning, `firebase-blueprint.json`, zero-trust `firestore.rules`, and Firestore emulator test suite (`firestore.test.js`).
- Firebase App Check initialization before Compose UI.

## Phase 2: Core Multi-Workspace SaaS & Publishing (`COMPLETED IN ANDROID`)
- Multi-workspace & multi-brand switching, Owner role superset, Pro plan 7-member cap (1 Owner + 6 invited).
- Multi-platform Content Composer with zero-permission Photo Picker (`PickVisualMedia`), SAF document/Google Drive URI import, caption/hashtag/location metadata, draft/schedule/approval/failed-retry workflows, and Calendar/Queue tabs.
- All 11 PRD social platforms modeled with explicit official API capabilities and review requirements.

## Phase 3: Work Management, AI, Inbox & Reporting (`COMPLETED IN ANDROID`)
- Monday-style Projects & Tasks (Kanban, List, Timeline) synced via Firestore snapshot listeners.
- Firebase AI Logic (`gemini-3.8-flash`, `gemini-3.5-flash-lite`) streaming assistant, structured JSON caption generator, and inbox sentiment classification with strict free-quota + opt-in PAYG cap guards.
- Read-only Unified Inbox (no reply buttons), Workflow Automations, Notifications, Campaigns, Analytics, and native PDF/CSV report export.
- 10 curated themes (Light / Dark / System) and 9 PRD languages persisted via DataStore.

## Phase 4: External Production Infrastructure (`NEXT — REQUIRES EXTERNAL ACCOUNTS & DEPLOYMENT`)
1. Deploy Web SaaS client (`Next.js` on Cloudflare Pages) + API Workers (`Cloudflare Workers`, `Queues`, `Cron Triggers`).
2. Configure OAuth Apps & submit App Reviews for Meta (Instagram/Facebook/Threads/WhatsApp), TikTok, YouTube/Google, X, LinkedIn, Pinterest, Snapchat, and Telegram Bot webhooks.
3. Deploy server-side Midtrans Snap/Core payment webhook verification and automated subscription renewal settlement.
4. Set up production Admin/Custom Claims provisioning workflow alongside `/admins/{uid}` allowlist.
