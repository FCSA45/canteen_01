<template>
  <div class="traffic-monitor-container">
    <h1 class="page-title">食堂客流量实时监控</h1>
    
    <!-- 食堂和楼层选择区域 -->
    <div class="selection-area">
      <el-card shadow="hover" class="selection-card">
        <div class="selection-header">
          <el-icon class="header-icon"><HomeFilled /></el-icon>
          <span class="header-title">监控区域选择</span>
        </div>
        
        <div class="selection-content">
          <div class="selection-item">
            <span class="label">选择食堂：</span>
            <el-select 
              v-model="selectedCanteen" 
              placeholder="请选择食堂"
              @change="handleCanteenChange"
              class="select-control">
              <el-option
                v-for="item in canteenOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value">
              </el-option>
            </el-select>
          </div>
          
          <div class="selection-item">
            <span class="label">选择楼层：</span>
            <el-select 
              v-model="selectedFloor" 
              placeholder="请选择楼层"
              @change="handleFloorChange"
              class="select-control"
              :disabled="!selectedCanteen">
              <el-option
                v-for="item in floorOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value">
              </el-option>
            </el-select>
          </div>
          
          <div class="selection-actions">
            <el-button type="primary" @click="refreshData" :loading="loading">
              <el-icon><Refresh /></el-icon>
              刷新数据
            </el-button>
          </div>
        </div>
      </el-card>
      
      <!-- 最后更新时间 -->
      <div class="last-update">
        最后更新: {{ formatDateTime(lastUpdateTime) }}
      </div>
    </div>
    
    <!-- 实时监控区域 -->
    <el-row :gutter="20">
      <!-- 左侧：实时摄像头视图 -->
      <el-col :span="16">
        <el-card shadow="hover" class="monitor-card">
          <template #header>
            <div class="card-header">
              <div class="header-left">
                <el-icon class="header-icon"><PictureFilled /></el-icon>
                <span class="header-title">实时监控画面</span>
                <el-tag v-if="selectedCanteen && selectedFloor" size="small" effect="plain" type="info">
                  {{ getSelectedAreaName() }}
                </el-tag>
              </div>
              <div class="header-right">
                <el-button-group class="camera-controls">
                  <el-tooltip content="查看所有摄像头" placement="top">
                    <el-button size="small" @click="toggleCameraView('all')">
                      <el-icon><View /></el-icon>
                    </el-button>
                  </el-tooltip>
                  <el-tooltip content="查看主摄像头" placement="top">
                    <el-button size="small" @click="toggleCameraView('main')">
                      <el-icon><ZoomIn /></el-icon>
                    </el-button>
                  </el-tooltip>
                </el-button-group>
              </div>
            </div>
          </template>
          
          <div class="camera-view">
            <div v-if="!selectedCanteen || !selectedFloor" class="no-camera-selected">
              <el-empty description="请先选择食堂和楼层" />
            </div>
            <div v-else-if="cameraView === 'all'" class="multi-camera-grid">
              <!-- 多摄像头视图 -->
              <div class="camera-grid">
                <div v-for="n in 4" :key="n" class="camera-item">
                  <div class="camera-placeholder">
                    <div class="camera-label">摄像头 {{ n }}</div>
                    <div v-if="modelProcessing" class="processing-overlay">
                      <el-icon class="processing-icon"><Loading /></el-icon>
                      <div>AI分析中...</div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
            <div v-else class="single-camera-view">
              <!-- 单摄像头视图 -->
              <div class="camera-placeholder main-camera">
                <div class="camera-label">主摄像头</div>
                <div v-if="modelProcessing" class="processing-overlay">
                  <el-icon class="processing-icon"><Loading /></el-icon>
                  <div>AI分析中...</div>
                </div>
              </div>
            </div>
          </div>
          
          <div class="camera-info">
            <el-alert
              v-if="selectedCanteen && selectedFloor"
              type="info"
              :closable="false"
              show-icon
            >
              <div class="alert-content">
                <div>摄像头画面将通过D-FINE模型实时分析</div>
                <div class="model-info">模型: D-FINE {{ modelVersion }}</div>
              </div>
            </el-alert>
          </div>
        </el-card>
      </el-col>
      
      <!-- 右侧：客流数据卡片 -->
      <el-col :span="8">
        <el-card shadow="hover" class="stats-card">
          <template #header>
            <div class="card-header">
              <div class="header-left">
                <el-icon class="header-icon"><TrendCharts /></el-icon>
                <span class="header-title">客流统计</span>
              </div>
            </div>
          </template>
          
          <div v-if="!selectedCanteen || !selectedFloor" class="no-data">
            <el-empty description="暂无数据" />
          </div>
          <div v-else class="stats-content">
            <!-- 当前客流数据 -->
            <div class="stats-item current-flow">
              <div class="stats-label">当前客流量</div>
              <div class="stats-value-large">{{ trafficData.currentCount }}</div>
              <div class="stats-trend" :class="{'is-up': trafficData.trend > 0, 'is-down': trafficData.trend < 0}">
                <el-icon>
                  <ArrowUp v-if="trafficData.trend > 0" />
                  <ArrowDown v-else-if="trafficData.trend < 0" />
                  <Minus v-else />
                </el-icon>
                <span>{{ Math.abs(trafficData.trend) }}%</span>
              </div>
            </div>
            
            <!-- 容量使用率 -->
            <div class="stats-item">
              <div class="stats-label">容量使用率</div>
              <el-progress 
                :percentage="trafficData.usagePercentage" 
                :status="getCapacityStatus(trafficData.usagePercentage)"
                :stroke-width="15"
                class="capacity-progress"
              />
            </div>
            
            <!-- 拥挤状态 -->
            <div class="stats-item">
              <div class="stats-label">当前状态</div>
              <div class="crowd-status">
                <el-tag 
                  :type="getCrowdLevelType(trafficData.usagePercentage)" 
                  effect="dark"
                  size="large"
                  class="crowd-tag"
                >
                  {{ getCrowdLevelText(trafficData.usagePercentage) }}
                </el-tag>
              </div>
            </div>
            
            <!-- 预计等待时间 -->
            <div class="stats-item">
              <div class="stats-label">预计等待时间</div>
              <div class="wait-time">{{ trafficData.waitTime }} 分钟</div>
            </div>
            
            <div class="capacity-info">
              <div class="info-item">
                <span class="info-label">最大容量:</span>
                <span class="info-value">{{ trafficData.capacity }}人</span>
              </div>
              <div class="info-item">
                <span class="info-label">当前人数:</span>
                <span class="info-value">{{ trafficData.currentCount }}人</span>
              </div>
            </div>
            
            <!-- 建议 -->
            <div class="recommendation-section">
              <el-divider content-position="left">建议</el-divider>
              <div class="recommendation">
                {{ getRecommendation() }}
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 客流量趋势图 -->
    <el-card shadow="hover" class="chart-card" v-if="selectedCanteen && selectedFloor">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <el-icon class="header-icon"><TrendCharts /></el-icon>
            <span class="header-title">客流量趋势分析</span>
          </div>
          <div class="header-right">
            <el-radio-group v-model="trendTimeRange" size="small" @change="updateTrendChart">
              <el-radio-button value="today">今日</el-radio-button>
              <el-radio-button value="week">本周</el-radio-button>
              <el-radio-button value="month">本月</el-radio-button>
            </el-radio-group>
          </div>
        </div>
      </template>
      <div ref="trendChartRef" class="chart-container"></div>
    </el-card>
    
    <!-- 楼层热力图 -->
    <el-card shadow="hover" class="chart-card" v-if="selectedCanteen && selectedFloor">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <el-icon class="header-icon"><Location /></el-icon>
            <span class="header-title">楼层客流热力图</span>
            <el-tag size="small" effect="plain" type="info">
              {{ getSelectedAreaName() }}
            </el-tag>
          </div>
        </div>
      </template>
      <div ref="heatmapRef" class="chart-container heatmap-container"></div>
    </el-card>
    
    <!-- 更多内容将在后续步骤添加 -->
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, computed, nextTick, watch } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'

// 导入Element Plus图标
import {
  HomeFilled,
  Refresh,
  Download,
  View,
  Timer,
  Warning,
  TrendCharts,
  Share,
  Location,
  ZoomIn,
  PictureFilled,
  ArrowUp,
  ArrowDown,
  Minus,
  Loading,
  MapLocation
} from '@element-plus/icons-vue'

// 基本响应式状态
const loading = ref(false)
const refreshTimer = ref(null)
const lastUpdateTime = ref(new Date())
const selectedCanteen = ref('')
const selectedFloor = ref('')
const cameraView = ref('main') // 'main' or 'all'
const modelProcessing = ref(false)
const modelVersion = ref('L')

// 图表相关
const trendChartRef = ref(null)
const heatmapRef = ref(null)
const trendChart = ref(null)
const heatmapChart = ref(null)
const trendTimeRange = ref('today')

// 客流数据
const trafficData = reactive({
  currentCount: 0,
  capacity: 0,
  usagePercentage: 0,
  waitTime: 0,
  trend: 0
})

// 定义食堂和楼层选项
const canteenOptions = ref([
  { value: '1', label: '第一食堂' },
  { value: '2', label: '第二食堂' },
  { value: '3', label: '教工食堂' },
  { value: '4', label: '研究生食堂' }
])

// 楼层选项将根据选择的食堂动态生成
const floorOptions = ref([])

// 处理食堂变化
const handleCanteenChange = () => {
  selectedFloor.value = ''
  // 根据选择的食堂生成楼层选项
  if (selectedCanteen.value === '1') {
    floorOptions.value = [
      { value: '1', label: '一楼' },
      { value: '2', label: '二楼' },
      { value: '3', label: '三楼' }
    ]
  } else if (selectedCanteen.value === '2') {
    floorOptions.value = [
      { value: '1', label: '一楼' },
      { value: '2', label: '二楼' }
    ]
  } else if (selectedCanteen.value === '3') {
    floorOptions.value = [
      { value: '1', label: '一楼' }
    ]
  } else if (selectedCanteen.value === '4') {
    floorOptions.value = [
      { value: '1', label: '一楼' },
      { value: '2', label: '二楼' },
      { value: '3', label: '三楼' },
      { value: '4', label: '四楼' }
    ]
  } else {
    floorOptions.value = []
  }
}

// 处理楼层变化
const handleFloorChange = () => {
  if (selectedCanteen.value && selectedFloor.value) {
    loadFloorData()
  }
}

// 加载楼层数据
const loadFloorData = () => {
  loading.value = true
  modelProcessing.value = true
  
  // 模拟API调用和D-FINE模型分析
  setTimeout(() => {
    // 模拟不同楼层和食堂的数据
    const maxCapacity = getCanteenCapacity(selectedCanteen.value, selectedFloor.value)
    const count = Math.floor(Math.random() * maxCapacity * 0.9) + 10
    const usage = Math.round((count / maxCapacity) * 100)
    
    trafficData.currentCount = count
    trafficData.capacity = maxCapacity
    trafficData.usagePercentage = usage
    trafficData.waitTime = calculateWaitTime(usage)
    trafficData.trend = Math.floor(Math.random() * 20) - 10 // 范围: -10% 到 +10%
    
    loading.value = false
    modelProcessing.value = false
    lastUpdateTime.value = new Date()
    ElMessage.success('数据已更新')

    // 更新图表
    nextTick(() => {
      initTrendChart()
      initHeatmapChart()
    })
  }, 2000)
}

// 获取所选区域名称
const getSelectedAreaName = () => {
  if (!selectedCanteen.value || !selectedFloor.value) return ''
  
  const canteen = canteenOptions.value.find(item => item.value === selectedCanteen.value)
  const floor = floorOptions.value.find(item => item.value === selectedFloor.value)
  
  return `${canteen?.label || ''} - ${floor?.label || ''}`
}

// 获取食堂容量
const getCanteenCapacity = (canteenId, floorId) => {
  const capacityMap = {
    '1': { '1': 150, '2': 200, '3': 180 },
    '2': { '1': 180, '2': 220 },
    '3': { '1': 100 },
    '4': { '1': 220, '2': 250, '3': 200, '4': 150 }
  }
  
  return capacityMap[canteenId]?.[floorId] || 100
}

// 切换摄像头视图
const toggleCameraView = (view) => {
  cameraView.value = view
}

// 计算等待时间
const calculateWaitTime = (usage) => {
  if (usage < 30) return 0
  if (usage < 60) return 5
  if (usage < 80) return 15
  return 30
}

// 获取容量状态
const getCapacityStatus = (percentage) => {
  if (percentage < 60) return 'success'
  if (percentage < 80) return 'warning'
  return 'exception'
}

// 获取拥挤程度类型
const getCrowdLevelType = (percentage) => {
  if (percentage < 30) return 'success'
  if (percentage < 60) return 'info'
  if (percentage < 80) return 'warning'
  return 'danger'
}

// 获取拥挤程度文本
const getCrowdLevelText = (percentage) => {
  if (percentage < 30) return '空闲'
  if (percentage < 60) return '一般'
  if (percentage < 80) return '较忙'
  return '拥挤'
}

// 获取建议
const getRecommendation = () => {
  const percentage = trafficData.usagePercentage
  
  if (percentage < 30) {
    return '当前客流量较少，无需等待，适合就餐。'
  } else if (percentage < 60) {
    return '客流量适中，可能需要短暂等待。'
  } else if (percentage < 80) {
    return '当前客流量较大，建议错峰就餐或考虑其他餐厅。'
  } else {
    return '当前非常拥挤，建议延迟用餐或选择其他餐厅。'
  }
}

// 刷新数据
const refreshData = () => {
  if (selectedCanteen.value && selectedFloor.value) {
    loadFloorData()
  } else {
    ElMessage.warning('请先选择食堂和楼层')
  }
}

// 格式化日期时间
const formatDateTime = (date) => {
  const options = { 
    year: 'numeric', 
    month: '2-digit', 
    day: '2-digit',
    hour: '2-digit', 
    minute: '2-digit',
    second: '2-digit',
    hour12: false 
  }
  return new Intl.DateTimeFormat('zh-CN', options).format(date)
}

// 启动自动刷新
const startRefreshTimer = () => {
  stopRefreshTimer()
  refreshTimer.value = setInterval(() => {
    if (selectedCanteen.value && selectedFloor.value) {
      loadFloorData()
    }
  }, 60000) // 每分钟刷新一次
}

// 停止自动刷新
const stopRefreshTimer = () => {
  if (refreshTimer.value) {
    clearInterval(refreshTimer.value)
    refreshTimer.value = null
  }
}

// 初始化趋势图表
const initTrendChart = () => {
  try {
    if (!trendChartRef.value) {
      console.warn('趋势图表容器DOM元素不存在，无法初始化图表')
      return
    }

    // 如果图表已存在，先销毁
    if (trendChart.value) {
      trendChart.value.dispose()
      trendChart.value = null
    }

    // 确保DOM已经渲染完成
    nextTick(() => {
      try {
        // 确保DOM元素依然存在（可能在nextTick过程中路由发生变化）
        if (!trendChartRef.value) return
        
        // 创建新图表
        trendChart.value = echarts.init(trendChartRef.value)
        
        // 准备数据
        const timeData = generateTimeData()
        
        // 设置图表配置
        const option = {
          tooltip: {
            trigger: 'axis',
            formatter: function(params) {
              return `${params[0].name}<br/>${params[0].marker}客流量: ${params[0].value}人`
            }
          },
          grid: {
            left: '3%',
            right: '4%',
            bottom: '3%',
            containLabel: true
          },
          xAxis: {
            type: 'category',
            data: timeData.times,
            boundaryGap: false,
            axisLabel: {
              formatter: function(value) {
                return value.split(' ')[1] // 只显示时间部分
              }
            }
          },
          yAxis: {
            type: 'value',
            name: '人数',
            axisLabel: {
              formatter: '{value}人'
            }
          },
          series: [
            {
              name: '客流量',
              type: 'line',
              data: timeData.values,
              smooth: true,
              showSymbol: false,
              lineStyle: {
                width: 3,
                shadowColor: 'rgba(0,0,0,0.3)',
                shadowBlur: 10,
                shadowOffsetY: 5
              },
              areaStyle: {
                color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                  {
                    offset: 0,
                    color: 'rgba(65, 159, 255, 0.6)'
                  },
                  {
                    offset: 1,
                    color: 'rgba(65, 159, 255, 0.1)'
                  }
                ])
              },
              markPoint: {
                data: [
                  { type: 'max', name: '最大值' },
                  { type: 'min', name: '最小值' }
                ]
              },
              markLine: {
                data: [{ type: 'average', name: '平均值' }]
              }
            }
          ],
          backgroundColor: 'transparent'
        }
        
        // 应用配置
        trendChart.value.setOption(option)
        
        // 处理窗口大小变化时图表调整
        window.addEventListener('resize', handleResize)
      } catch (err) {
        console.error('趋势图表初始化失败:', err)
      }
    })
  } catch (err) {
    console.error('趋势图表初始化过程出错:', err)
  }
}

// 更新趋势图表
const updateTrendChart = () => {
  try {
    if (!trendChart.value) return
    
    // 根据选择的时间范围更新数据
    const timeData = generateTimeData()
    
    const option = {
      xAxis: {
        data: timeData.times
      },
      series: [
        {
          data: timeData.values
        }
      ]
    }
    
    trendChart.value.setOption(option)
  } catch (err) {
    console.error('趋势图表更新失败:', err)
  }
}

// 生成时间数据
const generateTimeData = () => {
  try {
    const times = []
    const values = []
    
    const now = new Date()
    const range = trendTimeRange.value
    
    // 根据选择的范围生成数据
    if (range === 'today') {
      // 今天的每个小时
      for (let i = 6; i < 24; i++) {
        const hour = i < 10 ? `0${i}` : `${i}`
        times.push(`${now.toLocaleDateString()} ${hour}:00`)
        
        // 生成客流量数据
        const capacity = getCanteenCapacity(selectedCanteen.value, selectedFloor.value)
        
        // 根据时段调整客流量
        let ratio = 0.1 // 基础客流比例
        
        // 早餐高峰: 7-8点
        if (i === 7 || i === 8) {
          ratio = 0.6
        }
        // 午餐高峰: 11-13点
        else if (i >= 11 && i <= 13) {
          ratio = 0.8
        }
        // 晚餐高峰: 17-19点
        else if (i >= 17 && i <= 19) {
          ratio = 0.7
        }
        
        // 加入随机波动
        ratio += (Math.random() * 0.2 - 0.1)
        // 确保比例在合理范围内
        ratio = Math.max(0.05, Math.min(0.95, ratio))
        
        const value = Math.round(capacity * ratio)
        values.push(value)
      }
    } else if (range === 'week') {
      // 本周的每一天
      const dayNames = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
      const today = now.getDay()
      
      for (let i = 0; i < 7; i++) {
        const dayIndex = (i + today) % 7
        times.push(dayNames[dayIndex])
        
        // 生成客流量数据
        const capacity = getCanteenCapacity(selectedCanteen.value, selectedFloor.value)
        
        // 工作日客流量较大，周末较小
        let ratio = 0.3 // 基础客流比例
        
        if (dayIndex >= 1 && dayIndex <= 5) { // 工作日
          ratio = 0.7
        }
        
        // 加入随机波动
        ratio += (Math.random() * 0.2 - 0.1)
        // 确保比例在合理范围内
        ratio = Math.max(0.2, Math.min(0.9, ratio))
        
        const value = Math.round(capacity * ratio)
        values.push(value)
      }
    } else if (range === 'month') {
      // 本月的每一天
      const daysInMonth = new Date(now.getFullYear(), now.getMonth() + 1, 0).getDate()
      const currentDate = now.getDate()
      
      for (let i = 1; i <= daysInMonth; i++) {
        times.push(`${i}日`)
        
        // 生成客流量数据
        const capacity = getCanteenCapacity(selectedCanteen.value, selectedFloor.value)
        
        // 月初和月末客流量较小，月中较大
        let ratio = 0.5 // 基础客流比例
        
        if (i < 5 || i > daysInMonth - 5) {
          ratio = 0.4
        }
        
        // 加入随机波动
        ratio += (Math.random() * 0.3 - 0.15)
        // 确保比例在合理范围内
        ratio = Math.max(0.2, Math.min(0.9, ratio))
        
        const value = Math.round(capacity * ratio)
        values.push(value)
      }
    }
    
    return { times, values }
  } catch (err) {
    console.error('生成时间数据失败:', err)
    // 返回默认数据，避免图表渲染失败
    return { times: ['00:00'], values: [0] }
  }
}

// 初始化热力图
const initHeatmapChart = () => {
  try {
    if (!heatmapRef.value) {
      console.warn('热力图容器DOM元素不存在，无法初始化图表')
      return
    }

    // 如果图表已存在，先销毁
    if (heatmapChart.value) {
      heatmapChart.value.dispose()
      heatmapChart.value = null
    }

    // 确保DOM已经渲染完成
    nextTick(() => {
      try {
        // 确保DOM元素依然存在
        if (!heatmapRef.value) return
        
        // 创建新图表
        heatmapChart.value = echarts.init(heatmapRef.value)
        
        // 准备区域数据，根据食堂和楼层
        const areaData = generateHeatmapData()
        
        // 设置图表配置
        const option = {
          tooltip: {
            position: 'top',
            formatter: function (params) {
              return `${params.data[2]}人`
            }
          },
          grid: {
            left: '3%',
            right: '7%',
            bottom: '3%',
            containLabel: true
          },
          xAxis: {
            type: 'category',
            data: areaData.xLabels,
            splitArea: {
              show: true
            }
          },
          yAxis: {
            type: 'category',
            data: areaData.yLabels,
            splitArea: {
              show: true
            }
          },
          visualMap: {
            min: 0,
            max: 50,
            calculable: true,
            orient: 'horizontal',
            left: 'center',
            bottom: '0%',
            text: ['高', '低'],
            textStyle: {
              color: '#333'
            }
          },
          series: [
            {
              name: '客流热力图',
              type: 'heatmap',
              data: areaData.values,
              label: {
                show: true
              },
              emphasis: {
                itemStyle: {
                  shadowBlur: 10,
                  shadowColor: 'rgba(0, 0, 0, 0.5)'
                }
              }
            }
          ],
          backgroundColor: 'transparent'
        }
        
        // 应用配置
        heatmapChart.value.setOption(option)
      } catch (err) {
        console.error('热力图初始化失败:', err)
      }
    })
  } catch (err) {
    console.error('热力图初始化过程出错:', err)
  }
}

// 生成热力图数据
const generateHeatmapData = () => {
  try {
    const xLabels = []
    const yLabels = []
    const values = []
    
    // 根据不同食堂和楼层生成不同的区域
    if (selectedCanteen.value === '1') {
      // 第一食堂
      xLabels.push('窗口区', '自选区', '快餐区', '面条区', '饮品区')
      yLabels.push('入口处', '中间区域', '靠窗区域', '出口处')
    } else if (selectedCanteen.value === '2') {
      // 第二食堂
      xLabels.push('炒菜区', '蒸煮区', '小吃区', '烧烤区', '冷饮区', '水果区')
      yLabels.push('北区', '中区', '南区')
    } else if (selectedCanteen.value === '3') {
      // 教工食堂
      xLabels.push('特色菜区', '家常菜区', '套餐区', '点心区')
      yLabels.push('教师区', '公共区')
    } else {
      // 研究生食堂
      xLabels.push('中式区', '西式区', '快餐区', '小吃区', '饮品区')
      yLabels.push('东区', '中区', '西区', '南区')
    }
    
    // 生成热力图数据
    for (let i = 0; i < yLabels.length; i++) {
      for (let j = 0; j < xLabels.length; j++) {
        // 根据区域特点生成客流量
        let baseValue = 20
        
        // 食堂中间区域通常客流量较大
        if (i === Math.floor(yLabels.length / 2)) {
          baseValue += 10
        }
        
        // 窗口区和快餐区客流量较大
        if (j === 0 || j === 2) {
          baseValue += 15
        }
        
        // 加入随机波动
        const randomFactor = Math.random() * 15 - 5
        const value = Math.round(Math.max(5, baseValue + randomFactor))
        
        values.push([j, i, value])
      }
    }
    
    return { xLabels, yLabels, values }
  } catch (err) {
    console.error('生成热力图数据失败:', err)
    // 返回默认数据，避免图表渲染失败
    return { xLabels: ['默认'], yLabels: ['默认'], values: [[0, 0, 0]] }
  }
}

// 处理窗口大小变化
const handleResize = () => {
  try {
    if (trendChart.value) {
      trendChart.value.resize()
    }
    if (heatmapChart.value) {
      heatmapChart.value.resize()
    }
  } catch (err) {
    console.error('调整图表大小失败:', err)
  }
}

// 监听选择变化
watch([selectedCanteen, selectedFloor], () => {
  if (selectedCanteen.value && selectedFloor.value) {
    // 使用setTimeout确保DOM已更新
    setTimeout(() => {
      try {
        initTrendChart()
        initHeatmapChart()
      } catch (err) {
        console.error('监听变化时图表初始化失败:', err)
      }
    }, 100)
  }
})

// 安全地销毁图表实例
const safeDisposeCharts = () => {
  try {
    // 移除窗口大小变化监听
    window.removeEventListener('resize', handleResize)
    
    // 销毁图表
    if (trendChart.value) {
      trendChart.value.dispose()
      trendChart.value = null
    }
    if (heatmapChart.value) {
      heatmapChart.value.dispose()
      heatmapChart.value = null
    }
  } catch (err) {
    console.error('销毁图表实例失败:', err)
  }
}

// 生命周期钩子
onMounted(() => {
  try {
    // 开始自动刷新
    startRefreshTimer()
    
    // 等待DOM渲染完成后再初始化图表
    setTimeout(() => {
      if (selectedCanteen.value && selectedFloor.value) {
        initTrendChart()
        initHeatmapChart()
      }
    }, 500)
  } catch (err) {
    console.error('组件挂载时初始化失败:', err)
  }
})

onUnmounted(() => {
  try {
    // 停止自动刷新
    stopRefreshTimer()
    
    // 安全地销毁图表实例
    safeDisposeCharts()
  } catch (err) {
    console.error('组件卸载时清理失败:', err)
  }
})
</script>

<style scoped>
.traffic-monitor-container {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: calc(100vh - 60px);
}

.page-title {
  font-size: 24px;
  color: #303133;
  margin-bottom: 20px;
  font-weight: 500;
}

.selection-area {
  margin-bottom: 20px;
}

.selection-card {
  margin-bottom: 15px;
}

.selection-header {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
}

.header-icon {
  margin-right: 8px;
  font-size: 18px;
  color: #409EFF;
}

.header-title {
  font-size: 16px;
  font-weight: 500;
}

.selection-content {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
}

.selection-item {
  display: flex;
  align-items: center;
  margin-right: 20px;
  margin-bottom: 10px;
}

.label {
  margin-right: 10px;
  white-space: nowrap;
}

.select-control {
  width: 180px;
}

.selection-actions {
  margin-left: auto;
}

.last-update {
  font-size: 12px;
  color: #909399;
  text-align: right;
}

/* 卡片通用样式 */
.monitor-card,
.stats-card {
  height: 500px;
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left {
  display: flex;
  align-items: center;
}

/* 摄像头视图样式 */
.camera-view {
  height: 360px;
  background-color: #f0f2f5;
  border-radius: 4px;
  overflow: hidden;
  position: relative;
}

.no-camera-selected {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.multi-camera-grid {
  height: 100%;
}

.camera-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  grid-template-rows: repeat(2, 1fr);
  gap: 10px;
  height: 100%;
  padding: 10px;
}

.camera-item {
  overflow: hidden;
  border-radius: 4px;
}

.camera-placeholder {
  height: 100%;
  background-color: #303133;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  border-radius: 4px;
}

.camera-label {
  font-size: 14px;
  opacity: 0.7;
}

.single-camera-view {
  height: 100%;
  padding: 10px;
}

.main-camera {
  height: 100%;
}

.processing-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.7);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 16px;
}

.processing-icon {
  font-size: 24px;
  margin-bottom: 10px;
  animation: spin 2s linear infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.camera-info {
  margin-top: 15px;
}

.alert-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.model-info {
  font-weight: bold;
}

/* 客流统计样式 */
.stats-content {
  height: 400px;
  display: flex;
  flex-direction: column;
}

.no-data {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.stats-item {
  margin-bottom: 25px;
}

.stats-label {
  font-size: 14px;
  color: #606266;
  margin-bottom: 8px;
}

.current-flow {
  display: flex;
  align-items: flex-end;
  margin-bottom: 30px;
}

.stats-value-large {
  font-size: 48px;
  font-weight: bold;
  color: #303133;
  line-height: 1;
  margin-right: 15px;
}

.stats-trend {
  display: flex;
  align-items: center;
  color: #909399;
  font-size: 14px;
}

.stats-trend.is-up {
  color: #f56c6c;
}

.stats-trend.is-down {
  color: #67c23a;
}

.stats-trend .el-icon {
  margin-right: 5px;
}

.capacity-progress {
  margin-top: 5px;
}

.crowd-status {
  margin-top: 5px;
}

.crowd-tag {
  font-size: 16px;
  padding: 8px 15px;
}

.wait-time {
  font-size: 24px;
  font-weight: 500;
  color: #303133;
}

.capacity-info {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20px;
}

.info-item {
  display: flex;
  align-items: center;
}

.info-label {
  color: #909399;
  margin-right: 5px;
}

.info-value {
  font-weight: 500;
}

.recommendation-section {
  margin-top: auto;
}

.recommendation {
  padding: 10px;
  background-color: #f0f9eb;
  border-radius: 4px;
  color: #67c23a;
  font-size: 14px;
}

/* 新增图表样式 */
.chart-card {
  margin-bottom: 20px;
}

.chart-container {
  height: 400px;
  width: 100%;
}

.heatmap-container {
  height: 450px;
}
</style>
