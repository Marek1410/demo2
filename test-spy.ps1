# Test ETF Analysis API
# Użyj tego skryptu po uruchomieniu aplikacji

Write-Host "================================================" -ForegroundColor Cyan
Write-Host "  ETF Technical Analysis - Test API" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""

# 1. Sprawdź czy aplikacja działa
Write-Host "1️⃣ Sprawdzam czy aplikacja jest uruchomiona..." -ForegroundColor Yellow
try {
    # Test prostego endpointa
    $testUrl = "http://localhost:8080/api/analysis/status/00000000-0000-0000-0000-000000000000"
    $null = Invoke-WebRequest -Uri $testUrl -UseBasicParsing -TimeoutSec 5 -ErrorAction Stop
    Write-Host "   ✅ Aplikacja działa!" -ForegroundColor Green
} catch {
    if ($_.Exception.Response.StatusCode.value__ -eq 404) {
        # 404 to OK - oznacza że API działa, tylko task nie istnieje
        Write-Host "   ✅ Aplikacja działa!" -ForegroundColor Green
    } else {
        Write-Host "   ❌ Aplikacja nie odpowiada!" -ForegroundColor Red
        Write-Host "   Uruchom aplikację używając: .\RUN-APP.bat" -ForegroundColor Yellow
        Write-Host "   Lub: .\gradlew bootRun" -ForegroundColor Yellow
        exit 1
    }
}

Write-Host ""

# 2. Rozpocznij analizę SPY
Write-Host "2️⃣ Rozpoczynam analizę dla SPY (1 rok)..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/api/analysis/start?symbol=SPY&period=1" -Method POST
    $taskId = $response.taskId
    Write-Host "   ✅ Analiza rozpoczęta!" -ForegroundColor Green
    Write-Host "   📋 Task ID: $taskId" -ForegroundColor Cyan

    # Zapisz task ID
    $taskId | Out-File -FilePath "last-task-id.txt" -Encoding UTF8

} catch {
    Write-Host "   ❌ Błąd: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

Write-Host ""

# 3. Monitoruj status
Write-Host "3️⃣ Monitoruję postęp analizy..." -ForegroundColor Yellow
$attempts = 0
$maxAttempts = 30

do {
    Start-Sleep -Seconds 3
    $attempts++

    try {
        $status = Invoke-RestMethod -Uri "http://localhost:8080/api/analysis/status/$taskId" -Method GET

        $emoji = switch ($status.status) {
            "PENDING" { "⏳" }
            "IN_PROGRESS" { "🔄" }
            "COMPLETED" { "✅" }
            "FAILED" { "❌" }
            default { "❓" }
        }

        Write-Host "   $emoji Status: $($status.status) (próba $attempts/$maxAttempts)" -ForegroundColor $(if ($status.status -eq "COMPLETED") { "Green" } elseif ($status.status -eq "FAILED") { "Red" } else { "Yellow" })

        if ($status.status -eq "COMPLETED" -or $status.status -eq "FAILED") {
            break
        }

    } catch {
        Write-Host "   ❌ Błąd podczas sprawdzania statusu" -ForegroundColor Red
        break
    }

    if ($attempts -ge $maxAttempts) {
        Write-Host "   ⏱️  Przekroczono limit czasu" -ForegroundColor Yellow
        break
    }

} while ($true)

Write-Host ""

# 4. Pobierz raport jeśli gotowy
if ($status.status -eq "COMPLETED") {
    Write-Host "4️⃣ Pobieram raport HTML..." -ForegroundColor Yellow

    try {
        $html = Invoke-RestMethod -Uri "http://localhost:8080/api/analysis/result/$taskId" -Method GET
        $filename = "raport_SPY_$(Get-Date -Format 'yyyyMMdd_HHmmss').html"
        $html | Out-File -FilePath $filename -Encoding UTF8

        Write-Host "   ✅ Raport zapisany: $filename" -ForegroundColor Green
        Write-Host "   📏 Rozmiar: $([math]::Round((Get-Item $filename).Length / 1KB, 2)) KB" -ForegroundColor Gray

        Write-Host ""
        Write-Host "================================================" -ForegroundColor Cyan
        Write-Host "✨ Test zakończony sukcesem!" -ForegroundColor Green
        Write-Host ""
        Write-Host "📄 Raport HTML: $filename" -ForegroundColor Cyan
        Write-Host "🌐 Lub otwórz w przeglądarce:" -ForegroundColor Cyan
        Write-Host "   http://localhost:8080/api/analysis/result/$taskId" -ForegroundColor Gray
        Write-Host "================================================" -ForegroundColor Cyan

        # Zapytaj czy otworzyć
        $open = Read-Host "`nCzy otworzyć raport w przeglądarce? (T/N)"
        if ($open -eq "T" -or $open -eq "t") {
            Start-Process $filename
        }

    } catch {
        Write-Host "   ❌ Błąd podczas pobierania raportu: $($_.Exception.Message)" -ForegroundColor Red
    }

} elseif ($status.status -eq "FAILED") {
    Write-Host "4️⃣ ❌ Analiza nie powiodła się" -ForegroundColor Red
    if ($status.error) {
        Write-Host "   Błąd: $($status.error)" -ForegroundColor Red
    }
}

Write-Host ""

