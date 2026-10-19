# Railway backend deployment

The Docker image builds and tests the Java 17 application, then runs as a non-root user. No deployment has been performed.

1. Push this project to your Git repository. Create a Railway service from it and set **Root Directory** to `/Mapping-Backend`. Use `/Mapping-Backend/railway.json` as the config file path if Railway does not discover it automatically. The Docker build context must be this backend directory.
2. Add a PostgreSQL service. In the backend Variables tab, reference its variables (replace `Postgres` if your database service has another name):

   ```text
   PGHOST=${{Postgres.PGHOST}}
   PGPORT=${{Postgres.PGPORT}}
   PGDATABASE=${{Postgres.PGDATABASE}}
   PGUSER=${{Postgres.PGUSER}}
   PGPASSWORD=${{Postgres.PGPASSWORD}}
   SPRING_PROFILES_ACTIVE=railway
   FRONTEND_ORIGINS=https://your-frontend.example
   JWT_SECRET=<a unique random secret of at least 32 characters>
   BOOTSTRAP_ADMIN_USERNAME=admin
   BOOTSTRAP_ADMIN_PASSWORD=<a unique password of at least 16 characters>
   ```

3. Deploy and generate a public domain. Railway supplies `PORT`; `/health` checks the database and returns HTTP 200 only when reachable. No custom start command is required.
4. Sign in with the bootstrap account and change its password. Bootstrap runs only when the users table is empty. Remove `BOOTSTRAP_ADMIN_PASSWORD` after that first successful deployment. The Railway profile does not create demo users or demo master data. Existing restored accounts are not modified.
5. Build the frontend with `VITE_API_BASE=https://your-backend.up.railway.app/api`. Set `FRONTEND_ORIGINS` to the exact HTTPS frontend origin, with no trailing slash. Multiple origins may be comma-separated. Rebuild the frontend after changing its variable.

The Railway profile requires authentication for application endpoints and restricts the user directory to IT, Admin and Store Manager. Editable browser role presets control the UI; this is not complete server-side enforcement of every feature-level permission. Existing controllers still need a dedicated permission audit before relying on these presets to isolate untrusted users.

The existing Flyway migrations and Hibernate `update` behavior remain in use. Back up an existing database before upgrading. A fresh deployment starts with an empty catalog; it does not copy your laptop database automatically.

## Full PostgreSQL backup and restore

The Settings JSON backup contains browser-held records, not the entire PostgreSQL database. For all server tables, balances, users and history, use PostgreSQL tools (same or newer version than your server):

```powershell
# Set PGHOST, PGPORT, PGDATABASE, PGUSER and PGPASSWORD in this shell.
# Use Railway's public connection values when running from your laptop.
pg_dump --format=custom --no-owner --no-acl --file=bgroceries-backup.dump
pg_restore --list bgroceries-backup.dump
# Restore into a NEW EMPTY database first, then verify it before switching the app.
pg_restore --exit-on-error --single-transaction --no-owner --no-acl --dbname=$env:PGDATABASE bgroceries-backup.dump
```

Keep dumps private: they contain account and business data. Restore into a separate database, review counts and logins, then change the service references to it. These commands do not use `--clean` or delete a running database. Image URLs in records remain URLs; externally hosted image files need their own backup.

## Local container check

```powershell
docker build -t bgroceries-backend .
# Supply the same variables in a private, uncommitted railway.env file.
docker run --rm --env-file railway.env -e PORT=8080 -p 8080:8080 bgroceries-backend
```

Official references: [Railway Docker builds](https://docs.railway.com/builds/dockerfiles), [PostgreSQL variables](https://docs.railway.com/databases/postgresql), [health checks](https://docs.railway.com/deployments/healthchecks).
