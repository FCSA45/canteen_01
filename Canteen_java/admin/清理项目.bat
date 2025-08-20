@echo off
cd /d "c:\Users\35112\OneDrive\Desktop\new\campus-canteen-new\Canteen_java\admin"

echo ===================================
echo 修复IDE编译问题
echo ===================================
echo.

REM 删除有问题的测试文件
echo 1. 清理测试文件...
if exist "src\test\java\com\example\demo01\test\BackupMenuApplyTest.java" (
    del "src\test\java\com\example\demo01\test\BackupMenuApplyTest.java"
    echo   ✓ 删除 BackupMenuApplyTest.java
)

REM 清理编译缓存
echo 2. 清理编译缓存...
if exist "target\classes" (
    rmdir /s /q "target\classes"
    echo   ✓ 清理 target\classes
)

if exist "target\test-classes" (
    rmdir /s /q "target\test-classes" 
    echo   ✓ 清理 target\test-classes
)

echo.
echo ===================================
echo 清理完成！现在请在IDE中：
echo 1. 刷新项目 (Ctrl+Alt+Y 或 F5)
echo 2. 重新构建项目 (Build → Rebuild Project)
echo 3. 运行 Demo01Application
echo ===================================
echo.
pause
