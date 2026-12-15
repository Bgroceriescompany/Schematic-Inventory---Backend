# B'Groceries Backend — Ubuntu DevOps Runbook

For local Docker testing and a beginner walkthrough, see [DOCKER.md](DOCKER.md).

Target: Ubuntu Server 26.04.1, Java 21 runtime (Java 17 bytecode), PostgreSQL,
Nginx and systemd. Frontend: Cloudflare Workers with static assets.

Browser -> Cloudflare frontend /api proxy -> HTTPS Nginx -> Spring Boot on
127.0.0.1:8083 -> PostgreSQL on 127.0.0.1:5432.

Deployment files are in `deploy/ubuntu/`. The database name is `root`.
The PostgreSQL username is assumed to be `root`, matching the current application
configuration. Confirm that role on your server. The Linux service runs as the
unprivileged `bgroceries` user; this is separate from the PostgreSQL role.

## 1. Prepare Ubuntu

Run as a sudo-capable administrator. Start with approximately 2 vCPU / 4 GB RAM
and space for PostgreSQL plus backups; tune after measuring. The service uses a
1 GB Java heap. This is a native JAR deployment; Docker is not required.

```bash
sudo apt update
sudo apt install -y openjdk-21-jdk-headless postgresql postgresql-client nginx certbot python3-certbot-nginx curl openssl
java -version
sudo systemctl enable --now postgresql nginx
sudo useradd --system --user-group --home-dir /var/lib/bgroceries --shell /usr/sbin/nologin bgroceries
sudo install -d -o root -g root -m 755 /opt/bgroceries/backend/releases
sudo install -d -o root -g root -m 700 /etc/bgroceries
sudo install -d -o bgroceries -g bgroceries -m 750 /var/lib/bgroceries
```

Create DNS A record `api.example.com` pointing at the server; replace this hostname
throughout the guide. Add AAAA only if IPv6 works. Use DNS-only while obtaining TLS.
Allow inbound SSH (your actual port), TCP 80 and 443 in host/provider firewalls.
Keep 8083 and 5432 private. Allow SSH before enabling UFW. Telegram needs outbound
HTTPS when enabled. Keep PostgreSQL listening only on loopback.

## 2. Prepare PostgreSQL database root

If this role/database already exist, inspect them and skip the creation statements.
Do not replace an existing database. For a fresh installation:

```bash
sudo -u postgres psql
```

Inside psql:

```sql
CREATE ROLE root LOGIN NOSUPERUSER NOCREATEDB NOCREATEROLE;
\password root
CREATE DATABASE root OWNER root;
\q
```

At the password prompt enter the password supplied separately by the project owner.
The local, Git-ignored `.env.ubuntu` handoff file contains it. Keep authentication
for TCP connections set to SCRAM and test interactively:

```bash
psql -h 127.0.0.1 -U root -d root -W -c 'SELECT 1;'
```

If migrating existing data, read section 7 before starting the application.

## 3. Build and transfer

Use JDK 17 or 21 in CI or on a workstation. Run from the backend repository:

```bash
chmod +x mvnw
./mvnw -B -ntp clean verify
sha256sum target/mapping-backend-1.0.0.jar
scp target/mapping-backend-1.0.0.jar ops@YOUR_SERVER:/tmp/mapping-backend.jar
scp -r deploy/ubuntu ops@YOUR_SERVER:/tmp/bgroceries-ubuntu
```

Windows build: `.\mvnw.cmd -B -ntp clean verify`. The server needs neither Node.js
nor Maven. Compare the received JAR checksum with your CI/workstation checksum.

On Ubuntu:

```bash
sha256sum /tmp/mapping-backend.jar
release_id=$(date -u +%Y%m%dT%H%M%SZ)
sudo install -m 644 /tmp/mapping-backend.jar "/opt/bgroceries/backend/releases/$release_id.jar"
sudo ln -sfn "/opt/bgroceries/backend/releases/$release_id.jar" /opt/bgroceries/backend/current.jar
sudo install -m 600 /tmp/bgroceries-ubuntu/backend.env.example /etc/bgroceries/backend.env
sudoedit /etc/bgroceries/backend.env
```

Fill all placeholders. Alternatively, securely transfer the local `.env.ubuntu`
handoff file and install it at `/etc/bgroceries/backend.env` with mode 600; it
already has the supplied database name/password, frontend origin, a generated JWT
signing key and a generated bootstrap admin password. Review these before use. Never commit or serve the real file. It uses systemd
EnvironmentFile syntax: literal KEY=value, no `export`, shell substitutions or
references to other variables. Quote values containing spaces.

| Variable | Value |
| --- | --- |
| SPRING_PROFILES_ACTIVE | `ubuntu` only |
| DB_URL | `jdbc:postgresql://127.0.0.1:5432/root` |
| DB_USERNAME | `root` (confirm on the server) |
| DB_PASSWORD | Password supplied separately; present in ignored `.env.ubuntu` |
| JWT_SECRET | Generate a signing key with `openssl rand -hex 48` |
| FRONTEND_ORIGINS | Exact frontend HTTPS origins separated by commas; no trailing slash or wildcard |
| BOOTSTRAP_ADMIN_USERNAME | `admin`, unless another name is preferred |
| BOOTSTRAP_ADMIN_PASSWORD | Separate strong password, at least 16 characters, for first startup |
| TELEGRAM_ENABLED | `false` unless configuring notifications |

Optional: DB_POOL_SIZE (default 10), TELEGRAM_BOT_TOKEN, TELEGRAM_CHAT_ID and
TELEGRAM_TIMEZONE (default Asia/Bangkok). If changing PORT, also change Nginx's
upstream; default 8083. The Ubuntu profile does not import laptop secret files.

## 4. Install/start the service

```bash
sudo install -m 644 /tmp/bgroceries-ubuntu/bgroceries-backend.service /etc/systemd/system/bgroceries-backend.service
sudo systemd-analyze verify /etc/systemd/system/bgroceries-backend.service
sudo systemctl daemon-reload
sudo systemctl enable --now bgroceries-backend
sudo systemctl status bgroceries-backend --no-pager
sudo journalctl -u bgroceries-backend -n 100 --no-pager
curl --fail-with-body http://127.0.0.1:8083/health
```

Expected: `{"status":"UP"}`. Health checks the database too. Flyway runs versioned
migrations, then Hibernate applies existing entity schema updates (`ddl-auto=update`).
Back up before every update. Do not change this to `validate` until all entity/schema
differences have been migrated. Automatic Flyway baselining is disabled for Ubuntu.

Only one ADMIN account is created when users is empty. Production does not create
local demo accounts. Existing/restored users keep their passwords. On first login,
change the initial admin password, remove BOOTSTRAP_ADMIN_PASSWORD from the environment
file, then restart. It never resets existing accounts. The root-only environment
file is read by systemd and supplied to the unprivileged app process.

## 5. Nginx and HTTPS

```bash
sudo install -m 644 /tmp/bgroceries-ubuntu/nginx.conf /etc/nginx/sites-available/bgroceries-api
sudoedit /etc/nginx/sites-available/bgroceries-api
# Replace api.example.com with the real API hostname.
sudo ln -sfn /etc/nginx/sites-available/bgroceries-api /etc/nginx/sites-enabled/bgroceries-api
sudo nginx -t
sudo systemctl reload nginx
sudo certbot --nginx -d api.example.com --redirect
sudo certbot renew --dry-run
curl --fail-with-body https://api.example.com/health
```

The supplied site preserves /api paths, tokens, queries and upload bodies. Uploads
are limited to 20 MB per file and 25 MB per request. API responses have
Cache-Control: no-store. Do not add CDN caching rules for /api/* or /health.
Spring listens on loopback and ignores forwarded headers. If later proxying the
API hostname through Cloudflare DNS, use Full (strict) TLS.

## 6. Connect Cloudflare frontend

See [frontend Cloudflare guide](../Mapping-Frontend/CLOUDFLARE.md). For separate
repositories, hand both README files to DevOps. Deploy as Workers with static assets.
Set Worker **runtime** variable `BACKEND_URL=https://api.example.com`, without /api.
Keep build variables `VITE_API_BASE=/api` and `VITE_ALLOW_OFFLINE_LOGIN=false`.
Add exact Worker/custom-domain origins to FRONTEND_ORIGINS and restart the backend.

```bash
curl --fail-with-body https://api.example.com/health
curl -i https://schematic-inventory---frontend.tech-bgroceries.workers.dev/api/products
curl -i -X OPTIONS https://api.example.com/api/products \
  -H 'Origin: https://schematic-inventory---frontend.tech-bgroceries.workers.dev' \
  -H 'Access-Control-Request-Method: GET'
```

The unauthenticated products request should return JSON HTTP 401, proving the
proxy reaches the secured API. Preflight should allow the configured frontend.
Log in, change the bootstrap password, create/read a test product, refresh a nested
route and check uploads/scanning over HTTPS. The frontend /health only checks the
Worker; monitor the backend /health separately.

## 7. Backups, existing data and restore

Use PostgreSQL backups, not the Settings JSON export. Arrange scheduled, encrypted,
off-server backups and regular restore rehearsals with your operations platform.
External image URLs still need their original hosts. Run from an administrator shell:

```bash
sudo install -d -o postgres -g postgres -m 700 /var/backups/bgroceries
backup_id=$(date -u +%Y%m%dT%H%M%SZ)
sudo -u postgres pg_dump -Fc --no-owner --no-acl \
  -f "/var/backups/bgroceries/$backup_id.dump" root
sudo -u postgres pg_restore --list "/var/backups/bgroceries/$backup_id.dump"
```

To move laptop/old server data, dump using pg_dump compatible with the source server,
then restore into an **empty destination** before starting the API. Destination
PostgreSQL normally needs the same major version or newer. Include Flyway history
in full dumps. Copy the dump to a path postgres can read and rehearse with:

```bash
sudo -u postgres createdb -O root bgroceries_restore_check
sudo -u postgres pg_restore --exit-on-error --single-transaction \
  --no-owner --no-acl --role=root \
  -d bgroceries_restore_check /var/backups/bgroceries/CHOSEN_BACKUP.dump
```

Verify counts, accounts and Flyway history. For cutover, stop the app, change DB_URL
to the reviewed restored database, then start it. Keep the prior DB for recovery.
For a legacy schema without flyway_schema_history, compare schema against migrations
and agree a baseline before cutover. Do not blindly enable automatic baselining,
change applied SQL files, or delete migration history.

## 8. Updates and rollback

Build/test a new JAR, take a DB backup, transfer/install under a new release name
as in section 3. Record the old target before changing current.jar:

```bash
readlink -f /opt/bgroceries/backend/current.jar
# Install the new JAR and change current.jar using section 3.
sudo systemctl restart bgroceries-backend
curl --retry 12 --retry-delay 5 --retry-connrefused --fail-with-body http://127.0.0.1:8083/health
sudo journalctl -u bgroceries-backend -n 100 --no-pager
```

This single-instance restart has brief downtime. If rollback is needed, stop the
service, point current.jar to the recorded old JAR, and restart only if that code
supports the updated schema. Otherwise restore the backup into a separate DB,
change DB_URL and start. Restore loses writes after the backup; coordinate recovery.

## 9. Operations and troubleshooting

```bash
sudo journalctl -u bgroceries-backend -f
sudo tail -n 100 /var/log/nginx/error.log
sudo ss -ltnp
sudo systemctl restart bgroceries-backend
# If repeated failures reach the start limit, fix the cause first:
sudo systemctl reset-failed bgroceries-backend
sudo systemctl start bgroceries-backend
```

| Symptom | Check |
| --- | --- |
| Worker 503 about BACKEND_URL | Runtime binding missing/invalid; use HTTPS origin only |
| Worker/Nginx 502 | Service, DNS/TLS, firewall, loopback port |
| API health 503 | PostgreSQL, credentials, connection capacity |
| CORS rejection | Exact frontend origin, then restart API |
| HTTP 401 | Login/session expired; unauthenticated API access is rejected |
| HTTP 413 | Nginx 25 MB and Spring multipart limits |
| Migration failure | Startup logs, restored schema and Flyway history |
| Admin missing | Bootstrap only runs when users is empty |

Monitor disk, health, DB connections, restarts and certificate renewal. Keep Ubuntu,
JDK and dependencies patched through the normal maintenance/CI process.

## Local development and earlier hosting

Windows: `.\start.ps1` with Java 17+ and local PostgreSQL; default port 8083.
Never expose the default development profile publicly.
Earlier hosting: [Railway](RAILWAY.md), [Render/Neon](RENDER.md).
Other guides: [Telegram](TELEGRAM.md), [location tables](LOCATION-TABLES.md).

References: [Spring configuration](https://docs.spring.io/spring-boot/3.3/reference/features/external-config.html),
[Nginx proxy](https://nginx.org/en/docs/http/ngx_http_proxy_module.html),
[Ubuntu 26.04 notes](https://documentation.ubuntu.com/release-notes/26.04/).
