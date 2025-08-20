<template>
  <div class="feedback-list-container">
    <back-header title="我的建议" />
    
    <div class="feedback-content">
      <!-- 筛选区域 -->
      <div class="filter-section">
        <!-- 第一行：时间筛选 -->
        <div class="filter-row">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            :shortcuts="dateShortcuts"
            @change="handleDateChange"
            value-format="YYYY-MM-DD"
            class="date-picker"
            size="default"
          />
        </div>
        
        <!-- 第二行：其他筛选 -->
        <div class="filter-row">
          <el-select
            v-model="selectedRestaurant"
            placeholder="选择餐厅"
            clearable
            filterable
            @change="handleRestaurantChange"
            class="filter-select"
            :loading="loadingRestaurants"
            size="default"
          >
            <el-option
              v-for="restaurant in restaurants"
              :key="restaurant.id"
              :label="restaurant.name"
              :value="restaurant.id"
            >
              <div class="restaurant-option">
                <span class="restaurant-name">{{ restaurant.name }}</span>
                <span class="restaurant-location">{{ restaurant.location }}</span>
              </div>
            </el-option>
          </el-select>
          
          <el-select
            v-model="selectedStatus"
            placeholder="状态"
            clearable
            @change="handleStatusChange"
            class="filter-select"
            size="default"
          >
            <el-option label="待处理" value="pending" />
            <el-option label="处理中" value="processing" />
            <el-option label="已解决" value="resolved" />
            <el-option label="已拒绝" value="rejected" />
          </el-select>
          
          <el-select
            v-model="selectedType"
            placeholder="类型"
            clearable
            @change="handleTypeChange"
            class="filter-select"
            size="default"
          >
            <el-option label="服务" value="service" />
            <el-option label="菜品" value="food" />
            <el-option label="环境" value="environment" />
            <el-option label="设施" value="facility" />
            <el-option label="其他" value="other" />
          </el-select>
        </div>
      </div>

      <!-- 快捷筛选标签 -->
      <div class="quick-filters">
        <el-tag
          v-for="filter in quickFilters"
          :key="filter.key"
          :type="isFilterActive(filter) ? 'primary' : 'info'"
          :effect="isFilterActive(filter) ? 'dark' : 'plain'"
          @click="handleQuickFilter(filter)"
          class="quick-filter-tag"
          size="default"
        >
          {{ filter.label }}
        </el-tag>
      </div>

      <!-- 加载状态 -->
      <div v-if="loading" class="loading-container">
        <el-skeleton :rows="3" animated />
      </div>

      <!-- 空状态 -->
      <el-empty v-else-if="groupedFeedbacks.length === 0" description="暂无建议记录" class="empty-state">
        <el-button type="primary" @click="$router.push('/student/submit-feedback')" size="default">
          提交建议
        </el-button>
      </el-empty>
      
      <!-- 按日期分组显示建议 -->
      <div v-else class="feedback-items">
        <div v-for="group in groupedFeedbacks" :key="group.date" class="feedback-group">
          <div class="date-divider">
            <span class="date-text">{{ formatDateLabel(group.date) }}</span>
          </div>
          
          <div 
            v-for="feedback in group.items" 
            :key="feedback.id" 
            class="feedback-card"
          >
            <!-- 建议头部 -->
            <div class="feedback-header">
              <div class="feedback-meta">
                <el-tag 
                  :type="getTypeTag(feedback.type)"
                  class="type-tag"
                  effect="dark"
                  size="small"
                >
                  {{ getTypeText(feedback.type) }}
                </el-tag>
                <el-tag 
                  :type="getStatusType(feedback.status)" 
                  size="small"
                  class="status-tag"
                  effect="plain"
                >
                  {{ getStatusText(feedback.status) }}
                </el-tag>
              </div>
              
              <!-- 操作按钮 -->
              <div class="feedback-actions">
                <el-button
                  v-if="feedback.status === 'pending'"
                  type="danger"
                  text
                  size="small"
                  @click="handleDeleteFeedback(feedback.id)"
                  :loading="deletingId === feedback.id"
                  class="action-btn"
                >
                  删除
                </el-button>
                <el-button
                  type="primary"
                  text
                  size="small"
                  @click="viewDetail(feedback.id)"
                  class="action-btn"
                >
                  详情
                </el-button>
              </div>
            </div>
            
            <!-- 标题 -->
            <div class="feedback-title">
              <h4>{{ feedback.title }}</h4>
            </div>
            
            <!-- 餐厅和时间信息 -->
            <div class="feedback-info">
              <div class="info-left">
                <div v-if="feedback.restaurantName" class="restaurant-info">
                  <el-icon class="info-icon"><Location /></el-icon>
                  <span class="restaurant-name">{{ feedback.restaurantName }}</span>
                </div>
              </div>
              <div class="info-right">
                <span class="feedback-time">{{ formatTime(feedback.createdAt) }}</span>
              </div>
            </div>
            
            <!-- 建议内容 -->
            <div class="feedback-content-section">
              <p class="content-text">{{ feedback.content }}</p>
              
              <!-- 图片展示 -->
              <div v-if="feedback.imageList && feedback.imageList.length" class="feedback-images">
                <el-image 
                  v-for="(img, index) in feedback.imageList" 
                  :key="index"
                  :src="img"
                  :preview-src-list="feedback.imageList"
                  fit="cover"
                  class="feedback-image" 
                />
              </div>
              
              <!-- 标签展示 -->
              <div v-if="feedback.tagList && feedback.tagList.length" class="feedback-tags">
                <el-tag
                  v-for="tag in feedback.tagList"
                  :key="tag"
                  size="small"
                  type="info"
                  class="tag-item"
                  effect="plain"
                >
                  {{ tag }}
                </el-tag>
              </div>
            </div>
            
            <!-- 管理员回复 -->
            <div class="feedback-reply" v-if="feedback.adminReply">
              <div class="reply-header">
                <el-icon class="reply-icon"><ChatDotRound /></el-icon>
                <span class="reply-title">官方回复</span>
              </div>
              <p class="reply-content">{{ feedback.adminReply }}</p>
              <div class="reply-meta">
                <span v-if="feedback.repliedByName" class="reply-author">{{ feedback.repliedByName }}</span>
                <span class="reply-time">{{ formatTime(feedback.repliedAt) }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 分页 -->
      <div v-if="pagination.total > 0" class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :hide-on-single-page="false"
          small
        />
      </div>
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import BackHeader from '../components/BackHeader.vue'
import dayjs from 'dayjs'
import 'dayjs/locale/zh-cn'
import { useStore } from 'vuex'
import { useRouter } from 'vue-router'
import { Location, ChatDotRound } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  getMySuggestions, 
  deleteSuggestion, 
  getRestaurants 
} from '@/api/suggestion'

dayjs.locale('zh-cn')

export default {
  name: 'FeedbackList',
  components: {
    BackHeader,
    Location,
    ChatDotRound
  },
  setup() {
    const store = useStore()
    const router = useRouter()
    
    // 响应式数据
    const feedbacks = ref([])
    const restaurants = ref([])
    const loading = ref(false)
    const loadingRestaurants = ref(false)
    const deletingId = ref(null)
    
    // 筛选条件
    const dateRange = ref(null)
    const selectedRestaurant = ref('')
    const selectedStatus = ref('')
    const selectedType = ref('')
    
    // 分页
    const pagination = ref({
      current: 1,
      size: 20,
      total: 0
    })

    // 快捷筛选选项
    const quickFilters = ref([
      { key: 'all', label: '全部', status: '', type: '' },
      { key: 'pending', label: '待处理', status: 'pending', type: '' },
      { key: 'resolved', label: '已解决', status: 'resolved', type: '' },
      { key: 'service', label: '服务建议', status: '', type: 'service' },
      { key: 'food', label: '菜品建议', status: '', type: 'food' }
    ])

    // 获取建议列表
    const fetchFeedbacks = async () => {
      try {
        loading.value = true
        
        const params = {
          page: pagination.value.current,
          size: pagination.value.size
        }
        
        // 添加筛选条件
        if (selectedStatus.value) {
          params.status = selectedStatus.value
        }
        if (selectedType.value) {
          params.type = selectedType.value
        }
        if (selectedRestaurant.value) {
          params.restaurantId = selectedRestaurant.value
        }
        if (dateRange.value && dateRange.value.length === 2) {
          params.startTime = dateRange.value[0] + ' 00:00:00'
          params.endTime = dateRange.value[1] + ' 23:59:59'
        }
        
        console.log('获取建议列表，查询参数:', params)
        
        const response = await getMySuggestions(params)
        
        if (response.code === 200) {
          const data = response.data
          feedbacks.value = data.records || []
          pagination.value.total = data.total || 0
          
          console.log('建议列表获取成功:', feedbacks.value.length, '条记录')
          
          // 更新store中的建议数量
          store.dispatch('user/updateFeedbacksCount', data.total || 0)
        } else {
          throw new Error(response.message || '获取建议列表失败')
        }
        
      } catch (error) {
        console.error('获取建议列表失败:', error)
        ElMessage.error('获取建议列表失败')
        feedbacks.value = []
      } finally {
        loading.value = false
      }
    }

    // 获取餐厅列表
    const fetchRestaurants = async () => {
      try {
        loadingRestaurants.value = true
        const response = await getRestaurants()
        
        if (response.code === 200) {
          restaurants.value = response.data || []
          console.log('餐厅列表获取成功:', restaurants.value.length, '个餐厅')
        } else {
          console.error('获取餐厅列表失败:', response.message)
        }
      } catch (error) {
        console.error('获取餐厅列表异常:', error)
      } finally {
        loadingRestaurants.value = false
      }
    }

    // 删除建议
    const handleDeleteFeedback = async (feedbackId) => {
      try {
        await ElMessageBox.confirm(
          '确定要删除这条建议吗？删除后无法恢复。',
          '确认删除',
          {
            confirmButtonText: '确定删除',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )

        deletingId.value = feedbackId
        
        const response = await deleteSuggestion(feedbackId)
        if (response.code === 200) {
          ElMessage.success('建议已删除')
          await fetchFeedbacks() // 重新加载列表
        } else {
          throw new Error(response.message || '删除建议失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除建议失败:', error)
          ElMessage.error(error.message || '删除建议失败')
        }
      } finally {
        deletingId.value = null
      }
    }

    // 查看详情
    const viewDetail = (id) => {
      // 可以实现跳转到详情页面或打开弹窗
      ElMessage.info('详情功能开发中...')
    }

    // 快捷筛选处理
    const isFilterActive = (filter) => {
      return selectedStatus.value === filter.status && selectedType.value === filter.type
    }

    const handleQuickFilter = (filter) => {
      selectedStatus.value = filter.status
      selectedType.value = filter.type
      pagination.value.current = 1
      fetchFeedbacks()
    }

    // 筛选处理函数
    const handleDateChange = () => {
      pagination.value.current = 1
      fetchFeedbacks()
    }

    const handleRestaurantChange = () => {
      pagination.value.current = 1
      fetchFeedbacks()
    }

    const handleStatusChange = () => {
      pagination.value.current = 1
      fetchFeedbacks()
    }

    const handleTypeChange = () => {
      pagination.value.current = 1
      fetchFeedbacks()
    }

    // 分页处理函数
    const handleSizeChange = (size) => {
      pagination.value.size = size
      pagination.value.current = 1
      fetchFeedbacks()
    }

    const handleCurrentChange = (current) => {
      pagination.value.current = current
      fetchFeedbacks()
    }

    // 获取状态文本和样式
    const getStatusText = (status) => {
      const statusMap = {
        'pending': '待处理',
        'processing': '处理中',
        'resolved': '已解决',
        'rejected': '已拒绝'
      }
      return statusMap[status] || status
    }

    const getStatusType = (status) => {
      const typeMap = {
        'pending': 'warning',
        'processing': 'primary', 
        'resolved': 'success',
        'rejected': 'danger'
      }
      return typeMap[status] || 'info'
    }

    const getTypeText = (type) => {
      const typeMap = {
        'service': '服务',
        'food': '菜品',
        'environment': '环境',
        'facility': '设施',
        'other': '其他'
      }
      return typeMap[type] || type
    }

    const getTypeTag = (type) => {
      const typeMap = {
        'service': 'warning',
        'food': 'success',
        'environment': 'info',
        'facility': 'primary',
        'other': ''
      }
      return typeMap[type] || ''
    }

    // 时间格式化
    const formatTime = (time) => {
      if (!time) return ''
      return dayjs(time).format('MM-DD HH:mm')
    }

    // 日期快捷选项
    const dateShortcuts = [
      {
        text: '最近一周',
        value: () => {
          const end = new Date()
          const start = new Date()
          start.setTime(start.getTime() - 3600 * 1000 * 24 * 7)
          return [start, end]
        }
      },
      {
        text: '最近一个月',
        value: () => {
          const end = new Date()
          const start = new Date()
          start.setTime(start.getTime() - 3600 * 1000 * 24 * 30)
          return [start, end]
        }
      },
      {
        text: '最近三个月',
        value: () => {
          const end = new Date()
          const start = new Date()
          start.setTime(start.getTime() - 3600 * 1000 * 24 * 90)
          return [start, end]
        }
      }
    ]

    // 按日期分组的建议列表
    const groupedFeedbacks = computed(() => {
      if (!feedbacks.value.length) return []
      
      // 按日期分组
      const groups = feedbacks.value.reduce((acc, feedback) => {
        const date = dayjs(feedback.createdAt).format('YYYY-MM-DD')
        if (!acc[date]) {
          acc[date] = []
        }
        acc[date].push(feedback)
        return acc
      }, {})

      // 转换为数组并排序
      return Object.entries(groups)
        .map(([date, items]) => ({ date, items }))
        .sort((a, b) => dayjs(b.date).valueOf() - dayjs(a.date).valueOf())
    })

    // 日期标签格式化
    const formatDateLabel = (date) => {
      const today = dayjs().format('YYYY-MM-DD')
      const yesterday = dayjs().subtract(1, 'day').format('YYYY-MM-DD')
      
      if (date === today) {
        return '今天'
      } else if (date === yesterday) {
        return '昨天'
      }
      return dayjs(date).format('M月D日')
    }

    // 组件挂载时初始化数据
    onMounted(async () => {
      await Promise.all([
        fetchRestaurants(),
        fetchFeedbacks()
      ])
    })

    return {
      feedbacks,
      restaurants,
      loading,
      loadingRestaurants,
      deletingId,
      dateRange,
      selectedRestaurant,
      selectedStatus,
      selectedType,
      pagination,
      quickFilters,
      dateShortcuts,
      groupedFeedbacks,
      handleDeleteFeedback,
      viewDetail,
      isFilterActive,
      handleQuickFilter,
      handleDateChange,
      handleRestaurantChange,
      handleStatusChange,
      handleTypeChange,
      handleSizeChange,
      handleCurrentChange,
      getStatusText,
      getStatusType,
      getTypeText,
      getTypeTag,
      formatTime,
      formatDateLabel
    }
  }
}
</script>

<style scoped>
.feedback-list-container {
  background-color: #f8f9fa;
  min-height: 100vh;
  padding-bottom: constant(safe-area-inset-bottom);
  padding-bottom: env(safe-area-inset-bottom);
}

.feedback-content {
  padding: 12px;
  max-width: 800px;
  margin: 0 auto;
}

/* 筛选区域样式 */
.filter-section {
  background: #ffffff;
  border-radius: 16px;
  padding: 16px;
  margin-bottom: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.filter-row {
  display: flex;
  gap: 12px;
  margin-bottom: 12px;
}

.filter-row:last-child {
  margin-bottom: 0;
}

.date-picker {
  flex: 1;
  min-width: 280px;
}

.filter-select {
  flex: 1;
  min-width: 100px;
}

.restaurant-option {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.restaurant-name {
  font-weight: 500;
  font-size: 14px;
}

.restaurant-location {
  font-size: 12px;
  color: #909399;
}

/* 快捷筛选标签 */
.quick-filters {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.quick-filter-tag {
  cursor: pointer;
  user-select: none;
  transition: all 0.3s ease;
  border-radius: 20px;
}

.quick-filter-tag:hover {
  transform: translateY(-1px);
}

/* 加载和空状态 */
.loading-container {
  background: white;
  border-radius: 16px;
  padding: 20px;
  margin-bottom: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.empty-state {
  background: white;
  border-radius: 16px;
  padding: 40px 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

/* 建议卡片样式 */
.feedback-items {
  margin-top: 16px;
}

.feedback-group {
  margin-bottom: 20px;
}

.date-divider {
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 16px 0 12px 0;
}

.date-text {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 6px 16px;
  font-size: 13px;
  font-weight: 500;
  border-radius: 20px;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.3);
}

.feedback-card {
  background: white;
  border-radius: 16px;
  padding: 16px;
  margin-bottom: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  transition: all 0.3s ease;
  border: 1px solid #f0f0f0;
}

.feedback-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

.feedback-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 12px;
  gap: 12px;
}

.feedback-meta {
  display: flex;
  gap: 8px;
  align-items: center;
  flex-wrap: wrap;
}

.feedback-actions {
  display: flex;
  gap: 4px;
  flex-shrink: 0;
}

.action-btn {
  padding: 4px 8px;
  font-size: 12px;
  border-radius: 6px;
}

.type-tag,
.status-tag {
  border-radius: 8px;
  font-size: 12px;
  padding: 2px 8px;
}

.feedback-title h4 {
  margin: 0 0 12px 0;
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
  line-height: 1.4;
}

.feedback-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  gap: 8px;
}

.info-left {
  flex: 1;
}

.restaurant-info {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #6b7280;
  font-size: 13px;
}

.info-icon {
  font-size: 14px;
  color: #9ca3af;
}

.restaurant-name {
  font-weight: 500;
}

.info-right {
  flex-shrink: 0;
}

.feedback-time {
  color: #9ca3af;
  font-size: 12px;
}

.feedback-content-section {
  margin-bottom: 12px;
}

.content-text {
  font-size: 14px;
  line-height: 1.6;
  color: #374151;
  margin: 0 0 12px;
  white-space: pre-line;
}

.feedback-images {
  display: flex;
  gap: 8px;
  margin: 12px 0;
  flex-wrap: wrap;
}

.feedback-image {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  object-fit: cover;
  border: 1px solid #e5e7eb;
  transition: all 0.3s ease;
}

.feedback-image:hover {
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.feedback-tags {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
  margin-top: 8px;
}

.tag-item {
  font-size: 11px;
  border-radius: 6px;
  margin: 0;
}

.feedback-reply {
  background: linear-gradient(135deg, #e0f2fe 0%, #f0f9ff 100%);
  padding: 12px;
  border-radius: 12px;
  margin-top: 12px;
  border-left: 3px solid #0ea5e9;
}

.reply-header {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 8px;
}

.reply-icon {
  color: #0ea5e9;
  font-size: 16px;
}

.reply-title {
  color: #0369a1;
  font-size: 13px;
  font-weight: 600;
}

.reply-content {
  margin: 0 0 8px;
  color: #1e293b;
  line-height: 1.5;
  font-size: 13px;
  white-space: pre-line;
}

.reply-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 11px;
  color: #64748b;
}

.reply-author {
  font-weight: 500;
}

.reply-time {
  font-style: italic;
}

/* 分页样式 */
.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 24px;
  padding: 16px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

/* 移动端优化 */
@media screen and (max-width: 768px) {
  .feedback-content {
    padding: 8px;
  }
  
  .filter-section {
    padding: 12px;
    border-radius: 12px;
  }
  
  .filter-row {
    flex-direction: column;
    gap: 8px;
  }
  
  .date-picker,
  .filter-select {
    min-width: auto;
  }
  
  .feedback-header {
    flex-direction: column;
    align-items: stretch;
    gap: 8px;
  }
  
  .feedback-actions {
    align-self: flex-end;
  }
  
  .feedback-info {
    flex-direction: column;
    align-items: flex-start;
    gap: 4px;
  }
  
  .info-right {
    align-self: flex-end;
  }
  
  .feedback-card {
    padding: 12px;
    border-radius: 12px;
  }
  
  .quick-filters {
    margin-bottom: 12px;
  }
  
  .quick-filter-tag {
    font-size: 12px;
  }
}

@media screen and (max-width: 480px) {
  .feedback-content {
    padding: 6px;
  }
  
  .filter-section {
    padding: 10px;
    margin-bottom: 12px;
  }
  
  .feedback-image {
    width: 60px;
    height: 60px;
  }
  
  .content-text {
    font-size: 13px;
  }
  
  .feedback-title h4 {
    font-size: 15px;
  }
  
  .date-text {
    font-size: 12px;
    padding: 4px 12px;
  }
  
  .pagination-container {
    padding: 12px;
  }
  
  .action-btn {
    font-size: 11px;
    padding: 3px 6px;
  }
}

/* 滚动优化 */
@supports (-webkit-overflow-scrolling: touch) {
  .feedback-list-container {
    -webkit-overflow-scrolling: touch;
  }
}

/* 深色模式适配 */
@media (prefers-color-scheme: dark) {
  .feedback-list-container {
    background-color: #111827;
  }
  
  .filter-section,
  .feedback-card,
  .loading-container,
  .empty-state,
  .pagination-container {
    background-color: #1f2937;
    border-color: #374151;
  }
  
  .feedback-title h4 {
    color: #f9fafb;
  }
  
  .content-text {
    color: #d1d5db;
  }
}
</style> 