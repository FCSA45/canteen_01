# Windows PowerShell版本的菜单清理脚本

# 服务器地址
$BASE_URL = "http://localhost:8081/admin/menus"

Write-Host "=== 菜单清理操作脚本 ===" -ForegroundColor Green

# 1. 清理特定窗口的菜单（针对窗口6的问题）
Write-Host "1. 清理窗口6在2025-07-24的午餐菜单..." -ForegroundColor Yellow
try {
    $response1 = Invoke-RestMethod -Uri "$BASE_URL/clean-specific?windowId=6&date=2025-07-24&mealType=lunch" -Method POST -ContentType "application/json"
    $response1 | ConvertTo-Json -Depth 10 | Write-Host
} catch {
    Write-Host "错误：$($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n"

# 2. 清理所有重复数据
Write-Host "2. 清理所有重复菜单数据..." -ForegroundColor Yellow
try {
    $response2 = Invoke-RestMethod -Uri "$BASE_URL/clean-duplicate" -Method POST -ContentType "application/json"
    $response2 | ConvertTo-Json -Depth 10 | Write-Host
} catch {
    Write-Host "错误：$($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n"

# 3. 验证窗口6的菜单状态
Write-Host "3. 验证窗口6的菜单状态..." -ForegroundColor Yellow
try {
    $response3 = Invoke-RestMethod -Uri "$BASE_URL/windows/6?date=2025-07-24&mealType=lunch" -Method GET -ContentType "application/json"
    $response3 | ConvertTo-Json -Depth 10 | Write-Host
} catch {
    Write-Host "错误：$($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n"
Write-Host "=== 清理操作完成 ===" -ForegroundColor Green
