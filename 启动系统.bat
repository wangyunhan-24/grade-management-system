@echo off
chcp 936 >nul
title 大学成绩管理系统 一键启动
echo 正在启动大学成绩管理系统...
net start MySQL80 >nul 2>nul
start "后端 8080" "C:\Users\Administrator\Doubao\chats\2026-12-21\new-chat\大学成绩管理系统\启动后端.bat"
echo 等待后端启动（约 20 秒）...
timeout /t 20 >nul
start "前端 5173" "C:\Users\Administrator\Doubao\chats\2026-12-21\new-chat\大学成绩管理系统\启动前端.bat"
echo 等待前端启动（约 15 秒）...
timeout /t 15 >nul
start "" http://localhost:5173
echo.
echo 浏览器已打开。两个黑色窗口都不要关，关掉系统就停了。
timeout /t 20