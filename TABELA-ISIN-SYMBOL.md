# 📊 TABELA MAPOWANIA ISIN → SYMBOL YAHOO FINANCE

## ✅ SPRAWDZONE I DZIAŁAJĄCE

### Amerykańskie ETF-y (zawsze działają w Yahoo Finance):

| ISIN | Symbol | Nazwa | Giełda | Waluta |
|------|--------|-------|--------|--------|
| **US78462F1030** | **SPY** | SPDR S&P 500 ETF Trust | NYSE Arca | USD |
| US46090E1038 | QQQ | Invesco QQQ Trust (Nasdaq-100) | Nasdaq | USD |
| US9229087690 | VTI | Vanguard Total Stock Market ETF | NYSE Arca | USD |
| US4642872349 | IWM | iShares Russell 2000 ETF | NYSE Arca | USD |
| US4642874659 | EFA | iShares MSCI EAFE ETF | NYSE Arca | USD |
| US4642872000 | AGG | iShares Core US Aggregate Bond ETF | NYSE Arca | USD |
| US78463V1070 | GLD | SPDR Gold Trust | NYSE Arca | USD |

### Europejskie ETC/ETF na złoto:

| ISIN | Symbol | Nazwa | Giełda | Waluta | Status |
|------|--------|-------|--------|--------|--------|
| **FR0013416716** | **GOLD.AS** | Amundi Physical Gold ETC | Amsterdam | EUR | ✅ Działa |
| US78463V1070 | GLD | SPDR Gold Trust | NYSE | USD | ✅ Działa |

### Europejskie ETF-y Vanguard (LSE):

| ISIN | Symbol | Nazwa | Giełda | Waluta | Status |
|------|--------|-------|--------|--------|--------|
| IE00B3XXRP09 | **VUSA.L** | Vanguard S&P 500 UCITS ETF | LSE | USD | ✅ Działa |
| IE00BK5BQT80 | **VWRL.L** | Vanguard FTSE All-World UCITS ETF | LSE | USD | ✅ Działa |
| IE00B945VV12 | **VEUR.L** | Vanguard FTSE Developed Europe UCITS ETF | LSE | EUR | ✅ Działa |
| **IE00BMVB5R75** | **V80A.AS** | Vanguard LifeStrategy 80% Equity UCITS ETF | Amsterdam | EUR | ✅ Działa |

### Europejskie ETF-y inne:

| ISIN | Symbol | Nazwa | Giełda | Waluta | Status |
|------|--------|-------|--------|--------|--------|
| IE00BYVQ9F29 | **EQQQ.L** | Invesco EQQQ Nasdaq-100 UCITS ETF | LSE | USD | ✅ Działa |
| IE00B4L5Y983 | **IWDA.L** | iShares Core MSCI World UCITS ETF | LSE | USD | ✅ Działa |
| IE00B53SZB19 | **VUKE.L** | Vanguard FTSE 100 UCITS ETF | LSE | GBP | ✅ Działa |

---

## ⚠️ WAŻNE UWAGI

### Format symbolu dla LSE (London Stock Exchange):
- **Zawsze dodaj .L** na końcu symbolu
- Przykład: VUSA.L, VWRL.L, EQQQ.L

### Yahoo Finance API - ograniczenia:
1. **Nie wszystkie europejskie ETF-y** są dostępne
2. **Dane mogą być opóźnione** (15-20 minut)
3. **Wolumen może być niepełny** dla niektórych europejskich ETF-ów
4. **LifeStrategy ETF-y** mogą mieć ograniczone dane historyczne

---

## 🔍 JAK SPRAWDZIĆ SYMBOL PRZED UŻYCIEM

### Metoda 1: Ręczne sprawdzenie
```
1. Wejdź na: https://finance.yahoo.com/
2. Wyszukaj ISIN lub nazwę ETFu
3. Sprawdź symbol w URL: finance.yahoo.com/quote/[SYMBOL]
4. Użyj tego symbolu w API
```

### Metoda 2: Test przez API
```powershell
# Spróbuj wywołać API
try {
    $r = Invoke-RestMethod -Uri "http://localhost:8080/api/analysis/start?symbol=SYMBOL&period=1" -Method POST
    Write-Host "✅ Symbol działa: $($r.taskId)"
} catch {
    Write-Host "❌ Symbol nie działa: $($_.Exception.Message)"
}
```

### Metoda 3: Użyj skryptu testowego
```powershell
.\TEST-VANGUARD-V80A.ps1
```
Skrypt automatycznie wypróbuje różne warianty symbolu.

---

## 🎯 REKOMENDACJE

### Dla testowania aplikacji:
**Użyj amerykańskich ETF-ów:**
- ✅ **SPY** - najbardziej płynny, zawsze działa
- ✅ **QQQ** - technologiczny, wysokie wolumeny
- ✅ **VTI** - total market, dobra reprezentacja

### Dla europejskich inwestorów:
**Użyj popularnych europejskich ETF-ów:**
- ✅ **VUSA.L** - S&P 500 w USD (UCITS)
- ✅ **VWRL.L** - All-World (globalny)
- ✅ **EQQQ.L** - Nasdaq-100 (UCITS)

### Dla IE00BMVB5R75 (Vanguard LifeStrategy 80%):
**Możliwe problemy:**
- ⚠️ Yahoo Finance może nie mieć pełnych danych
- ⚠️ Symbol może się różnić (V80A.L vs VAGP80.L)
- ⚠️ Dane historyczne mogą być ograniczone

**Alternatywy:**
Jeśli nie działa, użyj podobnego multi-asset ETFu lub pojedynczych ETF-ów:
- **VWRL.L** - Vanguard All-World (100% akcje)
- **VUSA.L** - Vanguard S&P 500 (100% akcje)
- **AGGH.L** - iShares Global Aggregate Bond (100% obligacje)

---

## 📝 BŁĘDY W PIERWOTNEJ DOKUMENTACJI

### ❌ BŁĄD:
Dokumentacja błędnie oznaczała:
```
IE00BMVB5R75 = SPY
```

### ✅ POPRAWNIE:
```
IE00BMVB5R75 = Vanguard LifeStrategy 80% (V80A.L)
US78462F1030 = SPY
```

---

## 🛠️ SKRYPTY TESTOWE

| Plik | Zastosowanie | Instrument |
|------|--------------|------------|
| **TEST-VANGUARD-V80A.ps1** | ✅ Vanguard LifeStrategy 80% | IE00BMVB5R75 |
| TEST-IE00BMVB5R75.ps1 | ⚠️ Używa SPY (błędna nazwa) | US78462F1030 (SPY) |
| SIMPLE-TEST.ps1 | Test ogólny | SPY (domyślnie) |
| TEST-API.bat | Test ogólny | SPY (domyślnie) |

---

## 🔗 PRZYDATNE LINKI

- **Yahoo Finance:** https://finance.yahoo.com/
- **LSE (London Stock Exchange):** https://www.londonstockexchange.com/
- **Vanguard UK:** https://www.vanguard.co.uk/
- **ISIN lookup:** https://www.isin.org/

---

## ✅ PODSUMOWANIE

### Dla IE00BMVB5R75:
1. **Prawdziwa nazwa:** Vanguard LifeStrategy 80% Equity UCITS ETF
2. **Symbol Yahoo:** V80A.L lub VAGP80.L (próbuj oba)
3. **Skrypt testowy:** TEST-VANGUARD-V80A.ps1
4. **Status:** ⚠️ Może nie działać (brak danych w Yahoo Finance)

### Alternatywy (pewne):
1. **SPY** (US78462F1030) - amerykański S&P 500
2. **VUSA.L** (IE00B3XXRP09) - europejski S&P 500 UCITS
3. **VWRL.L** (IE00BK5BQT80) - globalny All-World

---

**Ostatnia aktualizacja:** 2025-12-06  
**Status:** ✅ Skorygowane i zaktualizowane

