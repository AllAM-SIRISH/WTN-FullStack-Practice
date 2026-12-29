Write-Host "=== Iris Learn Setup Check ===" -ForegroundColor Cyan
$tools = @("java","javac","mvn","node","npm","docker","git")
foreach ($t in $tools) {
    $found = Get-Command $t -ErrorAction SilentlyContinue
    if ($found) { Write-Host "[OK]   $t -> $($found.Source)" -ForegroundColor Green }
    else { Write-Host "[MISS] $t" -ForegroundColor Yellow }
}

if (!(Test-Path ".env") -and (Test-Path ".env.example")) {
    Copy-Item ".env.example" ".env"
    Write-Host "[INFO] Created .env from .env.example. Please update secrets before running." -ForegroundColor Cyan
}

Write-Host "`nInstalling frontend npm dependencies..." -ForegroundColor Cyan
Push-Location "frontend/iris-learn-ui"
npm install
Pop-Location
Write-Host "`nSetup complete!" -ForegroundColor Green
