<template>
    <div class="menu-management">
        <!-- 操作区域 -->
        <div class="operation-bar">
            <div class="operation-left">
                <el-button type="primary" size="small" @click="showCreateDialog = true">
                    <el-icon><Plus /></el-icon>创建菜单
                </el-button>
                <el-button type="success" size="small" @click="loadTemplates" v-if="!showTemplates">
                    <el-icon><Document /></el-icon>模板
                </el-button>
            </div>
            <div class="operation-right">
                <el-button size="small" @click="loadMenus">
                    <el-icon><Refresh /></el-icon>刷新
                </el-button>
            </div>
        </div>

        <!-- 菜单模板区域 -->
        <div v-if="showTemplates" class="templates-section">
            <div class="section-header">
                <h4>菜单模板</h4>
                <el-button link size="small" @click="showTemplates = false">收起</el-button>
            </div>
            <div class="templates-grid">
                <div v-for="template in templates" :key="template.id" class="template-card"
                     @click="createFromTemplate(template)">
                    <div class="template-name">{{ template.name }}</div>
                    <div class="template-desc">{{ template.description || '无描述' }}</div>
                    <div class="template-usage">使用 {{ template.usage_count || 0 }} 次</div>
                </div>
                <div class="template-card add-template" @click="showCreateTemplateDialog = true">
                    <el-icon class="add-icon"><Plus /></el-icon>
                    <div>新建模板</div>
                </div>
            </div>
        </div>

        <!-- 菜单列表 -->
        <div class="menus-section">
            <div class="section-header">
                <h4>菜单列表</h4>
                <div class="filter-controls">
                    <el-select v-model="filterMealType" size="small" placeholder="餐次" clearable style="width: 100px;">
                        <el-option label="早餐" value="breakfast" />
                        <el-option label="午餐" value="lunch" />
                        <el-option label="晚餐" value="dinner" />
                        <el-option label="夜宵" value="snack" />
                    </el-select>
                </div>
            </div>

            <!-- 加载状态 -->
            <div v-if="loading" class="loading-state">
                <el-skeleton :rows="3" animated />
            </div>

            <!-- 菜单卡片 -->
            <div v-else-if="filteredMenus.length" class="menus-grid">
                <div v-for="menu in filteredMenus" :key="menu.id" class="menu-card"
                     :class="{ 'active': menu.is_active }">
                    
                    <!-- 菜单头部 -->
                    <div class="menu-header">
                        <div class="menu-info">
                            <h5 class="menu-name">{{ menu.name }}</h5>
                            <div class="menu-meta">
                                <el-tag :type="getMealTypeColor(menu.meal_type)" size="small">
                                    {{ getMealTypeLabel(menu.meal_type) }}
                                </el-tag>
                                <span class="menu-date">{{ formatDate(menu.date) }}</span>
                            </div>
                        </div>
                        <div class="menu-status">
                            <el-tag v-if="menu.is_active" type="success" size="small">已上架</el-tag>
                            <el-tag v-else-if="menu.status === 'published'" type="warning" size="small">已发布</el-tag>
                            <el-tag v-else type="info" size="small">草稿</el-tag>
                        </div>
                    </div>

                    <!-- 菜单统计 -->
                    <div class="menu-stats">
                        <div class="stat-item">
                            <span class="stat-value">{{ menu.total_dishes || 0 }}</span>
                            <span class="stat-label">菜品</span>
                        </div>
                        <div class="stat-item">
                            <span class="stat-value">¥{{ menu.avg_price || 0 }}</span>
                            <span class="stat-label">均价</span>
                        </div>
                    </div>

                    <!-- 菜单操作 -->
                    <div class="menu-actions">
                        <el-button size="small" @click="editMenuDishes(menu)">
                            <el-icon><Edit /></el-icon>编辑菜品
                        </el-button>
                        <el-button v-if="!menu.is_active" type="success" size="small" 
                                   @click="quickPublishMenu(menu)">
                            <el-icon><Top /></el-icon>快速上架
                        </el-button>
                        <el-button v-else type="warning" size="small" @click="unpublishMenu(menu)">
                            <el-icon><Bottom /></el-icon>下架
                        </el-button>
                        
                        <el-dropdown @command="handleMenuAction">
                            <el-button size="small" link>
                                <el-icon><MoreFilled /></el-icon>
                            </el-button>
                            <template #dropdown>
                                <el-dropdown-menu>
                                    <el-dropdown-item :command="{action: 'edit', menu}">编辑菜单</el-dropdown-item>
                                    <el-dropdown-item :command="{action: 'duplicate', menu}">复制菜单</el-dropdown-item>
                                    <el-dropdown-item :command="{action: 'save-template', menu}">保存为模板</el-dropdown-item>
                                    <el-dropdown-item :command="{action: 'delete', menu}" divided>删除菜单</el-dropdown-item>
                                </el-dropdown-menu>
                            </template>
                        </el-dropdown>
                    </div>
                </div>
            </div>

            <!-- 空状态 -->
            <div v-else class="empty-state">
                <el-empty description="暂无菜单" :image-size="100">
                    <el-button type="primary" size="small" @click="showCreateDialog = true">
                        创建第一个菜单
                    </el-button>
                </el-empty>
            </div>
        </div>

        <!-- 创建/编辑菜单对话框 -->
        <el-dialog v-model="showCreateDialog" :title="editingMenu ? '编辑菜单' : '创建菜单'" 
                   width="75%" destroy-on-close class="menu-dialog">
            <el-form :model="menuForm" :rules="menuRules" ref="menuFormRef" label-width="70px">
                <el-form-item label="菜单名称" prop="name">
                    <el-input v-model="menuForm.name" placeholder="请输入菜单名称" />
                </el-form-item>
                <el-form-item label="日期" prop="date">
                    <el-date-picker v-model="menuForm.date" type="date" placeholder="选择日期" 
                                    format="YYYY-MM-DD" value-format="YYYY-MM-DD" style="width: 100%" />
                </el-form-item>
                <el-form-item label="餐次" prop="meal_type">
                    <el-select v-model="menuForm.meal_type" placeholder="选择餐次" style="width: 100%">
                        <el-option label="早餐" value="breakfast" />
                        <el-option label="午餐" value="lunch" />
                        <el-option label="晚餐" value="dinner" />
                        <el-option label="夜宵" value="snack" />
                    </el-select>
                </el-form-item>
                <el-form-item label="描述" prop="description">
                    <el-input v-model="menuForm.description" type="textarea" placeholder="菜单描述（可选）" />
                </el-form-item>
            </el-form>
            <template #footer>
                <el-button @click="cancelCreate">取消</el-button>
                <el-button type="primary" @click="confirmCreate" :loading="creating">
                    {{ creating ? '创建中...' : '确定' }}
                </el-button>
            </template>
        </el-dialog>

        <!-- 菜单内菜品编辑对话框 -->
        <MenuDishEditor 
            v-model="showDishEditor"
            :menu="selectedMenu"
            :window-id="windowId"
            @menu-updated="handleMenuUpdated"
        />

        <!-- 创建模板对话框 -->
        <el-dialog v-model="showCreateTemplateDialog" title="创建菜单模板" width="75%" destroy-on-close class="menu-dialog">
            <el-form :model="templateForm" ref="templateFormRef" label-width="70px">
                <el-form-item label="模板名称" required>
                    <el-input v-model="templateForm.name" placeholder="请输入模板名称" />
                </el-form-item>
                <el-form-item label="模板描述">
                    <el-input v-model="templateForm.description" type="textarea" placeholder="模板描述（可选）" />
                </el-form-item>
                <el-form-item label="适用餐次">
                    <el-select v-model="templateForm.meal_type" placeholder="选择餐次" clearable style="width: 100%">
                        <el-option label="早餐" value="breakfast" />
                        <el-option label="午餐" value="lunch" />
                        <el-option label="晚餐" value="dinner" />
                        <el-option label="夜宵" value="snack" />
                    </el-select>
                </el-form-item>
            </el-form>
            <template #footer>
                <el-button @click="showCreateTemplateDialog = false">取消</el-button>
                <el-button type="primary" @click="createTemplate">确定</el-button>
            </template>
        </el-dialog>
    </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Document, Refresh, Edit, Top, Bottom, MoreFilled } from '@element-plus/icons-vue'
import MenuDishEditor from './MenuDishEditor.vue'
import { mobileMenuAPI } from '@/api/mobileMenu'

const props = defineProps({
    windowId: {
        type: Number,
        required: true
    },
    windowInfo: {
        type: Object,
        default: () => ({})
    }
})

const emit = defineEmits(['menu-published', 'refresh-dishes'])

// 响应式数据
const loading = ref(false)
const showTemplates = ref(false)
const showCreateDialog = ref(false)
const showDishEditor = ref(false)
const showCreateTemplateDialog = ref(false)
const creating = ref(false)

// 菜单和模板数据
const menus = ref([])
const templates = ref([])
const selectedMenu = ref(null)
const editingMenu = ref(null)

// 筛选条件
const filterMealType = ref('')

// 表单数据
const menuForm = ref({
    name: '',
    date: '',
    meal_type: '',
    description: ''
})

const templateForm = ref({
    name: '',
    description: '',
    meal_type: ''
})

// 表单引用
const menuFormRef = ref(null)
const templateFormRef = ref(null)

// 表单验证规则
const menuRules = {
    name: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
    date: [{ required: true, message: '请选择日期', trigger: 'change' }],
    meal_type: [{ required: true, message: '请选择餐次', trigger: 'change' }]
}

// 筛选后的菜单
const filteredMenus = computed(() => {
    if (!filterMealType.value) return menus.value
    return menus.value.filter(menu => menu.meal_type === filterMealType.value)
})

// 加载菜单列表
const loadMenus = async () => {
    try {
        loading.value = true
        const response = await mobileMenuAPI.getWindowMenus({ windowId: props.windowId })
        if (response.code === 200) {
            menus.value = response.data || []
        } else {
            throw new Error(response.message || '获取菜单失败')
        }
    } catch (error) {
        console.error('加载菜单失败:', error)
        ElMessage.error('加载菜单失败: ' + error.message)
    } finally {
        loading.value = false
    }
}

// 加载模板
const loadTemplates = async () => {
    try {
        showTemplates.value = true
        const response = await mobileMenuAPI.getMenuTemplates({ windowId: props.windowId })
        if (response.code === 200) {
            templates.value = response.data || []
        }
    } catch (error) {
        console.error('加载模板失败:', error)
        ElMessage.error('加载模板失败')
    }
}

// 获取餐次标签
const getMealTypeLabel = (mealType) => {
    const map = {
        breakfast: '早餐',
        lunch: '午餐', 
        dinner: '晚餐',
        snack: '夜宵'
    }
    return map[mealType] || mealType
}

// 获取餐次颜色
const getMealTypeColor = (mealType) => {
    const map = {
        breakfast: 'warning',
        lunch: 'success',
        dinner: 'primary', 
        snack: 'info'
    }
    return map[mealType] || 'info'
}

// 格式化日期
const formatDate = (date) => {
    if (!date) return ''
    return new Date(date).toLocaleDateString('zh-CN')
}

// 快速上架菜单
const quickPublishMenu = async (menu) => {
    try {
        await ElMessageBox.confirm(`确定要将菜单"${menu.name}"设为上架状态吗？`, '确认上架', {
            type: 'warning'
        })
        
        const response = await mobileMenuAPI.quickPublishMenu(menu.id)
        if (response.code === 200) {
            ElMessage.success('菜单上架成功')
            loadMenus()
            emit('menu-published', menu)
        } else {
            throw new Error(response.message || '上架失败')
        }
    } catch (error) {
        if (error !== 'cancel') {
            console.error('上架菜单失败:', error)
            ElMessage.error('上架失败: ' + error.message)
        }
    }
}

// 下架菜单
const unpublishMenu = async (menu) => {
    try {
        await ElMessageBox.confirm(`确定要下架菜单"${menu.name}"吗？`, '确认下架', {
            type: 'warning'
        })
        
        const response = await mobileMenuAPI.unpublishMenu(menu.id)
        if (response.code === 200) {
            ElMessage.success('菜单下架成功')
            loadMenus()
        } else {
            throw new Error(response.message || '下架失败')
        }
    } catch (error) {
        if (error !== 'cancel') {
            console.error('下架菜单失败:', error)
            ElMessage.error('下架失败: ' + error.message)
        }
    }
}

// 编辑菜单中的菜品
const editMenuDishes = (menu) => {
    selectedMenu.value = menu
    showDishEditor.value = true
}

// 处理菜单操作
const handleMenuAction = async ({ action, menu }) => {
    switch (action) {
        case 'edit':
            editMenu(menu)
            break
        case 'duplicate':
            duplicateMenu(menu)
            break
        case 'save-template':
            saveAsTemplate(menu)
            break
        case 'delete':
            deleteMenu(menu)
            break
    }
}

// 编辑菜单
const editMenu = (menu) => {
    editingMenu.value = menu
    menuForm.value = {
        name: menu.name,
        date: menu.date,
        meal_type: menu.meal_type,
        description: menu.description || ''
    }
    showCreateDialog.value = true
}

// 复制菜单
const duplicateMenu = async (menu) => {
    try {
        const response = await mobileMenuAPI.duplicateMenu(menu.id, {
            name: menu.name + ' - 副本',
            date: new Date().toISOString().split('T')[0]
        })
        if (response.code === 200) {
            ElMessage.success('菜单复制成功')
            loadMenus()
        } else {
            throw new Error(response.message || '复制失败')
        }
    } catch (error) {
        console.error('复制菜单失败:', error)
        ElMessage.error('复制失败: ' + error.message)
    }
}

// 保存为模板
const saveAsTemplate = async (menu) => {
    try {
        const { value: templateName } = await ElMessageBox.prompt('请输入模板名称', '保存为模板', {
            confirmButtonText: '保存',
            cancelButtonText: '取消',
            inputValue: menu.name + ' 模板'
        })
        
        const response = await mobileMenuAPI.saveMenuAsTemplate(menu.id, {
            name: templateName,
            description: '基于菜单 ' + menu.name + ' 创建的模板'
        })
        
        if (response.code === 200) {
            ElMessage.success('模板保存成功')
            if (showTemplates.value) {
                loadTemplates()
            }
        } else {
            throw new Error(response.message || '保存失败')
        }
    } catch (error) {
        if (error !== 'cancel') {
            console.error('保存模板失败:', error)
            ElMessage.error('保存失败: ' + error.message)
        }
    }
}

// 删除菜单
const deleteMenu = async (menu) => {
    try {
        await ElMessageBox.confirm(`确定要删除菜单"${menu.name}"吗？此操作不可恢复。`, '确认删除', {
            type: 'error'
        })
        
        const response = await mobileMenuAPI.deleteMenu(menu.id)
        if (response.code === 200) {
            ElMessage.success('菜单删除成功')
            loadMenus()
        } else {
            throw new Error(response.message || '删除失败')
        }
    } catch (error) {
        if (error !== 'cancel') {
            console.error('删除菜单失败:', error)
            ElMessage.error('删除失败: ' + error.message)
        }
    }
}

// 基于模板创建菜单
const createFromTemplate = async (template) => {
    try {
        const today = new Date().toISOString().split('T')[0]
        const response = await mobileMenuAPI.createMenuFromTemplate(template.id, {
            name: template.name + ' - ' + today,
            date: today,
            window_id: props.windowId
        })
        
        if (response.code === 200) {
            ElMessage.success('基于模板创建菜单成功')
            loadMenus()
        } else {
            throw new Error(response.message || '创建失败')
        }
    } catch (error) {
        console.error('基于模板创建菜单失败:', error)
        ElMessage.error('创建失败: ' + error.message)
    }
}

// 确认创建/编辑菜单
const confirmCreate = async () => {
    try {
        // 表单验证
        if (!menuFormRef.value) {
            ElMessage.error('表单引用未找到')
            return
        }
        
        await menuFormRef.value.validate()
        creating.value = true
        
        // 准备菜单数据
        const menuData = {
            ...menuForm.value,
            window_id: props.windowId
        }
        
        let response
        if (editingMenu.value) {
            // 编辑模式
            response = await mobileMenuAPI.updateMenu(editingMenu.value.id, menuData)
            if (response.code === 200) {
                ElMessage.success('菜单更新成功')
            } else {
                throw new Error(response.message || '更新失败')
            }
        } else {
            // 创建模式
            response = await mobileMenuAPI.createMenu(menuData)
            if (response.code === 200) {
                ElMessage.success('菜单创建成功')
            } else {
                throw new Error(response.message || '创建失败')
            }
        }
        
        // 成功后关闭对话框并刷新列表
        showCreateDialog.value = false
        await loadMenus()
        
    } catch (error) {
        console.error('保存菜单失败:', error)
        ElMessage.error('保存失败: ' + (error.message || '未知错误'))
    } finally {
        creating.value = false
    }
}

// 取消创建
const cancelCreate = () => {
    showCreateDialog.value = false
    editingMenu.value = null
    
    // 重置表单
    if (menuFormRef.value) {
        menuFormRef.value.resetFields()
    }
    
    menuForm.value = {
        name: '',
        date: '',
        meal_type: '',
        description: ''
    }
}

// 创建模板
const createTemplate = async () => {
    try {
        // 表单验证
        if (!templateForm.value.name) {
            ElMessage.error('请输入模板名称')
            return
        }
        
        creating.value = true
        
        const templateData = {
            ...templateForm.value,
            window_id: props.windowId
        }
        
        const response = await mobileMenuAPI.createMenuTemplate(templateData)
        if (response.code === 200) {
            ElMessage.success('模板创建成功')
            showCreateTemplateDialog.value = false
            
            // 重置表单
            templateForm.value = {
                name: '',
                description: '',
                meal_type: ''
            }
            
            // 如果模板面板已打开，则刷新模板列表
            if (showTemplates.value) {
                await loadTemplates()
            }
        } else {
            throw new Error(response.message || '创建失败')
        }
    } catch (error) {
        console.error('创建模板失败:', error)
        ElMessage.error('创建失败: ' + (error.message || '未知错误'))
    } finally {
        creating.value = false
    }
}

// 处理菜单更新事件
const handleMenuUpdated = async (updatedMenu) => {
    try {
        ElMessage.success('菜单菜品更新成功')
        // 刷新菜单列表以获取最新数据
        await loadMenus()
        // 通知父组件菜单已更新
        emit('refresh-dishes')
    } catch (error) {
        console.error('处理菜单更新失败:', error)
        ElMessage.error('更新失败，请刷新页面重试')
    }
}

// 组件挂载
onMounted(() => {
    // 只有在有窗口ID时才加载菜单
    if (props.windowId) {
        loadMenus()
    } else {
        console.error('MenuManagement: windowId is required')
    }
})

// 监听窗口ID变化
watch(() => props.windowId, () => {
    loadMenus()
})
</script>

<style scoped>
.menu-management {
    height: 100%;
    display: flex;
    flex-direction: column;
    background: #f5f7fa;
}

.operation-bar {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 12px 16px;
    background: #fff;
    border-bottom: 1px solid #ebeef5;
}

.operation-left,
.operation-right {
    display: flex;
    gap: 6px;
}

.templates-section,
.menus-section {
    flex: 1;
    padding: 12px 16px;
    overflow: auto;
}

.section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 12px;
}

.section-header h4 {
    margin: 0;
    font-size: 16px;
    font-weight: 600;
    color: #303133;
}

.filter-controls {
    display: flex;
    gap: 6px;
    align-items: center;
}

.templates-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
    gap: 10px;
    margin-bottom: 20px;
}

.template-card {
    background: #fff;
    border: 1px solid #ebeef5;
    border-radius: 8px;
    padding: 12px;
    cursor: pointer;
    transition: all 0.2s;
    min-height: 90px;
    display: flex;
    flex-direction: column;
    justify-content: center;
}

.template-card:hover {
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    border-color: #409eff;
}

.template-card.add-template {
    border: 2px dashed #dcdfe6;
    color: #909399;
    align-items: center;
    text-align: center;
}

.template-card.add-template:hover {
    border-color: #409eff;
    color: #409eff;
}

.add-icon {
    font-size: 24px;
    margin-bottom: 8px;
}

.template-name {
    font-weight: 600;
    color: #303133;
    margin-bottom: 6px;
}

.template-desc {
    font-size: 12px;
    color: #909399;
    margin-bottom: 6px;
}

.template-usage {
    font-size: 12px;
    color: #67c23a;
}

.menus-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
    gap: 12px;
}

.menu-card {
    background: #fff;
    border: 1px solid #ebeef5;
    border-radius: 12px;
    padding: 14px;
    transition: all 0.2s;
}

.menu-card:hover {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.menu-card.active {
    border-color: #67c23a;
    box-shadow: 0 0 0 2px rgba(103, 194, 58, 0.2);
}

.menu-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 12px;
}

.menu-info {
    flex: 1;
}

.menu-name {
    margin: 0 0 6px 0;
    font-size: 16px;
    font-weight: 600;
    color: #303133;
    line-height: 1.2;
}

.menu-meta {
    display: flex;
    gap: 6px;
    align-items: center;
    flex-wrap: wrap;
}

.menu-date {
    font-size: 12px;
    color: #909399;
}

.menu-status {
    flex-shrink: 0;
}

.menu-stats {
    display: flex;
    justify-content: space-around;
    margin-bottom: 12px;
    padding: 10px 0;
    border-top: 1px solid #f0f2f5;
    border-bottom: 1px solid #f0f2f5;
}

.stat-item {
    text-align: center;
}

.stat-value {
    display: block;
    font-size: 18px;
    font-weight: 600;
    color: #303133;
    line-height: 1;
}

.stat-label {
    font-size: 12px;
    color: #909399;
    margin-top: 4px;
}

.menu-actions {
    display: flex;
    gap: 6px;
    flex-wrap: wrap;
}

.menu-actions .el-button {
    flex: 1;
    min-width: 0;
}

.loading-state {
    padding: 16px;
}

.empty-state {
    display: flex;
    justify-content: center;
    align-items: center;
    padding: 32px;
    text-align: center;
}

/* 菜单对话框样式 */
.menu-dialog {
    /* 强制设置z-index确保在底部导航栏之上 */
    z-index: 1001 !important;
}

.menu-dialog :deep(.el-overlay) {
    z-index: 1001 !important;
}

.menu-dialog :deep(.el-dialog) {
    border-radius: 16px;
    /* 向上移动60px到更高位置 */
    margin-top: calc(15vh - 60px) !important;
    margin-bottom: 80px !important;
    /* 限制最大高度，避免被底部导航栏遮挡 */
    max-height: calc(100vh - 120px);
    display: flex;
    flex-direction: column;
    overflow: hidden;
    position: relative;
    z-index: 1002 !important;
}

.menu-dialog :deep(.el-dialog__header) {
    padding: 20px 20px 16px;
    text-align: center;
    flex-shrink: 0;
    background: white;
    border-radius: 16px 16px 0 0;
    border-bottom: 1px solid #f0f2f5;
}

.menu-dialog :deep(.el-dialog__title) {
    font-size: 18px;
    font-weight: 600;
    color: #303133;
}

.menu-dialog :deep(.el-dialog__body) {
    padding: 20px;
    overflow-y: auto;
    flex: 1;
    /* 移动端滚动优化 */
    -webkit-overflow-scrolling: touch;
    touch-action: pan-y;
    min-height: 200px;
}

.menu-dialog :deep(.el-dialog__footer) {
    padding: 16px 20px 20px;
    flex-shrink: 0;
    background: white;
    border-radius: 0 0 16px 16px;
    border-top: 1px solid #f0f2f5;
    display: flex;
    gap: 12px;
    justify-content: flex-end;
}

.menu-dialog :deep(.el-dialog__footer .el-button) {
    min-width: 80px;
    border-radius: 8px;
}

/* 移动端适配 */
@media (max-width: 768px) {
    .operation-bar {
        padding: 10px 12px;
    }
    
    .templates-section,
    .menus-section {
        padding: 10px 12px;
    }
    
    .templates-grid,
    .menus-grid {
        grid-template-columns: 1fr;
        gap: 10px;
    }
    
    .section-header {
        flex-direction: column;
        align-items: flex-start;
        gap: 6px;
        margin-bottom: 10px;
    }
    
    .filter-controls {
        width: 100%;
        justify-content: flex-end;
    }
    
    .menu-actions {
        flex-direction: column;
    }
    
    .menu-actions .el-button {
        width: 100%;
    }
    
    .operation-left,
    .operation-right {
        gap: 4px;
    }
    
    .operation-left .el-button,
    .operation-right .el-button {
        font-size: 12px;
        padding: 6px 10px;
    }
    
    /* 移动端菜单对话框优化 */
    .menu-dialog :deep(.el-dialog) {
        width: 95% !important;
        margin: 0px !important;
        /* 移动端贴顶显示，留出更多空间 */
        max-height: calc(100vh - 90px) !important;
        margin-top: 0px !important;
        margin-bottom: 90px !important;
    }
    
    .menu-dialog :deep(.el-dialog__header) {
        padding: 14px 14px 10px;
    }
    
    .menu-dialog :deep(.el-dialog__body) {
        padding: 14px;
        max-height: calc(100vh - 200px);
    }
    
    .menu-dialog :deep(.el-dialog__footer) {
        padding: 10px 14px 14px;
        flex-direction: column;
        gap: 6px;
    }
    
    .menu-dialog :deep(.el-dialog__footer .el-button) {
        width: 100%;
        margin: 0;
    }
    
    .template-card,
    .menu-card {
        padding: 12px;
    }
    
    .empty-state {
        padding: 24px;
    }
}

/* 响应式网格调整 */
@media (min-width: 769px) and (max-width: 1024px) {
    .templates-grid {
        grid-template-columns: repeat(3, 1fr);
    }
    
    .menus-grid {
        grid-template-columns: repeat(2, 1fr);
    }
}

@media (min-width: 1025px) {
    .templates-grid {
        grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
    }
    
    .menus-grid {
        grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
    }
}
</style> 