# ETF Technical Analysis - Test Script
# Przykładowy skrypt do testowania API

param(
    [Parameter(Mandatory=$false)]
    [string]$Symbol = "SPY",

    [Parameter(Mandatory=$false)]
    [ValidateSet(1,3,5)]
    [int]$Period = 1,

    [Parameter(Mandatory=$false)]
    [string]$BaseUrl = "http://localhost:8080"
)

Write-Host "================================================" -ForegroundColor Cyan
Write-Host "  ETF Technical Analysis Service" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""

# Funkcja do sprawdzenia czy serwer działa
function Test-Server {
    try {
        $response = Invoke-WebRequest -Uri "$BaseUrl/api-docs" -Method GET -TimeoutSec 5 -UseBasicParsing
        return $true
    } catch {
        return $false
    }
}

# Sprawdź czy serwer działa
Write-Host "🔍 Sprawdzam połączenie z serwerem..." -ForegroundColor Yellow
if (-not (Test-Server)) {
    Write-Host "❌ Serwer nie odpowiada na $BaseUrl" -ForegroundColor Red
    Write-Host "   Upewnij się, że aplikacja jest uruchomiona: ./gradlew bootRun" -ForegroundColor Yellow
    exit 1
}
Write-Host "✅ Serwer działa" -ForegroundColor Green
Write-Host ""

# 1. Rozpocznij analizę
Write-Host "🚀 Rozpoczynam analizę dla $Symbol (okres: $Period lat)..." -ForegroundColor Green
try {
    $response = Invoke-RestMethod -Uri "$BaseUrl/api/analysis/start?symbol=$Symbol&period=$Period" -Method POST
    $taskId = $response.taskId
    Write-Host "📋 Task ID: $taskId" -ForegroundColor Cyan
    Write-Host "📊 Status: $($response.status)" -ForegroundColor Cyan
} catch {
    Write-Host "❌ Błąd podczas rozpoczynania analizy:" -ForegroundColor Red
    Write-Host $_.Exception.Message -ForegroundColor Red
    exit 1
}

Write-Host ""

# 2. Monitoruj status
Write-Host "⏳ Monitoruję postęp analizy..." -ForegroundColor Yellow
$attempts = 0
$maxAttempts = 60  # Maksymalnie 3 minuty (60 * 3 sekundy)

do {
    Start-Sleep -Seconds 3
    $attempts++

    try {
        $status = Invoke-RestMethod -Uri "$BaseUrl/api/analysis/status/$taskId" -Method GET

        $statusEmoji = switch ($status.status) {
            "PENDING" { "⏳" }
            "IN_PROGRESS" { "🔄" }
            "COMPLETED" { "✅" }
            "FAILED" { "❌" }
            default { "❓" }
        }

        Write-Host "$statusEmoji Status: $($status.status) (próba $attempts/$maxAttempts)" -ForegroundColor Yellow

        if ($status.status -eq "COMPLETED" -or $status.status -eq "FAILED") {
            break
        }

        if ($attempts -ge $maxAttempts) {
            Write-Host "⚠️  Przekroczono limit czasu oczekiwania" -ForegroundColor Yellow
            Write-Host "   Możesz sprawdzić status później używając: GET $BaseUrl/api/analysis/status/$taskId" -ForegroundColor Gray
            exit 1
        }

    } catch {
        Write-Host "❌ Błąd podczas sprawdzania statusu: $($_.Exception.Message)" -ForegroundColor Red
        exit 1
    }

} while ($true)

Write-Host ""

# 3. Pobierz raport jeśli zakończono
if ($status.status -eq "COMPLETED") {
    Write-Host "✅ Analiza zakończona pomyślnie!" -ForegroundColor Green
    Write-Host "📅 Utworzono: $($status.createdAt)" -ForegroundColor Gray
    Write-Host "📅 Ukończono: $($status.completedAt)" -ForegroundColor Gray
    Write-Host ""

    Write-Host "💾 Pobieram raport HTML..." -ForegroundColor Green
    try {
        $html = Invoke-RestMethod -Uri "$BaseUrl/api/analysis/result/$taskId" -Method GET

        # Zapisz raport
        $timestamp = Get-Date -Format "yyyyMMdd_HHmmss"
        $filename = "raport_${Symbol}_${Period}y_${timestamp}.html"
        $html | Out-File -FilePath $filename -Encoding UTF8

        Write-Host "✅ Raport zapisany: $filename" -ForegroundColor Green
        Write-Host "📏 Rozmiar: $([math]::Round((Get-Item $filename).Length / 1KB, 2)) KB" -ForegroundColor Gray
        Write-Host ""

        # Pokaż statystyki z raportu
        Write-Host "================================================" -ForegroundColor Cyan
        Write-Host "  Podsumowanie analizy" -ForegroundColor Cyan
        Write-Host "================================================" -ForegroundColor Cyan
        Write-Host "Symbol:        $Symbol" -ForegroundColor White
        Write-Host "Okres:         $Period lat" -ForegroundColor White
        Write-Host "Raport:        $filename" -ForegroundColor White
        Write-Host ""

        # Zapytaj czy otworzyć
        $open = Read-Host "Czy otworzyć raport w przeglądarce? (T/N)"
        if ($open -eq "T" -or $open -eq "t" -or $open -eq "y" -or $open -eq "Y") {
            Write-Host "🌐 Otwieranie w przeglądarce..." -ForegroundColor Cyan
            Start-Process $filename
        }

        Write-Host ""
        Write-Host "================================================" -ForegroundColor Cyan
        Write-Host "Możesz też otworzyć raport bezpośrednio w przeglądarce:" -ForegroundColor Gray
        Write-Host "$BaseUrl/api/analysis/result/$taskId" -ForegroundColor Cyan
        Write-Host ""
        Write-Host "Lub pobrać jako plik:" -ForegroundColor Gray
        Write-Host "$BaseUrl/api/analysis/result/$taskId/download" -ForegroundColor Cyan
        Write-Host "================================================" -ForegroundColor Cyan

    } catch {
        Write-Host "❌ Błąd podczas pobierania raportu: $($_.Exception.Message)" -ForegroundColor Red
        exit 1
    }

} elseif ($status.status -eq "FAILED") {
    Write-Host "❌ Analiza nie powiodła się!" -ForegroundColor Red
    Write-Host "Błąd: $($status.error)" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "✨ Gotowe!" -ForegroundColor Green

