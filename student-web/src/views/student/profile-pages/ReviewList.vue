<template>
  <div class="review-list">
    <back-header title="历史评价" />
    
    <!-- 时间筛选器 -->
    <div class="filter-section">
      <div class="filter-row">
        <div class="quick-filters">
          <el-button 
            v-for="filter in quickTimeFilters" 
            :key="filter.value"
            :type="timeFilter === filter.value ? 'primary' : ''"
            :class="{ 'filter-active': timeFilter === filter.value }"
            size="small"
            @click="handleQuickTimeFilter(filter.value)"
          >
            {{ filter.label }}
          </el-button>
        </div>
      </div>
      <div class="custom-date-row" v-if="timeFilter === 'custom'">
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          format="YYYY-MM-DD"
          value-format="YYYY-MM-DD"
          @change="handleDateRangeChange"
          clearable
          size="small"
          style="width: 240px;"
        />
        <el-button 
          type="primary" 
          size="small" 
          @click="applyCustomDateFilter"
          :disabled="!dateRange || dateRange.length !== 2"
        >
          应用
        </el-button>
      </div>
    </div>

    <el-empty v-if="loading" description="加载中..." />
    <el-empty v-else-if="reviews.length === 0" description="暂无评价记录" />
    <div v-else class="review-items">
      <el-card 
        v-for="review in reviews" 
        :key="review.id" 
        class="review-card"
        shadow="hover"
      >
        <div class="review-info">
          <div class="order-info">
            <!-- 订单基本信息 -->
            <div class="order-header">
              <h4 class="order-title">订单 #{{ review.orderId }}</h4>
              <div class="order-amount" v-if="review.order && review.order.totalAmount">
                ¥{{ review.order.totalAmount.toFixed(2) }}
              </div>
            </div>
            
            <!-- 菜品列表 -->
            <div class="dishes-list">
              <div 
                v-for="(dish, index) in review.dishes" 
                :key="index" 
                class="dish-item"
              >
                <img 
                  :src="dish.image_url || '/src/assets/default-dish.png'" 
                  alt="菜品图片" 
                  class="dish-image"
                  @error="handleImageError"
                />
                <div class="dish-details">
                  <span class="dish-name">{{ dish.name }}</span>
                </div>
              </div>
            </div>
            
            <!-- 餐厅和窗口信息 -->
            <div class="location-info">
              <div class="restaurant-info" v-if="review.restaurant && review.restaurant.name">
                <i class="el-icon-office-building"></i>
                <span class="restaurant-name">{{ review.restaurant.name }}</span>
              </div>
              <div class="window-info" v-if="review.window && review.window.name">
                <i class="el-icon-shop"></i>
                <span class="window-name">{{ review.window.name }}</span>
              </div>
            </div>
          </div>
          
          <div class="rating-section">
            <div class="overall-rating">
              <el-rate 
                v-model="review.rating" 
                disabled 
                show-score 
                text-color="#ff9900"
                :max="5"
              />
              <span class="rating-text">{{ review.rating }}分</span>
            </div>
            
            <!-- 详细评分 -->
            <div class="detail-ratings" v-if="review.tasteRating || review.serviceRating || review.speedRating || review.environmentRating">
              <div class="rating-item" v-if="review.tasteRating">
                <span class="rating-label">口味:</span>
                <el-rate v-model="review.tasteRating" disabled size="small" :max="5" />
                <span class="rating-score">{{ review.tasteRating }}分</span>
              </div>
              <div class="rating-item" v-if="review.serviceRating">
                <span class="rating-label">服务:</span>
                <el-rate v-model="review.serviceRating" disabled size="small" :max="5" />
                <span class="rating-score">{{ review.serviceRating }}分</span>
              </div>
              <div class="rating-item" v-if="review.speedRating">
                <span class="rating-label">速度:</span>
                <el-rate v-model="review.speedRating" disabled size="small" :max="5" />
                <span class="rating-score">{{ review.speedRating }}分</span>
              </div>
              <div class="rating-item" v-if="review.environmentRating">
                <span class="rating-label">环境:</span>
                <el-rate v-model="review.environmentRating" disabled size="small" :max="5" />
                <span class="rating-score">{{ review.environmentRating }}分</span>
              </div>
            </div>
          </div>
        </div>
        
        <!-- 评价内容 -->
        <div class="review-content" v-if="review.content">
          <p>{{ review.content }}</p>
        </div>
        
        <!-- 评价图片 -->
        <div class="review-images" v-if="review.images && review.images.length > 0">
          <el-image
            v-for="(image, index) in review.images"
            :key="index"
            :src="image"
            :preview-src-list="review.images"
            :initial-index="index"
            fit="cover"
            class="review-image"
            @error="handleImageError"
          />
        </div>
        
        <!-- 回复区域 -->
        <div class="replies-section" v-if="review.hasMerchantReply || review.hasAdminReply">
          <!-- 商家回复 -->
          <div class="reply-item merchant-reply" v-if="review.hasMerchantReply && review.merchantReply">
            <div class="reply-header">
              <div class="reply-avatar">
                <i class="el-icon-user-solid"></i>
              </div>
              <div class="reply-info">
                <span class="reply-user-name">{{ review.merchantReplyUserName || '窗口工作人员' }}</span>
                <span class="reply-tag merchant-tag">商家回复</span>
              </div>
              <span class="reply-time">{{ formatTime(review.merchantReplyTime) }}</span>
            </div>
            <div class="reply-content">
              {{ review.merchantReply }}
            </div>
          </div>
          
          <!-- 管理员回复 -->
          <div class="reply-item admin-reply" v-if="review.hasAdminReply && review.adminReply">
            <div class="reply-header">
              <div class="reply-avatar admin-avatar">
                <i class="el-icon-star-on"></i>
              </div>
              <div class="reply-info">
                <span class="reply-user-name">{{ review.adminReplyUserName || '系统管理员' }}</span>
                <span class="reply-tag admin-tag">官方回复</span>
              </div>
              <span class="reply-time">{{ formatTime(review.adminReplyTime) }}</span>
            </div>
            <div class="reply-content">
              {{ review.adminReply }}
            </div>
          </div>
        </div>
        
        <!-- 评价时间和其他信息 -->
        <div class="review-footer">
          <span class="review-time">{{ formatTime(review.createdAt) }}</span>
          <span v-if="review.isAnonymous" class="anonymous-tag">匿名评价</span>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, Star, Picture, Calendar } from '@element-plus/icons-vue'
import { getUserReviews, deleteReview } from '@/api/review'
import { formatDate } from '@/utils/date'
import BackHeader from '../components/BackHeader.vue'

export default {
  name: 'ReviewList',
  components: {
    ArrowLeft,
    Star,
    Picture,
    Calendar,
    BackHeader
  },
  setup() {
    const reviews = ref([])
    const loading = ref(true)
    const sortBy = ref('latest')
    
    // 分页状态
    const pagination = ref({
      current: 1,
      pageSize: 10,
      total: 0
    })
    
    // 时间筛选相关状态
    const timeFilter = ref('all')
    const dateRange = ref([])

    // 快捷时间筛选选项
    const quickTimeFilters = ref([
      { label: '全部', value: 'all' },
      { label: '今天', value: 'today' },
      { label: '最近7天', value: 'week' },
      { label: '最近30天', value: 'month' },
      { label: '自定义', value: 'custom' }
    ])

    // 时间筛选映射
    const timeFilterMap = {
      today: 0,
      week: 7,
      month: 30
    }

    // 获取时间筛选参数
    const getTimeFilterParams = () => {
      const now = new Date()
      let startDate = null
      let endDate = null

      switch (timeFilter.value) {
        case 'today':
          // 今天的开始时间和结束时间
          const today = new Date(now.getFullYear(), now.getMonth(), now.getDate())
          startDate = today.toISOString().split('T')[0]
          endDate = today.toISOString().split('T')[0]
          break
        case 'week':
          // 最近7天
          const weekAgo = new Date(now.getTime() - 6 * 24 * 60 * 60 * 1000) // 包含今天，所以是6天前
          startDate = weekAgo.toISOString().split('T')[0]
          endDate = now.toISOString().split('T')[0]
          break
        case 'month':
          // 最近30天
          const monthAgo = new Date(now.getTime() - 29 * 24 * 60 * 60 * 1000) // 包含今天，所以是29天前
          startDate = monthAgo.toISOString().split('T')[0]
          endDate = now.toISOString().split('T')[0]
          break
        case 'custom':
          if (dateRange.value && dateRange.value.length === 2) {
            startDate = dateRange.value[0]
            endDate = dateRange.value[1]
          }
          break
      }

      return { startDate, endDate }
    }

    // 获取用户评价列表
    const fetchReviews = async () => {
      loading.value = true
      try {
        console.log('🔍 开始获取评价列表...')
        
        const params = {
          page: pagination.value.current,
          size: pagination.value.pageSize
        }
        
        // 添加时间筛选参数
        if (timeFilter.value !== 'all') {
          const { startDate, endDate } = getTimeFilterParams()
          if (startDate && endDate) {
            params.startDate = startDate
            params.endDate = endDate
          }
        }
        
        console.log('📤 请求参数:', params)
        
        const response = await getUserReviews(params)
        console.log('📥 原始响应数据:', response)
        
        if (response.code === 200) {
          const rawReviews = response.data?.data || []
          console.log('📝 原始评价数组:', rawReviews)
          
          // 处理评价数据
          const processedReviews = rawReviews.map((review, index) => {
            console.log(`处理第${index + 1}条评价:`, {
              id: review.id,
              orderId: review.orderId,
              原始dishNames: review.dishNames,
              原始dishImages: review.dishImages,
              原始windowName: review.windowName, 
              原始restaurantName: review.restaurantName,
              orderTotalAmount: review.orderTotalAmount
            })
            
            // 处理订单中的菜品列表
            let dishes = []
            if (review.dishNames && review.dishNames.trim()) {
              const dishNameArray = review.dishNames.split('|').filter(name => name.trim())
              const dishImageArray = review.dishImages ? review.dishImages.split('|').filter(img => img.trim()) : []
              
              dishes = dishNameArray.map((name, idx) => ({
                name: name.trim(),
                image_url: dishImageArray[idx] ? dishImageArray[idx].trim() : ''
              }))
            }
            
            // 如果没有聚合的菜品信息，回退到单个菜品（兼容旧数据）
            if (dishes.length === 0) {
              dishes = [{
                name: review.dishName || '未知菜品',
                image_url: review.dishImage || ''
              }]
            }
            
            console.log(`🍽️ 订单菜品处理结果:`, {
              订单ID: review.orderId,
              菜品数量: dishes.length,
              菜品列表: dishes.map(d => d.name)
            })
            
            // 处理图片数据
            let imageList = []
            if (review.images) {
              try {
                if (typeof review.images === 'string') {
                  // 如果是JSON字符串，解析它
                  if (review.images.startsWith('[') && review.images.endsWith(']')) {
                    imageList = JSON.parse(review.images)
                  } else if (review.images.trim()) {
                    // 如果是单个URL字符串
                    imageList = [review.images.trim()]
                  }
                } else if (Array.isArray(review.images)) {
                  // 如果已经是数组
                  imageList = review.images
                }
              } catch (e) {
                console.warn('图片数据解析失败:', e, review.images)
                imageList = []
              }
            }
            
            // 构建符合模板期望的数据结构
            const processedReview = {
              id: review.id,
              orderId: review.orderId,
              content: review.content || '',
              rating: Number(review.rating) || 0,
              tasteRating: Number(review.tasteRating) || 0,
              serviceRating: Number(review.serviceRating) || 0,
              speedRating: Number(review.speedRating) || 0,
              environmentRating: Number(review.environmentRating) || 0,
              images: imageList,
              tags: review.tags || '[]',
              isAnonymous: review.isAnonymous || false,
              createdAt: review.createdAt,
              
              // 订单信息
              order: {
                id: review.orderId,
                totalAmount: review.orderTotalAmount || 0
              },
              
              // 菜品列表（支持多菜品）
              dishes: dishes,
              
              // 餐厅信息 - 分开处理
              restaurant: {
                name: review.restaurantName || ''
              },
              
              // 窗口信息 - 分开处理  
              window: {
                name: review.windowName || ''
              },
              
              // 回复信息
              hasMerchantReply: Boolean(review.hasMerchantReply),
              merchantReply: review.merchantReply || '',
              merchantReplyTime: review.merchantReplyTime || '',
              merchantReplyUserName: review.merchantReplyUserName || '',
              
              hasAdminReply: Boolean(review.hasAdminReply),
              adminReply: review.adminReply || '',
              adminReplyTime: review.adminReplyTime || '',
              adminReplyUserName: review.adminReplyUserName || '',
              
              // 兼容字段（为了不破坏现有模板）
              dish: dishes[0] || { name: '未知菜品', image_url: '' },
              
              // 保留原始字段以便调试
              dishName: review.dishName,
              dishNames: review.dishNames,
              dishImages: review.dishImages,
              windowName: review.windowName,
              restaurantName: review.restaurantName,
              dishImage: review.dishImage
            }
            
            console.log(`✅ 第${index + 1}条评价处理完成:`, {
              订单ID: processedReview.orderId,
              主菜品名称: processedReview.dish.name,
              菜品总数: processedReview.dishes.length,
              餐厅名称: processedReview.restaurant.name,
              窗口名称: processedReview.window.name,
              订单金额: processedReview.order.totalAmount,
              图片数量: processedReview.images.length
            })
            
            return processedReview
          })
          
          reviews.value = processedReviews
          pagination.value.total = response.data?.total || 0
          
          console.log('🎉 评价列表处理完成:', {
            总数: reviews.value.length,
            分页总数: pagination.value.total
          })
        } else {
          throw new Error(response.message || '获取评价列表失败')
        }
      } catch (error) {
        console.error('获取评价列表失败:', error)
        ElMessage.error('获取评价列表失败：' + error.message)
      } finally {
        loading.value = false
      }
    }

    // 快捷时间筛选处理
    const handleQuickTimeFilter = (filterValue) => {
      timeFilter.value = filterValue
      if (filterValue !== 'custom') {
        dateRange.value = []
        fetchReviews()
      }
    }

    // 日期范围变化处理
    const handleDateRangeChange = (dates) => {
      dateRange.value = dates
      // 自动应用筛选，无需点击应用按钮
      if (dates && dates.length === 2) {
        fetchReviews()
      }
    }

    // 应用自定义日期筛选
    const applyCustomDateFilter = () => {
      if (!dateRange.value || dateRange.value.length !== 2) {
        ElMessage.warning('请选择完整的日期范围')
        return
      }
      fetchReviews()
    }

    // 删除评价
    const handleDeleteReview = async (reviewId) => {
      try {
        await ElMessageBox.confirm(
          '确定要删除这条评价吗？删除后无法恢复。',
          '确认删除',
          {
            confirmButtonText: '确定删除',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )

        const response = await deleteReview(reviewId)
        if (response.code === 200) {
          reviews.value = reviews.value.filter(review => review.id !== reviewId)
          ElMessage.success('评价已删除')
        } else {
          throw new Error(response.message || '删除评价失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除评价失败:', error)
          ElMessage.error(error.message || '删除评价失败')
        }
      }
    }

    // 监听排序变化
    const handleSortChange = () => {
      fetchReviews()
    }

    // 处理图片加载错误
    const handleImageError = (event) => {
      event.target.src = '/src/assets/default-dish.png'
    }

    // 格式化时间
    const formatTime = (timeStr) => {
      if (!timeStr) return '未知时间'
      try {
        const date = new Date(timeStr)
        const now = new Date()
        const diff = now - date
        const daysDiff = Math.floor(diff / (1000 * 60 * 60 * 24))
        
        if (daysDiff === 0) {
          return '今天 ' + date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
        } else if (daysDiff === 1) {
          return '昨天 ' + date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
        } else if (daysDiff < 7) {
          return `${daysDiff}天前`
        } else {
          return date.toLocaleDateString('zh-CN') + ' ' + date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
        }
      } catch (e) {
        return timeStr
      }
    }

    onMounted(() => {
      fetchReviews()
    })

    return {
      reviews,
      loading,
      sortBy,
      pagination,
      timeFilter,
      dateRange,
      quickTimeFilters,
      handleDeleteReview,
      handleSortChange,
      handleQuickTimeFilter,
      handleDateRangeChange,
      applyCustomDateFilter,
      handleImageError,
      formatTime
    }
  }
}
</script>

<style scoped>
.review-list {
  padding: 12px;
  background-color: #f9fafc;
  min-height: 100vh;
}

/* 筛选器样式 */
.filter-section {
  background: white;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  border: 1px solid #f0f0f0;
}

.filter-row {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.filter-row:last-child {
  margin-bottom: 0;
}

.quick-filters {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.quick-filters .el-button {
  border-radius: 20px;
  padding: 6px 16px;
  font-size: 13px;
  font-weight: 500;
  transition: all 0.3s ease;
  border: 1px solid #e4e7ed;
  background: #ffffff;
  color: #606266;
}

.quick-filters .el-button:hover {
  background: #f5f7fa;
  border-color: #409eff;
  color: #409eff;
}

.quick-filters .el-button.is-type-primary,
.quick-filters .el-button.filter-active {
  background: #409eff;
  border-color: #409eff;
  color: #ffffff;
  box-shadow: 0 2px 4px rgba(64, 158, 255, 0.3);
}

.custom-date-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
}

.custom-date-row .el-button {
  border-radius: 6px;
  padding: 7px 15px;
}

.review-items {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.review-card {
  border-radius: 12px;
  overflow: hidden;
  transition: all 0.3s ease;
  border: none;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.review-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
}

.review-info {
  display: flex;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f0f0;
}

.order-info {
  flex: 1;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid #f0f0f0;
}

.order-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.order-amount {
  background: linear-gradient(135deg, #67c23a, #85ce61);
  color: white;
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 13px;
  font-weight: 500;
  box-shadow: 0 2px 4px rgba(103, 194, 58, 0.3);
}

.dishes-list {
  display: flex;
  gap: 12px;
  margin-bottom: 12px;
  flex-wrap: wrap;
}

.dish-item {
  display: flex;
  align-items: center;
  background-color: #fafafa;
  padding: 8px;
  border-radius: 8px;
  border: 1px solid #e4e7ed;
  transition: all 0.3s ease;
  min-width: 120px;
}

.dish-item:hover {
  background-color: #f5f7fa;
  border-color: #c0c4cc;
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.dish-image {
  width: 40px;
  height: 40px;
  border-radius: 6px;
  margin-right: 8px;
  object-fit: cover;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.dish-details .dish-name {
  font-size: 14px;
  font-weight: 500;
  color: #606266;
  margin: 0;
  line-height: 1.4;
}

.location-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
  margin-top: 8px;
}

.restaurant-info, .window-info {
  display: flex;
  align-items: center;
  background-color: #f5f7fa;
  padding: 4px 10px;
  border-radius: 12px;
  width: fit-content;
  margin-bottom: 4px;
}

.restaurant-info i, .window-info i {
  color: #909399;
  margin-right: 4px;
  font-size: 14px;
}

.restaurant-name, .window-name {
  color: #606266;
  font-size: 13px;
  font-weight: 500;
}

.restaurant-info {
  background-color: #e6f7ff;
  border: 1px solid #91d5ff;
}

.window-info {
  background-color: #f6ffed;
  border: 1px solid #b7eb8f;
}

.rating-section {
  text-align: right;
  min-width: 100px;
}

.overall-rating {
  margin-bottom: 8px;
}

.rating-text {
  display: block;
  color: #909399;
  font-size: 13px;
  margin-top: 8px;
}

.detail-ratings {
  margin-top: 8px;
}

.rating-item {
  margin-bottom: 4px;
}

.rating-label {
  color: #909399;
  font-size: 14px;
  font-weight: 500;
  margin-right: 8px;
}

.rating-score {
  color: #606266;
  font-size: 14px;
}

.review-content {
  margin: 16px 0;
  padding: 0 4px;
}

.review-content p {
  margin: 0 0 12px;
  font-size: 15px;
  line-height: 1.6;
  color: #606266;
}

.review-images {
  display: flex;
  gap: 8px;
  margin-top: 12px;
  flex-wrap: wrap;
}

.review-image {
  width: 90px;
  height: 90px;
  border-radius: 8px;
  object-fit: cover;
  transition: all 0.3s;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.review-image:hover {
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.review-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 12px;
}

.review-time {
  color: #909399;
  font-size: 13px;
}

.anonymous-tag {
  color: #909399;
  font-size: 13px;
  background-color: #f5f7fa;
  padding: 4px 10px;
  border-radius: 12px;
}

:deep(.el-rate__icon) {
  margin-right: 4px;
  font-size: 18px;
}

:deep(.el-empty) {
  padding: 40px 0;
  background: white;
  border-radius: 12px;
  margin: 16px 0;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

/* 移动端适配 */
@media screen and (max-width: 768px) {
  .review-list {
    padding: 8px;
  }
  
  .filter-section {
    padding: 12px;
  }
  
  .quick-filters {
    gap: 6px;
  }
  
  .quick-filters .el-button {
    font-size: 12px;
    padding: 6px 12px;
  }
  
  .custom-date-row {
    flex-direction: column;
    align-items: stretch;
    gap: 8px;
  }
  
  .dish-image {
    width: 60px;
    height: 60px;
    margin-right: 12px;
  }
  
  .dish-details .dish-name {
    font-size: 16px;
    margin-bottom: 4px;
  }
  
  .window-name {
    font-size: 12px;
    padding: 2px 8px;
  }
  
  .rating-section {
    min-width: 80px;
  }
  
  .review-content p {
    font-size: 14px;
  }
  
  .review-image {
    width: 80px;
    height: 80px;
  }
}

/* 动画效果 */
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

.review-card {
  animation: fadeIn 0.5s ease-out;
}

/* 回复区域样式 */
.replies-section {
  margin-top: 16px;
  border-top: 1px solid #f0f0f0;
  padding-top: 16px;
}

.reply-item {
  background-color: #fafbfc;
  border-radius: 8px;
  padding: 12px;
  margin-bottom: 8px;
  border-left: 3px solid #e6f7ff;
  transition: all 0.3s ease;
}

.reply-item:hover {
  background-color: #f5f7fa;
  transform: translateX(2px);
}

.reply-item:last-child {
  margin-bottom: 0;
}

.merchant-reply {
  border-left-color: #52c41a;
  background-color: #f6ffed;
}

.admin-reply {
  border-left-color: #722ed1;
  background-color: #f9f0ff;
}

.reply-header {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
  gap: 8px;
}

.reply-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: linear-gradient(135deg, #52c41a, #73d13d);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 14px;
  box-shadow: 0 2px 4px rgba(82, 196, 26, 0.3);
}

.admin-avatar {
  background: linear-gradient(135deg, #722ed1, #9254de);
  box-shadow: 0 2px 4px rgba(114, 46, 209, 0.3);
}

.reply-info {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 8px;
}

.reply-user-name {
  font-weight: 600;
  color: #262626;
  font-size: 14px;
}

.reply-tag {
  font-size: 11px;
  padding: 2px 6px;
  border-radius: 10px;
  font-weight: 500;
}

.merchant-tag {
  background-color: #52c41a;
  color: white;
}

.admin-tag {
  background-color: #722ed1;
  color: white;
}

.reply-time {
  color: #8c8c8c;
  font-size: 12px;
  white-space: nowrap;
}

.reply-content {
  color: #595959;
  font-size: 14px;
  line-height: 1.5;
  padding: 8px 12px;
  background-color: rgba(255, 255, 255, 0.8);
  border-radius: 6px;
  border: 1px solid #f0f0f0;
}
</style>