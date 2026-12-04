# Cloudflare Worker services

This directory is reserved for the PRD background-job runtime: publishing dispatch, retries, provider webhooks, analytics synchronization, report generation, and automation execution using Workers, Queues, and Cron.

No queue consumer or scheduled publishing endpoint is enabled yet. Implement each job only after the corresponding Supabase schema, authorization boundary, idempotency contract, provider adapter, retry policy, and observability are tested. Store secrets as encrypted Cloudflare Worker secrets, never in source control.
