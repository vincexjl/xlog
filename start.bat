@echo off
echo ========================================
echo   XLog 博客系统 - 快速启动脚本
echo ========================================
echo.

echo [1/3] 检查MySQL和Redis服务...
echo 请确保以下服务已启动:
echo   - MySQL (端口 3306)
echo   - Redis (端口 6379)
echo.
pause

echo.
echo [2/3] 启动后端服务...
cd /d %~dp0
start "XLog Backend" cmd /k "mvn spring-boot:run"
echo 后端服务启动中，请稍候...
timeout /t 10 /nobreak >nul

echo.
echo [3/3] 启动前端服务...
cd frontend
start "XLog Frontend" cmd /k "npm run dev"
echo 前端服务启动中，请稍候...
timeout /t 5 /nobreak >nul

echo.
echo ========================================
echo   启动完成！
echo ========================================
echo.
echo 访问地址:
echo   前端: http://localhost:3000
echo   后端: http://localhost:8080
echo.
echo 默认管理员账号:
echo   用户名: admin
echo   密码: admin123
echo.
echo 按任意键退出...
pause >nul
