# PROSTY TEST API - ETF Technical Analysis
# Instrukcja krok po kroku

Write-Host "`n================================================" -ForegroundColor Cyan
Write-Host "  INSTRUKCJA TESTOWANIA API" -ForegroundColor Cyan
Write-Host "================================================`n" -ForegroundColor Cyan

Write-Host "Aplikacja MUSI być uruchomiona!" -ForegroundColor Yellow
Write-Host "Jeśli nie jest - uruchom: RUN-APP.bat`n" -ForegroundColor Yellow

Write-Host "Naciśnij ENTER aby kontynuować..."
$null = Read-Host

# KROK 1
Write-Host "`n[KROK 1] Rozpoczynam analizę SPY..." -ForegroundColor Green
$response = Invoke-RestMethod -Uri "http://localhost:8080/api/analysis/start?symbol=SPY&period=1" -Method POST
$taskId = $response.taskId

Write-Host "Task ID: $taskId" -ForegroundColor Cyan
$taskId | Out-File "taskid.txt"

# KROK 2
Write-Host "`n[KROK 2] Czekam 10 sekund..." -ForegroundColor Green
Start-Sleep -Seconds 10

# KROK 3
Write-Host "`n[KROK 3] Sprawdzam status..." -ForegroundColor Green
$status = Invoke-RestMethod -Uri "http://localhost:8080/api/analysis/status/$taskId"
Write-Host "Status: $($status.status)" -ForegroundColor Cyan

if ($status.status -ne "COMPLETED") {
    Write-Host "`nZadanie jeszcze się wykonuje. Sprawdź status ponownie za chwilę:" -ForegroundColor Yellow
    Write-Host "curl http://localhost:8080/api/analysis/status/$taskId" -ForegroundColor Gray
    exit
}

# KROK 4
Write-Host "`n[KROK 4] Pobieram raport..." -ForegroundColor Green
$html = Invoke-RestMethod -Uri "http://localhost:8080/api/analysis/result/$taskId"
$filename = "raport_SPY.html"
$html | Out-File $filename -Encoding UTF8

Write-Host "Raport zapisany: $filename" -ForegroundColor Green

# KROK 5
Write-Host "`n[KROK 5] Otwieranie w przeglądarce..." -ForegroundColor Green
Start-Process $filename

Write-Host "`n================================================" -ForegroundColor Cyan
Write-Host "  TEST ZAKOŃCZONY!" -ForegroundColor Green
Write-Host "================================================`n" -ForegroundColor Cyan

