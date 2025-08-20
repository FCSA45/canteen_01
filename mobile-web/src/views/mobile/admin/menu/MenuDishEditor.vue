<template>
    <el-dialog v-model="visible" title="编辑菜单菜品" width="95%" destroy-on-close 
               :before-close="handleClose" class="menu-dish-editor-dialog">
        
        <!-- 菜单信息 -->
        <div class="menu-info-header">
            <h4>{{ menu?.name || '菜单名称' }}</h4>
            <div class="menu-meta">
                <el-tag :type="getMealTypeColor(menu?.meal_type)" size="small">
                    {{ getMealTypeLabel(menu?.meal_type) }}
                </el-tag>
                <span class="menu-date">{{ formatDate(menu?.date) }}</span>
            </div>
        </div>

        <!-- 操作区域 -->
        <div class="operation-bar">
            <div class="operation-left">
                <el-button type="primary" size="small" @click="showAddDishDialog = true">
                    <el-icon><Plus /></el-icon>添加菜品
                </el-button>
                <el-button type="success" size="small" @click="batchEditMode = !batchEditMode">
                    <el-icon><Edit /></el-icon>{{ batchEditMode ? '退出批量编辑' : '批量编辑' }}
                </el-button>
            </div>
            <div class="operation-right">
                <el-button size="small" @click="resetOrder">
                    <el-icon><RefreshLeft /></el-icon>重置排序
                </el-button>
                <el-button type="warning" size="small" @click="clearAll">
                    <el-icon><Delete /></el-icon>清空菜品
                </el-button>
            </div>
        </div>

        <!-- 菜品列表 -->
        <div class="dishes-container">
            <div v-if="loading" class="loading-state">
                <el-skeleton :rows="3" animated />
            </div>

            <!-- 可拖拽的菜品列表 -->
            <div v-else-if="menuDishes.length" class="dishes-list">
                <Draggable 
                    v-model="menuDishes" 
                    tag="div" 
                    class="draggable-container"
                    item-key="id"
                    :animation="200"
                    ghost-class="ghost-item"
                    @end="onDragEnd"
                >
                    <template #item="{ element: dish, index }">
                        <div class="dish-item" :class="{ 'batch-mode': batchEditMode }">
                            <!-- 拖拽手柄 -->
                            <div class="drag-handle">
                                <el-icon><DCaret /></el-icon>
                            </div>

                            <!-- 菜品图片 -->
                            <div class="dish-image">
                                <img :src="dish.image || '/placeholder.jpg'" :alt="dish.name" />
                            </div>

                            <!-- 菜品信息 -->
                            <div class="dish-info">
                                <h5 class="dish-name">{{ dish.name }}</h5>
                                <div class="dish-meta">
                                    <span class="dish-category">{{ getCategoryName(dish.category_id) }}</span>
                                    <el-tag v-if="!dish.is_available" type="danger" size="small">已下架</el-tag>
                                </div>
                            </div>

                            <!-- 菜品属性编辑 -->
                            <div class="dish-properties">
                                <div class="property-item">
                                    <label>价格:</label>
                                    <el-input-number 
                                        v-model="dish.menu_price" 
                                        :precision="2" 
                                        :min="0" 
                                        size="small"
                                        @change="updateDishProperty(dish, 'menu_price', dish.menu_price)"
                                    />
                                </div>
                                <div class="property-item">
                                    <label>库存:</label>
                                    <el-input-number 
                                        v-model="dish.menu_stock" 
                                        :min="0" 
                                        size="small"
                                        @change="updateDishProperty(dish, 'menu_stock', dish.menu_stock)"
                                    />
                                </div>
                                <div class="property-item">
                                    <label>排序:</label>
                                    <span class="sort-number">{{ index + 1 }}</span>
                                </div>
                            </div>

                            <!-- 操作按钮 -->
                            <div class="dish-actions">
                                <el-button v-if="batchEditMode" type="primary" size="small" text 
                                           @click="editDishDetails(dish)">
                                    详细编辑
                                </el-button>
                                <el-button type="danger" size="small" text @click="removeDish(dish, index)">
                                    移除
                                </el-button>
                            </div>
                        </div>
                    </template>
                </Draggable>
            </div>

            <!-- 空状态 -->
            <div v-else class="empty-state">
                <el-empty description="菜单中暂无菜品" :image-size="120">
                    <el-button type="primary" @click="showAddDishDialog = true">
                        添加第一个菜品
                    </el-button>
                </el-empty>
            </div>
        </div>

        <!-- 底部操作 -->
        <template #footer>
            <div class="dialog-footer">
                <div class="footer-info">
                    <span>共 {{ menuDishes.length }} 个菜品</span>
                    <span>平均价格: ¥{{ averagePrice }}</span>
                </div>
                <div class="footer-actions">
                    <el-button @click="handleClose">取消</el-button>
                    <el-button type="primary" @click="saveChanges" :loading="saving">
                        {{ saving ? '保存中...' : '保存' }}
                    </el-button>
                </div>
            </div>
        </template>

        <!-- 添加菜品对话框 -->
        <el-dialog v-model="showAddDishDialog" title="添加菜品到菜单" width="90%" destroy-on-close
                  class="add-dish-dialog">
            <div class="add-dish-container">
                <!-- 搜索栏 -->
                <div class="search-bar">
                    <el-input v-model="dishSearchKeyword" placeholder="搜索菜品..." size="small" clearable>
                        <template #prefix>
                            <el-icon><Search /></el-icon>
                        </template>
                    </el-input>
                    <el-select v-model="dishFilterCategory" placeholder="分类筛选" size="small" clearable style="width: 120px; margin-left: 8px;">
                        <el-option v-for="category in categories" :key="category.id" 
                                   :label="category.name" :value="category.id" />
                    </el-select>
                </div>

                <!-- 可用菜品列表 -->
                <div class="available-dishes">
                    <div v-if="loadingDishes" class="loading-state">
                        <el-skeleton :rows="2" animated />
                    </div>
                    <div v-else class="dishes-grid">
                        <div v-for="dish in filteredAvailableDishes" :key="dish.id" 
                             class="available-dish-item"
                             :class="{ 'selected': selectedDishes.includes(dish.id) }"
                             @click="toggleDishSelection(dish)">
                            <div class="dish-image">
                                <img :src="dish.image || '/placeholder.jpg'" :alt="dish.name" />
                            </div>
                            <div class="dish-info">
                                <h6>{{ dish.name }}</h6>
                                <div class="dish-meta">
                                    <span class="price">¥{{ dish.price }}</span>
                                    <span class="category">{{ getCategoryName(dish.category_id) }}</span>
                                </div>
                            </div>
                            <div class="selection-indicator">
                                <el-icon v-if="selectedDishes.includes(dish.id)"><Check /></el-icon>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <template #footer>
                <el-button @click="showAddDishDialog = false">取消</el-button>
                <el-button type="primary" @click="confirmAddDishes" :disabled="!selectedDishes.length">
                    添加选中菜品 ({{ selectedDishes.length }})
                </el-button>
            </template>
        </el-dialog>

        <!-- 菜品详细编辑对话框 -->
        <el-dialog v-model="showDishDetailDialog" title="编辑菜品属性" width="80%" destroy-on-close
                  class="dish-detail-dialog">
            <el-form v-if="editingDishDetail" :model="editingDishDetail" label-width="80px">
                <el-form-item label="菜品名称">
                    <el-input v-model="editingDishDetail.name" readonly />
                </el-form-item>
                <el-row :gutter="16">
                    <el-col :span="12">
                        <el-form-item label="菜单价格">
                            <el-input-number v-model="editingDishDetail.menu_price" :precision="2" :min="0" style="width: 100%" />
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="菜单库存">
                            <el-input-number v-model="editingDishDetail.menu_stock" :min="0" style="width: 100%" />
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-form-item label="特殊说明">
                    <el-input v-model="editingDishDetail.menu_note" type="textarea" placeholder="在此菜单中的特殊说明" />
                </el-form-item>
                <el-form-item label="推荐度">
                    <el-rate v-model="editingDishDetail.recommendation_level" allow-half />
                </el-form-item>
            </el-form>
            
            <template #footer>
                <el-button @click="showDishDetailDialog = false">取消</el-button>
                <el-button type="primary" @click="saveDishDetail">确定</el-button>
            </template>
        </el-dialog>
    </el-dialog>
</template>

<script setup>
import { ref, computed, watch, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
    Plus, Edit, Delete, RefreshLeft, Search, Check, 
    DCaret 
} from '@element-plus/icons-vue'
import Draggable from 'vuedraggable'
import { menuAPI } from '@/api/menu'
import { dishAPI } from '@/api/dish'

const props = defineProps({
    modelValue: {
        type: Boolean,
        default: false
    },
    menu: {
        type: Object,
        default: null
    },
    windowId: {
        type: Number,
        required: true
    }
})

const emit = defineEmits(['update:modelValue', 'menu-updated'])

// 响应式数据
const visible = ref(false)
const loading = ref(false)
const saving = ref(false)
const loadingDishes = ref(false)
const batchEditMode = ref(false)

const menuDishes = ref([])
const availableDishes = ref([])
const categories = ref([])

// 对话框控制
const showAddDishDialog = ref(false)
const showDishDetailDialog = ref(false)

// 添加菜品相关
const dishSearchKeyword = ref('')
const dishFilterCategory = ref('')
const selectedDishes = ref([])

// 详细编辑相关
const editingDishDetail = ref(null)

// 计算属性
const averagePrice = computed(() => {
    if (!menuDishes.value.length) return '0.00'
    const total = menuDishes.value.reduce((sum, dish) => sum + (dish.menu_price || dish.price || 0), 0)
    return (total / menuDishes.value.length).toFixed(2)
})

const filteredAvailableDishes = computed(() => {
    let result = availableDishes.value

    // 排除已在菜单中的菜品
    const menuDishIds = menuDishes.value.map(d => d.id)
    result = result.filter(dish => !menuDishIds.includes(dish.id))

    // 搜索过滤
    if (dishSearchKeyword.value) {
        result = result.filter(dish => 
            dish.name.toLowerCase().includes(dishSearchKeyword.value.toLowerCase())
        )
    }

    // 分类过滤
    if (dishFilterCategory.value) {
        result = result.filter(dish => dish.category_id === dishFilterCategory.value)
    }

    return result
})

// 监听modelValue变化
watch(() => props.modelValue, (newVal) => {
    visible.value = newVal
    if (newVal && props.menu) {
        loadMenuDishes()
        loadAvailableDishes()
        loadCategories()
    }
})

watch(visible, (newVal) => {
    emit('update:modelValue', newVal)
})

// 方法
const loadMenuDishes = async () => {
    if (!props.menu?.id) return
    
    try {
        loading.value = true
        const response = await menuAPI.getMenuDetail(props.menu.id)
        const menuData = response.data
        
        // 解析菜单中的菜品JSON数据
        if (menuData.dishes) {
            const dishesData = typeof menuData.dishes === 'string' 
                ? JSON.parse(menuData.dishes) 
                : menuData.dishes
            
            menuDishes.value = dishesData.map((dish, index) => ({
                ...dish,
                menu_price: dish.menu_price || dish.price,
                menu_stock: dish.menu_stock || dish.stock,
                menu_note: dish.menu_note || '',
                recommendation_level: dish.recommendation_level || 0,
                sort_order: index
            }))
        } else {
            menuDishes.value = []
        }
    } catch (error) {
        console.error('加载菜单菜品失败:', error)
        ElMessage.error('加载菜单菜品失败')
    } finally {
        loading.value = false
    }
}

const loadAvailableDishes = async () => {
    try {
        loadingDishes.value = true
        const response = await menuAPI.getAvailableDishes(props.windowId)
        availableDishes.value = response.data || []
    } catch (error) {
        console.error('加载可用菜品失败:', error)
        ElMessage.error('加载可用菜品失败')
    } finally {
        loadingDishes.value = false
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

const updateDishProperty = (dish, property, value) => {
    dish[property] = value
    // 可以在这里添加防抖，减少频繁更新
}

const removeDish = async (dish, index) => {
    try {
        await ElMessageBox.confirm(`确定从菜单中移除 "${dish.name}" 吗？`, '移除确认', {
            type: 'warning'
        })
        
        menuDishes.value.splice(index, 1)
        ElMessage.success('已移除菜品')
    } catch (error) {
        if (error !== 'cancel') {
            console.error('移除菜品失败:', error)
        }
    }
}

const toggleDishSelection = (dish) => {
    const index = selectedDishes.value.indexOf(dish.id)
    if (index > -1) {
        selectedDishes.value.splice(index, 1)
    } else {
        selectedDishes.value.push(dish.id)
    }
}

const confirmAddDishes = () => {
    const dishesToAdd = availableDishes.value.filter(dish => 
        selectedDishes.value.includes(dish.id)
    )
    
    dishesToAdd.forEach(dish => {
        menuDishes.value.push({
            ...dish,
            menu_price: dish.price,
            menu_stock: dish.stock,
            menu_note: '',
            recommendation_level: 0,
            sort_order: menuDishes.value.length
        })
    })
    
    selectedDishes.value = []
    showAddDishDialog.value = false
    ElMessage.success(`已添加 ${dishesToAdd.length} 个菜品`)
}

const editDishDetails = (dish) => {
    editingDishDetail.value = { ...dish }
    showDishDetailDialog.value = true
}

const saveDishDetail = () => {
    const index = menuDishes.value.findIndex(d => d.id === editingDishDetail.value.id)
    if (index > -1) {
        menuDishes.value[index] = { ...editingDishDetail.value }
    }
    showDishDetailDialog.value = false
    ElMessage.success('属性更新成功')
}

const onDragEnd = () => {
    // 更新排序
    menuDishes.value.forEach((dish, index) => {
        dish.sort_order = index
    })
}

const resetOrder = () => {
    menuDishes.value.sort((a, b) => (a.original_order || 0) - (b.original_order || 0))
    ElMessage.success('排序已重置')
}

const clearAll = async () => {
    try {
        await ElMessageBox.confirm('确定清空菜单中的所有菜品吗？', '清空确认', {
            type: 'warning'
        })
        
        menuDishes.value = []
        ElMessage.success('已清空菜品')
    } catch (error) {
        if (error !== 'cancel') {
            console.error('清空失败:', error)
        }
    }
}

const saveChanges = async () => {
    try {
        saving.value = true
        
        const dishesData = menuDishes.value.map((dish, index) => ({
            id: dish.id,
            name: dish.name,
            price: dish.price,
            menu_price: dish.menu_price,
            menu_stock: dish.menu_stock,
            menu_note: dish.menu_note,
            recommendation_level: dish.recommendation_level,
            sort_order: index,
            image: dish.image,
            category_id: dish.category_id,
            is_available: dish.is_available
        }))
        
        await menuAPI.updateMenuDishes(props.menu.id, {
            dishes: dishesData
        })
        
        ElMessage.success('菜单保存成功')
        emit('menu-updated')
        handleClose()
    } catch (error) {
        console.error('保存菜单失败:', error)
        ElMessage.error('保存失败')
    } finally {
        saving.value = false
    }
}

const handleClose = () => {
    visible.value = false
    batchEditMode.value = false
    selectedDishes.value = []
}

// 工具方法
const getMealTypeLabel = (mealType) => {
    const labels = {
        'breakfast': '早餐',
        'lunch': '午餐', 
        'dinner': '晚餐',
        'snack': '夜宵'
    }
    return labels[mealType] || mealType
}

const getMealTypeColor = (mealType) => {
    const colors = {
        'breakfast': 'warning',
        'lunch': 'success',
        'dinner': 'primary', 
        'snack': 'info'
    }
    return colors[mealType] || 'default'
}

const formatDate = (date) => {
    if (!date) return ''
    return new Date(date).toLocaleDateString('zh-CN')
}

const getCategoryName = (categoryId) => {
    const category = categories.value.find(c => c.id === categoryId)
    return category?.name || '未分类'
}
</script>

<style scoped>
.menu-dish-editor-dialog {
    --el-dialog-margin-top: 5vh;
}

.menu-info-header {
    padding: 16px;
    background: #f8f9fa;
    border-radius: 8px;
    margin-bottom: 16px;
}

.menu-info-header h4 {
    margin: 0 0 8px 0;
    color: #303133;
}

.menu-meta {
    display: flex;
    align-items: center;
    gap: 12px;
}

.menu-date {
    color: #909399;
    font-size: 14px;
}

.operation-bar {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;
    padding: 12px;
    background: #f8f9fa;
    border-radius: 8px;
}

.operation-left,
.operation-right {
    display: flex;
    gap: 8px;
}

.dishes-container {
    min-height: 400px;
    max-height: 60vh;
    overflow-y: auto;
}

.draggable-container {
    display: flex;
    flex-direction: column;
    gap: 12px;
}

.dish-item {
    display: flex;
    align-items: center;
    padding: 16px;
    background: white;
    border: 1px solid #ebeef5;
    border-radius: 8px;
    transition: all 0.3s;
}

.dish-item:hover {
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.dish-item.batch-mode {
    background: #f0f9ff;
    border-color: #409eff;
}

.ghost-item {
    opacity: 0.5;
    background: #409eff;
}

.drag-handle {
    margin-right: 12px;
    cursor: move;
    color: #909399;
    font-size: 18px;
}

.dish-image {
    width: 60px;
    height: 60px;
    margin-right: 16px;
    border-radius: 8px;
    overflow: hidden;
}

.dish-image img {
    width: 100%;
    height: 100%;
    object-fit: cover;
}

.dish-info {
    flex: 1;
    margin-right: 16px;
}

.dish-name {
    margin: 0 0 8px 0;
    font-size: 16px;
    font-weight: 500;
}

.dish-meta {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 14px;
    color: #909399;
}

.dish-properties {
    display: flex;
    gap: 16px;
    margin-right: 16px;
}

.property-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 4px;
}

.property-item label {
    font-size: 12px;
    color: #909399;
}

.sort-number {
    padding: 4px 8px;
    background: #f0f2f5;
    border-radius: 4px;
    font-size: 12px;
    color: #606266;
}

.dish-actions {
    display: flex;
    flex-direction: column;
    gap: 4px;
}

.loading-state {
    padding: 20px;
}

.empty-state {
    display: flex;
    justify-content: center;
    align-items: center;
    min-height: 300px;
}

.dialog-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.footer-info {
    display: flex;
    gap: 16px;
    color: #909399;
    font-size: 14px;
}

.footer-actions {
    display: flex;
    gap: 8px;
}

/* 添加菜品对话框样式 */
.add-dish-dialog :deep(.el-dialog) {
    display: flex;
    flex-direction: column;
    margin: 5vh auto !important;
    max-height: 90vh;
    border-radius: 8px;
    overflow: hidden;
}

.add-dish-dialog :deep(.el-dialog__header) {
    padding: 16px;
    margin: 0;
    border-bottom: 1px solid #f0f0f0;
}

.add-dish-dialog :deep(.el-dialog__body) {
    padding: 16px;
    overflow-y: auto;
    flex: 1;
    -webkit-overflow-scrolling: touch;
}

.add-dish-dialog :deep(.el-dialog__footer) {
    padding: 16px;
    border-top: 1px solid #f0f0f0;
    margin-top: auto;
}

.add-dish-container {
    /* 移除固定高度限制，让内容自然流动 */
}

.search-bar {
    position: sticky;
    top: 0;
    z-index: 10;
    background: #fff;
    padding: 12px;
    border-radius: 8px;
    margin-bottom: 16px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.available-dishes {
    padding: 8px 0;
}

.dishes-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
    gap: 12px;
}

.available-dish-item {
    display: flex;
    align-items: center;
    padding: 12px;
    background: white;
    border: 2px solid #ebeef5;
    border-radius: 8px;
    cursor: pointer;
    transition: all 0.3s;
    position: relative;
}

.available-dish-item:hover {
    border-color: #409eff;
}

.available-dish-item.selected {
    border-color: #67c23a;
    background: #f0f9ff;
}

.available-dish-item .dish-image {
    width: 50px;
    height: 50px;
    margin-right: 12px;
}

.available-dish-item .dish-info {
    flex: 1;
    margin-right: 0;
}

.available-dish-item h6 {
    margin: 0 0 4px 0;
    font-size: 14px;
    font-weight: 500;
}

.available-dish-item .dish-meta {
    font-size: 12px;
}

.available-dish-item .price {
    color: #f56c6c;
    font-weight: 500;
}

.selection-indicator {
    position: absolute;
    top: 8px;
    right: 8px;
    width: 20px;
    height: 20px;
    background: #67c23a;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    color: white;
    font-size: 12px;
}

/* 移动端适配 */
@media (max-width: 768px) {
    .dish-item {
        flex-direction: column;
        align-items: stretch;
        gap: 12px;
    }
    
    .dish-properties {
        justify-content: space-around;
        margin: 0;
    }
    
    .operation-bar {
        flex-direction: column;
        gap: 12px;
    }
    
    .dialog-footer {
        flex-direction: column;
        gap: 12px;
    }
    
    .dishes-grid {
        grid-template-columns: 1fr;
    }
}

/* 对话框样式优化 */
.menu-dish-editor-dialog :deep(.el-dialog) {
    display: flex;
    flex-direction: column;
    margin: 5vh auto !important;
    max-height: 90vh;
    border-radius: 8px;
    overflow: hidden;
}

.menu-dish-editor-dialog :deep(.el-dialog__header) {
    padding: 16px;
    margin: 0;
    border-bottom: 1px solid #f0f0f0;
}

.menu-dish-editor-dialog :deep(.el-dialog__body) {
    padding: 16px;
    overflow-y: auto;
    flex: 1;
    /* 确保iOS设备也能正常滚动 */
    -webkit-overflow-scrolling: touch;
}

.menu-dish-editor-dialog :deep(.el-dialog__footer) {
    padding: 16px;
    border-top: 1px solid #f0f0f0;
    margin-top: auto;
}

/* 菜单信息头部样式 */
.menu-info-header {
    margin-bottom: 16px;
    padding-bottom: 12px;
    border-bottom: 1px solid #f0f0f0;
}

/* 菜品容器样式 */
.dishes-container {
    margin: 16px 0;
    /* 移除固定高度，让内容自然流动 */
}

/* 拖拽容器样式 */
.draggable-container {
    display: flex;
    flex-direction: column;
    gap: 12px;
}

/* 操作栏样式 */
.operation-bar {
    display: flex;
    justify-content: space-between;
    flex-wrap: wrap;
    gap: 12px;
    margin-bottom: 16px;
}

/* 添加触摸滚动支持 */
.dishes-list {
    touch-action: pan-y;
}

/* 菜品详细编辑对话框样式 */
.dish-detail-dialog :deep(.el-dialog) {
    display: flex;
    flex-direction: column;
    margin: 5vh auto !important;
    max-height: 90vh;
    border-radius: 8px;
    overflow: hidden;
}

.dish-detail-dialog :deep(.el-dialog__header) {
    padding: 16px;
    margin: 0;
    border-bottom: 1px solid #f0f0f0;
}

.dish-detail-dialog :deep(.el-dialog__body) {
    padding: 16px;
    overflow-y: auto;
    flex: 1;
    -webkit-overflow-scrolling: touch;
}

.dish-detail-dialog :deep(.el-dialog__footer) {
    padding: 16px;
    border-top: 1px solid #f0f0f0;
    margin-top: auto;
}

/* 全局对话框滚动修复 */
:deep(.el-overlay-dialog) {
    overflow: auto;
    -webkit-overflow-scrolling: touch;
}

:deep(.el-overlay-dialog .el-dialog) {
    display: flex;
    flex-direction: column;
    margin: 5vh auto !important;
    max-height: 90vh;
}

:deep(.el-overlay-dialog .el-dialog__body) {
    overflow-y: auto;
    flex: 1;
}
</style> 