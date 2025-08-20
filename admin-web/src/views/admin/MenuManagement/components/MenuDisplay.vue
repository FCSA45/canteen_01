<template>
  <div class="menu-display">
    <!-- 菜单信息头部 -->
    <div class="menu-header">
      <div class="menu-info">
        <h5 class="menu-name">{{ menu.name || menu.template_name || '未命名菜单' }}</h5>
        <div class="menu-meta">
          <span class="dish-count">{{ dishes.length }} 道菜品</span>
          <span class="separator">•</span>
          <span class="update-time">{{ formatTime(menu.updated_at || menu.created_at || menu.updateTime) }}</span>
        </div>
      </div>
      <div class="menu-status">
        <el-tag :type="menu.is_active ? 'success' : 'warning'" size="small">
          {{ menu.is_active ? '已上架' : '待上架' }}
        </el-tag>
      </div>
    </div>

    <!-- 菜品列表 -->
    <div class="dishes-container" ref="dishesContainer">
      <!-- 按分类显示菜品 -->
      <div v-if="dishes.length > 0">
        <div 
          v-for="(categoryData, categoryName) in dishesByCategory"
          :key="categoryName"
          class="category-section"
        >
          <div class="category-header">
            <h6 class="category-name">
              <el-icon><Menu /></el-icon>
              {{ categoryName }}
            </h6>
            <span class="category-count">{{ categoryData.length }}道</span>
          </div>
          
          <div class="dishes-grid">
            <div
              v-for="dish in categoryData"
              :key="dish.id"
              class="dish-card"
              :class="{ 'just-added': dish.isJustAdded }"
              @click="viewDishDetail(dish)"
            >
              <div class="dish-image-container">
                <img 
                  :src="dish.image || '/default-dish.jpg'" 
                  :alt="dish.name"
                  class="dish-image"
                  @error="handleImageError"
                />
                <div class="dish-overlay">
                  <div class="dish-actions">
                    <el-button 
                      size="small" 
                      type="primary" 
                      icon="Edit" 
                      circle 
                      @click.stop="$emit('edit-dish', dish)"
                    />
                    <el-button 
                      size="small" 
                      type="danger" 
                      icon="Delete" 
                      circle 
                      @click.stop="$emit('remove-dish', dish)"
                    />
                  </div>
                </div>
              </div>
              
              <div class="dish-content">
                <div class="dish-name" :title="dish.name">{{ dish.name }}</div>
                <div class="dish-price">¥{{ dish.price }}</div>
                <div class="dish-description" v-if="dish.description" :title="dish.description">
                  {{ dish.description }}
                </div>
              </div>
              
              <!-- 新添加标识 -->
              <div v-if="dish.isJustAdded" class="new-dish-badge">
                <el-icon><Star /></el-icon>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 空状态 -->
      <div v-else class="empty-dishes">
        <el-icon class="empty-icon"><Bowl /></el-icon>
        <p>暂无菜品</p>
        <p class="empty-tip">从右侧菜品库拖拽菜品到此处</p>
      </div>
    </div>

    <!-- 菜品详情弹窗 -->
    <el-dialog
      v-model="showDishDetail"
      :title="selectedDish?.name"
      width="500px"
      :append-to-body="true"
    >
      <div v-if="selectedDish" class="dish-detail">
        <div class="detail-image">
          <img 
            :src="selectedDish.image || '/default-dish.jpg'" 
            :alt="selectedDish.name"
            @error="handleImageError"
          />
        </div>
        <div class="detail-info">
          <div class="info-row">
            <label>菜品名称：</label>
            <span>{{ selectedDish.name }}</span>
          </div>
          <div class="info-row">
            <label>价格：</label>
            <span class="price">¥{{ selectedDish.price }}</span>
          </div>
          <div class="info-row">
            <label>分类：</label>
            <span>{{ selectedDish.category || '未分类' }}</span>
          </div>
          <div class="info-row" v-if="selectedDish.description">
            <label>描述：</label>
            <span>{{ selectedDish.description }}</span>
          </div>
        </div>
      </div>
      
      <template #footer>
        <el-button @click="showDishDetail = false">关闭</el-button>
        <el-button type="primary" @click="editSelectedDish">编辑</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, computed, watch, nextTick } from 'vue'
import { Menu, Star, Bowl, Edit, Delete } from '@element-plus/icons-vue'

export default {
  name: 'MenuDisplay',
  components: {
    Menu, Star, Bowl, Edit, Delete
  },
  props: {
    menu: {
      type: Object,
      required: true
    },
    dishes: {
      type: Array,
      default: () => []
    }
  },
  emits: ['edit-dish', 'remove-dish'],
  setup(props, { emit }) {
    const dishesContainer = ref(null)
    const showDishDetail = ref(false)
    const selectedDish = ref(null)

    // 按分类组织菜品
    const dishesByCategory = computed(() => {
      const grouped = {}
      
      props.dishes.forEach(dish => {
        const category = dish.category || '其他'
        if (!grouped[category]) {
          grouped[category] = []
        }
        grouped[category].push(dish)
      })
      
      return grouped
    })

    // 监听菜品变化，为新添加的菜品添加动画效果
    watch(() => props.dishes, (newDishes, oldDishes) => {
      if (oldDishes && newDishes.length > oldDishes.length) {
        // 找出新添加的菜品
        const newDishIds = newDishes.map(d => d.id)
        const oldDishIds = oldDishes.map(d => d.id)
        const addedDishIds = newDishIds.filter(id => !oldDishIds.includes(id))
        
        if (addedDishIds.length > 0) {
          nextTick(() => {
            addedDishIds.forEach(dishId => {
              const dishElement = dishesContainer.value?.querySelector(
                `.dish-card[data-dish-id="${dishId}"]`
              )
              if (dishElement) {
                dishElement.classList.add('dish-fade-in')
                setTimeout(() => {
                  dishElement.classList.remove('dish-fade-in')
                }, 600)
              }
            })
          })
        }
      }
    }, { deep: true })

    // 格式化时间
    const formatTime = (timeString) => {
      if (!timeString) {
        return '刚刚创建'
      }
      
      try {
        // 处理多种时间格式
        let date
        if (typeof timeString === 'string') {
          // 处理MySQL DATETIME格式 (YYYY-MM-DD HH:mm:ss)
          if (timeString.includes(' ') && !timeString.includes('T')) {
            date = new Date(timeString.replace(' ', 'T'))
          } else {
            date = new Date(timeString)
          }
        } else {
          date = new Date(timeString)
        }
        
        // 检查日期是否有效
        if (isNaN(date.getTime())) {
          return '刚刚创建'
        }
        
        const now = new Date()
        const diff = now - date
        
        // 如果时间在未来，显示为刚刚
        if (diff < 0) {
          return '刚刚'
        }
        
        // 小于1分钟显示"刚刚"
        if (diff < 60000) {
          return '刚刚'
        }
        // 小于1小时显示"X分钟前"
        else if (diff < 3600000) {
          const minutes = Math.floor(diff / 60000)
          return `${minutes}分钟前`
        }
        // 小于1天显示"X小时前"
        else if (diff < 86400000) {
          const hours = Math.floor(diff / 3600000)
          return `${hours}小时前`
        }
        // 小于7天显示"X天前"
        else if (diff < 604800000) {
          const days = Math.floor(diff / 86400000)
          return `${days}天前`
        }
        // 超过7天显示具体日期
        else {
          return date.toLocaleDateString('zh-CN', {
            year: 'numeric',
            month: 'numeric',
            day: 'numeric'
          })
        }
      } catch (error) {
        console.warn('时间格式化错误:', error, '原始值:', timeString)
        return '刚刚创建'
      }
    }

    // 处理图片加载错误
    const handleImageError = (event) => {
      event.target.src = '/default-dish.jpg'
    }

    // 查看菜品详情
    const viewDishDetail = (dish) => {
      selectedDish.value = dish
      showDishDetail.value = true
    }

    // 编辑选中的菜品
    const editSelectedDish = () => {
      if (selectedDish.value) {
        emit('edit-dish', selectedDish.value)
        showDishDetail.value = false
      }
    }

    return {
      dishesContainer,
      showDishDetail,
      selectedDish,
      dishesByCategory,
      formatTime,
      handleImageError,
      viewDishDetail,
      editSelectedDish
    }
  }
}
</script>

<style scoped>
.menu-display {
  height: 100%;
  display: flex;
  flex-direction: column;
  padding: 12px;
}

.menu-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid #f0f0f0;
}

.menu-info {
  flex: 1;
}

.menu-name {
  margin: 0 0 3px 0;
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  line-height: 1.3;
}

.menu-meta {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 11px;
  color: #909399;
}

.separator {
  color: #e4e7ed;
}

.dish-count {
  font-weight: 500;
  color: #606266;
}

.dishes-container {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  padding-bottom: 20px;
  scroll-behavior: smooth;
}

/* 滚动条样式 */
.dishes-container::-webkit-scrollbar {
  width: 8px;
}

.dishes-container::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 4px;
}

.dishes-container::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 4px;
  border: 1px solid #f1f1f1;
}

.dishes-container::-webkit-scrollbar-thumb:hover {
  background: #a1a1a1;
}

.category-section {
  margin-bottom: 16px;
}

.category-section:last-child {
  margin-bottom: 24px;
}

.category-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
  padding: 4px 0;
  position: sticky;
  top: 0;
  background: white;
  z-index: 5;
}

.category-name {
  margin: 0;
  font-size: 13px;
  font-weight: 600;
  color: #606266;
  display: flex;
  align-items: center;
  gap: 4px;
}

.category-count {
  font-size: 11px;
  color: #909399;
  background: #f5f7fa;
  padding: 1px 6px;
  border-radius: 8px;
}

.dishes-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(130px, 1fr));
  gap: 8px;
}

.dish-card {
  background: white;
  border: 1px solid #e4e7ed;
  border-radius: 6px;
  overflow: hidden;
  transition: all 0.3s ease;
  cursor: pointer;
  position: relative;
  height: 140px;
  display: flex;
  flex-direction: column;
}

.dish-card:hover {
  border-color: #409eff;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.15);
  transform: translateY(-2px);
}

.dish-card.just-added {
  animation: dishHighlight 1s ease-out;
}

.dish-image-container {
  position: relative;
  height: 75px;
  overflow: hidden;
}

.dish-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.dish-card:hover .dish-image {
  transform: scale(1.05);
}

.dish-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.6);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.dish-card:hover .dish-overlay {
  opacity: 1;
}

.dish-actions {
  display: flex;
  gap: 8px;
}

.dish-content {
  flex: 1;
  padding: 6px 8px;
  display: flex;
  flex-direction: column;
}

.dish-name {
  font-size: 12px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 2px;
  line-height: 1.2;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.dish-price {
  font-size: 13px;
  font-weight: 600;
  color: #f56c6c;
  margin-bottom: 2px;
}

.dish-description {
  font-size: 10px;
  color: #909399;
  line-height: 1.3;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
}

.new-dish-badge {
  position: absolute;
  top: 6px;
  right: 6px;
  background: #f56c6c;
  color: white;
  font-size: 12px;
  padding: 2px 6px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  gap: 2px;
  animation: badgePulse 2s infinite;
}

.empty-dishes {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 200px;
  color: #909399;
  text-align: center;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 12px;
  color: #c0c4cc;
}

.empty-tip {
  font-size: 12px;
  color: #c0c4cc;
  margin: 4px 0 0 0;
}

/* 菜品详情弹窗样式 */
.dish-detail {
  display: flex;
  gap: 20px;
}

.detail-image {
  flex-shrink: 0;
  width: 150px;
  height: 150px;
  border-radius: 8px;
  overflow: hidden;
}

.detail-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.detail-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.info-row {
  display: flex;
  align-items: flex-start;
  gap: 8px;
}

.info-row label {
  font-weight: 500;
  color: #606266;
  min-width: 60px;
  flex-shrink: 0;
}

.info-row span {
  color: #303133;
  flex: 1;
  word-break: break-all;
}

.info-row .price {
  color: #f56c6c;
  font-weight: 600;
  font-size: 16px;
}

/* 动画效果 */
@keyframes dishHighlight {
  0% {
    transform: scale(1);
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  }
  50% {
    transform: scale(1.05);
    box-shadow: 0 8px 24px rgba(67, 194, 58, 0.3);
  }
  100% {
    transform: scale(1);
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  }
}

@keyframes badgePulse {
  0%, 100% {
    transform: scale(1);
    opacity: 1;
  }
  50% {
    transform: scale(1.1);
    opacity: 0.8;
  }
}

.dish-fade-in {
  animation: dishFadeIn 0.6s ease-out;
}

@keyframes dishFadeIn {
  0% {
    opacity: 0;
    transform: translateY(20px) scale(0.9);
  }
  100% {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

/* 响应式调整 */
@media (max-width: 768px) {
  .dishes-grid {
    grid-template-columns: repeat(auto-fill, minmax(140px, 1fr));
    gap: 8px;
  }
  
  .dish-card {
    height: 160px;
  }
  
  .dish-image-container {
    height: 90px;
  }
  
  .dish-detail {
    flex-direction: column;
  }
  
  .detail-image {
    width: 100%;
    height: 200px;
  }
}
</style>
