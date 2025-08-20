@echo off
echo ====================================
echo GUET智慧食堂管理系统 - Admin端重新部署
echo ====================================

echo [1/5] 停止现有服务...
taskkill /f /im node.exe 2>nul || echo "没有运行中的Node.js服务"

echo [2/5] 清理旧的构建产物...
if exist dist (
    rmdir /s /q dist
    echo "已清理dist目录"
)

echo [3/5] 安装依赖...
call npm install

echo [4/5] 重新构建项目...
call npm run build:prod

if %ERRORLEVEL% neq 0 (
    echo "构建失败，请检查错误信息"
    pause
    exit /b 1
)

echo [5/5] 启动服务...
echo "正在启动服务器在端口80..."
start "" cmd /k "node server.js"

echo ====================================
echo 重新部署完成！
echo ====================================
echo 前端访问地址: http://60.205.136.133 或 http://003428.top
echo 服务器端口: 80
echo ====================================

timeout /t 3 /nobreak > nul
echo "3秒后自动退出..." 