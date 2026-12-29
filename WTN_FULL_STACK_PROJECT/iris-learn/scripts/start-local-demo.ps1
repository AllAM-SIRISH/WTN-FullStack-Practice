# Starts all 10 Iris Learn microservices locally using JDK 21 and independent
# H2 (MySQL-mode) databases per service so the full LMS runs without Docker/Kafka.
$ErrorActionPreference = "Continue"
$root = Split-Path -Parent $PSScriptRoot
$java = "C:\Program Files\Java\jdk-21\bin\java.exe"
if (!(Test-Path $java)) { $java = "java" }

$logDir = Join-Path $root "storage\logs"
$dbDir = Join-Path $root "storage\db"
New-Item -ItemType Directory -Force -Path $logDir, $dbDir | Out-Null

$jwtSecret = "iris-learn-local-demo-jwt-secret-key-at-least-64-bytes-long-2026-secure"
$envVars = @{
    JWT_SECRET = $jwtSecret
    EUREKA_DEFAULT_ZONE = "http://127.0.0.1:8761/eureka/"
    SPRING_KAFKA_LISTENER_AUTO_STARTUP = "false"
    SPRING_DATASOURCE_USERNAME = "sa"
    SPRING_DATASOURCE_PASSWORD = ""
    COURSE_SERVICE_URL = "http://127.0.0.1:8083"
    ENROLLMENT_SERVICE_URL = "http://127.0.0.1:8084"
    ASSESSMENT_SERVICE_URL = "http://127.0.0.1:8086"
    CERTIFICATE_SERVICE_URL = "http://127.0.0.1:8087"
    CORS_ALLOWED_ORIGINS = "http://localhost:5173,http://127.0.0.1:5173,http://localhost:3000"
    CONTENT_STORAGE_DIR = (Join-Path $root "storage\content")
    ASSIGNMENT_STORAGE_DIR = (Join-Path $root "storage\assignments")
    CERTIFICATE_STORAGE_DIR = (Join-Path $root "storage\certificates")
    ADMIN_EMAIL = "admin@irislearn.local"
    ADMIN_PASSWORD = "Admin@Iris2026!"
    INSTRUCTOR_REGISTRATION_CODE = "IRIS-INSTRUCTOR-2026"
}

foreach ($kv in $envVars.GetEnumerator()) {
    Set-Item -Path "Env:$($kv.Key)" -Value $kv.Value
}

$services = @(
    @{ Name = "eureka-server";        Port = 8761; Db = $null },
    @{ Name = "api-gateway";          Port = 8080; Db = $null },
    @{ Name = "auth-service";         Port = 8081; Db = "iris_auth_db" },
    @{ Name = "user-service";         Port = 8082; Db = "iris_user_db" },
    @{ Name = "course-service";       Port = 8083; Db = "iris_course_db" },
    @{ Name = "enrollment-service";   Port = 8084; Db = "iris_enrollment_db" },
    @{ Name = "content-service";      Port = 8085; Db = "iris_content_db" },
    @{ Name = "assessment-service";   Port = 8086; Db = "iris_assessment_db" },
    @{ Name = "certificate-service";  Port = 8087; Db = "iris_certificate_db" },
    @{ Name = "notification-service"; Port = 8088; Db = "iris_notification_db" }
)

$procs = @()
foreach ($svc in $services) {
    $jar = Get-ChildItem (Join-Path $root "backend\$($svc.Name)\target") -Filter "*.jar" |
        Where-Object { $_.Name -notlike "*sources*" -and $_.Name -notlike "original-*" } |
        Select-Object -First 1
    if (!$jar) {
        Write-Host "[MISS] JAR not found for $($svc.Name)" -ForegroundColor Red
        continue
    }
    $extra = @()
    if ($svc.Db) {
        $dbPath = (Join-Path $dbDir $svc.Db) -replace "\\", "/"
        $extra += "`"--spring.datasource.url=jdbc:h2:file:$dbPath;MODE=MySQL;DATABASE_TO_LOWER=TRUE;AUTO_SERVER=TRUE`""
        $extra += "--spring.datasource.driver-class-name=org.h2.Driver"
        $extra += "--spring.jpa.database-platform=org.hibernate.dialect.H2Dialect"
    }
    $extra += "--eureka.instance.hostname=127.0.0.1"
    $extra += "--eureka.instance.prefer-ip-address=false"
    $stdout = Join-Path $logDir "$($svc.Name).log"
    $stderr = Join-Path $logDir "$($svc.Name).err.log"
    $argsList = @("-Xmx256m", "-jar", "`"$($jar.FullName)`"") + $extra
    $p = Start-Process -FilePath $java -ArgumentList $argsList -WorkingDirectory $root `
        -RedirectStandardOutput $stdout -RedirectStandardError $stderr -NoNewWindow -PassThru
    $procs += $p
    Write-Host "[STARTED] $($svc.Name) (PID $($p.Id)) on :$($svc.Port)" -ForegroundColor Green
    if ($svc.Name -eq "eureka-server") {
        Write-Host "Waiting 12s for Eureka Server..." -ForegroundColor Cyan
        Start-Sleep -Seconds 12
    }
}
Write-Host "`nAll 10 microservices launched! Keeping daemon alive..." -ForegroundColor Cyan
while ($true) { Start-Sleep -Seconds 60 }
