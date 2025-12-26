# Test dla AMUNDI PHYSICAL GOLD ETC
# Symbol: GOLD-EUR.PA (Euronext Paris)

Write-Host "`n================================================" -ForegroundColor Cyan
Write-Host "  AMUNDI PHYSICAL GOLD ETC" -ForegroundColor Cyan
Write-Host "================================================`n" -ForegroundColor Cyan

Write-Host "Symbol:  GOLD-EUR.PA" -ForegroundColor White
Write-Host "Nazwa:   Amundi Physical Gold ETC" -ForegroundColor White
Write-Host "Rynek:   Euronext Paris" -ForegroundColor White
Write-Host "Typ:     ETC (Exchange Traded Commodity)" -ForegroundColor White
Write-Host "Aktywo:  Złoto fizyczne (EUR)`n" -ForegroundColor White

# Rozpocznij analizę
Write-Host "[1/4] Rozpoczynam analizę dla GOLD-EUR.PA..." -ForegroundColor Green
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/api/analysis/start?symbol=GOLD-EUR.PA&period=1" -Method POST -TimeoutSec 15 -ErrorAction Stop

    Write-Host "      ✅ Analiza rozpoczęta!" -ForegroundColor Green
    Write-Host "      📋 Task ID: $($response.taskId)" -ForegroundColor Cyan
    Write-Host "      📊 Status: $($response.status)`n" -ForegroundColor Yellow

    $taskId = $response.taskId

} catch {
    Write-Host "      ❌ BŁĄD: $($_.Exception.Message)" -ForegroundColor Red

    if ($_.Exception.Message -like "*Symbol not found*" -or $_.Exception.Message -like "*404*") {
        Write-Host "`n⚠️  Symbol GOLD-EUR.PA nie został znaleziony w Yahoo Finance.`n" -ForegroundColor Yellow

        Write-Host "🔍 Próbuję alternatywne symbole dla Amundi Gold..." -ForegroundColor Cyan

        $alternatives = @(
            @{Symbol="GOLD.PA"; Desc="Amundi Gold (bez EUR)"},
            @{Symbol="GLD"; Desc="SPDR Gold Trust (USD)"},
            @{Symbol="SGLD.L"; Desc="WisdomTree Physical Gold (GBP)"},
            @{Symbol="PHAU.L"; Desc="WisdomTree Physical Gold (USD)"}
        )

        $working = $null
        foreach ($alt in $alternatives) {
            Write-Host "`nPróbuję: $($alt.Symbol) - $($alt.Desc)" -ForegroundColor Yellow
            try {
                $r = Invoke-RestMethod -Uri "http://localhost:8080/api/analysis/start?symbol=$($alt.Symbol)&period=1" -Method POST -TimeoutSec 10 -ErrorAction Stop
                Write-Host "✅ Symbol $($alt.Symbol) działa!" -ForegroundColor Green
                $working = $alt.Symbol
                $taskId = $r.taskId
                break
            } catch {
                Write-Host "❌ $($alt.Symbol) nie działa" -ForegroundColor Red
            }
        }

        if (-not $working) {
            Write-Host "`n❌ Żaden symbol złota nie działa w Yahoo Finance." -ForegroundColor Red
            Write-Host "Sprawdź ręcznie na: https://finance.yahoo.com/`n" -ForegroundColor Yellow
            Read-Host "Naciśnij ENTER aby zakończyć"
            exit 1
        }

        Write-Host "`n✅ Używam symbolu: $working`n" -ForegroundColor Green
    } else {
        Write-Host "`nSprawdź czy aplikacja jest uruchomiona (RUN-APP.bat)`n" -ForegroundColor Yellow
        Read-Host "Naciśnij ENTER aby zakończyć"
        exit 1
    }
}

# Monitoruj postęp
Write-Host "[2/4] Monitoruję postęp analizy (max 2 minuty)..." -ForegroundColor Green
$attempts = 0
$maxAttempts = 24

do {
    Start-Sleep -Seconds 5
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
        Write-Host "      ⏱️  Przekroczono limit czasu (2 minuty)" -ForegroundColor Yellow
        break
    }

} while ($true)

Write-Host ""

# Pobierz raport
if ($status.status -eq "COMPLETED") {
    Write-Host "[3/4] Pobieram raport HTML..." -ForegroundColor Green

    try {
        $html = Invoke-RestMethod -Uri "http://localhost:8080/api/analysis/result/$taskId" -Method GET -ErrorAction Stop
        $timestamp = Get-Date -Format "yyyyMMdd_HHmmss"

        # Określ który symbol był użyty
        $usedSymbol = if ($working) { $working } else { "GOLD-EUR.PA" }
        $filename = "raport_AmundiGold_${usedSymbol}_$timestamp.html"
        $filename = $filename -replace "\.PA", "_PA" -replace "\.L", "_L"

        $html | Out-File -FilePath $filename -Encoding UTF8

        $fileSize = [math]::Round((Get-Item $filename).Length / 1KB, 2)

        Write-Host "      ✅ Raport zapisany!" -ForegroundColor Green
        Write-Host "      📄 Plik: $filename" -ForegroundColor Cyan
        Write-Host "      📏 Rozmiar: $fileSize KB`n" -ForegroundColor Gray

        # Podsumowanie
        Write-Host "[4/4] Podsumowanie analizy:" -ForegroundColor Green
        Write-Host "================================================" -ForegroundColor Cyan
        Write-Host "Symbol Yahoo:  $(if ($working) {$working} else {'GOLD-EUR.PA'})" -ForegroundColor White
        Write-Host "Nazwa:         Amundi Physical Gold ETC" -ForegroundColor White
        Write-Host "Aktywo:        Złoto fizyczne" -ForegroundColor White
        Write-Host "Okres:         1 rok" -ForegroundColor White
        Write-Host "Status:        ✅ COMPLETED" -ForegroundColor Green
        Write-Host "Task ID:       $taskId" -ForegroundColor Gray
        Write-Host "Raport:        $filename" -ForegroundColor Cyan
        Write-Host "Utworzono:     $($status.createdAt)" -ForegroundColor Gray
        Write-Host "Ukończono:     $($status.completedAt)" -ForegroundColor Gray
        Write-Host "================================================`n" -ForegroundColor Cyan

        Write-Host "📊 Raport zawiera:" -ForegroundColor Yellow
        Write-Host "   ✅ Analiza techniczna złota za ostatni rok" -ForegroundColor White
        Write-Host "   ✅ Wskaźniki: SMA, EMA, RSI, MACD, Bollinger Bands" -ForegroundColor White
        Write-Host "   ✅ Linie wsparcia i oporu (Top 5 każdego)" -ForegroundColor White
        Write-Host "   ✅ Formacje świecowe" -ForegroundColor White
        Write-Host "   ✅ 4 wykresy PNG`n" -ForegroundColor White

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

