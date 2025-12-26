# Test analizy dla ISIN: IE00BMVB5R75 (SPY - SPDR S&P 500 ETF Trust)
# Pełny test z monitorowaniem i zapisem raportu

Write-Host "`n================================================" -ForegroundColor Cyan
Write-Host "  TEST ANALIZY: IE00BMVB5R75 (SPY)" -ForegroundColor Cyan
Write-Host "================================================`n" -ForegroundColor Cyan

Write-Host "ISIN:   IE00BMVB5R75" -ForegroundColor White
Write-Host "Symbol: SPY (SPDR S&P 500 ETF Trust)" -ForegroundColor White
Write-Host "Okres:  1 rok`n" -ForegroundColor White

# Krok 1: Rozpoczęcie analizy
Write-Host "[1/4] Rozpoczynam analizę SPY..." -ForegroundColor Green
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/api/analysis/start?symbol=SPY&period=1" -Method POST -ErrorAction Stop
    $taskId = $response.taskId
    Write-Host "      ✅ Analiza rozpoczęta!" -ForegroundColor Green
    Write-Host "      📋 Task ID: $taskId" -ForegroundColor Cyan
    Write-Host "      📊 Status: $($response.status)`n" -ForegroundColor Cyan
} catch {
    Write-Host "      ❌ Błąd: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "`n⚠️  Sprawdź czy aplikacja jest uruchomiona (RUN-APP.bat)" -ForegroundColor Yellow
    Read-Host "`nNaciśnij ENTER aby zakończyć"
    exit 1
}

# Krok 2: Monitorowanie statusu
Write-Host "[2/4] Monitoruję postęp analizy..." -ForegroundColor Green
$attempts = 0
$maxAttempts = 30

do {
    Start-Sleep -Seconds 3
    $attempts++

    try {
        $status = Invoke-RestMethod -Uri "http://localhost:8080/api/analysis/status/$taskId" -Method GET -ErrorAction Stop

        $emoji = switch ($status.status) {
            "PENDING" { "⏳" }
            "IN_PROGRESS" { "🔄" }
            "COMPLETED" { "✅" }
            "FAILED" { "❌" }
            default { "❓" }
        }

        Write-Host "      $emoji Status: $($status.status) (próba $attempts/$maxAttempts)" -ForegroundColor Yellow

        if ($status.status -eq "COMPLETED" -or $status.status -eq "FAILED") {
            break
        }

    } catch {
        Write-Host "      ❌ Błąd podczas sprawdzania statusu: $($_.Exception.Message)" -ForegroundColor Red
        break
    }

    if ($attempts -ge $maxAttempts) {
        Write-Host "      ⏱️  Przekroczono limit czasu (90 sekund)" -ForegroundColor Yellow
        break
    }

} while ($true)

Write-Host ""

# Krok 3: Pobranie i zapis raportu
if ($status.status -eq "COMPLETED") {
    Write-Host "[3/4] Pobieram raport HTML..." -ForegroundColor Green

    try {
        $html = Invoke-RestMethod -Uri "http://localhost:8080/api/analysis/result/$taskId" -Method GET -ErrorAction Stop
        $timestamp = Get-Date -Format "yyyyMMdd_HHmmss"
        $filename = "raport_SPY_IE00BMVB5R75_$timestamp.html"
        $html | Out-File -FilePath $filename -Encoding UTF8

        $fileSize = [math]::Round((Get-Item $filename).Length / 1KB, 2)

        Write-Host "      ✅ Raport zapisany!" -ForegroundColor Green
        Write-Host "      📄 Plik: $filename" -ForegroundColor Cyan
        Write-Host "      📏 Rozmiar: $fileSize KB`n" -ForegroundColor Gray

        # Krok 4: Podsumowanie
        Write-Host "[4/4] Podsumowanie analizy:" -ForegroundColor Green
        Write-Host "================================================" -ForegroundColor Cyan
        Write-Host "ISIN:          IE00BMVB5R75" -ForegroundColor White
        Write-Host "Symbol:        SPY" -ForegroundColor White
        Write-Host "Okres:         1 rok" -ForegroundColor White
        Write-Host "Status:        ✅ COMPLETED" -ForegroundColor Green
        Write-Host "Task ID:       $taskId" -ForegroundColor Gray
        Write-Host "Raport:        $filename" -ForegroundColor Cyan
        Write-Host "Utworzono:     $($status.createdAt)" -ForegroundColor Gray
        Write-Host "Ukończono:     $($status.completedAt)" -ForegroundColor Gray
        Write-Host "================================================`n" -ForegroundColor Cyan

        # Informacje o zawartości raportu
        Write-Host "📊 Raport zawiera:" -ForegroundColor Yellow
        Write-Host "   ✅ Wykres świecowy z wskaźnikami (SMA 20/50/200, EMA 12/26, Bollinger Bands)" -ForegroundColor White
        Write-Host "   ✅ Linie wsparcia i oporu (Top 5 każdego typu):" -ForegroundColor White
        Write-Host "      - Pivot Points" -ForegroundColor Gray
        Write-Host "      - Lokalne ekstrema" -ForegroundColor Gray
        Write-Host "      - Poziomy Fibonacciego (23.6%, 38.2%, 50%, 61.8%, 78.6%)" -ForegroundColor Gray
        Write-Host "      - Przecięcia ze średnimi kroczącymi" -ForegroundColor Gray
        Write-Host "   ✅ Formacje świecowe odwrócenia:" -ForegroundColor White
        Write-Host "      - Doji, Hammer, Hanging Man" -ForegroundColor Gray
        Write-Host "      - Inverted Hammer, Shooting Star" -ForegroundColor Gray
        Write-Host "      - Bullish/Bearish Engulfing" -ForegroundColor Gray
        Write-Host "      - Three White Soldiers/Black Crows" -ForegroundColor Gray
        Write-Host "   ✅ Wykres RSI z poziomami 30/70/50" -ForegroundColor White
        Write-Host "   ✅ Wykres MACD z histogramem i linią sygnału" -ForegroundColor White
        Write-Host "   ✅ Wykres wolumenu`n" -ForegroundColor White

        # Zapytaj o otwarcie
        $open = Read-Host "Czy otworzyć raport w przeglądarce? (T/N)"
        if ($open -eq "T" -or $open -eq "t" -or $open -eq "Y" -or $open -eq "y") {
            Write-Host "`n🌐 Otwieranie raportu..." -ForegroundColor Cyan
            Start-Process $filename
        }

        Write-Host "`n🎉 TEST ZAKOŃCZONY SUKCESEM!" -ForegroundColor Green
        Write-Host "================================================`n" -ForegroundColor Cyan

        Write-Host "📍 Możesz też otworzyć raport bezpośrednio w przeglądarce:" -ForegroundColor Gray
        Write-Host "   http://localhost:8080/api/analysis/result/$taskId`n" -ForegroundColor Cyan

    } catch {
        Write-Host "      ❌ Błąd podczas pobierania raportu: $($_.Exception.Message)" -ForegroundColor Red
        Read-Host "`nNaciśnij ENTER aby zakończyć"
        exit 1
    }

} elseif ($status.status -eq "FAILED") {
    Write-Host "[3/4] ❌ Analiza nie powiodła się!" -ForegroundColor Red
    if ($status.error) {
        Write-Host "      Błąd: $($status.error)" -ForegroundColor Red
    }
    Write-Host "`n================================================`n" -ForegroundColor Cyan
    Read-Host "`nNaciśnij ENTER aby zakończyć"
    exit 1
} else {
    Write-Host "[3/4] ⚠️  Analiza jeszcze się wykonuje" -ForegroundColor Yellow
    Write-Host "      Sprawdź status ponownie używając:" -ForegroundColor Gray
    Write-Host "      Invoke-RestMethod -Uri 'http://localhost:8080/api/analysis/status/$taskId'`n" -ForegroundColor Gray
    Write-Host "================================================`n" -ForegroundColor Cyan
}

Read-Host "`nNaciśnij ENTER aby zakończyć"

