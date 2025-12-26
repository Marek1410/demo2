@echo off
echo ================================================
echo TEST: AMUNDI PHYSICAL GOLD ETC (GOLD-EUR.PA)
echo ================================================
echo.

echo [1/4] Rozpoczynam analize...
curl -X POST "http://localhost:8080/api/analysis/start?symbol=GOLD-EUR.PA&period=1" 2>nul
if %errorlevel% neq 0 (
    echo BLAD: Symbol GOLD-EUR.PA nie dziala
    echo.
    echo Probuje alternatywe: GLD
    curl -X POST "http://localhost:8080/api/analysis/start?symbol=GLD&period=1"
)

echo.
echo.
echo Test zakonczony. Skopiuj Task ID z powyzszej odpowiedzi.
echo Sprawdz status: curl "http://localhost:8080/api/analysis/status/TASK-ID"
echo.
pause

