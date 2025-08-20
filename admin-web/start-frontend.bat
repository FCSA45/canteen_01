@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion

:: GUET智慧食堂管理系统 - 前端启动脚本 (Windows版本)
title GUET智慧食堂管理系统 - 前端服务器

echo =====================================
echo    GUET智慧食堂管理系统 - 前端启动
echo =====================================
echo.

:: 检查Node.js是否安装
echo 📋 检查环境...
node --version >nul 2>&1
if errorlevel 1 (
    echo ❌ 错误: 未找到Node.js，请先安装Node.js
    pause
    exit /b 1
)

for /f "tokens=*" %%i in ('node --version') do set NODE_VERSION=%%i
echo ✅ Node.js版本: %NODE_VERSION%

:: 检查并安装依赖
echo.
echo 📦 检查依赖...
if not exist "node_modules" (
    echo 🔄 安装依赖...
    call npm install
    if errorlevel 1 (
        echo ❌ 依赖安装失败
        pause
        exit /b 1
    )
) else (
    echo ✅ 依赖已存在
)

:: 构建项目
echo.
echo 🔨 构建项目...
call npm run build:prod
if errorlevel 1 (
    echo ❌ 项目构建失败
    pause
    exit /b 1
)
echo ✅ 项目构建成功

:: 启动前端服务器
echo.
echo 🚀 启动前端服务器...
echo 📍 访问地址: http://localhost:80
echo 🔗 外网地址: http://60.205.136.133:80
echo.
echo 按 Ctrl+C 停止服务器
echo =====================================
echo.

:: 启动服务器
node server.js

pause 