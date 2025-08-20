@echo off
cd /d "c:\Users\35112\OneDrive\Desktop\new\campus-canteen-new\Canteen_java\admin"

echo 正在启动Java项目...
echo 请确保已经有编译好的class文件

REM 尝试使用已有的jar包启动
if exist "target\admin-1.0-SNAPSHOT.jar" (
    echo 发现已编译的jar包，正在启动...
    java -jar target\admin-1.0-SNAPSHOT.jar
) else (
    echo 未找到编译的jar包
    echo 请先使用IDE（如IDEA或Eclipse）打开项目并运行Demo01Application.java
    echo 或者安装Maven后执行: mvn clean install
    pause
)
