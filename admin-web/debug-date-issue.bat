@echo off
chcp 65001 >nul
echo 检查日期相关问题
echo =====================

echo.
echo 1. 检查系统当前日期...
echo 当前日期: %date%
echo 当前时间: %time%

echo.
echo 2. 检查MySQL服务器日期...
mysql -u root -p123456 -e "SELECT NOW() as server_time, YEAR(NOW()) as current_year, DATE(NOW()) as current_date;"

echo.
echo 3. 检查Java程序中的日期处理...
echo 当前前端发送的日期格式应该是: 2025-07-24

echo.
echo 4. 测试特定的日期解析...
mysql -u root -p123456 -e "USE canteen; SELECT '2025-07-24' as test_date, YEAR('2025-07-24') as test_year;"

echo.
echo 5. 检查是否有重复的年份字符串问题...
echo 测试字符串: 20252025-07-24
echo 应该被清理为: 2025-07-24

echo.
echo 6. 查看后端日志最新错误...
echo 请检查后端控制台输出的详细错误信息

pause
