# Instrukcja uruchomienia i testowania ETF Technical Analysis Service

## ⚠️ WAŻNE: Aplikacja musi być uruchomiona przed testowaniem!

## Krok 1: Uruchom aplikację

### Opcja A: Użyj pliku RUN-APP.bat (ZALECANE)
1. Kliknij dwukrotnie na plik: **RUN-APP.bat**
2. Poczekaj ~60 sekund aż aplikacja się uruchomi
3. Szukaj komunikatu: "Started Demo2ApplicationKt"
4. **NIE ZAMYKAJ** tego okna!

### Opcja B: Uruchom z PowerShell
```powershell
cd C:\Users\marek\IdeaProjects\demo2
.\gradlew bootRun
```

## Krok 2: Sprawdź czy aplikacja działa

Otwórz w przeglądarce:
```
http://localhost:8080/swagger-ui/index.html
```

Jeśli widzisz interfejs Swagger UI - aplikacja działa! ✅

## Krok 3: Przetestuj z symbolem SPY

### Opcja A: Użyj skryptu testowego (ZALECANE)
```powershell
cd C:\Users\marek\IdeaProjects\demo2
.\test-spy.ps1
```

Skrypt automatycznie:
- Sprawdzi czy aplikacja działa
- Rozpocznie analizę dla SPY (1 rok)
- Będzie monitorował postęp
- Pobierze raport HTML
- Zapyta czy otworzyć w przeglądarce

### Opcja B: Użyj Swagger UI
1. Otwórz: http://localhost:8080/swagger-ui/index.html
2. Rozwiń **Analysis**
3. Kliknij **POST /api/analysis/start**
4. Kliknij **Try it out**
5. Wpisz:
   - symbol: **SPY**
   - period: **1**
6. Kliknij **Execute**
7. Skopiuj **taskId** z odpowiedzi
8. Użyj **GET /api/analysis/status/{taskId}** aby sprawdzić status
9. Gdy status = COMPLETED, użyj **GET /api/analysis/result/{taskId}**

### Opcja C: Ręcznie przez PowerShell
```powershell
# 1. Rozpocznij analizę
$response = Invoke-RestMethod -Uri "http://localhost:8080/api/analysis/start?symbol=SPY&period=1" -Method POST
$taskId = $response.taskId
Write-Host "Task ID: $taskId"

# 2. Sprawdź status (powtarzaj co kilka sekund)
Invoke-RestMethod -Uri "http://localhost:8080/api/analysis/status/$taskId"

# 3. Pobierz raport gdy status=COMPLETED
$html = Invoke-RestMethod -Uri "http://localhost:8080/api/analysis/result/$taskId"
$html | Out-File -FilePath "raport_SPY.html" -Encoding UTF8
Start-Process "raport_SPY.html"
```

## 📊 Przykład pełnego testu

```powershell
# Upewnij się że jesteś w katalogu projektu
cd C:\Users\marek\IdeaProjects\demo2

# Uruchom test
.\test-spy.ps1

# Zobaczysz:
# ================================================
#   ETF Technical Analysis - Test API
# ================================================
# 
# 1️⃣ Sprawdzam czy aplikacja jest uruchomiona...
#    ✅ Aplikacja działa!
#    📍 Swagger UI: http://localhost:8080/swagger-ui/index.html
# 
# 2️⃣ Rozpoczynam analizę dla SPY (1 rok)...
#    ✅ Analiza rozpoczęta!
#    📋 Task ID: 123e4567-e89b-12d3-a456-426614174000
# 
# 3️⃣ Monitoruję postęp analizy...
#    ⏳ Status: PENDING (próba 1/30)
#    🔄 Status: IN_PROGRESS (próba 2/30)
#    ✅ Status: COMPLETED (próba 3/30)
# 
# 4️⃣ Pobieram raport HTML...
#    ✅ Raport zapisany: raport_SPY_20251206_123456.html
#    📏 Rozmiar: 1234.56 KB
# 
# ================================================
# ✨ Test zakończony sukcesem!
# 
# 📄 Raport HTML: raport_SPY_20251206_123456.html
# 🌐 Lub otwórz w przeglądarce:
#    http://localhost:8080/api/analysis/result/123e4567-e89b-12d3-a456-426614174000
# ================================================
```

## 🐛 Rozwiązywanie problemów

### Problem: "Aplikacja nie odpowiada"
**Rozwiązanie:**
1. Sprawdź czy okno z aplikacją jest otwarte
2. Poszukaj komunikatu "Started Demo2ApplicationKt" w logach
3. Sprawdź czy port 8080 nie jest zajęty:
   ```powershell
   netstat -ano | Select-String ":8080"
   ```
4. Jeśli port zajęty, zamknij proces lub zmień port w application.properties

### Problem: "Rate limit exceeded"
**Rozwiązanie:**
- Yahoo Finance API ma limit 1000 requestów/godzinę
- Poczekaj ~1 godzinę lub użyj innego symbolu
- Dane są cache'owane przez 1h - powtórne zapytanie o ten sam symbol użyje cache

### Problem: "Symbol not found"
**Rozwiązanie:**
- Sprawdź czy symbol jest poprawny (np. SPY, QQQ, VTI)
- Używaj symboli (tickerów), nie ISIN
- Symbol musi być uppercase

### Problem: Aplikacja uruchamia się długo
**To normalne:**
- Pierwsze uruchomienie: 30-60 sekund
- Gradle pobiera zależności przy pierwszym uruchomieniu
- Java JVM potrzebuje czasu na rozgrzanie

## 📝 Przydatne komendy

### Sprawdź czy aplikacja działa
```powershell
Invoke-WebRequest -Uri "http://localhost:8080/swagger-ui/index.html" -UseBasicParsing
```

### Zabij proces Java (jeśli coś poszło nie tak)
```powershell
Get-Process | Where-Object {$_.ProcessName -like "*java*"} | Stop-Process -Force
```

### Zobacz logi aplikacji
Jeśli uruchomiłeś przez RUN-APP.bat - logi są widoczne w oknie CMD

## 🎯 Mapowanie ISIN → Symbol

| ISIN | Symbol | Nazwa |
|------|--------|-------|
| IE00BMVB5R75 | **SPY** | S&P 500 ETF |
| US46090E1038 | **QQQ** | Nasdaq 100 ETF |
| US4642872349 | **IWM** | Russell 2000 ETF |
| US9229087690 | **VTI** | Total Stock Market ETF |

## 📚 Pełna dokumentacja

Zobacz plik: **README.md**

---

## ✨ Szybki start (3 kroki)

```powershell
# 1. Uruchom aplikację (dwukrotne kliknięcie)
# RUN-APP.bat

# 2. Poczekaj 60 sekund

# 3. Uruchom test
cd C:\Users\marek\IdeaProjects\demo2
.\test-spy.ps1
```

**Gotowe!** Raport zostanie automatycznie pobrany i zapisany jako HTML. 🎉

