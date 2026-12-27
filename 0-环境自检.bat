@echo off
setlocal
echo ==========================================
echo  启动前环境自检
echo ==========================================
echo.
echo [Java] 应显示 java.exe 路径：
where java
echo.
echo [Maven] 应显示 mvn.cmd 路径：
where mvn
echo.
echo [Node.js] 应显示 node.exe 路径：
where node
echo.
echo [npm] 应显示 npm.cmd 路径：
where npm
echo.
echo 上面任何一项提示“找不到文件”，说明对应软件未安装或未配置 PATH
echo.
echo ==========================================
echo  端口占用情况（8080 / 8081 / 8082）
echo ==========================================
netstat -ano | findstr "LISTENING" | findstr ":8080 :8081 :8082"
echo.
echo 没有输出表示三个端口都空闲；已启动过服务则会显示被占用
echo.
echo 检查完成后，双击 一键启动全部.bat
echo.
pause
