<template>
  <div class="menu-assistant">
    <div class="page-header">
      <div class="header-left">
        <el-button class="back-button" @click="goBack" text>
          <el-icon><ArrowLeft /></el-icon>
        </el-button>
        <h2 class="page-title">AI菜品助手</h2>
      </div>
      <el-date-picker
        v-model="selectedDate"
        type="date"
        :size="'small'"
        :placeholder="'选择日期'"
        format="YYYY-MM-DD"
        value-format="YYYY-MM-DD"
        :disabled-date="disablePastDate"
      />
    </div>

    <!-- 分析结果区域 -->
    <div class="analysis-container" v-if="!isLoading && !isGenerating">
      <div class="section-title">
        <span>销售数据分析</span>
      </div>
      <div class="data-cards">
        <div class="data-card">
          <div class="card-title">预计客流量</div>
          <div class="card-value">{{ analysis.expectedCustomers }}</div>
          <div class="card-trend" :class="{ 'up': analysis.customerTrend > 0, 'down': analysis.customerTrend < 0, 'neutral': analysis.customerTrend === 0 }">
            <el-icon v-if="analysis.customerTrend !== 0"><component :is="analysis.customerTrend > 0 ? 'ArrowUp' : 'ArrowDown'" /></el-icon>
            <span>{{ Math.abs(analysis.customerTrend) }}%</span>
          </div>
        </div>
        <div class="data-card">
          <div class="card-title">预计营业额</div>
          <div class="card-value">¥{{ analysis.expectedRevenue }}</div>
          <div class="card-trend" :class="{ 'up': analysis.revenueTrend > 0, 'down': analysis.revenueTrend < 0, 'neutral': analysis.revenueTrend === 0 }">
            <el-icon v-if="analysis.revenueTrend !== 0"><component :is="analysis.revenueTrend > 0 ? 'ArrowUp' : 'ArrowDown'" /></el-icon>
            <span>{{ Math.abs(analysis.revenueTrend) }}%</span>
          </div>
        </div>
      </div>

      <!-- 菜品推荐 -->
      <div class="section-title">
        <span>菜品推荐</span>
        <el-button type="primary" size="small" @click="generateRecommendations" :loading="isGenerating">
          {{ isGenerating ? '生成中...' : '重新生成' }}
        </el-button>
      </div>
      
      <div class="recommendation-container">
        <div class="recommendation-tabs">
          <div 
            v-for="tab in recommendationTabs" 
            :key="tab.value"
            :class="['recommendation-tab', { active: currentTab === tab.value }]"
            @click="currentTab = tab.value"
          >
            {{ tab.label }}
          </div>
        </div>
        
        <div class="recommendation-content">
          <template v-if="currentTab === 'popular'">
            <div class="dish-list">
              <div v-for="(dish, index) in recommendations.popular" :key="index" class="dish-item">
                <div class="dish-icon">
                  <el-icon><ShoppingBag /></el-icon>
                </div>
                <div class="dish-info">
                  <div class="dish-name">{{ dish.name }}</div>
                  <div class="dish-desc">{{ dish.description }}</div>
                </div>
                <div class="dish-actions">
                  <el-checkbox v-model="dish.selected" />
                </div>
              </div>
            </div>
          </template>
          
          <template v-else-if="currentTab === 'seasonal'">
            <div class="dish-list">
              <div v-for="(dish, index) in recommendations.seasonal" :key="index" class="dish-item">
                <div class="dish-icon seasonal">
                  <el-icon><ShoppingBag /></el-icon>
                </div>
                <div class="dish-info">
                  <div class="dish-name">{{ dish.name }}</div>
                  <div class="dish-desc">{{ dish.description }}</div>
                </div>
                <div class="dish-actions">
                  <el-checkbox v-model="dish.selected" />
                </div>
              </div>
            </div>
          </template>
          
          <template v-else-if="currentTab === 'profit'">
            <div class="dish-list">
              <div v-for="(dish, index) in recommendations.profit" :key="index" class="dish-item">
                <div class="dish-icon profit">
                  <el-icon><ShoppingBag /></el-icon>
                </div>
                <div class="dish-info">
                  <div class="dish-name">{{ dish.name }}</div>
                  <div class="dish-desc">{{ dish.description }}</div>
                </div>
                <div class="dish-actions">
                  <el-checkbox v-model="dish.selected" />
                </div>
              </div>
            </div>
          </template>
        </div>
      </div>

      <!-- AI 分析洞察 -->
      <div class="section-title">
        <span>AI 分析洞察</span>
      </div>
      <div class="insights-container">
        <div class="insight-item" v-for="(insight, index) in analysis.insights" :key="index">
          <div class="insight-icon" :class="insight.type">
            <el-icon><component :is="insight.icon" /></el-icon>
          </div>
          <div class="insight-text">{{ insight.text }}</div>
        </div>
      </div>

      <!-- 操作按钮 -->
      <div class="action-buttons">
        <el-button type="primary" @click="applyRecommendations" :disabled="!hasSelectedDishes">应用到菜单</el-button>
        <el-button @click="askQuestion">向AI提问</el-button>
      </div>
    </div>

    <!-- 加载状态 -->
    <div class="loading-container" v-if="isLoading">
      <el-skeleton :rows="10" animated />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowUp, ArrowDown, ShoppingBag, TrendCharts, DataLine, ShoppingCart, Money, User, ArrowLeft } from '@element-plus/icons-vue'
import { format, addDays, isBefore } from 'date-fns'
import { useRouter } from 'vue-router'

// 路由
const router = useRouter()

// 状态变量
const selectedDate = ref(format(addDays(new Date(), 1), 'yyyy-MM-dd'))
const isLoading = ref(true)
const isGenerating = ref(false)
const currentTab = ref('popular')

// 推荐标签页
const recommendationTabs = [
  { label: '热门菜品', value: 'popular' },
  { label: '时令菜品', value: 'seasonal' },
  { label: '高利润菜品', value: 'profit' }
]

// 模拟数据
const analysis = ref({
  expectedCustomers: '320-380',
  customerTrend: 5,
  expectedRevenue: '12,500-15,000',
  revenueTrend: 8,
  insights: [
    {
      icon: 'TrendCharts',
      type: 'positive',
      text: '周三客流量通常比周二高10-15%，建议增加主食供应量'
    },
    {
      icon: 'DataLine',
      type: 'neutral',
      text: '明天天气预报为晴天，温度适中，适合推出凉菜和特色小吃'
    },
    {
      icon: 'ShoppingCart',
      type: 'positive',
      text: '近期麻辣类菜品销量上升20%，可以考虑增加相关品类'
    },
    {
      icon: 'Money',
      type: 'negative',
      text: '部分蔬菜价格上涨，建议调整使用季节性蔬菜降低成本'
    }
  ]
})

// 菜品推荐
const recommendations = ref({
  popular: [
    { name: '麻辣香锅', description: '上周销量前三，客单价高', selected: false },
    { name: '黄焖鸡米饭', description: '常年热销品，利润稳定', selected: false },
    { name: '酸菜鱼', description: '近期好评率提升15%', selected: false },
    { name: '水煮肉片', description: '麻辣类菜品中销量最高', selected: false }
  ],
  seasonal: [
    { name: '时令蔬菜沙拉', description: '应季蔬菜，成本低', selected: false },
    { name: '小龙虾盖饭', description: '当季特色，高客单价', selected: false },
    { name: '西红柿鸡蛋面', description: '简单易制作，利润高', selected: false },
    { name: '凉拌三丝', description: '夏季热门凉菜', selected: false }
  ],
  profit: [
    { name: '麻辣烫', description: '食材成本低，客单价高', selected: false },
    { name: '炒饭系列', description: '原料灵活，利润空间大', selected: false },
    { name: '特色奶茶', description: '高利润饮品，带动销量', selected: false },
    { name: '自选套餐', description: '提高翻台率，增加总收入', selected: false }
  ]
})

// 计算属性
const hasSelectedDishes = computed(() => {
  return recommendations.value.popular.some(dish => dish.selected) ||
         recommendations.value.seasonal.some(dish => dish.selected) ||
         recommendations.value.profit.some(dish => dish.selected)
})

// 禁用过去的日期
const disablePastDate = (date) => {
  return isBefore(date, new Date())
}

// 生成推荐
const generateRecommendations = async () => {
  isGenerating.value = true
  
  // 模拟API调用延迟
  setTimeout(() => {
    // 这里应该是实际的API调用，获取AI推荐
    // 现在使用模拟数据
    
    // 重置选中状态
    recommendations.value.popular.forEach(dish => dish.selected = false)
    recommendations.value.seasonal.forEach(dish => dish.selected = false)
    recommendations.value.profit.forEach(dish => dish.selected = false)
    
    ElMessage.success('推荐已更新')
    isGenerating.value = false
  }, 2000)
}

// 应用推荐到菜单
const applyRecommendations = () => {
  const selectedDishes = [
    ...recommendations.value.popular.filter(dish => dish.selected),
    ...recommendations.value.seasonal.filter(dish => dish.selected),
    ...recommendations.value.profit.filter(dish => dish.selected)
  ]
  
  if (selectedDishes.length === 0) {
    ElMessage.warning('请至少选择一个推荐菜品')
    return
  }
  
  ElMessageBox.confirm(
    `您已选择 ${selectedDishes.length} 个菜品，确定将它们添加到 ${selectedDate.value} 的菜单中吗？`,
    '确认操作',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    // 这里应该是实际的API调用，将选中的菜品应用到菜单
    ElMessage.success(`已成功将 ${selectedDishes.length} 个菜品添加到菜单`)
  }).catch(() => {
    // 用户取消操作
  })
}

// 向AI提问 - 更改为导航到AI助手页面
const askQuestion = () => {
  router.push('/m/admin/ai-assistant')
}

// 初始化
onMounted(async () => {
  // 模拟加载数据
  setTimeout(() => {
    isLoading.value = false
  }, 1000)
})

// 监听日期变化
watch(selectedDate, () => {
  isLoading.value = true
  
  // 模拟API调用延迟
  setTimeout(() => {
    // 这里应该是实际的API调用，获取新日期的数据
    isLoading.value = false
  }, 1000)
})

// 返回上一页
const goBack = () => {
  router.back()
}
</script>

<style scoped>
.menu-assistant {
  padding: 16px;
  background-color: #f5f7fa;
  min-height: 100vh;
  margin-top: -15px;
}

.page-header {
  margin: 0 0 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0;
}

.header-left {
  display: flex;
  align-items: center;
  flex-wrap: nowrap;
  width: 60%;
}

.back-button {
  margin-right: 8px;
  font-size: 18px;
  color: #1d2129;
  padding: 0 8px;
}

.page-title {
  font-size: 18px;
  font-weight: 600;
  margin: 0;
  color: #1d2129;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* 分析容器 */
.analysis-container {
  margin-bottom: 20px;
}

.section-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin: 20px 0 12px;
}

.section-title span {
  font-size: 16px;
  font-weight: 600;
  color: #1d2129;
}

/* 数据卡片 */
.data-cards {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
  margin-bottom: 16px;
}

.data-card {
  background: #fff;
  border-radius: 16px;
  padding: 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.card-title {
  font-size: 13px;
  color: #86909c;
  margin-bottom: 8px;
}

.card-value {
  font-size: 22px;
  font-weight: 600;
  color: #1d2129;
  margin-bottom: 8px;
}

.card-trend {
  display: inline-flex;
  align-items: center;
  padding: 4px 8px;
  border-radius: 12px;
  font-size: 12px;
}

.card-trend.up {
  background-color: rgba(0, 180, 42, 0.1);
  color: #00b42a;
}

.card-trend.down {
  background-color: rgba(245, 63, 63, 0.1);
  color: #f53f3f;
}

.card-trend.neutral {
  background-color: rgba(134, 144, 156, 0.1);
  color: #86909c;
}

.card-trend :deep(.el-icon) {
  margin-right: 4px;
  font-size: 12px;
}

/* 推荐容器 */
.recommendation-container {
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  overflow: hidden;
  margin-bottom: 16px;
}

.recommendation-tabs {
  display: flex;
  border-bottom: 1px solid #e5e6eb;
}

.recommendation-tab {
  flex: 1;
  text-align: center;
  padding: 12px 0;
  font-size: 14px;
  color: #4e5969;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
}

.recommendation-tab.active {
  color: #165DFF;
  font-weight: 500;
}

.recommendation-tab.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 20px;
  height: 3px;
  background-color: #165DFF;
  border-radius: 3px 3px 0 0;
}

.recommendation-content {
  padding: 16px;
}

/* 菜品列表 */
.dish-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.dish-item {
  display: flex;
  align-items: center;
  padding: 12px;
  border-radius: 12px;
  background-color: #f7f8fa;
  transition: all 0.3s ease;
}

.dish-item:hover {
  background-color: #f0f1f5;
}

.dish-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background-color: rgba(22, 93, 255, 0.1);
  color: #165DFF;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 12px;
  flex-shrink: 0;
}

.dish-icon.seasonal {
  background-color: rgba(0, 180, 42, 0.1);
  color: #00b42a;
}

.dish-icon.profit {
  background-color: rgba(245, 63, 63, 0.1);
  color: #f53f3f;
}

.dish-icon :deep(.el-icon) {
  font-size: 20px;
}

.dish-info {
  flex: 1;
}

.dish-name {
  font-size: 15px;
  font-weight: 500;
  color: #1d2129;
  margin-bottom: 4px;
}

.dish-desc {
  font-size: 13px;
  color: #86909c;
}

.dish-actions {
  margin-left: 12px;
}

/* 洞察容器 */
.insights-container {
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  padding: 16px;
  margin-bottom: 20px;
}

.insight-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 0;
}

.insight-icon {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.insight-icon.positive {
  background-color: rgba(0, 180, 42, 0.1);
  color: #00b42a;
}

.insight-icon.negative {
  background-color: rgba(245, 63, 63, 0.1);
  color: #f53f3f;
}

.insight-icon.neutral {
  background-color: rgba(22, 93, 255, 0.1);
  color: #165DFF;
}

.insight-icon :deep(.el-icon) {
  font-size: 18px;
}

.insight-text {
  font-size: 14px;
  color: #4e5969;
  line-height: 1.5;
}

/* 操作按钮 */
.action-buttons {
  display: flex;
  gap: 12px;
  margin-top: 20px;
}

/* 加载状态 */
.loading-container {
  padding: 20px;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

/* 响应式设计 */
@media (max-width: 375px) {
  .menu-assistant {
    padding: 12px;
  }
  
  .data-cards {
    gap: 10px;
  }
  
  .card-value {
    font-size: 18px;
  }
  
  .action-buttons {
    flex-direction: column;
  }
}

@media (max-width: 320px) {
  .data-cards {
    grid-template-columns: 1fr;
  }
  
  .recommendation-tab {
    font-size: 13px;
    padding: 10px 0;
  }
}
</style> 