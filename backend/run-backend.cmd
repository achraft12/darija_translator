@echo off
setlocal

if not exist "%~dp0run-logs" mkdir "%~dp0run-logs"

powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0run-backend.ps1" 1>"%~dp0run-logs\liberty-stdout.log" 2>"%~dp0run-logs\liberty-stderr.log"
