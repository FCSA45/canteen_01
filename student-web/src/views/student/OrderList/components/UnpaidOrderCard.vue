<template>
  <div class="unpaid-order-card">
    <div class="order-header">
      <div class="order-info">
        <span class="order-number">订单号：{{ order.orderNumber }}</span>
        <span class="order-time">{{ formatTime(order.createTime) }}</span>
      </div>
      <div class="order-status">
        <el-tag type="warning" size="small">待支付</el-tag>
      </div>
    </div>
    
    <div class="order-content">
      <div class="restaurant-info">
        <span class="restaurant-name">{{ order.canteenName }}</span>
        <span class="window-name">{{ order.windowName }}</span>
      </div>
      
      <div class="dish-list">
        <div 
          v-for="dish in order.dishes" 
          :key="dish.id"
          class="dish-item"
        >
          <img 
            :src="dish.image_url || '/images/default-dish.jpg'" 
            :alt="dish.name"
            class="dish-image"
          />
          <div class="dish-info">
            <span class="dish-name">{{ dish.name }}</span>
            <span class="dish-specs" v-if="dish.specifications">
              {{ formatSpecifications(dish.specifications) }}
            </span>
            <div class="dish-price">
              <span class="price">￥{{ dish.price }}</span>
              <span class="quantity">×{{ dish.quantity }}</span>
            </div>
          </div>
        </div>
      </div>
      
      <div class="order-summary">
        <div class="pickup-time" v-if="order.pickupTime">
          <span class="label">取餐时间：</span>
          <span class="time">{{ formatPickupTime(order.pickupTime) }}</span>
        </div>
        <div class="pickup-location">
          <span class="label">取餐地点：</span>
          <span class="location">{{ order.pickupLocation }}</span>
        </div>
        <div class="total-amount">
          <span class="label">应付金额：</span>
          <span class="amount">￥{{ order.actualAmount }}</span>
        </div>
      </div>
    </div>
    
    <div class="order-footer">
      <div class="countdown" v-if="!order.isExpired">
        <el-icon class="countdown-icon"><Clock /></el-icon>
        <span class="countdown-text">剩余支付时间：{{ formatCountdown(remainingTime) }}</span>
      </div>
      <div class="expired-notice" v-else>
        <el-icon class="expired-icon"><Warning /></el-icon>
        <span class="expired-text">订单已超时，请重新下单</span>
      </div>
      
      <div class="action-buttons">
        <el-button 
          size="small" 
          @click="handleCancel"
          :loading="cancelLoading"
        >
          取消订单
        </el-button>
        <el-button 
          type="primary" 
          size="small" 
          @click="handlePay"
          :disabled="order.isExpired"
          :loading="payLoading"
        >
          {{ order.isExpired ? '已超时' : '立即支付' }}
        </el-button>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Clock, Warning } from '@element-plus/icons-vue'
import { cancelOrder } from '@/api/user'

export default {
  name: 'UnpaidOrderCard',
  components: {
    Clock,
    Warning
  },
  props: {
    order: {
      type: Object,
      required: true
    }
  },
  emits: ['pay', 'cancel', 'refresh'],
  setup(props, { emit }) {
    const remainingTime = ref(props.order.remainingTime || 0)
    const cancelLoading = ref(false)
    const payLoading = ref(false)
    let countdownTimer = null
    
    // 格式化时间
    const formatTime = (time) => {
      if (!time) return ''
      const date = new Date(time)
      return date.toLocaleString('zh-CN', {
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      })
    }
    
    // 格式化取餐时间
    const formatPickupTime = (time) => {
      if (!time) return ''
      const date = new Date(time)
      return date.toLocaleString('zh-CN', {
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      })
    }
    
    // 格式化规格
    const formatSpecifications = (specs) => {
      if (!specs) return ''
      if (typeof specs === 'string') return specs
      if (typeof specs === 'object') {
        return Object.entries(specs)
          .map(([key, value]) => `${key}: ${value}`)
          .join(', ')
      }
      return ''
    }
    
    // 格式化倒计时
    const formatCountdown = (seconds) => {
      if (seconds <= 0) return '00:00'
      const minutes = Math.floor(seconds / 60)
      const remainingSeconds = seconds % 60
      return `${minutes.toString().padStart(2, '0')}:${remainingSeconds.toString().padStart(2, '0')}`
    }
    
    // 处理支付
    const handlePay = () => {
      if (props.order.isExpired) {
        ElMessage.warning('订单已超时，无法支付')
        return
      }
      
      payLoading.value = true
      emit('pay', props.order)
      
      // 模拟支付完成后重置loading状态
      setTimeout(() => {
        payLoading.value = false
      }, 2000)
    }
    
    // 处理取消订单
    const handleCancel = async () => {
      try {
        await ElMessageBox.confirm(
          '确定要取消这个订单吗？',
          '取消订单',
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )
        
        cancelLoading.value = true
        
        const result = await cancelOrder(props.order.id, '用户主动取消')
        
        if (result.code === 200) {
          ElMessage.success('订单取消成功')
          emit('cancel', props.order)
          emit('refresh')
        } else {
          ElMessage.error(result.message || '取消订单失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('取消订单失败:', error)
          ElMessage.error('取消订单失败')
        }
      } finally {
        cancelLoading.value = false
      }
    }
    
    // 启动倒计时
    const startCountdown = () => {
      if (countdownTimer) {
        clearInterval(countdownTimer)
      }
      
      countdownTimer = setInterval(() => {
        if (remainingTime.value > 0) {
          remainingTime.value--
        } else {
          clearInterval(countdownTimer)
          // 通知父组件刷新数据
          emit('refresh')
        }
      }, 1000)
    }
    
    onMounted(() => {
      if (!props.order.isExpired && remainingTime.value > 0) {
        startCountdown()
      }
    })
    
    onUnmounted(() => {
      if (countdownTimer) {
        clearInterval(countdownTimer)
      }
    })
    
    return {
      remainingTime,
      cancelLoading,
      payLoading,
      formatTime,
      formatPickupTime,
      formatSpecifications,
      formatCountdown,
      handlePay,
      handleCancel
    }
  }
}
</script>

<style scoped>
.unpaid-order-card {
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  margin-bottom: 16px;
  overflow: hidden;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  border-bottom: 1px solid #f0f0f0;
}

.order-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.order-number {
  font-weight: 500;
  color: #333;
}

.order-time {
  font-size: 12px;
  color: #999;
}

.order-content {
  padding: 16px;
}

.restaurant-info {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
}

.restaurant-name {
  font-weight: 500;
  color: #333;
}

.window-name {
  font-size: 14px;
  color: #666;
}

.dish-list {
  margin-bottom: 16px;
}

.dish-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 0;
  border-bottom: 1px solid #f5f5f5;
}

.dish-item:last-child {
  border-bottom: none;
}

.dish-image {
  width: 48px;
  height: 48px;
  border-radius: 4px;
  object-fit: cover;
}

.dish-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.dish-name {
  font-weight: 500;
  color: #333;
}

.dish-specs {
  font-size: 12px;
  color: #999;
}

.dish-price {
  display: flex;
  align-items: center;
  gap: 8px;
}

.price {
  font-weight: 500;
  color: #ff4757;
}

.quantity {
  font-size: 14px;
  color: #666;
}

.order-summary {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 12px;
  background: #f8f9fa;
  border-radius: 4px;
}

.order-summary > div {
  display: flex;
  align-items: center;
  gap: 8px;
}

.label {
  font-size: 14px;
  color: #666;
  min-width: 80px;
}

.time,
.location {
  font-size: 14px;
  color: #333;
}

.amount {
  font-weight: 500;
  color: #ff4757;
  font-size: 16px;
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  border-top: 1px solid #f0f0f0;
  background: #fafafa;
}

.countdown {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #ff4757;
}

.countdown-icon {
  font-size: 16px;
}

.countdown-text {
  font-size: 14px;
  font-weight: 500;
}

.expired-notice {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #999;
}

.expired-icon {
  font-size: 16px;
}

.expired-text {
  font-size: 14px;
}

.action-buttons {
  display: flex;
  gap: 8px;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: #999;
}

.empty-icon {
  color: #ddd;
  margin-bottom: 16px;
}

.loading-container,
.error-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px;
  color: #666;
}

.loading-icon {
  animation: spin 1s linear infinite;
  margin-bottom: 16px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.error-icon {
  color: #ff4757;
  margin-bottom: 16px;
}

.unpaid-orders-list {
  padding: 0 16px;
}

@media (max-width: 768px) {
  .order-footer {
    flex-direction: column;
    gap: 12px;
    align-items: stretch;
  }
  
  .action-buttons {
    justify-content: center;
  }
  
  .unpaid-orders-list {
    padding: 0 8px;
  }
}
</style> 