@echo off
cd /d "%~dp0"
cd /d "1.JavaSpringBoot"
echo ==========================================
echo  正在启动后端（端口 8080）
echo  首次启动需要下载 Maven 依赖，请耐心等待
echo  看到 Started SpringbootSchemaApplication 即启动完成
echo ==========================================
call mvn spring-boot:run
echo.
echo 后端已退出，按任意键关闭窗口
pause >nul
