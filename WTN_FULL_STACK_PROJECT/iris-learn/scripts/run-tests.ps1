Write-Host "=== Running Iris Learn Tests ===" -ForegroundColor Cyan
Write-Host "`n[1/2] Frontend Tests (Vitest + React Testing Library)" -ForegroundColor Cyan
Push-Location "frontend/iris-learn-ui"
npm test
$feCode = $LASTEXITCODE
Pop-Location

Write-Host "`n[2/2] Backend Tests (Maven JUnit 5 + Mockito)" -ForegroundColor Cyan
if (Get-Command mvn -ErrorAction SilentlyContinue) {
    Push-Location "backend"
    mvn -B test
    $beCode = $LASTEXITCODE
    Pop-Location
} else {
    Write-Host "[WARN] Maven (mvn) not found on PATH; skipping backend test run." -ForegroundColor Yellow
    $beCode = 0
}

if ($feCode -ne 0 -or $beCode -ne 0) { exit 1 }
Write-Host "`nAll executed tests passed!" -ForegroundColor Green
