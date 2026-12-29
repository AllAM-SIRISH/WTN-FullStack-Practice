Write-Host "=== Starting Iris Learn LMS (Docker Compose) ===" -ForegroundColor Cyan
$docker = "docker"
if (!(Get-Command docker -ErrorAction SilentlyContinue)) {
    $alt = "$env:LOCALAPPDATA\Programs\DockerDesktop\resources\bin\docker.exe"
    $alt2 = "C:\Program Files\Docker\Docker\resources\bin\docker.exe"
    if (Test-Path $alt) {
        $binDir = Split-Path -Parent $alt
        $env:PATH = "$binDir;$env:PATH"
        $docker = $alt
    } elseif (Test-Path $alt2) {
        $binDir = Split-Path -Parent $alt2
        $env:PATH = "$binDir;$env:PATH"
        $docker = $alt2
    } else {
        Write-Host "[ERROR] Docker Desktop is not installed or not on PATH." -ForegroundColor Red
        exit 1
    }
}
$root = Split-Path -Parent $PSScriptRoot
$envFile = Join-Path $root ".env"
$compose = Join-Path $root "infrastructure\docker-compose.yml"
& $docker compose --env-file $envFile -f $compose up -d --build
if ($LASTEXITCODE -ne 0) {
    Write-Host "[ERROR] Docker Compose failed." -ForegroundColor Red
    exit 1
}
Write-Host "`nAll Docker containers starting! Run .\scripts\health-check.ps1 in ~45 seconds." -ForegroundColor Green
Write-Host "Frontend:     http://localhost:5173"
Write-Host "API Gateway:  http://localhost:8080"
Write-Host "Eureka UI:    http://localhost:8761"
Write-Host "MySQL 8:      localhost:3307 (container mysql:3306)"
Write-Host "Kafka KRaft:  localhost:9092 (container kafka:29092)"
