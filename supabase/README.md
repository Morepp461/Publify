# Supabase project setup

This directory is reserved for Supabase CLI configuration, migrations, seed fixtures, and pgTAP tests.

The dedicated Publify project has not yet been created. Do not link this repository to Caleris or any unrelated Supabase project.

After the owner provisions Publify:
1. Inspect the installed Supabase CLI version and help output.
2. Initialize/link this directory to the dedicated Publify project.
3. Create migrations with the current CLI migration-new command; do not invent migration filenames.
4. Build the schema from PRD section 19, adding constraints, indexes, foreign keys, grants, and explicit RLS policies.
5. Add pgTAP tests for every tenant boundary and role-sensitive operation.
6. Run migrations against an isolated local/test database, tests, and advisors before applying them to the dedicated project.

New tables in the public schema may not be exposed automatically by current Supabase Data API defaults. Explicitly configure exposure/grants and keep RLS enabled on every exposed tenant table. Never expose secret keys to web or mobile clients.
