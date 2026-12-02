# Publify — System Architecture

## 1. Overview
Publify Android follows an **MVVM + Repository** architecture built with **Kotlin**, **Jetpack Compose (Material 3)**, **Coroutines/Flow**, and **Firebase**.

## 2. Package Structure (`com.example`)
- `com.example.MainActivity`: Edge-to-edge host, synchronous `configureAppCheck(this)` initialization, adaptive `NavigationBar` / `NavigationRail` scaffold, Google Sign-In lifecycle wiring.
- `com.example.data.model.PublifyModels`: Immutable `@Keep` / `@IgnoreExtraProperties` Firestore domain models (`UserProfile`, `Workspace`, `WorkspaceMember`, `Brand`, `SocialAccount`, `ContentPost`, `Project`, `ProjectTask`, `Campaign`, `InboxItem`, `WorkflowAutomation`, `AiUsageLog`, `NotificationItem`, `ExportReportRecord`), `PlanTier`, `WorkspaceRole`, and `SocialPlatformRegistry`.
- `com.example.data.repository.PublifyRepository`: Named Cloud Firestore database (`R.string.firestore_database_id`) repository using `callbackFlow` snapshot listeners with `ServerTimestampBehavior.ESTIMATE`, bounded `.whereArrayContains("memberUids", uid)` queries, and `Result<T>` error mapping (`FirestoreErrorHandler`).
- `com.example.data.ai.PublifyAiService`: `FirebaseGeminiAiService` backed by Firebase AI Logic (`Firebase.ai`) with `gemini-3.8-flash` (chat + structured JSON `Schema.obj` captions) and `gemini-3.5-flash-lite` (fast drafts + inbox sentiment classification), 60-second request timeouts, and explicit quota/PAYG cap verification (`evaluateQuota`).
- `com.example.data.preferences.UserPreferencesStore`: Android DataStore storing selected theme preset (10 presets), theme mode (System/Light/Dark), language code (9 languages), and active workspace ID.
- `com.example.ui.auth.GoogleAuthHelper`: Credential Manager integration (`GetGoogleIdOption` for auto sign-in, `GetSignInWithGoogleOption` for interactive sign-in) and Firebase Auth session sync.
- `com.example.ui.viewmodel.PublifyViewModel`: Reactive state coordinator combining Auth, DataStore preferences, Firestore listeners, AI streaming, and local PDF/CSV report generation (`PdfDocument` + `FileProvider`).
- `com.example.ui.screens.*`: Modular Material 3 screens (`DashboardScreen`, `PublishScreen`, `ProjectsScreen`, `AnalyticsScreen`, `MoreHubScreen`, `AiAssistantScreen`, `InboxScreen`, `ChannelsTeamScreen`, `OperationsBillingScreen`).

## 3. Firestore Data Model & Security Rules
- Top-level collections: `/admins/{uid}`, `/users/{uid}`, `/workspaces/{workspaceId}`.
- Workspace subcollections: `members`, `brands`, `social_accounts`, `posts`, `projects`, `tasks`, `campaigns`, `inbox_items`, `automations`, `ai_logs`, `notifications`, `reports`.
- **Denormalized Membership (`memberUids`)**: Every workspace subcollection document embeds `memberUids` (validated in `firestore.rules` with `uids.size() <= 25`) so Firestore list queries enforce zero-trust tenant isolation without expensive cross-document `get()` fan-out.
