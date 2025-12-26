@echo off
echo ================================================
echo   Test API - SPY Analysis
echo ================================================
echo.

REM Test 1: Rozpocznij analizę
echo [1] Rozpoczynam analizę SPY...
curl -X POST "http://localhost:8080/api/analysis/start?symbol=SPY&period=1"
echo.
echo.

REM Zapisz Task ID ręcznie i użyj go poniżej
echo [2] Skopiuj Task ID z powyzszej odpowiedzi
set /p TASK_ID="Wklej Task ID i nacisnij ENTER: "
echo.

REM Test 2: Sprawdź status
echo [3] Sprawdzam status zadania...
curl "http://localhost:8080/api/analysis/status/%TASK_ID%"
echo.
echo.

echo [4] Poczekaj az status = COMPLETED
pause

REM Test 3: Pobierz raport
echo [5] Pobieram raport...
curl "http://localhost:8080/api/analysis/result/%TASK_ID%" -o raport_SPY.html
echo.
echo Raport zapisany jako: raport_SPY.html
echo.

echo [6] Otwieranie raportu w przegladarce...
start raport_SPY.html

echo.
echo ================================================
echo Test zakonczony!
echo ================================================
pause

