# Cloudflare Job Contracts — PRD v1.0

This document records the required background-job behavior. No queue bindings or business-job consumers are enabled yet.

## Job families
- Scheduled publishing and immediate publishing dispatch.
- Retry and reconciliation of publishing attempts.
- Social provider webhook ingestion and verification.
- Analytics synchronization and polling where webhooks are unavailable.
- Report generation and scheduled delivery.
- Automation workflow execution.

## Required envelope fields
Every queued job must carry a stable job identifier, job type, schema version, workspace ownership reference, creation time, idempotency key, and a minimal typed payload. Sensitive OAuth tokens, payment secrets, and unnecessary personal data must never be included in queue payloads.

## Execution guarantees
- Validate the message schema before processing.
- Re-check current workspace authorization, entitlements, provider capability, and approval state at execution time.
- Use an idempotency key to prevent duplicate side effects.
- Persist each attempt and terminal result to the trusted backend.
- Retry only transient failures with bounded exponential backoff.
- Send exhausted jobs to a dead-letter path and notify the responsible workspace members.
- Respect provider rate limits and Retry-After guidance.
- Never bypass content approval, user consent, provider restrictions, or plan entitlements.
- Keep job execution auditable and observable without logging secrets or sensitive content.

## Publishing lifecycle
The PRD content lifecycle is Draft → Awaiting approval → Changes requested / Approved → Scheduled → Publishing → Published or Failed → Archived. The Worker may execute only transitions authorized by the trusted backend. Provider success must be confirmed before marking a destination Published.

## Deployment gate
Do not configure production Queue or Cron bindings until the corresponding Supabase tables, RLS, trusted operation contracts, provider adapters, idempotency behavior, and integration tests are implemented.
