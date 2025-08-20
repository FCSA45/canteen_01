#!/bin/bash

echo "===================================="
echo "GUET智慧食堂管理系统 - Admin端重新部署"
echo "===================================="

echo "[1/5] 停止现有服务..."
pkill -f "node server.js" 2>/dev/null || echo "没有运行中的Node.js服务"

echo "[2/5] 清理旧的构建产物..."
if [ -d "dist" ]; then
    rm -rf dist
    echo "已清理dist目录"
fi

echo "[3/5] 安装依赖..."
npm install

echo "[4/5] 重新构建项目..."
npm run build:prod

if [ $? -ne 0 ]; then
    echo "构建失败，请检查错误信息"
    exit 1
fi

echo "[5/5] 启动服务..."
echo "正在启动服务器在端口80..."
nohup node server.js > admin-server.log 2>&1 &

echo "===================================="
echo "重新部署完成！"
echo "===================================="
echo "前端访问地址: http://60.205.136.133 或 http://003428.top"
echo "服务器端口: 80"
echo "日志文件: admin-server.log"
echo "===================================="

sleep 3
echo "3秒后自动退出..." 