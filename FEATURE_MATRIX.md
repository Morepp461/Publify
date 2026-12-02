# Publify — Feature Matrix

| Feature Area | PRD Scope | Implementation Status | Details |
| --- | --- | --- | --- |
| Auth & Session | Google Sign-In, Auto Sign-In, Sign-Out | `IMPLEMENTED` | `CredentialManager` + Firebase Auth (`NonCancellable` credential clear on sign-out) |
| Multi-Workspace & Agency | Multiple workspaces, switch, create, brands | `IMPLEMENTED` | Firestore `/workspaces` filtered by `memberUids` + `/brands` subcollection |
| Role & Member Cap | Owner superset, 6 RBAC roles, Pro = 7 max | `IMPLEMENTED` | Enforced in UI, `PublifyViewModel`, and `firestore.rules` (`maxMembers` & `isValidMemberUids`) |
| 11 Social Channels | IG, FB, TT, YT, X, Threads, LI, Pin, TG, WA, Snap | `PARTIAL_CLIENT` | Channel registry, capability flags, sync/token status in Android; live external OAuth tokens require platform App Review & backend callback workers |
| Content Composer & Queue | Draft, Schedule, Approval, Retry Failed, Preview | `IMPLEMENTED` | Full Firestore `/posts` pipeline + Photo Picker + SAF Google Drive picker |
| Projects & Tasks | Kanban, List, Timeline, Checklists | `IMPLEMENTED` | Firestore `/projects` & `/tasks` with priority, assignee, checklist progress |
| Analytics & Campaigns | Metrics, Charts, Campaigns, PDF/CSV Export | `IMPLEMENTED` | Live workspace aggregations, Compose Canvas charts, native Android `PdfDocument` + CSV share |
| Unified Inbox | Read-only inbox + Sentiment/Intent tags | `IMPLEMENTED` | Strict read-only policy; zero reply/DM send actions |
| AI Assistant | Chat, Caption JSON, Sentiment, PAYG guard | `IMPLEMENTED` | Firebase AI Logic (`gemini-3.8-flash` & `gemini-3.5-flash-lite`) + Firestore `/ai_logs` |
| Automations & Notifications | Rule toggles, Alerts feed | `IMPLEMENTED` | Firestore `/automations` & `/notifications` |
| Themes & Localization | 10 Themes (L/D/Sys), 9 Languages | `IMPLEMENTED` | DataStore persistence + Ocean Blue `#168BDB` default |
| Billing & Midtrans | Plan tiers, PAYG cap, Ads notice on Free | `PARTIAL_CLIENT` | Tier selection & PAYG cap config persisted; real Midtrans payment settlement requires external webhook server |
| Super Admin | Global workspace telemetry & overrides | `IMPLEMENTED` | Gated by Firestore `/admins/{uid}` + `admin: true` claim |
