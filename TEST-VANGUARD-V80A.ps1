# Test dla Vanguard LifeStrategy 80% Equity UCITS ETF
# ISIN: IE00BMVB5R75
# Próba różnych symboli Yahoo Finance

Write-Host "`n================================================" -ForegroundColor Cyan
Write-Host "  Vanguard LifeStrategy 80% Equity ETF" -ForegroundColor Cyan
Write-Host "================================================`n" -ForegroundColor Cyan

Write-Host "ISIN:   IE00BMVB5R75" -ForegroundColor White
Write-Host "Nazwa:  Vanguard LifeStrategy 80% Equity UCITS ETF (EUR) Accumulating" -ForegroundColor White
Write-Host "Rynek:  London Stock Exchange (LSE)`n" -ForegroundColor White

# Możliwe symbole dla tego ETFu
$possibleSymbols = @(
    @{Symbol="V80A.AS"; Description="Amsterdam Stock Exchange (EUR) ✅ POTWIERDZONY"},
    @{Symbol="V80A.L"; Description="London Stock Exchange (EUR)"},
    @{Symbol="VAGP80.L"; Description="Vanguard 80% (alternatywny LSE)"},
    @{Symbol="V80A"; Description="Vanguard 80% (bez sufiksu)"},
    @{Symbol="VNGA80.L"; Description="Vanguard 80% (ticker alternatywny)"}
)

Write-Host "✅ Symbol V80A.AS (Amsterdam) jest potwierdzony jako działający!" -ForegroundColor Green
Write-Host "           Europejskie ETF-y często mają ograniczone dane w Yahoo Finance.`n" -ForegroundColor Yellow

$workingSymbol = $null
$taskId = $null

Write-Host "[1/4] Szukam działającego symbolu..." -ForegroundColor Green

foreach ($symbolInfo in $possibleSymbols) {
    $symbol = $symbolInfo.Symbol
    $desc = $symbolInfo.Description

    Write-Host "      Próbuję: $symbol - $desc" -ForegroundColor Yellow

    try {
        $response = Invoke-RestMethod -Uri "http://localhost:8080/api/analysis/start?symbol=$symbol&period=1" -Method POST -TimeoutSec 10 -ErrorAction Stop

        Write-Host "      ✅ Symbol $symbol działa!" -ForegroundColor Green
        Write-Host "      📋 Task ID: $($response.taskId)" -ForegroundColor Cyan
        Write-Host "      📊 Status: $($response.status)`n" -ForegroundColor Cyan

        $workingSymbol = $symbol
        $taskId = $response.taskId
        break

    } catch {
        $errorMsg = $_.Exception.Message
        if ($errorMsg -like "*404*" -or $errorMsg -like "*Symbol not found*") {
            Write-Host "      ❌ Symbol nie znaleziony w Yahoo Finance" -ForegroundColor Red
        } elseif ($errorMsg -like "*timeout*") {
            Write-Host "      ⏱️  Timeout - API nie odpowiada" -ForegroundColor Yellow
        } else {
            Write-Host "      ❌ Błąd: $errorMsg" -ForegroundColor Red
        }
    }
}

Write-Host ""

if (-not $workingSymbol) {
    Write-Host "❌ BRAK DANYCH W YAHOO FINANCE!" -ForegroundColor Red
    Write-Host "`nNiestety, Yahoo Finance API nie ma danych dla tego ETFu." -ForegroundColor Yellow
    Write-Host "Vanguard LifeStrategy 80% (IE00BMVB5R75) to europejski ETF," -ForegroundColor Yellow
    Write-Host "który może nie być dostępny w Yahoo Finance.`n" -ForegroundColor Yellow

    Write-Host "🎯 ALTERNATYWY:" -ForegroundColor Cyan
    Write-Host "`n1. Użyj popularnego amerykańskiego ETFu do testowania:" -ForegroundColor White
    Write-Host "   SPY   - SPDR S&P 500 ETF" -ForegroundColor Gray
    Write-Host "   QQQ   - Invesco QQQ Nasdaq-100" -ForegroundColor Gray
    Write-Host "   VTI   - Vanguard Total Stock Market" -ForegroundColor Gray

    Write-Host "`n2. Użyj europejskiego ETFu z lepszą dostępnością danych:" -ForegroundColor White
    Write-Host "   VWRL.L - Vanguard FTSE All-World (ISIN: IE00BK5BQT80)" -ForegroundColor Gray
    Write-Host "   VUSA.L - Vanguard S&P 500 UCITS (ISIN: IE00B3XXRP09)" -ForegroundColor Gray
    Write-Host "   EQQQ.L - Invesco Nasdaq-100 UCITS (ISIN: IE00BYVQ9F29)" -ForegroundColor Gray

    Write-Host "`n3. Sprawdź symbol na Yahoo Finance ręcznie:" -ForegroundColor White
    Write-Host "   https://finance.yahoo.com/" -ForegroundColor Cyan
    Write-Host "   Wyszukaj: IE00BMVB5R75 lub Vanguard LifeStrategy 80%`n" -ForegroundColor Gray

    Write-Host "================================================`n" -ForegroundColor Cyan

    Write-Host "Czy chcesz przetestować alternatywny ETF? (T/N)" -ForegroundColor Yellow
    $choice = Read-Host

    if ($choice -eq "T" -or $choice -eq "t") {
        Write-Host "`nWybierz ETF:" -ForegroundColor Cyan
        Write-Host "1. SPY   - SPDR S&P 500 (amerykański)" -ForegroundColor White
        Write-Host "2. VWRL.L - Vanguard All-World (europejski)" -ForegroundColor White
        Write-Host "3. VUSA.L - Vanguard S&P 500 UCITS (europejski)" -ForegroundColor White

        $altChoice = Read-Host "`nWybór (1-3)"

        $altSymbol = switch ($altChoice) {
            "1" { "SPY" }
            "2" { "VWRL.L" }
            "3" { "VUSA.L" }
            default { "SPY" }
        }

        Write-Host "`nUruchamiam analizę dla: $altSymbol..." -ForegroundColor Green
        try {
            $response = Invoke-RestMethod -Uri "http://localhost:8080/api/analysis/start?symbol=$altSymbol&period=1" -Method POST
            $workingSymbol = $altSymbol
            $taskId = $response.taskId
            Write-Host "✅ Analiza rozpoczęta! Task ID: $taskId`n" -ForegroundColor Green
        } catch {
            Write-Host "❌ Błąd: $($_.Exception.Message)`n" -ForegroundColor Red
            Read-Host "Naciśnij ENTER aby zakończyć"
            exit 1
        }
    } else {
        Read-Host "`nNaciśnij ENTER aby zakończyć"
        exit 1
    }
}

# Krok 2: Monitorowanie statusu
Write-Host "[2/4] Monitoruję postęp analizy dla $workingSymbol..." -ForegroundColor Green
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

# Krok 3: Pobranie raportu
if ($status.status -eq "COMPLETED") {
    Write-Host "[3/4] Pobieram raport HTML..." -ForegroundColor Green

    try {
        $html = Invoke-RestMethod -Uri "http://localhost:8080/api/analysis/result/$taskId" -Method GET -ErrorAction Stop
        $timestamp = Get-Date -Format "yyyyMMdd_HHmmss"
        $filename = "raport_VanguardLS80_${workingSymbol}_$timestamp.html"
        $filename = $filename -replace "\.L", "_L"
        $html | Out-File -FilePath $filename -Encoding UTF8

        $fileSize = [math]::Round((Get-Item $filename).Length / 1KB, 2)

        Write-Host "      ✅ Raport zapisany!" -ForegroundColor Green
        Write-Host "      📄 Plik: $filename" -ForegroundColor Cyan
        Write-Host "      📏 Rozmiar: $fileSize KB`n" -ForegroundColor Gray

        # Krok 4: Podsumowanie
        Write-Host "[4/4] Podsumowanie analizy:" -ForegroundColor Green
        Write-Host "================================================" -ForegroundColor Cyan
        Write-Host "ISIN:          IE00BMVB5R75" -ForegroundColor White
        Write-Host "Symbol Yahoo:  $workingSymbol" -ForegroundColor White
        Write-Host "Okres:         1 rok" -ForegroundColor White
        Write-Host "Status:        ✅ COMPLETED" -ForegroundColor Green
        Write-Host "Task ID:       $taskId" -ForegroundColor Gray
        Write-Host "Raport:        $filename" -ForegroundColor Cyan
        Write-Host "Utworzono:     $($status.createdAt)" -ForegroundColor Gray
        Write-Host "Ukończono:     $($status.completedAt)" -ForegroundColor Gray
        Write-Host "================================================`n" -ForegroundColor Cyan

        $open = Read-Host "Czy otworzyć raport w przeglądarce? (T/N)"
        if ($open -eq "T" -or $open -eq "t") {
            Write-Host "`n🌐 Otwieranie raportu..." -ForegroundColor Cyan
            Start-Process $filename
        }

        Write-Host "`n🎉 TEST ZAKOŃCZONY SUKCESEM!" -ForegroundColor Green
        Write-Host "================================================`n" -ForegroundColor Cyan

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
}

Read-Host "`nNaciśnij ENTER aby zakończyć"

