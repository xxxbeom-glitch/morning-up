@echo off
chcp 65001 >nul
title Z플립5 무선 디버깅 살려 두기 (창을 닫지 마세요)
rem 사용: 더블클릭. 15초마다 Z플립5에 가벼운 신호를 보내고, 끊기면 다시 찾아 붙여요.
rem 11시간 뒤 저절로 끝나요. 기록: docs\exports\adb-watch.log
cd /d "%~dp0..\.."
set "PATH=C:\Users\sky08\AppData\Local\Android\Sdk\platform-tools;%PATH%"
echo Z플립5 연결을 살려 두는 중이에요. 이 창은 닫지 마세요.
echo 기록: %cd%\docs\exports\adb-watch.log
"C:\Program Files\Git\bin\bash.exe" tools/adb/flip.sh watch 15 660
echo 끝났어요.
pause
