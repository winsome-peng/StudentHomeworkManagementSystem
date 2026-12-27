@echo off
cd /d "%~dp0"
cd /d "3.VueUser"
if not exist node_modules call npm install
echo ==========================================
echo  正在启动用户端（端口 8082）
echo  看到 Compiled successfully 后访问 http://localhost:8082
echo ==========================================
call npm run serve
echo.
echo 用户端已退出，按任意键关闭窗口
pause >nul
