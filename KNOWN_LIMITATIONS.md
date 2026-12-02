# Publify — Known Limitations & External Dependencies

1. **Android-Only Container Scope:**
   This workspace builds and delivers the native Android (Kotlin + Jetpack Compose + Firebase) application. The companion Next.js Web application, Cloudflare Workers/Queues/Cron infrastructure, and Supabase PostgreSQL server are external to this Android build environment.
2. **Third-Party Social Platform OAuth & App Review:**
   All 11 PRD platforms (`Instagram`, `Facebook`, `TikTok`, `YouTube`, `X`, `Threads`, `LinkedIn`, `Pinterest`, `Telegram`, `WhatsApp Business`, `Snapchat`) have complete capability models, format constraints, and account connection states in Publify. However, live server-to-server OAuth token exchange and remote timeline publishing require approved Developer Apps (Meta App Review, TikTok Content Posting audit, LinkedIn Community Management approval, etc.) and HTTPS backend callback endpoints.
3. **Midtrans Server Settlement:**
   Plan selection (`Free`, `Pro`, `Business`, `Enterprise`), Free-tier ad disclosure, Pro 7-member limit enforcement, and opt-in PAYG monthly cap configuration are active in the Android app and persisted to Firestore. Actual IDR/USD card, QRIS, or Virtual Account settlement requires a server-side Midtrans Snap/Core webhook endpoint to cryptographically verify transactions before upgrading production entitlements.
4. **Unified Inbox Webhooks (Read-Only):**
   Per PRD product decisions, the Unified Inbox strictly operates in **Read-Only** mode with zero DM/comment reply buttons. Automated ingestion of live external DMs/comments requires platform webhooks forwarded from a backend worker into `/workspaces/{workspaceId}/inbox_items`.
5. **Subcollection `memberUids` Denormalization Cap:**
   `firestore.rules` enforces `memberUids.size() <= 25` on workspace subcollections to keep list queries fast and rule checks `get()`-free, which covers Free (1), Pro (7), and Business (25). Enterprise workspaces exceeding 25 concurrent members should manage additional collaborators through server-issued tokens or expanded membership rules.
