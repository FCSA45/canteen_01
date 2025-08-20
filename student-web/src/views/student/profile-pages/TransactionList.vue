<template>
  <div class="transaction-list">
    <!-- 顶部导航栏 -->
    <div class="page-header">
      <el-button class="back-btn" link @click="$router.back()">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
      <h2 class="page-title">消费记录</h2>
    </div>

    <!-- 顶部统计卡片 -->
    <div class="stats-overview-card">
      <div class="card-background"></div>
      <div class="stats-content">
        <div class="stat-item">
          <div class="label">本月消费</div>
          <div class="value">¥{{ monthlySpent }}</div>
          <div class="stat-trend expense">
            <el-icon><TrendCharts /></el-icon>
            <span>较上月{{ monthlySpent > 200 ? '增加' : '减少' }} 7.5%</span>
          </div>
        </div>
        <div class="stat-divider"></div>
        <div class="stat-item">
          <div class="label">剩余余额</div>
          <div class="value">¥{{ balance }}</div>
          <el-button class="recharge-btn" size="small" type="success" round @click="goToRecharge">
            <el-icon><Plus /></el-icon>充值
          </el-button>
        </div>
      </div>
    </div>

    <!-- 筛选栏 -->
    <div class="filter-section">
      <div class="section-title">筛选条件</div>
      <div class="filter-bar">
        <el-select v-model="timeRange" placeholder="时间范围" size="large">
          <el-option label="最近一周" value="week" />
          <el-option label="最近一月" value="month" />
          <el-option label="最近三月" value="quarter" />
        </el-select>
        <el-select v-model="transactionType" placeholder="交易类型" size="large">
          <el-option label="全部" value="all" />
          <el-option label="消费" value="consume" />
          <el-option label="充值" value="recharge" />
        </el-select>
      </div>
    </div>

    <!-- 交易列表 -->
    <div class="transaction-container">
      <div v-for="(group, date) in groupedTransactions" :key="date" class="date-group">
        <div class="date-header">
          <div class="date-badge">
            <span class="date">{{ formatDate(date) }}</span>
          </div>
          <span class="daily-total">支出 <span class="amount">¥{{ getDailyTotal(group) }}</span></span>
        </div>
        
        <div v-for="item in group" :key="item.id" class="transaction-item" :class="item.type">
          <div class="transaction-content">
            <div class="transaction-icon">
              <el-icon v-if="item.type === 'consume' || item.type === 'payment'"><ShoppingCart /></el-icon>
              <el-icon v-else><Money /></el-icon>
            </div>
            <div class="left">
              <div class="title">{{ item.title }}</div>
              <div class="details">
                <span class="time">{{ formatTime(item.createdAt) }}</span>
                <span class="status-badge" :class="getStatusClass(item.type)">
                  {{ getStatusText(item.type) }}
                </span>
              </div>
            </div>
            <div class="right">
              <div class="amount" :class="item.type">
                {{ item.type === 'consume' || item.type === 'payment' ? '-' : '+' }}¥{{ item.amount.toFixed(2) }}
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 空状态 -->
      <div v-if="Object.keys(groupedTransactions).length === 0" class="empty-state">
        <el-icon><Document /></el-icon>
        <span>暂无交易记录</span>
        <el-button type="primary" size="small" round @click="goToRecharge">去消费</el-button>
      </div>
    </div>

    <!-- 加载更多 -->
    <div v-if="hasMore" class="load-more">
      <el-button :loading="loading" @click="loadMoreData" type="primary" plain>
        <span v-if="!loading">加载更多</span>
        <span v-else>加载中...</span>
      </el-button>
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted, watch } from 'vue'
import { useUserStore } from '@/stores/user'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, TrendCharts, ShoppingCart, Money, Document, Plus } from '@element-plus/icons-vue'
import { 
  getBalance,
  getBalanceHistory
} from '@/api/user'

export default {
  name: 'TransactionList',
  components: {
    ArrowLeft,
    TrendCharts,
    ShoppingCart,
    Money,
    Document,
    Plus
  },
  setup() {
    const userStore = useUserStore()
    const router = useRouter()
    
    // 响应式数据
    const loading = ref(false)
    const timeRange = ref('all')
    const transactionType = ref('all')
    const transactions = ref([])
    const balance = ref(0)
    const monthlySpent = ref(0)
    const hasMore = ref(true)
    const currentPage = ref(1)
    const pageSize = ref(10)
    const total = ref(0)
    
    // 获取当前用户信息（基础API通过token自动识别用户）
    const currentUser = computed(() => userStore.userInfo)
    const isLoggedIn = computed(() => userStore.isLoggedIn)
    
    // 计算分组的交易记录
    const groupedTransactions = computed(() => {
      const groups = {}
      // 添加安全检查，确保transactions.value是一个数组
      const transactionsList = transactions.value || []
      if (Array.isArray(transactionsList) && transactionsList.length > 0) {
        transactionsList.forEach(transaction => {
          if (transaction && transaction.createdAt) {
            try {
              const date = new Date(transaction.createdAt).toLocaleDateString('zh-CN')
              if (!groups[date]) {
                groups[date] = []
              }
              groups[date].push(transaction)
            } catch (error) {
              console.warn('处理交易记录时间时出错:', error, transaction)
            }
          }
        })
      }
      return groups
    })
    
    // 获取用户余额信息
    const fetchUserBalance = async () => {
      try {
        // 检查登录状态
        if (!isLoggedIn.value) {
          ElMessage.error('请先登录')
          router.push('/login')
          return
        }
        
        const response = await getBalance() // 使用基础API，不需要userId参数
        if (response.code === 200) {
          balance.value = response.data.balance
        }
      } catch (error) {
        console.error('获取余额信息失败:', error)
        
        // 如果是认证错误，跳转到登录页
        if (error.response?.status === 401 || error.message?.includes('未登录')) {
          ElMessage.error('登录已过期，请重新登录')
          router.push('/login')
        }
      }
    }
    
    // 获取消费统计 
    const fetchConsumptionStats = async () => {
      try {
        // 检查登录状态
        if (!isLoggedIn.value) {
          return
        }
        
        // 暂时使用余额记录来计算月度消费，或者跳过这个统计
        // 如果需要详细的消费统计，可以从交易记录中计算
        const now = new Date()
        const startDate = new Date(now.getFullYear(), now.getMonth(), 1)
        const params = {
          startDate: startDate.toISOString().split('T')[0],
          endDate: now.toISOString().split('T')[0],
          type: 'consume'
        }
        
        const response = await getBalanceHistory(params)
        if (response.code === 200 && response.data.records) {
          // 计算本月消费总额
          const records = response.data.records || []
          const monthlyTotal = records
            .filter(record => ['consume', 'payment'].includes(record.type))
            .reduce((sum, record) => sum + Math.abs(record.amount), 0)
          monthlySpent.value = monthlyTotal
        }
      } catch (error) {
        console.error('获取消费统计失败:', error)
      }
    }
    
    // 获取交易记录
    const fetchTransactions = async (loadMore = false) => {
      try {
        loading.value = true
        
        if (!loadMore) {
          currentPage.value = 1
          transactions.value = []
        }
        
        // 构建查询参数
        const params = {
          page: currentPage.value,
          size: pageSize.value
        }
        
        // 添加类型筛选
        if (transactionType.value !== 'all') {
          params.type = transactionType.value
        }
        
        // 添加时间范围筛选
        if (timeRange.value !== 'all') {
          const now = new Date()
          let startDate
          
          switch (timeRange.value) {
            case 'today':
              startDate = new Date(now.getFullYear(), now.getMonth(), now.getDate())
              break
            case 'week':
              startDate = new Date(now.getTime() - 7 * 24 * 60 * 60 * 1000)
              break
            case 'month':
              startDate = new Date(now.getFullYear(), now.getMonth(), 1)
              break
            case 'quarter':
              const quarterStartMonth = Math.floor(now.getMonth() / 3) * 3
              startDate = new Date(now.getFullYear(), quarterStartMonth, 1)
              break
          }
          
          if (startDate) {
            params.startDate = startDate.toISOString().split('T')[0]
            params.endDate = now.toISOString().split('T')[0]
          }
        }
        
        const response = await getBalanceHistory(params) // 使用StudentUserController的基础API
        
        if (response.code === 200) {
          const data = response.data
          
          if (loadMore) {
            // 确保transactions.value是一个数组，防止展开undefined
            const existingTransactions = Array.isArray(transactions.value) ? transactions.value : []
            const newRecords = Array.isArray(data.records) ? data.records : []
            transactions.value = [...existingTransactions, ...newRecords]
          } else {
            transactions.value = Array.isArray(data.records) ? data.records : []
          }
          
          total.value = data.total
          hasMore.value = data.hasNext
          currentPage.value = data.current
        } else {
          ElMessage.error(response.message || '获取交易记录失败')
        }
      } catch (error) {
        console.error('获取交易记录失败:', error)
        ElMessage.error('获取交易记录失败')
        // 确保在出错时也设置一个空数组
        transactions.value = []
      } finally {
        loading.value = false
      }
    }
    
    // 监听筛选条件变化
    watch([timeRange, transactionType], () => {
      fetchTransactions()
    })
    
    // 格式化日期
    const formatDate = (dateStr) => {
      const date = new Date(dateStr)
      const today = new Date()
      const yesterday = new Date(today.getTime() - 24 * 60 * 60 * 1000)
      
      if (date.toDateString() === today.toDateString()) {
        return '今天'
      } else if (date.toDateString() === yesterday.toDateString()) {
        return '昨天'
      } else {
        return date.toLocaleDateString('zh-CN', { 
          month: 'long', 
          day: 'numeric',
          weekday: 'short'
        })
      }
    }
    
    // 格式化时间
    const formatTime = (dateStr) => {
      return new Date(dateStr).toLocaleTimeString('zh-CN', {
        hour: '2-digit',
        minute: '2-digit'
      })
    }
    
    // 获取状态文本
    const getStatusText = (type) => {
      const statusMap = {
        'recharge': '充值',
        'consume': '消费',
        'payment': '支付',
        'refund': '退款',
        'reward': '奖励'
      }
      return statusMap[type] || type
    }
    
    // 获取状态样式类
    const getStatusClass = (type) => {
      const statusClassMap = {
        'recharge': 'status-success',
        'reward': 'status-success',
        'consume': 'status-expense',
        'payment': 'status-expense',
        'refund': 'status-pending'
      }
      return statusClassMap[type] || ''
    }
    
    // 计算每日总支出
    const getDailyTotal = (transactions) => {
      return transactions
        .filter(t => ['consume', 'payment'].includes(t.type))
        .reduce((sum, t) => sum + Math.abs(t.amount), 0)
        .toFixed(2)
    }
    
    // 加载更多数据
    const loadMoreData = async () => {
      if (!hasMore.value || loading.value) return
      
      currentPage.value += 1
      await fetchTransactions(true)
    }
    
    // 跳转到充值页面
    const goToRecharge = () => {
      router.push('/student/wallet')
    }
    
    // 返回上一页
    const goBack = () => {
      router.back()
    }
    
    // 组件挂载时获取数据
    onMounted(() => {
      fetchUserBalance()
      fetchConsumptionStats()
      fetchTransactions()
    })
    
    return {
      timeRange,
      transactionType,
      groupedTransactions,
      loading,
      hasMore,
      balance,
      monthlySpent,
      formatDate,
      formatTime,
      getStatusText,
      getStatusClass,
      getDailyTotal,
      loadMoreData,
      goToRecharge,
      goBack
    }
  }
}
</script>

<style scoped>
.transaction-list {
  min-height: 100vh;
  background: #f5f7fa;
  padding: 8px;
}

.page-header {
  display: flex;
  align-items: center;
  padding: 8px 0;
  background: white;
  border-radius: 8px;
  margin-bottom: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.back-btn {
  padding: 6px 12px;
  font-size: 14px;
  color: #606266;
}

.page-title {
  flex: 1;
  text-align: center;
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.stats-overview-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 12px;
  position: relative;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(102, 126, 234, 0.3);
}

.card-background {
  position: absolute;
  top: -50%;
  right: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle, rgba(255,255,255,0.1) 0%, transparent 70%);
  animation: float 6s ease-in-out infinite;
}

@keyframes float {
  0%, 100% { transform: translateY(0px) rotate(0deg); }
  50% { transform: translateY(-10px) rotate(180deg); }
}

.stats-content {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: white;
}

.stat-item {
  flex: 1;
}

.stat-item .label {
  font-size: 12px;
  opacity: 0.9;
  margin-bottom: 4px;
}

.stat-item .value {
  font-size: 22px;
  font-weight: bold;
  margin-bottom: 6px;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}

.stat-trend {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 10px;
  opacity: 0.8;
}

.stat-trend.expense {
  color: #ffeaa7;
}

.stat-divider {
  width: 1px;
  height: 40px;
  background: rgba(255, 255, 255, 0.3);
  margin: 0 16px;
}

.recharge-btn {
  height: 28px;
  padding: 0 12px;
  font-size: 11px;
  border-color: rgba(255, 255, 255, 0.3);
  color: white;
}

.filter-section {
  background: white;
  border-radius: 10px;
  padding: 12px;
  margin-bottom: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.section-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
}

.filter-bar {
  display: flex;
  gap: 8px;
}

.filter-bar .el-select {
  flex: 1;
}

:deep(.el-select .el-input__inner) {
  height: 32px;
  font-size: 13px;
}

.transaction-container {
  background: white;
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.date-group:not(:last-child) {
  border-bottom: 1px solid #f5f5f5;
}

.date-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 12px;
  background: #fafafa;
  border-bottom: 1px solid #f0f0f0;
}

.date-badge {
  display: flex;
  align-items: center;
}

.date-badge .date {
  font-size: 13px;
  font-weight: 500;
  color: #303133;
}

.daily-total {
  font-size: 11px;
  color: #909399;
}

.daily-total .amount {
  font-weight: 600;
  color: #f56c6c;
}

.transaction-item {
  padding: 12px;
  transition: background-color 0.3s;
}

.transaction-item:hover {
  background: #f9f9f9;
}

.transaction-item:not(:last-child) {
  border-bottom: 1px solid #f5f5f5;
}

.transaction-content {
  display: flex;
  align-items: center;
  gap: 12px;
}

.transaction-icon {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.transaction-item.expense .transaction-icon {
  background: linear-gradient(135deg, #f56c6c, #e74c3c);
  color: white;
}

.transaction-item.recharge .transaction-icon {
  background: linear-gradient(135deg, #67c23a, #4caf50);
  color: white;
}

.transaction-icon .el-icon {
  font-size: 16px;
}

.left {
  flex: 1;
  min-width: 0;
}

.left .title {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.details {
  display: flex;
  align-items: center;
  gap: 8px;
}

.details .time {
  font-size: 11px;
  color: #909399;
}

.status-badge {
  padding: 2px 6px;
  border-radius: 10px;
  font-size: 10px;
  font-weight: 500;
}

.status-badge.completed {
  background: #f0f9ff;
  color: #67c23a;
}

.status-badge.pending {
  background: #fdf6ec;
  color: #e6a23c;
}

.status-badge.failed {
  background: #fef0f0;
  color: #f56c6c;
}

.right {
  flex-shrink: 0;
}

.right .amount {
  font-size: 16px;
  font-weight: 600;
}

.right .amount.expense {
  color: #f56c6c;
}

.right .amount.recharge {
  color: #67c23a;
}

.empty-state {
  text-align: center;
  padding: 40px 20px;
  color: #909399;
}

.empty-state .el-icon {
  font-size: 48px;
  margin-bottom: 16px;
  opacity: 0.5;
}

.empty-state span {
  display: block;
  font-size: 14px;
  margin-bottom: 16px;
}

.load-more {
  text-align: center;
  padding: 16px;
  background: white;
  border-radius: 10px;
  margin-top: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.load-more .el-button {
  height: 36px;
  padding: 0 24px;
  font-size: 13px;
}

/* 移动端优化 */
@media (max-width: 768px) {
  .transaction-list {
    padding: 6px;
  }

  .page-header {
    padding: 6px 8px;
    margin-bottom: 6px;
  }

  .page-title {
    font-size: 15px;
  }

  .stats-overview-card {
    padding: 14px;
    margin-bottom: 10px;
  }

  .stat-item .value {
    font-size: 20px;
  }

  .stat-divider {
    height: 35px;
    margin: 0 12px;
  }

  .filter-section {
    padding: 10px;
    margin-bottom: 10px;
  }

  .section-title {
    font-size: 13px;
    margin-bottom: 6px;
  }

  .filter-bar {
    gap: 6px;
  }

  :deep(.el-select .el-input__inner) {
    height: 28px;
    font-size: 12px;
  }

  .transaction-item {
    padding: 10px;
  }

  .transaction-content {
    gap: 10px;
  }

  .transaction-icon {
    width: 32px;
    height: 32px;
  }

  .transaction-icon .el-icon {
    font-size: 14px;
  }

  .left .title {
    font-size: 13px;
  }

  .details .time {
    font-size: 10px;
  }

  .status-badge {
    font-size: 9px;
    padding: 1px 4px;
  }

  .right .amount {
    font-size: 14px;
  }

  .date-header {
    padding: 8px 10px;
  }

  .date-badge .date {
    font-size: 12px;
  }

  .daily-total {
    font-size: 10px;
  }
}

@media (max-width: 480px) {
  .transaction-list {
    padding: 4px;
  }

  .page-header {
    padding: 4px 6px;
  }

  .page-title {
    font-size: 14px;
  }

  .stats-overview-card {
    padding: 12px;
    margin-bottom: 8px;
  }

  .stats-content {
    flex-direction: column;
    gap: 8px;
  }

  .stat-divider {
    display: none;
  }

  .stat-item {
    text-align: center;
  }

  .stat-item .value {
    font-size: 18px;
  }

  .filter-section {
    padding: 8px;
    margin-bottom: 8px;
  }

  .filter-bar {
    flex-direction: column;
    gap: 6px;
  }

  .transaction-item {
    padding: 8px;
  }

  .transaction-content {
    gap: 8px;
  }

  .transaction-icon {
    width: 28px;
    height: 28px;
  }

  .transaction-icon .el-icon {
    font-size: 12px;
  }

  .left .title {
    font-size: 12px;
  }

  .right .amount {
    font-size: 13px;
  }

  .date-header {
    padding: 6px 8px;
  }

  .empty-state {
    padding: 30px 15px;
  }

  .empty-state .el-icon {
    font-size: 40px;
    margin-bottom: 12px;
  }

  .empty-state span {
    font-size: 13px;
    margin-bottom: 12px;
  }

  .load-more {
    padding: 12px;
    margin-top: 8px;
  }

  .load-more .el-button {
    height: 32px;
    font-size: 12px;
  }
}
</style> 