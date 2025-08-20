<template>
  <div class="withdraw-history-page">
    <!-- 顶部导航 -->
    <div class="page-header">
      <el-button link @click="router.back()">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
      <span class="header-title">提现记录</span>
      <el-button link @click="showFilterDialog">
        <el-icon><Filter /></el-icon>
      </el-button>
    </div>

    <!-- 筛选条件展示 -->
    <div v-if="hasActiveFilter" class="filter-tags">
      <el-tag 
        v-if="filterStatus !== ''" 
        closable 
        @close="filterStatus = ''"
      >
        {{ getStatusText(filterStatus) }}
      </el-tag>
      <el-tag 
        v-if="filterDateRange.length" 
        closable 
        @close="filterDateRange = []"
      >
        {{ formatDateRange() }}
      </el-tag>
      <el-button 
        type="primary" 
        link 
        size="small" 
        @click="clearAllFilters"
        class="clear-all"
      >
        清除全部
      </el-button>
    </div>

    <!-- 记录列表 -->
    <div class="history-list">
      <el-empty v-if="filteredRecords.length === 0" description="暂无提现记录" />
      
      <div v-else class="record-items">
        <!-- 日期分组标题 -->
        <template v-for="(group, date) in groupedRecords" :key="date">
          <div class="date-divider">{{ date }}</div>
          
          <div 
            v-for="record in group" 
            :key="record.id" 
            class="record-item"
            @click="showRecordDetail(record)">
            <div class="record-main">
              <div class="record-info">
                <div class="record-amount">¥ {{ record.amount.toFixed(2) }}</div>
                <div class="record-status" :class="record.status">
                  {{ getStatusText(record.status) }}
                </div>
              </div>
              <div class="record-detail">
                <div class="record-account">{{ record.bankInfo }}</div>
                <div class="record-time">{{ formatTime(record.createTime) }}</div>
              </div>
            </div>
            <el-icon><ArrowRight /></el-icon>
          </div>
        </template>
      </div>
    </div>

    <!-- 记录详情弹窗 -->
    <el-dialog
      v-model="detailVisible"
      title="提现详情"
      width="90%"
      class="detail-dialog">
      <div class="detail-content" v-if="selectedRecord">
        <div class="detail-item">
          <span class="label">提现金额</span>
          <span class="value amount">¥ {{ selectedRecord.amount.toFixed(2) }}</span>
        </div>
        <div class="detail-item">
          <span class="label">提现状态</span>
          <span class="value status" :class="selectedRecord.status">
            {{ getStatusText(selectedRecord.status) }}
          </span>
        </div>
        <div class="detail-item">
          <span class="label">提现账户</span>
          <span class="value">{{ selectedRecord.bankInfo }}</span>
        </div>
        <div class="detail-item">
          <span class="label">创建时间</span>
          <span class="value">{{ formatDateTime(selectedRecord.createTime) }}</span>
        </div>
        <div class="detail-item">
          <span class="label">预计到账</span>
          <span class="value">1-3个工作日</span>
        </div>
        <div class="detail-item" v-if="selectedRecord.status === 'failed'">
          <span class="label">失败原因</span>
          <span class="value error">{{ selectedRecord.failReason || '未知原因' }}</span>
        </div>
      </div>
    </el-dialog>

    <!-- 筛选弹窗 -->
    <el-dialog
      v-model="filterDialogVisible"
      title="筛选条件"
      width="90%"
      class="filter-dialog">
      <div class="filter-content">
        <div class="filter-section">
          <div class="section-title">提现状态</div>
          <div class="status-options">
            <el-radio-group v-model="filterStatus">
              <el-radio value="">全部</el-radio>
              <el-radio value="success">提现成功</el-radio>
              <el-radio value="pending">处理中</el-radio>
              <el-radio value="failed">提现失败</el-radio>
            </el-radio-group>
          </div>
        </div>
        
        <div class="filter-section">
          <div class="section-title">提现日期</div>
          <el-date-picker
            v-model="filterDateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </div>
      </div>
      
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="filterDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="applyFilters">确认</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowLeft, ArrowRight, Filter } from '@element-plus/icons-vue'
import dayjs from 'dayjs'

const router = useRouter()

// 模拟数据
const records = ref([
  {
    id: 1,
    amount: 1000,
    status: 'success',
    bankInfo: '工商银行 (8888)',
    createTime: '2024-03-20 14:30:00'
  },
  {
    id: 2,
    amount: 2000,
    status: 'pending',
    bankInfo: '支付宝 (8888)',
    createTime: '2024-03-20 16:20:00'
  },
  {
    id: 3,
    amount: 500,
    status: 'failed',
    bankInfo: '微信 (8888)',
    createTime: '2024-03-19 09:15:00',
    failReason: '银行卡信息有误'
  },
  {
    id: 4,
    amount: 3000,
    status: 'success',
    bankInfo: '工商银行 (8888)',
    createTime: '2024-03-18 11:30:00'
  }
])

// 筛选相关
const filterDialogVisible = ref(false)
const filterStatus = ref('')
const filterDateRange = ref([])

// 筛选后的记录
const filteredRecords = computed(() => {
  let result = [...records.value]
  
  // 按状态筛选
  if (filterStatus.value) {
    result = result.filter(record => record.status === filterStatus.value)
  }
  
  // 按日期范围筛选
  if (filterDateRange.value && filterDateRange.value.length === 2) {
    const startDate = dayjs(filterDateRange.value[0]).startOf('day')
    const endDate = dayjs(filterDateRange.value[1]).endOf('day')
    
    result = result.filter(record => {
      const recordDate = dayjs(record.createTime)
      return recordDate.isAfter(startDate) && recordDate.isBefore(endDate)
    })
  }
  
  return result
})

// 是否有激活的筛选条件
const hasActiveFilter = computed(() => {
  return filterStatus.value !== '' || (filterDateRange.value && filterDateRange.value.length > 0)
})

// 按日期分组的记录
const groupedRecords = computed(() => {
  const groups = {}
  filteredRecords.value.forEach(record => {
    const date = dayjs(record.createTime).format('YYYY-MM-DD')
    if (!groups[date]) {
      groups[date] = []
    }
    groups[date].push(record)
  })
  return groups
})

// 状态文本映射
const getStatusText = (status) => {
  const statusMap = {
    success: '提现成功',
    pending: '处理中',
    failed: '提现失败',
    '': '全部'
  }
  return statusMap[status] || status
}

// 格式化时间
const formatTime = (date) => {
  return dayjs(date).format('HH:mm')
}

const formatDateTime = (date) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm:ss')
}

// 格式化日期范围显示
const formatDateRange = () => {
  if (!filterDateRange.value || filterDateRange.value.length < 2) return ''
  return `${filterDateRange.value[0]} 至 ${filterDateRange.value[1]}`
}

// 清除所有筛选条件
const clearAllFilters = () => {
  filterStatus.value = ''
  filterDateRange.value = []
}

// 应用筛选条件
const applyFilters = () => {
  filterDialogVisible.value = false
}

// 显示筛选对话框
const showFilterDialog = () => {
  filterDialogVisible.value = true
}

// 记录详情相关
const detailVisible = ref(false)
const selectedRecord = ref(null)

const showRecordDetail = (record) => {
  selectedRecord.value = record
  detailVisible.value = true
}
</script>

<style scoped>
.withdraw-history-page {
  min-height: 100vh;
  background: #f5f7fa;
  padding-top: 44px;
  margin: -15px;
}

.page-header {
  position: fixed;
  top: 80px;
  left: 0;
  right: 0;
  height: 44px;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 8px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.1);
  z-index: 100;
}

.header-title {
  font-size: 16px;
  font-weight: 500;
}

.filter-tags {
  margin: 8px;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: center;
}

.history-list {
  padding: 8px;
  padding-top: calc(52px + (var(--has-filter, 0) * 44px));
}

.date-divider {
  font-size: 13px;
  color: #909399;
  padding: 6px 8px;
  margin-top: 4px;
}

.record-item {
  background: #fff;
  border-radius: 8px;
  padding: 12px;
  margin-bottom: 8px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  cursor: pointer;
  transition: background-color 0.2s;
}

.record-item:active {
  background-color: #f5f7fa;
}

.record-items {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

:deep(.el-empty) {
  padding: 32px 0;
}

@supports (padding-bottom: env(safe-area-inset-bottom)) {
  .history-list {
    padding-bottom: calc(8px + env(safe-area-inset-bottom));
  }
}

.record-main {
  flex: 1;
}

.record-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.record-amount {
  font-size: 16px;
  font-weight: 500;
}

.record-status {
  font-size: 14px;
}

.record-status.success {
  color: #67c23a;
}

.record-status.pending {
  color: #e6a23c;
}

.record-status.failed {
  color: #f56c6c;
}

.record-detail {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #909399;
}

/* 筛选标签样式 */
.clear-all {
  margin-left: auto;
}

/* 筛选内容样式 */
.filter-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.filter-section {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.section-title {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.status-options {
  margin-left: -7px;
}

:deep(.el-radio) {
  margin-right: 10px;
  margin-bottom: 8px;
}

:deep(.el-dialog) {
  margin: 20px auto !important;
  max-width: calc(100vw - 40px);
}

/* 优化返回按钮样式 */
:deep(.el-button.is-link) {
  height: 32px;
  display: flex;
  align-items: center;
  font-size: 14px;
}

:deep(.el-button.is-link .el-icon) {
  margin-right: 2px;
}

/* 详情弹窗样式 */
.detail-content {
  padding: 8px 0;
}

.detail-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #ebeef5;
}

.detail-item:last-child {
  border-bottom: none;
}

.detail-item .label {
  color: #909399;
  font-size: 14px;
}

.detail-item .value {
  font-size: 14px;
  color: #303133;
}

.detail-item .value.amount {
  font-size: 20px;
  font-weight: 500;
  color: #303133;
}

.detail-item .value.error {
  color: #f56c6c;
}
</style> 