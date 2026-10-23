# Start with the configured JDK, even when PATH still points at Java 8.
$ErrorActionPreference = 'Stop'
$javaExecutable = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME 'bin/java.exe' } else { (Get-Command java).Source }
$versionOutput = & $javaExecutable -version 2>&1 | Out-String
if ($versionOutput -notmatch 'version "(\d+)' -or [int]$Matches[1] -lt 17) {
    throw 'Java 17 or newer is required. Set JAVA_HOME to your JDK installation.'
}
$env:JAVA_HOME = Split-Path (Split-Path $javaExecutable)
# Avoid the Windows selector wakeup-pipe failure on this machine's JDK.
if (-not $env:APP_SERVER_NIO2) { $env:APP_SERVER_NIO2 = 'true' }
Push-Location $PSScriptRoot
try {
    # Use the Windows profile explicitly: some JVM environments report C:\ as user.home.
    & .\mvnw.cmd "-Dmaven.repo.local=$env:USERPROFILE\.m2\repository" spring-boot:run @args
    $backendExitCode = $LASTEXITCODE
} finally {
    Pop-Location
}
exit $backendExitCode
