@echo off
set "ROOT=%~dp0"
echo ==========================================
echo  学生作业管理系统 - 一键启动
echo  将依次打开后端、管理端、用户端三个窗口
echo  请勿关闭这些窗口，关闭即停止服务
echo ==========================================
timeout /t 2 >nul
start "后端 8080" cmd /k call "%ROOT%1-启动后端.bat"
timeout /t 2 >nul
start "管理端 8081" cmd /k call "%ROOT%2-启动管理端.bat"
timeout /t 2 >nul
start "用户端 8082" cmd /k call "%ROOT%3-启动用户端.bat"
echo.
echo 三个窗口已打开，请等待启动完成：
echo   管理端  http://localhost:8081
echo   用户端  http://localhost:8082
echo 若提示数据库连接失败，请检查数据库密码是否已修改。
echo.
pause
