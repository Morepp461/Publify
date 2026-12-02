PUBLIFY

ONE PLATFORM. EVERY CHANNEL. COMPLETE CONTROL.

PRODUCT REQUIREMENTS DOCUMENT \| VERSION 1.0

2 December 2026

  Property         Specification
  ---------------- -----------------------------------------------------
  Product          All-in-One Social Media & Marketing Management SaaS
  Platforms        Web application + native Android application
  Business model   Free / Pro / Business / Enterprise
  Market           Global
  Languages        Multilingual
  Status           Final product requirements baseline

This document defines the product scope, user-facing behavior, business
rules, recommended architecture, security requirements, and acceptance
criteria. It does not claim that implementation or third-party API
approvals have already been completed.

## 1. Product vision and objectives

Vision: Publify centralizes social media publishing, scheduling,
analytics, reporting, campaign operations, project management, team
collaboration, audience monitoring, and workflow automation in one
workspace.

Target users: Individuals, content creators, SMEs, marketing
departments, digital agencies, and enterprise organizations.

Objectives: Centralize social accounts; simplify cross-platform
publishing; provide analytics and reports; automate workflows; support
multi-workspace agency operations; provide controlled AI assistance;
deliver web and Android experiences.

Principles: One shared backend; workspace-level data isolation; official
and authorized integrations; no fake capabilities; server-enforced
entitlements; auditable financial operations; all features require
functional UI, backend, permissions, validation, and tests.

## 2. Scope and exclusions

Included: Authentication, profiles, multi-workspace, agency mode,
brands, social integrations, composer, scheduling, approvals, calendar,
Google Drive import, Canva integration, analytics, reports, team
collaboration, chat, projects, campaigns, read-only Unified Inbox,
sentiment analysis, social listening, automation, AI, billing, Super
Admin, public API, webhooks, monitoring, Android app.

Excluded: Permanent Media Library, dedicated permanent asset storage,
competitor tracking, influencer database/management, paid ad management,
replying to comments, sending DMs, AI auto-replies, chatbots,
unauthorized scraping, and bypassing provider restrictions.

Media sourcing: Select files directly from device gallery/browser file
picker, Google Drive, or supported Canva export/import. Temporary
processing or provider-required hosting may be used only when necessary,
with expiry and cleanup.

## 3. Technology and architecture

Web: Next.js, React, TypeScript, Tailwind CSS, responsive component
architecture.

Android: React Native + Expo + TypeScript, native Android application,
bottom navigation, push notifications, native gallery/document picker.

Backend/data: Supabase PostgreSQL, Supabase Auth, RLS, database
functions, Realtime, and Edge Functions where appropriate.

Background jobs: Cloudflare Workers, Queues, and Cron for scheduled
publishing, retries, webhooks, synchronization, report generation, and
automation.

Infrastructure: Cloudflare for edge/CDN/security; Sentry for
errors/performance; PostHog for product analytics; GitHub for source
control and CI; Midtrans for initial payments; Firebase Cloud Messaging
for Android push.

Architecture rules: Provider adapters; asynchronous jobs; idempotency;
quota and cost monitoring; replaceable integrations; no assumption of
unlimited free tiers.

Environments: No permanent staging environment is required. Automated
tests must use isolated fixtures and safe test credentials. Never run
destructive tests against production customer data.

## 4. Accounts, workspaces, agencies, and brands

Authentication: Email/password, Google login, additional OAuth where
appropriate, email verification, password recovery, MFA, passkeys where
supported, session/device management, login history, account export and
deletion.

Multi-workspace: One user can create and join multiple workspaces. Each
workspace has independent members, roles, brands, social connections,
content, projects, campaigns, analytics, billing, and settings.

Agency mode: Manage multiple client workspaces, assign team members per
client, provide restricted client access, request approvals, and
generate client-branded reports where entitled. Client data must remain
isolated.

Brands: Each workspace can create multiple brands with name, logo,
description, visual identity, default hashtags, assigned social
accounts, members, content, campaigns, and analytics.

## 5. Social integrations

Target platforms: Instagram, Facebook, TikTok, YouTube, X, Threads,
LinkedIn, Pinterest, Telegram, WhatsApp Business, and Snapchat.

Connection requirements: OAuth, multiple accounts where permitted,
account-to-brand assignment, granted permissions, token expiry/refresh,
revocation, health status, last synchronization, and backend-only token
handling.

Capability model: Each provider capability is verified against current
official API documentation, account eligibility, scopes, app review,
regional restrictions, quotas, and pricing. The product must not imply
universal feature parity.

Publishing modes: Direct publishing through an authorized API; assisted
publishing where the user completes the action in the native app;
read-only access where only retrieval is authorized.

Composer destinations: A single draft can target multiple platforms,
each with independent caption, hashtags, mentions, media, thumbnail,
schedule, and status. Music, location, tagging, and other metadata
appear only when supported.

Reliability: Retry transient failures with exponential backoff,
idempotency, duplicate prevention, attempt logs, provider response
verification, manual retry, failure notifications, and rate-limit
handling.

## 6. Content creation and publishing

Composer: Create posts; select multiple destinations; import from device
or Google Drive; edit per-platform captions and metadata; preview
formats; save drafts; request approval; publish immediately; or
schedule.

Content types: Text, single/multiple images, carousel, video, Reels,
Shorts, Stories, polls, documents, GIFs, and provider-specific supported
formats.

Editing: Where supported: crop/resize, video trimming, text overlay,
subtitles, thumbnail editing, filters, watermark, aspect ratio
adjustment, and format conversion.

Canva: Authorized connection, design selection, and import/export
workflow using available official capabilities.

Google Drive: OAuth, Google Picker, file selection, import selected
files, and minimum necessary scopes, preferably file-scoped access where
supported.

Lifecycle: Draft → Awaiting approval → Changes requested / Approved →
Scheduled → Publishing → Published or Failed → Archived.

Calendar and queue: Daily/weekly/monthly calendar; filters by workspace,
brand, platform, account, campaign, assignee, and status; safe drag/drop
rescheduling; queue time windows; pause/resume/reorder; recurring daily,
weekly, monthly, or custom schedules.

Validation: Validate type, size, dimensions, duration, metadata, and
destination-specific constraints before scheduling.

## 7. AI assistant and PAYG

AI functions: Caption and hashtag generation, content ideas, calendar
suggestions, scripts, rewriting, tone adjustment, platform adaptation,
image generation when a suitable provider is available, thumbnail/design
suggestions, performance summaries, posting recommendations, campaign
summaries, task generation, and workflow suggestions.

Provider design: Modular provider/model adapters. Record provider,
model, request type, usage, estimated/actual cost, latency, outcome, and
workspace/user attribution. Fallback only where user settings and data
policies allow.

Plan policy: Free: limited free-provider quota. Pro: expanded
free-provider quota. Business and Enterprise: free quota plus optional
paid PAYG.

PAYG safeguards: Disabled by default until explicit authorization;
provider/model selection; cost estimate where possible;
daily/monthly/workspace/user limits; usage history; threshold alerts;
stop new paid requests at limit; reconcile accepted requests; never
silently switch a free request to a paid provider.

## 8. Analytics and insights

Metrics: Followers, follower growth, reach, impressions, views,
engagement, engagement rate, likes, comments, shares, saves, profile
visits, link clicks, watch time, authorized audience demographics, and
best-performing content.

Views: Workspace, brand, platform, account, campaign, and individual
content analytics.

Comparison/history: Cross-platform comparison with metric-definition
caveats; 7-day, 30-day, 90-day, 6-month, 1-year, and custom date ranges.

Near real-time: Use webhooks where available and scheduled polling
otherwise. Display last-updated time and sync status. Do not promise
true real-time data where providers do not supply it.

AI insights: Performance summaries, trends, content
strengths/weaknesses, audience patterns, posting-time suggestions, and
campaign outcomes, with missing/delayed data disclosed.

## 9. Reporting

Creation: Manual and scheduled reports by workspace, brand, platform,
account, campaign, and date range.

Exports: PDF, Excel, CSV, PowerPoint, and controlled shareable dashboard
links.

Customization: Logo, brand identity, title, date range, selected
metrics, charts, descriptions, cover, and footer.

Delivery: Weekly, monthly, quarterly, and custom schedules; email
delivery; comparison against prior periods.

## 10. Team collaboration

Member limits: Free: 1 member. Pro: 7 total (1 owner + up to 6 invited).
Business: 25 proposed default. Enterprise: custom.

Roles: Owner, Admin, Manager, Editor, Publisher, Analyst, Client/Viewer.
Owner inherits all permissions available to other roles.

Granular permissions: Content create/edit/delete/publish/approve, social
connections, analytics, report export, campaigns, projects, billing, and
member management. Enforce server-side.

Approval: Example: Editor creates → Manager reviews → Client approves →
Publisher schedules/publishes. Support comments, rejection, revision
requests, history, and notifications.

Activity/chat: Audit invitations, role changes, content, approvals,
publishing, integrations, billing, and settings. Internal chat supports
direct/group messages, project discussions, mentions, attachments
through supported flows, read status, and notifications.

## 11. Project management

Views: Kanban, List, Calendar, and Timeline/Gantt.

Structure: Workspace → Project → Task → Subtask.

Task fields: Title, description, assignee, deadline, priority, status,
checklist, subtasks, supported attachments, comments, and activity
history.

Publishing integration: Connect tasks and projects to content
scheduling. Task completion must never bypass approval or publishing
permissions.

Client access: Clients can view assigned projects, review content,
approve, request revisions, and access permitted reports.

## 12. Unified Inbox and social listening

Unified Inbox: Read-only monitoring of supported comments, DMs,
mentions, tags, reviews, and story replies. Users can view, search,
filter, categorize, and mark read/unread. No reply/send controls,
auto-replies, or chatbots.

Sentiment: Classify supported text as positive, neutral, or negative
with confidence indicators. Treat as AI-assisted interpretation, not
verified fact.

Social listening: Monitor public brand keywords, mentions, topics,
hashtags, volume, sentiment summaries, and historical trends through
authorized sources. No competitor tracking, private-account access, or
unauthorized scraping.

## 13. Campaigns and automation

Campaigns: Name, description, brand, start/end dates, objectives, target
audience, optional budget field, assigned members, platforms, content,
and status. Views: overview, content, calendar, tasks, analytics,
reports, activity.

Campaign metrics: Available reach, impressions, engagement, views,
follower growth, clicks, and content performance. Paid advertising
execution is excluded.

Automation triggers: Approval, task completion, scheduled time,
supported mention, campaign creation, report generation, and publication
outcome.

Automation actions: Create task, notify member, generate report, add
content to queue, update project status, request approval, and trigger
authorized publishing.

Automation safety: Execution history, retry, failure alerts, limits,
loop protection, permission checks, and idempotency. Never bypass
approval or platform authorization.

## 14. Notifications

Channels: In-app, web push, Android push, and email.

Events: Approval, publication outcomes, comments/mentions, invitations,
assignments, deadlines, messages, reports, subscription/payment events,
account authorization expiry, and AI spending thresholds.

Preferences: Users configure categories and delivery channels. Critical
security/billing notices remain available where required.

## 15. Subscription and monetization

Plans: Free, Pro, Business, Enterprise.

Proposed pricing: Free: Rp0/\$0. Pro: Rp99,000/month or \$7/month.
Business: Rp399,000/month or \$25/month. Enterprise: custom. These are
recommendations pending market and cost validation.

Proposed limits: Free: 3 social accounts, 1 workspace, 1 member, 30
scheduled posts/month. Pro: 10 accounts, 3 workspaces, 7 members.
Business: 30 accounts, 10 workspaces, 25 members. Enterprise: custom.

Features: Free: basic analytics/reports and limited AI, with ads. Pro:
ad-free, advanced analytics/reports/scheduling/collaboration. Business:
agency/client approval, advanced analytics/automation, optional PAYG.
Enterprise: custom limits, organization administration, integrations,
white-label, priority support.

Entitlements: Central server-enforced entitlement system with feature
ID, enabled state, limit, reset period, plan association, optional
workspace override, and effective date. Defaults are source-controlled;
admin overrides are auditable.

Billing: Midtrans initially. Monthly/annual billing, upgrade/downgrade,
renewal, payment history, invoices, failed-payment handling, grace
period, cancellation, and refund tracking.

Currency: Display local prices where possible. Verify Midtrans
settlement/currency support; convert to IDR at checkout where needed.
Add another payment provider if native multi-currency settlement becomes
necessary.

Advertising: Free users see ads; paid users are ad-free. Ads must not
obscure core controls or compromise privacy.

## 16. Super Admin

Administration: Manage users, workspaces, brands, subscriptions,
payments, AI usage, social integrations, announcements, feature flags,
support tickets, abuse reports, and system configuration.

User operations: Search, view, suspend, restore, inspect
subscription/workspace membership, grant premium access, modify
entitlements, and review activity.

Manual controls: Grant plans, set expiration, extend subscription,
adjust limits, and apply temporary exceptions. Log every change.

Monitoring: Active/registered users, subscriptions, database
utilization, queue health, API usage, publishing failures, AI
consumption, external storage usage, and application errors.

Financial analytics: MRR, ARR, conversions, churn, revenue by plan,
failed payments, refunds, AI costs, and estimated operating costs.

Impersonation: Restricted authorized support session, visible indicator,
audit trail, time limit, and restrictions on sensitive actions.

## 17. Security and privacy

Authentication: Secure sessions, MFA, passkeys where supported, login
rate limiting, and recovery protection.

OAuth tokens: Encrypt at rest using envelope encryption and managed
keys; rotate keys; restrict access; never expose tokens to frontend.

Database: PostgreSQL RLS, workspace authorization, least privilege,
service-role isolation, secure functions, and audit logs.

API: Rate limiting, input validation, request authentication, webhook
signature verification, idempotency, and secret management.

Privacy: Data export, account deletion, integration revocation, privacy
settings, and applicable jurisdictional privacy rights. Never log
passwords, tokens, or sensitive personal information.

## 18. Design and localization

Visual identity: Ocean Blue primary color #168BDB; modern, professional,
clean, structured, subtle glass elements, high readability;
Monday-inspired workspace experience.

Themes: 10 preset themes, each supporting Light, Dark, and System modes.

Navigation: Website: persistent sidebar. Android: bottom navigation for
primary sections and contextual navigation for secondary features.

Dashboard: Rearrange widgets, enable/disable widgets, select analytics,
customize date ranges, and save preferences.

Localization: Indonesian, English, Spanish, Portuguese, French, German,
Japanese, Korean, and Chinese initially. All UI text uses localization
keys.

## 19. Data architecture

Identity/workspace tables: profiles, user_preferences, user_sessions,
workspaces, workspace_members, workspace_invitations, workspace_roles,
role_permissions, workspace_settings.

Brand tables: brands, brand_members, brand_social_accounts.

Social tables: social_providers, social_accounts,
social_account_permissions, social_oauth_tokens, social_sync_logs,
social_webhook_events.

Content tables: content_posts, content_destinations,
content_media_references, content_drafts, content_approvals,
content_comments, publishing_jobs, publishing_attempts,
publishing_queue, publishing_queue_items.

Analytics/report tables: analytics_snapshots, account_metrics,
content_metrics, audience_metrics, analytics_sync_jobs, reports,
report_templates, report_schedules, report_deliveries.

Team/project tables: conversations, conversation_members, messages,
message_attachments, notifications, activity_logs, projects,
project_members, tasks, subtasks, task_checklists, task_comments,
task_activities.

Campaign/listening tables: campaigns, campaign_members,
campaign_content, campaign_metrics, listening_queries,
listening_mentions, listening_metrics, listening_alerts.

Automation/AI tables: automation_workflows, automation_triggers,
automation_conditions, automation_actions, automation_executions,
ai_providers, ai_models, ai_usage_logs, ai_billing_records,
ai_spending_limits, ai_transactions.

Billing/admin tables: subscription_plans, subscription_entitlements,
subscriptions, invoices, payments, payment_webhooks, refunds,
entitlement_overrides, admin_audit_logs, support_tickets,
system_announcements, feature_flags, system_settings.

Data rules: This is a logical table inventory, not final migrations.
Specify columns, constraints, indexes, retention, and RLS policies in
technical design. Use UUIDs, foreign keys, transactional financial
operations, and workspace ownership on tenant records.

## 20. API architecture

Internal modules: Authentication, Workspace, Brand, Social Account,
Publishing, Content, Calendar, Analytics, Reporting, Team, Project,
Campaign, Inbox, Social Listening, Automation, AI, Subscription, Admin.

Standards: Versioned endpoints, consistent responses, authentication,
authorization, validation, pagination, rate limiting, idempotency, error
codes, and request tracing.

Public API: Business/Enterprise access according to entitlement. API
keys must be creatable, revocable, rotatable, permission-scoped,
usage-tracked, and limited.

Webhooks: content.created, content.approved, content.published,
content.failed, task.created, task.completed, campaign.updated,
report.generated, social_account.disconnected, subscription.updated.
Verify signatures and retry delivery.

## 21. QA, CI/CD, and deployment

Unit tests: Business logic, entitlements, permissions, content
validation, scheduling, financial calculations, and AI usage.

Integration tests: Authentication, database/RLS, OAuth, social adapters,
payment, webhooks, notifications, and jobs.

E2E tests: Registration, workspace, account connection, content
creation, approval, scheduling, publishing, analytics, reports,
subscription, payment, and deletion.

Security tests: RLS, privilege escalation, cross-workspace isolation,
token exposure, API abuse, webhook verification, and authentication.

Mobile tests: Navigation, file selection, upload, push, sessions,
responsiveness, deep links, and lifecycle.

CI pipeline: Feature branch → lint/type checks →
unit/integration/security tests → migration validation → production
build → review/PR → merge → production deploy → smoke tests.

Release gate: Build, CI, migrations, deployment, application health,
critical workflows, and post-deployment smoke tests must pass before a
release is marked complete.

## 22. Acceptance criteria

Product: Web and Android build/run; shared backend; localization and all
themes work.

Identity: Authentication, workspaces, agency, brands, tenant isolation,
and server-side roles work.

Integrations: OAuth, refresh, revocation, connection status, permission
visibility, and provider restrictions work.

Publishing: Gallery/Drive import, composer, drafts, approvals, calendar,
scheduling, retries, and duplicate prevention work.

Analytics/reporting: Sync, historical views, comparisons, AI insights,
PDF/Excel/CSV/PowerPoint exports work.

Collaboration: Invitations, Pro 7-member limit, approvals, activity log,
chat, client access restrictions work.

Projects/campaigns: Kanban, List, Calendar, Timeline, tasks, subtasks,
campaign integration work.

Inbox/listening: Read-only restrictions, interaction retrieval,
sentiment, and authorized listening work.

Monetization: Plans, limits, ads, payment, entitlement overrides, PAYG
consent, and spending caps work.

Admin/quality: Admin tools, audit logs, monitoring, impersonation
controls, automated tests, CI, migrations, deployment, and smoke tests
pass.

## 23. Success metrics

Product metrics: Registered users, monthly active users, active
workspaces, connected accounts, successful publications, publication
failure rate, publishing latency, report success, collaboration
activity.

Business metrics: Free-to-paid conversion, subscription retention, MRR,
churn, AI cost per paying workspace, infrastructure cost per active
user, and customer satisfaction.

## 24. Final product definition

Definition: Publify is an all-in-one social media and marketing
management platform that brings content publishing, analytics,
reporting, collaboration, project management, campaign management,
audience monitoring, and workflow automation into one unified ecosystem.

Tagline: ONE PLATFORM. EVERY CHANNEL. COMPLETE CONTROL.
