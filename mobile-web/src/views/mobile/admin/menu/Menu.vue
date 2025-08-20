<template>
    <div class="menu-container">
        <div class="mobile-menu">
            <!-- 页面头部 -->
            <div class="page-header">
                <div class="header-content">
                    <h1 class="page-title">菜单管理</h1>
                    <div v-if="windowInfo" class="window-badge">{{ windowInfo.name }}</div>
                </div>
            </div>
            
            <!-- 无窗口权限提示 -->
            <div v-if="noWindowAccess" class="no-access-container">
                <el-empty description="您没有窗口权限">
                    <template #description>
                        <p>您没有被分配窗口权限，无法使用菜单管理功能</p>
                        <p>请联系管理员分配窗口权限</p>
                    </template>
                    <el-button type="primary" @click="$router.push('/m/admin/orders')">返回工作台</el-button>
                </el-empty>
            </div>
            
            <!-- 有窗口权限时显示内容 -->
            <template v-else-if="currentWindowId">
                <!-- 标签页导航 -->
                <div class="tab-navigation">
                    <div class="mobile-tabs">
                        <div 
                            class="tab-item" 
                            :class="{ active: activeTab === 'menus' }"
                            @click="handleTabChange('menus')"
                        >
                            <el-icon><Calendar /></el-icon>
                            <span>菜单管理</span>
                        </div>
                        <div 
                            class="tab-item" 
                            :class="{ active: activeTab === 'dishes' }"
                            @click="handleTabChange('dishes')"
                        >
                            <el-icon><Food /></el-icon>
                            <span>菜品管理</span>
                        </div>
                    </div>
                </div>
                
                <!-- 主内容区域 -->
                <div class="content-area">
                    <!-- 菜单管理 -->
                    <div v-show="activeTab === 'menus'" class="tab-content">
                        <MenuManagement 
                            :window-id="currentWindowId"
                            :window-info="windowInfo"
                            @menu-published="handleMenuPublished"
                            @refresh-dishes="loadDishes"
                        />
                    </div>
                    
                    <!-- 菜品管理 -->
                    <div v-show="activeTab === 'dishes'" class="tab-content">
                        <DishManagement 
                            :window-id="currentWindowId"
                            :window-info="windowInfo"
                            :selected-date="selectedDate"
                            :dishes="dishes"
                            :categories="categories"
                            :loading="loading"
                        />
                    </div>
                </div>
            </template>
            
            <!-- 加载中提示 -->
            <div v-else class="loading-container">
                <el-empty description="加载中...">
                    <template #description>
                        <p>正在获取窗口信息，请稍候...</p>
                    </template>
                </el-empty>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Management, Menu as MenuIcon } from '@element-plus/icons-vue'
import MenuManagement from './MenuManagement.vue'
import DishManagement from './DishManagement.vue'
import { mobileMenuAPI } from '@/api/mobileMenu'

// 当前激活的标签页
const activeTab = ref('menus')

// 窗口信息
const currentWindowId = ref(null)
const windowInfo = ref(null)
const noWindowAccess = ref(false)

// 菜品相关数据
const selectedDate = ref(new Date())
const dishes = ref([])
const categories = ref([])
const loading = ref(false)

// 获取当前窗口信息
const loadWindowInfo = async () => {
    try {
        // 从本地存储获取用户信息
        const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
        if (userInfo.windowId) {
            currentWindowId.value = userInfo.windowId
            
            // 获取窗口详细信息
            const response = await mobileMenuAPI.getWindowInfo(currentWindowId.value)
            if (response.code === 200 && response.data) {
                windowInfo.value = response.data
            }
        } else {
            // 如果没有窗口ID，标记为无权限
            noWindowAccess.value = true
            ElMessage.error('您没有被分配窗口权限，无法使用菜单管理功能')
            console.warn('用户未被分配窗口ID，无法使用菜单管理功能')
        }
    } catch (error) {
        console.error('获取窗口信息失败:', error)
        ElMessage.error('获取窗口信息失败')
        noWindowAccess.value = true
    }
}

// 初始化加载分类数据
const loadCategories = async () => {
    try {
        // 直接传递windowId值，现在它始终有值
        const response = await mobileMenuAPI.getDishCategories(currentWindowId.value)
        if (response.code === 200 && response.data) {
            categories.value = response.data
        }
    } catch (error) {
        console.error('获取分类失败:', error)
        ElMessage.error('获取分类失败')
    }
}

// 加载菜品数据
const loadDishes = async () => {
    try {
        loading.value = true
        const params = {
            window_id: currentWindowId.value,
            page: 1,
            size: 100
        }
        
        // 如果选择了特定日期，添加日期参数
        if (selectedDate.value) {
            params.date = selectedDate.value.toISOString().split('T')[0]
        }
        
        const response = await mobileMenuAPI.getDishes(params)
        if (response.code === 200) {
            dishes.value = response.data?.items || []
        } else {
            ElMessage.error('获取菜品列表失败：' + (response.message || '未知错误'))
        }
    } catch (error) {
        console.error('获取菜品列表失败:', error)
        ElMessage.error('获取菜品列表失败')
    } finally {
        loading.value = false
    }
}

// 标签页切换处理
const handleTabChange = (tabName) => {
    console.log('切换到标签页:', tabName)
    activeTab.value = tabName
    if (tabName === 'dishes') {
        // 切换到菜品管理时，刷新菜品数据
        loadDishes()
    }
}

// 菜单发布成功后的处理
const handleMenuPublished = (menuData) => {
    ElMessage.success(`菜单 "${menuData.name}" 已成功上架`)
    // 如果当前在菜品管理页面，刷新菜品数据
    if (activeTab.value === 'dishes') {
        loadDishes()
    }
}

// 页面初始化
onMounted(async () => {
    // 先获取窗口信息
    await loadWindowInfo()
    
    // 只有在有窗口权限时才加载数据
    if (currentWindowId.value) {
        await loadCategories()
        await loadDishes()
    }
})
</script>

<style scoped>
.menu-container {
    height: 100vh;
    background: #f8f9fa;
    overflow: hidden;
    display: flex;
    flex-direction: column;
}

.mobile-menu {
    height: 100%;
    display: flex;
    flex-direction: column;
}

/* 头部优化 */
.page-header {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    padding: 20px 16px 16px;
    color: white;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.header-content {
    display: flex;
    align-items: center;
    justify-content: space-between;
}

.page-title {
    margin: 0;
    font-size: 20px;
    font-weight: 600;
    color: white;
}

.window-badge {
    background: rgba(255, 255, 255, 0.2);
    padding: 4px 12px;
    border-radius: 12px;
    font-size: 12px;
    font-weight: 500;
    color: white;
    backdrop-filter: blur(10px);
}

/* 标签页导航优化 */
.tab-navigation {
    background: white;
    border-bottom: 1px solid #ebeef5;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.mobile-tabs {
    display: flex;
    padding: 0 16px;
}

.tab-item {
    flex: 1;
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 16px 8px;
    cursor: pointer;
    transition: all 0.3s ease;
    border-bottom: 3px solid transparent;
    min-height: 72px;
    justify-content: center;
}

.tab-item:hover {
    background: #f8f9fa;
}

.tab-item.active {
    border-bottom-color: #409eff;
    background: #f0f7ff;
}

.tab-icon {
    font-size: 24px;
    margin-bottom: 4px;
    line-height: 1;
}

.tab-label {
    font-size: 14px;
    font-weight: 500;
    color: #606266;
    text-align: center;
}

.tab-item.active .tab-label {
    color: #409eff;
    font-weight: 600;
}

/* 内容区域 */
.content-area {
    flex: 1;
    overflow: hidden;
    background: #f8f9fa;
}

.tab-content {
    height: 100%;
    overflow: auto;
    -webkit-overflow-scrolling: touch;
}

/* 移动端响应式优化 */
@media (max-width: 768px) {
    .page-header {
        padding: 16px 12px 12px;
    }
    
    .page-title {
        font-size: 18px;
    }
    
    .window-badge {
        font-size: 11px;
        padding: 3px 8px;
    }
    
    .mobile-tabs {
        padding: 0 8px;
    }
    
    .tab-item {
        padding: 12px 4px;
        min-height: 64px;
    }
    
    .tab-icon {
        font-size: 20px;
    }
    
    .tab-label {
        font-size: 12px;
    }
}

/* 超小屏幕适配 */
@media (max-width: 480px) {
    .header-content {
        flex-direction: column;
        gap: 8px;
    }
    
    .tab-icon {
        font-size: 18px;
    }
    
    .tab-label {
        font-size: 11px;
    }
}

/* 无权限提示样式 */
.no-access-container {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    height: calc(100vh - 100px);
    padding: 20px;
    text-align: center;
}

.no-access-container p {
    margin: 5px 0;
    color: #606266;
}

.loading-container {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    height: calc(100vh - 100px);
    padding: 20px;
    text-align: center;
}

.loading-container p {
    margin: 5px 0;
    color: #606266;
}
</style>