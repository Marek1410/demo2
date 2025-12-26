# ETF Technical Analysis Service - Instrukcja użycia

## Uruchomienie aplikacji

### Sposób 1: Plik batch (zalecany)
Kliknij dwukrotnie na plik:
```
RUN-APP.bat
```

### Sposób 2: Gradle
```bash
./gradlew bootRun
```

Aplikacja uruchomi się na: `http://localhost:8080`

**Swagger UI dostępny pod:** `http://localhost:8080/swagger-ui/index.html`

### Test Swagger UI
Po uruchomieniu aplikacji możesz przetestować czy Swagger działa:
```powershell
.\TEST-SWAGGER.ps1
```

---

## Przykład użycia API

### Krok 1: Rozpoczęcie analizy

**Endpoint:** `POST /api/analysis/start`

#### Przykład dla SPY (SPDR S&P 500 ETF, ISIN: IE00BMVB5R75)

**PowerShell:**
```powershell
$response = Invoke-RestMethod -Uri "http://localhost:8080/api/analysis/start?symbol=SPY&period=1" -Method POST
$taskId = $response.taskId
Write-Host "Task ID: $taskId"
```

**Curl (Windows):**
```bash
curl -X POST "http://localhost:8080/api/analysis/start?symbol=SPY&period=1"
```

**Curl (Linux/Mac):**
```bash
curl -X POST 'http://localhost:8080/api/analysis/start?symbol=SPY&period=1'
```

**Odpowiedź:**
```json
{
  "taskId": "123e4567-e89b-12d3-a456-426614174000",
  "status": "PENDING",
  "message": "Analysis started. Use /api/analysis/status/{taskId} to check progress."
}
```

---

### Krok 2: Sprawdzenie statusu zadania

**Endpoint:** `GET /api/analysis/status/{taskId}`

**PowerShell:**
```powershell
# Użyj taskId z poprzedniego kroku
$status = Invoke-RestMethod -Uri "http://localhost:8080/api/analysis/status/$taskId" -Method GET
$status | ConvertTo-Json
```

**Curl:**
```bash
curl "http://localhost:8080/api/analysis/status/123e4567-e89b-12d3-a456-426614174000"
```

**Odpowiedź (w trakcie):**
```json
{
  "taskId": "123e4567-e89b-12d3-a456-426614174000",
  "symbol": "SPY",
  "period": 1,
  "status": "IN_PROGRESS",
  "createdAt": "2025-12-06T10:30:00"
}
```

**Odpowiedź (ukończone):**
```json
{
  "taskId": "123e4567-e89b-12d3-a456-426614174000",
  "symbol": "SPY",
  "period": 1,
  "status": "COMPLETED",
  "createdAt": "2025-12-06T10:30:00",
  "completedAt": "2025-12-06T10:32:15"
}
```

---

### Krok 3: Pobranie raportu HTML

#### A) Wyświetlenie w przeglądarce

**Po prostu otwórz URL w przeglądarce:**
```
http://localhost:8080/api/analysis/result/{taskId}
```

#### B) Pobranie jako plik

**Otwórz w przeglądarce:**
```
http://localhost:8080/api/analysis/result/{taskId}/download
```

#### C) Pobranie przez PowerShell

**PowerShell:**
```powershell
# Pobranie i wyświetlenie
$html = Invoke-RestMethod -Uri "http://localhost:8080/api/analysis/result/$taskId" -Method GET
$html | Out-File -FilePath "raport_SPY.html" -Encoding UTF8

# Otwarcie w przeglądarce
Start-Process "raport_SPY.html"
```

#### D) Pobranie przez Curl

**Curl:**
```bash
curl "http://localhost:8080/api/analysis/result/123e4567-e89b-12d3-a456-426614174000" -o raport_SPY.html
```

---

## Kompletny przykład - PowerShell

```powershell
# 1. Rozpocznij analizę
Write-Host "🚀 Rozpoczynam analizę dla SPY..." -ForegroundColor Green
$response = Invoke-RestMethod -Uri "http://localhost:8080/api/analysis/start?symbol=SPY&period=1" -Method POST
$taskId = $response.taskId
Write-Host "📋 Task ID: $taskId" -ForegroundColor Cyan

# 2. Pętla sprawdzania statusu
Write-Host "`n⏳ Sprawdzam status..." -ForegroundColor Yellow
do {
    Start-Sleep -Seconds 3
    $status = Invoke-RestMethod -Uri "http://localhost:8080/api/analysis/status/$taskId" -Method GET
    Write-Host "Status: $($status.status)" -ForegroundColor Yellow
} while ($status.status -ne "COMPLETED" -and $status.status -ne "FAILED")

# 3. Pobierz raport
if ($status.status -eq "COMPLETED") {
    Write-Host "`n✅ Analiza zakończona! Pobieram raport..." -ForegroundColor Green
    $html = Invoke-RestMethod -Uri "http://localhost:8080/api/analysis/result/$taskId" -Method GET
    $filename = "raport_SPY_$(Get-Date -Format 'yyyyMMdd_HHmmss').html"
    $html | Out-File -FilePath $filename -Encoding UTF8
    Write-Host "💾 Raport zapisany: $filename" -ForegroundColor Green
    Write-Host "🌐 Otwieranie w przeglądarce..." -ForegroundColor Cyan
    Start-Process $filename
} else {
    Write-Host "`n❌ Analiza nie powiodła się: $($status.error)" -ForegroundColor Red
}
```

---

## Parametry zaawansowane

Możesz dostosować parametry wskaźników technicznych:

```powershell
$params = @{
    symbol = "SPY"
    period = 3
    rsiPeriod = 14
    sma1 = 20
    sma2 = 50
    sma3 = 200
    ema1 = 12
    ema2 = 26
    macdFast = 12
    macdSlow = 26
    macdSignal = 9
    bbPeriod = 20
    bbMultiplier = 2.0
    volumePeriod = 20
    momentumPeriod = 10
}

$queryString = ($params.GetEnumerator() | ForEach-Object { "$($_.Key)=$($_.Value)" }) -join "&"
$response = Invoke-RestMethod -Uri "http://localhost:8080/api/analysis/start?$queryString" -Method POST
```

---

## Popularne ETF-y (przykładowe symbole)

| Symbol | Nazwa | ISIN (przykładowy) |
|--------|-------|-------------------|
### ⚠️ UWAGA: KOREKTA MAPOWANIA ISIN!

**Błąd w pierwotnej dokumentacji został poprawiony!**  
Zobacz: `KOREKTA-IE00BMVB5R75.md` i `TABELA-ISIN-SYMBOL.md`

| Symbol | Nazwa | ISIN | Status |
|--------|-------|------|--------|
| **SPY** | **SPDR S&P 500 ETF** | **US78462F1030** | ✅ Działa |
| **V80A.AS** | **Vanguard LifeStrategy 80% UCITS** | **IE00BMVB5R75** | ✅ Działa (Amsterdam) |
| **GOLD.AS** | **Amundi Physical Gold ETC (EUR)** | **FR0013416716** | ✅ Działa (Amsterdam) |
| **GLD** | **SPDR Gold Trust (złoto USD)** | US78463V1070 | ✅ Działa (NYSE) |
| QQQ | Invesco QQQ Trust | US46090E1038 | ✅ Działa |
| VTI | Vanguard Total Stock Market | US9229087690 | ✅ Działa |
| IWM | iShares Russell 2000 | US4642872349 | ✅ Działa |
| VUSA.L | Vanguard S&P 500 UCITS (EUR) | IE00B3XXRP09 | ✅ Działa |
| VWRL.L | Vanguard FTSE All-World UCITS | IE00BK5BQT80 | ✅ Działa |

### Testy dostępne:

**Dla Vanguard LifeStrategy 80% (IE00BMVB5R75):**
```powershell
# Symbol: V80A.AS (Amsterdam Stock Exchange)
Invoke-RestMethod -Uri "http://localhost:8080/api/analysis/start?symbol=V80A.AS&period=1" -Method POST
```
✅ **DZIAŁA!** Symbol **V80A.AS** (Amsterdam) jest prawidłowy!  
~~V80A.L (London) nie działa~~ → Użyj **V80A.AS** (Amsterdam)

**Test automatyczny:**
```powershell
.\TEST-VANGUARD-V80A.ps1  # Teraz będzie testować V80A.AS
```

**Dla SPY (US78462F1030):**
```powershell
.\SIMPLE-TEST.ps1  # lub
.\TEST-API.bat
```

**Pełna tabela:** Zobacz `TABELA-ISIN-SYMBOL.md`

---

## Obsługa błędów

### Błąd 404 - Symbol nie znaleziony
```json
{
  "error": "Symbol not found",
  "message": "Symbol not found: INVALID",
  "status": 404
}
```

### Błąd 400 - Nieprawidłowy symbol
```json
{
  "error": "Invalid symbol format",
  "message": "Invalid symbol format: @INVALID",
  "status": 400
}
```

### Błąd 429 - Przekroczony limit zapytań
```json
{
  "error": "Rate limit exceeded",
  "message": "Rate limit exceeded. Retry after 3600 seconds",
  "retryAfter": 3600,
  "status": 429
}
```

### Status 425 - Analiza w trakcie
```
Analysis is still in progress. Current status: IN_PROGRESS
```

---

## Testowanie z Swagger UI ✅ DZIAŁA!

**Swagger UI został naprawiony i jest w pełni funkcjonalny!**

1. Otwórz: **`http://localhost:8080/swagger-ui/index.html`** (POPRAWNY URL!)
2. Rozwiń sekcję **Analysis**
3. Kliknij **POST /api/analysis/start**
4. Kliknij **Try it out**
5. Wprowadź parametry (np. symbol: SPY, period: 1)
6. Kliknij **Execute**
7. Skopiuj `taskId` z odpowiedzi
8. Użyj **GET /api/analysis/status/{taskId}** do sprawdzenia statusu
9. Użyj **GET /api/analysis/result/{taskId}** do pobrania raportu

**Szczegóły naprawy:** Zobacz plik `SWAGGER-WLACZONY.md`

---

## Rate Limiting

- Limit: **1000 zapytań do Yahoo Finance API na godzinę**
- Cache: Dane są cache'owane przez **1 godzinę**
- Jeśli przekroczysz limit, otrzymasz błąd 429 z informacją kiedy spróbować ponownie

---

## Zarządzanie zadaniami

- Zadania są przechowywane w pamięci
- Automatyczne czyszczenie zadań starszych niż **2 godziny**
- Restart aplikacji powoduje utratę historii zadań

---

## Troubleshooting

### Aplikacja nie odpowiada
```powershell
# Sprawdź czy aplikacja działa
Test-NetConnection -ComputerName localhost -Port 8080
```

### Sprawdzenie logów
Logi są wyświetlane w konsoli gdzie uruchomiłeś `gradlew bootRun`

### Restart aplikacji
Naciśnij `Ctrl+C` w terminalu i uruchom ponownie:
```bash
./gradlew bootRun
```

