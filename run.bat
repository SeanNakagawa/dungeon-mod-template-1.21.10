@echo off
cd /d "%~dp0"
rem All on one line on purpose: the update may replace this file while it runs.
(powershell -NoProfile -ExecutionPolicy Bypass -File update.ps1 & call gradlew.bat runClient & pause & exit /b)
