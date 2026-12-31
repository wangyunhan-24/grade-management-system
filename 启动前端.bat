@echo off
chcp 936 >nul
title 前端 5173 千万别关
set "NODEDIR="
for /d %%i in ("%LOCALAPPDATA%\Doubao\User Data\sandbox_runtime\bases\*") do if exist "%%i\node\npm.cmd" set "NODEDIR=%%i\node"
if defined NODEDIR set "PATH=%NODEDIR%;%PATH%"
where npm >nul 2>nul
if errorlevel 1 (
  echo 这台电脑上找不到 node，请先装 Node.js 再用。
  pause
  exit /b
)
cd /d "C:\Users\Administrator\Doubao\chats\2026-12-21\new-chat\大学成绩管理系统\frontend"
call npm run dev
echo.
echo 前端已退出，按任意键关闭
pause >nul