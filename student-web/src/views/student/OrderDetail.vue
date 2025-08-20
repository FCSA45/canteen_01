<template>
  <div class="order-detail">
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

    <div class="detail-content" v-loading="loading">
      <!-- 订单状态卡片 -->
      <el-card class="status-card">
        <div class="status-header">
          <div class="order-info">
            <h2 class="order-number">订单号：{{ order.orderNumber }}</h2>
            <el-tag :type="getStatusType(order.status)" class="status-tag" size="large">
              {{ getStatusLabel(order.status) }}
            </el-tag>
          </div>
          <div class="order-time">
            <div class="time-item">
              <span class="label">下单时间：</span>
              <span class="value">{{ order.createTime }}</span>
            </div>
            <div class="time-item" v-if="order.completedTime">
              <span class="label">完成时间：</span>
              <span class="value">{{ order.completedTime }}</span>
            </div>
          </div>
        </div>
      </el-card>

      <!-- 菜品详情卡片 -->
      <el-card class="dishes-card">
        <template #header>
          <div class="card-header">
            <h3>菜品详情</h3>
            <span class="window-name">{{ order.windowName }}</span>
          </div>
        </template>
        
        <div class="dishes-list">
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
              <div class="dish-meta">
                <span class="dish-price">¥{{ dish.price }}</span>
                <span class="dish-quantity">× {{ dish.quantity }}</span>
              </div>
            </div>
            
            <div class="dish-subtotal">
              ¥{{ (dish.price * dish.quantity).toFixed(2) }}
            </div>
          </div>
        </div>

        <div class="price-summary">
          <div class="price-item">
            <span>商品总额</span>
            <span>¥{{ order.totalAmount }}</span>
          </div>
          <div class="price-item">
            <span>优惠金额</span>
            <span class="discount">-¥{{ order.discount || 0 }}</span>
          </div>
          <div class="price-item total">
            <span>实付金额</span>
            <span class="final-price">¥{{ (order.totalAmount - (order.discount || 0)).toFixed(2) }}</span>
          </div>
        </div>
      </el-card>

      <!-- 订单信息卡片 -->
      <el-card class="order-info-card">
        <template #header>
          <h3>订单信息</h3>
        </template>
        
        <div class="info-list">
          <div class="info-item">
            <span class="label">就餐方式：</span>
            <span class="value">{{ getMealTypeLabel(order.mealType) }}</span>
          </div>
          <div class="info-item">
            <span class="label">预定时间：</span>
            <span class="value">{{ order.reservedTime }}</span>
          </div>
          <div class="info-item">
            <span class="label">支付方式：</span>
            <span class="value">{{ getPaymentMethodLabel(order.paymentMethod) }}</span>
          </div>
          <div class="info-item" v-if="order.remark">
            <span class="label">备注：</span>
            <span class="value">{{ order.remark }}</span>
          </div>
        </div>
      </el-card>

      <!-- 底部操作按钮 -->
      <div class="action-buttons">
        <el-button 
          v-if="order.status === 'pending'"
          type="danger"
          @click="cancelOrder">
          取消订单
        </el-button>
        <el-button 
          v-if="order.status === 'completed' && !order.hasReviewed"
          type="primary"
          @click="showReviewDialog">
          <el-icon><EditPen /></el-icon>
          评价订单
        </el-button>
        <el-button 
          v-if="order.status === 'completed' && order.hasReviewed"
          type="success"
          plain
          @click="viewMyReview">
          <el-icon><View /></el-icon>
          查看评价
        </el-button>
        <el-button 
          v-if="order.status === 'completed'"
          type="primary"
          plain
          @click="reorder">
          再来一单
        </el-button>
      </div>
    </div>

    <!-- 增加订单状态进度条的样式，与图片保持一致 -->
    <div class="order-progress">
      <div class="progress-step">
        <div class="step-circle" :class="{ completed: order.status === 'completed' }"></div>
        <span class="step-label" :class="{ completed: order.status === 'completed' }">已完成</span>
      </div>
      <div class="progress-step">
        <div class="step-circle" :class="{ completed: order.status === 'completed' }"></div>
        <span class="step-label" :class="{ completed: order.status === 'completed' }">已完成</span>
      </div>
    </div>

    <!-- 添加与图片中类似的准备就绪通知区域样式 -->
    <div class="pickup-ready-notification" v-if="order.status === 'completed'">
      <div class="pickup-header">
        <el-icon><Check /></el-icon>
        <span>准备就绪</span>
      </div>
      <div class="pickup-location">
        <span>请到店取餐</span>
      </div>
      <el-button 
        class="show-qr-btn"
        @click="showQRCode">
        显示取餐码
      </el-button>
    </div>

    <!-- 评价弹窗 -->
    <el-dialog
      v-model="reviewDialogVisible"
      title="评价订单"
      width="90%"
      :max-width="600"
      :before-close="handleCloseReview"
      class="review-dialog">
      <ReviewForm
        v-if="reviewDialogVisible"
        :order-id="order.id"
        :user-id="getCurrentUserId()"
        :restaurant-id="orderRestaurantId"
        :window-id="orderWindowId"
        @success="handleReviewSuccess"
        @cancel="handleCloseReview" />
    </el-dialog>

    <!-- 查看评价弹窗 -->
    <el-dialog
      v-model="viewReviewDialogVisible"
      title="我的评价"
      width="90%"
      :max-width="600"
      class="view-review-dialog">
      <div v-if="myReview" class="review-display">
        <div class="review-header">
          <div class="rating-info">
            <span class="overall-rating">总评分：</span>
            <el-rate 
              v-model="myReview.rating" 
              disabled 
              show-score 
              text-color="#ff9900">
            </el-rate>
          </div>
          <div class="review-time">{{ formatTime(myReview.created_at) }}</div>
        </div>
        
        <div class="detail-ratings" v-if="hasDetailRatings(myReview)">
          <div class="rating-item">
            <span>口味：</span>
            <el-rate v-model="myReview.taste_rating" disabled size="small"></el-rate>
          </div>
          <div class="rating-item">
            <span>服务：</span>
            <el-rate v-model="myReview.service_rating" disabled size="small"></el-rate>
          </div>
          <div class="rating-item">
            <span>速度：</span>
            <el-rate v-model="myReview.speed_rating" disabled size="small"></el-rate>
          </div>
        </div>

        <div class="review-content">
          <h4>评价内容</h4>
          <p>{{ myReview.content }}</p>
        </div>

        <div class="review-tags" v-if="myReview.tagList && myReview.tagList.length > 0">
          <h4>评价标签</h4>
          <div class="tags">
            <el-tag v-for="tag in myReview.tagList" :key="tag" type="success" size="small">
              {{ tag }}
            </el-tag>
          </div>
        </div>

        <div class="review-images" v-if="myReview.imageList && myReview.imageList.length > 0">
          <h4>评价图片</h4>
          <div class="images">
            <el-image
              v-for="(image, index) in myReview.imageList"
              :key="index"
              :src="image"
              :preview-src-list="myReview.imageList"
              :initial-index="index"
              class="review-image"
              fit="cover">
            </el-image>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, Check, EditPen, View } from '@element-plus/icons-vue'
import { 
  getOrderDetailWithFullInfo, 
  cancelOrder, 
  reorderFromOrder,
  confirmOrder
} from '@/api/order'
import { 
  getOrderStatusLabel, 
  getOrderStatusType,
  getMealTypeLabel,
  getPaymentMethodLabel,
  formatAmount,
  formatDateTime
} from '@/utils/orderUtils'
import ReviewForm from '@/components/ReviewForm.vue'
import { canReviewOrder, getOrderReviews } from '@/api/review'
import { getUserInfo } from '@/utils/auth'

export default {
  name: 'OrderDetail',
  components: {
    ArrowLeft,
    Check,
    EditPen,
    View,
    ReviewForm
  },
  setup() {
    const route = useRoute()
    const router = useRouter()
  const loading = ref(false)
  const order = ref({})
    const reviewDialogVisible = ref(false)
    const viewReviewDialogVisible = ref(false)
    const myReview = ref(null)

    // 获取订单详情
    const fetchOrderDetail = async () => {
      loading.value = true
      try {
        const response = await getOrderDetailWithFullInfo(route.params.id)
        if (response.code === 200) {
          const data = response.data
          // 转换后端数据格式到前端需要的格式
          order.value = {
            id: data.order.id,
            orderNumber: data.order.orderNumber,
            status: data.order.status,
            createTime: data.order.createTime,
            completedTime: data.order.completedTime,
            // 关键：保存窗口/餐厅ID，供评价使用
            windowId: data.order.windowId || data.windowId,
            restaurantId: data.order.restaurantId || data.restaurantId,
            windowName: data.order.windowName,
            canteenName: data.order.canteenName,
            totalAmount: data.order.totalAmount,
            discountAmount: data.order.discountAmount || 0,
            actualAmount: data.order.actualAmount,
            mealType: data.mealType,
            reservedTime: data.order.pickupTime,
            paymentMethod: data.paymentMethod,
            remark: data.order.remark,
            dishes: data.dishes.map(dish => ({
              id: dish.id,
              name: dish.name,
              price: dish.price,
              quantity: dish.quantity,
              image_url: dish.image_url
            })),
            canCancel: data.canCancel,
            canConfirm: data.canConfirm,
            canReorder: data.canReorder
          }
          // 检查评价状态
          await checkReviewStatus()
        } else {
          ElMessage.error(response.message || '获取订单详情失败')
        }
      } catch (error) {
        console.error('获取订单详情失败:', error)
        ElMessage.error('获取订单详情失败')
      } finally {
        loading.value = false
      }
    }

    // 使用统一的工具函数处理状态标签等

    // 查看菜品详情
    const viewDishDetail = (dishId) => {
      router.push(`/student/dishes/${dishId}`)
    }

    // 取消订单
    const handleCancelOrder = async () => {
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

        const response = await cancelOrder(order.value.id)
        if (response.code === 200) {
          order.value.status = 'cancelled'
          ElMessage.success('订单已取消')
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

    // 再来一单
    const handleReorder = async () => {
      try {
        // 确认对话框
        await ElMessageBox.confirm(
          '是否将订单中的菜品重新加入购物车？',
          '再来一单',
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'info'
          }
        )

        // 显示加载状态
        loading.value = true

        const response = await reorderFromOrder(order.value.id)
        if (response.code === 200) {
          ElMessage.success({
            message: '已将菜品添加到购物车',
            duration: 2000
          })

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
            // 跳转到购物车页面
            router.push('/student/cart')
          }
        } else {
          ElMessage.error(response.message || '再来一单失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('再来一单失败:', error)
          ElMessage.error('操作失败，请重试')
        }
      } finally {
        loading.value = false
      }
    }

    // 返回上一页
    const goBack = () => {
      router.back()
    }

    // 显示取餐码
    const showQRCode = () => {
      // 实现显示取餐码的逻辑
      console.log('显示取餐码')
    }

    // 获取当前用户ID
    const getCurrentUserId = () => {
      const userInfo = getUserInfo()
      return userInfo?.id || null
    }

    // 检查是否已评价
    const checkReviewStatus = async () => {
      if (order.value.status === 'completed' && order.value.id) {
        try {
          const response = await canReviewOrder(order.value.id)
          // 学生端接口返回 { canReview, hasReviewed }
          const can = response?.data?.canReview
          order.value.hasReviewed = (can === false)
        } catch (error) {
          console.error('检查评价状态失败:', error)
        }
      }
    }

    // 兜底派生：确保评价包含窗口/餐厅ID
    const orderWindowId = computed(() => {
      const o = order.value || {}
      return (
        o.windowId || o.window_id || o.window?.id ||
        o.dishes?.[0]?.mainWindowId || o.dishes?.[0]?.windowId || o.items?.[0]?.windowId || null
      )
    })
    const orderRestaurantId = computed(() => {
      const o = order.value || {}
      return (
        o.restaurantId || o.restaurant_id || o.restaurant?.id ||
        o.dishes?.[0]?.restaurantId || o.items?.[0]?.restaurantId || null
      )
    })

    // 显示评价弹窗
    const showReviewDialog = () => {
      reviewDialogVisible.value = true
    }

    // 处理评价成功
    const handleReviewSuccess = () => {
      reviewDialogVisible.value = false
      order.value.hasReviewed = true
      ElMessage.success('评价提交成功！')
    }

    // 关闭评价弹窗
    const handleCloseReview = () => {
      reviewDialogVisible.value = false
    }

    // 查看我的评价
    const viewMyReview = async () => {
      try {
        const response = await getOrderReviews(order.value.id)
        if (response.success && response.data.length > 0) {
          // 找到当前用户的评价
          const userId = getCurrentUserId()
          myReview.value = response.data.find(review => review.user_id === userId)
          if (myReview.value) {
            viewReviewDialogVisible.value = true
          } else {
            ElMessage.warning('未找到您的评价')
          }
        } else {
          ElMessage.warning('未找到评价信息')
        }
      } catch (error) {
        console.error('获取评价失败:', error)
        ElMessage.error('获取评价失败')
      }
    }

    // 判断是否有详细评分
    const hasDetailRatings = (review) => {
      return review.taste_rating || review.service_rating || review.speed_rating
    }

    // 格式化时间
    const formatTime = (time) => {
      if (!time) return ''
      return new Date(time).toLocaleString('zh-CN')
    }

    onMounted(() => {
      fetchOrderDetail()
    })

    return {
      order,
      loading,
      getStatusLabel: getOrderStatusLabel,
      getStatusType: getOrderStatusType,
      getMealTypeLabel,
      getPaymentMethodLabel,
      formatAmount,
      formatDateTime,
      viewDishDetail,
      handleCancelOrder,
      handleReorder,
      goBack,
      showQRCode,
      reviewDialogVisible,
      viewReviewDialogVisible,
  orderWindowId,
  orderRestaurantId,
      myReview,
      getCurrentUserId,
      showReviewDialog,
      handleReviewSuccess,
      handleCloseReview,
      viewMyReview,
      hasDetailRatings,
      formatTime
    }
  }
}
</script>

<style scoped>
.order-detail {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
  background-color: #f8f9fb;
  min-height: 100vh;
  padding-bottom: 120px;
  animation: fadeIn 0.3s ease-out;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.back-button {
  margin-bottom: 24px;
  padding: 0 20px;
}

.custom-back-btn {
  height: auto;
  padding: 8px 0;
  transition: all 0.3s ease;
}

.back-content {
  display: flex;
  align-items: center;
  font-size: 15px;
  color: #606266;
}

.back-icon {
  margin-right: 8px;
  font-size: 16px;
  transition: transform 0.3s ease;
}

.back-text {
  position: relative;
  font-weight: 500;
}

.back-text::after {
  content: '';
  position: absolute;
  bottom: -2px;
  left: 0;
  width: 0;
  height: 2px;
  background-color: #409EFF;
  transition: width 0.3s ease;
}

.custom-back-btn:hover .back-content {
  color: #409EFF;
}

.custom-back-btn:hover .back-icon {
  transform: translateX(-4px);
}

.custom-back-btn:hover .back-text::after {
  width: 100%;
}

.detail-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
  animation: contentFadeIn 0.5s ease;
}

@keyframes contentFadeIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.status-card, .dishes-card, .order-info-card {
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.05);
  overflow: hidden;
  transition: all 0.3s ease;
  border: none;
  transform: translateZ(0);
  background-color: #ffffff;
}

.status-card:hover, .dishes-card:hover, .order-info-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.08);
}

.status-header {
  padding: 24px;
  background: linear-gradient(to right, #f0f6ff, #eef8ff);
  border-bottom: 1px solid rgba(232, 238, 245, 0.8);
}

.order-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.order-number {
  margin: 0;
  font-size: 20px;
  color: #303133;
  font-weight: 600;
  position: relative;
  display: inline-block;
}

.order-number::after {
  content: '';
  position: absolute;
  bottom: -4px;
  left: 0;
  width: 40px;
  height: 3px;
  background: var(--el-color-primary);
  border-radius: 3px;
}

.status-tag {
  font-size: 14px;
  padding: 0 16px;
  height: 32px;
  line-height: 30px;
  border-radius: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  font-weight: 500;
}

.order-time {
  color: #909399;
  font-size: 14px;
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding-top: 8px;
}

.time-item {
  margin-bottom: 8px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.time-item .label {
  color: #909399;
  width: auto;
  margin-right: 4px;
}

.time-item .value {
  color: #606266;
  font-weight: 500;
}

.time-item:last-child {
  margin-bottom: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 18px 24px;
  background: linear-gradient(to right, #fbfdff, #f7fafd);
  border-bottom: 1px solid rgba(232, 238, 245, 0.8);
}

.card-header h3 {
  margin: 0;
  font-size: 18px;
  color: #303133;
  font-weight: 600;
  position: relative;
  display: inline-block;
  padding-left: 12px;
}

.card-header h3::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 4px;
  height: 18px;
  background: var(--el-color-primary);
  border-radius: 2px;
}

.window-name {
  color: #606266;
  font-size: 14px;
  background: rgba(64, 158, 255, 0.1);
  padding: 6px 14px;
  border-radius: 20px;
  font-weight: 500;
}

.dishes-list {
  margin-bottom: 24px;
}

.dish-item {
  display: flex;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid #eef2f8;
  transition: all 0.3s ease;
}

.dish-item:hover {
  background: #f9fafc;
}

.dish-item:last-child {
  border-bottom: none;
}

.dish-image {
  width: 90px;
  height: 90px;
  border-radius: 12px;
  margin-right: 20px;
  cursor: pointer;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  object-fit: cover;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.dish-image:hover {
  transform: scale(1.05);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.15);
}

.image-placeholder {
  width: 90px;
  height: 90px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f8f9fb;
  color: #909399;
  font-size: 13px;
  border-radius: 12px;
}

.dish-info {
  flex: 1;
}

.dish-name {
  margin: 0 0 10px;
  font-size: 17px;
  color: #303133;
  font-weight: 600;
}

.dish-meta {
  color: #606266;
  display: flex;
  align-items: center;
  gap: 16px;
}

.dish-price {
  color: #ff6b6b;
  font-weight: 600;
  font-size: 16px;
}

.dish-quantity {
  background: #f8f9fb;
  padding: 4px 12px;
  border-radius: 16px;
  font-size: 14px;
  color: #606266;
  font-weight: 500;
}

.dish-subtotal {
  font-size: 18px;
  color: #ff6b6b;
  font-weight: bold;
}

.price-summary {
  padding: 24px;
  background: #f9fafc;
  border-radius: 12px;
  margin: 0 24px 24px;
  box-shadow: inset 0 0 8px rgba(0, 0, 0, 0.03);
}

.price-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 16px;
  color: #606266;
  font-size: 15px;
}

.price-item.total {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px dashed #e4e7ed;
  color: #303133;
  font-weight: bold;
  font-size: 16px;
}

.discount {
  color: #67c23a;
  font-weight: 500;
}

.final-price {
  color: #ff6b6b;
  font-size: 22px;
  font-weight: 700;
}

.order-info-card {
  margin-bottom: 16px;
}

.info-list {
  padding: 24px;
}

.info-item {
  margin-bottom: 20px;
  display: flex;
  align-items: baseline;
}

.info-item:last-child {
  margin-bottom: 0;
}

.label {
  color: #909399;
  width: 120px;
  flex-shrink: 0;
  font-size: 15px;
}

.value {
  color: #303133;
  flex: 1;
  font-size: 15px;
  font-weight: 500;
}

.action-buttons {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 30px;
  margin-bottom: 16px;
}

.action-buttons .el-button {
  transition: all 0.3s ease;
  padding: 12px 30px;
  font-size: 16px;
  height: 46px;
  border-radius: 23px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  font-weight: 500;
}

.action-buttons .el-button--primary {
  background: linear-gradient(135deg, #409eff, #2c88e7);
  border-color: #409eff;
  box-shadow: 0 4px 16px rgba(64, 158, 255, 0.25);
}

.action-buttons .el-button--danger {
  background: linear-gradient(135deg, #f56c6c, #e64242);
  border-color: #f56c6c;
  box-shadow: 0 4px 16px rgba(245, 108, 108, 0.25);
}

.action-buttons .el-button:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.15);
  opacity: 0.95;
}

.action-buttons .el-button:active {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.detail-content[v-loading="true"] {
  min-height: 60vh;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* 优化订单状态进度条 */
.order-progress {
  display: flex;
  justify-content: space-between;
  margin: 30px 0;
  padding: 16px 30px;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.05);
  position: relative;
  animation: fadeInUp 0.6s ease;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.progress-step {
  display: flex;
  flex-direction: column;
  align-items: center;
  position: relative;
  flex: 1;
  z-index: 2;
}

.progress-step:not(:last-child)::after {
  content: '';
  position: absolute;
  top: 16px;
  left: 50%;
  width: 100%;
  height: 3px;
  background-color: #e9ecef;
  z-index: 1;
}

.progress-step.completed:not(:last-child)::after {
  background-color: #67c23a;
  box-shadow: 0 0 6px rgba(103, 194, 58, 0.3);
}

.step-circle {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background-color: #fff;
  border: 2px solid #e9ecef;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 12px;
  position: relative;
  z-index: 2;
  transition: all 0.3s ease;
}

.step-circle.completed {
  background-color: #67c23a;
  border-color: #67c23a;
  color: #fff;
  box-shadow: 0 4px 12px rgba(103, 194, 58, 0.3);
}

.step-circle.active {
  border-color: #67c23a;
  color: #67c23a;
}

.step-label {
  font-size: 15px;
  color: #909399;
  transition: all 0.3s ease;
}

.step-label.completed, .step-label.active {
  color: #67c23a;
  font-weight: 600;
}

/* 优化准备就绪通知区域 */
.pickup-ready-notification {
  margin: 24px 0;
  padding: 24px;
  background-color: #f0f9eb;
  border-radius: 16px;
  border: 1px solid #e1f3d8;
  display: flex;
  flex-direction: column;
  align-items: center;
  box-shadow: 0 6px 20px rgba(103, 194, 58, 0.1);
  animation: pulseGlow 2s infinite alternate;
}

@keyframes pulseGlow {
  from {
    box-shadow: 0 6px 20px rgba(103, 194, 58, 0.1);
  }
  to {
    box-shadow: 0 8px 30px rgba(103, 194, 58, 0.2);
  }
}

.pickup-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
  color: #67c23a;
  font-weight: 600;
  font-size: 20px;
}

.pickup-header .el-icon {
  font-size: 24px;
  background: rgba(103, 194, 58, 0.2);
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.pickup-location {
  margin-bottom: 20px;
  text-align: center;
  font-size: 16px;
  color: #606266;
  background: rgba(255, 255, 255, 0.6);
  padding: 10px 24px;
  border-radius: 20px;
  font-weight: 500;
}

.show-qr-btn {
  width: 100%;
  max-width: 300px;
  height: 46px;
  background: linear-gradient(135deg, #67c23a, #5daf34);
  border-color: #67c23a;
  border-radius: 23px;
  font-size: 16px;
  font-weight: 600;
  box-shadow: 0 6px 16px rgba(103, 194, 58, 0.25);
  margin-bottom: 8px;
  transition: all 0.3s ease;
}

.show-qr-btn:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 20px rgba(103, 194, 58, 0.3);
  background: linear-gradient(135deg, #70cf3f, #67c23a);
}

.show-qr-btn:active {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(103, 194, 58, 0.2);
}

/* 优化移动端样式 */
@media (max-width: 768px) {
  .order-detail {
    padding: 16px;
    padding-bottom: 140px;
  }

  .back-button {
    margin-bottom: 20px;
    padding: 0 8px;
  }

  .status-header, .info-list {
    padding: 20px;
  }

  .card-header {
    padding: 16px 20px;
  }

  .order-info {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }

  .status-tag {
    margin-top: 8px;
    align-self: flex-start;
  }

  .dish-item {
    padding: 16px 20px;
    flex-direction: column;
    align-items: flex-start;
  }

  .dish-image {
    margin-bottom: 16px;
    width: 100%;
    height: 180px;
    object-fit: cover;
    margin-right: 0;
  }

  .dish-info {
    width: 100%;
    margin-bottom: 12px;
  }

  .dish-meta {
    justify-content: space-between;
    width: 100%;
  }

  .dish-subtotal {
    align-self: flex-end;
    margin-top: 8px;
  }

  .price-summary {
    margin: 0 16px 16px;
    padding: 20px;
  }

  .action-buttons {
    flex-direction: column;
    padding: 0 16px;
    gap: 12px;
  }

  .action-buttons .el-button {
    width: 100%;
    padding: 10px 20px;
    font-size: 15px;
    height: 42px;
  }

  .info-item {
    flex-direction: column;
    gap: 6px;
  }

  .label {
    width: 100%;
    margin-bottom: 4px;
  }

  .show-qr-btn {
    margin-bottom: 16px;
    height: 42px;
    font-size: 15px;
  }
  
  .order-progress {
    padding: 12px 16px;
    margin: 20px 0;
  }
  
  .progress-step:not(:last-child)::after {
    width: 90%;
  }
  
  .step-circle {
    width: 30px;
    height: 30px;
  }
  
  .step-label {
    font-size: 13px;
  }
  
  .pickup-ready-notification {
    padding: 20px;
  }
  
  .pickup-header {
    font-size: 18px;
  }
  
  .pickup-location {
    font-size: 15px;
    padding: 8px 16px;
  }
}

@media (prefers-color-scheme: dark) {
  .order-detail {
    background-color: #1a1a1a;
  }
  
  .status-card, .dishes-card, .order-info-card, .order-progress {
    background-color: #2c2c2c;
    border-color: #414243;
  }
  
  .status-header, .card-header {
    background: #252525;
    border-color: #414243;
  }
  
  .dish-item {
    border-color: #414243;
  }
  
  .dish-item:hover {
    background: #252525;
  }
  
  .image-placeholder {
    background: #252525;
    color: #a0a0a0;
  }
  
  .price-summary {
    background: #252525;
  }
  
  .price-item.total {
    border-color: #414243;
  }
  
  .dish-quantity {
    background: #323232;
  }
}

/* 评价相关样式 */
.review-dialog, .view-review-dialog {
  border-radius: 16px;
}

.review-dialog :deep(.el-dialog__body),
.view-review-dialog :deep(.el-dialog__body) {
  padding: 0;
}

.review-display {
  padding: 20px;
}

.review-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #ebeef5;
}

.rating-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.overall-rating {
  font-weight: 500;
  color: #333;
}

.review-time {
  font-size: 12px;
  color: #999;
}

.detail-ratings {
  margin-bottom: 20px;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
}

.detail-ratings .rating-item {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}

.detail-ratings .rating-item:last-child {
  margin-bottom: 0;
}

.detail-ratings .rating-item span {
  width: 40px;
  font-size: 14px;
  color: #666;
}

.review-content {
  margin-bottom: 20px;
}

.review-content h4 {
  font-size: 16px;
  color: #333;
  margin: 0 0 10px 0;
}

.review-content p {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
  margin: 0;
  white-space: pre-wrap;
}

.review-tags {
  margin-bottom: 20px;
}

.review-tags h4 {
  font-size: 16px;
  color: #333;
  margin: 0 0 10px 0;
}

.review-tags .tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.review-images h4 {
  font-size: 16px;
  color: #333;
  margin: 0 0 10px 0;
}

.review-images .images {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.review-image {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  cursor: pointer;
  transition: transform 0.3s ease;
}

.review-image:hover {
  transform: scale(1.05);
}

/* 移动端适配 */
@media (max-width: 768px) {
  .review-display {
    padding: 16px;
  }

  .review-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }

  .rating-info {
    flex-direction: column;
    align-items: flex-start;
  }

  .overall-rating {
    margin-bottom: 8px;
  }

  .review-time {
    font-size: 14px;
  }

  .detail-ratings {
    margin-bottom: 16px;
  }

  .detail-ratings .rating-item {
    flex-direction: column;
    align-items: flex-start;
  }

  .detail-ratings .rating-item span {
    width: 100%;
  }

  .review-content {
    margin-bottom: 16px;
  }

  .review-content h4 {
    margin-bottom: 8px;
  }

  .review-content p {
    margin: 0;
  }

  .review-tags {
    margin-bottom: 16px;
  }

  .review-tags h4 {
    margin-bottom: 8px;
  }

  .review-tags .tags {
    flex-wrap: nowrap;
  }

  .review-images {
    margin-bottom: 16px;
  }

  .review-images h4 {
    margin-bottom: 8px;
  }

  .review-images .images {
    flex-wrap: nowrap;
  }

  .review-image {
    width: 100%;
    height: 180px;
    object-fit: cover;
    margin-bottom: 16px;
  }
}
</style> 