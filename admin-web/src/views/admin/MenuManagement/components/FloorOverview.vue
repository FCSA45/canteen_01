<template>
  <div class="floor-overview">
    <div class="floor-layout-view">
      <h4>楼层布局</h4>
      <div class="layout-canvas">
        <!-- 网格布局 -->
        <div class="windows-grid">
          <div 
            v-for="window in floorWindows" 
            :key="window.id"
            class="window-grid-item"
            :class="getWindowMenuStatusClass(window.id)"
            @click="$emit('selectWindow', window)">
            <div class="grid-item-header">
              <h5>{{ window.name }}</h5>
              <el-tag size="small" :type="getWindowStatus(window.id).type">
                {{ getWindowStatus(window.id).text }}
              </el-tag>
            </div>
            <div class="grid-item-stats">
              <span>{{ getWindowDishCount(window.id) }} 道菜品</span>
              <span>{{ window.operating_hours || '全天营业' }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 楼层统计 -->
    <div class="floor-stats">
      <div class="stat-cards">
        <div class="stat-card">
          <div class="stat-number">{{ floorWindows.length }}</div>
          <div class="stat-label">窗口总数</div>
        </div>
        <div class="stat-card">
          <div class="stat-number">{{ configuredWindowsCount }}</div>
          <div class="stat-label">已配置</div>
        </div>
        <div class="stat-card">
          <div class="stat-number">{{ totalFloorDishes }}</div>
          <div class="stat-label">菜品总数</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { computed } from 'vue'

export default {
  name: 'FloorOverview',
  props: {
    selectedNode: {
      type: Object,
      required: true
    },
    windows: {
      type: Array,
      default: () => []
    },
    currentWindowMenus: {
      type: Array,
      default: () => []
    },
    selectedDate: {
      type: String,
      required: true
    }
  },
  emits: ['selectWindow'],
  setup(props, { emit }) {
    const floorWindows = computed(() => {
      return props.windows.filter(window => window.floor_id === props.selectedNode.id)
    })

    const getWindowStatus = (windowId) => {
      const windowMenus = (props.currentWindowMenus || []).filter(menu => 
        menu.window_id === windowId && 
        menu.date === props.selectedDate
      )

      if (windowMenus.length === 0) {
        return { type: 'info', text: '未配置' }
      }

      const activeMenu = windowMenus.find(menu => menu.is_active)
      if (activeMenu) {
        return { type: 'success', text: '已发布' }
      } else {
        return { type: 'warning', text: '未发布' }
      }
    }

    const getWindowDishCount = (windowId) => {
      const windowMenus = (props.currentWindowMenus || []).filter(menu => 
        menu.window_id === windowId && 
        menu.date === props.selectedDate
      )
      
      let totalDishes = 0
      windowMenus.forEach(menu => {
        if (menu.dishes) {
          totalDishes += menu.dishes.length
        }
      })
      
      return totalDishes
    }

    const configuredWindowsCount = computed(() => {
      return floorWindows.value.filter(window => {
        const status = getWindowStatus(window.id)
        return status.type !== 'info'
      }).length
    })

    const totalFloorDishes = computed(() => {
      return floorWindows.value.reduce((total, window) => {
        return total + getWindowDishCount(window.id)
      }, 0)
    })

    const getWindowMenuStatusClass = (windowId) => {
      const status = getWindowStatus(windowId)
      return `status-${status.type}`
    }

    return {
      floorWindows,
      getWindowStatus,
      getWindowDishCount,
      configuredWindowsCount,
      totalFloorDishes,
      getWindowMenuStatusClass
    }
  }
}
</script>

<style scoped>
.floor-overview {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
}

.floor-layout-view h4 {
  margin: 0 0 16px 0;
  color: #303133;
  font-size: 16px;
  font-weight: 600;
}

.layout-canvas {
  margin-bottom: 24px;
}

.windows-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 12px;
}

.window-grid-item {
  padding: 12px;
  border: 1px solid #ebeef5;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.window-grid-item:hover {
  border-color: #409eff;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.1);
}

.window-grid-item.status-success {
  border-color: #67c23a;
  background: #f0f9ff;
}

.window-grid-item.status-warning {
  border-color: #e6a23c;
  background: #fdf6ec;
}

.window-grid-item.status-info {
  border-color: #909399;
  background: #f4f4f5;
}

.grid-item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.grid-item-header h5 {
  margin: 0;
  color: #303133;
  font-size: 14px;
  font-weight: 600;
}

.grid-item-stats {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #909399;
}

.floor-stats {
  margin-top: 20px;
}

.stat-cards {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.stat-card {
  text-align: center;
  padding: 16px;
  background: #f8f9fa;
  border-radius: 8px;
}

.stat-number {
  font-size: 24px;
  font-weight: bold;
  color: #409eff;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 12px;
  color: #909399;
}

@media (max-width: 768px) {
  .windows-grid {
    grid-template-columns: 1fr;
  }
  
  .stat-cards {
    grid-template-columns: 1fr;
  }
}
</style> 