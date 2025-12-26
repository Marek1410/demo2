# Test Swagger UI

Write-Host "================================================" -ForegroundColor Cyan
Write-Host "  Test Swagger UI" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""

# Test 1: Swagger UI
Write-Host "Test 1: Swagger UI (http://localhost:8080/swagger-ui/index.html)" -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/swagger-ui/index.html" -UseBasicParsing -TimeoutSec 5
    Write-Host "✅ Status: $($response.StatusCode)" -ForegroundColor Green
} catch {
    Write-Host "❌ Błąd: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""

# Test 2: API Docs
Write-Host "Test 2: API Documentation (http://localhost:8080/api-docs)" -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/api-docs" -UseBasicParsing -TimeoutSec 5
    Write-Host "✅ Status: $($response.StatusCode)" -ForegroundColor Green
} catch {
    Write-Host "❌ Błąd: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""

# Test 3: API Endpoint
Write-Host "Test 3: Test API Endpoint" -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/api/analysis/start?symbol=SPY&period=1" -Method POST -TimeoutSec 5
    Write-Host "✅ API działa! Task ID: $($response.taskId)" -ForegroundColor Green
} catch {
    Write-Host "❌ Błąd: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "================================================" -ForegroundColor Cyan
Write-Host "Test zakończony" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Otwórz w przeglądarce: http://localhost:8080/swagger-ui/index.html" -ForegroundColor Cyan

Read-Host "`nNaciśnij ENTER aby zakończyć"

