set JAVA_HOME="C:\Users\marek\.jdks\openjdk-24.0.1"
@echo off
echo ================================================
echo   ETF Technical Analysis Service
echo   Starting application...
echo ================================================
echo.
echo Please wait, this may take 30-60 seconds...
echo.

cd /d "%~dp0"
call gradlew.bat bootRun --no-daemon

pause

