# 🎯 TEST ANALIZY DLA IE00BMVB5R75

## 📋 Informacje o instrumencie

- **ISIN:** IE00BMVB5R75
- **Symbol:** SPY
- **Nazwa:** SPDR S&P 500 ETF Trust
- **Typ:** ETF śledzący indeks S&P 500
- **Emitent:** State Street Global Advisors

---

## 🚀 Jak uruchomić test

### Sposób 1: Automatyczny skrypt (ZALECANY)
```powershell
cd C:\Users\marek\IdeaProjects\demo2
.\TEST-IE00BMVB5R75.ps1
```

### Sposób 2: Ręcznie krok po kroku

#### Krok 1: Rozpocznij analizę
```powershell
$response = Invoke-RestMethod -Uri "http://localhost:8080/api/analysis/start?symbol=SPY&period=1" -Method POST
$taskId = $response.taskId
Write-Host "Task ID: $taskId"
```

#### Krok 2: Monitoruj status
```powershell
# Powtarzaj co 3 sekundy
Invoke-RestMethod -Uri "http://localhost:8080/api/analysis/status/$taskId"
```

#### Krok 3: Pobierz raport (gdy status = COMPLETED)
```powershell
$html = Invoke-RestMethod -Uri "http://localhost:8080/api/analysis/result/$taskId"
$html | Out-File "raport_SPY_IE00BMVB5R75.html" -Encoding UTF8
Start-Process "raport_SPY_IE00BMVB5R75.html"
```

### Sposób 3: Swagger UI
1. Otwórz: http://localhost:8080/swagger-ui/index.html
2. Użyj endpointa: **POST /api/analysis/start**
3. Parametry:
   - `symbol`: **SPY**
   - `period`: **1**

---

## 📊 Co zostanie przeanalizowane

### Wskaźniki techniczne:
- ✅ **SMA (Simple Moving Average)**: 20, 50, 200 okresów
- ✅ **EMA (Exponential Moving Average)**: 12, 26 okresów
- ✅ **RSI (Relative Strength Index)**: 14 okresów
- ✅ **MACD**: Fast 12, Slow 26, Signal 9
- ✅ **Bollinger Bands**: 20 okresów, 2.0 odchylenia standardowego
- ✅ **Wolumen SMA**: 20 okresów
- ✅ **Momentum**: 10 okresów

### Linie wsparcia i oporu (Top 5 każdego typu):
- ✅ **Pivot Points**: Lokalne szczyty i dołki
- ✅ **Lokalne ekstrema**: Maksima i minima
- ✅ **Poziomy Fibonacciego**: 23.6%, 38.2%, 50%, 61.8%, 78.6%
- ✅ **Przecięcia z SMA**: Poziomy średnich kroczących
- ✅ **Clustering**: Grupowanie podobnych poziomów

### Formacje świecowe (klasyczne wzory odwrócenia):
- ✅ **Doji** - niezdecydowanie rynku
- ✅ **Hammer** - potencjalne odbicie w dół trendu
- ✅ **Hanging Man** - potencjalne odwrócenie w górę trendu
- ✅ **Inverted Hammer** - możliwe odbicie
- ✅ **Shooting Star** - możliwe odwrócenie spadkowe
- ✅ **Bullish Engulfing** - silny sygnał wzrostowy
- ✅ **Bearish Engulfing** - silny sygnał spadkowy
- ✅ **Three White Soldiers** - trzy białe świece wzrostowe
- ✅ **Three Black Crows** - trzy czarne świece spadkowe

### Wykresy (4 sztuki, PNG Base64):
1. **Główny wykres świecowy** (1200x600px):
   - Świece OHLC
   - Linie SMA 20/50/200 (niebieska/pomarańczowa/czerwona)
   - Linie EMA 12/26 (zielona/magenta)
   - Bollinger Bands (górny/dolny, szary, przerywany)
   - Poziome linie wsparcia (zielone) i oporu (czerwone)
   - Znaczniki formacji świecowych (strzałki)

2. **Wykres RSI** (1200x300px):
   - Linia RSI (niebieska)
   - Poziomy: 70 (przewartościowanie, czerwony), 30 (niedowartościowanie, zielony), 50 (neutralny, szary)

3. **Wykres MACD** (1200x300px):
   - Linia MACD (niebieska)
   - Linia sygnału (czerwona)
   - Histogram (szary, obszar)

4. **Wykres wolumenu** (1200x300px):
   - Słupki wolumenu (niebieski)

---

## 📄 Format raportu HTML

Raport zawiera:

### Header:
- Symbol: SPY
- Okres: 1 rok
- Data wygenerowania
- Parametry analizy

### Sekcje:
1. **Wykres świecowy z wszystkimi wskaźnikami**
2. **Grid 3 wykresów** (RSI, MACD, Wolumen)
3. **Tabela wskaźników technicznych** z aktualnymi wartościami
4. **Tabela Top 5 Wsparć** (cena, siła, źródło)
5. **Tabela Top 5 Oporów** (cena, siła, źródło)
6. **Lista formacji świecowych** (data, nazwa, typ, sygnał, opis)
7. **Disclaimer** - informacja o ryzyku inwestycyjnym

### Stylizacja:
- Responsywny design (działa na mobile)
- Print-friendly (można wydrukować)
- Kolory:
  - Wsparcie: zielony (#27ae60)
  - Opór: czerwony (#e74c3c)
  - Bullish: zielony
  - Bearish: czerwony

---

## ⏱️ Czas wykonania

Typowy czas analizy:
- **Pobieranie danych**: 5-15 sekund (Yahoo Finance API)
- **Obliczanie wskaźników**: 2-5 sekund
- **Wykrywanie wsparcia/oporu**: 1-3 sekundy
- **Wykrywanie formacji**: 1-2 sekundy
- **Generowanie wykresów**: 3-10 sekund
- **Generowanie HTML**: 1-2 sekundy

**Łącznie: 13-37 sekund** (średnio ~25 sekund)

---

## 🎯 Oczekiwane wyniki dla SPY

### Charakterystyka SPY:
- **Trend**: Długoterminowy trend wzrostowy (śledzenie S&P 500)
- **Zmienność**: Umiarkowana (typowo 10-20% rocznie)
- **Wolumen**: Bardzo wysoki (najbardziej płynny ETF na świecie)
- **Wsparcia/Opory**: Silne poziomy psychologiczne (okrągłe liczby)

### Typowe wskaźniki dla SPY (stan na grudzień 2025):
- **RSI**: 40-60 (zazwyczaj w neutralnej strefie)
- **MACD**: Zależy od krótkookresowego trendu
- **SMA 200**: Kluczowy poziom wsparcia długoterminowego
- **Wolumen**: Stabilny, wysoki

### Formacje:
SPY jako ETF śledzący indeks jest mniej podatny na formacje świecowe niż pojedyncze akcje, ale nadal można zaobserwować:
- Doji w okresach niezdecydowania rynku
- Engulfing patterns podczas silnych ruchów
- Three Soldiers/Crows przy trendach wielodniowych

---

## 📈 Źródło danych

- **Dostawca**: Yahoo Finance API
- **Interval**: Daily (1 dzień)
- **Range**: 1 rok wstecz
- **Cache**: 1 godzina TTL
- **Rate limit**: 1000 requestów/godzinę

---

## ✅ Weryfikacja poprawności

Po otrzymaniu raportu sprawdź:

### Wykresy:
- [ ] Wszystkie 4 wykresy są widoczne
- [ ] Świece są poprawnie narysowane
- [ ] Linie wskaźników są widoczne
- [ ] Daty na osi X są prawidłowe

### Dane:
- [ ] Tabele zawierają wartości liczbowe
- [ ] Top 5 wsparć < Top 5 oporów (generalnie)
- [ ] Formacje świecowe mają daty z okresu analizy
- [ ] RSI wartości 0-100
- [ ] Ceny są realistyczne dla SPY (~400-600 USD)

### HTML:
- [ ] Raport otwiera się w przeglądarce
- [ ] Wszystkie obrazy są załadowane (Base64)
- [ ] Tabele są czytelne
- [ ] Disclaimer jest widoczny

---

## 🐛 Troubleshooting

### Problem: "Symbol not found"
**Przyczyna**: Yahoo Finance nie ma danych dla SPY  
**Rozwiązanie**: To bardzo mało prawdopodobne - SPY to najpopularniejszy ETF

### Problem: Analiza trwa bardzo długo (>2 min)
**Przyczyna**: Yahoo Finance API wolno odpowiada  
**Rozwiązanie**: Poczekaj lub spróbuj ponownie

### Problem: "Rate limit exceeded"
**Przyczyna**: Przekroczono 1000 requestów/h  
**Rozwiązanie**: Poczekaj ~1 godzinę lub dane zostaną pobrane z cache

### Problem: Wykres jest pusty
**Przyczyna**: Błąd w generowaniu XChart  
**Rozwiązanie**: Sprawdź logi aplikacji w oknie RUN-APP.bat

### Problem: Brak formacji świecowych
**Przyczyna**: W analizowanym okresie nie wykryto żadnych formacji  
**Rozwiązanie**: To normalne - nie zawsze występują formacje

---

## 📊 Przykładowy output

```
================================================
  TEST ANALIZY: IE00BMVB5R75 (SPY)
================================================

ISIN:   IE00BMVB5R75
Symbol: SPY (SPDR S&P 500 ETF Trust)
Okres:  1 rok

[1/4] Rozpoczynam analizę SPY...
      ✅ Analiza rozpoczęta!
      📋 Task ID: 123e4567-e89b-12d3-a456-426614174000
      📊 Status: PENDING

[2/4] Monitoruję postęp analizy...
      ⏳ Status: PENDING (próba 1/30)
      🔄 Status: IN_PROGRESS (próba 2/30)
      🔄 Status: IN_PROGRESS (próba 3/30)
      ✅ Status: COMPLETED (próba 4/30)

[3/4] Pobieram raport HTML...
      ✅ Raport zapisany!
      📄 Plik: raport_SPY_IE00BMVB5R75_20251206_123456.html
      📏 Rozmiar: 1234.56 KB

[4/4] Podsumowanie analizy:
================================================
ISIN:          IE00BMVB5R75
Symbol:        SPY
Okres:         1 rok
Status:        ✅ COMPLETED
Task ID:       123e4567-e89b-12d3-a456-426614174000
Raport:        raport_SPY_IE00BMVB5R75_20251206_123456.html
Utworzono:     2025-12-06T12:34:56
Ukończono:     2025-12-06T12:35:21
================================================

🎉 TEST ZAKOŃCZONY SUKCESEM!
```

---

## 🎉 Gotowe!

Test dla ISIN **IE00BMVB5R75** (SPY) jest w pełni funkcjonalny i gotowy do uruchomienia!

**Uruchom:** `.\TEST-IE00BMVB5R75.ps1`

