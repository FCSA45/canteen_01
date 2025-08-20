<template>
  <div class="dashboard-container">
    <!-- 页面标题和筛选器 -->
    <div class="dashboard-header">
      <div class="header-title">
        <h1>数据监控中心</h1>
        <span class="update-time">最后更新: {{ lastUpdateTime }}</span>
      </div>
      <div class="header-filters">
        <el-select v-model="selectedRestaurant" placeholder="选择餐厅" clearable @change="onRestaurantChange">
          <el-option
            v-for="restaurant in restaurantList"
            :key="restaurant.id"
            :label="restaurant.name"
            :value="restaurant.id">
          </el-option>
        </el-select>
        <el-button-group>
          <el-button @click="changeTimeRange('today')" :type="timeRange === 'today' ? 'primary' : ''">今日</el-button>
          <el-button @click="changeTimeRange('week')" :type="timeRange === 'week' ? 'primary' : ''">本周</el-button>
          <el-button @click="changeTimeRange('month')" :type="timeRange === 'month' ? 'primary' : ''">本月</el-button>
        </el-button-group>
        <el-button 
          :loading="loading" 
          @click="refreshData" 
          type="primary" 
          :icon="loading ? 'Loading' : 'Refresh'"
        >
          {{ loading ? '刷新中...' : '刷新数据' }}
        </el-button>
      </div>
    </div>

    <!-- 关键指标卡片 -->
    <div class="metrics-section">
      <div class="metrics-grid">
        <!-- 加载骨架屏 -->
        <template v-if="loading">
          <div v-for="i in 4" :key="i" class="metric-card skeleton">
            <div class="metric-icon skeleton-element"></div>
            <div class="metric-content">
              <div class="skeleton-element skeleton-title"></div>
              <div class="skeleton-element skeleton-value"></div>
              <div class="skeleton-element skeleton-subtitle"></div>
            </div>
          </div>
        </template>
        
        <!-- 实际数据 -->
        <template v-else-if="hasKeyMetrics">
          <div class="metric-card" v-for="(metric, key) in keyMetrics" :key="key">
            <div class="metric-icon">
              <el-icon :class="getMetricIconClass(key)">
                <component :is="getMetricIcon(key)" />
              </el-icon>
            </div>
            <div class="metric-content">
              <div class="metric-header">
                <span class="metric-title">{{ getMetricTitle(key) }}</span>
                <div class="metric-trend" :class="metric.trend">
                  <el-icon>
                    <component :is="getTrendIcon(metric.trend)" />
                  </el-icon>
                  <span class="trend-text">{{ formatChange(metric.change) }}</span>
                </div>
              </div>
              <div class="metric-value">{{ formatMetricValue(key, metric.value) }}</div>
              <div class="metric-subtitle">较昨日{{ getTrendText(metric.trend) }}</div>
            </div>
          </div>
        </template>
        
        <!-- 空状态 -->
        <template v-else>
          <div class="empty-metrics">
            <el-empty description="暂无指标数据" :image-size="120">
              <el-button @click="refreshData" type="primary">重新加载</el-button>
            </el-empty>
          </div>
        </template>
      </div>
    </div>

    <!-- 主要数据面板 -->
    <div class="dashboard-panels">
      <!-- 左侧面板 -->
      <div class="left-panel">
        <!-- 营业额趋势图 -->
        <div class="panel-card">
          <div class="panel-header">
            <div class="panel-title">
              <h3>营业额趋势</h3>
              <span class="panel-subtitle">实时营业数据分析</span>
            </div>
            <div class="panel-controls">
              <el-radio-group v-model="revenueTimeRange" size="small" @change="loadRevenueTrend">
                <el-radio-button value="today">今日</el-radio-button>
                <el-radio-button value="week">7天</el-radio-button>
                <el-radio-button value="month">30天</el-radio-button>
              </el-radio-group>
            </div>
          </div>
          <div class="chart-container">
            <div ref="revenueChart" class="chart"></div>
          </div>
        </div>

        <!-- 实时订单监控 -->
        <div class="panel-card">
          <div class="panel-header">
            <div class="panel-title">
              <h3>实时订单监控</h3>
              <span class="panel-subtitle">当前订单处理状态</span>
            </div>
            <el-tag :type="getSystemStatusType(systemStatus)" size="large">{{ systemStatus }}</el-tag>
          </div>
          <div class="realtime-grid">
            <div class="realtime-item pending">
              <div class="realtime-icon">
                <el-icon><Clock /></el-icon>
              </div>
              <div class="realtime-content">
                <div class="realtime-value">{{ realtimeStats.pending_orders || 0 }}</div>
                <div class="realtime-label">待支付</div>
              </div>
            </div>
            <div class="realtime-item preparing">
              <div class="realtime-icon">
                <el-icon><Loading /></el-icon>
              </div>
              <div class="realtime-content">
                <div class="realtime-value">{{ realtimeStats.preparing_orders || 0 }}</div>
                <div class="realtime-label">制作中</div>
              </div>
            </div>
            <div class="realtime-item ready">
              <div class="realtime-icon">
                <el-icon><Check /></el-icon>
              </div>
              <div class="realtime-content">
                <div class="realtime-value">{{ realtimeStats.ready_orders || 0 }}</div>
                <div class="realtime-label">待取餐</div>
              </div>
            </div>
            <div class="realtime-item completed">
              <div class="realtime-icon">
                <el-icon><CircleCheck /></el-icon>
              </div>
              <div class="realtime-content">
                <div class="realtime-value">{{ realtimeStats.hourly_orders || 0 }}</div>
                <div class="realtime-label">本小时完成</div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧面板 -->
      <div class="right-panel">
        <!-- 热门窗口排行 -->
        <div class="panel-card">
          <div class="panel-header">
            <div class="panel-title">
              <h3>热门窗口排行</h3>
              <span class="panel-subtitle">{{ getTimeRangeText(timeRange) }}数据</span>
            </div>
            <el-select v-model="rankBy" size="small" @change="loadTopWindows">
              <el-option label="营业额" value="revenue"></el-option>
              <el-option label="订单数" value="orders"></el-option>
              <el-option label="客流量" value="customers"></el-option>
            </el-select>
          </div>
          <div class="ranking-list">
            <div 
              v-for="(window, index) in topWindows" 
              :key="window.window_id"
              class="ranking-item"
            >
              <div class="rank-number" :class="getRankClass(index)">{{ index + 1 }}</div>
              <div class="window-info">
                <div class="window-name">{{ window.window_name }}</div>
                <div class="restaurant-name">{{ window.restaurant_name }}</div>
              </div>
              <div class="rank-value">
                {{ formatRankValue(rankBy, window[rankBy]) }}
              </div>
            </div>
            <div v-if="topWindows.length === 0" class="empty-state">
              <el-empty description="暂无数据" :image-size="80" />
            </div>
          </div>
        </div>

        <!-- 系统状态监控 -->
        <div class="panel-card">
          <div class="panel-header">
            <div class="panel-title">
              <h3>系统状态</h3>
              <span class="panel-subtitle">运营状态总览</span>
            </div>
          </div>
          <div class="status-grid">
            <div class="status-item">
              <div class="status-icon restaurants">
                <el-icon><Shop /></el-icon>
              </div>
              <div class="status-content">
                <div class="status-value">{{ operationalStatus.activeRestaurants || 0 }}</div>
                <div class="status-label">活跃餐厅</div>
              </div>
            </div>
            <div class="status-item">
              <div class="status-icon windows">
                <el-icon><Grid /></el-icon>
              </div>
              <div class="status-content">
                <div class="status-value">{{ operationalStatus.activeWindows || 0 }}</div>
                <div class="status-label">开放窗口</div>
              </div>
            </div>
            <div class="status-item">
              <div class="status-icon staff">
                <el-icon><User /></el-icon>
              </div>
              <div class="status-content">
                <div class="status-value">{{ operationalStatus.onlineStaff || 0 }}</div>
                <div class="status-label">在线员工</div>
              </div>
            </div>
            <div class="status-item load">
              <div class="status-icon">
                <el-icon><Monitor /></el-icon>
              </div>
              <div class="status-content">
                <div class="status-value">
                  <el-progress 
                    :percentage="Math.round(realtimeData.systemLoad || 0)" 
                    :color="getLoadColor(realtimeData.systemLoad)"
                    :show-text="false"
                    :stroke-width="6"
                  />
                  <span class="load-text">{{ Math.round(realtimeData.systemLoad || 0) }}%</span>
                </div>
                <div class="status-label">系统负载</div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 底部面板 -->
    <div class="bottom-panels">
      <!-- 餐厅统计对比 -->
      <div class="panel-card wide-panel">
        <div class="panel-header">
          <h3>餐厅统计对比</h3>
          <el-button-group size="small">
            <el-button @click="loadCanteenStats('today')" :type="statsTimeRange === 'today' ? 'primary' : ''">今日</el-button>
            <el-button @click="loadCanteenStats('week')" :type="statsTimeRange === 'week' ? 'primary' : ''">本周</el-button>
            <el-button @click="loadCanteenStats('month')" :type="statsTimeRange === 'month' ? 'primary' : ''">本月</el-button>
          </el-button-group>
        </div>
        <div class="chart-container">
          <div ref="canteenChart" class="chart"></div>
        </div>
      </div>

      <!-- 库存监控 -->
      <div class="panel-card">
        <div class="panel-header">
          <h3>库存监控</h3>
          <el-badge :value="inventoryAlerts.length" :hidden="inventoryAlerts.length === 0">
            <el-button size="small" @click="showInventoryDialog = true">查看详情</el-button>
          </el-badge>
        </div>
        <div class="inventory-summary">
          <div class="inventory-item">
            <div class="inventory-label">总材料数</div>
            <div class="inventory-value">{{ inventoryOverview.totalMaterials }}</div>
          </div>
          <div class="inventory-item warning">
            <div class="inventory-label">库存不足</div>
            <div class="inventory-value">{{ inventoryOverview.lowStockCount }}</div>
          </div>
          <div class="inventory-item danger">
            <div class="inventory-label">缺货</div>
            <div class="inventory-value">{{ inventoryOverview.outOfStockCount }}</div>
          </div>
          <div class="inventory-item">
            <div class="inventory-label">库存价值</div>
            <div class="inventory-value">{{ inventoryOverview.totalValue }}万</div>
          </div>
        </div>
      </div>

      <!-- 系统告警 -->
      <div class="panel-card" v-if="alerts.length > 0">
        <div class="panel-header">
          <h3>系统告警</h3>
          <el-badge :value="alerts.length" type="warning">
            <el-icon><Bell /></el-icon>
          </el-badge>
        </div>
        <div class="alerts-list">
          <div 
            v-for="alert in alerts" 
            :key="alert.id" 
            class="alert-item"
            :class="alert.type"
          >
            <el-icon class="alert-icon">
              <Warning v-if="alert.type === 'warning'" />
              <InfoFilled v-else />
            </el-icon>
            <div class="alert-content">
              <div class="alert-message">{{ alert.message }}</div>
              <div class="alert-time">{{ formatTime(alert.timestamp) }}</div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 库存详情弹窗 -->
    <el-dialog 
      v-model="showInventoryDialog" 
      title="库存预警详情" 
      width="800px"
    >
      <el-table :data="inventoryAlerts" stripe>
        <el-table-column prop="materialName" label="材料名称" />
        <el-table-column prop="currentStock" label="当前库存" />
        <el-table-column prop="unit" label="单位" />
        <el-table-column prop="alertThreshold" label="预警阈值" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 'out_of_stock' ? 'danger' : 'warning'">
              {{ row.status === 'out_of_stock' ? '缺货' : '库存不足' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onUnmounted, nextTick, computed } from 'vue'
import { ElMessage, ElLoading } from 'element-plus'
import * as echarts from 'echarts'
import { dashboardAPI } from '@/api/dashboard'

// 类型定义
interface MetricData {
  value: number
  change: number
  trend: 'up' | 'down' | 'stable'
}

interface KeyMetrics {
  totalRevenue: MetricData
  totalOrders: MetricData
  totalCustomers: MetricData
  avgOrderValue: MetricData
}

interface OperationalStatus {
  activeRestaurants: number
  totalRestaurants?: number
  activeWindows: number
  onlineStaff: number
  systemStatus: string
  lastUpdateTime: string
}

interface RealtimeStats {
  pending_orders: number
  preparing_orders: number
  ready_orders: number
  completed_orders: number
  hourly_orders: number
}

interface TopWindow {
  window_id: number
  window_name: string
  restaurant_name: string
  revenue: number
  orders: number
  customers: number
  rank?: number
}

interface Alert {
  id: string | number
  type: 'warning' | 'info' | 'error'
  message: string
  timestamp: string | Date
}

interface Restaurant {
  id: number
  name: string
}

interface InventoryOverview {
  totalMaterials: number
  lowStockCount: number
  outOfStockCount: number
  totalValue: string
}

interface InventoryAlert {
  id: number
  materialName: string
  currentStock: number
  unit: string
  alertThreshold: number
  status: 'low_stock' | 'out_of_stock'
}

// 响应式数据
const loading = ref<boolean>(false)
const lastUpdateTime = ref<string>('')
const selectedRestaurant = ref<number | null>(null)
const timeRange = ref<'today' | 'week' | 'month'>('today')
const revenueTimeRange = ref<'today' | 'week' | 'month'>('week')
const statsTimeRange = ref<'today' | 'week' | 'month'>('today')
const rankBy = ref<'revenue' | 'orders' | 'customers'>('revenue')
const showInventoryDialog = ref<boolean>(false)

// 图表引用
const revenueChart = ref<HTMLElement | null>(null)
const canteenChart = ref<HTMLElement | null>(null)

// 数据状态
const keyMetrics = ref<Partial<KeyMetrics>>({})
const operationalStatus = ref<Partial<OperationalStatus>>({})
const realtimeData = ref<any>({})
const realtimeStats = ref<Partial<RealtimeStats>>({})
const systemStatus = ref<string>('系统正常')
const topWindows = ref<TopWindow[]>([])
const restaurantList = ref<Restaurant[]>([])
const alerts = ref<Alert[]>([])
const inventoryOverview = ref<Partial<InventoryOverview>>({})
const inventoryAlerts = ref<InventoryAlert[]>([])

// 图表实例
let revenueChartInstance: echarts.ECharts | null = null
let canteenChartInstance: echarts.ECharts | null = null

// 计算属性
const hasKeyMetrics = computed(() => Object.keys(keyMetrics.value).length > 0)
const hasTopWindows = computed(() => topWindows.value.length > 0)
const hasAlerts = computed(() => alerts.value.length > 0)
const systemLoadPercentage = computed(() => Math.round(realtimeData.value.systemLoad || 0))

// 生命周期
onMounted(() => {
  initDashboard()
  startAutoRefresh()
  
  // 监听窗口大小变化，重新调整图表大小
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  stopAutoRefresh()
  destroyCharts()
  
  // 移除窗口大小变化监听
  window.removeEventListener('resize', handleResize)
})

// 自动刷新定时器
let refreshTimer = null

const startAutoRefresh = () => {
  refreshTimer = setInterval(() => {
    refreshData()
  }, 30000) // 30秒刷新一次
}

const stopAutoRefresh = () => {
  if (refreshTimer) {
    clearInterval(refreshTimer)
    refreshTimer = null
  }
}

// 防抖函数
const debounce = <T extends (...args: any[]) => any>(func: T, wait: number): T => {
  let timeout: NodeJS.Timeout
  return ((...args: any[]) => {
    clearTimeout(timeout)
    timeout = setTimeout(() => func.apply(this, args), wait)
  }) as T
}

// 初始化面板 - 优化版本
const initDashboard = async () => {
  if (loading.value) return // 防止重复加载
  
  loading.value = true
  const startTime = Date.now()
  
  try {
    // 先设置默认值，确保页面有基础显示
    validateAndSetDefaults()
    
    // 并行加载关键数据
    const criticalDataPromises = [
      loadOverviewData(),
      loadRealtimeData()
    ]
    
    // 并行加载非关键数据
    const nonCriticalDataPromises = [
      loadRevenueTrend(),
      loadTopWindows(),
      loadCanteenStats(),
      loadInventoryData(),
      loadHierarchyData(),
      loadMonitorCharts()
    ]
    
    // 先加载关键数据
    await Promise.allSettled(criticalDataPromises)
    
    // 然后加载非关键数据
    await Promise.allSettled(nonCriticalDataPromises)
    
    updateTime()
    
    // 确保最小加载时间，避免闪烁
    const loadTime = Date.now() - startTime
    if (loadTime < 500) {
      await new Promise(resolve => setTimeout(resolve, 500 - loadTime))
    }
    
  } catch (error) {
    handleApiError(error, 'Dashboard初始化')
  } finally {
    loading.value = false
  }
}

// 刷新数据 - 防抖版本
const refreshData = debounce(() => {
  initDashboard()
}, 300)

// 餐厅变更处理 - 防抖版本
const onRestaurantChange = debounce(() => {
  refreshData()
}, 500)

// 时间范围变更处理 - 防抖版本
const onTimeRangeChange = debounce(() => {
  refreshData()
}, 500)

// 加载概览数据
const loadOverviewData = async () => {
  try {
    const response = await dashboardAPI.getOverview({
      timeRange: timeRange.value,
      restaurantId: selectedRestaurant.value
    })
    
    if (response.code === 200) {
      const data = response.data
      
      // 直接使用后端返回的数据
      keyMetrics.value = data.keyMetrics || {}
      operationalStatus.value = data.operationalStatus || {}
      realtimeData.value = data.realtime || {}
    } else {
      throw new Error(response.message || '获取概览数据失败')
    }
  } catch (error) {
    handleApiError(error, '加载概览数据')
  }
}

// 加载实时数据
const loadRealtimeData = async () => {
  try {
    const response = await dashboardAPI.getRealtime({
      restaurantId: selectedRestaurant.value,
      includeHistory: false
    })
    
    if (response.code === 200) {
      const data = response.data
      
      // 直接使用后端返回的数据
      realtimeStats.value = data.orders_real_time || {}
      alerts.value = data.alerts || []
      
      // 更新系统状态
      const currentStatus = data.current_status || {}
      const systemLoad = currentStatus.system_load || 0
      if (systemLoad > 80) {
        systemStatus.value = '系统繁忙'
      } else if (systemLoad > 60) {
        systemStatus.value = '运行正常'
      } else {
        systemStatus.value = '系统空闲'
      }
    } else {
      throw new Error(response.message || '获取实时数据失败')
    }
  } catch (error) {
    handleApiError(error, '加载实时数据')
  }
}

// 加载营业额趋势
const loadRevenueTrend = async () => {
  try {
    const response = await dashboardAPI.getRevenueTrend({
      timeRange: revenueTimeRange.value,
      restaurantId: selectedRestaurant.value,
      breakdown: 'daily'
    })
    
    if (response.code === 200) {
      const data = response.data
      await nextTick()
      renderRevenueChart(data.time_series || [])
    } else {
      throw new Error(response.message || '获取营业额趋势失败')
    }
  } catch (error) {
    handleApiError(error, '加载营业额趋势')
  }
}

// 加载热门窗口
const loadTopWindows = async () => {
  try {
    const response = await dashboardAPI.getTopWindows({
      timeRange: timeRange.value,
      sortBy: rankBy.value,
      limit: 8,
      restaurantId: selectedRestaurant.value
    })
    
    if (response.code === 200) {
      const data = response.data
      topWindows.value = data.rankings || []
    } else {
      throw new Error(response.message || '获取热门窗口失败')
    }
  } catch (error) {
    handleApiError(error, '加载热门窗口')
  }
}

// 加载餐厅统计
const loadCanteenStats = async (timeRange = 'today') => {
  statsTimeRange.value = timeRange
  try {
    const response = await dashboardAPI.getCanteenStats({
      timeRange: timeRange,
      compareMode: 'restaurant'
    })
    
    if (response.code === 200) {
      const data = response.data
      await nextTick()
      renderCanteenChart(data.rankings || [])
    } else {
      throw new Error(response.message || '获取餐厅统计失败')
    }
  } catch (error) {
    handleApiError(error, '加载餐厅统计')
  }
}

// 加载库存数据
const loadInventoryData = async () => {
  try {
    const [overviewRes, alertsRes] = await Promise.all([
      dashboardAPI.getInventoryOverview({ 
        restaurantId: selectedRestaurant.value 
      }),
      dashboardAPI.getInventoryAlerts({ 
        restaurantId: selectedRestaurant.value 
      })
    ])
    
    if (overviewRes.code === 200) {
      inventoryOverview.value = overviewRes.data
    }
    
    if (alertsRes.code === 200) {
      inventoryAlerts.value = alertsRes.data.data || []
    }
  } catch (error) {
    handleApiError(error, '加载库存数据')
  }
}

// 加载层级数据
const loadHierarchyData = async () => {
  try {
    const response = await dashboardAPI.getHierarchy()
    
    if (response.code === 200) {
      const data = response.data
      restaurantList.value = data.restaurants || []
    } else {
      throw new Error(response.message || '获取层级数据失败')
    }
  } catch (error) {
    handleApiError(error, '加载层级数据')
  }
}

// 渲染营业额趋势图
const renderRevenueChart = (data: any[]) => {
  if (!data || data.length === 0) {
    console.log('营业额趋势图数据为空')
    return
  }
  
  const chartDom = revenueChart.value
  if (!chartDom) {
    console.log('营业额图表DOM未找到')
    return
  }
  
  if (revenueChartInstance) {
    revenueChartInstance.dispose()
  }
  
  revenueChartInstance = echarts.init(chartDom)
  
  const option = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(50, 50, 50, 0.95)',
      borderColor: 'transparent',
      borderRadius: 8,
      textStyle: {
        color: '#fff',
        fontSize: 14
      },
      formatter: (params: any) => {
        const data = params[0]
        return `
          <div style="padding: 8px;">
            <div style="margin-bottom: 6px; font-weight: 600;">${data.axisValue}</div>
            <div style="display: flex; align-items: center; gap: 8px;">
              <div style="width: 8px; height: 8px; background: #1890ff; border-radius: 50%;"></div>
              <span>营业额: ${formatCurrency(data.value)}</span>
            </div>
          </div>
        `
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '8%',
      top: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: data.map(item => item.date || item.time_point),
      axisLine: {
        lineStyle: {
          color: '#e6e6e6'
        }
      },
      axisTick: {
        show: false
      },
      axisLabel: {
        color: '#8c8c8c',
        fontSize: 12,
        formatter: (value: string) => {
          const date = new Date(value)
          return `${date.getMonth() + 1}/${date.getDate()}`
        }
      }
    },
    yAxis: {
      type: 'value',
      axisLine: {
        show: false
      },
      axisTick: {
        show: false
      },
      axisLabel: {
        color: '#8c8c8c',
        fontSize: 12,
        formatter: (value: number) => formatCurrency(value).replace('¥', '¥')
      },
      splitLine: {
        lineStyle: {
          color: '#f0f0f0',
          type: 'dashed'
        }
      }
    },
    series: [{
      data: data.map(item => item.revenue || 0),
      type: 'line',
      smooth: 0.3,
      symbol: 'circle',
      symbolSize: 6,
      lineStyle: {
        color: '#1890ff',
        width: 3
      },
      itemStyle: {
        color: '#1890ff',
        borderColor: '#fff',
        borderWidth: 2
      },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          {
            offset: 0,
            color: 'rgba(24, 144, 255, 0.16)'
          },
          {
            offset: 1,
            color: 'rgba(24, 144, 255, 0.02)'
          }
        ])
      },
      emphasis: {
        focus: 'series',
        itemStyle: {
          color: '#1890ff',
          borderColor: '#fff',
          borderWidth: 3,
          shadowBlur: 10,
          shadowColor: 'rgba(24, 144, 255, 0.3)'
        }
      },
      animationDuration: 2000,
      animationEasing: 'cubicOut'
    }]
  }
  
  revenueChartInstance.setOption(option)
}

// 渲染餐厅对比图
const renderCanteenChart = (data: any[]) => {
  if (!data || data.length === 0) return
  
  const chartDom = canteenChart.value
  if (!chartDom) return
  
  if (canteenChartInstance) {
    canteenChartInstance.dispose()
  }
  
  canteenChartInstance = echarts.init(chartDom)
  
  const colors = ['#1890ff', '#52c41a', '#faad14', '#f5222d', '#722ed1']
  
  const option = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(50, 50, 50, 0.95)',
      borderColor: 'transparent',
      borderRadius: 8,
      textStyle: {
        color: '#fff',
        fontSize: 14
      },
      axisPointer: {
        type: 'shadow',
        shadowStyle: {
          color: 'rgba(0, 0, 0, 0.1)'
        }
      }
    },
    legend: {
      data: ['营业额', '订单数', '客流量'],
      top: '5%',
      textStyle: {
        color: '#262626',
        fontSize: 12
      },
      itemGap: 20
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '15%',
      top: '18%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: data.map(item => item.restaurant_name || ''),
      axisLine: {
        lineStyle: {
          color: '#e6e6e6'
        }
      },
      axisTick: {
        show: false
      },
      axisLabel: {
        color: '#8c8c8c',
        fontSize: 12,
        interval: 0,
        rotate: 45
      }
    },
    yAxis: [
      {
        type: 'value',
        name: '营业额(¥)',
        position: 'left',
        axisLine: {
          show: false
        },
        axisTick: {
          show: false
        },
        axisLabel: {
          color: '#8c8c8c',
          fontSize: 12,
          formatter: (value: number) => formatCurrency(value).replace('¥', '¥')
        },
        splitLine: {
          lineStyle: {
            color: '#f0f0f0',
            type: 'dashed'
          }
        }
      },
      {
        type: 'value',
        name: '数量',
        position: 'right',
        axisLine: {
          show: false
        },
        axisTick: {
          show: false
        },
        axisLabel: {
          color: '#8c8c8c',
          fontSize: 12
        },
        splitLine: {
          show: false
        }
      }
    ],
    series: [
      {
        name: '营业额',
        type: 'bar',
        data: data.map(item => item.revenue || 0),
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#4facfe' },
            { offset: 1, color: '#00f2fe' }
          ]),
          borderRadius: [4, 4, 0, 0]
        },
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowColor: 'rgba(79, 172, 254, 0.3)'
          }
        },
        animationDuration: 1500,
        animationDelay: (idx: number) => idx * 100
      },
      {
        name: '订单数',
        type: 'bar',
        yAxisIndex: 1,
        data: data.map(item => item.orders || 0),
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#67e97b' },
            { offset: 1, color: '#38f9d7' }
          ]),
          borderRadius: [4, 4, 0, 0]
        },
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowColor: 'rgba(103, 233, 123, 0.3)'
          }
        },
        animationDuration: 1500,
        animationDelay: (idx: number) => idx * 100 + 200
      },
      {
        name: '客流量',
        type: 'bar',
        yAxisIndex: 1,
        data: data.map(item => item.customers || 0),
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#ffc947' },
            { offset: 1, color: '#ff9a56' }
          ]),
          borderRadius: [4, 4, 0, 0]
        },
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowColor: 'rgba(255, 201, 71, 0.3)'
          }
        },
        animationDuration: 1500,
        animationDelay: (idx: number) => idx * 100 + 400
      }
    ]
  }
  
  canteenChartInstance.setOption(option)
}

// 销毁图表
const destroyCharts = () => {
  if (revenueChartInstance) {
    revenueChartInstance.dispose()
    revenueChartInstance = null
  }
  if (canteenChartInstance) {
    canteenChartInstance.dispose()
    canteenChartInstance = null
  }
}

// 初始化图表
const initCharts = async () => {
  await nextTick()
  // 图表会在数据加载后自动渲染
}

// 时间范围变更处理
const changeTimeRange = (newTimeRange: string) => {
  timeRange.value = newTimeRange
  onTimeRangeChange()
}

// 更新时间
const updateTime = () => {
  lastUpdateTime.value = new Date().toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

// 加载监控图表数据
const loadMonitorCharts = async () => {
  try {
    const response = await dashboardAPI.getMonitorCharts({
      restaurantId: selectedRestaurant.value
    })
    
    if (response.code === 200) {
      const data = response.data
      // 处理监控图表数据
      console.log('监控图表数据:', data)
    } else {
      throw new Error(response.message || '获取监控图表数据失败')
    }
  } catch (error) {
    handleApiError(error, '加载监控图表数据')
  }
}

// 格式化变化百分比
const formatChangePercentage = (change: number): string => {
  if (typeof change !== 'number' || isNaN(change)) return '0%'
  const sign = change > 0 ? '+' : ''
  return `${sign}${change.toFixed(1)}%`
}

// 数据格式化工具函数
const formatCurrency = (value: number): string => {
  if (typeof value !== 'number' || isNaN(value)) return '¥0.00'
  return new Intl.NumberFormat('zh-CN', {
    style: 'currency',
    currency: 'CNY',
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  }).format(value)
}

const formatNumber = (value: number): string => {
  if (typeof value !== 'number' || isNaN(value)) return '0'
  return new Intl.NumberFormat('zh-CN').format(value)
}

const formatPercentage = (value: number): string => {
  if (typeof value !== 'number' || isNaN(value)) return '0%'
  const sign = value > 0 ? '+' : ''
  return `${sign}${value.toFixed(1)}%`
}

const formatChange = (change: number): string => {
  if (typeof change !== 'number' || isNaN(change)) return '0%'
  const sign = change > 0 ? '+' : ''
  return `${sign}${change.toFixed(1)}%`
}

const formatTime = (timestamp: string | Date): string => {
  try {
    const date = new Date(timestamp)
    return date.toLocaleString('zh-CN', {
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    })
  } catch {
    return '无效时间'
  }
}

// 获取指标标题
const getMetricTitle = (key: string): string => {
  const titleMap: Record<string, string> = {
    totalRevenue: '今日营业额',
    totalOrders: '今日订单数',
    totalCustomers: '今日客流量',
    avgOrderValue: '平均订单价值'
  }
  return titleMap[key] || key
}

// 格式化指标值
const formatMetricValue = (key: string, value: number): string => {
  if (typeof value !== 'number' || isNaN(value)) return '0'
  
  switch (key) {
    case 'totalRevenue':
    case 'avgOrderValue':
      return formatCurrency(value)
    case 'totalOrders':
    case 'totalCustomers':
      return formatNumber(value)
    default:
      return value.toString()
  }
}

// 格式化排行值
const formatRankValue = (rankBy: string, value: number): string => {
  if (typeof value !== 'number' || isNaN(value)) return '0'
  
  switch (rankBy) {
    case 'revenue':
      return formatCurrency(value)
    case 'orders':
    case 'customers':
      return formatNumber(value)
    default:
      return value.toString()
  }
}

// 获取趋势图标
const getTrendIcon = (trend: string): string => {
  const iconMap: Record<string, string> = {
    up: 'ArrowUp',
    down: 'ArrowDown',
    stable: 'Minus'
  }
  return iconMap[trend] || 'Minus'
}

// 获取系统状态类型
const getSystemStatusType = (status: string): 'success' | 'warning' | 'danger' | 'info' => {
  const typeMap: Record<string, 'success' | 'warning' | 'danger' | 'info'> = {
    '系统空闲': 'info',
    '运行正常': 'success',
    '系统繁忙': 'warning',
    '系统异常': 'danger'
  }
  return typeMap[status] || 'success'
}

// 获取排名样式类
const getRankClass = (index: number): string => {
  if (index === 0) return 'gold'
  if (index === 1) return 'silver'
  if (index === 2) return 'bronze'
  return ''
}

// 获取负载颜色
const getLoadColor = (load: number): string => {
  if (load > 80) return '#f5222d'
  if (load > 60) return '#faad14'
  return '#52c41a'
}

// 获取指标图标
const getMetricIcon = (key: string): string => {
  const iconMap: Record<string, string> = {
    totalRevenue: 'Money',
    totalOrders: 'Document',
    totalCustomers: 'User',
    avgOrderValue: 'TrendCharts'
  }
  return iconMap[key] || 'DataAnalysis'
}

// 获取指标图标样式类
const getMetricIconClass = (key: string): string => {
  const classMap: Record<string, string> = {
    totalRevenue: 'revenue-icon',
    totalOrders: 'orders-icon', 
    totalCustomers: 'customers-icon',
    avgOrderValue: 'avg-icon'
  }
  return classMap[key] || 'default-icon'
}

// 获取趋势文本
const getTrendText = (trend: string): string => {
  const textMap: Record<string, string> = {
    up: '上升',
    down: '下降',
    stable: '持平'
  }
  return textMap[trend] || '持平'
}

// 获取时间范围文本
const getTimeRangeText = (range: string): string => {
  const textMap: Record<string, string> = {
    'today': '今日',
    'week': '本周',
    'month': '本月'
  }
  return textMap[range] || '今日'
}

// 处理窗口大小变化
const handleResize = debounce(() => {
  if (revenueChartInstance) {
    revenueChartInstance.resize()
  }
  if (canteenChartInstance) {
    canteenChartInstance.resize()
  }
}, 300)

// 数据验证和默认值处理
const validateAndSetDefaults = () => {
  // 确保关键指标有默认值
  if (!keyMetrics.value || Object.keys(keyMetrics.value).length === 0) {
    keyMetrics.value = {
      totalRevenue: { value: 0, change: 0, trend: 'stable' },
      totalOrders: { value: 0, change: 0, trend: 'stable' },
      totalCustomers: { value: 0, change: 0, trend: 'stable' },
      avgOrderValue: { value: 0, change: 0, trend: 'stable' }
    }
  }
  
  // 确保运营状态有默认值
  if (!operationalStatus.value || Object.keys(operationalStatus.value).length === 0) {
    operationalStatus.value = {
      activeRestaurants: 0,
      activeWindows: 0,
      onlineStaff: 0,
      systemStatus: '系统正常',
      lastUpdateTime: new Date().toISOString()
    }
  }
  
  // 确保实时数据有默认值
  if (!realtimeStats.value || Object.keys(realtimeStats.value).length === 0) {
    realtimeStats.value = {
      pending_orders: 0,
      preparing_orders: 0,
      ready_orders: 0,
      completed_orders: 0,
      hourly_orders: 0
    }
  }
  
  // 确保数组数据有默认值
  if (!Array.isArray(topWindows.value)) {
    topWindows.value = []
  }
  
  if (!Array.isArray(alerts.value)) {
    alerts.value = []
  }
  
  if (!Array.isArray(inventoryAlerts.value)) {
    inventoryAlerts.value = []
  }
  
  if (!Array.isArray(restaurantList.value)) {
    restaurantList.value = []
  }
}

// 错误恢复处理
const handleApiError = (error: any, context: string) => {
  console.error(`${context}失败:`, error)
  
  // 根据错误类型显示不同的提示
  if (error.code === 'NETWORK_ERROR') {
    ElMessage.error('网络连接失败，请检查网络设置')
  } else if (error.code === 'TIMEOUT') {
    ElMessage.error('请求超时，请稍后重试')
  } else if (error.response?.status === 401) {
    ElMessage.error('登录已过期，请重新登录')
  } else if (error.response?.status === 403) {
    ElMessage.error('权限不足，无法访问该数据')
  } else {
    ElMessage.error(`${context}失败，请稍后重试`)
  }
  
  // 设置默认数据，确保页面正常显示
  validateAndSetDefaults()
}
</script>

<style scoped>
.dashboard-container {
  padding: 20px;
  background: #f5f7fa;
  min-height: 100vh;
}

.dashboard-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding: 20px 24px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
}

.header-title h1 {
  margin: 0 0 4px 0;
  color: #1a1a1a;
  font-size: 24px;
  font-weight: 600;
}

.update-time {
  color: #8c8c8c;
  font-size: 14px;
}

.header-filters {
  display: flex;
  gap: 12px;
  align-items: center;
}

.metrics-section {
  margin-bottom: 24px;
}

.metrics-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 20px;
}

.metric-card {
  background: white;
  padding: 24px;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
  transition: all 0.3s ease;
  border: 1px solid #f0f0f0;
}

.metric-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 20px rgba(0,0,0,0.12);
}

.metric-icon {
  margin-bottom: 16px;
}

.metric-icon .el-icon {
  font-size: 32px;
  padding: 12px;
  border-radius: 12px;
  color: white;
}

.revenue-icon .el-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.orders-icon .el-icon {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.customers-icon .el-icon {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.avg-icon .el-icon {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

.metric-content {
  text-align: left;
}

.metric-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.metric-title {
  color: #262626;
  font-size: 14px;
  font-weight: 500;
}

.metric-trend {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 4px 8px;
  border-radius: 6px;
  font-size: 12px;
}

.metric-trend.up {
  background: #f6ffed;
  color: #52c41a;
}

.metric-trend.down {
  background: #fff2f0;
  color: #f5222d;
}

.metric-trend.stable {
  background: #f0f0f0;
  color: #8c8c8c;
}

.metric-value {
  font-size: 32px;
  font-weight: 700;
  color: #1a1a1a;
  margin-bottom: 8px;
  line-height: 1;
}

.metric-subtitle {
  color: #8c8c8c;
  font-size: 13px;
}

.dashboard-panels {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 20px;
  margin-bottom: 20px;
}

.left-panel, .right-panel {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.panel-card {
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
  overflow: hidden;
  border: 1px solid #f0f0f0;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 20px 24px;
  border-bottom: 1px solid #f0f0f0;
  background: #fafafa;
}

.panel-title h3 {
  margin: 0 0 4px 0;
  color: #1a1a1a;
  font-size: 18px;
  font-weight: 600;
}

.panel-subtitle {
  color: #8c8c8c;
  font-size: 13px;
}

.panel-controls {
  display: flex;
  gap: 12px;
  align-items: center;
}

.chart-container {
  padding: 24px;
  height: 320px;
}

.chart {
  width: 100%;
  height: 100%;
}

.realtime-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 1px;
  background: #f0f0f0;
}

.realtime-item {
  display: flex;
  align-items: center;
  padding: 20px;
  background: white;
  transition: all 0.3s ease;
}

.realtime-item:hover {
  background: #fafafa;
}

.realtime-icon {
  margin-right: 16px;
  padding: 12px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.realtime-item.pending .realtime-icon {
  background: #fff7e6;
  color: #faad14;
}

.realtime-item.preparing .realtime-icon {
  background: #e6f7ff;
  color: #1890ff;
}

.realtime-item.ready .realtime-icon {
  background: #f6ffed;
  color: #52c41a;
}

.realtime-item.completed .realtime-icon {
  background: #f9f0ff;
  color: #722ed1;
}

.realtime-content {
  text-align: left;
}

.realtime-value {
  font-size: 24px;
  font-weight: 700;
  color: #1a1a1a;
  margin-bottom: 4px;
}

.realtime-label {
  color: #8c8c8c;
  font-size: 13px;
}

.ranking-list {
  max-height: 400px;
  overflow-y: auto;
}

.ranking-item {
  display: flex;
  align-items: center;
  padding: 16px 24px;
  border-bottom: 1px solid #f0f0f0;
  transition: all 0.3s ease;
}

.ranking-item:hover {
  background: #fafafa;
}

.ranking-item:last-child {
  border-bottom: none;
}

.rank-number {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  background: #f0f0f0;
  color: #8c8c8c;
  margin-right: 16px;
  font-size: 14px;
}

.rank-number.gold {
  background: linear-gradient(135deg, #ffd700, #ffed4e);
  color: white;
}

.rank-number.silver {
  background: linear-gradient(135deg, #c0c0c0, #e8e8e8);
  color: white;
}

.rank-number.bronze {
  background: linear-gradient(135deg, #cd7f32, #daa520);
  color: white;
}

.window-info {
  flex: 1;
}

.window-name {
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 4px;
}

.restaurant-name {
  color: #8c8c8c;
  font-size: 13px;
}

.rank-value {
  font-weight: 700;
  color: #1890ff;
  font-size: 16px;
}

.empty-state {
  padding: 40px 20px;
  text-align: center;
}

.status-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 1px;
  background: #f0f0f0;
}

.status-item {
  display: flex;
  align-items: center;
  padding: 20px;
  background: white;
  transition: all 0.3s ease;
}

.status-item:hover {
  background: #fafafa;
}

.status-item.load {
  grid-column: span 2;
}

.status-icon {
  margin-right: 16px;
  padding: 12px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.status-icon.restaurants {
  background: #e6f7ff;
  color: #1890ff;
}

.status-icon.windows {
  background: #f6ffed;
  color: #52c41a;
}

.status-icon.staff {
  background: #fff7e6;
  color: #faad14;
}

.status-content {
  text-align: left;
  flex: 1;
}

.status-value {
  font-size: 20px;
  font-weight: 700;
  color: #1a1a1a;
  margin-bottom: 4px;
  display: flex;
  align-items: center;
  gap: 12px;
}

.load-text {
  font-size: 16px;
  color: #1a1a1a;
}

.status-label {
  color: #8c8c8c;
  font-size: 13px;
}

.bottom-panels {
  display: grid;
  grid-template-columns: 2fr 1fr 1fr;
  gap: 20px;
}

.wide-panel {
  grid-column: span 1;
}

.inventory-summary {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 1px;
  background: #f0f0f0;
}

.inventory-item {
  text-align: center;
  padding: 20px;
  background: white;
  transition: all 0.3s ease;
}

.inventory-item:hover {
  background: #fafafa;
}

.inventory-item.warning {
  background: #fff7e6;
}

.inventory-item.danger {
  background: #fff2f0;
}

.inventory-label {
  color: #8c8c8c;
  font-size: 13px;
  margin-bottom: 8px;
}

.inventory-value {
  font-size: 24px;
  font-weight: 700;
  color: #1a1a1a;
}

.inventory-item.warning .inventory-value {
  color: #faad14;
}

.inventory-item.danger .inventory-value {
  color: #f5222d;
}

.alerts-list {
  max-height: 300px;
  overflow-y: auto;
}

.alert-item {
  display: flex;
  align-items: flex-start;
  padding: 16px 24px;
  border-bottom: 1px solid #f0f0f0;
  transition: all 0.3s ease;
}

.alert-item:hover {
  background: #fafafa;
}

.alert-item:last-child {
  border-bottom: none;
}

.alert-icon {
  margin-right: 12px;
  margin-top: 2px;
}

.alert-item.warning .alert-icon {
  color: #faad14;
}

.alert-item.info .alert-icon {
  color: #1890ff;
}

.alert-content {
  flex: 1;
}

.alert-message {
  color: #1a1a1a;
  line-height: 1.5;
  margin-bottom: 4px;
}

.alert-time {
  color: #8c8c8c;
  font-size: 12px;
}

@media (max-width: 1200px) {
  .dashboard-panels {
    grid-template-columns: 1fr;
  }
  
  .bottom-panels {
    grid-template-columns: 1fr;
  }
  
  .metrics-grid {
    grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  }
  
  .realtime-grid {
    grid-template-columns: 1fr;
  }
  
  .status-grid {
    grid-template-columns: 1fr;
  }
  
  .status-item.load {
    grid-column: span 1;
  }
}

@media (max-width: 768px) {
  .dashboard-container {
    padding: 12px;
  }
  
  .dashboard-header {
    flex-direction: column;
    gap: 16px;
    align-items: stretch;
  }
  
  .header-filters {
    justify-content: center;
  }
  
  .metrics-grid {
    grid-template-columns: 1fr;
  }
  
  .panel-header {
    flex-direction: column;
    gap: 12px;
    align-items: stretch;
  }
}

/* 骨架屏样式 */
.skeleton {
  position: relative;
  overflow: hidden;
}

.skeleton-element {
  background: linear-gradient(90deg, #f2f2f2 25%, #e6e6e6 50%, #f2f2f2 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s infinite;
  border-radius: 4px;
}

.skeleton-title {
  height: 16px;
  width: 60%;
  margin-bottom: 12px;
}

.skeleton-value {
  height: 32px;
  width: 80%;
  margin-bottom: 8px;
}

.skeleton-subtitle {
  height: 14px;
  width: 40%;
}

.metric-icon.skeleton-element {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  margin-bottom: 16px;
}

@keyframes skeleton-loading {
  0% {
    background-position: -200% 0;
  }
  100% {
    background-position: 200% 0;
  }
}

/* 空状态样式 */
.empty-metrics {
  grid-column: 1 / -1;
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 200px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
}

.empty-state {
  padding: 60px 20px;
  text-align: center;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
}

/* 过渡动画 */
.metric-card,
.panel-card,
.realtime-item,
.ranking-item,
.status-item,
.inventory-item,
.alert-item {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.metric-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 25px rgba(0,0,0,0.15);
}

.panel-card:hover {
  box-shadow: 0 4px 20px rgba(0,0,0,0.12);
}

/* 加载状态 */
.loading-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(255, 255, 255, 0.8);
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 12px;
  z-index: 10;
}

/* 脉冲动画 */
@keyframes pulse {
  0% {
    opacity: 1;
  }
  50% {
    opacity: 0.5;
  }
  100% {
    opacity: 1;
  }
}

.pulse {
  animation: pulse 2s cubic-bezier(0.4, 0, 0.6, 1) infinite;
}

/* 淡入动画 */
@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.fade-in {
  animation: fadeIn 0.6s ease-out;
}

/* 无障碍支持 */
.metric-card:focus,
.panel-card:focus,
.ranking-item:focus,
.status-item:focus {
  outline: 2px solid #1890ff;
  outline-offset: 2px;
}

.sr-only {
  position: absolute;
  width: 1px;
  height: 1px;
  padding: 0;
  margin: -1px;
  overflow: hidden;
  clip: rect(0, 0, 0, 0);
  white-space: nowrap;
  border: 0;
}

/* 高对比度模式支持 */
@media (prefers-contrast: high) {
  .metric-card,
  .panel-card {
    border: 2px solid #000;
  }
  
  .metric-trend.up {
    background: #000;
    color: #fff;
  }
  
  .metric-trend.down {
    background: #000;
    color: #fff;
  }
}

/* 减少动画模式支持 */
@media (prefers-reduced-motion: reduce) {
  *,
  *::before,
  *::after {
    animation-duration: 0.01ms !important;
    animation-iteration-count: 1 !important;
    transition-duration: 0.01ms !important;
  }
}

/* 深色模式支持 */
@media (prefers-color-scheme: dark) {
  .dashboard-container {
    background: #141414;
    color: #ffffff;
  }
  
  .dashboard-header,
  .metric-card,
  .panel-card {
    background: #1f1f1f;
    border-color: #333333;
    color: #ffffff;
  }
  
  .panel-header {
    background: #2a2a2a;
  }
  
  .metric-title,
  .panel-title h3 {
    color: #ffffff;
  }
  
  .metric-subtitle,
  .panel-subtitle {
    color: #999999;
  }
}
</style>
