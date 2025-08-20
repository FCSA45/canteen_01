<template>
  <div class="review-list">
    <!-- 筛选条件 -->
    <div class="filter-panel">
      <el-row :gutter="16">
        <el-col :span="6">
          <el-select
            v-model="filters.restaurantId"
            placeholder="选择餐厅"
            clearable
            @change="handleRestaurantChange">
            <el-option label="全部餐厅" value=""></el-option>
            <el-option
              v-for="restaurant in restaurants"
              :key="restaurant.id"
              :label="restaurant.name"
              :value="restaurant.id">
            </el-option>
          </el-select>
        </el-col>
        
        <el-col :span="6">
          <el-select
            v-model="filters.floorId"
            placeholder="选择楼层"
            clearable
            @change="handleFloorChange"
            :disabled="!filters.restaurantId">
            <el-option label="全部楼层" value=""></el-option>
            <el-option
              v-for="floor in filteredFloors"
              :key="floor.id"
              :label="floor.name"
              :value="floor.id">
            </el-option>
          </el-select>
        </el-col>
        
        <el-col :span="6">
          <el-select
            v-model="filters.windowId"
            placeholder="选择窗口"
            clearable
            @change="handleFilterChange"
            :disabled="!filters.floorId">
            <el-option label="全部窗口" value=""></el-option>
            <el-option
              v-for="window in filteredWindows"
              :key="window.id"
              :label="window.name"
              :value="window.id">
            </el-option>
          </el-select>
        </el-col>
        
        <el-col :span="6">
          <el-select
            v-model="filters.rating"
            placeholder="评分筛选"
            clearable
            @change="handleFilterChange">
            <el-option label="全部评分" value=""></el-option>
            <el-option label="5星好评" value="5"></el-option>
            <el-option label="4星及以上" value="4"></el-option>
            <el-option label="3星及以上" value="3"></el-option>
            <el-option label="2星及以上" value="2"></el-option>
            <el-option label="1星差评" value="1"></el-option>
          </el-select>
        </el-col>
        
        <el-col :span="6">
          <el-select
            v-model="filters.status"
            placeholder="状态筛选"
            clearable
            @change="handleFilterChange">
            <el-option label="全部状态" value=""></el-option>
            <el-option label="正常显示" value="normal"></el-option>
            <el-option label="已隐藏" value="hidden"></el-option>
          </el-select>
        </el-col>
      </el-row>
      
      <el-row :gutter="16" style="margin-top: 16px;">
        <el-col :span="8">
          <el-date-picker
            v-model="filters.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            @change="handleFilterChange">
          </el-date-picker>
        </el-col>
        
        <el-col :span="8">
          <el-input
            v-model="filters.keyword"
            placeholder="搜索评价内容或用户"
            clearable
            @change="handleFilterChange">
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </el-col>
        
        <el-col :span="8" class="filter-actions">
          <el-button type="primary" @click="loadReviews">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="resetFilters">
            <el-icon><RefreshLeft /></el-icon>
            重置
          </el-button>
          <el-button type="success" @click="exportReviews">
            <el-icon><Download /></el-icon>
            导出
          </el-button>
          <!-- 临时调试按钮 -->
          <el-button type="warning" @click="debugAPI" style="margin-left: 8px;">
            调试API
          </el-button>
        </el-col>
      </el-row>
    </div>

    <!-- 评价列表 -->
    <div class="reviews-table">
      <el-table
        v-loading="loading"
        :data="reviews"
        stripe
        @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="50"></el-table-column>
        
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        
        <el-table-column label="用户信息" width="120">
          <template #default="{ row }">
            <div class="user-info">
              <div class="username">{{ row.real_name || row.username || '匿名用户' }}</div>
              <div class="user-type">{{ getUserTypeText(row.user_type) }}</div>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column label="餐厅/窗口" width="150">
          <template #default="{ row }">
            <div class="location-info">
              <div class="restaurant">{{ row.restaurant_name }}</div>
              <div class="window">{{ row.window_name }}</div>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column label="评分" width="100" align="center">
          <template #default="{ row }">
            <el-rate
              v-model="row.rating"
              disabled
              show-score
              text-color="#ff9900"
              score-template="{value}分">
            </el-rate>
          </template>
        </el-table-column>
        
        <el-table-column label="评价内容" min-width="300">
          <template #default="{ row }">
            <div class="review-content">
              <p class="content-text">{{ row.content }}</p>
              <div v-if="row.images && row.images.length" class="review-images">
                <el-image
                  v-for="(image, index) in row.images.slice(0, 3)"
                  :key="index"
                  :src="image"
                  fit="cover"
                  class="review-image"
                  :preview-src-list="row.images"
                  :initial-index="index">
                </el-image>
                <span v-if="row.images.length > 3" class="more-images">+{{ row.images.length - 3 }}</span>
              </div>
              <div v-if="row.tags && row.tags.length" class="review-tags">
                <el-tag
                  v-for="tag in row.tags"
                  :key="tag"
                  size="small"
                  type="info">
                  {{ tag }}
                </el-tag>
              </div>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column label="回复状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.reply_count > 0 ? 'success' : 'info'">
              {{ row.reply_count > 0 ? '已回复' : '未回复' }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="created_at" label="评价时间" width="180"></el-table-column>
        
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              size="small"
              @click="openReplyDialog(row)">
              回复
            </el-button>
            <el-button
              v-if="row.status === 'normal'"
              type="warning"
              size="small"
              @click="hideReview(row)">
              隐藏
            </el-button>
            <el-button
              v-else
              type="success"
              size="small"
              @click="showReview(row)">
              显示
            </el-button>
            <el-button
              type="info"
              size="small"
              @click="viewDetail(row)">
              详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange">
        </el-pagination>
      </div>
    </div>

    <!-- 批量操作 -->
    <div v-if="selectedReviews.length" class="batch-actions">
      <el-alert
        :title="`已选择 ${selectedReviews.length} 条评价`"
        type="info"
        show-icon
        :closable="false">
        <template #default>
          <el-button type="warning" size="small" @click="batchHideReviews">
            批量隐藏
          </el-button>
          <el-button type="success" size="small" @click="batchShowReviews">
            批量显示
          </el-button>
          <el-button type="primary" size="small" @click="batchExportReviews">
            批量导出
          </el-button>
        </template>
      </el-alert>
    </div>

    <!-- 回复对话框 -->
    <el-dialog
      v-model="replyDialog.visible"
      title="回复评价"
      width="600px"
      :before-close="handleCloseReplyDialog">
      <div v-if="replyDialog.review" class="reply-dialog-content">
        <!-- 评价信息 -->
        <div class="original-review">
          <h4>原评价内容</h4>
          <div class="review-info">
            <p><strong>用户：</strong>{{ replyDialog.review.username || '匿名用户' }}</p>
            <p><strong>评分：</strong>
              <el-rate v-model="replyDialog.review.rating" disabled show-score></el-rate>
            </p>
            <p><strong>内容：</strong>{{ replyDialog.review.content }}</p>
            <p><strong>时间：</strong>{{ replyDialog.review.created_at }}</p>
          </div>
        </div>

        <!-- 回复表单 -->
        <el-form :model="replyForm" :rules="replyRules" ref="replyFormRef" label-width="80px">
          <el-form-item label="回复内容" prop="content">
            <el-input
              v-model="replyForm.content"
              type="textarea"
              :rows="4"
              placeholder="请输入回复内容..."
              maxlength="500"
              show-word-limit>
            </el-input>
          </el-form-item>
        </el-form>

        <!-- 历史回复 -->
        <div v-if="replyDialog.replies && replyDialog.replies.length" class="reply-history">
          <h4>历史回复</h4>
          <div
            v-for="reply in replyDialog.replies"
            :key="reply.id"
            class="reply-item">
            <div class="reply-header">
              <span class="replier">{{ reply.replier_name }}</span>
              <span class="reply-time">{{ reply.created_at }}</span>
            </div>
            <div class="reply-content">{{ reply.content }}</div>
          </div>
        </div>
      </div>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="replyDialog.visible = false">取消</el-button>
          <el-button
            type="primary"
            :loading="replySubmitting"
            @click="submitReply">
            发送回复
          </el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog
      v-model="detailDialog.visible"
      title="评价详情"
      width="800px">
      <ReviewDetail
        v-if="detailDialog.visible && detailDialog.review"
        :review="detailDialog.review"
        @refresh="loadReviews" />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, inject } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, RefreshLeft, Download } from '@element-plus/icons-vue'
import ReviewDetail from './ReviewDetail.vue'
import { reviewAPI } from '@/api/review'
import { restaurantAPI } from '@/api/restaurant'
import { windowAPI } from '@/api/window'

// 响应式数据
const loading = ref(false)
const reviews = ref([])
const restaurants = ref([])
const floors = ref([])
const windows = ref([])
const selectedReviews = ref([])

// 筛选条件
const filters = ref({
  restaurantId: '',
  floorId: '',
  windowId: '',
  rating: '',
  status: '',
  dateRange: [],
  keyword: ''
})

// 分页
const pagination = ref({
  page: 1,
  size: 20,
  total: 0
})

// 回复对话框
const replyDialog = ref({
  visible: false,
  review: null,
  replies: []
})

const replyForm = ref({
  content: ''
})

const replyRules = {
  content: [
    { required: true, message: '请输入回复内容', trigger: 'blur' },
    { min: 1, max: 500, message: '回复内容长度在 1 到 500 个字符', trigger: 'blur' }
  ]
}

const replyFormRef = ref(null)
const replySubmitting = ref(false)

// 详情对话框
const detailDialog = ref({
  visible: false,
  review: null
})

// 计算属性
const filteredWindows = computed(() => {
  if (!filters.value.floorId) {
    console.log('🪟 未选择楼层，返回空窗口列表')
    return []
  }
  const filtered = windows.value.filter(window => {
    const windowFloorId = window.floor_id || window.floorId
    return windowFloorId == filters.value.floorId
  })
  console.log(`🪟 楼层${filters.value.floorId}的窗口:`, filtered.length, '个')
  return filtered
})

const filteredFloors = computed(() => {
  if (!filters.value.restaurantId) {
    console.log('🏢 未选择餐厅，返回空楼层列表')
    return []
  }
  const filtered = floors.value.filter(floor => {
    const floorRestaurantId = floor.restaurant_id || floor.restaurantId
    return floorRestaurantId == filters.value.restaurantId
  })
  console.log(`🏢 餐厅${filters.value.restaurantId}的楼层:`, filtered.length, '个')
  return filtered
})

// 方法
const loadReviews = async () => {
  loading.value = true
  try {
    // 确保分页参数有效性
    if (pagination.value.page < 1) pagination.value.page = 1
    if (pagination.value.size < 1) pagination.value.size = 20
    
    const params = {
      current: pagination.value.page,  // 后端使用current参数
      size: pagination.value.size,
      // 修正参数名映射，确保与后端XML中的参数名匹配
      restaurantId: filters.value.restaurantId || undefined,
      windowId: filters.value.windowId || undefined,
      rating: filters.value.rating || undefined,
      status: filters.value.status || undefined,
      keyword: filters.value.keyword || undefined,
      dateStart: filters.value.dateRange?.[0] || undefined,
      dateEnd: filters.value.dateRange?.[1] || undefined
    }
    
    // 清理undefined值
    Object.keys(params).forEach(key => {
      if (params[key] === undefined) {
        delete params[key]
      }
    })
    
    // 安全的console输出
    if (import.meta.env.MODE === 'development') {
      try {
        console.log('📄 加载评价列表，参数:', params)
      } catch (e) { /* 忽略console错误 */ }
    }
    
    const response = await reviewAPI.getReviews(params)
    
    if (response && response.data) {
      // 处理后端分页数据结构
      const pageData = response.data
      let reviewsData = []
      let totalCount = 0
      
      // 适配不同的分页数据结构
      if (pageData.records) {
        // MyBatis-Plus分页结构
        reviewsData = pageData.records
        totalCount = pageData.total || 0
      } else if (Array.isArray(pageData)) {
        // 简单数组结构
        reviewsData = pageData
        totalCount = pageData.length
      } else if (pageData.list) {
        // 自定义分页结构
        reviewsData = pageData.list
        totalCount = pageData.total || 0
      } else {
        reviewsData = []
        totalCount = 0
      }
      
      // 预处理评价数据，解析JSON字段
      const processedReviews = reviewsData.map(review => {
        // 处理标签数据
        if (review.tags) {
          try {
            if (typeof review.tags === 'string') {
              review.tags = JSON.parse(review.tags)
            }
            // 确保tags是数组
            if (!Array.isArray(review.tags)) {
              review.tags = []
            }
          } catch (error) {
            console.warn('解析评价标签失败:', error, 'tags:', review.tags)
            review.tags = []
          }
        } else {
          review.tags = []
        }
        
        // 处理图片数据
        if (review.images) {
          try {
            if (typeof review.images === 'string') {
              review.images = JSON.parse(review.images)
            }
            // 确保images是数组
            if (!Array.isArray(review.images)) {
              review.images = []
            }
          } catch (error) {
            console.warn('解析评价图片失败:', error, 'images:', review.images)
            review.images = []
          }
        } else {
          review.images = []
        }
        
        return review
      })
      
      reviews.value = processedReviews
      pagination.value.total = totalCount
      
      // 安全的console输出
      if (import.meta.env.MODE === 'development') {
        try {
          console.log('📄 评价列表加载成功:', {
            records: reviews.value.length,
            total: pagination.value.total,
            page: pagination.value.page,
            size: pagination.value.size
          })
        } catch (e) { /* 忽略console错误 */ }
      }
      
      // 修复分页边界问题：如果当前页超出范围，自动跳转到最后一页
      const maxPage = Math.max(1, Math.ceil(pagination.value.total / pagination.value.size))
      if (pagination.value.page > maxPage && pagination.value.total > 0 && maxPage > 0) {
        if (import.meta.env.MODE === 'development') {
          try {
            console.log('📄 当前页超出范围，跳转到最后一页:', maxPage)
          } catch (e) { /* 忽略console错误 */ }
        }
        pagination.value.page = maxPage
        // 重新加载正确页码的数据
        setTimeout(() => loadReviews(), 100)
        return
      }
    } else {
      if (import.meta.env.MODE === 'development') {
        try {
          console.warn('📄 评价列表响应数据格式异常:', response)
        } catch (e) { /* 忽略console错误 */ }
      }
      reviews.value = []
      pagination.value.total = 0
    }
    
  } catch (error) {
    if (import.meta.env.MODE === 'development') {
      try {
        console.error('📄 加载评价数据失败:', error)
      } catch (e) { /* 忽略console错误 */ }
    }
    
    // 简化错误处理，避免过多的分支判断
    if (error.isNetworkError) {
      ElMessage.error('网络连接失败，请检查网络连接')
    } else if (error.response?.status === 404) {
      ElMessage.warning('未找到评价数据')
    } else if (error.response?.status === 500) {
      ElMessage.error('服务器错误，请稍后重试')
    } else {
      ElMessage.error('加载评价数据失败，请稍后重试')
    }
    
    // 重置数据
    reviews.value = []
    pagination.value.total = 0
  } finally {
    loading.value = false
  }
}

const loadRestaurants = async () => {
  try {
    console.log('🏪 加载餐厅列表...')
    const response = await restaurantAPI.getRestaurantList()
    restaurants.value = response.data || []
    console.log('🏪 餐厅列表加载成功:', restaurants.value.length)
  } catch (error) {
    console.error('🏪 加载餐厅数据失败:', error)
    restaurants.value = []
    // 只在非网络错误时显示提示，避免过多错误信息
    if (!error.isNetworkError) {
      ElMessage.warning('加载餐厅列表失败，筛选功能可能受影响')
    }
  }
}

const loadFloors = async () => {
  try {
    console.log('🏢 加载楼层列表...')
    const response = await restaurantAPI.getFloorList()
    if (response && response.data) {
      // 确保楼层数据包含正确的字段映射
      floors.value = response.data.map(floor => ({
        ...floor,
        // 确保字段名一致性
        restaurant_id: floor.restaurantId || floor.restaurant_id,
        id: floor.id
      }))
      console.log('🏢 楼层列表加载成功:', floors.value.length)
      
      // 验证楼层数据的餐厅关联
      if (import.meta.env.MODE === 'development') {
        const restaurantIds = [...new Set(floors.value.map(f => f.restaurant_id).filter(Boolean))]
        console.log('🏢 楼层关联的餐厅ID:', restaurantIds)
      }
    } else {
      floors.value = []
      console.warn('🏢 楼层数据响应格式异常:', response)
    }
  } catch (error) {
    console.error('🏢 加载楼层数据失败:', error)
    floors.value = []
    // 只在非网络错误时显示提示，避免过多错误信息
    if (!error.isNetworkError) {
      ElMessage.warning('加载楼层列表失败，筛选功能可能受影响')
    }
  }
}

const loadWindows = async () => {
  try {
    console.log('🪟 加载窗口列表...')
    const response = await windowAPI.getWindowList()
    if (response && response.data) {
      // 确保窗口数据包含正确的字段映射
      windows.value = response.data.map(window => ({
        ...window,
        // 确保字段名一致性
        floor_id: window.floorId || window.floor_id,
        restaurant_id: window.restaurantId || window.restaurant_id,
        id: window.id
      }))
      console.log('🪟 窗口列表加载成功:', windows.value.length)
      
      // 验证窗口数据的楼层关联
      if (import.meta.env.MODE === 'development') {
        const floorIds = [...new Set(windows.value.map(w => w.floor_id).filter(Boolean))]
        console.log('🪟 窗口关联的楼层ID:', floorIds)
      }
    } else {
      windows.value = []
      console.warn('🪟 窗口数据响应格式异常:', response)
    }
  } catch (error) {
    console.error('🪟 加载窗口数据失败:', error)
    windows.value = []
    // 只在非网络错误时显示提示，避免过多错误信息
    if (!error.isNetworkError) {
      ElMessage.warning('加载窗口列表失败，筛选功能可能受影响')
    }
  }
}

const handleFilterChange = () => {
  console.log('🔍 筛选条件变更:', filters.value)
  pagination.value.page = 1 // 重置到第一页
  loadReviews()
}

const resetFilters = () => {
  console.log('🔄 重置筛选条件')
  filters.value = {
    restaurantId: '',
    floorId: '',
    windowId: '',
    rating: '',
    status: '',
    dateRange: [],
    keyword: ''
  }
  pagination.value.page = 1
  loadReviews()
}

const handleSelectionChange = (selection) => {
  selectedReviews.value = selection
  console.log('✅ 选择项变更:', selection.length)
}

const handlePageChange = (page) => {
  console.log('📄 页码变更:', page)
  if (page < 1) {
    console.warn('页码无效，重置为1')
    page = 1
  }
  pagination.value.page = page
  loadReviews()
}

const handleSizeChange = (size) => {
  console.log('📏 页面大小变更:', size)
  if (size < 1) {
    console.warn('页面大小无效，重置为20')
    size = 20
  }
  pagination.value.size = size
  pagination.value.page = 1 // 重置到第一页
  loadReviews()
}

const handleRestaurantChange = () => {
  console.log('🏪 餐厅变更，清空楼层和窗口选择')
  // 清空下级选择
  filters.value.floorId = ''
  filters.value.windowId = ''
  pagination.value.page = 1
  loadReviews()
}

const handleFloorChange = () => {
  console.log('🏢 楼层变更，清空窗口选择')
  // 清空下级选择
  filters.value.windowId = ''
  pagination.value.page = 1
  loadReviews()
}

// 获取用户类型文本
const getUserTypeText = (type) => {
  const typeMap = {
    'campus': '学生',
    'window_staff': '窗口员工',
    'admin': '管理员'
  }
  return typeMap[type] || '未知'
}

// 获取状态类型
const getStatusType = (status) => {
  const typeMap = {
    'normal': 'success',
    'hidden': 'warning',
    'deleted': 'danger'
  }
  return typeMap[status] || 'info'
}

// 获取状态文本
const getStatusText = (status) => {
  const textMap = {
    'normal': '正常',
    'hidden': '已隐藏',
    'deleted': '已删除'
  }
  return textMap[status] || '未知'
}

// 打开回复对话框
const openReplyDialog = async (review) => {
  replyDialog.value.review = review
  replyDialog.value.visible = true
  
  // 加载历史回复
  try {
    const response = await reviewAPI.getReviewDetail(review.id)
    replyDialog.value.replies = response.data.replies || []
  } catch (error) {
    console.error('加载回复历史失败:', error)
  }
}

// 关闭回复对话框
const handleCloseReplyDialog = () => {
  replyDialog.value.visible = false
  replyForm.value.content = ''
  replyFormRef.value?.clearValidate()
}

// 提交回复
const submitReply = async () => {
  await replyFormRef.value?.validate()
  
  replySubmitting.value = true
  try {
    await reviewAPI.replyReview(replyDialog.value.review.id, {
      content: replyForm.value.content
    })
    
    ElMessage.success('回复发送成功')
    handleCloseReplyDialog()
    loadReviews()
  } catch (error) {
    console.error('回复发送失败:', error)
    ElMessage.error('回复发送失败')
  } finally {
    replySubmitting.value = false
  }
}

// 隐藏评价
const hideReview = async (review) => {
  try {
    await ElMessageBox.confirm('确定要隐藏这条评价吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await reviewAPI.updateReviewStatus(review.id, 'hidden')
    
    ElMessage.success('评价已隐藏')
    loadReviews()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('隐藏评价失败:', error)
      ElMessage.error('隐藏评价失败')
    }
  }
}

// 显示评价
const showReview = async (review) => {
  try {
    await reviewAPI.updateReviewStatus(review.id, 'normal')
    
    ElMessage.success('评价已显示')
    loadReviews()
  } catch (error) {
    console.error('显示评价失败:', error)
    ElMessage.error('显示评价失败')
  }
}

// 查看详情
const viewDetail = (review) => {
  detailDialog.value.review = review
  detailDialog.value.visible = true
}

// 批量操作
const batchHideReviews = async () => {
  try {
    await ElMessageBox.confirm(`确定要隐藏选中的 ${selectedReviews.value.length} 条评价吗？`, '批量隐藏', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const reviewIds = selectedReviews.value.map(review => review.id)
    await reviewAPI.batchUpdateReviews(reviewIds, 'hide')
    
    ElMessage.success(`成功隐藏 ${selectedReviews.value.length} 条评价`)
    selectedReviews.value = []
    loadReviews()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量隐藏失败:', error)
      ElMessage.error('批量隐藏失败')
    }
  }
}

const batchShowReviews = async () => {
  try {
    const reviewIds = selectedReviews.value.map(review => review.id)
    await reviewAPI.batchUpdateReviews(reviewIds, 'show')
    
    ElMessage.success(`成功显示 ${selectedReviews.value.length} 条评价`)
    selectedReviews.value = []
    loadReviews()
  } catch (error) {
    console.error('批量显示失败:', error)
    ElMessage.error('批量显示失败')
  }
}

const batchExportReviews = async () => {
  try {
    const reviewIds = selectedReviews.value.map(review => review.id)
    const blob = await reviewAPI.exportReviews({ review_ids: reviewIds })
    
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `评价数据_${new Date().toISOString().split('T')[0]}.xlsx`
    link.click()
    window.URL.revokeObjectURL(url)
    
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('导出失败')
  }
}

const exportReviews = async () => {
  try {
    const params = {
      restaurant_id: filters.value.restaurantId || undefined,
      floor_id: filters.value.floorId || undefined,
      window_id: filters.value.windowId || undefined,
      rating: filters.value.rating || undefined,
      status: filters.value.status || undefined,
      keyword: filters.value.keyword || undefined,
      start_date: filters.value.dateRange?.[0] || undefined,
      end_date: filters.value.dateRange?.[1] || undefined
    }
    
    const blob = await reviewAPI.exportReviews(params)
    
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `评价数据_${new Date().toISOString().split('T')[0]}.xlsx`
    link.click()
    window.URL.revokeObjectURL(url)
    
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('导出失败')
  }
}

// 添加调试方法
const debugAPI = async () => {
  try {
    console.log('🔍 开始调试API连接...')
    
    // 测试最简单的请求
    const response = await reviewAPI.getReviews({ current: 1, size: 1 })
    console.log('🔍 API响应:', response)
    
    if (response && response.data) {
      console.log('🔍 响应数据结构:', {
        hasRecords: !!response.data.records,
        hasTotal: !!response.data.total,
        isArray: Array.isArray(response.data),
        dataKeys: Object.keys(response.data)
      })
    }
  } catch (error) {
    console.error('🔍 API调试失败:', error)
    if (error.response) {
      console.error('🔍 错误响应:', error.response.status, error.response.data)
    }
  }
}

// 初始化数据
const initData = async () => {
  console.log('🚀 初始化评价管理模块数据...')
  
  // 首先进行API调试
  await debugAPI()
  
  try {
    // 并行加载基础数据
    await Promise.all([
      loadRestaurants(),
      loadFloors(),
      loadWindows()
    ])
    
    console.log('📊 基础数据加载完成，开始加载评价列表')
    
    // 加载评价列表
    await loadReviews()
    
    console.log('✅ 评价管理模块初始化完成')
  } catch (error) {
    console.error('❌ 初始化失败:', error)
    ElMessage.error('初始化失败，请刷新页面重试')
  }
}

// 生命周期
onMounted(() => {
  initData()
})

// 暴露方法给父组件
defineExpose({
  refreshData: loadReviews
})
</script>

<style scoped>
.review-list {
  background: white;
  border-radius: 8px;
  overflow: hidden;
}

.filter-panel {
  padding: 24px;
  background: #fafbfc;
  border-bottom: 1px solid #ebeef5;
}

.filter-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.stats-panel {
  padding: 20px 24px;
  background: white;
  border-bottom: 1px solid #ebeef5;
}

.stat-card {
  text-align: center;
  padding: 16px;
  border: 1px solid #e8f4f8;
  border-radius: 8px;
  background: linear-gradient(135deg, #f0f9ff 0%, #e0f7fa 100%);
}

.stat-number {
  font-size: 24px;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 14px;
  color: #7f8c8d;
}

.reviews-table {
  padding: 24px;
}

.user-info .username {
  font-weight: 500;
  color: #2c3e50;
}

.user-info .user-type {
  font-size: 12px;
  color: #95a5a6;
  margin-top: 2px;
}

.location-info .restaurant {
  font-weight: 500;
  color: #2c3e50;
}

.location-info .window {
  font-size: 12px;
  color: #7f8c8d;
  margin-top: 2px;
}

.review-content {
  max-width: 300px;
}

.content-text {
  margin: 0 0 8px 0;
  line-height: 1.5;
  color: #2c3e50;
}

.review-images {
  display: flex;
  gap: 4px;
  margin-bottom: 8px;
}

.review-image {
  width: 40px;
  height: 40px;
  border-radius: 4px;
  cursor: pointer;
}

.more-images {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  background: #f5f7fa;
  border-radius: 4px;
  font-size: 12px;
  color: #909399;
}

.review-tags {
  display: flex;
  gap: 4px;
  flex-wrap: wrap;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.batch-actions {
  position: fixed;
  bottom: 20px;
  left: 50%;
  transform: translateX(-50%);
  z-index: 1000;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  border-radius: 8px;
}

.reply-dialog-content {
  max-height: 60vh;
  overflow-y: auto;
}

.original-review {
  background: #f8f9fa;
  padding: 16px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.original-review h4 {
  margin: 0 0 12px 0;
  color: #2c3e50;
}

.review-info p {
  margin: 8px 0;
  line-height: 1.5;
}

.reply-history {
  margin-top: 20px;
  border-top: 1px solid #ebeef5;
  padding-top: 16px;
}

.reply-history h4 {
  margin: 0 0 12px 0;
  color: #2c3e50;
}

.reply-item {
  background: #f8f9fa;
  padding: 12px;
  border-radius: 6px;
  margin-bottom: 8px;
}

.reply-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
  font-size: 12px;
}

.replier {
  font-weight: 500;
  color: #409EFF;
}

.reply-time {
  color: #909399;
}

.reply-content {
  line-height: 1.5;
  color: #2c3e50;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .filter-panel {
    padding: 16px;
  }
  
  .stats-panel {
    padding: 16px;
  }
  
  .reviews-table {
    padding: 16px;
  }
  
  .filter-actions {
    flex-direction: column;
    align-items: stretch;
  }
  
  .filter-actions .el-button {
    margin-bottom: 8px;
  }
}
</style> 