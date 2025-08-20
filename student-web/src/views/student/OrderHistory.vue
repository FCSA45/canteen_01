<template>
  <div class="order-history">
    <!-- 返回按钮 -->
    <div class="back-button">
      <el-button 
        @click="goBack" 
        class="custom-back-btn"
        link>
        <div class="back-content">
          <el-icon class="back-icon"><ArrowLeft /></el-icon>
          <span class="back-text">返回上一页</span>
        </div>
      </el-button>
    </div>

    <!-- 订单筛选 -->
    <div class="filter-section">
      <el-radio-group v-model="filterStatus" @change="handleFilterChange">
        <el-radio-button value="all">全部订单</el-radio-button>
        <el-radio-button value="completed">已完成</el-radio-button>
        <el-radio-button value="cancelled">已取消</el-radio-button>
      </el-radio-group>

      <el-date-picker
        v-model="dateRange"
        type="daterange"
        range-separator="至"
        start-placeholder="开始日期"
        end-placeholder="结束日期"
        @change="handleDateChange"
        :shortcuts="dateShortcuts"
        class="date-picker">
      </el-date-picker>
    </div>

    <!-- 评价提示卡片 -->
    <div class="review-reminder" v-if="unreviewedOrders.length > 0">
      <div class="reminder-content">
        <div class="reminder-icon">
          <el-icon><Star /></el-icon>
        </div>
        <div class="reminder-text">
          <div class="reminder-title">您有 {{ unreviewedOrders.length }} 个订单待评价</div>
          <div class="reminder-desc">评价后可获得积分奖励</div>
        </div>
        <el-button type="warning" size="small" @click="scrollToFirstUnreviewed">
          立即评价
        </el-button>
      </div>
    </div>

    <!-- 订单列表 -->
    <div class="orders-list" v-loading="loading">
      <el-empty v-if="!filteredOrders.length" description="暂无订单记录"></el-empty>
      
      <el-card v-for="order in filteredOrders" :key="order.id" class="order-card" :data-order-id="order.id">
        <div class="order-header">
          <div class="order-info">
            <span class="order-number">订单号：{{ order.orderNumber }}</span>
            <span class="order-time">{{ order.createTime }}</span>
          </div>
          <div class="order-location">
            <span class="canteen-name">{{ order.canteenName }}</span>
            <el-divider direction="vertical" />
            <span class="stall-name">{{ order.stallName }}</span>
          </div>
          <el-tag :type="getStatusType(order.status)" class="status-tag">
            {{ getStatusLabel(order.status) }}
          </el-tag>
        </div>

        <div class="order-content">
          <div class="dish-list">
            <div v-for="dish in order.dishes" :key="dish.id" class="dish-item">
              <el-image 
                :src="dish.image_url" 
                :alt="dish.name"
                class="dish-image"
                @click="viewDishDetail(dish.id)">
                <template #error>
                  <div class="image-placeholder">暂无图片</div>
                </template>
              </el-image>
              <div class="dish-info">
                <h4 class="dish-name">{{ dish.name }}</h4>
                <p class="dish-price">
                  <span>¥{{ dish.price }}</span>
                  <span>×</span>
                  <span>{{ dish.quantity }}</span>
                </p>
              </div>
            </div>
          </div>

          <div class="order-footer">
            <div class="order-total">
              <span class="total-label">总计：</span>
              <span class="total-amount">¥{{ order.totalAmount }}</span>
            </div>
            
            <div class="order-actions">
              <!-- 评价相关按钮 - 更明显的显示 -->
              <el-button 
                v-if="order.status === 'completed' && !order.hasReviewed"
                type="warning" 
                size="small"
                @click="writeReview(order)">
                <el-icon><EditPen /></el-icon>
                立即评价
              </el-button>
              <el-button 
                v-if="order.status === 'completed' && order.hasReviewed"
                type="success"
                size="small"
                plain
                @click="viewReviewDetail(order)">
                <el-icon><View /></el-icon>
                查看评价
              </el-button>
              <!-- 其他操作按钮 -->
              <el-button 
                v-if="order.status === 'pending'"
                type="danger" 
                link
                size="small"
                @click="cancelOrder(order)">
                取消订单
              </el-button>
              <el-button 
                type="primary"
                link
                size="small"
                @click="viewOrderDetail(order)">
                查看详情
              </el-button>
            </div>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 分页 -->
    <div class="pagination-container">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 30, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange">
      </el-pagination>
    </div>

    <!-- 评价对话框 -->
    <el-dialog
      v-model="reviewDialogVisible"
      title="写评价"
      width="90%"
      :max-width="600"
      class="review-dialog"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      append-to-body
      :modal-append-to-body="true"
      destroy-on-close>
      <el-form :model="reviewForm" :rules="reviewRules" ref="reviewFormRef" label-position="top">
        <el-form-item label="总体评分" prop="rating">
          <el-rate
            v-model="reviewForm.rating"
            show-score
            score-template="{value}分">
          </el-rate>
        </el-form-item>
        <el-form-item label="评价内容" prop="content">
          <el-input
            type="textarea"
            v-model="reviewForm.content"
            :rows="4"
            :maxlength="500"
            show-word-limit
            placeholder="请分享您的用餐体验，例如菜品口感、服务态度等...">
          </el-input>
        </el-form-item>
        <el-form-item label="上传图片（最多4张）">
          <div class="upload-section">
            <el-upload
              ref="uploadRef"
              action="#"
              list-type="picture-card"
              :auto-upload="false"
              :on-change="handleImageChange"
              :on-remove="handleImageRemove"
              :before-upload="beforeImageUpload"
              :limit="4"
              :on-exceed="handleExceed"
              accept=".jpg,.jpeg,.png"
              v-loading="imageUploading"
              element-loading-text="正在处理图片...">
              <template #default>
                <div class="upload-trigger">
                  <el-icon><Plus /></el-icon>
                  <div class="upload-text">点击上传</div>
                </div>
              </template>
              <template #file="{ file }">
                <div class="upload-preview-wrapper">
                  <img 
                    v-if="file.url" 
                    class="upload-preview" 
                    :src="file.url" 
                    alt="预览图"
                    @load="handleImageLoad(file)"
                    @error="handleImageError(file)"/>
                  <div v-else class="upload-loading">
                    <el-icon class="is-loading"><Loading /></el-icon>
                  </div>
                  <div class="upload-overlay">
                    <el-icon @click="handleImagePreview(file)"><ZoomIn /></el-icon>
                    <el-icon @click="handleImageRemove(file)"><Delete /></el-icon>
                  </div>
                </div>
              </template>
            </el-upload>
            <div class="upload-tip">
              支持 JPG/PNG 格式，单张不超过 5MB
              <span v-if="uploadError" class="upload-error">{{ uploadError }}</span>
            </div>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="cancelReview" :disabled="submitting">取消</el-button>
          <el-button 
            type="primary" 
            @click="handleSubmitReview" 
            :loading="submitting"
            :disabled="imageUploading">
            {{ submitting ? '提交中...' : '提交评价' }}
          </el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 图片预览对话框 -->
    <el-dialog
      v-model="imagePreviewVisible"
      title="图片预览"
      width="80%"
      class="image-preview-dialog"
      append-to-body>
      <img 
        v-if="previewImageUrl" 
        :src="previewImageUrl" 
        alt="预览图片"
        class="preview-image"/>
    </el-dialog>
  </div>
</template>

<script>
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, Plus, EditPen, View, Star, Loading, ZoomIn, Delete } from '@element-plus/icons-vue'
import { 
  getUserOrdersWithFilter,
  cancelOrder,
  reorderFromOrder,
  submitOrderReview
} from '@/api/order'
import { submitReview, uploadReviewImage, canReviewOrder } from '@/api/review'

export default {
  name: 'OrderHistory',
  components: {
    ArrowLeft,
    Plus,
    EditPen,
    View,
    Star,
    Loading,
    ZoomIn,
    Delete
  },
  setup() {
    const router = useRouter()
    const loading = ref(false)
    const filterStatus = ref('all')
    const dateRange = ref(null)
    const currentPage = ref(1)
    const pageSize = ref(10)
    const total = ref(0)
    const orders = ref([])
    const reviewDialogVisible = ref(false)
    const reviewFormRef = ref(null)
    const currentOrder = ref(null)
    const submitting = ref(false)
    const imageUploading = ref(false)
    const uploadError = ref(null)
    const previewImageUrl = ref(null)
    const imagePreviewVisible = ref(false)

    const reviewForm = ref({
      rating: 5,
      content: '',
      images: []
    })

    const reviewRules = {
      rating: [
        { required: true, message: '请给出评分', trigger: 'change' }
      ],
      content: [
        { required: true, message: '请填写评价内容', trigger: 'blur' },
        { min: 10, max: 500, message: '评价内容需在10-500字之间', trigger: 'blur' }
      ]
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

    // 根据筛选条件过滤订单
    const filteredOrders = computed(() => {
      let result = [...orders.value]
      
      // 状态筛选
      if (filterStatus.value !== 'all') {
        result = result.filter(order => order.status === filterStatus.value)
      }
      
      // 日期筛选
      if (dateRange.value) {
        const [start, end] = dateRange.value
        result = result.filter(order => {
          const orderDate = new Date(order.createTime)
          return orderDate >= start && orderDate <= end
        })
      }
      
      return result
    })

    // 待评价订单
    const unreviewedOrders = computed(() => {
      return orders.value.filter(order => 
        order.status === 'completed' && !order.hasReviewed
      )
    })

    // 格式化日期
    const formatDate = (date) => {
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      return `${year}-${month}-${day}`
    }

    // 获取订单列表
    const fetchOrders = async () => {
      loading.value = true
      try {
        // 构建查询参数
        const params = {
          page: currentPage.value,
          size: pageSize.value
        }
        
        // 添加状态筛选
        if (filterStatus.value !== 'all') {
          params.status = filterStatus.value
        }
        
        // 添加日期筛选
        if (dateRange.value && dateRange.value.length === 2) {
          params.startDate = formatDate(dateRange.value[0])
          params.endDate = formatDate(dateRange.value[1])
        }
        
        const response = await getUserOrdersWithFilter(params)
        if (response.code === 200) {
          orders.value = response.data.list
          total.value = response.data.total
          
          // 检查已完成订单的评价状态
          for (const order of orders.value) {
            if (order.status === 'completed') {
              await checkOrderReviewStatus(order)
            }
          }
        } else {
          ElMessage.error(response.message || '获取订单列表失败')
        }
      } catch (error) {
        console.error('获取订单列表失败:', error)
        ElMessage.error('获取订单列表失败')
      } finally {
        loading.value = false
      }
    }

    // 获取状态标签
    const getStatusLabel = (status) => {
      const statusMap = {
        'completed': '已完成',
        'cancelled': '已取消'
      }
      return statusMap[status] || status
    }

    // 获取状态标签类型
    const getStatusType = (status) => {
      const typeMap = {
        'completed': 'success',
        'cancelled': 'info'
      }
      return typeMap[status] || ''
    }

    // 处理筛选变化
    const handleFilterChange = () => {
      currentPage.value = 1
      fetchOrders()
    }

    // 处理日期变化
    const handleDateChange = () => {
      currentPage.value = 1
      fetchOrders()
    }

    // 处理页码变化
    const handleCurrentChange = (page) => {
      currentPage.value = page
      fetchOrders()
    }

    // 处理每页条数变化
    const handleSizeChange = (size) => {
      pageSize.value = size
      currentPage.value = 1
      fetchOrders()
    }

    // 查看订单详情
    const viewOrderDetail = (order) => {
      router.push(`/student/orders/${order.id}`)
    }

    // 查看菜品详情
    const viewDishDetail = (dishId) => {
      router.push(`/student/dishes/${dishId}`)
    }

    // 取消订单
    const handleCancelOrder = async (order) => {
      try {
        await ElMessageBox.confirm(
          '确定要取消这个订单吗？',
          '提示',
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )

        const response = await cancelOrder(order.id)
        if (response.code === 200) {
          ElMessage.success('订单已取消')
          fetchOrders()
        } else {
          ElMessage.error(response.message || '取消订单失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('取消订单失败:', error)
          ElMessage.error('取消订单失败')
        }
      }
    }

    // 写评价
    const writeReview = (order) => {
      currentOrder.value = order
      reviewForm.value = {
        rating: 5,
        content: '',
        images: []
      }
      reviewDialogVisible.value = true
    }

    // 查看评价详情
    const viewReviewDetail = (order) => {
      // 跳转到我的评价页面，可以考虑添加筛选
      router.push('/student/reviews')
    }

    // 检查订单评价状态
    const checkOrderReviewStatus = async (order) => {
      try {
        const response = await canReviewOrder(order.id)
        if (response.code === 200) {
          order.canReview = response.data.canReview
          order.hasReviewed = response.data.hasReviewed
        }
      } catch (error) {
        console.error('检查评价状态失败:', error)
      }
    }

    // 处理图片变化
    const handleImageChange = async (file, fileList) => {
      uploadError.value = null
      
      // 检查文件大小
      const isLt5M = file.size / 1024 / 1024 < 5
      if (!isLt5M) {
        ElMessage.warning('图片大小不能超过 5MB!')
        return false
      }
      
      // 检查文件类型
      const isValidType = ['image/jpeg', 'image/jpg', 'image/png'].includes(file.raw.type)
      if (!isValidType) {
        ElMessage.warning('只能上传 JPG/PNG 格式的图片!')
        return false
      }

      try {
        imageUploading.value = true
        
        // 创建预览URL
        const previewUrl = URL.createObjectURL(file.raw)
        file.url = previewUrl
        
        // 立即更新视图
        nextTick(() => {
          // 确保图片添加到数组中并触发视图更新
          const existingIndex = reviewForm.value.images.findIndex(item => item.uid === file.uid)
          if (existingIndex === -1) {
            reviewForm.value.images.push({
              ...file,
              url: previewUrl,
              status: 'success'
            })
          } else {
            reviewForm.value.images[existingIndex] = {
              ...file,
              url: previewUrl,
              status: 'success'
            }
          }
        })
        
        ElMessage.success('图片添加成功')
      } catch (error) {
        console.error('处理图片失败:', error)
        uploadError.value = '图片处理失败'
        ElMessage.error('图片处理失败')
      } finally {
        imageUploading.value = false
      }
    }

    // 处理超出图片数量限制
    const handleExceed = () => {
      ElMessage.warning('最多只能上传4张图片')
    }

    // 处理图片移除
    const handleImageRemove = (file) => {
      try {
        // 清理预览URL
        if (file.url && file.url.startsWith('blob:')) {
          URL.revokeObjectURL(file.url)
        }
        
        // 从数组中移除
        const index = reviewForm.value.images.findIndex(item => item.uid === file.uid)
        if (index > -1) {
          reviewForm.value.images.splice(index, 1)
        }
        
        ElMessage.success('图片已移除')
      } catch (error) {
        console.error('移除图片失败:', error)
      }
    }

    // 处理图片上传前的验证
    const beforeImageUpload = (file) => {
      // 检查文件大小
      const isLt5M = file.size / 1024 / 1024 < 5
      if (!isLt5M) {
        ElMessage.warning('图片大小不能超过 5MB!')
        return false
      }
      
      // 检查文件类型
      const isValidType = ['image/jpeg', 'image/jpg', 'image/png'].includes(file.type)
      if (!isValidType) {
        ElMessage.warning('只能上传 JPG/PNG 格式的图片!')
        return false
      }

      return true
    }

    // 处理图片加载完成
    const handleImageLoad = (file) => {
      // 更新文件状态为加载完成
      const index = reviewForm.value.images.findIndex(item => item.uid === file.uid)
      if (index > -1) {
        reviewForm.value.images[index].status = 'success'
      }
    }

    // 处理图片加载错误
    const handleImageError = (file) => {
      console.error('图片加载失败:', file)
      uploadError.value = '图片加载失败'
      
      // 移除失败的图片
      const index = reviewForm.value.images.findIndex(item => item.uid === file.uid)
      if (index > -1) {
        reviewForm.value.images.splice(index, 1)
      }
      
      ElMessage.error('图片加载失败，已自动移除')
    }

    // 处理图片预览
    const handleImagePreview = (file) => {
      previewImageUrl.value = file.url
      imagePreviewVisible.value = true
    }

    // 处理取消评价
    const cancelReview = () => {
      // 清理预览URL
      reviewForm.value.images.forEach(file => {
        if (file.url && file.url.startsWith('blob:')) {
          URL.revokeObjectURL(file.url)
        }
      })
      
      // 重置表单
      reviewForm.value = {
        rating: 5,
        content: '',
        images: []
      }
      
      uploadError.value = null
      reviewDialogVisible.value = false
    }

    // 提交评价
    const handleSubmitReview = async () => {
      if (!reviewFormRef.value) return
      
      try {
        await reviewFormRef.value.validate()
        submitting.value = true
        
        // 先上传图片到MinIO
        let imageUrls = []
        if (reviewForm.value.images.length > 0) {
          try {
            ElMessage.info('正在上传图片...')
            
            // 逐个上传图片到MinIO
            for (const fileObj of reviewForm.value.images) {
              const uploadResult = await uploadReviewImage(fileObj.raw || fileObj.file)
              
              if (uploadResult.code === 200 && uploadResult.data) {
                // 处理MinIO返回的URL
                const imageUrl = uploadResult.data.url || uploadResult.data.imageUrl || uploadResult.data
                imageUrls.push(imageUrl)
              } else {
                throw new Error(uploadResult.message || '图片上传失败')
              }
            }
            
            ElMessage.success(`成功上传 ${imageUrls.length} 张图片`)
          } catch (error) {
            console.error('图片上传失败:', error)
            ElMessage.error('图片上传失败：' + error.message)
            return
          }
        }
        
        // 构建评价数据
        const reviewData = {
          userId: getCurrentUserId(),
          userType: 'campus',
          orderId: currentOrder.value.id,
          restaurantId: currentOrder.value.restaurantId,
          windowId: currentOrder.value.windowId,
          type: 'order',
          rating: reviewForm.value.rating,
          content: reviewForm.value.content,
          images: imageUrls, // 直接使用数组格式，匹配后端List<String>类型
          tags: [], // 直接使用数组格式，匹配后端List<String>类型
          isAnonymous: false
        }
        
        console.log('提交评价数据:', reviewData)
        
        // 提交评价到后端
        const response = await submitReview(reviewData)
        
        if (response.code === 200) {
          ElMessage.success('评价提交成功！')
          
          // 清理预览URL
          reviewForm.value.images.forEach(file => {
            if (file.url && file.url.startsWith('blob:')) {
              URL.revokeObjectURL(file.url)
            }
          })
          
          // 重置表单
          reviewForm.value = {
            rating: 5,
            content: '',
            images: []
          }
          
          reviewDialogVisible.value = false
          fetchOrders() // 刷新订单列表
        } else {
          ElMessage.error(response.message || '评价提交失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('提交评价失败:', error)
          ElMessage.error('评价提交失败：' + (error.message || '请稍后重试'))
        }
      } finally {
        submitting.value = false
      }
    }

    // 返回上一页
    const goBack = () => {
      router.back()
    }

    // 获取当前用户ID
    const getCurrentUserId = () => {
      const user = JSON.parse(localStorage.getItem('user') || '{}')
      return user.id || 1
    }

    // 滚动到第一个待评价订单
    const scrollToFirstUnreviewed = () => {
      const firstUnreviewed = unreviewedOrders.value[0]
      if (firstUnreviewed) {
        // 如果当前筛选不显示已完成订单，切换筛选
        if (filterStatus.value !== 'all' && filterStatus.value !== 'completed') {
          filterStatus.value = 'completed'
        }
        
        // 等待DOM更新后滚动
        nextTick(() => {
          const orderElement = document.querySelector(`[data-order-id="${firstUnreviewed.id}"]`)
          if (orderElement) {
            orderElement.scrollIntoView({ behavior: 'smooth', block: 'center' })
            // 高亮显示
            orderElement.classList.add('highlight-order')
            setTimeout(() => {
              orderElement.classList.remove('highlight-order')
            }, 2000)
          }
        })
      }
    }

    // 再来一单
    const handleReorder = async (order) => {
      try {
        await ElMessageBox.confirm(
          '是否将订单中的菜品重新加入购物车？',
          '再来一单',
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'info'
          }
        )

        const response = await reorderFromOrder(order.id)
        if (response.code === 200) {
          const result = response.data
          if (result.canProceed) {
            ElMessage.success(result.message || '已将菜品添加到购物车')
            
            // 询问是否立即前往购物车
            const goToCart = await ElMessageBox.confirm(
              '菜品已添加到购物车，是否立即前往购物车？',
              '提示',
              {
                confirmButtonText: '前往购物车',
                cancelButtonText: '继续浏览',
                type: 'success'
              }
            ).catch(() => false)

            if (goToCart) {
              router.push('/student/cart')
            }
          } else {
            ElMessage.warning(result.message || '所有菜品都不可用，无法重新下单')
          }
        } else {
          ElMessage.error(response.message || '再来一单失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('再来一单失败:', error)
          ElMessage.error('操作失败，请重试')
        }
      }
    }

    // 清理所有blob URL的函数
    const cleanupBlobUrls = () => {
      // 清理评价表单中的图片blob URL
      if (reviewForm.value.images) {
        reviewForm.value.images.forEach(file => {
          if (file.url && file.url.startsWith('blob:')) {
            URL.revokeObjectURL(file.url)
          }
        })
      }
      
      // 清理预览图片的blob URL
      if (previewImageUrl.value && previewImageUrl.value.startsWith('blob:')) {
        URL.revokeObjectURL(previewImageUrl.value)
      }
    }

    // 组件销毁时清理blob URL
    onUnmounted(() => {
      cleanupBlobUrls()
    })

    onMounted(() => {
      fetchOrders()
    })

    return {
      loading,
      filterStatus,
      dateRange,
      dateShortcuts,
      currentPage,
      pageSize,
      total,
      filteredOrders,
      reviewDialogVisible,
      reviewForm,
      reviewFormRef,
      reviewRules,
      handleFilterChange,
      handleDateChange,
      handleCurrentChange,
      handleSizeChange,
      getStatusLabel,
      getStatusType,
      viewOrderDetail,
      viewDishDetail,
      handleCancelOrder,
      handleReorder,
      writeReview,
      handleImageChange,
      handleImageRemove,
      handleSubmitReview,
      goBack,
      submitting,
      handleExceed,
      getCurrentUserId,
      viewReviewDetail,
      checkOrderReviewStatus,
      unreviewedOrders,
      scrollToFirstUnreviewed,
      imageUploading,
      uploadError,
      previewImageUrl,
      imagePreviewVisible,
      handleImageLoad,
      handleImageError,
      handleImagePreview,
      cancelReview
    }
  }
}
</script>

<style scoped>
.order-history {
  padding: 12px 10px;
  background-color: #f8f9fb;
  min-height: 100vh;
  position: relative;
  padding-bottom: 70px; /* 添加底部内边距，避免内容被导航栏遮挡 */
}

.back-button {
  margin-bottom: 16px;
  padding: 0 6px;
}

.custom-back-btn {
  height: 36px;
  padding: 8px 0;
  transition: all 0.3s;
}

.custom-back-btn:hover {
  opacity: 0.8;
  transform: translateX(-2px);
}

.back-content {
  font-size: 14px;
  display: flex;
  align-items: center;
}

.back-icon {
  margin-right: 6px;
  font-size: 16px;
}

.filter-section {
  margin-bottom: 16px;
  padding: 12px;
  background: #fff;
  border-radius: 10px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.filter-section :deep(.el-radio-group) {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.filter-section :deep(.el-radio-button) {
  margin-right: 0;
}

.filter-section :deep(.el-radio-button__inner) {
  padding: 6px 12px;
  font-size: 13px;
  height: 32px;
  border-radius: 6px;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.05);
  transition: all 0.3s;
}

.filter-section :deep(.el-radio-button:first-child .el-radio-button__inner) {
  border-radius: 6px;
}

.filter-section :deep(.el-radio-button:last-child .el-radio-button__inner) {
  border-radius: 6px;
}

.filter-section :deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.2);
  transform: translateY(-1px);
}

.date-picker {
  width: 100%;
  height: 36px;
}

.date-picker :deep(.el-input__inner) {
  font-size: 13px;
  height: 36px;
  border-radius: 6px;
}

.orders-list {
  gap: 12px;
  display: flex;
  flex-direction: column;
}

.order-card {
  border-radius: 12px;
  margin-bottom: 12px;
  overflow: hidden;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.06);
  transition: all 0.3s ease;
  background: #fff;
  border: none;
}

.order-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.08);
}

.order-card :deep(.el-card__body) {
  padding: 16px;
}

.order-header {
  margin-bottom: 14px;
  padding-bottom: 14px;
  border-bottom: 1px solid #eef2f8;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.order-info {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.order-location {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #606266;
  font-size: 13px;
  margin: 4px 0;
}

.order-location :deep(.el-divider--vertical) {
  height: 14px;
  margin: 0;
}

.canteen-name,
.stall-name {
  color: #409EFF;
  font-weight: 500;
  transition: color 0.3s;
}

.canteen-name:hover,
.stall-name:hover {
  color: #267dcb;
  cursor: pointer;
}

.order-number {
  font-size: 14px;
  font-weight: 500;
  color: #333;
}

.order-time {
  font-size: 12px;
  color: #909399;
}

.status-tag {
  font-size: 12px;
  padding: 0 10px;
  height: 24px;
  line-height: 22px;
  border-radius: 12px;
  font-weight: 500;
  align-self: flex-end;
}

.dish-list {
  gap: 10px;
  display: flex;
  flex-direction: column;
}

.dish-item {
  display: flex;
  gap: 12px;
  padding: 12px;
  border-radius: 10px;
  background: #f8f9fa;
  align-items: center;
  transition: all 0.2s ease;
  cursor: pointer;
}

.dish-item:hover {
  background: #f0f2f5;
  transform: translateX(2px);
}

.dish-image {
  width: 70px;
  height: 70px;
  border-radius: 8px;
  flex-shrink: 0;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  object-fit: cover;
  transition: all 0.3s;
}

.dish-image:hover {
  transform: scale(1.05);
}

.image-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0f2f5;
  color: #909399;
  font-size: 12px;
}

.dish-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.dish-name {
  margin: 0;
  font-size: 14px;
  color: #303133;
  font-weight: 500;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.dish-price {
  margin: 0;
  font-size: 13px;
  color: #606266;
  display: flex;
  align-items: center;
  gap: 4px;
}

.dish-price span:first-child {
  color: #ff6b6b;
  font-weight: 500;
}

.order-footer {
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px dashed #eef2f8;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.order-total {
  display: flex;
  align-items: baseline;
}

.total-label {
  font-size: 13px;
  color: #606266;
}

.total-amount {
  font-size: 18px;
  font-weight: bold;
  color: #ff6b6b;
  margin-left: 6px;
}

.order-actions {
  display: flex;
  gap: 12px;
}

.order-actions :deep(.el-button) {
  font-size: 13px;
  padding: 6px 12px;
  border-radius: 6px;
  transition: all 0.3s;
}

.order-actions :deep(.el-button:hover) {
  transform: translateY(-2px);
  opacity: 0.9;
}

.pagination-container {
  margin-top: 24px;
  padding: 16px;
  background: #fff;
  border-radius: 10px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  margin-bottom: 16px; /* 增加分页区域的底部间距 */
  display: flex;
  justify-content: center;
}

.pagination-container :deep(.el-pagination) {
  font-size: 13px;
  justify-content: center;
  align-items: center;
}

.pagination-container :deep(.el-pagination .el-pagination__total) {
  font-size: 13px;
  color: #606266;
}

.pagination-container :deep(.el-pagination .el-pagination__sizes) {
  margin: 0 16px;
}

.pagination-container :deep(.el-pagination .el-input__inner) {
  border-radius: 4px;
  height: 32px;
}

.pagination-container :deep(.el-pagination .btn-prev),
.pagination-container :deep(.el-pagination .btn-next) {
  border-radius: 4px;
  background: #f5f7fa;
  border: 1px solid #e4e7ed;
  color: #606266;
  padding: 0;
  min-width: 32px;
  height: 32px;
  line-height: 32px;
}

.pagination-container :deep(.el-pagination .el-pager) {
  display: flex;
}

.pagination-container :deep(.el-pagination .el-pager li) {
  border-radius: 4px;
  margin: 0 2px;
  border: 1px solid #e4e7ed;
  color: #606266;
  min-width: 32px;
  height: 32px;
  line-height: 32px;
  font-weight: normal;
  transition: all 0.2s;
}

.pagination-container :deep(.el-pagination .el-pager li.active) {
  background: #409EFF;
  color: white;
  border-color: #409EFF;
  font-weight: bold;
}

.pagination-container :deep(.el-pagination .el-pagination__jump) {
  margin-left: 16px;
  font-size: 13px;
  color: #606266;
}

.pagination-container :deep(.el-pagination .el-pagination__editor.el-input) {
  width: 50px;
  margin: 0 4px;
}

/* 移动端样式优化 */
@media screen and (max-width: 480px) {
  .order-history {
    padding: 8px 6px;
    padding-bottom: 60px; /* 移动端底部内边距调整 */
  }
  
  .back-button {
    margin-bottom: 12px;
  }
  
  .filter-section {
    padding: 10px;
    margin-bottom: 12px;
    gap: 8px;
  }
  
  .orders-list {
    gap: 10px;
  }
  
  .order-card {
    border-radius: 10px;
    margin-bottom: 10px;
  }
  
  .order-card :deep(.el-card__body) {
    padding: 12px;
  }
  
  .dish-item {
    padding: 10px;
    gap: 10px;
  }
  
  .dish-image {
    width: 60px;
    height: 60px;
  }
  
  .dish-name {
    font-size: 13px;
  }
  
  .dish-price {
    font-size: 12px;
  }
  
  .total-amount {
    font-size: 16px;
  }
  
  .order-actions :deep(.el-button) {
    padding: 4px 10px;
    font-size: 12px;
  }
  
  .order-location {
    font-size: 12px;
    gap: 6px;
  }
  
  .review-dialog :deep(.el-dialog) {
    width: 95% !important;
    margin: 10px auto !important;
  }
  
  .review-dialog :deep(.el-dialog__header) {
    padding: 16px;
  }
  
  .review-dialog :deep(.el-dialog__body) {
    padding: 16px;
  }
  
  .review-dialog :deep(.el-form-item) {
    margin-bottom: 16px;
  }
  
  .dialog-footer {
    padding: 8px 16px 16px;
  }
  
  .dialog-footer :deep(.el-button) {
    padding: 6px 16px;
    font-size: 13px;
  }

  /* 分页器移动端样式 */
  .pagination-container {
    padding: 12px 8px;
    margin-bottom: 12px;
  }
  
  .pagination-container :deep(.el-pagination) {
    font-size: 12px;
  }
  
  .pagination-container :deep(.el-pagination .el-pagination__total) {
    display: none; /* 在极小屏幕上隐藏总数显示 */
  }
  
  .pagination-container :deep(.el-pagination .el-pagination__sizes) {
    display: none; /* 在极小屏幕上隐藏每页显示条数选择器 */
  }
  
  .pagination-container :deep(.el-pagination .btn-prev),
  .pagination-container :deep(.el-pagination .btn-next) {
    min-width: 28px;
    height: 28px;
    line-height: 28px;
  }
  
  .pagination-container :deep(.el-pagination .el-pager li) {
    min-width: 28px;
    height: 28px;
    line-height: 28px;
    font-size: 12px;
    margin: 0 1px;
  }
  
  .pagination-container :deep(.el-pagination .el-pagination__jump) {
    margin-left: 8px;
    font-size: 12px;
  }
  
  .pagination-container :deep(.el-pagination .el-pagination__editor.el-input) {
    width: 40px;
  }
}

.review-dialog :deep(.el-dialog) {
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.1);
  position: fixed !important;
  top: 50% !important;
  left: 50% !important;
  transform: translate(-50%, -50%) !important;
  margin: 0 !important;
  max-height: 90vh;
  overflow-y: auto;
}

.review-dialog :deep(.el-dialog__header) {
  padding: 20px;
  background: #f8f9fb;
  margin: 0;
  border-bottom: 1px solid #ebeef5;
}

.review-dialog :deep(.el-dialog__title) {
  font-weight: 600;
  font-size: 18px;
  color: #303133;
}

.review-dialog :deep(.el-dialog__body) {
  padding: 24px;
  max-height: 60vh;
  overflow-y: auto;
}

.review-dialog :deep(.el-form-item__label) {
  font-weight: 500;
  padding-bottom: 8px;
  font-size: 14px;
  color: #606266;
}

.review-dialog :deep(.el-rate) {
  margin-top: 8px;
}

.review-dialog :deep(.el-textarea__inner) {
  border-radius: 8px;
  padding: 12px;
  transition: all 0.3s;
  border: 1px solid #dcdfe6;
}

.review-dialog :deep(.el-textarea__inner:focus) {
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
  border-color: #409eff;
}

/* 图片上传区域样式 */
.upload-section {
  width: 100%;
}

.review-dialog :deep(.el-upload-list--picture-card) {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.review-dialog :deep(.el-upload--picture-card) {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  background: #f8f9fb;
  border: 1px dashed #d9e1ec;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-direction: column;
}

.review-dialog :deep(.el-upload--picture-card:hover) {
  transform: translateY(-2px);
  border-color: #409eff;
  background: #f0f9ff;
}

.upload-trigger {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  color: #8c939d;
}

.upload-trigger:hover {
  color: #409eff;
}

.upload-preview-wrapper {
  position: relative;
  width: 100%;
  height: 100%;
  border-radius: 6px;
  overflow: hidden;
}

.upload-preview {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 6px;
}

.upload-loading {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  background: #f5f7fa;
  color: #909399;
}

.upload-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.6);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  opacity: 0;
  transition: opacity 0.3s;
}

.upload-preview-wrapper:hover .upload-overlay {
  opacity: 1;
}

.upload-overlay .el-icon {
  color: #fff;
  font-size: 16px;
  cursor: pointer;
  padding: 4px;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.upload-overlay .el-icon:hover {
  background: rgba(255, 255, 255, 0.2);
}

.upload-text {
  font-size: 12px;
  color: inherit;
  margin-top: 4px;
  text-align: center;
}

.upload-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 8px;
  line-height: 1.4;
}

.upload-error {
  color: #f56c6c;
  display: block;
  margin-top: 4px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 12px 24px 24px;
  border-top: 1px solid #ebeef5;
  margin-top: 0;
}

.dialog-footer :deep(.el-button) {
  padding: 10px 24px;
  border-radius: 6px;
  font-size: 14px;
  transition: all 0.3s;
  min-width: 80px;
}

.dialog-footer :deep(.el-button--primary) {
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.3);
}

.dialog-footer :deep(.el-button--primary:hover) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.4);
}

.dialog-footer :deep(.el-button:disabled) {
  opacity: 0.6;
  cursor: not-allowed;
}

/* 图片预览弹窗样式 */
.image-preview-dialog :deep(.el-dialog) {
  position: fixed !important;
  top: 50% !important;
  left: 50% !important;
  transform: translate(-50%, -50%) !important;
  margin: 0 !important;
  border-radius: 8px;
  overflow: hidden;
}

.image-preview-dialog :deep(.el-dialog__body) {
  padding: 0;
  display: flex;
  justify-content: center;
  align-items: center;
  background: #000;
}

.preview-image {
  max-width: 100%;
  max-height: 70vh;
  object-fit: contain;
}

/* 添加动画效果 */
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

.order-card {
  animation: fadeIn 0.4s ease-out;
  animation-fill-mode: both;
}

.order-card:nth-child(1) { animation-delay: 0.05s; }
.order-card:nth-child(2) { animation-delay: 0.1s; }
.order-card:nth-child(3) { animation-delay: 0.15s; }
.order-card:nth-child(4) { animation-delay: 0.2s; }
.order-card:nth-child(5) { animation-delay: 0.25s; }

/* 空状态美化 */
:deep(.el-empty) {
  padding: 40px 0;
}

:deep(.el-empty__image) {
  width: 120px;
  height: 120px;
  opacity: 0.7;
}

:deep(.el-empty__description) {
  margin-top: 16px;
  font-size: 14px;
  color: #909399;
}

/* 评价提示卡片样式 */
.review-reminder {
  margin-bottom: 16px;
  padding: 16px;
  background: linear-gradient(135deg, #fff3cd 0%, #fff8e1 100%);
  border: 1px solid #ffeaa7;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(255, 193, 7, 0.2);
}

.reminder-content {
  display: flex;
  align-items: center;
  gap: 12px;
}

.reminder-icon {
  width: 40px;
  height: 40px;
  background: #ffc107;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 20px;
}

.reminder-text {
  flex: 1;
}

.reminder-title {
  font-size: 14px;
  font-weight: 600;
  color: #856404;
  margin-bottom: 4px;
}

.reminder-desc {
  font-size: 12px;
  color: #856404;
  opacity: 0.8;
}

/* 高亮订单动画 */
.highlight-order {
  transform: scale(1.02);
  box-shadow: 0 8px 24px rgba(255, 193, 7, 0.3) !important;
  border: 2px solid #ffc107 !important;
  transition: all 0.3s ease;
}

@keyframes highlight-pulse {
  0% { box-shadow: 0 8px 24px rgba(255, 193, 7, 0.3); }
  50% { box-shadow: 0 8px 24px rgba(255, 193, 7, 0.5); }
  100% { box-shadow: 0 8px 24px rgba(255, 193, 7, 0.3); }
}

.highlight-order {
  animation: highlight-pulse 1s ease-in-out infinite;
}

/* 响应式设计 - 移动端适配 */
@media (max-width: 768px) {
  .review-dialog :deep(.el-dialog) {
    width: 95% !important;
    max-width: none !important;
    max-height: 95vh !important;
    top: 50% !important;
    left: 50% !important;
    transform: translate(-50%, -50%) !important;
  }
  
  .review-dialog :deep(.el-dialog__body) {
    padding: 16px;
    max-height: 70vh;
  }
  
  .review-dialog :deep(.el-upload--picture-card) {
    width: 70px;
    height: 70px;
  }
  
  .dialog-footer {
    padding: 16px;
    gap: 8px;
  }
  
  .dialog-footer :deep(.el-button) {
    flex: 1;
    padding: 12px 16px;
  }
  
  .image-preview-dialog :deep(.el-dialog) {
    width: 95% !important;
    max-width: none !important;
  }
  
  .preview-image {
    max-height: 60vh;
  }
}

/* 确保弹窗始终在视口中心 */
.el-overlay {
  position: fixed !important;
  top: 0 !important;
  left: 0 !important;
  right: 0 !important;
  bottom: 0 !important;
  z-index: 2000;
}

/* 滚动时保持弹窗位置 */
.review-dialog :deep(.el-dialog),
.image-preview-dialog :deep(.el-dialog) {
  position: fixed !important;
  top: 50% !important;
  left: 50% !important;
  transform: translate(-50%, -50%) !important;
  margin: 0 !important;
}

.order-history {
  -webkit-overflow-scrolling: touch;
  scroll-behavior: smooth;
}
</style>
