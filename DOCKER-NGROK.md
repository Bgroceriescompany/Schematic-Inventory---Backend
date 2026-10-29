# Share the Docker app with Telegram notifications

The browser must call `/api` on the frontend's origin. A URL such as
`http://localhost:8083/api` points at the laptop itself when used from a laptop.
Development now uses Vite's proxy, while the Docker frontend proxies to the backend
container over the Compose network. Offline demo login is opt-in, so a broken API
connection no longer creates a successful-looking local session without notifications.

## Start

Keep Docker Desktop and your existing local PostgreSQL server running. From this backend directory:

```powershell
.\start-docker-ngrok.ps1
```

The script builds both images, runs their tests, and starts:

* Frontend: `http://localhost:5185`
* Backend: `http://localhost:8085`
* Database: the existing `store_mapping_db` on `host.docker.internal:5432`

Existing local database credentials are read without printing them. If using another database,
set `DOCKER_DATABASE_URL`, `DOCKER_DATABASE_USERNAME` and `DOCKER_DATABASE_PASSWORD` before
running the script. The database URL must be reachable from a container; its `localhost`
means the container, not the Windows host.

The existing ignored `.env.telegram.properties` file is mounted read-only at runtime at
`/app/.env.telegram.properties`. It is never copied into an image. The backend logs
`Telegram activity notifications enabled; destination configured` when it loads correctly.

Restart without rebuilding if the images are already current:

```powershell
.\start-docker-ngrok.ps1 -NoBuild
```

## Share and test

Start one ngrok tunnel to the Docker **frontend**:

```powershell
ngrok http 5185
```

Open its HTTPS URL on the laptop, refresh the page, and sign in with a real backend account.
Login, logout and successful changes use the same backend and Telegram chat from any device.
Do not run a second tunnel to the backend or put a bot token in frontend environment variables.
If reusing a page from the former Vite share, use Ctrl+Shift+R to load the updated frontend.

## Useful Docker commands

```powershell
docker ps
docker logs --tail 80 bgroceries-ngrok-backend-1
docker logs --tail 40 bgroceries-ngrok-frontend-1
docker stats --no-stream bgroceries-ngrok-backend-1 bgroceries-ngrok-frontend-1
docker inspect bgroceries-ngrok-backend-1 --format '{{range .Mounts}}{{.Destination}} writable={{.RW}}{{println}}{{end}}'
docker exec bgroceries-ngrok-backend-1 curl --fail --silent http://localhost:8080/health
```

Stop these app containers without changing the existing database:

```powershell
docker stop bgroceries-ngrok-frontend-1 bgroceries-ngrok-backend-1
```

The host computer must stay on, with Docker, PostgreSQL and ngrok running, while testing remotely.

The local frontend's ignored `.env.local` can use `VITE_API_BASE=/api` and
`BACKEND_URL=http://127.0.0.1:8085` to test against this same updated Docker backend
from Vite on port 5175. Remove that BACKEND_URL override when intentionally switching
back to a separately restarted Java backend on port 8083.

## Validation performed

Both Docker images built successfully. The frontend ran 116 passing tests and its production
build; the backend ran Maven verification including activity notification tests.
The existing public ngrok URL was forwarded to port 5185 and tested through the Docker
frontend/backend with login, a temporary audit post containing a generated proof image,
deletion and logout. The temporary post was removed. Telegram's API returned HTTP 200 from
inside the backend container, and the application's delivery logs showed no Telegram failures.
