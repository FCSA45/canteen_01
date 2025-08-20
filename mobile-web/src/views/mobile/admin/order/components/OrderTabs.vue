<!-- 订单状态切换标签页组件 -->
<template>
  <div class="tabs-wrapper">
    <el-tabs 
      :model-value="activeStatus" 
      @tab-change="handleTabChange"
      class="order-tabs"
    >
      <el-tab-pane name="pending">
        <template #label>
          <div class="tab-label-content">
            <el-badge :value="statusCounts.pending" :hidden="!statusCounts.pending" class="tab-badge">
              <span class="tab-text">待处理</span>
              <span class="tab-text-short">待处理</span>
            </el-badge>
          </div>
        </template>
      </el-tab-pane>
      <el-tab-pane name="processing">
        <template #label>
          <div class="tab-label-content">
            <el-badge :value="statusCounts.processing" :hidden="!statusCounts.processing" class="tab-badge">
              <span class="tab-text">进行中</span>
              <span class="tab-text-short">进行</span>
            </el-badge>
          </div>
        </template>
      </el-tab-pane>
      <el-tab-pane name="completed">
        <template #label>
          <div class="tab-label-content">
            <span class="tab-text">已完成</span>
            <span class="tab-text-short">完成</span>
          </div>
        </template>
      </el-tab-pane>
      <!-- 退款申请标签页 -->
      <el-tab-pane name="refund">
        <template #label>
          <div class="tab-label-content">
            <el-badge :value="statusCounts.refund" :hidden="!statusCounts.refund" type="danger" class="tab-badge">
              <span class="tab-text">退款申请</span>
              <span class="tab-text-short">退款</span>
            </el-badge>
          </div>
        </template>
      </el-tab-pane>
    </el-tabs>

    <!-- 历史订单入口 -->
    <div class="history-entry">
      <el-button 
        type="primary" 
        link 
        @click="router.push('/m/admin/order-history')"
      >
        <el-icon><Calendar /></el-icon>
        <span class="history-text">历史订单</span>
        <span class="history-text-short">历史</span>
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, defineProps, defineEmits } from 'vue'
import { Calendar } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
import { mobileOrderAPI } from '@/api/mobileOrder'

const router = useRouter()

const props = defineProps({
  modelValue: {
    type: String,
    required: true,
    default: 'pending'
  },
  windowId: {
    type: Number,
    required: true
  },
  autoRefresh: {
    type: Boolean,
    default: true
  },
  refreshInterval: {
    type: Number,
    default: 30000 // 30秒
  }
})

const emit = defineEmits(['update:modelValue', 'tab-change', 'counts-updated'])

// 订单状态统计
const statusCounts = ref({
  pending: 0,
  processing: 0,
  completed: 0,
  refund: 0
})

// 定时器
let refreshTimer = null

// 处理标签页变化
const handleTabChange = (status) => {
  emit('update:modelValue', status)
  emit('tab-change', status)
}

// 计算当前激活标签页
const activeStatus = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

// 加载订单状态统计
const loadStatusCounts = async () => {
  try {
    const response = await mobileOrderAPI.getWindowOrderStatusCount(props.windowId)
    
    if (response.code === 200 && response.data) {
      const data = response.data
      
      // 更新状态统计
      statusCounts.value = {
        pending: data.pending || data.paid || 0, // 待处理（已支付）
        processing: data.preparing || data.processing || 0, // 进行中
        completed: data.completed || 0, // 已完成
        refund: data.refund_requested || data.refunding || 0 // 退款申请
      }
      
      emit('counts-updated', statusCounts.value)
    } else {
      throw new Error(response.message || '获取订单统计失败')
    }
  } catch (error) {
    console.error('加载订单状态统计失败:', error)
    // 失败时保持原有数据，不清空
  }
}

// 启动自动刷新
const startAutoRefresh = () => {
  if (props.autoRefresh && !refreshTimer) {
    refreshTimer = setInterval(loadStatusCounts, props.refreshInterval)
  }
}

// 停止自动刷新
const stopAutoRefresh = () => {
  if (refreshTimer) {
    clearInterval(refreshTimer)
    refreshTimer = null
  }
}

// 手动刷新统计
const refreshCounts = () => {
  loadStatusCounts()
}

// 组件挂载时加载数据并启动自动刷新
onMounted(() => {
  loadStatusCounts()
  startAutoRefresh()
})

// 组件卸载时清理定时器
onUnmounted(() => {
  stopAutoRefresh()
})

// 暴露方法给父组件
defineExpose({
  refreshCounts,
  loadStatusCounts,
  startAutoRefresh,
  stopAutoRefresh
})
</script>

<style scoped>
/* 标签页样式 */
.tabs-wrapper {
  display: flex;
  align-items: center;
  padding: 0 16px;
  margin-bottom: 15px;
  position: relative;
}

.order-tabs {
  flex: 1;
}
  
:deep(.el-tabs__header) {
  margin-bottom: 0;
}

:deep(.el-tabs__nav-wrap::after) {
  display: none;
}

:deep(.el-tabs__active-bar) {
  height: 3px;
  border-radius: 3px;
  background-color: #1a6fc9;
}

:deep(.el-tabs__item) {
  padding: 0 15px;
  height: 44px;
  line-height: 44px;
  transition: all 0.3s;
  font-size: 14px;
  position: relative;
  overflow: visible !important;
}

:deep(.el-tabs__item.is-active) {
  font-weight: 600;
  color: #1a6fc9;
}

:deep(.el-tabs__item:hover) {
  color: #1a6fc9;
  opacity: 0.8;
}

.tab-label-content {
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  padding: 0 5px;
  height: 100%;
}

.tab-text {
  display: inline;
}

.tab-text-short {
  display: none;
}

.tab-badge {
  height: 100%;
  position: relative;
  z-index: 20;
  display: inline-block;
}

:deep(.tab-badge .el-badge__content) {
  min-width: 16px;
  height: 16px;
  line-height: 16px;
  padding: 0 5px;
  font-size: 12px;
  border: 2px solid white;
  top: -10px;
  right: -14px;
  z-index: 30;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.history-entry {
  white-space: nowrap;
  margin-left: 10px;
}

:deep(.history-entry .el-button) {
  padding: 0 8px;
  height: 32px;
  font-size: 12px;
}

/* 响应式适配 */
@media screen and (max-width: 480px) {
  /* 标签页适配 */
  .tab-text {
    display: none;
  }

  .tab-text-short {
    display: inline;
  }
  
  .history-text {
    display: none;
  }
  
  :deep(.el-tabs__item) {
    padding: 0 10px;
    font-size: 13px;
    height: 42px;
    line-height: 42px;
  }
  
  :deep(.tab-badge .el-badge__content) {
    min-width: 14px;
    height: 14px;
    line-height: 14px;
    font-size: 10px;
    padding: 0 4px;
    top: -8px;
    right: -10px;
    border-width: 1.5px;
  }
}
</style> 