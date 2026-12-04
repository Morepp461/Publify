# Publify Security Checklist (PRD v1.0)

## Client and secret handling
- [x] Web and Android use only publishable Supabase keys in client bundles.
- [x] Mobile Supabase auth storage is backed by Expo SecureStore.
- [ ] Confirm no server-only secret appears in client bundles, source maps, logs, or build artifacts.
- [ ] Configure all production secrets in encrypted hosting secret stores.
- [ ] Encrypt OAuth tokens at rest with envelope encryption and managed key rotation.

## PostgreSQL and RLS
- [ ] Enable RLS on every tenant-owned table in exposed schemas.
- [ ] Use active workspace membership plus role/permission checks in every tenant policy.
- [ ] Never trust workspace IDs, member lists, roles, or entitlements supplied by clients.
- [ ] UPDATE policies must include both USING and WITH CHECK predicates.
- [ ] Views exposed to clients must use security_invoker where supported, or be kept in a protected schema with explicit grants.
- [ ] Never use user-editable auth user_metadata for authorization decisions.
- [ ] Review grants separately from RLS; authenticated access alone is not tenant authorization.
- [ ] Add pgTAP tests for cross-workspace access, role escalation, membership removal, invitation replay, and privilege boundaries.

## Trusted operations
- [ ] Payment state and plan entitlements are server-owned and auditable.
- [ ] AI usage, provider cost, PAYG balances, and spending limits are server-owned and transactional.
- [ ] Social OAuth tokens never leave trusted server runtimes.
- [ ] Publishing outcomes and queue state are server-owned; jobs use idempotency keys and bounded retries.
- [ ] Verify Midtrans and provider webhook signatures before processing; reject replays.
- [ ] Validate inputs, rate-limit endpoints, and redact personal data/secrets from logs.
- [ ] Review SECURITY DEFINER functions carefully; keep privileged functions in protected schemas and revoke default public execution.

## Release verification
- [ ] Run Supabase security advisors and resolve high-severity findings.
- [ ] Run dependency and secret scans.
- [ ] Run API abuse, auth, RLS, token exposure, and cross-tenant security tests.
- [ ] Verify data export, account deletion, and integration revocation workflows.

No production database or RLS migration has been applied yet. Unchecked items remain open until evidence is recorded.
