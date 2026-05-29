@echo off
setlocal
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0scripts\sync-dev-ip.ps1"
if errorlevel 1 (
  echo.
  echo IP 自动同步失败，请检查网络连接后重试。
  exit /b 1
)
echo.
echo 已完成 IP 自动同步，请在微信开发者工具重新编译。
