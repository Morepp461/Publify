# Changelog

## v1.0.0 — Initial Android + Firebase Release
- **Identity & Theme:** Configured package `com.aistudio.publify.kxqmpz`, custom Ocean Blue `#168BDB` adaptive launcher icon, bundled typography (`Plus Jakarta Sans`, `Inter`, `JetBrains Mono`), 10 preset themes (Light / Dark / System), and 9 PRD languages (`en`, `id`, `es`, `pt`, `fr`, `de`, `ja`, `ko`, `zh`).
- **Authentication & Security:** Implemented Google Sign-In with Jetpack `CredentialManager`, Firebase Auth, App Check initialization, `firebase-blueprint.json`, zero-trust `firestore.rules`, and Firestore Emulator tests (`6/6` passing).
- **SaaS Workspace Core:** Built multi-workspace & multi-brand switching, RBAC roles with Owner superset, and Pro 7-member cap enforcement.
- **Publishing & Work Management:** Implemented Multi-Platform Composer (Photo Picker + SAF Google Drive URI import), Calendar & Queue, Approval & Failed-Retry workflows, 11-platform API capability registry, and Monday-style Kanban/List/Timeline Projects & Tasks.
- **AI, Analytics, Operations & Billing:** Integrated Firebase AI Logic (`gemini-3.8-flash`, `gemini-3.5-flash-lite`) with free-quota + PAYG cap protection, Read-Only Unified Inbox with AI sentiment classification, Campaigns & Charts, native PDF/CSV export, Automations, Notifications, Billing & PAYG console, and Super Admin overview.
