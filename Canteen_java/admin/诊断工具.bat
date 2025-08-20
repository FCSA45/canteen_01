@echo off
echo ================================
echo 校园食堂管理系统启动诊断
echo ================================

echo.
echo 1. 检查Java版本...
java -version

echo.
echo 2. 项目要求: Java 17
echo 3. 当前系统: Java 8
echo.

echo ❌ 版本不匹配！
echo.
echo 解决方案：
echo 1. 安装Java 17: https://www.oracle.com/java/technologies/downloads/#java17
echo 2. 或者修改pom.xml使用Java 8（但可能有兼容性问题）
echo 3. 推荐使用IntelliJ IDEA，它会自动处理Java版本问题
echo.

echo 修改为Java 8的步骤（不推荐）：
echo - 打开 pom.xml
echo - 将 maven.compiler.source 和 maven.compiler.target 改为 8
echo - Spring Boot版本可能也需要降级到 2.x

echo.
pause
