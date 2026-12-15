# Learn Docker by testing this backend

This stack runs the Spring Boot API and a separate PostgreSQL 16 database on your
computer. It does not connect to your laptop's existing PostgreSQL or the Ubuntu
production server. Docker Desktop must be running with Linux containers.

## What the pieces mean

| Term | In this project |
| --- | --- |
| Image | A packaged application and its runtime. Dockerfile builds the backend image; PostgreSQL uses an official image. |
| Container | A running instance of an image. This stack starts `backend` and `db`. |
| Compose | Starts both containers and their network from `compose.yaml`. |
| Volume | Stores test database data outside the container, surviving ordinary stop/removal. |
| Port mapping | `127.0.0.1:8085:8080` connects your computer's port 8085 to backend container port 8080. |
| Environment file | `.env` supplies local passwords and the JWT key without baking them into the image. |

```text
Your browser / curl -> localhost:8085 -> backend:8080 -> db:5432
                                                      |
                                             postgres_data volume
```

Inside a container, localhost means that container. Therefore the backend uses
`jdbc:postgresql://db:5432/root`. Your browser uses `http://localhost:8085`.
PostgreSQL is not published on a host port.

## 1. Open PowerShell in the backend folder

```powershell
cd 'D:\1.BGroceries\Store Location Mapping & Refill System\Mapping-Backend'
docker version
docker compose version
```

`docker version` should show both Client and Server. If Server is unavailable,
open Docker Desktop and wait until its engine is running.

## 2. Set local credentials

The prepared ignored `.env` file contains your requested database credentials,
a generated JWT key and a separate generated admin login password. Open it locally:

```powershell
notepad .env
```

Database name/user are `root`; DB_PASSWORD is the database password. To log in to
the application use username `admin` with **BOOTSTRAP_ADMIN_PASSWORD**, not the
database password. The application asks you to change it after first login.

For a fresh clone, `.env` is intentionally absent. Create it only if it does not
already exist:

```powershell
Copy-Item docker.env.example .env
notepad .env
```

Replace all placeholders. JWT_SECRET must be at least 32 random characters;
BOOTSTRAP_ADMIN_PASSWORD must be at least 16 characters. Generate a signing key
in PowerShell, then paste it into `.env`:

```powershell
$keyBytes = New-Object byte[] 48
$generator = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$generator.GetBytes($keyBytes)
$generator.Dispose()
[Convert]::ToBase64String($keyBytes)
```

Do not commit the real `.env`. It is excluded from Git and the Docker build.

## 3. Build and start

```powershell
docker compose config --quiet
docker compose up --build -d --wait --wait-timeout 240
docker compose ps
```

The first build downloads images and Maven dependencies, so it takes longer.
The Dockerfile compiles and runs the backend tests using Java 17. You do not need
Java or Maven installed on your computer for this build.

Compose starts PostgreSQL, waits for its health check, then starts the backend.
Spring runs the database migrations and creates the initial administrator in the
empty test database. `--wait` waits for the containers to become healthy.

## 4. Check the backend

```powershell
curl.exe --fail-with-body http://localhost:8085/health
curl.exe -i http://localhost:8085/api/products
```

Expected: health returns `{"status":"UP"}`. The products request returns HTTP 401
until you log in; this confirms authentication is enabled. Opening `/` is not an
API health test and can return an error because the backend does not serve the UI.

Test login without printing the token or placing a password directly in the command:

```powershell
$credential = Get-Credential -UserName admin -Message 'Use BOOTSTRAP_ADMIN_PASSWORD from .env'
$loginBody = @{ username = $credential.UserName; password = $credential.GetNetworkCredential().Password } | ConvertTo-Json
$login = Invoke-RestMethod -Method Post -Uri 'http://localhost:8085/api/auth/login' -ContentType 'application/json' -Body $loginBody
$login.success
```

Expected: `True`. Change the bootstrap password through the frontend before normal
operations. Once changed, use the new password; restarting will not reset it.

## Telegram on Ubuntu Docker

The Docker image excludes the laptop's `.env.telegram.properties`; updating that
file on Windows does not update Ubuntu. Supply Telegram settings through container
environment variables. Add these settings to the
existing `.env` beside `compose.yaml`, using the current token and unchanged group ID:

```dotenv
TELEGRAM_ENABLED=true
TELEGRAM_BOT_TOKEN=YOUR_CURRENT_BOT_TOKEN
TELEGRAM_CHAT_ID=YOUR_EXISTING_GROUP_CHAT_ID
TELEGRAM_ACTIVITY_ENABLED=true
TELEGRAM_TIMEZONE=Asia/Bangkok
```

Keep the existing database, JWT and bootstrap settings. Use the updated `compose.yaml`,
which passes all five Telegram variables into the backend. For a custom Compose file,
copy the five `TELEGRAM_...` environment entries from the supplied file into its backend service.

From the backend directory on Ubuntu:

```bash
docker compose config --quiet
docker compose up -d --no-deps --force-recreate backend
bash scripts/test-telegram-docker.sh backend
```

Use your deployment's same `-f`, `--env-file` and project options for both commands;
the test script accepts Compose global options after the service name. For example:
`bash scripts/test-telegram-docker.sh backend -f compose.yaml --env-file .env`.
Recreating the backend reloads environment values; `docker compose restart` does not.
The test checks the running container's configuration, authenticates the bot, checks
chat access and sends one clearly labeled message over the container's own network.
It does not change application records. Then log in to the app and confirm its Login
alert appears; the backend startup log should say Telegram activity notifications are enabled.

See [Docker environment configuration](https://docs.docker.com/compose/how-tos/environment-variables/set-environment-variables/)
and [restart behavior](https://docs.docker.com/reference/cli/docker/compose/restart/).

## 5. Optional: connect the local frontend

In a second PowerShell window, run Vite against the Docker backend:

```powershell
cd 'D:\1.BGroceries\Store Location Mapping & Refill System\Mapping-Frontend'
$env:BACKEND_URL = 'http://localhost:8085'
npm run dev
```

Open [http://localhost:5175](http://localhost:5175), log in as admin, and test your
workflows. Keep VITE_API_BASE=/api. Stop an already-running Vite process first if
5175 is occupied. The deployed Cloudflare frontend cannot reach your computer's
localhost; use this local frontend to test the local Docker stack.

## 6. Everyday commands

Run these from Mapping-Backend:

| Command | What it does |
| --- | --- |
| `docker compose ps` | Show container state and health |
| `docker compose logs -f backend` | Follow API logs; Ctrl+C stops following logs only |
| `docker compose logs --tail 100 db` | Inspect recent PostgreSQL logs |
| `docker compose stop` | Stop both containers, retaining containers and data |
| `docker compose start --wait` | Start the stopped containers |
| `docker compose down` | Remove this stack's containers/network, retaining database volume |
| `docker compose up -d --wait` | Recreate/start the stack with its saved data |
| `docker compose up --build -d --wait` | Rebuild application code and restart |
| `docker compose exec db psql -U root -d root` | Open the test database console; type `\q` to exit |

The named volume is `bgroceries-backend-test_postgres_data`. The password and
bootstrap user are initialized only on an empty database. Editing `.env` does not
change passwords already stored in PostgreSQL or reset an existing app account.
Use `up -d` to apply changed environment settings; `restart` alone does not reload them.

## 7. Optional database backup

Create the dump inside the database container and copy it out. This avoids binary
output redirection problems in Windows PowerShell:

```powershell
docker compose exec -T db pg_dump -U root -d root -Fc -f /tmp/backend-test.dump
docker compose cp db:/tmp/backend-test.dump ./backend-test.dump
```

The dump is ignored by Git. Ordinary `down` keeps your test data. Avoid adding the
`--volumes` option unless you intentionally want to erase this test database.

## Troubleshooting

| Problem | Check |
| --- | --- |
| Docker cannot connect to the engine | Start Docker Desktop and use Linux containers |
| Port 8085 already allocated | Stop the conflicting app or change the host side of `8085:8080` and frontend BACKEND_URL |
| Backend unhealthy | `docker compose logs --tail 150 backend` |
| Database unhealthy | `docker compose logs --tail 100 db` |
| Password authentication failed after editing .env | Existing DB volumes keep the old password; restore the matching setting or change the DB password explicitly |
| Login rejected | App password is BOOTSTRAP_ADMIN_PASSWORD on first startup, then your changed password |
| Missing variable / short key | Fill every placeholder in .env |
| Build fails downloading dependencies | Check Docker's network/proxy access and retry the build |

This file is a local testing guide. See [README.md](README.md) for Ubuntu production
deployment. The native Ubuntu profile binds to loopback; Compose overrides its
address to 0.0.0.0 inside the container and publishes only the host loopback port.

References: [Docker Compose quickstart](https://docs.docker.com/compose/gettingstarted/),
[startup order](https://docs.docker.com/compose/how-tos/startup-order/),
[PostgreSQL image](https://hub.docker.com/_/postgres).
