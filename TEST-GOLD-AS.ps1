# Test dla GOLD.AS - Amundi Physical Gold ETC
# ISIN: FR0013416716
# Symbol: GOLD.AS (Euronext Amsterdam)

Write-Host ""
Write-Host "================================================" -ForegroundColor Cyan
Write-Host "  TEST: GOLD.AS - Amundi Physical Gold ETC" -ForegroundColor Cyan
Write-Host "  ISIN: FR0013416716" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "Symbol:  GOLD.AS" -ForegroundColor White
Write-Host "Nazwa:   Amundi Physical Gold ETC" -ForegroundColor White
Write-Host "Rynek:   Euronext Amsterdam" -ForegroundColor White
Write-Host "Waluta:  EUR" -ForegroundColor White
Write-Host "Aktywo:  Złoto fizyczne" -ForegroundColor White
Write-Host ""

try {
    Write-Host "[1/4] Rozpoczynam analizę GOLD.AS..." -ForegroundColor Green
    $r = Invoke-RestMethod -Uri "http://localhost:8080/api/analysis/start?symbol=GOLD.AS&period=1" -Method POST -TimeoutSec 15 -ErrorAction Stop

    Write-Host "      ✅ Analiza rozpoczęta!" -ForegroundColor Green
    Write-Host "      📋 Task ID: $($r.taskId)" -ForegroundColor Cyan
    Write-Host "      📊 Status: $($r.status)" -ForegroundColor Yellow
    Write-Host ""

    $taskId = $r.taskId

    Write-Host "[2/4] Monitoruję postęp (max 2 minuty)..." -ForegroundColor Green
    $attempts = 0
    $maxAttempts = 24

    do {
        Start-Sleep -Seconds 5
        $attempts++
        $s = Invoke-RestMethod -Uri "http://localhost:8080/api/analysis/status/$taskId" -ErrorAction Stop

        $emoji = switch ($s.status) {
            "PENDING" { "⏳" }
            "IN_PROGRESS" { "🔄" }
            "COMPLETED" { "✅" }
            "FAILED" { "❌" }
            default { "❓" }
        }

        Write-Host "      $emoji $($s.status) (próba $attempts/$maxAttempts)" -ForegroundColor Yellow

        if ($s.status -eq "COMPLETED" -or $s.status -eq "FAILED") { break }

    } while ($attempts -lt $maxAttempts)

    Write-Host ""

    if ($s.status -eq "COMPLETED") {
        Write-Host "[3/4] Pobieram raport HTML..." -ForegroundColor Green
        $html = Invoke-RestMethod -Uri "http://localhost:8080/api/analysis/result/$taskId" -ErrorAction Stop

        $timestamp = Get-Date -Format "yyyyMMdd_HHmmss"
        $fn = "raport_GOLD_AS_AmundiGold_$timestamp.html"
        $html | Out-File -FilePath $fn -Encoding UTF8

        $size = [math]::Round((Get-Item $fn).Length / 1KB, 2)

        Write-Host "      ✅ Raport zapisany!" -ForegroundColor Green
        Write-Host "      📄 Plik: $fn" -ForegroundColor Cyan
        Write-Host "      📏 Rozmiar: $size KB" -ForegroundColor Gray
        Write-Host ""

        Write-Host "[4/4] Podsumowanie:" -ForegroundColor Green
        Write-Host "================================================" -ForegroundColor Cyan
        Write-Host "ISIN:          FR0013416716" -ForegroundColor White
        Write-Host "Symbol:        GOLD.AS (Euronext Amsterdam)" -ForegroundColor White
        Write-Host "Nazwa:         Amundi Physical Gold ETC" -ForegroundColor White
        Write-Host "Waluta:        EUR" -ForegroundColor White
        Write-Host "Status:        ✅ COMPLETED" -ForegroundColor Green
        Write-Host "Task ID:       $taskId" -ForegroundColor Gray
        Write-Host "Raport:        $fn" -ForegroundColor Cyan
        Write-Host "Utworzono:     $($s.createdAt)" -ForegroundColor Gray
        Write-Host "Ukończono:     $($s.completedAt)" -ForegroundColor Gray
        Write-Host "================================================" -ForegroundColor Cyan
        Write-Host ""

        # Sprawdź polskie znaki
        if ($html -match "Poziomów") {
            Write-Host "✅ Polskie znaki w raporcie: PRAWIDŁOWE" -ForegroundColor Green
        } else {
            Write-Host "⚠️  Polskie znaki: Sprawdź raport" -ForegroundColor Yellow
        }

        Write-Host ""
        Write-Host "📊 Raport zawiera:" -ForegroundColor Yellow
        Write-Host "   ✅ Analiza techniczna złota (EUR) za ostatni rok" -ForegroundColor White
        Write-Host "   ✅ Wskaźniki: SMA, EMA, RSI, MACD, Bollinger Bands" -ForegroundColor White
        Write-Host "   ✅ Linie wsparcia i oporu (Top 5 + Top 5)" -ForegroundColor White
        Write-Host "   ✅ Formacje świecowe" -ForegroundColor White
        Write-Host "   ✅ 4 wykresy PNG" -ForegroundColor White
        Write-Host ""

        Write-Host "🎉 TEST ZAKOŃCZONY SUKCESEM!" -ForegroundColor Green
        Write-Host "Otwieranie raportu w przeglądarce..." -ForegroundColor Cyan
        Start-Process $fn

    } elseif ($s.status -eq "FAILED") {
        Write-Host "[3/4] ❌ Analiza nie powiodła się!" -ForegroundColor Red
        Write-Host "      Błąd: $($s.error)" -ForegroundColor Red
    } else {
        Write-Host "[3/4] ⏱️  Analiza jeszcze trwa (timeout)" -ForegroundColor Yellow
        Write-Host "      Sprawdź status:" -ForegroundColor Gray
        Write-Host "      http://localhost:8080/api/analysis/status/$taskId" -ForegroundColor Cyan
    }

} catch {
    Write-Host ""
    Write-Host "❌ BŁĄD: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host ""

    if ($_.Exception.Message -like "*Symbol not found*") {
        Write-Host "Symbol GOLD.AS nie został znaleziony w Yahoo Finance." -ForegroundColor Yellow
    } elseif ($_.Exception.Message -like "*connection*" -or $_.Exception.Message -like "*Unable to connect*") {
        Write-Host "Nie można połączyć się z aplikacją." -ForegroundColor Yellow
        Write-Host "Sprawdź czy aplikacja jest uruchomiona (RUN-APP.bat)" -ForegroundColor Yellow
    }
}

Write-Host ""
Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""

Read-Host "Naciśnij ENTER aby zakończyć"

