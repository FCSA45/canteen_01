<template>
  <div class="filter-container">
    <div class="segmented-control">
      <div 
        class="segment-item" 
        :class="{'active': filterValue === 'all'}"
        @click="onChange('all')">
        <span class="segment-text">全部</span>
      </div>
      <div 
        class="segment-item" 
        :class="{'active': filterValue === 'preparing'}"
        @click="onChange('preparing')">
        <el-icon class="segment-icon"><Timer /></el-icon>
        <span class="segment-text">制作中</span>
      </div>
      <div 
        class="segment-item" 
        :class="{'active': filterValue === 'ready'}"
        @click="onChange('ready')">
        <el-icon class="segment-icon"><TakeawayBox /></el-icon>
        <span class="segment-text">待取餐</span>
      </div>
      <div class="active-indicator" :style="indicatorStyle"></div>
    </div>
  </div>
</template>

<script setup>
import { ref, watch, computed, onMounted } from 'vue'
import { Timer, TakeawayBox } from '@element-plus/icons-vue'

const props = defineProps({
  orderFilter: {
    type: String,
    default: 'all'
  }
})

const emit = defineEmits(['filter-change'])

// 创建本地过滤值，并与父组件同步
const filterValue = ref(props.orderFilter)

// 监听props变化，更新本地值
watch(() => props.orderFilter, (newVal) => {
  filterValue.value = newVal
})

// 存储选项位置信息
const positionMap = ref({
  all: { left: 0, width: 0 },
  preparing: { left: 0, width: 0 },
  ready: { left: 0, width: 0 }
})

// 计算活动指示器样式
const indicatorStyle = computed(() => {
  const position = positionMap.value[filterValue.value]
  
  if (!position || position.width === 0) {
    return { 
      left: '0',
      width: '33.33%'
    }
  }
  
  return {
    left: `${position.left}px`,
    width: `${position.width}px`
  }
})

// 处理选项变化
const onChange = (value) => {
  filterValue.value = value
  emit('filter-change', value)
}

// 在挂载后计算并存储每个选项的位置信息
onMounted(() => {
  // 延迟执行确保DOM已完全渲染
  setTimeout(updatePositions, 100)
  
  // 监听窗口大小变化，更新位置信息
  window.addEventListener('resize', updatePositions)
})

// 更新位置信息
const updatePositions = () => {
  const container = document.querySelector('.segmented-control')
  if (!container) return
  
  const items = container.querySelectorAll('.segment-item')
  if (items.length < 3) return
  
  // 计算每个选项的位置和宽度
  positionMap.value = {
    all: {
      left: items[0].offsetLeft,
      width: items[0].offsetWidth
    },
    preparing: {
      left: items[1].offsetLeft,
      width: items[1].offsetWidth
    },
    ready: {
      left: items[2].offsetLeft,
      width: items[2].offsetWidth
    }
  }
}
</script>

<style scoped>
.filter-container {
  margin: 16px 0;
  display: flex;
  justify-content: center;
}

.segmented-control {
  display: flex;
  position: relative;
  background: var(--el-fill-color-light);
  border-radius: 12px;
  padding: 3px;
  width: 100%;
  max-width: 450px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  overflow: hidden;
}

.segment-item {
  flex: 1;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  z-index: 1;
  cursor: pointer;
  transition: color 0.3s;
  user-select: none;
  padding: 0 12px;
  gap: 6px;
  border-radius: 10px;
}

.segment-text {
  font-size: 14px;
  font-weight: 500;
  white-space: nowrap;
}

.segment-icon {
  font-size: 16px;
}

.segment-item:not(.active) {
  color: var(--el-text-color-secondary);
}

.segment-item.active {
  color: var(--el-color-primary);
}

.active-indicator {
  position: absolute;
  left: 3px;
  top: 3px;
  height: calc(100% - 6px);
  background: white;
  border-radius: 9px;
  z-index: 0;
  transition: all 0.3s ease;
  box-shadow: 0 2px 5px rgba(0, 0, 0, 0.1);
}

/* 触摸反馈 */
.segment-item:active:not(.active) {
  background-color: rgba(0, 0, 0, 0.05);
}

/* 移动端优化 */
@media screen and (max-width: 480px) {
  .segmented-control {
    padding: 2px;
    border-radius: 10px;
    box-shadow: 0 1px 6px rgba(0, 0, 0, 0.04);
  }
  
  .segment-item {
    height: 36px;
    padding: 0 6px;
  }
  
  .segment-text {
    font-size: 13px;
  }

  /* 在小屏幕上降低圆角以避免与内容重合 */  
  .active-indicator {
    border-radius: 8px;
  }
}

/* 深色模式适配 */
@media (prefers-color-scheme: dark) {
  .active-indicator {
    background: var(--el-bg-color-overlay);
  }
}
</style> 