<!-- 统计卡片组件 - 显示订单量、营业额、处理时间等关键指标 -->
<template>
  <div class="stats-cards">
    <div class="stat-card order-count">
      <div class="stat-header">
        <div class="stat-value">{{ statsData.orderCount || 0 }}</div>
        <div class="stat-trend" :class="getOrderTrendClass()">
          <span class="trend-icon">{{ getOrderTrendIcon() }}</span>
          <span class="trend-value">{{ Math.abs(statsData.orderTrend || 0) }}</span>
        </div>
      </div>
      <div class="stat-footer">
        <div class="stat-icon">
          <el-icon><Document /></el-icon>
        </div>
        <div class="stat-label">今日订单量</div>
      </div>
    </div>
    
    <div class="stat-card revenue">
      <div class="stat-header">
        <div class="stat-value"><span class="currency">¥</span>{{ statsData.revenue || 0 }}</div>
        <div class="stat-trend" :class="getRevenueTrendClass()">
          <span class="trend-icon">{{ getRevenueTrendIcon() }}</span>
          <span class="trend-value">{{ Math.abs(statsData.revenueTrend || 0) }}</span>
        </div>
      </div>
      <div class="stat-footer">
        <div class="stat-icon">
          <el-icon><Money /></el-icon>
        </div>
        <div class="stat-label">今日营业额</div>
      </div>
    </div>
    
    <div class="stat-card process-time">
      <div class="stat-header">
        <div class="stat-value">{{ statsData.avgTime || 0 }}<span class="unit">分钟</span></div>
        <div class="stat-trend" :class="getTimeTrendClass()">
          <span class="trend-icon">{{ getTimeTrendIcon() }}</span>
          <span class="trend-value">{{ Math.abs(statsData.timeTrend || 0) }}</span>
        </div>
      </div>
      <div class="stat-footer">
        <div class="stat-icon">
          <el-icon><Clock /></el-icon>
        </div>
        <div class="stat-label">平均处理时间</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, defineProps, defineEmits } from 'vue'
import { Document, Money, Clock } from '@element-plus/icons-vue'
import { mobileOrderAPI } from '@/api/mobileOrder'

const props = defineProps({
  windowId: {
    type: Number,
    required: true
  },
  todayStats: {
    type: Object,
    default: () => ({ orderCount: 0, revenue: 0, avgProcessingTime: 0 })
  },
  autoRefresh: {
    type: Boolean,
    default: true
  },
  refreshInterval: {
    type: Number,
    default: 60000 // 1分钟
  }
})

const emit = defineEmits(['data-loaded', 'data-error', 'refresh'])

// 统计数据 - 使用父组件传递的数据
const statsData = computed(() => ({
  orderCount: props.todayStats?.orderCount || 0,
  revenue: parseFloat(props.todayStats?.revenue || 0),
  avgTime: Math.round(props.todayStats?.avgProcessingTime || 0),
  orderTrend: props.todayStats?.orderTrend || 0,
  revenueTrend: props.todayStats?.revenueTrend || 0,
  timeTrend: props.todayStats?.timeTrend || 0
}))

// 定时器
let refreshTimer = null

// 获取订单趋势样式类
const getOrderTrendClass = () => {
  const trend = statsData.value.orderTrend || 0
  return trend >= 0 ? 'positive' : 'negative'
}

// 获取订单趋势图标
const getOrderTrendIcon = () => {
  const trend = statsData.value.orderTrend || 0
  return trend >= 0 ? '+' : '-'
}

// 获取营业额趋势样式类
const getRevenueTrendClass = () => {
  const trend = statsData.value.revenueTrend || 0
  return trend >= 0 ? 'positive' : 'negative'
}

// 获取营业额趋势图标
const getRevenueTrendIcon = () => {
  const trend = statsData.value.revenueTrend || 0
  return trend >= 0 ? '+' : '-'
}

// 获取时间趋势样式类
const getTimeTrendClass = () => {
  const trend = statsData.value.timeTrend || 0
  // 时间减少是好事，所以正负相反
  return trend <= 0 ? 'positive' : 'negative'
}

// 获取时间趋势图标
const getTimeTrendIcon = () => {
  const trend = statsData.value.timeTrend || 0
  // 时间减少显示+，时间增加显示-
  return trend <= 0 ? '+' : '-'
}

// 启动自动刷新
const startAutoRefresh = () => {
  if (props.autoRefresh && !refreshTimer) {
    refreshTimer = setInterval(() => emit('refresh'), props.refreshInterval)
  }
}

// 停止自动刷新
const stopAutoRefresh = () => {
  if (refreshTimer) {
    clearInterval(refreshTimer)
    refreshTimer = null
  }
}

// 手动刷新数据 - 通知父组件刷新
const refresh = () => {
  emit('refresh')
}

// 组件挂载时启动自动刷新
onMounted(() => {
  startAutoRefresh()
})

// 组件卸载时清理定时器
onUnmounted(() => {
  stopAutoRefresh()
})

// 暴露方法给父组件
defineExpose({
  refresh,
  startAutoRefresh,
  stopAutoRefresh
})
</script>

<style scoped>
/* 统计卡片 */
.stats-cards {
  display: flex;
  flex-wrap: nowrap;
  gap: 10px;
  margin: 0 16px 15px;
  overflow-x: auto;
  padding-bottom: 5px;
  scrollbar-width: none; /* Firefox */
}

.stats-cards::-webkit-scrollbar {
  display: none; /* Chrome, Safari, Edge */
}

.stat-card {
  flex: 1;
  min-width: 115px;
  padding: 15px;
  border-radius: 16px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  position: relative;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.06);
  transition: transform 0.25s ease, box-shadow 0.25s ease;
  border: 1px solid rgba(255, 255, 255, 0.2);
  height: 120px;
  will-change: transform;
}

.stat-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.1);
}

.stat-card.order-count {
  background: linear-gradient(135deg, #e6f1fc 0%, #d6e6f9 100%);
  color: #1a6fc9;
}

.stat-card.revenue {
  background: linear-gradient(135deg, #e7f9ed 0%, #d1f2dd 100%);
  color: #18a058;
}

.stat-card.process-time {
  background: linear-gradient(135deg, #fff6e6 0%, #ffeccc 100%);
  color: #f5a623;
}

.stat-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 15px;
}

.stat-footer {
  display: flex;
  align-items: center;
}

.stat-icon {
  font-size: 16px;
  margin-right: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: rgba(255, 255, 255, 0.5);
  border-radius: 50%;
  width: 28px;
  height: 28px;
  flex-shrink: 0;
  transition: transform 0.2s, background-color 0.2s;
}

.stat-card:hover .stat-icon {
  transform: scale(1.05);
  background-color: rgba(255, 255, 255, 0.7);
}

.stat-card.order-count .stat-icon {
  color: #1a6fc9;
}

.stat-card.revenue .stat-icon {
  color: #18a058;
}

.stat-card.process-time .stat-icon {
  color: #f5a623;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  line-height: 1.2;
  display: flex;
  align-items: baseline;
}

.currency {
  font-size: 16px;
  margin-right: 2px;
  font-weight: 500;
}

.unit {
  font-size: 14px;
  margin-left: 2px;
  font-weight: 500;
}

.stat-label {
  font-size: 12px;
  opacity: 0.9;
  font-weight: 500;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.stat-trend {
  font-size: 12px;
  display: flex;
  align-items: center;
  background: rgba(255, 255, 255, 0.6);
  padding: 2px 6px;
  border-radius: 10px;
  font-weight: 600;
  transition: background-color 0.2s;
}

.stat-trend:hover {
  background: rgba(255, 255, 255, 0.8);
}

.stat-trend.positive {
  color: #18a058;
}

.stat-trend.negative {
  color: #d03050;
}

/* 响应式适配 */
@media screen and (max-width: 480px) {
  /* 统计卡片适配 */
  .stats-cards {
    margin: 0 12px 12px;
    gap: 8px;
  }
  
  .stat-card {
    padding: 10px;
    min-width: 95px;
    height: 90px;
  }
  
  .stat-header {
    margin-bottom: 8px;
  }
  
  .stat-value {
    font-size: 17px;
    line-height: 1.1;
  }
  
  .currency {
    font-size: 13px;
    margin-right: 1px;
  }
  
  .unit {
    font-size: 11px;
    margin-left: 1px;
  }
  
  .stat-trend {
    font-size: 10px;
    padding: 1px 4px;
    border-radius: 8px;
    position: relative;
    top: 1px;
  }
  
  .stat-trend .trend-value {
    font-weight: 500;
  }
  
  .stat-label {
    font-size: 10px;
  }
  
  .stat-icon {
    width: 20px;
    height: 20px;
    font-size: 12px;
    margin-right: 5px;
  }
  
  .stat-card .el-icon {
    font-size: 14px;
  }
  
  .stat-footer {
    align-items: center;
    padding-top: 2px;
  }
  
  /* 优化处理时间的显示 */
  .stat-card.process-time .stat-value {
    font-size: 16px;
  }
  
  .stat-card.process-time .unit {
    font-size: 10px;
  }
}

/* 超小屏幕适配 */
@media screen and (max-width: 360px) {
  .stat-card {
    min-width: 85px;
    height: 85px;
    padding: 8px;
  }
  
  .stat-value {
    font-size: 15px;
  }
  
  .stat-trend {
    padding: 0 3px;
    font-size: 9px;
  }
  
  .stat-icon {
    width: 18px;
    height: 18px;
    font-size: 10px;
  }
}
</style> 