Write-Host "=== Stopping Iris Learn LMS (Docker Compose) ===" -ForegroundColor Cyan
$docker = "docker"
if (!(Get-Command docker -ErrorAction SilentlyContinue)) {
    $alt = "$env:LOCALAPPDATA\Programs\DockerDesktop\resources\bin\docker.exe"
    $alt2 = "C:\Program Files\Docker\Docker\resources\bin\docker.exe"
    if (Test-Path $alt) { $docker = $alt }
    elseif (Test-Path $alt2) { $docker = $alt2 }
    else {
        Write-Host "Docker not found." -ForegroundColor Yellow
        exit 0
    }
}
$root = Split-Path -Parent $PSScriptRoot
& $docker compose --env-file (Join-Path $root ".env") -f (Join-Path $root "infrastructure\docker-compose.yml") down
