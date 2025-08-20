<template>
    <div class="dish-management">
        <!-- 顶部快速操作区域 -->
        <div class="quick-actions">
            <div class="action-row">
                <el-button type="primary" size="large" @click="showCreateDialog = true" class="primary-btn">
                    <el-icon><Plus /></el-icon>
                    添加菜品
                </el-button>
                <el-button size="large" @click="loadDishes" class="refresh-btn">
                    <el-icon><Refresh /></el-icon>
                </el-button>
            </div>
        </div>

        <!-- 搜索和筛选区域 -->
        <div class="filter-section">
            <div class="search-box">
                <el-input 
                    v-model="searchKeyword" 
                    placeholder="搜索菜品名称..." 
                    size="large"
                    clearable
                    @input="handleSearch">
                    <template #prefix>
                        <el-icon><Search /></el-icon>
                    </template>
                </el-input>
            </div>
            
            <div class="filter-tabs">
                <div class="filter-item" 
                     :class="{ active: filterStatus === '' }"
                     @click="filterStatus = ''">
                    全部
                </div>
                <div class="filter-item" 
                     :class="{ active: filterStatus === '1' }"
                     @click="filterStatus = '1'">
                    在售
                </div>
                <div class="filter-item" 
                     :class="{ active: filterStatus === '0' }"
                     @click="filterStatus = '0'">
                    下架
                </div>
            </div>

            <!-- 分类筛选 -->
            <div class="category-filter" v-if="categories.length">
                <div class="category-scroll">
                    <div class="category-item" 
                         :class="{ active: !filterCategory }"
                         @click="filterCategory = null">
                        全部分类
                    </div>
                    <div v-for="category in categories" 
                         :key="category.id"
                         class="category-item" 
                         :class="{ active: filterCategory === category.id }"
                         @click="filterCategory = category.id">
                        {{ category.icon }} {{ category.name }}
                    </div>
                </div>
            </div>
        </div>

        <!-- 菜品列表 -->
        <div class="dishes-section">
            <!-- 加载状态 -->
            <div v-if="loading" class="loading-state">
                <div class="loading-skeleton">
                    <div v-for="i in 3" :key="i" class="skeleton-card">
                        <div class="skeleton-image"></div>
                        <div class="skeleton-content">
                            <div class="skeleton-title"></div>
                            <div class="skeleton-price"></div>
                        </div>
                    </div>
                </div>
            </div>

            <!-- 菜品网格 -->
            <div v-else-if="filteredDishes.length" class="dishes-grid">
                <DishCard 
                    v-for="dish in filteredDishes" 
                    :key="dish.id" 
                    :dish="dish"
                    :editable="true"
                    @edit="editDish"
                    @delete="deleteDish"
                    @toggle-status="toggleDishStatus"
                    @view-stats="viewDishStats"
                />
            </div>

            <!-- 空状态 -->
            <div v-else class="empty-state">
                <div class="empty-content">
                    <div class="empty-icon">🍽️</div>
                    <div class="empty-title">暂无菜品</div>
                    <div class="empty-desc">点击下方按钮添加第一个菜品</div>
                    <el-button type="primary" size="large" @click="showCreateDialog = true" class="empty-btn">
                        添加菜品
                    </el-button>
                </div>
            </div>
        </div>

        <!-- 分页 -->
        <div v-if="total > pageSize" class="pagination-wrapper">
            <el-pagination
                v-model:current-page="currentPage"
                v-model:page-size="pageSize"
                :total="total"
                :page-sizes="[10, 20, 50]"
                layout="prev, pager, next"
                @size-change="loadDishes"
                @current-change="loadDishes"
                small
            />
        </div>

        <!-- 创建/编辑菜品对话框 - 简化版 -->
        <el-dialog v-model="showCreateDialog" :title="editingDish ? '编辑菜品' : '添加菜品'" 
                   width="95%" destroy-on-close class="mobile-dialog">
            <el-form :model="dishForm" :rules="dishRules" ref="dishFormRef" label-width="60px" class="mobile-form">
                <el-form-item label="名称" prop="name">
                    <el-input v-model="dishForm.name" placeholder="请输入菜品名称" size="large" />
                </el-form-item>
                
                <el-form-item label="分类" prop="category_id">
                    <el-select v-model="dishForm.category_id" placeholder="选择分类" size="large" style="width: 100%">
                        <el-option v-for="category in categories" :key="category.id" 
                                   :label="category.name" :value="category.id" />
                    </el-select>
                </el-form-item>

                <div class="form-row">
                    <el-form-item label="价格" prop="price" class="price-field">
                        <el-input v-model.number="dishForm.price" placeholder="0.00" size="large">
                            <template #prepend>¥</template>
                        </el-input>
                    </el-form-item>
                    <el-form-item label="库存" prop="stock" class="stock-field">
                        <el-input v-model.number="dishForm.stock" placeholder="0" size="large" />
                    </el-form-item>
                </div>

                <el-form-item label="图片">
                    <div class="image-upload-section">
                        <el-upload
                            class="dish-uploader"
                            :action="uploadAction"
                            :headers="uploadHeaders"
                            :show-file-list="false"
                            :on-success="handleImageSuccess"
                            :before-upload="beforeImageUpload"
                        >
                            <img v-if="dishForm.image" :src="dishForm.image" class="dish-image" />
                            <div v-else class="upload-placeholder">
                                <el-icon class="upload-icon"><Plus /></el-icon>
                                <div class="upload-text">点击上传图片</div>
                            </div>
                        </el-upload>
                    </div>
                </el-form-item>

                <el-form-item label="状态">
                    <div class="status-switch">
                        <span class="status-label">{{ dishForm.is_available ? '在售' : '下架' }}</span>
                        <el-switch v-model="dishForm.is_available" size="large" />
                    </div>
                </el-form-item>

                <el-form-item label="描述">
                    <el-input v-model="dishForm.description" type="textarea" 
                              placeholder="菜品描述（可选）" :rows="2" />
                </el-form-item>
            </el-form>
            
            <template #footer>
                <div class="dialog-footer">
                    <el-button size="large" @click="cancelCreate" class="cancel-btn">取消</el-button>
                    <el-button type="primary" size="large" @click="confirmCreate" :loading="creating" class="save-btn">
                        {{ creating ? '保存中...' : '保存' }}
                    </el-button>
                </div>
            </template>
        </el-dialog>

        <!-- 菜品统计对话框 -->
        <el-dialog v-model="showStatsDialog" title="菜品统计" width="95%" destroy-on-close class="mobile-dialog">
            <div v-if="dishStats" class="dish-stats">
                <div class="stats-grid">
                    <div class="stat-card">
                        <div class="stat-value">{{ dishStats.total_sales || 0 }}</div>
                        <div class="stat-label">总销量</div>
                    </div>
                    <div class="stat-card">
                        <div class="stat-value">¥{{ dishStats.total_revenue || 0 }}</div>
                        <div class="stat-label">总收入</div>
                    </div>
                    <div class="stat-card">
                        <div class="stat-value">{{ dishStats.avg_rating || 0 }}分</div>
                        <div class="stat-label">平均评分</div>
                    </div>
                    <div class="stat-card">
                        <div class="stat-value">{{ dishStats.review_count || 0 }}</div>
                        <div class="stat-label">评价数</div>
                    </div>
                </div>
            </div>
        </el-dialog>
    </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh, Upload } from '@element-plus/icons-vue'
import DishCard from './DishCard.vue'
import { dishAPI } from '@/api/dish'

const props = defineProps({
    windowId: {
        type: Number,
        required: true
    },
    windowInfo: {
        type: Object,
        default: () => ({})
    },
    selectedDate: {
        type: Date,
        default: () => new Date()
    },
    dishes: {
        type: Array,
        default: () => []
    },
    categories: {
        type: Array,
        default: () => []
    },
    loading: {
        type: Boolean,
        default: false
    }
})

const emit = defineEmits(['load-dishes', 'load-categories'])

// 响应式数据
const dishes = ref([])
const categories = ref([])
const loading = ref(false)
const searchKeyword = ref('')
const filterCategory = ref(null)
const filterStatus = ref('')
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)

// 对话框状态
const showCreateDialog = ref(false)
const showStatsDialog = ref(false)
const editingDish = ref(null)
const creating = ref(false)
const dishStats = ref(null)

// 表单数据
const dishForm = ref({
    name: '',
    category_id: '',
    price: '',
    stock: '',
    image: '',
    description: '',
    nutrition_info: '',
    taste_tags: '',
    is_available: true
})

// 上传配置
const uploadAction = '/api/mobile/dish/upload-image'
const uploadHeaders = {
    'Authorization': `Bearer ${localStorage.getItem('token') || ''}`
}

// 表单验证规则
const dishRules = {
    name: [{ required: true, message: '请输入菜品名称', trigger: 'blur' }],
    category_id: [{ required: true, message: '请选择菜品分类', trigger: 'change' }],
    price: [{ required: true, message: '请输入价格', trigger: 'blur' }]
}

const dishFormRef = ref()

// 计算属性
const filteredDishes = computed(() => {
    let result = dishes.value

    if (searchKeyword.value) {
        result = result.filter(dish => 
            dish.name.toLowerCase().includes(searchKeyword.value.toLowerCase())
        )
    }

    if (filterCategory.value) {
        result = result.filter(dish => dish.category_id === filterCategory.value)
    }

    if (filterStatus.value !== '') {
        result = result.filter(dish => dish.is_available === (filterStatus.value === '1'))
    }

    return result
})

// 搜索防抖
let searchTimer = null
const handleSearch = () => {
    clearTimeout(searchTimer)
    searchTimer = setTimeout(() => {
        loadDishes()
    }, 500)
}

// 方法
const loadDishes = async () => {
    try {
        loading.value = true
        const params = {
            window_id: props.windowId,
            page: currentPage.value,
            size: pageSize.value,
            keyword: searchKeyword.value,
            category_id: filterCategory.value,
            is_available: filterStatus.value
        }
        
        const response = await dishAPI.getDishes(params)
        dishes.value = response.data.items || []
        total.value = response.data.total || 0
    } catch (error) {
        console.error('加载菜品失败:', error)
        ElMessage.error('加载菜品失败')
    } finally {
        loading.value = false
    }
}

const loadCategories = async () => {
    try {
        const response = await dishAPI.getCategories(props.windowId)
        categories.value = response.data || []
    } catch (error) {
        console.error('加载分类失败:', error)
    }
}

const editDish = (dish) => {
    editingDish.value = dish
    dishForm.value = { ...dish }
    showCreateDialog.value = true
}

const deleteDish = async (dish) => {
    try {
        await ElMessageBox.confirm(`确定删除菜品 "${dish.name}" 吗？`, '删除确认', {
            type: 'warning'
        })
        
        await dishAPI.deleteDish(dish.id)
        ElMessage.success('删除成功')
        loadDishes()
    } catch (error) {
        if (error !== 'cancel') {
            console.error('删除菜品失败:', error)
            ElMessage.error('删除失败')
        }
    }
}

const toggleDishStatus = async (dish) => {
    try {
        await dishAPI.updateDishStatus(dish.id, !dish.is_available)
        ElMessage.success(dish.is_available ? '已下架' : '已上架')
        loadDishes()
    } catch (error) {
        console.error('状态更新失败:', error)
        ElMessage.error('操作失败')
    }
}

const viewDishStats = async (dish) => {
    try {
        const response = await dishAPI.getDishStats(dish.id)
        dishStats.value = response.data
        showStatsDialog.value = true
    } catch (error) {
        console.error('获取统计失败:', error)
        ElMessage.error('获取统计失败')
    }
}

const confirmCreate = async () => {
    try {
        await dishFormRef.value.validate()
        creating.value = true
        
        const data = { ...dishForm.value, window_id: props.windowId }
        
        if (editingDish.value) {
            await dishAPI.updateDish(editingDish.value.id, data)
            ElMessage.success('更新成功')
        } else {
            await dishAPI.createDish(data)
            ElMessage.success('创建成功')
        }
        
        showCreateDialog.value = false
        loadDishes()
    } catch (error) {
        console.error('保存失败:', error)
        ElMessage.error('保存失败')
    } finally {
        creating.value = false
    }
}

const cancelCreate = () => {
    showCreateDialog.value = false
    editingDish.value = null
    dishForm.value = {
        name: '',
        category_id: '',
        price: '',
        stock: '',
        image: '',
        description: '',
        nutrition_info: '',
        taste_tags: '',
        is_available: true
    }
}

const handleImageSuccess = (response) => {
    if (response.code === 200) {
        dishForm.value.image = response.data.url
        ElMessage.success('图片上传成功')
    } else {
        ElMessage.error('图片上传失败')
    }
}

const beforeImageUpload = (file) => {
    const isJPG = file.type === 'image/jpeg' || file.type === 'image/png'
    const isLt2M = file.size / 1024 / 1024 < 2

    if (!isJPG) {
        ElMessage.error('只能上传 JPG/PNG 格式的图片!')
        return false
    }
    if (!isLt2M) {
        ElMessage.error('图片大小不能超过 2MB!')
        return false
    }
    return true
}

// 监听筛选条件变化
watch([filterCategory, filterStatus], () => {
    currentPage.value = 1
    loadDishes()
})

// 组件挂载
onMounted(() => {
    // 只有在有窗口ID时才加载数据
    if (props.windowId) {
        loadCategories()
        loadDishes()
    } else {
        console.error('DishManagement: windowId is required')
    }
})
</script>

<style scoped>
.dish-management {
    padding: 0;
    background: #f8f9fa;
    min-height: 100%;
}

/* 快速操作区域 */
.quick-actions {
    background: white;
    padding: 16px;
    margin-bottom: 8px;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.action-row {
    display: flex;
    gap: 12px;
    align-items: center;
}

.primary-btn {
    flex: 1;
    height: 48px;
    font-size: 16px;
    font-weight: 600;
    border-radius: 12px;
}

.refresh-btn {
    width: 48px;
    height: 48px;
    border-radius: 12px;
    padding: 0;
    display: flex;
    align-items: center;
    justify-content: center;
}

/* 搜索和筛选区域 */
.filter-section {
    background: white;
    padding: 16px;
    margin-bottom: 8px;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.search-box {
    margin-bottom: 16px;
}

.search-box .el-input {
    border-radius: 12px;
}

.filter-tabs {
    display: flex;
    background: #f8f9fa;
    border-radius: 12px;
    padding: 4px;
    margin-bottom: 16px;
}

.filter-item {
    flex: 1;
    text-align: center;
    padding: 12px 8px;
    border-radius: 8px;
    cursor: pointer;
    transition: all 0.3s ease;
    font-size: 14px;
    font-weight: 500;
    color: #606266;
}

.filter-item.active {
    background: #409eff;
    color: white;
}

.category-filter {
    margin-top: 16px;
}

.category-scroll {
    display: flex;
    gap: 8px;
    overflow-x: auto;
    padding-bottom: 8px;
    -webkit-overflow-scrolling: touch;
}

.category-item {
    flex-shrink: 0;
    padding: 8px 16px;
    background: #f8f9fa;
    border-radius: 20px;
    cursor: pointer;
    transition: all 0.3s ease;
    font-size: 14px;
    white-space: nowrap;
    color: #606266;
}

.category-item.active {
    background: #409eff;
    color: white;
}

/* 菜品列表 */
.dishes-section {
    background: white;
    margin-bottom: 60px;
    min-height: 400px;
}

.loading-state {
    padding: 16px;
}

.loading-skeleton {
    display: flex;
    flex-direction: column;
    gap: 16px;
}

.skeleton-card {
    display: flex;
    padding: 16px;
    border-radius: 12px;
    background: #f8f9fa;
    animation: pulse 1.5s ease-in-out infinite alternate;
}

.skeleton-image {
    width: 80px;
    height: 80px;
    background: #e0e0e0;
    border-radius: 8px;
    margin-right: 16px;
}

.skeleton-content {
    flex: 1;
}

.skeleton-title {
    height: 20px;
    background: #e0e0e0;
    border-radius: 4px;
    margin-bottom: 8px;
    width: 60%;
}

.skeleton-price {
    height: 16px;
    background: #e0e0e0;
    border-radius: 4px;
    width: 40%;
}

@keyframes pulse {
    0% { opacity: 0.6; }
    100% { opacity: 1; }
}

.dishes-grid {
    padding: 16px;
    display: flex;
    flex-direction: column;
    gap: 12px;
}

.empty-state {
    display: flex;
    justify-content: center;
    align-items: center;
    min-height: 400px;
    padding: 32px;
}

.empty-content {
    text-align: center;
}

.empty-icon {
    font-size: 48px;
    margin-bottom: 16px;
}

.empty-title {
    font-size: 18px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 8px;
}

.empty-desc {
    font-size: 14px;
    color: #909399;
    margin-bottom: 24px;
}

.empty-btn {
    height: 48px;
    padding: 0 32px;
    border-radius: 12px;
}

.pagination-wrapper {
    position: fixed;
    bottom: 0;
    left: 0;
    right: 0;
    background: white;
    padding: 16px;
    box-shadow: 0 -2px 8px rgba(0, 0, 0, 0.1);
    display: flex;
    justify-content: center;
}

/* 对话框样式 */
.mobile-dialog {
    /* 强制设置z-index确保在底部导航栏之上 */
    z-index: 1001 !important;
}

.mobile-dialog :deep(.el-overlay) {
    z-index: 1001 !important;
}

.mobile-dialog :deep(.el-dialog) {
    border-radius: 16px;
    margin: 0px 20px 20px 20px !important;
    /* 计算最大高度，减去底部导航栏高度(70px)和安全边距 */
    max-height: calc(100vh - 100px) !important;
    display: flex;
    flex-direction: column;
    overflow: hidden;
    /* 确保不被底部导航栏遮挡 */
    margin-bottom: 80px !important;
    position: relative;
    z-index: 1002 !important;
}

.mobile-dialog :deep(.el-dialog__header) {
    padding: 20px 20px 0;
    text-align: center;
    flex-shrink: 0;
    background: white;
    border-radius: 16px 16px 0 0;
}

.mobile-dialog :deep(.el-dialog__title) {
    font-size: 18px;
    font-weight: 600;
}

.mobile-dialog :deep(.el-dialog__body) {
    padding: 0;
    overflow-y: auto !important;
    overflow-x: hidden;
    flex: 1;
    /* 移动端滚动优化 */
    -webkit-overflow-scrolling: touch;
    touch-action: pan-y;
    /* 确保有足够的scrolling space */
    min-height: 200px;
    max-height: calc(100vh - 220px);
}

.mobile-dialog :deep(.el-dialog__footer) {
    padding: 0;
    flex-shrink: 0;
    background: white;
    border-radius: 0 0 16px 16px;
}

.mobile-form {
    padding: 20px;
    min-height: min-content;
}

.form-row {
    display: flex;
    gap: 16px;
}

.price-field {
    flex: 1;
}

.stock-field {
    flex: 1;
}

.image-upload-section {
    width: 100%;
}

.dish-uploader {
    width: 120px;
    height: 120px;
    border: 2px dashed #d9d9d9;
    border-radius: 12px;
    cursor: pointer;
    display: flex;
    align-items: center;
    justify-content: center;
    transition: all 0.3s ease;
}

.dish-uploader:hover {
    border-color: #409eff;
}

.upload-placeholder {
    text-align: center;
    color: #8c939d;
}

.upload-icon {
    font-size: 24px;
    margin-bottom: 8px;
}

.upload-text {
    font-size: 12px;
}

.dish-image {
    width: 100%;
    height: 100%;
    object-fit: cover;
    border-radius: 8px;
}

.status-switch {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 12px 16px;
    background: #f8f9fa;
    border-radius: 8px;
}

.status-label {
    font-size: 16px;
    font-weight: 500;
}

.dialog-footer {
    display: flex;
    gap: 12px;
    padding: 20px;
    background: white;
    border-top: 1px solid #f0f0f0;
}

.cancel-btn {
    flex: 1;
    height: 48px;
    border-radius: 12px;
}

.save-btn {
    flex: 2;
    height: 48px;
    border-radius: 12px;
    font-weight: 600;
}

/* 统计卡片 */
.dish-stats {
    padding: 20px;
}

.stats-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;
}

.stat-card {
    text-align: center;
    padding: 20px;
    background: #f8f9fa;
    border-radius: 12px;
}

.stat-value {
    font-size: 24px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 8px;
}

.stat-label {
    font-size: 14px;
    color: #909399;
}

/* 移动端优化 */
@media (max-width: 768px) {
    .form-row {
        flex-direction: column;
        gap: 0;
    }
    
    .stats-grid {
        grid-template-columns: 1fr;
    }
    
    /* 移动端对话框优化 */
    .mobile-dialog :deep(.el-dialog) {
        margin: 5px !important; /* 移动端更小的边距 */
        /* 移动端计算高度，留出更多空间给底部导航栏 */
        max-height: calc(100vh - 120px) !important;
        width: calc(100vw - 10px) !important; /* 几乎全屏宽度 */
        margin-bottom: 90px !important; /* 增加底部边距 */
    }
    
    .mobile-dialog :deep(.el-dialog__header) {
        padding: 16px 16px 0; /* 移动端减少padding */
    }
    
    .mobile-dialog :deep(.el-dialog__body) {
        /* 移动端特殊滚动配置 */
        max-height: calc(100vh - 280px) !important;
        padding: 16px; /* 确保内容有适当的内边距 */
    }
    
    .mobile-form {
        padding: 0; /* 移动端去掉额外padding，因为body已有padding */
    }
    
    .dialog-footer {
        padding: 16px; /* 移动端减少padding */
    }
}

/* 全局对话框滚动修复 - 确保所有设备兼容性 */
:deep(.el-overlay-dialog) {
    overflow: auto !important;
    -webkit-overflow-scrolling: touch;
    z-index: 1001 !important;
}

:deep(.el-dialog__wrapper) {
    overflow: auto !important;
    -webkit-overflow-scrolling: touch;
    z-index: 1001 !important;
}

/* 确保对话框内容区域的滚动 */
.mobile-dialog :deep(.el-form) {
    overflow: visible; /* 确保表单项正常显示 */
    height: auto;
}

.mobile-dialog :deep(.el-form-item) {
    margin-bottom: 20px; /* 确保表单项间距 */
}

/* 强制Element Plus对话框的z-index优先级 */
:deep(.el-overlay) {
    z-index: 1001 !important;
}

:deep(.el-dialog) {
    position: relative !important;
}

/* 确保滚动区域有足够的空间 */
.mobile-dialog :deep(.el-dialog__body) {
    /* 添加额外的滚动指示 */
    scrollbar-width: thin;
    scrollbar-color: #409eff transparent;
}

/* 为webkit浏览器自定义滚动条 */
.mobile-dialog :deep(.el-dialog__body)::-webkit-scrollbar {
    width: 6px;
}

.mobile-dialog :deep(.el-dialog__body)::-webkit-scrollbar-track {
    background: transparent;
}

.mobile-dialog :deep(.el-dialog__body)::-webkit-scrollbar-thumb {
    background-color: #409eff;
    border-radius: 3px;
}

.mobile-dialog :deep(.el-dialog__body)::-webkit-scrollbar-thumb:hover {
    background-color: #66b1ff;
}
</style> 