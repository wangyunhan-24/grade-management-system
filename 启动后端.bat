@echo off
chcp 936 >nul
title 后端 8080 千万别关
set "JAVA=C:\Program Files\Java\latest\jdk-25\bin\java.exe"
if not exist "C:\Users\Administrator\Doubao\chats\2026-12-21\new-chat\大学成绩管理系统\backend\target\grade-management.jar" (
  echo [错误] 找不到 jar 包，先用 IDEA 打包一次。
  pause
  exit /b
)
"C:\Users\Administrator\Doubao\chats\2026-12-21\new-chat\大学成绩管理系统\backend\target\grade-management.jar" >nul 2>nul
"%JAVA%" -Dfile.encoding=UTF-8 -jar "C:\Users\Administrator\Doubao\chats\2026-12-21\new-chat\大学成绩管理系统\backend\target\grade-management.jar"
echo.
echo 后端已退出，按任意键关闭
pause >nul