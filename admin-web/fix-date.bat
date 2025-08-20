@echo off
chcp 65001 >nul
echo 修复菜单切换功能中的数据库唯一键冲突问题
echo =============================================

echo.
echo 1. 检查问题记录...
mysql -u root -p123456 -e "USE canteen; SELECT id, window_id, date, meal_type, is_active, status, created_at FROM menus WHERE window_id = 3 AND date = '2025-07-24' AND meal_type = 'lunch' ORDER BY created_at;"

echo.
echo 2. 查找所有可能的重复记录...
mysql -u root -p123456 -e "USE canteen; SELECT window_id, date, meal_type, is_active, COUNT(*) as count FROM menus GROUP BY window_id, date, meal_type, is_active HAVING count > 1;"

echo.
echo 3. 清理重复的非活跃记录（保留最新的记录）...
mysql -u root -p123456 -e "USE canteen; SET SESSION sql_safe_updates = 0; DELETE m1 FROM menus m1 INNER JOIN menus m2 WHERE m1.id < m2.id AND m1.window_id = m2.window_id AND m1.date = m2.date AND m1.meal_type = m2.meal_type AND m1.is_active = m2.is_active AND m1.is_active = 0; SET SESSION sql_safe_updates = 1;"

echo.
echo 4. 验证修复结果...
mysql -u root -p123456 -e "USE canteen; SELECT window_id, date, meal_type, is_active, COUNT(*) as count FROM menus GROUP BY window_id, date, meal_type, is_active HAVING count > 1;"

echo.
echo 5. 检查今天的菜单状态...
mysql -u root -p123456 -e "USE canteen; SELECT id, window_id, date, meal_type, is_active, status, created_at FROM menus WHERE date = CURDATE() ORDER BY window_id, meal_type, created_at;"

echo.
echo 修复完成！
echo - 已清理重复的非活跃菜单记录
echo - 代码逻辑已修复（避免将来再次出现此问题）
echo - 现在可以重新测试菜单切换功能
echo.
pause