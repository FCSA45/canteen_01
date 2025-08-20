@echo off
cd /d "c:\Users\35112\OneDrive\Desktop\new\campus-canteen-new\Canteen_java\admin"

echo 正在尝试修复编译问题...
echo.

REM 检查Java版本
echo 当前Java版本:
java -version
echo.

REM 检查是否有源文件
if exist "src\main\java\com\example\demo01\Demo01Application.java" (
    echo ✓ 找到主类源文件
) else (
    echo ✗ 未找到主类源文件
    pause
    exit /b 1
)

REM 创建classes目录结构
echo 创建目录结构...
if not exist "target\classes\com\example\demo01" mkdir "target\classes\com\example\demo01"

REM 简单的编译尝试（可能会因为依赖问题失败）
echo.
echo 尝试编译主类...
javac -cp "target\classes" -d "target\classes" "src\main\java\com\example\demo01\Demo01Application.java"

if %ERRORLEVEL% EQU 0 (
    echo ✓ 编译成功
    echo 尝试运行...
    java -cp "target\classes" com.example.demo01.Demo01Application
) else (
    echo ✗ 编译失败，可能是因为缺少Spring Boot等依赖
    echo.
    echo 建议解决方案：
    echo 1. 使用IntelliJ IDEA打开项目（推荐）
    echo 2. 或者你之前是怎么启动的？可以试试相同的方法
    echo.
    pause
)
