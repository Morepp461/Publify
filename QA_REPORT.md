# Publify QA Report

## Current PRD-aligned branch

| Check | Result | Notes |
|---|---|---|
| pnpm dependency installation | PASSED | GitHub Actions run 47276747074 |
| Shared/web/mobile TypeScript checks | PASSED | GitHub Actions run 47276747074 |
| Next.js production build | PASSED | GitHub Actions run 47276747074 |
| Expo Android native build | NOT RUN | Requires Android build job/device validation |
| Supabase migrations and pgTAP/RLS tests | BLOCKED | Dedicated Supabase project and schema are not yet provisioned |
| Social provider integration tests | NOT RUN | No provider OAuth credentials or approved apps configured |
| Midtrans webhook tests | NOT RUN | No server integration or sandbox credentials configured |
| E2E/security/load tests | NOT RUN | Not yet implemented for the new architecture |
| Production deployment and smoke tests | NOT DEPLOYED | No production environment configured |

## Legacy prototype test records
Historical Kotlin/Firebase test records refer only to the legacy prototype. They do not verify the PRD-aligned web/mobile stack and must not be used as release evidence for the new architecture.

## Release gate
Do not mark a release complete until all PRD-required unit, integration, RLS/security, E2E, mobile, migration, build, deployment, health, and post-deployment smoke checks pass.
