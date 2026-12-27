@echo off
cd /d "%~dp0"
cd /d "2.VueAdmin"
if not exist node_modules call npm install
echo ==========================================
echo  正在启动管理端（端口 8081）
echo  看到 Compiled successfully 后访问 http://localhost:8081
echo ==========================================
call npm run serve
echo.
echo 管理端已退出，按任意键关闭窗口
pause >nul
