#!/bin/bash

# GUET智慧食堂管理系统 - 前端启动脚本
# 用于在生产服务器上启动前端应用

PROJECT_NAME="GUET智慧食堂管理系统-前端"
LOG_FILE="./frontend.log"
PID_FILE="./frontend.pid"

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${BLUE}=====================================${NC}"
echo -e "${BLUE}   $PROJECT_NAME 启动脚本${NC}"
echo -e "${BLUE}=====================================${NC}"

# 检查Node.js是否安装
check_node() {
    if ! command -v node &> /dev/null; then
        echo -e "${RED}❌ 错误: 未找到Node.js，请先安装Node.js${NC}"
        exit 1
    fi
    
    NODE_VERSION=$(node -v)
    echo -e "${GREEN}✅ Node.js版本: $NODE_VERSION${NC}"
}

# 检查并安装依赖
install_dependencies() {
    echo -e "${YELLOW}📦 检查依赖...${NC}"
    
    if [ ! -d "node_modules" ]; then
        echo -e "${YELLOW}🔄 安装依赖...${NC}"
        npm install
        if [ $? -ne 0 ]; then
            echo -e "${RED}❌ 依赖安装失败${NC}"
            exit 1
        fi
    else
        echo -e "${GREEN}✅ 依赖已存在${NC}"
    fi
}

# 构建项目
build_project() {
    echo -e "${YELLOW}🔨 构建项目...${NC}"
    npm run build:prod
    
    if [ $? -ne 0 ]; then
        echo -e "${RED}❌ 项目构建失败${NC}"
        exit 1
    fi
    
    echo -e "${GREEN}✅ 项目构建成功${NC}"
}

# 停止现有进程
stop_existing() {
    if [ -f "$PID_FILE" ]; then
        PID=$(cat $PID_FILE)
        if ps -p $PID > /dev/null 2>&1; then
            echo -e "${YELLOW}🛑 停止现有进程 (PID: $PID)...${NC}"
            kill $PID
            sleep 2
            
            # 强制杀死如果还在运行
            if ps -p $PID > /dev/null 2>&1; then
                echo -e "${YELLOW}🔥 强制停止进程...${NC}"
                kill -9 $PID
            fi
        fi
        rm -f $PID_FILE
    fi
}

# 启动应用
start_app() {
    echo -e "${YELLOW}🚀 启动前端应用...${NC}"
    
    # 启动应用并获取PID
    nohup node server.js > $LOG_FILE 2>&1 &
    echo $! > $PID_FILE
    
    sleep 2
    
    # 检查是否启动成功
    PID=$(cat $PID_FILE)
    if ps -p $PID > /dev/null 2>&1; then
        echo -e "${GREEN}✅ 前端应用启动成功 (PID: $PID)${NC}"
        echo -e "${BLUE}📍 访问地址: http://localhost:80${NC}"
        echo -e "${BLUE}🔗 外网地址: http://60.205.136.133:80${NC}"
        echo -e "${BLUE}📝 日志文件: $LOG_FILE${NC}"
        echo -e "${BLUE}🔄 查看日志: tail -f $LOG_FILE${NC}"
    else
        echo -e "${RED}❌ 前端应用启动失败${NC}"
        echo -e "${RED}请检查日志文件: $LOG_FILE${NC}"
        exit 1
    fi
}

# 主流程
main() {
    check_node
    install_dependencies
    build_project
    stop_existing
    start_app
    
    echo -e "${GREEN}=====================================${NC}"
    echo -e "${GREEN}   $PROJECT_NAME 启动完成！${NC}"
    echo -e "${GREEN}=====================================${NC}"
}

# 执行主流程
main 