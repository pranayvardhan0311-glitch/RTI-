@echo off
title "RTI Request Tracking and Management System - Government of India"
cd /d "%~dp0"

set "PATH=C:\Program Files\nodejs;C:\Program Files (x86)\nodejs;%PATH%"

echo ======================================================================
echo   RTI REQUEST TRACKING AND MANAGEMENT SYSTEM (GOVERNMENT OF INDIA)
echo   Starting local server...
echo ======================================================================
echo.
echo Opening server at http://localhost:8080 ...
start http://localhost:8080

if exist "C:\Program Files\nodejs\node.exe" (
    "C:\Program Files\nodejs\node.exe" server.js
) else (
    node server.js
)

pause
