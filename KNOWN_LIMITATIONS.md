# Known Limitations and External Dependencies

1. A dedicated Publify Supabase project has not been provisioned. Authentication and data operations are not connected to a live backend.
2. Web and mobile applications are initial scaffolds, not completed products.
3. No production schema or RLS policy has been applied. Do not create customer data until migrations and isolation tests are ready.
4. Cloudflare Workers, Queues, Cron, and secrets have not been provisioned or deployed.
5. Social publishing, inbox ingestion, analytics, and listening require provider-by-provider official API access, scopes, app review, eligibility, and rate-limit verification.
6. Google Drive and Canva integrations require authorized OAuth and approved workflows.
7. Midtrans settlement requires trusted server-side order creation, signature verification, reconciliation, and idempotent payment processing.
8. AI and PAYG require real provider usage/cost records, explicit consent, selected provider/model, hard spending limits, and immutable audit records.
9. Sentry, PostHog, FCM, and email delivery have not been configured.
10. Legacy Kotlin/Firebase code remains in the repository for reference during migration. It is not the production architecture.
