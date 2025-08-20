<template>
  <div class="order-history">
    <!-- 顶部导航 -->
    <div class="page-header">
      <el-button link @click="router.back()" class="back-btn">
        <el-icon><ArrowLeft /></el-icon>
      </el-button>
      <span class="header-title">历史订单</span>
      <el-button link @click="showFilterDrawer = true" class="filter-btn">
        <el-icon><Filter /></el-icon>
      </el-button>
    </div>

    <!-- 统计信息 -->
    <div class="stats-section">
      <div class="stats-cards">
        <div class="stat-card">
          <div class="stat-value">{{ stats.totalOrders }}</div>
          <div class="stat-label">总订单数</div>
        </div>
        <div class="stat-card highlight">
          <div class="stat-value">¥{{ stats.totalRevenue }}</div>
          <div class="stat-label">总收入</div>
        </div>
        <div class="stat-card">
          <div class="stat-value">{{ stats.completionRate }}%</div>
          <div class="stat-label">完成率</div>
        </div>
      </div>
    </div>

    <!-- 当前筛选条件展示 -->
    <div class="active-filters" v-if="hasActiveFilters">
      <div class="filter-summary">
        <span>筛选条件:</span>
        <div class="filter-tags">
          <el-tag size="small" closable @close="clearDateRange" v-if="dateRange && dateRange.length === 2">
            {{ formatDateRange(dateRange) }}
          </el-tag>
          <el-tag size="small" closable @close="clearStatusFilter" v-if="filterStatus">
            {{ getStatusLabel(filterStatus) }}
          </el-tag>
        </div>
      </div>
      <el-button link type="primary" size="small" @click="clearAllFilters">
        清除全部
      </el-button>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-container">
      <el-skeleton :rows="3" animated />
      <el-skeleton style="margin-top: 16px;" :rows="2" animated />
    </div>

    <!-- 空状态 -->
    <div v-else-if="Object.keys(groupedOrders).length === 0" class="empty-state">
      <el-empty 
        description="暂无订单数据" 
        :image-size="120">
        <template #description>
          <p>没有找到符合条件的订单</p>
          <p v-if="hasActiveFilters" class="empty-tip">尝试清除筛选条件查看所有订单</p>
        </template>
        <el-button type="primary" @click="clearAllFilters" v-if="hasActiveFilters">清除筛选条件</el-button>
      </el-empty>
    </div>

    <!-- 订单列表 -->
    <div v-else class="history-list">
      <div class="date-section" v-for="(group, date) in groupedOrders" :key="date">
        <div class="date-header">
          <div class="date-badge">
            <span class="date-text">{{ formatDate(date) }}</span>
          </div>
          <span class="order-count">{{ group.orders.length }}笔订单</span>
        </div>

        <div 
          v-for="order in group.orders" 
          :key="order.id" 
          class="order-card"
          @click="showOrderDetail(order)">
          <div class="order-main">
            <div class="order-status">
              <el-tag :type="getStatusType(order.status)" effect="dark" size="small" round>
                {{ order.status }}
              </el-tag>
            </div>
            <div class="order-info">
              <div class="order-meta">
                <span class="order-no">订单号：{{ order.orderNo }}</span>
                <span class="order-time">{{ formatTime(order.createTime) }}</span>
              </div>
              <div class="order-items-preview">
                <div class="items-summary">
                  {{ formatOrderItems(order.items) }}
                </div>
              </div>
            </div>
            <div class="order-amount">
              <span class="amount-value">¥{{ order.total.toFixed(2) }}</span>
              <el-icon class="details-icon"><ArrowRight /></el-icon>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 筛选抽屉 -->
    <el-drawer
      v-model="showFilterDrawer"
      title="筛选订单"
      direction="rtl"
      size="80%"
      :with-header="true">
      <div class="filter-drawer-content">
        <div class="filter-section">
          <div class="filter-title">订单日期</div>
          <div class="date-filter">
            <el-date-picker
              v-model="tempDateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              :shortcuts="dateShortcuts"
              style="width: 100%"
            />
          </div>
        </div>
        
        <div class="filter-section">
          <div class="filter-title">订单状态</div>
          <div class="status-filter">
            <el-radio-group v-model="tempFilterStatus">
              <el-radio value="">全部状态</el-radio>
              <el-radio value="已完成">已完成</el-radio>
              <el-radio value="已取消">已取消</el-radio>
            </el-radio-group>
          </div>
        </div>

        <div class="filter-actions">
          <el-button @click="showFilterDrawer = false">取消</el-button>
          <el-button type="primary" @click="applyFilters">应用筛选</el-button>
        </div>
      </div>
    </el-drawer>

    <!-- 订单详情弹窗 -->
    <el-dialog
      v-model="detailVisible"
      title="订单详情"
      width="90%"
      custom-class="order-detail-dialog"
      :close-on-click-modal="true">
      <div class="detail-content" v-if="selectedOrder">
        <!-- 状态徽章 -->
        <div class="detail-status">
          <el-tag :type="getStatusType(selectedOrder.status)" effect="dark">
            {{ selectedOrder.status }}
          </el-tag>
        </div>

        <!-- 基本信息卡片 -->
        <div class="detail-card">
          <div class="card-title">订单信息</div>
          <div class="detail-item">
            <span class="label">订单号</span>
            <span class="value">{{ selectedOrder.orderNo }}</span>
          </div>
          <div class="detail-item">
            <span class="label">下单时间</span>
            <span class="value">{{ formatDateTime(selectedOrder.createTime) }}</span>
          </div>
        </div>

        <!-- 菜品信息卡片 -->
        <div class="detail-card">
          <div class="card-title">菜品信息</div>
          <div class="dish-list">
            <div v-for="item in selectedOrder.items" :key="item.id" class="dish-item">
              <div class="dish-info">
                <span class="dish-name">{{ item.name }}</span>
                <span class="dish-quantity">x{{ item.quantity }}</span>
              </div>
              <span class="dish-price">¥{{ item.price.toFixed(2) }}</span>
            </div>
          </div>
          <div class="order-total">
            <span>总计</span>
            <span class="total-price">¥{{ selectedOrder.total.toFixed(2) }}</span>
          </div>
        </div>

        <!-- 备注卡片 -->
        <div class="detail-card" v-if="selectedOrder.remark">
          <div class="card-title">备注</div>
          <div class="remark-content">{{ selectedOrder.remark }}</div>
        </div>
      </div>
      
      <template #footer>
        <div class="detail-footer">
          <el-button plain @click="detailVisible = false">关闭</el-button>
          <el-button type="primary" @click="handlePrintOrder(selectedOrder)" v-if="selectedOrder">
            <el-icon><Printer /></el-icon>打印小票
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowLeft, Filter, Printer, ArrowRight } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import PrintService from '@/services/PrintService'

const router = useRouter()
const dateRange = ref([])
const filterStatus = ref('')
const detailVisible = ref(false)
const selectedOrder = ref(null)
const showFilterDrawer = ref(false)
const tempDateRange = ref([])
const tempFilterStatus = ref('')
const loading = ref(false)

// 日期快捷选项
const dateShortcuts = [
  {
    text: '最近一周',
    value: () => {
      const end = new Date()
      const start = new Date()
      start.setTime(start.getTime() - 3600 * 1000 * 24 * 7)
      return [start, end]
    },
  },
  {
    text: '最近一月',
    value: () => {
      const end = new Date()
      const start = new Date()
      start.setTime(start.getTime() - 3600 * 1000 * 24 * 30)
      return [start, end]
    },
  },
  {
    text: '本月',
    value: () => {
      const now = new Date()
      const start = new Date(now.getFullYear(), now.getMonth(), 1)
      const end = new Date()
      return [start, end]
    }
  }
]

// 统计数据
const stats = ref({
  totalOrders: 0,
  totalRevenue: 0,
  completionRate: 0
})

// 模拟历史订单数据
const orders = ref([
  {
    id: 1,
    orderNo: 'DD20240320001',
    status: '已完成',
    createTime: '2024-03-20 14:30:00',
    total: 35.5,
    items: [
      { id: 1, name: '红烧肉', quantity: 1, price: 15 },
      { id: 2, name: '米饭', quantity: 1, price: 2 },
      { id: 3, name: '鱼香肉丝', quantity: 1, price: 18.5 }
    ],
    remark: '不要辣'
  },
  {
    id: 2,
    orderNo: 'DD20240320002',
    status: '已完成',
    createTime: '2024-03-20 11:45:00',
    total: 26.5,
    items: [
      { id: 1, name: '宫保鸡丁', quantity: 1, price: 16.5 },
      { id: 2, name: '米饭', quantity: 2, price: 2 },
      { id: 3, name: '紫菜蛋花汤', quantity: 1, price: 6 }
    ],
    remark: ''
  },
  {
    id: 3,
    orderNo: 'DD20240319001',
    status: '已取消',
    createTime: '2024-03-19 12:15:00',
    total: 22,
    items: [
      { id: 1, name: '鱼香茄子', quantity: 1, price: 12 },
      { id: 2, name: '米饭', quantity: 1, price: 2 },
      { id: 3, name: '可乐', quantity: 1, price: 5 }
    ],
    remark: '茄子不要太软'
  },
  {
    id: 4,
    orderNo: 'DD20240318001',
    status: '已完成',
    createTime: '2024-03-18 13:05:00',
    total: 45,
    items: [
      { id: 1, name: '麻婆豆腐', quantity: 1, price: 14 },
      { id: 2, name: '红烧排骨', quantity: 1, price: 22 },
      { id: 3, name: '米饭', quantity: 2, price: 2 },
      { id: 4, name: '雪碧', quantity: 1, price: 5 }
    ],
    remark: ''
  }
])

// 是否有激活的筛选条件
const hasActiveFilters = computed(() => {
  return (dateRange.value && dateRange.value.length === 2) || filterStatus.value
})

// 按日期分组的订单
const groupedOrders = computed(() => {
  const filtered = orders.value.filter(order => {
    // 状态筛选
    if (filterStatus.value && order.status !== filterStatus.value) return false
    
    // 日期范围筛选
    if (dateRange.value && dateRange.value.length === 2) {
      const orderDate = dayjs(order.createTime)
      const startDate = dayjs(dateRange.value[0]).startOf('day')
      const endDate = dayjs(dateRange.value[1]).endOf('day')
      
      return orderDate.isAfter(startDate) && orderDate.isBefore(endDate)
    }
    return true
  })

  const groups = {}
  filtered.forEach(order => {
    const date = dayjs(order.createTime).format('YYYY-MM-DD')
    if (!groups[date]) {
      groups[date] = { orders: [] }
    }
    groups[date].orders.push(order)
  })
  
  // 对每个组内的订单按时间倒序排序
  for (const date in groups) {
    groups[date].orders.sort((a, b) => {
      return dayjs(b.createTime).valueOf() - dayjs(a.createTime).valueOf()
    })
  }
  
  // 按日期倒序排序组
  return Object.keys(groups)
    .sort((a, b) => dayjs(b).valueOf() - dayjs(a).valueOf())
    .reduce((acc, date) => {
      acc[date] = groups[date]
      return acc
    }, {})
})

// 格式化日期显示
const formatDate = (date) => {
  const today = dayjs().startOf('day')
  const orderDate = dayjs(date)
  
  if (orderDate.isSame(today, 'day')) {
    return '今天'
  } else if (orderDate.isSame(today.subtract(1, 'day'), 'day')) {
    return '昨天'
  } else if (orderDate.isSame(today.subtract(2, 'day'), 'day')) {
    return '前天'
  }
  return orderDate.format('YYYY年MM月DD日')
}

// 格式化日期范围显示
const formatDateRange = (range) => {
  if (!range || range.length !== 2) return ''
  
  const start = dayjs(range[0]).format('MM/DD')
  const end = dayjs(range[1]).format('MM/DD')
  return `${start} - ${end}`
}

const formatTime = (time) => {
  return dayjs(time).format('HH:mm')
}

const formatDateTime = (time) => {
  return dayjs(time).format('YYYY-MM-DD HH:mm:ss')
}

// 获取订单状态样式类型
const getStatusType = (status) => {
  const types = {
    '已完成': 'success',
    '已取消': 'info',
    '已退款': 'warning',
    '已拒绝': 'danger'
  }
  return types[status] || 'primary'
}

// 获取状态标签文本
const getStatusLabel = (status) => {
  if (status === '已完成') return '已完成'
  if (status === '已取消') return '已取消'
  return status
}

// 格式化订单项预览
const formatOrderItems = (items) => {
  if (!items || !items.length) return '暂无菜品信息'
  
  const itemNames = items.map(item => {
    return `${item.name} x${item.quantity}`
  })
  
  return itemNames.join('，')
}

// 初始化加载数据
onMounted(() => {
  loading.value = true
  
  // 模拟加载延迟
  setTimeout(() => {
    updateStats()
    loading.value = false
  }, 800)
})

// 处理日期变化
const handleDateChange = () => {
  updateStats()
  // TODO: 重新获取订单数据
}

// 处理筛选
const handleFilter = () => {
  updateStats()
  // TODO: 重新获取订单数据
}

// 显示订单详情
const showOrderDetail = (order) => {
  selectedOrder.value = order
  detailVisible.value = true
}

// 更新统计数据
const updateStats = () => {
  const filteredOrders = Object.values(groupedOrders.value)
    .flatMap(group => group.orders)
  
  stats.value = {
    totalOrders: filteredOrders.length,
    totalRevenue: filteredOrders.reduce((sum, order) => sum + order.total, 0).toFixed(2),
    completionRate: Math.round(filteredOrders.filter(o => o.status === '已完成').length / 
                   (filteredOrders.length || 1) * 100) || 0
  }
}

// 应用筛选条件
const applyFilters = () => {
  dateRange.value = tempDateRange.value
  filterStatus.value = tempFilterStatus.value
  showFilterDrawer.value = false
  updateStats()
}

// 清除日期范围筛选
const clearDateRange = () => {
  dateRange.value = []
  tempDateRange.value = []
  updateStats()
}

// 清除状态筛选
const clearStatusFilter = () => {
  filterStatus.value = ''
  tempFilterStatus.value = ''
  updateStats()
}

// 清除所有筛选条件
const clearAllFilters = () => {
  dateRange.value = []
  filterStatus.value = ''
  tempDateRange.value = []
  tempFilterStatus.value = ''
  updateStats()
}

// 打印订单
const handlePrintOrder = async (order) => {
  if (!order) return
  
  try {
    // 获取窗口信息（实际项目中应从全局状态或API获取）
    const windowInfo = {
      canteen: { name: '第一食堂' },
      floor: 2,
      name: '炒菜窗口'
    };
    
    // 使用统一的打印服务打印历史订单
    await PrintService.printOrder(order, {
      templateId: 'order-receipt', // 使用订单小票模板
      header: `${windowInfo.canteen.name}-${windowInfo.floor}层-${windowInfo.name}`,
      footer: '谢谢惠顾，欢迎再次光临!',
      printContent: ['orderInfo', 'customerInfo', 'items', 'remarks'],
      windowInfo: windowInfo // 传递窗口信息以便模板使用
    });
    
    detailVisible.value = false;
  } catch (error) {
    console.error('打印历史订单失败:', error);
    ElMessage.error('打印订单失败');
  }
}
</script>

<style scoped>
.order-history {
  min-height: 100vh;
  background: #f5f7fa;
  padding-bottom: env(safe-area-inset-bottom, 20px);
}

.page-header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  height: 48px;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 8px;
  box-shadow: 0 1px 6px rgba(0,0,0,0.1);
  z-index: 100;
}

.header-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  flex: 1;
  text-align: center;
  position: absolute;
  left: 50%;
  transform: translateX(-50%);
}

.back-btn, .filter-btn {
  height: 48px;
  width: 48px;
  font-size: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.stats-section {
  padding: 16px;
  padding-top: 64px;
  background: linear-gradient(to bottom, #fff, #f5f7fa);
}

.stats-cards {
  display: flex;
  gap: 12px;
  width: 100%;
}

.stat-card {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #fff;
  border-radius: 16px;
  padding: 16px 8px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.04);
  transition: all 0.3s ease;
}

.stat-card:active {
  transform: scale(0.98);
}

.stat-card.highlight {
  background: linear-gradient(135deg, #ff9a44, #fc6076);
}

.stat-card.highlight .stat-value,
.stat-card.highlight .stat-label {
  color: white;
}

.stat-value {
  font-size: 20px;
  font-weight: 700;
  color: #303133;
  margin-bottom: 6px;
}

.stat-label {
  font-size: 12px;
  color: #909399;
}

.active-filters {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: #fff;
  margin-bottom: 12px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.05);
}

.filter-summary {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #909399;
  font-size: 13px;
  overflow: hidden;
}

.filter-tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.history-list {
  padding: 0 16px 16px;
}

.date-section {
  margin-bottom: 24px;
}

.date-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.date-badge {
  padding: 4px 12px;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 1px 5px rgba(0,0,0,0.05);
}

.date-text {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.order-count {
  font-size: 13px;
  color: #909399;
}

.order-card {
  background: #fff;
  border-radius: 16px;
  margin-bottom: 12px;
  padding: 16px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.04);
  transition: transform 0.2s ease, box-shadow 0.2s ease;
  cursor: pointer;
}

.order-card:active {
  transform: scale(0.98);
  box-shadow: 0 1px 6px rgba(0,0,0,0.05);
}

.order-main {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.order-status {
  display: flex;
  justify-content: flex-end;
}

.order-info {
  flex: 1;
}

.order-meta {
  display: flex;
  justify-content: space-between;
  margin-bottom: 6px;
}

.order-no {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.order-time {
  font-size: 12px;
  color: #909399;
}

.order-items-preview {
  margin-top: 8px;
}

.items-summary {
  font-size: 13px;
  color: #606266;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
  line-height: 1.5;
}

.order-amount {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-top: 1px dashed #ebeef5;
  padding-top: 12px;
  margin-top: 8px;
}

.amount-value {
  font-size: 16px;
  font-weight: 600;
  color: #f56c6c;
}

.details-icon {
  color: #c0c4cc;
}

.loading-container {
  padding: 70px 16px 16px;
}

.empty-state {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 80px 20px;
}

.empty-tip {
  font-size: 13px;
  color: #909399;
  margin-top: 8px;
}

.filter-drawer-content {
  padding: 16px;
  display: flex;
  flex-direction: column;
  height: 100%;
}

.filter-section {
  margin-bottom: 24px;
}

.filter-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
}

.date-filter {
  margin-bottom: 16px;
}

.status-filter {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.filter-actions {
  margin-top: auto;
  display: flex;
  gap: 12px;
  padding: 16px 0;
}

.filter-actions .el-button {
  flex: 1;
}

/* 详情弹窗样式 */
:deep(.order-detail-dialog) {
  border-radius: 16px;
  overflow: hidden;
}

:deep(.order-detail-dialog .el-dialog__header) {
  margin-right: 0;
  padding: 16px 20px;
  border-bottom: 1px solid #f0f0f0;
}

:deep(.order-detail-dialog .el-dialog__body) {
  padding: 20px;
}

:deep(.order-detail-dialog .el-dialog__footer) {
  border-top: 1px solid #f0f0f0;
  padding: 16px;
}

.detail-status {
  display: flex;
  justify-content: center;
  margin-bottom: 16px;
}

.detail-card {
  background: #f9f9f9;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 16px;
}

.card-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
  padding-bottom: 8px;
  border-bottom: 1px solid #ebeef5;
}

.detail-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
}

.detail-item .label {
  color: #909399;
}

.dish-list {
  margin-bottom: 16px;
}

.dish-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
}

.dish-info {
  display: flex;
  gap: 8px;
  align-items: center;
}

.dish-name {
  font-weight: 500;
}

.dish-quantity {
  color: #909399;
  font-size: 13px;
}

.dish-price {
  color: #f56c6c;
}

.order-total {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 12px;
  border-top: 1px solid #ebeef5;
  font-weight: 600;
}

.total-price {
  font-size: 16px;
  color: #f56c6c;
}

.remark-content {
  padding: 10px;
  background: #fff;
  border-radius: 8px;
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
}

.detail-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}
</style> 