# Publify

**ONE PLATFORM. EVERY CHANNEL. COMPLETE CONTROL.**

Publify is an all-in-one social media and marketing management platform. Product scope is defined by PRD v1.0.

## Target architecture
- Web: Next.js, React, TypeScript.
- Android: React Native + Expo + TypeScript.
- Shared backend: Supabase PostgreSQL, Auth, RLS, Database Functions, Realtime, and Edge Functions where appropriate.
- Async infrastructure: Cloudflare Workers, Queues, and Cron.
- Operations: Cloudflare, Sentry, PostHog, GitHub Actions, Midtrans, and Firebase Cloud Messaging.

The previous Kotlin/Jetpack Compose + Firebase application is legacy reference only. It is not the target runtime and must not be extended as the production product.

## Repository layout
- apps/web — Next.js web application.
- apps/mobile — Expo Android application.
- packages/shared — shared domain types and business rules.
- supabase — Supabase CLI configuration, migrations, and database tests (project provisioning pending).
- apps/worker — Cloudflare job infrastructure (implementation phase pending).
- app/, Gradle files, and Firebase artifacts — legacy Android prototype.

## Requirements
Node.js 22.13+, pnpm 10.25+, and a dedicated Publify Supabase project (not provisioned yet).

## Local development
Run pnpm install, pnpm typecheck, pnpm --filter @publify/web dev, or pnpm --filter @publify/mobile start. Copy .env.example to the appropriate local environment file. Never expose Supabase secret/service-role keys to browser or mobile builds.

## Status
The PRD-aligned monorepo foundation is being established. Authentication screens and app shells are scaffolding only until the dedicated Supabase project, schema, RLS policies, and integration tests are in place. Social publishing, payment settlement, and background jobs remain disabled until trusted server integrations are implemented and verified.
