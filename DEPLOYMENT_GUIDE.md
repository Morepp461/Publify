# Publify Deployment Guide (PRD v1.0)

## Current state
The PRD-aligned monorepo is under development. The dedicated Publify Supabase project has not been created, and no production deployment is configured. The legacy Firebase project is not the target backend.

## Local development
1. Install Node.js 22.13+ and pnpm 10.25+.
2. Run pnpm install from the repository root.
3. Copy the environment examples for the web and mobile applications.
4. Set only the dedicated Publify Supabase project URL and publishable key in client environments.
5. Run pnpm typecheck and pnpm --filter @publify/web build.
6. Run pnpm --filter @publify/mobile start for the Expo app.

## Supabase provisioning (pending)
1. Create a dedicated Supabase project named for Publify. Do not reuse Caleris or another unrelated project.
2. Configure Auth providers, redirect URLs, email delivery, MFA policy, and project API settings.
3. Initialize/link the repository with the current Supabase CLI after checking its version and help.
4. Create schema changes through CLI-generated migrations. Review grants and RLS, then run local database tests and security advisors.
5. Apply migrations to the Publify project only after review. Never use production customer data for destructive tests.

## Cloudflare provisioning (pending)
Create the required Workers, Queues, Cron Triggers, environment bindings, and encrypted secrets. Queue consumers must be idempotent and have bounded retry/dead-letter behavior. Do not enable publishing jobs before provider adapters and authorization checks are verified.

## Third-party integrations (pending)
Configure official OAuth applications, callback URLs, scopes, app reviews, Midtrans sandbox/production credentials, FCM, Sentry, and PostHog. Enable only capabilities confirmed by the provider's current official documentation and account eligibility.

## Production release gate
A release requires passing CI, type checks, unit/integration/E2E/security tests, migration validation, production build, deployment, health checks, and post-deployment smoke tests. Do not mark deployment successful until the host confirms it and the smoke tests pass.
