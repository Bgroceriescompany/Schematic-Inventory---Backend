# Credentials are read from the ignored .env.neon.properties file.
& "$PSScriptRoot/start.ps1" '-Dspring-boot.run.profiles=railway,neon' '-Dspring-boot.run.arguments=--server.port=8083' @args
exit $LASTEXITCODE
