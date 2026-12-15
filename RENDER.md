# Render Docker backend with Neon

The supplied Render log fails because JWT_SECRET is missing. Tomcat cannot start until
that value is supplied. The later port-scan message is a consequence of the crash.

## Fix the existing Render service

1. Commit/push the backend source changes. Keep Runtime **Docker**, Dockerfile Path
   `./Dockerfile`, Docker Build Context `.` and Docker Command blank.
   Leave Root Directory blank for the existing standalone backend repository.
2. In Render > Environment, import the local **`.env.render`** file. It is ignored by Git
   and contains the Neon password, a generated JWT secret and the initial administrator
   credentials. Do not commit or share that file. For a new checkout, use `render.env.example`
   and supply the real values privately.
3. Replace FRONTEND_ORIGINS with the exact Cloudflare frontend HTTPS origin after the
   frontend deploys. No trailing slash. A placeholder is sufficient for startup/health
   testing, but browser login needs the actual frontend origin.
4. Save/rebuild/deploy. Set Render's Health Check Path to `/health`.
   Render supplies PORT; the app listens on `0.0.0.0:${PORT}` automatically.
5. Open `https://YOUR-BACKEND.onrender.com/health` and expect `{"status":"UP"}`.
6. In Cloudflare's Worker runtime variables, set BACKEND_URL to the Render HTTPS origin
   without `/api`, then deploy the Worker again. Do not use Railway's private domain here.
7. Log in as admin using the BOOTSTRAP_ADMIN_PASSWORD stored in your private file and change
   the password. The Neon database has already been initialized. Bootstrap never resets
   existing users; changing this variable will not change an existing admin password.

SPRING_PROFILES_ACTIVE=render loads the shared production settings and then Neon overrides.
The application uses Neon's pooled endpoint, while Flyway migrations use its direct endpoint.
TLS and channel binding are required. NEON_HOST, NEON_DIRECT_HOST, NEON_DATABASE and
NEON_USERNAME already default to the database supplied for this project.
Keep JWT_SECRET stable across deployments; changing it invalidates existing login tokens.

## New service through a Blueprint

Use Render > New > Blueprint and select this GitHub repo. The committed `render.yaml`
selects Docker, configures `/health`, and generates JWT_SECRET automatically. Supply the
prompted Neon password, frontend origin and bootstrap password. A Blueprint does not
automatically repair environment variables on an unrelated existing Web Service.

## Telegram notifications on Render

If Telegram settings are stored as Render Secret Files, set the environment variable
`SPRING_CONFIG_IMPORT=optional:configtree:/etc/secrets/` and redeploy. Spring Boot then
reads each filename as a configuration key and its contents as the value. A secret
file named `TELEGRAM_ENABLED` must contain only `true`, not `TELEGRAM_ENABLED=true`.
The other files are `TELEGRAM_BOT_TOKEN`, `TELEGRAM_CHAT_ID`,
`TELEGRAM_ACTIVITY_ENABLED` (`true`), and `TELEGRAM_TIMEZONE` (`Asia/Bangkok`).
Alternatively, configure these five keys directly under Environment Variables.
Do not commit tokens or copy them into frontend settings. Confirm startup logs say
`Telegram activity notifications enabled`, then verify a login/logout alert.

## Local Neon startup

Run `./start-neon.ps1`. Credentials are read from the ignored `.env.neon.properties` file.
That file also contains the generated initial admin password. Deploying does not copy the
laptop database: this setup connects directly to Neon. Keep local database dumps private.

References: [Render Docker](https://render.com/docs/docker),
[environment variables](https://render.com/docs/configure-environment-variables),
[health checks](https://render.com/docs/health-checks),
[Blueprints](https://render.com/docs/infrastructure-as-code).
