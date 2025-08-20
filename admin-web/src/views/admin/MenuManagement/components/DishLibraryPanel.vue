<template>
  <div class="dish-library-panel">
    <div class="library-header">
      <div class="header-title">
        <h3>菜品库</h3>
        <el-text type="info" size="small">{{ filteredStats }}</el-text>
      </div>
      
      <!-- 搜索框 -->
      <el-input
        :model-value="searchQuery"
        @update:model-value="$emit('update:searchQuery', $event)"
        placeholder="搜索菜品名称、分类、描述"
        size="small"
        clearable>
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
      
      <!-- 筛选和排序工具栏 -->
      <div class="filter-toolbar">
        <div class="filter-group">
          <el-text size="small">价格范围:</el-text>
          <el-select 
            v-model="priceRange" 
            size="small" 
            placeholder="选择价格范围"
            clearable
            style="width: 140px"
          >
            <el-option label="全部价格" value="" />
            <el-option label="¥0-10" value="0-10" />
            <el-option label="¥10-20" value="10-20" />
            <el-option label="¥20-30" value="20-30" />
            <el-option label="¥30+" value="30+" />
          </el-select>
        </div>
        
        <div class="filter-group">
          <el-text size="small">排序:</el-text>
          <el-select 
            v-model="sortBy" 
            size="small" 
            placeholder="排序方式"
            style="width: 120px"
          >
            <el-option label="默认" value="default" />
            <el-option label="价格升序" value="price-asc" />
            <el-option label="价格降序" value="price-desc" />
            <el-option label="名称A-Z" value="name-asc" />
            <el-option label="名称Z-A" value="name-desc" />
          </el-select>
        </div>
        
        <div class="view-toggle">
          <el-radio-group v-model="viewMode" size="small">
            <el-radio-button label="card">卡片</el-radio-button>
            <el-radio-button label="list">列表</el-radio-button>
          </el-radio-group>
        </div>
      </div>
    </div>
    
    <!-- 分类标签 -->
    <div class="category-tabs">
      <el-scrollbar>
        <div class="category-list">
          <div 
            class="category-tab"
            :class="{ active: selectedCategory === '' }"
            @click="$emit('update:selectedCategory', '')">
            <span>全部</span>
            <el-badge 
              :value="allDishes.length || 0" 
              :hidden="allDishes.length === 0"
              :max="99" 
            />
          </div>
          <div 
            v-for="category in categories"
            :key="category"
            class="category-tab"
            :class="{ active: selectedCategory === category }"
            @click="$emit('update:selectedCategory', category)">
            <span>{{ category }}</span>
            <el-badge 
              :value="getCategoryDishCount(category)" 
              :hidden="getCategoryDishCount(category) === 0"
              :max="99"
            />
          </div>
        </div>
      </el-scrollbar>
    </div>

    <!-- 菜品列表 -->
    <div class="library-dishes">
      <div class="dishes-list-container" :class="{ 'list-view': viewMode === 'list' }">
        <!-- 卡片视图 -->
        <template v-if="viewMode === 'card'">
          <div 
            v-for="dish in displayedDishes" 
            :key="'card-' + dish.id"
            class="library-dish-item card-item"
            draggable="true"
            @dragstart="$emit('handleDishDragStart', dish, $event)"
            @click="$emit('addDish', dish)">
          
          <el-image :src="dish.image || dish.imageUrl" class="library-dish-image">
            <template #error>
              <div class="image-placeholder">
                <el-icon><Picture /></el-icon>
              </div>
            </template>
          </el-image>
          
          <div class="library-dish-info">
            <h5>{{ dish.name }}</h5>
            <p class="dish-price">¥{{ dish.price }}</p>
            <el-tag :type="getCategoryType(dish.category || dish.categoryName || dish.category_name || '未分类')" size="small">
              {{ dish.category || dish.categoryName || dish.category_name || '未分类' }}
            </el-tag>
            <p v-if="dish.description" class="dish-description">{{ dish.description }}</p>
          </div>
          
          <div class="library-dish-actions">
            <el-button type="success" circle size="small" @click.stop="$emit('addDish', dish)">
              <el-icon><Plus /></el-icon>
            </el-button>
          </div>
          </div>
        </template>

        <!-- 列表视图 -->
        <template v-else>
          <div 
            v-for="dish in displayedDishes" 
            :key="'list-' + dish.id"
            class="library-dish-item list-item"
            draggable="true"
            @dragstart="$emit('handleDishDragStart', dish, $event)"
            @click="$emit('addDish', dish)">
          
          <el-image :src="dish.image || dish.imageUrl" class="list-dish-image">
            <template #error>
              <div class="image-placeholder">
                <el-icon><Picture /></el-icon>
              </div>
            </template>
          </el-image>
          
          <div class="list-dish-info">
            <div class="dish-header">
              <h5>{{ dish.name }}</h5>
              <span class="dish-price">¥{{ dish.price }}</span>
            </div>
            <div class="dish-meta">
              <el-tag :type="getCategoryType(dish.category || dish.categoryName || dish.category_name || '未分类')" size="small">
                {{ dish.category || dish.categoryName || dish.category_name || '未分类' }}
              </el-tag>
              <span v-if="dish.rating" class="dish-rating">
                <el-icon><Star /></el-icon>
                {{ dish.rating }}
              </span>
            </div>
            <p v-if="dish.description" class="dish-description">{{ dish.description }}</p>
          </div>
          
          <div class="list-dish-actions">
            <el-button type="success" size="small" @click.stop="$emit('addDish', dish)">
              <el-icon><Plus /></el-icon>
              添加
            </el-button>
          </div>
          </div>
        </template>
        
        <!-- 空状态提示 -->
        <div v-if="!displayedDishes.length" class="empty-dishes">
          <el-empty :description="getEmptyStateDescription()" :image-size="80">
            <div class="empty-actions">
              <el-button v-if="selectedCategory" type="primary" @click="$emit('update:selectedCategory', '')">
                查看全部菜品
              </el-button>
              <el-button v-if="searchQuery" @click="$emit('update:searchQuery', '')">
                清除搜索
              </el-button>
              <el-button v-if="priceRange" @click="priceRange = ''">
                清除价格筛选
              </el-button>
            </div>
          </el-empty>
        </div>
      </div>
    </div>


  </div>
</template>

<script>
import { Search, Picture, Plus, Star } from '@element-plus/icons-vue'
import { computed, ref } from 'vue'

export default {
  name: 'DishLibraryPanel',
  components: {
    Search, Picture, Plus, Star
  },
  props: {
    searchQuery: {
      type: String,
      default: ''
    },
    selectedCategory: {
      type: String,
      default: ''
    },
    categories: {
      type: Array,
      default: () => []
    },
    allDishes: {
      type: Array,
      default: () => []
    }
  },
  emits: [
    'update:searchQuery',
    'update:selectedCategory',
    'addDish',
    'handleDishDragStart'
  ],
  setup(props, { emit }) {
    // 新增的筛选状态
    const priceRange = ref('')
    const sortBy = ref('default')
    const viewMode = ref('card')

    // 计算每个分类的菜品数量
    const getCategoryDishCount = (category) => {
      if (!props.allDishes || !Array.isArray(props.allDishes)) {
        return 0
      }
      return props.allDishes.filter(dish => {
        const dishCategory = dish.category || dish.categoryName || dish.category_name || '未分类'
        return dishCategory === category
      }).length
    }

    // 获取分类对应的标签类型
    const getCategoryType = (category) => {
      const typeMap = {
        '主食': 'info',
        '大荤': 'danger',
        '小荤': 'warning',
        '素菜': 'success',
        '汤品': 'info',
        '特色炒菜': 'primary',
        '面食': 'info',
        '饮品': 'info',
        '水果': 'success',
        '小吃': 'warning'
      }
      return typeMap[category] || 'info'
    }

    // 价格范围过滤函数
    const filterByPriceRange = (dishes, range) => {
      if (!range) return dishes
      
      return dishes.filter(dish => {
        const price = parseFloat(dish.price) || 0
        switch (range) {
          case '0-10':
            return price >= 0 && price <= 10
          case '10-20':
            return price > 10 && price <= 20
          case '20-30':
            return price > 20 && price <= 30
          case '30+':
            return price > 30
          default:
            return true
        }
      })
    }

    // 排序函数
    const sortDishes = (dishes, sortBy) => {
      const sortedDishes = [...dishes]
      
      switch (sortBy) {
        case 'price-asc':
          return sortedDishes.sort((a, b) => (parseFloat(a.price) || 0) - (parseFloat(b.price) || 0))
        case 'price-desc':
          return sortedDishes.sort((a, b) => (parseFloat(b.price) || 0) - (parseFloat(a.price) || 0))
        case 'name-asc':
          return sortedDishes.sort((a, b) => (a.name || '').localeCompare(b.name || ''))
        case 'name-desc':
          return sortedDishes.sort((a, b) => (b.name || '').localeCompare(a.name || ''))
        default:
          return sortedDishes
      }
    }

    // 计算最终显示的菜品列表（综合所有筛选条件）
    const displayedDishes = computed(() => {
      let dishes = props.allDishes || []
      
      // 确保只显示有效的菜品（有名称和价格）
      dishes = dishes.filter(dish => 
        dish.name && 
        dish.price !== undefined && 
        dish.price !== null
      )
      
      // 应用搜索过滤
      if (props.searchQuery && props.searchQuery.trim()) {
        const searchLower = props.searchQuery.toLowerCase().trim()
        dishes = dishes.filter(dish => 
          dish.name?.toLowerCase().includes(searchLower) ||
          dish.category?.toLowerCase().includes(searchLower) ||
          dish.description?.toLowerCase().includes(searchLower)
        )
      }
      
      // 应用分类过滤
      if (props.selectedCategory && props.selectedCategory.trim()) {
        dishes = dishes.filter(dish => {
          const dishCategory = dish.category || dish.categoryName || dish.category_name || '未分类'
          return dishCategory === props.selectedCategory
        })
      }
      
      // 应用价格范围过滤
      dishes = filterByPriceRange(dishes, priceRange.value)
      
      // 应用排序
      dishes = sortDishes(dishes, sortBy.value)
      
      return dishes
    })

    // 计算筛选统计信息
    const filteredStats = computed(() => {
      const total = props.allDishes?.length || 0
      const filtered = displayedDishes.value.length
      
      if (total === filtered) {
        return `共 ${total} 道菜品`
      } else {
        return `显示 ${filtered} / ${total} 道菜品`
      }
    })

    // 获取空状态描述
    const getEmptyStateDescription = () => {
      const total = props.allDishes?.length || 0
      
      if (total === 0) {
        return '暂无菜品数据，请检查数据源'
      }
      
      if (props.searchQuery) {
        return `没有找到包含"${props.searchQuery}"的菜品`
      }
      
      if (props.selectedCategory) {
        return `"${props.selectedCategory}"分类暂无菜品`
      }
      
      if (priceRange.value) {
        return `该价格范围内暂无菜品`
      }
      
      return '没有符合条件的菜品'
    }

    // 获取当前筛选条件（用于调试）
    const getCurrentFilters = () => {
      const filters = []
      if (props.searchQuery) filters.push(`搜索:"${props.searchQuery}"`)
      if (props.selectedCategory) filters.push(`分类:"${props.selectedCategory}"`)
      if (priceRange.value) filters.push(`价格:${priceRange.value}`)
      if (sortBy.value !== 'default') filters.push(`排序:${sortBy.value}`)
      return filters.length > 0 ? filters.join(', ') : '无筛选'
    }

    // 是否为开发环境
    const isDevelopment = process.env.NODE_ENV === 'development'



    return {
      // 筛选状态
      priceRange,
      sortBy,
      viewMode,
      
      // 计算属性
      displayedDishes,
      filteredStats,
      
      // 方法
      getCategoryDishCount,
      getCategoryType,
      filterByPriceRange,
      sortDishes,
      getEmptyStateDescription,
      getCurrentFilters
    }
  }
}
</script>

<style scoped>
.dish-library-panel {
  width: 320px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
  display: flex;
  flex-direction: column;
  height: 100%;
  max-height: calc(100vh - 180px);
}

.library-header {
  padding: 16px;
  border-bottom: 1px solid #ebeef5;
  background: #fafafa;
}

.header-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.header-title h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.filter-toolbar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 12px;
  flex-wrap: wrap;
}

.filter-group {
  display: flex;
  align-items: center;
  gap: 6px;
}

.view-toggle {
  margin-left: auto;
}

.category-tabs {
  padding: 16px 20px;
  border-bottom: 1px solid #ebeef5;
}

.category-list {
  display: flex;
  gap: 8px;
  overflow-x: auto;
  padding-bottom: 8px;
}

.category-tab {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 12px;
  border: 1px solid #ebeef5;
  border-radius: 16px;
  cursor: pointer;
  white-space: nowrap;
  transition: all 0.3s ease;
  font-size: 12px;
  background: white;
  min-height: 28px;
}

.category-tab span {
  font-weight: 500;
}

.category-tab .el-badge {
  line-height: 1;
}

.category-tab:hover,
.category-tab.active {
  border-color: #409eff;
  background: #f0f9ff;
  color: #409eff;
}

.library-dishes {
  flex: 1;
  padding: 16px 20px;
  overflow: hidden;
  min-height: 0;
  display: flex;
  flex-direction: column;
}

.dishes-list-container {
  flex: 1;
  overflow-y: auto;
  padding-right: 4px;
}

/* 列表视图样式调整 */
.dishes-list-container.list-view {
  gap: 6px;
}

.dishes-list-container.list-view .library-dish-item {
  margin-bottom: 6px;
}

.dishes-list-container::-webkit-scrollbar {
  width: 6px;
}

.dishes-list-container::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 3px;
}

.dishes-list-container::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 3px;
}

.dishes-list-container::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}

.library-dish-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  margin-bottom: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
}

.library-dish-item:hover {
  border-color: #409eff;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.1);
}

.library-dish-image {
  width: 50px;
  height: 50px;
  border-radius: 6px;
  object-fit: cover;
}

.image-placeholder {
  width: 50px;
  height: 50px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
  border-radius: 6px;
  color: #c0c4cc;
}

.library-dish-info {
  flex: 1;
}

.library-dish-info h5 {
  margin: 0 0 4px 0;
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.library-dish-info .dish-price {
  margin: 4px 0;
  font-size: 12px;
  color: #f56c6c;
  font-weight: 600;
}

.library-dish-actions {
  position: absolute;
  top: 8px;
  right: 8px;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.library-dish-item:hover .library-dish-actions {
  opacity: 1;
}

.empty-dishes {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 200px;
  text-align: center;
}

.empty-actions {
  display: flex;
  gap: 8px;
  justify-content: center;
  flex-wrap: wrap;
  margin-top: 16px;
}

.debug-info {
  margin-top: 12px;
  padding: 8px;
  background: #f5f7fa;
  border-radius: 4px;
  font-size: 12px;
  color: #606266;
  text-align: left;
}

.debug-info p {
  margin: 2px 0;
}

/* 列表视图特有样式 */
.list-item {
  align-items: flex-start !important;
  padding: 10px 12px !important;
}

.list-dish-image {
  width: 40px;
  height: 40px;
  border-radius: 6px;
  object-fit: cover;
  flex-shrink: 0;
}

.list-dish-info {
  flex: 1;
  min-width: 0;
}

.dish-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 4px;
}

.dish-header h5 {
  margin: 0;
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.dish-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
}

.dish-rating {
  display: flex;
  align-items: center;
  gap: 2px;
  font-size: 12px;
  color: #f56c6c;
}

.list-item .dish-description {
  margin: 0;
  font-size: 12px;
  color: #909399;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.list-dish-actions {
  flex-shrink: 0;
  margin-left: 8px;
  position: static;
  opacity: 1;
}

/* 卡片视图样式调整 */
.card-item .library-dish-actions {
  position: absolute;
  top: 8px;
  right: 8px;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.card-item:hover .library-dish-actions {
  opacity: 1;
}

.card-item .dish-description {
  margin: 4px 0 0 0;
  font-size: 11px;
  color: #909399;
  line-height: 1.3;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

@media (max-width: 1200px) {
  .dish-library-panel {
    width: 100%;
    max-height: 300px;
  }
  
  .filter-toolbar {
    flex-direction: column;
    gap: 8px;
    align-items: stretch;
  }
  
  .view-toggle {
    margin-left: 0;
    align-self: center;
  }
}
</style> 