# Account session timeouts

In **Users**, create or edit an account and select **Session timeout**: 1, 5 or 10 minutes. Existing and new accounts default to 5 minutes. The selected setting is also shown in the account list and in **Settings > Security**.

This is an inactivity timeout. Keyboard, pointer, touch and scroll activity keep the session active. Background API polling, refreshes, focus changes and browser restarts do not restart the idle deadline. Tabs sharing a login share the last-activity timestamp. On expiry the application clears the login and displays a sign-in message.

The backend stores the account setting in `users.session_timeout_minutes`. Flyway migration V12 also creates `auth_sessions`, keyed by each JWT's unique ID. Every authenticated request checks the session against the account's current timeout. Only `POST /api/auth/activity` extends the deadline, and an expired session cannot be revived. `POST /api/auth/logout` revokes the current session. The existing JWT absolute expiration remains an upper limit even when the user stays active.

Deploy/restart both the backend and frontend to activate the change. Flyway applies V12 during backend startup. Tokens created before V12 have no registered session and require a fresh login. Authentication is now required by default; retain `app.security.require-auth=true` in deployed environments. An explicit `false` remains a development-only bypass for unauthenticated endpoints.

Verification includes frontend fake-clock tests for all three durations, idle renewal, sleeping tabs, refresh persistence, shared-tab activity, synthetic events and cleanup. Backend tests cover allowed values, session validation, expiry, authentication filtering and revocation. The opt-in `FreshDatabaseMigrationTest` exercises all migrations and real HTTP login/account updates/heartbeats/expiry/logout against its own disposable PostgreSQL schema; it requires the existing `RAILWAY_TEST_DB_*` test configuration and never targets the store database.
