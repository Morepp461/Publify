# Supabase Schema Design — PRD v1.0

This is a design inventory, not an executable migration. The PRD explicitly defines the logical table inventory and requires physical columns, constraints, indexes, retention, and RLS to be designed in technical implementation. Create actual migration files with the Supabase CLI after the dedicated Publify project exists.

## Table inventory from PRD section 19

### Identity and workspace
profiles, user_preferences, user_sessions, workspaces, workspace_members, workspace_invitations, workspace_roles, role_permissions, workspace_settings.

### Brands
brands, brand_members, brand_social_accounts.

### Social integrations
social_providers, social_accounts, social_account_permissions, social_oauth_tokens, social_sync_logs, social_webhook_events.

### Content and publishing
content_posts, content_destinations, content_media_references, content_drafts, content_approvals, content_comments, publishing_jobs, publishing_attempts, publishing_queue, publishing_queue_items.

### Analytics and reports
analytics_snapshots, account_metrics, content_metrics, audience_metrics, analytics_sync_jobs, reports, report_templates, report_schedules, report_deliveries.

### Collaboration and project management
conversations, conversation_members, messages, message_attachments, notifications, activity_logs, projects, project_members, tasks, subtasks, task_checklists, task_comments, task_activities.

### Campaigns and listening
campaigns, campaign_members, campaign_content, campaign_metrics, listening_queries, listening_mentions, listening_metrics, listening_alerts.

### Automation and AI
automation_workflows, automation_triggers, automation_conditions, automation_actions, automation_executions, ai_providers, ai_models, ai_usage_logs, ai_billing_records, ai_spending_limits, ai_transactions.

### Billing and administration
subscription_plans, subscription_entitlements, subscriptions, invoices, payments, payment_webhooks, refunds, entitlement_overrides, admin_audit_logs, support_tickets, system_announcements, feature_flags, system_settings.

## Required physical design rules
- Use UUID primary keys and explicit foreign keys.
- Every tenant-owned record must carry a workspace ownership relationship.
- Add indexes for foreign keys, workspace-scoped list/filter patterns, scheduled job lookup, and unique idempotency keys where required.
- Define check constraints/enums for status, role, provider, and lifecycle fields; validate every transition on the trusted server side.
- Use transactions for payment, subscription, entitlement, AI usage, and financial ledger mutations.
- Keep OAuth token material encrypted and inaccessible to client roles. Separate sensitive token data from ordinary social account metadata.
- Define retention and deletion behavior for sessions, provider payloads, logs, analytics snapshots, and user data.
- Store role permissions as data in the role/permission model. The PRD names roles and permission categories but does not provide a complete role-to-permission matrix; do not invent one in migrations.
- Keep plan defaults source-controlled and apply audited workspace overrides only through trusted admin operations.

## RLS policy design requirements
- Enable RLS for every tenant-owned table exposed through the Data API.
- A tenant read requires authenticated identity plus active membership in the row's workspace.
- Writes additionally require the role permission for the requested action.
- UPDATE policies require both USING and WITH CHECK predicates so rows cannot be reassigned to another workspace.
- Workspace membership, invitations, role assignments, entitlements, payment state, OAuth tokens, publishing outcomes, AI usage, and financial records must not be client-authoritative.
- Test cross-workspace access, removed membership, invitation replay, role escalation, owner protections, and privileged-field mutation with pgTAP.
- Review Data API grants separately from RLS. Do not assume a table is reachable or protected merely because a policy exists.

## Required implementation sequence
1. Create the dedicated project and inspect current Supabase CLI version/help.
2. Generate the initial migration using the CLI migration-new command.
3. Implement identity/workspace/membership/role tables and their RLS policies first.
4. Add pgTAP tests before adding content or integration tables.
5. Add brands, social accounts, content lifecycle, and publishing queue in separate reviewed migrations.
6. Add remaining PRD table groups in dependency order.
7. Run local tests, security advisors, and schema diff review before applying to the dedicated project.
