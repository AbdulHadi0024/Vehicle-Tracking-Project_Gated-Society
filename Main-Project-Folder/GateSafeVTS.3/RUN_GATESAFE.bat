@echo off
setlocal
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0run_gatesafe.ps1"
if errorlevel 1 (
    echo GateSafe could not start. Review the message above and check that a Java JDK is installed.
    pause
    exit /b 1
)
