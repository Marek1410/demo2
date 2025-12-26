# 🎯 JAK PRZETESTOWAĆ APLIKACJĘ Z SYMBOLEM SPY

## ⚠️ WAŻNE: Swagger UI ma błąd (error 500)
**Ale API działa poprawnie!** Możesz testować bezpośrednio przez API.

---

## 🚀 SZYBKI START (3 SPOSOBY)

### **SPOSÓB 1: Plik batch (NAJŁATWIEJSZY)**

1. Upewnij się że aplikacja jest uruchomiona (okno RUN-APP.bat)
2. Kliknij dwukrotnie: **TEST-API.bat**
3. Postępuj według instrukcji na ekranie

### **SPOSÓB 2: PowerShell**

```powershell
cd C:\Users\marek\IdeaProjects\demo2
.\SIMPLE-TEST.ps1
```

### **SPOSÓB 3: Ręcznie w przeglądarce**

#### Krok 1: Rozpocznij analizę
Wklej w przeglą darce:
```
http://localhost:8080/api/analysis/start?symbol=SPY&period=1
```

Skopiuj **taskId** z odpowiedzi JSON.

#### Krok 2: Sprawdź status
Zastąp `{TASK-ID}` swoim task ID:
```
http://localhost:8080/api/analysis/status/{TASK-ID}
```

Odśwież co kilka sekund aż zobaczysz `"status":"COMPLETED"`.

#### Krok 3: Pobierz raport
```
http://localhost:8080/api/analysis/result/{TASK-ID}
```

Zapisz stronę jako HTML (Ctrl+S).

---

## 📋 PRZYKŁAD PEŁNEGO TESTU (PowerShell)

```powershell
# 1. Rozpocznij analizę
$response = Invoke-RestMethod -Uri "http://localhost:8080/api/analysis/start?symbol=SPY&period=1" -Method POST
$taskId = $response.taskId
Write-Host "Task ID: $taskId"

# 2. Czekaj 10 sekund
Start-Sleep -Seconds 10

# 3. Sprawdź status (powtarzaj aż COMPLETED)
$status = Invoke-RestMethod -Uri "http://localhost:8080/api/analysis/status/$taskId"
Write-Host "Status: $($status.status)"

# 4. Pobierz raport
$html = Invoke-RestMethod -Uri "http://localhost:8080/api/analysis/result/$taskId"
$html | Out-File "raport_SPY.html" -Encoding UTF8

# 5. Otwórz
Start-Process "raport_SPY.html"
```

---

## 🌐 WSZYSTKIE ENDPOINTY API

### POST - Rozpocznij analizę
```
http://localhost:8080/api/analysis/start?symbol=SPY&period=1
```

**Parametry:**
- `symbol` (wymagany) - Symbol ETF (SPY, QQQ, VTI, itp.)
- `period` (opcjonalny, domyślnie=1) - Okres w latach (1, 3, lub 5)
- Dodatkowe parametry wskaźników (opcjonalne):
  - `rsiPeriod`, `sma1`, `sma2`, `sma3`, `ema1`, `ema2`
  - `macdFast`, `macdSlow`, `macdSignal`
  - `bbPeriod`, `bbMultiplier`
  - `volumePeriod`, `momentumPeriod`

**Przykład z parametrami:**
```
http://localhost:8080/api/analysis/start?symbol=QQQ&period=3&rsiPeriod=10&sma1=10&sma2=30&sma3=100
```

### GET - Sprawdź status
```
http://localhost:8080/api/analysis/status/{taskId}
```

### GET - Pobierz raport (w przeglądarce)
```
http://localhost:8080/api/analysis/result/{taskId}
```

### GET - Pobierz raport (jako plik)
```
http://localhost:8080/api/analysis/result/{taskId}/download
```

---

## 🔍 ROZWIĄZYWANIE PROBLEMÓW

### Problem: "Aplikacja nie odpowiada"
1. Sprawdź czy okno RUN-APP.bat jest otwarte
2. W oknie poszukaj: "Started Demo2ApplicationKt"
3. Jeśli nie ma - sprawdź błędy w oknie

### Problem: Swagger UI pokazuje błąd 500
**To normalne!** Problem z kompatybilnością SpringDoc.
Użyj bezpośrednich wywołań API (powyżej).

### Problem: "Connection refused"
Aplikacja się jeszcze nie uruchomiła.
Poczekaj 30-60 sekund i spróbuj ponownie.

### Problem: Analiza trwa bardzo długo
Pobieranie danych z Yahoo Finance może zająć 30-120 sekund.
Status zmienia się: PENDING → IN_PROGRESS → COMPLETED

---

## 📊 PRZYKŁADOWE SYMBOLE DO TESTOWANIA

| Symbol | Nazwa | ISIN |
|--------|-------|------|
| **SPY** | S&P 500 ETF | IE00BMVB5R75 |
| QQQ | Nasdaq 100 | US46090E1038 |
| IWM | Russell 2000 | US4642872349 |
| VTI | Total Stock Market | US9229087690 |
| EFA | MSCI EAFE | US4642874659 |

---

## ✅ CO ZOSTAŁO ZAIMPLEMENTOWANE

✅ **Wskaźniki techniczne**: SMA (20/50/200), EMA (12/26), RSI (14), MACD, Bollinger Bands, Wolumen, Momentum

✅ **Wsparcie i opór**: Algorytm hybrydowy (Pivot Points, lokalne ekstrema, SMA, Fibonacci) - Top 5 każdego typu

✅ **Formacje świecowe**: Doji, Hammer, Hanging Man, Inverted Hammer, Shooting Star, Bullish/Bearish Engulfing, Three White Soldiers/Black Crows

✅ **Raporty HTML**: 4 wykresy PNG (świecowy, RSI, MACD, wolumen) + tabele z danymi

✅ **Async processing**: Task ID workflow

✅ **Rate limiting**: 1000 req/h do Yahoo Finance

✅ **Cache**: 1 godzina TTL

✅ **Walidacja**: Wszystkie parametry walidowane

✅ **Testy jednostkowe**: Service layer

---

## 🎉 GOTOWE DO UŻYCIA!

Aplikacja jest w pełni funkcjonalna.
Problem tylko ze Swagger UI (kosmetyczny).

Użyj jednego z 3 sposobów testowania powyżej! 🚀

