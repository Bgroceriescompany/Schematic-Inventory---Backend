# Deploy Backend on Railway

Use this GitHub repository for a **Backend** service alongside **Postgres** and **Frontend**
in the same Railway project/environment. The Dockerfile builds/tests with Java 17, runs
the railway profile and checks PostgreSQL at `/health`.

1. Commit/push this repo, including staged removals of generated target files.
2. Create a Railway project and add PostgreSQL named **Postgres**.
3. Add this GitHub repo as **Backend**. Leave Root Directory, Build Command and Start Command
   blank: Dockerfile and railway.json are already at this repository's root.
4. Copy `railway.env.example` into Variables > Raw Editor. Replace JWT_SECRET with a random
   key and BOOTSTRAP_ADMIN_PASSWORD with a separate strong password. Set FRONTEND_ORIGINS
   to the frontend HTTPS origin, without a trailing slash. You can update the placeholder
   after generating the frontend domain.
5. Deploy. Backend uses PORT=8080 so Frontend can set
   `BACKEND_URL=http://${{Backend.RAILWAY_PRIVATE_DOMAIN}}:8080`.
6. Sign in through Frontend as admin with your bootstrap password. Change it, then remove
   BOOTSTRAP_ADMIN_PASSWORD from Railway. Bootstrap only runs when users is empty; it never
   resets restored accounts. Demo accounts are not created in production.

Generate the signing key locally:

```powershell
node -e "console.log(require('node:crypto').randomBytes(48).toString('base64'))"
```

The example uses references to the Postgres service. Adjust its name if yours differs.
PGHOST/PGPORT/PGDATABASE form the JDBC address; PGUSER/PGPASSWORD supply credentials.
Railway's raw postgres:// DATABASE_URL is not a JDBC URL.

Backend can stay private. Optionally generate a public domain targeting port 8080 for
direct `/health` diagnostics. Application APIs require authentication. Browser role presets
do not provide complete server-side feature-level permission enforcement.

Fresh-database migration and full railway-profile startup are covered by an opt-in test.
The compatibility callback aligns early schema differences without changing checksums of
already-applied migrations. Keep all migrations in Git.

## Push

```powershell
git add -A
git commit -m "Prepare Railway production deployment"
git push origin HEAD
```

Railway redeploys future pushes to the connected branch. Real environment files, dumps,
logs and generated build output are ignored for new commits.

## Existing data and backup

Railway does not copy the laptop database. The Settings JSON export is not a full database
backup. Use PostgreSQL tools matching or newer than the source server and keep dumps private.

```powershell
# Set PGHOST, PGPORT, PGDATABASE, PGUSER and PGPASSWORD for the source.
pg_dump --format=custom --no-owner --no-acl --file=bgroceries-backup.dump
pg_restore --list bgroceries-backup.dump
# Set destination variables for a NEW EMPTY database. Use its public proxy from your laptop.
pg_restore --exit-on-error --single-transaction --no-owner --no-acl --dbname=$env:PGDATABASE bgroceries-backup.dump
```

Verify restored records/accounts before pointing Backend at that database. Externally hosted
image files still need their original host. Back up existing databases before upgrades.

If combining repositories later, use Root Directory `/Mapping-Backend` and Config File Path
`/Mapping-Backend/railway.json`. Do not use that subdirectory for the current standalone repo.

References: [Dockerfiles](https://docs.railway.com/builds/dockerfiles),
[PostgreSQL](https://docs.railway.com/databases/postgresql),
[health checks](https://docs.railway.com/deployments/healthchecks).
