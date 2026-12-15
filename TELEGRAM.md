# Telegram activity notifications

For Docker and remote laptop testing through ngrok, see [DOCKER-NGROK.md](DOCKER-NGROK.md).

Successful user actions produce business notifications. HTTP request logging has been removed.
Browsing, health checks, failed actions, idle-session heartbeats and import previews stay quiet.
Login/logout, creates, edits, deletes, stock receiving, refill, transfers, imports, posting,
approval and other successful mutation endpoints are observed centrally by `TelegramActivityAdvice`.
An action saved only in browser local storage cannot notify the backend.
Manual publishing from the audit feed now saves the post to the backend before showing
success. These new posts retain their backend ID, so deleting them from the feed also
calls the backend and produces a delete notification. Older browser-only records remain local.

All notifications use the configured destination chat, regardless of which computer opens
the app. A laptop connected to the same updated backend needs no Telegram credentials in
the browser. If running a separate backend on the laptop, configure its own environment
variables or copy the private `.env.telegram.properties` file there securely.

Example:

```text
👤 Name = Store Operator (operator)
🚚 Action = Transfer products
📍 Location = Warehouse (WH-01) → Stock room (SR-02)
🕒 Date & Time = 12:00 pm 12/05/2026
📦 Item = Milk
🔢 Quantity = 5
```

Names come from the authenticated server principal; login uses the server's authenticated user
response. Client-supplied author/operator fields are never used as the actor. If authentication
is disabled, actions without a principal say `Unknown user`. Time defaults to Asia/Bangkok.
Locations and item details are included only when available. Deletes include the record ID
when the deleted entity is not returned. Batch transfers send one summary with the first item,
its route/quantity and the total item count.

Location-code edits compare saved connections before and after the update. Link changes show
`Connect locations`, `Disconnect locations`, or `Update location connections`, with the actual
source and target codes joined by `↔`. Stock rooms can show both warehouse and main-store
connections, including multiple targets. An ordinary edit that leaves links unchanged keeps
its normal update action. Product-group messages show `Group` and `Description` and never
interpret a group code as a location.

Product creation/edit messages attach the saved product picture and show status plus areas
with a positive balance in the stock ledger. A new catalog entry without received stock says
`Storage area = No stock received yet`. Category and brand messages include their descriptions.
Transfer routes use saved location areas, including custom warehouse codes and Main store
destinations; area names are not guessed solely from code prefixes.

User messages identify the affected account by name and username. Creates include role and
session timeout. Edits show changed name, role, active state and timeout values; reset messages
identify the target account. Passwords and password hashes are never selected for delivery.

Role definitions remain browser-managed. After a successful local role create/edit/delete,
the role dialog reports the event to `/api/activity/roles` with the changed module/feature
permissions. The endpoint requires ADMIN, IT_DEV or STORE_MANAGER and uses the authenticated
actor. A failed report shows a visible warning in the role dialog rather than failing silently.

Deduction lists products using current stock at the chosen location, including multiple
products and batches. `/api/stock/deduct` records an ISSUE movement and deducts a quantity
under stock locks. It does not overwrite a batch balance or a catalog total. Rejected
deductions do not create successful local history entries.

The refill and transfer screens submit their optional uploaded proof as `photoProofUrl`.
An uploaded JPEG/PNG/WebP data URL is sent as a multipart photo with the activity as its caption;
public HTTPS image URLs are fetched by Telegram. No picture means a text message only.
Catalog thumbnails are not substituted for proof. Invalid, inaccessible or oversized pictures
fall back to text; no missing-picture line is shown. Embedded pictures are limited to 2 MB
decoded (the UI compresses proofs); captions are bounded to 1,000 characters and text-only
activity messages to 4,000 characters. Catalog pictures are attached to product creation/edit
messages, separately from refill/transfer proof pictures.
Transfer/receive proof fields are used for delivery only; this change does not add persistent
proof storage to stock movements. Existing refill proof storage remains available.

## Configuration

Local settings are saved in `.env.telegram.properties`, imported from the backend working
directory and ignored by Git:

```properties
telegram.enabled=true
telegram.bot-token=YOUR_BOT_TOKEN
telegram.chat-id=YOUR_CHAT_ID
```

Both `.gitignore` and `.dockerignore` exclude this file, local/secrets properties
and the backend's `secrets/` directory. Keep real credentials there or in hosting
environment variables. Shared `application.properties` should contain only environment
placeholders. Ignore rules do not remove secrets that were already committed.

For deployment, configure environment variables in the hosting dashboard:

```properties
TELEGRAM_ENABLED=true
TELEGRAM_BOT_TOKEN=YOUR_BOT_TOKEN
TELEGRAM_CHAT_ID=YOUR_CHAT_ID
TELEGRAM_ACTIVITY_ENABLED=true
TELEGRAM_TIMEZONE=Asia/Bangkok
```

Restart/redeploy the backend and rebuild/reload the frontend after updating the code.
`TELEGRAM_REQUESTS_ENABLED` and `TELEGRAM_AUDIT_ENABLED` are obsolete; use
`TELEGRAM_ACTIVITY_ENABLED` for all business activity notifications.

Delivery runs in the background, paced at roughly one message per second. It is best effort:
the queue holds 100 pending notifications; overflow, failures and shutdown can lose messages.
No persistent outbox or retries are provided. Errors are logged without tokens or response
content. Passwords, JWTs, authorization headers, notes and comments are excluded.

## Verification

`mvn test` covers activity classification, names, routes, quiet reads/heartbeats, failed actions,
optional proofs, fallback delivery and notification failures. `npm test` and `npm run build`
validate the frontend.

The opt-in `TelegramLiveDeliveryTest` sends two clearly marked test notifications (text and a
generated proof picture) through the actual Java sender. It never changes application records:

```powershell
$env:TELEGRAM_LIVE_TEST='true'
.\mvnw.cmd "-Dmaven.repo.local=$env:USERPROFILE\.m2\repository" "-Dtest=TelegramLiveDeliveryTest" test
Remove-Item Env:TELEGRAM_LIVE_TEST
```

Telegram API: https://core.telegram.org/bots/api#sendmessage and
https://core.telegram.org/bots/api#sendphoto .

For the full alert matrix, opt in separately:

```powershell
$env:TELEGRAM_ALL_ALERTS_LIVE_TEST='true'
$env:TELEGRAM_LIVE_TEST='true'
.\mvnw.cmd "-Dmaven.repo.local=$env:USERPROFILE\.m2\repository" "-Dtest=TelegramNotificationServiceTest,TelegramActivityAdviceTest,TelegramLiveDeliveryTest,TelegramAllAlertsLiveTest" test
Remove-Item Env:TELEGRAM_ALL_ALERTS_LIVE_TEST
Remove-Item Env:TELEGRAM_LIVE_TEST
```

This sends many clearly labeled test messages and takes several minutes because group
traffic is paced. It discovers mutation handlers, simulates successful responses through
the real notification advice, checks that reads and failed responses stay quiet, and sends
each distinct action label through the actual Telegram sender. It also checks bulk deletion
text/document delivery and a long batch message split across two messages. The existing
live delivery test covers text and uploaded photos. No database mutation handler is invoked:
this verifies notification preparation and delivery, not deployed business transactions.
The handler and delivery report is saved as `telegram-all-alerts-verification.tsv`.
