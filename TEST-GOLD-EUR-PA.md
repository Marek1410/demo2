# 🥇 TEST: AMUNDI PHYSICAL GOLD ETC

## 📋 Informacje

**Symbol:** GOLD-EUR.PA  
**Nazwa:** Amundi Physical Gold ETC  
**Rynek:** Euronext Paris  
**Typ:** ETC (Exchange Traded Commodity)  
**Aktywo bazowe:** Złoto fizyczne  
**Waluta:** EUR  

---

## 🚀 Jak uruchomić test

### Metoda 1: Skrypt automatyczny
```powershell
cd C:\Users\marek\IdeaProjects\demo2
.\TEST-GOLD-EUR-PA.ps1
```

Skrypt automatycznie:
- ✅ Próbuje GOLD-EUR.PA
- ✅ Jeśli nie działa - testuje alternatywy (GOLD.PA, GLD, SGLD.L)
- ✅ Monitoruje postęp
- ✅ Pobiera i zapisuje raport HTML

### Metoda 2: Bezpośrednio przez API
```powershell
# Test GOLD-EUR.PA
$r = Invoke-RestMethod -Uri "http://localhost:8080/api/analysis/start?symbol=GOLD-EUR.PA&period=1" -Method POST

# Sprawdź status
Start-Sleep -Seconds 20
Invoke-RestMethod -Uri "http://localhost:8080/api/analysis/status/$($r.taskId)"

# Pobierz raport gdy COMPLETED
$html = Invoke-RestMethod -Uri "http://localhost:8080/api/analysis/result/$($r.taskId)"
$html | Out-File "raport_gold.html" -Encoding UTF8
Start-Process "raport_gold.html"
```

### Metoda 3: Swagger UI
```
http://localhost:8080/swagger-ui/index.html
```
- POST /api/analysis/start
- symbol: **GOLD-EUR.PA**
- period: **1**

---

## ⚠️ UWAGA: Możliwe problemy

### Yahoo Finance może nie mieć danych dla GOLD-EUR.PA

**Powód:**
- ETC są rzadziej dostępne niż ETF-y w Yahoo Finance API
- Format symbolu może być inny
- Euronext Paris ma ograniczoną reprezentację w Yahoo Finance

### Alternatywne symbole dla złota:

#### Opcja 1: Bez EUR w symbolu
```
GOLD.PA - Amundi Physical Gold (Euronext Paris)
```

#### Opcja 2: Amerykańskie (najbardziej niezawodne)
```
GLD - SPDR Gold Trust (USD, NYSE)
```

#### Opcja 3: Brytyjskie
```
SGLD.L - WisdomTree Physical Gold (GBP, LSE)
PHAU.L - WisdomTree Physical Gold (USD, LSE)
```

#### Opcja 4: Futures
```
GC=F - Gold Futures (CME)
```

---

## 📊 Co zostanie przeanalizowane

Jeśli symbol działa, raport będzie zawierał:

### Wskaźniki techniczne:
- ✅ SMA 20, 50, 200
- ✅ EMA 12, 26
- ✅ RSI 14
- ✅ MACD 12/26/9
- ✅ Bollinger Bands
- ✅ Wolumen i Momentum

### Linie wsparcia i oporu:
- ✅ Top 5 poziomów wsparcia
- ✅ Top 5 poziomów oporu
- ✅ Fibonacci retracements
- ✅ Pivot Points
- ✅ Lokalne ekstrema

### Formacje świecowe:
- ✅ Doji, Hammer, Hanging Man
- ✅ Inverted Hammer, Shooting Star
- ✅ Bullish/Bearish Engulfing
- ✅ Three White Soldiers/Black Crows

### Wykresy (4 sztuki):
1. Główny wykres świecowy (1200x600)
2. Wykres RSI (1200x300)
3. Wykres MACD (1200x300)
4. Wykres wolumenu (1200x300)

---

## 🎯 Charakterystyka analizy złota

### Specyfika commodity ETC:
- **Trend:** Złoto może mieć długoterminowe trendy
- **Zmienność:** Umiarkowana w porównaniu do akcji
- **Wolumen:** Może być niższy niż popularnych ETF-ów
- **Wskaźniki:** RSI i MACD działają dobrze dla złota
- **Wsparcie/Opór:** Silne poziomy psychologiczne (okrągłe liczby)

### Typowe zachowanie złota:
- Negative correlation z USD
- Safe haven asset (ucieczka w kryzysach)
- Reakcja na inflację i stopy procentowe
- Sezonowość (wzrost pod koniec roku w Indiach/Chinach)

---

## 📝 Oczekiwany wynik

### Jeśli GOLD-EUR.PA działa:
```
✅ Task ID: [uuid]
✅ Status: COMPLETED
✅ Raport: raport_AmundiGold_GOLD-EUR.PA_[timestamp].html
```

### Jeśli nie działa:
```
⚠️ Symbol not found: GOLD-EUR.PA
🔍 Próba alternatyw...
   - GOLD.PA
   - GLD
   - SGLD.L
```

Skrypt automatycznie wybierze pierwszy działający symbol.

---

## 🎯 Rekomendacja

### Dla testowania aplikacji:
**Użyj GLD** (amerykański SPDR Gold Trust):
- ✅ Zawsze działa w Yahoo Finance
- ✅ Wysoką płynność
- ✅ Długą historię (2004+)
- ✅ USD (standardowa waluta)

### Dla europejskiego inwestora:
**Spróbuj GOLD.PA** lub **SGLD.L**:
- Lokalny rynek (EUR/GBP)
- Dostępne na europejskich giełdach
- Mogą działać lepiej niż GOLD-EUR.PA

---

## 🛠️ Troubleshooting

### Problem: "Symbol not found: GOLD-EUR.PA"
**Rozwiązanie:** Użyj alternatywnego symbolu:
```powershell
# Spróbuj bez EUR
Invoke-RestMethod -Uri "http://localhost:8080/api/analysis/start?symbol=GOLD.PA&period=1" -Method POST

# Lub amerykański
Invoke-RestMethod -Uri "http://localhost:8080/api/analysis/start?symbol=GLD&period=1" -Method POST
```

### Problem: Analiza trwa bardzo długo
**Możliwe przyczyny:**
- Wolne połączenie z Yahoo Finance
- Duża ilość danych historycznych
- Rate limiting

**Rozwiązanie:** Poczekaj do 2 minut (skrypt ma timeout)

---

## ✅ Status testu

**Test uruchomiony:** Tak ✅  
**Okno PowerShell:** Otwarte  
**Skrypt:** TEST-GOLD-EUR-PA.ps1  

### Co się dzieje w oknie:
1. Test próbuje GOLD-EUR.PA
2. Jeśli nie działa - automatycznie testuje alternatywy
3. Monitoruje postęp co 5 sekund
4. Pobiera raport gdy gotowy
5. Otwiera w przeglądarce

---

## 📚 Dokumentacja

**Główny dokument:** README.md  
**Ten test:** TEST-GOLD-EUR-PA.md  
**Skrypt:** TEST-GOLD-EUR-PA.ps1  
**Tabela symboli:** TABELA-ISIN-SYMBOL.md  

---

## 🎉 Podsumowanie

Test dla **AMUNDI PHYSICAL GOLD ETC** został uruchomiony!

**Symbol do przetestowania:** GOLD-EUR.PA  
**Alternatywy:** GOLD.PA, GLD, SGLD.L, PHAU.L  
**Skrypt:** Automatyczne próbowanie symboli  
**Status:** ⏳ W trakcie testowania...  

Sprawdź okno PowerShell aby zobaczyć wynik! 🥇

---

**Data testu:** 2025-12-06  
**Aplikacja:** ETF Technical Analysis Service  
**Status aplikacji:** ✅ Uruchomiona i działająca

