Write-Host "=== Iris Learn Health Check ===" -ForegroundColor Cyan
$endpoints = @(
    @{ Name = "Eureka Server";        Url = "http://localhost:8761/actuator/health" },
    @{ Name = "API Gateway";          Url = "http://localhost:8080/actuator/health" },
    @{ Name = "Auth Service";         Url = "http://localhost:8081/actuator/health" },
    @{ Name = "User Service";         Url = "http://localhost:8082/actuator/health" },
    @{ Name = "Course Service";       Url = "http://localhost:8083/actuator/health" },
    @{ Name = "Enrollment Service";   Url = "http://localhost:8084/actuator/health" },
    @{ Name = "Content Service";      Url = "http://localhost:8085/actuator/health" },
    @{ Name = "Assessment Service";   Url = "http://localhost:8086/actuator/health" },
    @{ Name = "Certificate Service";  Url = "http://localhost:8087/actuator/health" },
    @{ Name = "Notification Service"; Url = "http://localhost:8088/actuator/health" }
)
foreach ($ep in $endpoints) {
    try {
        $res = Invoke-RestMethod -Uri $ep.Url -TimeoutSec 3
        Write-Host ("[UP]   {0,-22} {1}" -f $ep.Name, $res.status) -ForegroundColor Green
    } catch {
        Write-Host ("[DOWN] {0,-22} {1}" -f $ep.Name, $ep.Url) -ForegroundColor Red
    }
}
