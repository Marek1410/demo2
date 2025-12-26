@echo off
echo ================================================
echo   Test Vanguard LifeStrategy 80%% (IE00BMVB5R75)
echo ================================================
echo.
echo Testuję dostępność symboli w Yahoo Finance...
echo.

REM Test V80A.L
echo [1/4] Próba: V80A.L (LSE EUR)
curl -s -o nul -w "%%{http_code}" "http://localhost:8080/api/analysis/start?symbol=V80A.L&period=1" -X POST > temp_status.txt
set /p STATUS=<temp_status.txt
if "%STATUS%"=="202" (
    echo ✓ V80A.L działa!
    curl "http://localhost:8080/api/analysis/start?symbol=V80A.L&period=1" -X POST
    echo.
    goto :found
) else (
    echo ✗ V80A.L - brak danych
)

REM Test VAGP80.L
echo [2/4] Próba: VAGP80.L (alternatywny)
curl -s -o nul -w "%%{http_code}" "http://localhost:8080/api/analysis/start?symbol=VAGP80.L&period=1" -X POST > temp_status.txt
set /p STATUS=<temp_status.txt
if "%STATUS%"=="202" (
    echo ✓ VAGP80.L działa!
    curl "http://localhost:8080/api/analysis/start?symbol=VAGP80.L&period=1" -X POST
    echo.
    goto :found
) else (
    echo ✗ VAGP80.L - brak danych
)

REM Test V80A
echo [3/4] Próba: V80A (bez sufiksu)
curl -s -o nul -w "%%{http_code}" "http://localhost:8080/api/analysis/start?symbol=V80A&period=1" -X POST > temp_status.txt
set /p STATUS=<temp_status.txt
if "%STATUS%"=="202" (
    echo ✓ V80A działa!
    curl "http://localhost:8080/api/analysis/start?symbol=V80A&period=1" -X POST
    echo.
    goto :found
) else (
    echo ✗ V80A - brak danych
)

echo.
echo ================================================
echo   BRAK DANYCH W YAHOO FINANCE!
echo ================================================
echo.
echo Yahoo Finance nie ma danych dla Vanguard LifeStrategy 80%%.
echo To jest niszowy europejski ETF z ograniczoną dostępnością.
echo.
echo ALTERNATYWY (działają na pewno):
echo.
echo 1. VUSA.L - Vanguard S&P 500 UCITS (EUR)
echo    ISIN: IE00B3XXRP09
echo.
echo 2. VWRL.L - Vanguard FTSE All-World UCITS
echo    ISIN: IE00BK5BQT80
echo.
echo 3. SPY - SPDR S&P 500 (USD, amerykański)
echo    ISIN: US78462F1030
echo.
set /p ALT="Czy chcesz przetestować VUSA.L? (T/N): "
if /i "%ALT%"=="T" (
    echo.
    echo Uruchamiam analizę dla VUSA.L...
    curl "http://localhost:8080/api/analysis/start?symbol=VUSA.L&period=1" -X POST
    echo.
    echo Skopiuj taskId i użyj:
    echo curl "http://localhost:8080/api/analysis/status/[TASK-ID]"
)
goto :end

:found
echo.
echo ================================================
echo   SUKCES!
echo ================================================
echo.
echo Symbol działa w Yahoo Finance!
echo Skopiuj taskId z powyższej odpowiedzi.
echo.
echo Sprawdź status:
echo curl "http://localhost:8080/api/analysis/status/[TASK-ID]"
echo.
echo Pobierz raport gdy status=COMPLETED:
echo curl "http://localhost:8080/api/analysis/result/[TASK-ID]" -o raport.html
echo.

:end
del temp_status.txt 2>nul
echo.
pause

