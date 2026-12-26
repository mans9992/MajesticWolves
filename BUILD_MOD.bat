@echo off
setlocal
cd /d "%~dp0"
title Majestic Wolves Forge 1.20.1
powershell.exe -NoLogo -NoProfile -ExecutionPolicy Bypass -File "%~dp0build-mod.ps1"
set "BUILD_EXIT=%ERRORLEVEL%"
if not "%BUILD_EXIT%"=="0" (
  echo.
  echo BUILD FAILED. See build-log.txt.
  pause
  exit /b %BUILD_EXIT%
)
echo.
echo BUILD FINISHED. Check build\libs for the JAR.
pause
