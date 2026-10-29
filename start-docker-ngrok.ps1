param([switch]$NoBuild)

$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    if (-not (Test-Path -LiteralPath '.env.telegram.properties' -PathType Leaf)) {
        throw 'Missing .env.telegram.properties. Configure your Telegram bot before starting the shared backend.'
    }
    # Read existing local database settings without putting passwords in Compose or console output.
    if (-not $env:DOCKER_DATABASE_PASSWORD) {
        $databasePasswordLine = Get-Content -LiteralPath 'src/main/resources/application.properties' |
            Where-Object { $_ -match '^spring\.datasource\.password=' } | Select-Object -First 1
        $databasePassword = $databasePasswordLine -replace '^spring\.datasource\.password=', ''
        if (-not $databasePassword -or $databasePassword.StartsWith('${')) {
            throw 'Set DOCKER_DATABASE_PASSWORD to your local PostgreSQL password before starting.'
        }
        $env:DOCKER_DATABASE_PASSWORD = $databasePassword
    }
    $composeArgs = @('compose', '-f', 'compose.ngrok.yaml', 'up', '--detach')
    if (-not $NoBuild) { $composeArgs += '--build' }
    & docker @composeArgs
    if ($LASTEXITCODE -ne 0) { throw 'Docker Compose startup failed. Check Docker Desktop and the build output.' }
    Write-Output 'Docker frontend: http://localhost:5185'
    Write-Output 'To share the Docker app: ngrok http 5185'
    Write-Output 'Your database and Telegram credentials stay on this host.'
} finally {
    Pop-Location
}
