<template>
  <div class="page-header compact">
    <div class="header-top compact">
      <h2 class="page-title compact">我的订单</h2>
      <div class="header-controls compact">
        <el-button class="refresh-btn compact" @click="$emit('refresh')" :loading="isRefreshing">
          <el-icon><Refresh /></el-icon>
        </el-button>
        <el-button type="primary" class="history-btn compact" @click="$emit('go-history')">
          <el-icon><Calendar /></el-icon>
          历史订单
        </el-button>
      </div>
    </div>
    
    <div class="search-bar compact">
      <el-input
        v-model="searchValue"
        placeholder="搜索窗口、食堂或菜品..."
        prefix-icon="Search"
        clearable
        class="search-input compact"
        @input="onSearch"
      />
    </div>
    
    <div class="order-stats compact">
      <div class="stat-card compact" @click="$emit('filter-status', 'preparing')">
        <div class="stat-content">
          <span class="stat-number">{{ preparingOrders.length }}</span>
          <div class="stat-info">
            <span class="stat-label">制作中</span>
            <span class="stat-desc">{{ getEstimatedTimeText(preparingOrders) }}</span>
          </div>
        </div>
        <el-icon class="stat-icon"><Timer /></el-icon>
      </div>
      <div class="stat-card compact ready-card" @click="$emit('filter-status', 'ready')">
        <div class="stat-content">
          <span class="stat-number">{{ readyOrders.length }}</span>
          <div class="stat-info">
            <span class="stat-label">待取餐</span>
            <span class="stat-desc">请尽快前往</span>
          </div>
        </div>
        <el-icon class="stat-icon"><TakeawayBox /></el-icon>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { Calendar, Refresh, Timer, TakeawayBox } from '@element-plus/icons-vue'
import { getEstimatedTimeText } from '../utils/orderUtils'

// 定义组件的props
const props = defineProps({
  preparingOrders: {
    type: Array,
    default: () => []
  },
  readyOrders: {
    type: Array,
    default: () => []
  },
  searchKeyword: {
    type: String,
    default: ''
  },
  isRefreshing: {
    type: Boolean,
    default: false
  }
})

// 定义组件触发的事件
const emit = defineEmits(['search', 'refresh', 'go-history', 'filter-status'])

// 创建本地搜索值，并与父组件同步
const searchValue = ref(props.searchKeyword)

// 监听props变化，更新本地值
watch(() => props.searchKeyword, (newVal) => {
  searchValue.value = newVal
})

// 防抖搜索
let searchTimeout = null
const onSearch = () => {
  if (searchTimeout) {
    clearTimeout(searchTimeout)
  }
  
  searchTimeout = setTimeout(() => {
    emit('search', searchValue.value)
  }, 300)
}
</script>

<style scoped>
.page-header.compact {
  margin-bottom: 8px;
  padding: 10px;
  border-radius: 10px;
  background: var(--el-bg-color);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.header-top.compact {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.page-title.compact {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  background: linear-gradient(120deg, var(--el-color-primary), #6c9bff);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.header-controls.compact {
  display: flex;
  gap: 6px;
}

.refresh-btn.compact, .history-btn.compact {
  height: 32px;
  border-radius: 8px;
}

.refresh-btn.compact {
  width: 32px;
  padding: 0;
  font-size: 14px;
}

.refresh-btn.compact .el-icon {
  margin: 0;
  font-size: 16px;
}

.history-btn.compact {
  padding: 0 12px;
  font-size: 13px;
  display: flex;
  align-items: center;
  gap: 4px;
  background: linear-gradient(120deg, var(--el-color-primary), #6c9bff);
  border: none;
}

.search-bar.compact {
  margin: 10px 0 8px;
}

.search-input.compact {
  width: 100%;
}

.search-input.compact :deep(.el-input__inner) {
  height: 32px;
  line-height: 32px;
  font-size: 13px;
  border-radius: 8px;
  padding-left: 36px;
}

.search-input.compact :deep(.el-input__prefix) {
  left: 10px;
  font-size: 14px;
}

.order-stats.compact {
  display: flex;
  gap: 8px;
  margin-top: 10px;
}

.stat-card.compact {
  flex: 1;
  padding: 10px;
  border-radius: 8px;
  background: #f0f7ff;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.04);
  display: flex;
  align-items: center;
  justify-content: space-between;
  position: relative;
  overflow: hidden;
  transition: transform 0.2s, box-shadow 0.2s;
  cursor: pointer;
}

.stat-card.compact::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 3px;
  background: linear-gradient(90deg, var(--el-color-primary), #6c9bff);
}

.stat-card.compact:active {
  transform: scale(0.98);
}

.ready-card.compact {
  background: #f0f9eb;
}

.ready-card.compact::before {
  background: linear-gradient(90deg, var(--el-color-success), #95d475);
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
}

.stat-number {
  font-size: 20px;
  font-weight: 700;
  color: var(--el-color-primary);
  flex-shrink: 0;
}

.ready-card .stat-number {
  color: var(--el-color-success);
}

.stat-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 1px;
  min-width: 0;
}

.stat-label {
  font-size: 13px;
  font-weight: 500;
  color: var(--el-text-color-primary);
}

.stat-desc {
  font-size: 11px;
  color: var(--el-text-color-secondary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.stat-icon {
  font-size: 18px;
  opacity: 0.2;
  flex-shrink: 0;
}

/* 移动端优化 */
@media screen and (max-width: 768px) {
  .page-header.compact {
    padding: 8px;
    border-radius: 8px;
  }
  
  .page-title.compact {
    font-size: 16px;
  }
  
  .header-controls.compact {
    gap: 4px;
  }
  
  .refresh-btn.compact, .history-btn.compact {
    height: 28px;
  }
  
  .refresh-btn.compact {
    width: 28px;
  }
  
  .history-btn.compact {
    padding: 0 8px;
    font-size: 12px;
  }
  
  .search-input.compact :deep(.el-input__inner) {
    height: 28px;
    line-height: 28px;
    font-size: 12px;
    padding-left: 32px;
  }
}

@media screen and (max-width: 480px) {
  .order-stats.compact {
    flex-direction: column;
    gap: 6px;
  }
  
  .stat-card.compact {
    padding: 8px;
  }
  
  .stat-number {
    font-size: 18px;
  }
  
  .stat-label {
    font-size: 12px;
  }
  
  .stat-desc {
    font-size: 10px;
  }
  
  .stat-icon {
    font-size: 16px;
  }
}
</style> 