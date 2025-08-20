# IDE启动问题修复指南

## 问题分析
你使用的是IDE的运行按钮启动，但遇到 `ClassNotFoundException: com.example.demo01.Demo01Application`

## 解决步骤

### 1. 刷新项目（最常见解决方案）
- **IntelliJ IDEA**: 
  - 点击菜单 `File` → `Reload from Disk`
  - 或者按 `Ctrl + Alt + Y`
  - 或者右键项目根目录 → `Reload from Disk`

- **Eclipse**:
  - 右键项目 → `Refresh` (F5)
  - 或者 `Project` → `Clean` → 清理项目

### 2. 重新构建项目
- **IntelliJ IDEA**: 
  - 点击菜单 `Build` → `Rebuild Project`
  - 或者 `Build` → `Clean`，然后 `Build` → `Build Project`

- **Eclipse**:
  - `Project` → `Clean` → 选择当前项目 → Clean

### 3. 检查运行配置
- 确保运行配置指向正确的主类：`com.example.demo01.Demo01Application`
- 检查 Classpath 是否包含 target/classes

### 4. 如果还不行
- 关闭IDE
- 删除 `.idea` 文件夹（IDEA）或 `.metadata` 文件夹（Eclipse）  
- 重新导入项目

## 快速修复命令
如果使用IntelliJ IDEA，可以尝试：
- `Ctrl + Shift + A` 输入 "Reload from Disk"
- 或者 `Ctrl + Shift + A` 输入 "Rebuild Project"

修复后应该就能正常启动了！
