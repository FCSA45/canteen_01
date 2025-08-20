<template>
  <el-dialog
    v-model="dialogVisible"
    title="菜单详情"
    width="800px"
    :before-close="handleClose"
  >
    <div class="menu-details" v-if="menuData">
      <!-- 基本信息 -->
      <div class="details-section">
        <h4>基本信息</h4>
        <div class="info-grid">
          <div class="info-item">
            <label>菜单名称:</label>
            <span>{{ menuData.menu_name }}</span>
          </div>
          <div class="info-item">
            <label>餐厅:</label>
            <span>{{ menuData.restaurant_name }}</span>
          </div>
          <div class="info-item">
            <label>楼层:</label>
            <span>{{ menuData.floor_name }}</span>
          </div>
          <div class="info-item">
            <label>窗口:</label>
            <span>{{ menuData.window_name }}</span>
          </div>
          <div class="info-item">
            <label>日期:</label>
            <span>{{ menuData.date }}</span>
          </div>
          <div class="info-item">
            <label>状态:</label>
            <el-tag :type="menuData.status === 'active' ? 'success' : 'info'" size="small">
              {{ menuData.status === 'active' ? '当前上架' : '已下架' }}
            </el-tag>
          </div>
        </div>
      </div>

      <!-- 统计信息 -->
      <div class="details-section">
        <h4>统计信息</h4>
        <div class="stats-grid">
          <div class="stat-item">
            <div class="stat-value">{{ menuData.total_dishes }}</div>
            <div class="stat-label">菜品数量</div>
          </div>
          <div class="stat-item">
            <div class="stat-value">¥{{ (menuData.avg_price || 0).toFixed(2) }}</div>
            <div class="stat-label">平均价格</div>
          </div>
          <div class="stat-item">
            <div class="stat-value">{{ menuData.active_days }}天</div>
            <div class="stat-label">上架天数</div>
          </div>
        </div>
      </div>

      <!-- 时间信息 -->
      <div class="details-section">
        <h4>时间记录</h4>
        <div class="time-info">
          <div class="time-item">
            <label>上架时间:</label>
            <span>{{ formatDateTime(menuData.activated_at) }}</span>
          </div>
          <div class="time-item" v-if="menuData.deactivated_at">
            <label>下架时间:</label>
            <span>{{ formatDateTime(menuData.deactivated_at) }}</span>
          </div>
          <div class="time-item" v-if="menuData.operator_name">
            <label>操作员:</label>
            <span>{{ menuData.operator_name }}</span>
          </div>
        </div>
      </div>

      <!-- 菜品详情 -->
      <div class="details-section" v-if="dishesData.length > 0">
        <h4>菜品详情</h4>
        <div class="dishes-grid">
          <div 
            v-for="dish in dishesData" 
            :key="dish.id"
            class="dish-card"
          >
            <div class="dish-image">
              <img 
                :src="dish.image || '/default-dish.jpg'" 
                :alt="dish.name"
                @error="handleImageError"
              />
            </div>
            <div class="dish-info">
              <h5>{{ dish.name }}</h5>
              <p class="dish-category">{{ dish.category }}</p>
              <p class="dish-price">¥{{ (dish.price || 0).toFixed(2) }}</p>
              <p class="dish-description" v-if="dish.description">
                {{ dish.description }}
              </p>
            </div>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-else class="empty-dishes">
        <el-icon class="empty-icon"><Document /></el-icon>
        <p>暂无菜品信息</p>
      </div>
    </div>

    <template #footer>
      <span class="dialog-footer">
        <el-button @click="handleClose">关闭</el-button>
        <el-button type="primary" @click="exportMenuData" v-if="menuData">
          导出数据
        </el-button>
      </span>
    </template>
  </el-dialog>
</template>

<script>
import { ref, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Document } from '@element-plus/icons-vue'

export default {
  name: 'MenuDetailsDialog',
  components: {
    Document
  },
  props: {
    modelValue: {
      type: Boolean,
      default: false
    },
    menuData: {
      type: Object,
      default: null
    }
  },
  emits: ['update:modelValue'],
  setup(props, { emit }) {
    const dialogVisible = computed({
      get: () => props.modelValue,
      set: (value) => emit('update:modelValue', value)
    })

    // 菜品数据
    const dishesData = computed(() => {
      if (!props.menuData?.dishes_snapshot) return []
      
      try {
        const dishes = typeof props.menuData.dishes_snapshot === 'string' 
          ? JSON.parse(props.menuData.dishes_snapshot)
          : props.menuData.dishes_snapshot
        return Array.isArray(dishes) ? dishes : []
      } catch (error) {
        console.error('解析菜品数据失败:', error)
        return []
      }
    })

    // 格式化日期时间
    const formatDateTime = (dateTime) => {
      if (!dateTime) return '-'
      return new Date(dateTime).toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit'
      })
    }

    // 处理图片加载错误
    const handleImageError = (event) => {
      event.target.src = '/default-dish.jpg'
    }

    // 关闭对话框
    const handleClose = () => {
      dialogVisible.value = false
    }

    // 导出菜单数据
    const exportMenuData = () => {
      if (!props.menuData) return

      const exportData = {
        基本信息: {
          菜单名称: props.menuData.menu_name,
          餐厅: props.menuData.restaurant_name,
          楼层: props.menuData.floor_name,
          窗口: props.menuData.window_name,
          日期: props.menuData.date,
          状态: props.menuData.status === 'active' ? '当前上架' : '已下架'
        },
        统计信息: {
          菜品数量: props.menuData.total_dishes,
          平均价格: (props.menuData.avg_price || 0).toFixed(2),
          上架天数: props.menuData.active_days
        },
        时间记录: {
          上架时间: formatDateTime(props.menuData.activated_at),
          下架时间: props.menuData.deactivated_at ? formatDateTime(props.menuData.deactivated_at) : '仍在上架',
          操作员: props.menuData.operator_name || '-'
        },
        菜品详情: dishesData.value.map(dish => ({
          菜品名称: dish.name,
          价格: (dish.price || 0).toFixed(2),
          分类: dish.category,
          描述: dish.description || '-'
        }))
      }

      // 创建并下载JSON文件
      const blob = new Blob([JSON.stringify(exportData, null, 2)], { type: 'application/json' })
      const url = URL.createObjectURL(blob)
      const link = document.createElement('a')
      link.href = url
      link.download = `菜单详情_${props.menuData.menu_name}_${props.menuData.date}.json`
      document.body.appendChild(link)
      link.click()
      document.body.removeChild(link)
      URL.revokeObjectURL(url)

      ElMessage.success('菜单数据导出成功')
    }

    return {
      dialogVisible,
      dishesData,
      formatDateTime,
      handleImageError,
      handleClose,
      exportMenuData
    }
  }
}
</script>

<style scoped>
.menu-details {
  max-height: 600px;
  overflow-y: auto;
}

.details-section {
  margin-bottom: 24px;
  padding-bottom: 20px;
  border-bottom: 1px solid #f0f0f0;
}

.details-section:last-child {
  border-bottom: none;
  margin-bottom: 0;
}

.details-section h4 {
  margin: 0 0 16px 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 12px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.info-item label {
  font-weight: 500;
  color: #606266;
  min-width: 80px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(120px, 1fr));
  gap: 16px;
}

.stat-item {
  text-align: center;
  padding: 16px;
  background: #f8f9fa;
  border-radius: 8px;
}

.stat-value {
  font-size: 24px;
  font-weight: 600;
  color: #409eff;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 12px;
  color: #909399;
}

.time-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.time-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.time-item label {
  font-weight: 500;
  color: #606266;
  min-width: 80px;
}

.dishes-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 16px;
  max-height: 400px;
  overflow-y: auto;
}

.dish-card {
  display: flex;
  padding: 12px;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  background: #fafafa;
  transition: all 0.3s ease;
}

.dish-card:hover {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.dish-image {
  width: 60px;
  height: 60px;
  flex-shrink: 0;
  margin-right: 12px;
}

.dish-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 6px;
}

.dish-info {
  flex: 1;
  min-width: 0;
}

.dish-info h5 {
  margin: 0 0 4px 0;
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.dish-category {
  margin: 0 0 4px 0;
  font-size: 12px;
  color: #909399;
}

.dish-price {
  margin: 0 0 4px 0;
  font-size: 14px;
  font-weight: 600;
  color: #f56c6c;
}

.dish-description {
  margin: 0;
  font-size: 12px;
  color: #606266;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.empty-dishes {
  text-align: center;
  padding: 40px;
  color: #909399;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 16px;
  color: #c0c4cc;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .info-grid {
    grid-template-columns: 1fr;
  }
  
  .stats-grid {
    grid-template-columns: repeat(auto-fit, minmax(100px, 1fr));
  }
  
  .dishes-grid {
    grid-template-columns: 1fr;
  }
  
  .dish-card {
    flex-direction: column;
    text-align: center;
  }
  
  .dish-image {
    width: 80px;
    height: 80px;
    margin: 0 auto 12px auto;
  }
}
</style>
