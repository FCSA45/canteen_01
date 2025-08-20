<template>
  <div class="reviews-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <h1>评价管理</h1>
      <div class="stats-overview">
        <div class="rating-badge">{{ stats.avgRating.toFixed(1) }}</div>
        <div class="rating-info">
          <div class="stars-container">
            <el-rate
              v-model="stats.avgRating"
              disabled
              allow-half
              :colors="['#FF9500', '#FF9500', '#FF9500']"
            />
          </div>
          <div class="stats-text">共 {{ stats.totalReviews }} 条评价</div>
        </div>
      </div>
    </div>

    <!-- 筛选区域 -->
    <div class="filters-container">
      <!-- 顶部控制栏 -->
      <div class="filter-controls">
        <div class="date-selector">
          <el-date-picker
            v-model="selectedDate"
            type="date"
            placeholder="选择日期"
            size="small"
            :clearable="true"
            value-format="YYYY-MM-DD"
            @change="handleFilter"
          />
        </div>
        <button 
          class="reset-button"
          :class="{ disabled: !hasActiveFilters }"
          @click="handleResetFilter"
          :disabled="!hasActiveFilters"
        >
          <i class="reset-icon"></i>
          <span class="btn-text">重置</span>
        </button>
      </div>
      
      <!-- 标签筛选 -->
      <div class="filter-section">
        <div class="filter-scroll">
          <div 
            v-for="tag in reviewTags" 
            :key="tag.name"
            class="filter-pill"
            :class="{ active: tag.active }"
            @click="toggleTag(tag)"
          >
            {{ tag.name }}
            <span v-if="tag.count" class="count">{{ tag.count }}</span>
          </div>
        </div>
      </div>
      
      <!-- 状态筛选 -->
      <div class="filter-section status-filter">
        <div class="filter-scroll">
          <div 
            v-for="type in filterTypes" 
            :key="type.value"
            class="status-pill"
            :class="{ active: filterType === type.value }"
            @click="filterType = type.value; handleFilterChange()"
          >
            {{ type.label }}
          </div>
        </div>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-card" @click="toggleStatsExpand">
      <div class="stats-header">
        <span>评分分布</span>
        <i class="expand-icon" :class="{ rotated: statsExpanded }"></i>
      </div>
      
      <div class="stats-body" v-show="statsExpanded">
        <div 
          v-for="(item, index) in ratingDistribution" 
          :key="index"
          class="rating-bar"
          @click.stop="handleRatingFilter(5 - index)"
        >
          <div class="bar-label">{{ 5 - index }}星</div>
          <div class="bar-container">
            <div 
              class="bar-fill" 
              :style="{ width: item.percentage + '%', backgroundColor: getProgressColor(5 - index) }"
            ></div>
          </div>
          <div class="bar-value">{{ item.count }}</div>
        </div>
      </div>
    </div>

    <!-- 评价列表 -->
    <div class="reviews-list" v-loading="loading">
      <div v-for="review in paginatedReviews" :key="review.id" class="review-card">
        <div class="review-header">
          <div class="user-profile">
            <el-avatar :size="40" :src="review.userAvatar">
              {{ review.userName ? review.userName.charAt(0).toUpperCase() : 'U' }}
            </el-avatar>
            <div class="user-details">
              <div class="user-name">{{ review.userName }}</div>
              <div class="review-time">{{ formatTime(review.createTime) }}</div>
            </div>
          </div>
          
          <div class="review-rating">
            <el-rate
              v-model="review.rating"
              disabled
              :colors="['#FF9500', '#FF9500', '#FF9500']"
              size="small"
            />
          </div>
        </div>
        
        <div class="review-content">
          <p class="review-text">{{ review.content }}</p>
          
          <!-- 评价图片 -->
          <div v-if="review.images && review.images.length" class="review-images">
            <el-image
              v-for="(image, index) in review.images"
              :key="index"
              :src="image"
              :preview-src-list="review.images"
              fit="cover"
              class="review-image"
            >
              <template #error>
                <div class="image-placeholder">
                  <i class="image-icon"></i>
                </div>
              </template>
            </el-image>
          </div>
          
          <!-- 评价标签 -->
          <div class="review-tags" v-if="review.tags && review.tags.length">
            <span
              v-for="tag in review.tags"
              :key="tag"
              class="tag-item"
            >
              {{ tag }}
            </span>
          </div>
          
          <!-- 订单信息 -->
          <div class="order-info">
            <div class="dishes-info">
              <div v-for="dish in review.dishes" :key="dish.id" class="dish-item">
                <img :src="dish.image" :alt="dish.name" class="dish-image">
                <div class="dish-name">{{ dish.name }}</div>
              </div>
            </div>
            <div class="order-id">订单号: {{ review.orderId }}</div>
          </div>
        </div>
        
        <!-- 商家回复 -->
        <div v-if="review.reply" class="reply-section">
          <div class="reply-header">
            <i class="reply-icon"></i>
            <span>商家回复</span>
            <span class="reply-time">{{ formatTime(review.replyTime) }}</span>
          </div>
          <p class="reply-content">{{ review.reply }}</p>
        </div>
        
        <!-- 操作按钮 -->
        <div class="review-actions" v-if="!review.reply">
          <button class="reply-button" @click="navigateToReply(review)">
            回复评价
          </button>
        </div>
      </div>
      
      <!-- 无数据状态 -->
      <div v-if="!loading && paginatedReviews.length === 0" class="empty-state">
        <div class="empty-icon"></div>
        <p>暂无符合条件的评价</p>
      </div>
    </div>

    <!-- 分页 -->
    <div class="pagination-bar">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[5, 10, 20, 30]"
        :total="total"
        layout="sizes, prev, pager, next"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import { RefreshLeft, Picture } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
// 导入API函数
import { 
  getWindowReviews, 
  getWindowReviewStats, 
  getRatingDistribution, 
  getPopularTags 
} from '@/api/review'

const router = useRouter()

// 状态
const loading = ref(false)
const activeTab = ref('all')
const filterType = ref('')
const filterValue = ref('')
const selectedDate = ref(null)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const reviews = ref([])
const statsExpanded = ref(true)

// 统计数据
const stats = ref({
  avgRating: 0,
  totalReviews: 0,
  positiveRate: 0
})

// 评分分布数据
const ratingDistribution = ref([
  { stars: 5, count: 0, percentage: 0 },
  { stars: 4, count: 0, percentage: 0 },
  { stars: 3, count: 0, percentage: 0 },
  { stars: 2, count: 0, percentage: 0 },
  { stars: 1, count: 0, percentage: 0 }
])

// 评价标签
const reviewTags = ref([
  { name: '全部', count: 0, active: true },
  { name: '味道好', count: 0, active: false },
  { name: '分量足', count: 0, active: false },
  { name: '服务好', count: 0, active: false },
  { name: '价格实惠', count: 0, active: false },
  { name: '环境好', count: 0, active: false },
  { name: '出餐快', count: 0, active: false }
])

// 筛选类型
const filterTypes = [
  { label: '全部评价', value: '' },
  { label: '未回复', value: 'unreplied' },
  { label: '已回复', value: 'replied' },
  { label: '有图评价', value: 'withPhotos' }
]

// 获取当前用户窗口ID
const getCurrentWindowId = () => {
  const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
  return userInfo?.windowId || userInfo?.window_id || 1
}

// 计算属性
const hasActiveFilters = computed(() => {
  return Boolean(
    filterType.value || 
    filterValue.value || 
    selectedDate.value ||
    reviewTags.value.some(tag => tag.active && tag.name !== '全部')
  )
})

// 分页后的评价列表（后端分页，这里直接返回）
const paginatedReviews = computed(() => {
  return reviews.value
})

// 切换统计卡片展开/收起
const toggleStatsExpand = () => {
  statsExpanded.value = !statsExpanded.value
}

// 获取进度条颜色
const getProgressColor = (stars) => {
  const colors = {
    5: '#FF9500',
    4: '#FFBA41',
    3: '#FFD479',
    2: '#FFE4AD',
    1: '#FFF1D9'
  }
  return colors[stars] || '#FF9500'
}

// 处理评分筛选
const handleRatingFilter = (stars) => {
  filterType.value = 'rating'
  filterValue.value = stars.toString()
  currentPage.value = 1
  fetchReviews()
}

// 切换标签
const toggleTag = (tag) => {
  if (tag.name === '全部') {
    reviewTags.value.forEach(t => t.active = t === tag)
    filterType.value = ''
    filterValue.value = ''
  } else {
    const allTag = reviewTags.value.find(t => t.name === '全部')
    if (allTag) allTag.active = false
    tag.active = !tag.active
    
    // 设置标签筛选
    if (tag.active) {
      filterType.value = 'tag'
      filterValue.value = tag.name
    } else {
      // 如果取消选择，检查是否还有其他选中的标签
      const activeTags = reviewTags.value.filter(t => t.active && t.name !== '全部')
      if (activeTags.length === 0) {
        const allTag = reviewTags.value.find(t => t.name === '全部')
        if (allTag) allTag.active = true
        filterType.value = ''
        filterValue.value = ''
      } else {
        filterValue.value = activeTags[0].name
      }
    }
  }
  currentPage.value = 1
  fetchReviews()
}

// 获取统计数据
const fetchStats = async () => {
  try {
    const windowId = getCurrentWindowId()
    
    // 获取基础统计
    const statsResponse = await getWindowReviewStats(windowId)
    if (statsResponse.code === 200) {
      const data = statsResponse.data
      stats.value = {
        avgRating: data.avgRating || 0,
        totalReviews: data.totalReviews || 0,
        positiveRate: data.positiveRate || 0
      }
    }
    
    // 获取评分分布
    const distributionResponse = await getRatingDistribution({ windowId })
    if (distributionResponse.code === 200) {
      const data = distributionResponse.data
      ratingDistribution.value = [
        { stars: 5, count: data.rating5 || 0, percentage: data.rating5Percent || 0 },
        { stars: 4, count: data.rating4 || 0, percentage: data.rating4Percent || 0 },
        { stars: 3, count: data.rating3 || 0, percentage: data.rating3Percent || 0 },
        { stars: 2, count: data.rating2 || 0, percentage: data.rating2Percent || 0 },
        { stars: 1, count: data.rating1 || 0, percentage: data.rating1Percent || 0 }
      ]
    }
    
    // 获取热门标签
    const tagsResponse = await getPopularTags({ windowId })
    if (tagsResponse.code === 200) {
      const popularTags = tagsResponse.data || []
      
      // 更新标签计数
      reviewTags.value.forEach(tag => {
        if (tag.name === '全部') {
          tag.count = stats.value.totalReviews
        } else {
          const found = popularTags.find(pt => pt.name === tag.name)
          tag.count = found ? found.count : 0
        }
      })
    }
  } catch (error) {
    console.error('获取统计数据失败:', error)
    ElMessage.error('获取统计数据失败')
  }
}

// 获取评价列表
const fetchReviews = async () => {
  try {
    loading.value = true
    const windowId = getCurrentWindowId()
    
    // 构建查询参数
    const params = {
      current: currentPage.value,
      size: pageSize.value
    }
    
    // 添加筛选条件
    if (filterType.value === 'unreplied') {
      params.hasReply = false
    } else if (filterType.value === 'replied') {
      params.hasReply = true
    } else if (filterType.value === 'withPhotos') {
      params.type = 'withPhotos'
    } else if (filterType.value === 'rating' && filterValue.value) {
      params.rating = parseInt(filterValue.value)
    }
    
    // 添加日期筛选
    if (selectedDate.value) {
      const selectedDay = dayjs(selectedDate.value).format('YYYY-MM-DD')
      params.dateStart = selectedDay
      params.dateEnd = selectedDay
    }
    
    // 调用API
    const response = await getWindowReviews(windowId, params)
    
    if (response.code === 200) {
      const data = response.data
      reviews.value = data.records || []
      total.value = data.total || 0
      
      // 转换数据格式以匹配前端显示
      reviews.value = reviews.value.map(review => {
        // 解析images字段
        let images = []
        try {
          if (typeof review.images === 'string' && review.images) {
            images = JSON.parse(review.images)
          } else if (Array.isArray(review.images)) {
            images = review.images
          } else if (Array.isArray(review.imageList)) {
            images = review.imageList
          }
        } catch (e) {
          console.warn('解析images字段失败:', e, review.images)
          images = []
        }
        
        // 解析tags字段
        let tags = []
        try {
          if (typeof review.tags === 'string' && review.tags) {
            tags = JSON.parse(review.tags)
          } else if (Array.isArray(review.tags)) {
            tags = review.tags
          } else if (Array.isArray(review.tagList)) {
            tags = review.tagList
          }
        } catch (e) {
          console.warn('解析tags字段失败:', e, review.tags)
          tags = []
        }
        
        return {
          ...review,
          userName: review.userName || review.user_name || '匿名用户',
          createTime: review.createTime || review.created_at,
          userAvatar: review.userAvatar || review.user_avatar || '',
          images: images,
          tags: tags,
          dishes: review.dishes || [],
          reply: review.hasReply ? (review.merchantReply || review.reply) : '',
          replyTime: review.merchantReplyTime || review.reply_time
        }
      })
    } else {
      ElMessage.error(response.message || '获取评价列表失败')
    }
  } catch (error) {
    console.error('获取评价列表失败:', error)
    ElMessage.error('获取评价列表失败')
  } finally {
    loading.value = false
  }
}

// 方法
const handleTabChange = (tab) => {
  currentPage.value = 1
  fetchReviews()
}

const handleFilterChange = () => {
  currentPage.value = 1
  fetchReviews()
}

const handleFilter = () => {
  currentPage.value = 1
  fetchReviews()
}

const handleResetFilter = () => {
  filterType.value = ''
  filterValue.value = ''
  selectedDate.value = null
  currentPage.value = 1
  reviewTags.value.forEach(tag => {
    tag.active = tag.name === '全部'
  })
  fetchReviews()
}

const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
  fetchReviews()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  fetchReviews()
}

const navigateToReply = (review) => {
  // 将评价数据存储到 localStorage
  localStorage.setItem('current_review', JSON.stringify(review))
  router.push({
    name: 'review-reply',
    params: { id: review.id }
  })
}

const formatTime = (timestamp) => {
  if (!timestamp) return ''
  return dayjs(timestamp).format('YYYY-MM-DD HH:mm')
}

// 监听筛选条件变化
watch([filterType, selectedDate], () => {
  if (filterType.value || selectedDate.value) {
    handleFilterChange()
  }
})

// 生命周期钩子
onMounted(async () => {
  await Promise.all([
    fetchReviews(),
    fetchStats()
  ])
})
</script>

<style scoped>
/* 基础变量定义 */
:root {
  --primary-color: #FF9500;
  --primary-light: #FFF0DB;
  --text-primary: #111827;
  --text-secondary: #4B5563;
  --text-tertiary: #9CA3AF;
  --background-color: #F9FAFB;
  --card-background: #FFFFFF;
  --border-color: #E5E7EB;
  --border-radius: 16px;
  --shadow-sm: 0 1px 2px rgba(0, 0, 0, 0.05);
  --shadow-md: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
  --font-sans: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Helvetica, Arial, sans-serif;
}

/* 全局样式 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

.reviews-page {
  font-family: var(--font-sans);
  color: var(--text-primary);
  background-color: var(--background-color);
  min-height: 100vh;
  padding-bottom: 80px;
}

/* 页面头部 */
.page-header {
  padding: 20px 16px;
  background-color: var(--card-background);
  border-bottom: 1px solid var(--border-color);
  position: sticky;
  top: 0;
  z-index: 10;
}

.page-header h1 {
  font-size: 24px;
  font-weight: 700;
  margin-bottom: 16px;
}

.stats-overview {
  display: flex;
  align-items: center;
  gap: 16px;
}

.rating-badge {
  width: 60px;
  height: 60px;
  border-radius: 30px;
  background-color: var(--primary-color);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  font-weight: 700;
  box-shadow: 0 2px 8px rgba(255, 149, 0, 0.3);
}

.rating-info {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.stars-container {
  margin-bottom: 4px;
}

.stats-text {
  font-size: 15px;
  color: var(--text-secondary);
}

/* 筛选区域 */
.filters-container {
  padding: 16px;
  background-color: var(--card-background);
  margin-bottom: 12px;
}

.filter-controls {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
  position: relative;
}

.date-selector {
  flex: 1;
}

.date-selector :deep(.el-input__wrapper) {
  border-radius: 8px;
  height: 38px;
  box-shadow: 0 0 0 1px var(--border-color) inset;
  padding: 0 12px;
}

.date-selector :deep(.el-input__inner) {
  font-size: 14px;
}

.date-selector :deep(.el-input__inner::placeholder) {
  color: var(--text-tertiary);
}

.date-selector :deep(.el-input__suffix) {
  right: 8px;
}

.reset-button {
  height: 38px;
  min-width: 80px;
  border-radius: 8px;
  background-color: #F3F4F6;
  color: var(--text-secondary);
  border: none;
  font-size: 14px;
  font-weight: 500;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s ease;
}

.reset-button:active {
  background-color: #E5E7EB;
  transform: scale(0.98);
}

.reset-button.disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.reset-icon {
  width: 14px;
  height: 14px;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' fill='none' viewBox='0 0 24 24' stroke='currentColor'%3E%3Cpath stroke-linecap='round' stroke-linejoin='round' stroke-width='2' d='M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15'%3E%3C/path%3E%3C/svg%3E");
  background-size: contain;
  margin-right: 6px;
}

.filter-section {
  margin-bottom: 16px;
}

.filter-scroll {
  display: flex;
  overflow-x: auto;
  scrollbar-width: none;
  -ms-overflow-style: none;
  padding: 4px 0;
  gap: 8px;
}

.filter-scroll::-webkit-scrollbar {
  display: none;
}

.filter-pill, .status-pill {
  display: inline-flex;
  align-items: center;
  padding: 8px 16px;
  border-radius: 100px;
  font-size: 14px;
  font-weight: 500;
  white-space: nowrap;
  cursor: pointer;
  transition: all 0.2s ease;
  user-select: none;
}

.filter-pill {
  background-color: #F3F4F6;
  color: var(--text-secondary);
}

.filter-pill.active {
  background-color: var(--primary-color);
  color: white;
}

.status-pill {
  background-color: #F3F4F6;
  color: var(--text-secondary);
}

.status-pill.active {
  background-color: #4F46E5;
  color: white;
}

.count {
  margin-left: 4px;
  font-size: 12px;
  opacity: 0.8;
  font-weight: 400;
}

/* 统计卡片 */
.stats-card {
  margin: 0 16px 16px;
  border-radius: 16px;
  background-color: var(--card-background);
  box-shadow: var(--shadow-sm);
  overflow: hidden;
}

.stats-header {
  padding: 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 16px;
  font-weight: 600;
  border-bottom: 1px solid var(--border-color);
  cursor: pointer;
}

.expand-icon {
  width: 20px;
  height: 20px;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' fill='none' viewBox='0 0 24 24' stroke='currentColor'%3E%3Cpath stroke-linecap='round' stroke-linejoin='round' stroke-width='2' d='M19 9l-7 7-7-7'%3E%3C/path%3E%3C/svg%3E");
  background-size: contain;
  transition: transform 0.3s ease;
}

.expand-icon.rotated {
  transform: rotate(180deg);
}

.stats-body {
  padding: 16px;
}

.rating-bar {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
  gap: 12px;
  cursor: pointer;
}

.rating-bar:last-child {
  margin-bottom: 0;
}

.bar-label {
  width: 40px;
  font-size: 14px;
  color: var(--text-secondary);
  text-align: center;
}

.bar-container {
  flex: 1;
  height: 16px;
  background-color: #F3F4F6;
  border-radius: 8px;
  overflow: hidden;
}

.bar-fill {
  height: 100%;
  border-radius: 8px;
  transition: width 0.5s ease;
}

.bar-value {
  width: 40px;
  font-size: 14px;
  color: var(--text-secondary);
  text-align: center;
}

/* 评价列表 */
.reviews-list {
  padding: 0 16px;
}

.review-card {
  background-color: var(--card-background);
  border-radius: 16px;
  box-shadow: var(--shadow-sm);
  margin-bottom: 16px;
  overflow: hidden;
}

.review-header {
  padding: 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid var(--border-color);
}

.user-profile {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-details {
  display: flex;
  flex-direction: column;
}

.user-name {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
}

.review-time {
  font-size: 14px;
  color: var(--text-tertiary);
  margin-top: 2px;
}

.review-content {
  padding: 16px;
}

.review-text {
  font-size: 16px;
  line-height: 1.5;
  margin-bottom: 16px;
  color: var(--text-primary);
}

.review-images {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
  overflow-x: auto;
  padding: 4px 0;
  scrollbar-width: none;
  -ms-overflow-style: none;
}

.review-images::-webkit-scrollbar {
  display: none;
}

.review-image {
  flex: 0 0 auto;
  width: 100px;
  height: 100px;
  border-radius: 8px;
  object-fit: cover;
}

.image-placeholder {
  width: 100%;
  height: 100%;
  background-color: #F3F4F6;
  display: flex;
  align-items: center;
  justify-content: center;
}

.image-icon {
  width: 24px;
  height: 24px;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' fill='none' viewBox='0 0 24 24' stroke='%239CA3AF'%3E%3Cpath stroke-linecap='round' stroke-linejoin='round' stroke-width='2' d='M4 16l4.586-4.586a2 2 0 012.828 0L16 16m-2-2l1.586-1.586a2 2 0 012.828 0L20 14m-6-6h.01M6 20h12a2 2 0 002-2V6a2 2 0 00-2-2H6a2 2 0 00-2 2v12a2 2 0 002 2z'%3E%3C/path%3E%3C/svg%3E");
  background-size: contain;
}

.review-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 16px;
}

.tag-item {
  padding: 4px 12px;
  background-color: #F3F4F6;
  color: var(--text-secondary);
  border-radius: 100px;
  font-size: 13px;
}

.order-info {
  background-color: #F9FAFB;
  border-radius: 12px;
  padding: 12px;
}

.dishes-info {
  display: flex;
  gap: 12px;
  overflow-x: auto;
  padding-bottom: 12px;
  margin-bottom: 8px;
  border-bottom: 1px solid var(--border-color);
  scrollbar-width: none;
  -ms-overflow-style: none;
}

.dishes-info::-webkit-scrollbar {
  display: none;
}

.dish-item {
  flex: 0 0 auto;
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 64px;
}

.dish-image {
  width: 48px;
  height: 48px;
  border-radius: 8px;
  object-fit: cover;
  margin-bottom: 4px;
}

.dish-name {
  font-size: 12px;
  color: var(--text-secondary);
  text-align: center;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  width: 100%;
}

.order-id {
  font-size: 13px;
  color: var(--text-tertiary);
}

.reply-section {
  background-color: #F9FAFB;
  padding: 16px;
  border-top: 1px solid var(--border-color);
}

.reply-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
}

.reply-icon {
  width: 16px;
  height: 16px;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' fill='none' viewBox='0 0 24 24' stroke='%236B7280'%3E%3Cpath stroke-linecap='round' stroke-linejoin='round' stroke-width='2' d='M3 10h10a8 8 0 018 8v2M3 10l6 6m-6-6l6-6'%3E%3C/path%3E%3C/svg%3E");
  background-size: contain;
}

.reply-header span {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-secondary);
}

.reply-time {
  font-size: 13px;
  color: var(--text-tertiary);
  font-weight: 400;
  margin-left: auto;
}

.reply-content {
  font-size: 15px;
  line-height: 1.5;
  color: var(--text-secondary);
}

.review-actions {
  padding: 16px;
  border-top: 1px solid var(--border-color);
  display: flex;
  justify-content: flex-end;
}

.reply-button {
  padding: 10px 20px;
  background-color: var(--primary-color);
  color: white;
  border: none;
  border-radius: 12px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
}

/* 空状态 */
.empty-state {
  padding: 48px 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
  color: var(--text-tertiary);
}

.empty-icon {
  width: 64px;
  height: 64px;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' fill='none' viewBox='0 0 24 24' stroke='%23D1D5DB'%3E%3Cpath stroke-linecap='round' stroke-linejoin='round' stroke-width='2' d='M9.172 16.172a4 4 0 015.656 0M9 10h.01M15 10h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z'%3E%3C/path%3E%3C/svg%3E");
  background-size: contain;
}

.empty-state p {
  font-size: 16px;
}

/* 分页 */
.pagination-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 16px;
  background-color: var(--card-background);
  border-top: 1px solid var(--border-color);
  display: flex;
  justify-content: center;
  z-index: 10;
}

.pagination-bar :deep(.el-pagination) {
  --el-pagination-font-size: 15px;
  --el-pagination-button-height: 40px;
  font-weight: 500;
}

.pagination-bar :deep(.el-pagination .number.is-active) {
  background-color: var(--primary-color);
  color: white;
  font-weight: 600;
  border-radius: 8px;
}

.pagination-bar :deep(.el-input__wrapper) {
  border-radius: 8px;
}

/* 移动端适配 */
@media screen and (max-width: 480px) {
  .page-header h1 {
    font-size: 22px;
  }
  
  .rating-badge {
    width: 50px;
    height: 50px;
    font-size: 20px;
  }
  
  .filter-controls {
    flex-wrap: nowrap;
    gap: 8px;
  }
  
  .date-selector {
    flex: 1;
  }
  
  .date-selector :deep(.el-input__wrapper) {
    height: 36px;
  }
  
  .reset-button {
    min-width: 60px;
    height: 36px;
    padding: 0 8px;
    font-size: 13px;
  }
  
  .reset-icon {
    margin-right: 4px;
  }
  
  .filter-pill, .status-pill {
    padding: 6px 12px;
    font-size: 13px;
  }
  
  .review-header {
    padding: 12px;
  }
  
  .review-content {
    padding: 12px;
  }
  
  .user-name {
    font-size: 15px;
  }
  
  .review-text {
    font-size: 15px;
  }
  
  .reply-button {
    padding: 8px 16px;
    font-size: 14px;
  }
}

/* 针对超小屏幕的适配 */
@media screen and (max-width: 320px) {
  .stats-overview {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
  
  .filter-pill, .status-pill {
    padding: 4px 10px;
    font-size: 12px;
  }
  
  .reset-button {
    min-width: 40px;
    padding: 0 4px;
  }
  
  .btn-text {
    display: none;
  }
  
  .reset-icon {
    margin-right: 0;
  }
}
</style> 