<!-- 进行中订单列表组件 -->
<template>
  <div class="orders-list">
    <div v-if="orders.length === 0 && !loading" class="empty-placeholder">
      <el-icon><Document /></el-icon>
      <p>暂无进行中订单</p>
    </div>
    
    <div v-else-if="loading" class="loading-placeholder">
      <el-icon class="is-loading"><Loading /></el-icon>
      <p>加载中...</p>
    </div>
    
    <div v-else v-for="order in orders" :key="order.id" class="order-card processing-order">
      <div class="order-header">
        <div class="order-info">
          <span class="order-number">订单号: {{ order.order_no || order.orderNo || 'N/A' }}</span>
          <span class="order-time">{{ formatOrderTime(order.accept_time || order.acceptTime || order.created_at || order.createTime) }}</span>
        </div>
        <div class="order-status">
          <el-tag size="small" type="warning">进行中</el-tag>
        </div>
      </div>
      
      <div class="order-content">
        <div class="order-customer">
          <div class="customer-info">
            <span class="customer-name">{{ order.customerName || order.customer_name || '未知用户' }}</span>
            <span class="order-identifier">订单: {{ order.order_no || order.orderNo || 'N/A' }}</span>
            <span class="meal-info">
              <span class="dining-type">{{ getDiningTypeText(order.meal_type || order.mealType) }}</span>
              <span class="pickup-time">{{ formatPickupTime(order.pickup_time || order.pickupTime) || order.meal_time || order.mealTime || '未设置取餐时间' }}</span>
            </span>
          </div>
          <div class="order-timer">
            <el-icon><Timer /></el-icon>
            <span>{{ order.elapsedTime || calculateElapsedTime(order.accept_time || order.acceptTime || order.created_at || order.createTime) }}</span>
          </div>
        </div>
        
        <div class="order-items">
          <div v-for="item in (order.items || [])" :key="item.id" class="order-item">
            <div class="item-info">
              <span class="item-name">{{ item.dish_name || item.name || '未知菜品' }}</span>
              <span class="item-price">¥{{ item.price || 0 }}</span>
            </div>
            <div class="item-quantity">x{{ item.quantity || 0 }}</div>
          </div>
        </div>
        
        <div class="order-remarks" v-if="order.remark">
          <span class="remark-label">备注:</span>
          <span class="remark-content">{{ order.remark }}</span>
        </div>
      </div>
      
      <div class="order-footer">
        <el-button 
          size="small" 
          type="success" 
          @click="handleComplete(order)" 
          :loading="order.completing"
          :disabled="!canCompleteOrder(order)"
        >
          {{ getCompleteButtonText(order) }}
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, defineProps, defineEmits } from 'vue'
import { Document, Loading, Timer } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { windowOrderAPI } from '@/api/windowOrder'

const props = defineProps({
  orders: {
    type: Array,
    default: () => []
  },
  loading: {
    type: Boolean,
    default: false
  },
  windowId: {
    type: Number,
    required: true
  }
})

const emit = defineEmits(['complete', 'refresh'])

// 定时器相关
let timeInterval = null

// 格式化订单时间
const formatOrderTime = (timestamp) => {
  const date = new Date(timestamp)
  const hours = date.getHours().toString().padStart(2, '0')
  const minutes = date.getMinutes().toString().padStart(2, '0')
  return `${hours}:${minutes}`
}

// 格式化取餐时间
const formatPickupTime = (pickupTime) => {
  if (!pickupTime) return null
  const date = new Date(pickupTime)
  if (isNaN(date.getTime())) return null
  
  const month = (date.getMonth() + 1).toString().padStart(2, '0')
  const day = date.getDate().toString().padStart(2, '0')
  const hours = date.getHours().toString().padStart(2, '0')
  const minutes = date.getMinutes().toString().padStart(2, '0')
  return `${month}-${day} ${hours}:${minutes}`
}

// 计算经过时间
const calculateElapsedTime = (acceptTime) => {
  if (!acceptTime) return '0分钟'
  
  const now = new Date().getTime()
  const accept = new Date(acceptTime).getTime()
  const elapsed = Math.floor((now - accept) / (1000 * 60)) // 分钟
  
  if (elapsed < 60) {
    return `${elapsed}分钟`
  } else {
    const hours = Math.floor(elapsed / 60)
    const minutes = elapsed % 60
    return `${hours}小时${minutes}分钟`
  }
}

// 更新所有订单的经过时间
const updateElapsedTimes = () => {
  props.orders.forEach(order => {
    if (order.accept_time || order.acceptTime || order.created_at || order.createTime) {
      order.elapsedTime = calculateElapsedTime(order.accept_time || order.acceptTime || order.created_at || order.createTime)
    }
  })
}

// 获取就餐方式文本
const getDiningTypeText = (mealType) => {
  const diningTypeMap = {
    'dine_in': '堂食',
    'takeout': '外带',
    'take_out': '外带'  // 兼容不同的命名方式
  }
  return diningTypeMap[mealType] || mealType || '未知'
}

// 检查订单是否可以完成制作
const canCompleteOrder = (order) => {
  // 只有制作中的订单才能完成制作
  return order.status === 'preparing'
}

// 获取完成按钮文本
const getCompleteButtonText = (order) => {
  if (order.status === 'ready') {
    return '已完成制作'
  } else if (order.status === 'completed') {
    return '订单已完成'
  } else if (order.status === 'preparing') {
    return '完成制作'
  } else {
    return '无法操作'
  }
}

// 完成订单处理
const handleComplete = async (order) => {
  try {
    // 检查订单状态
    if (!canCompleteOrder(order)) {
      if (order.status === 'ready') {
        ElMessage.info('订单制作已完成，等待顾客取餐')
      } else if (order.status === 'completed') {
        ElMessage.info('订单已完成，无需重复操作')
      } else {
        ElMessage.warning(`订单当前状态为 ${order.status}，无法完成制作`)
      }
      return
    }

    // 设置单个订单的loading状态
    order.completing = true
    
    // 确认完成制作
    await ElMessageBox.confirm(
      `确认完成订单 ${order.order_no || order.orderNo || 'N/A'} 的制作吗？完成后订单状态将变为"待取餐"。`,
      '完成制作确认',
      {
        confirmButtonText: '确认完成',
        cancelButtonText: '取消',
        type: 'success'
      }
    )

    // 使用windowOrderAPI，将订单状态改为ready（待取餐）
    const response = await windowOrderAPI.completeOrder(order.id, props.windowId)
    
    if (response.code === 200) {
      ElMessage.success('订单制作完成，等待顾客取餐')
      // 更新本地订单状态
      order.status = 'ready'
      emit('complete', order)
      emit('refresh') // 刷新列表
    } else {
      throw new Error(response.message || '完成订单失败')
    }
  } catch (error) {
    if (error !== 'cancel') { // 用户取消操作不显示错误
      console.error('完成订单失败:', error)
      
      // 根据错误信息提供更友好的提示
      if (error.message && error.message.includes('订单状态不允许完成')) {
        ElMessage.warning('订单状态已发生变化，请刷新页面查看最新状态')
        emit('refresh') // 刷新列表以获取最新状态
      } else {
        ElMessage.error(error.message || '完成订单失败，请重试')
      }
    }
  } finally {
    order.completing = false
  }
}

// 组件挂载时启动定时器
onMounted(() => {
  updateElapsedTimes()
  timeInterval = setInterval(updateElapsedTimes, 60000) // 每分钟更新一次
})

// 组件卸载时清除定时器
onUnmounted(() => {
  if (timeInterval) {
    clearInterval(timeInterval)
    timeInterval = null
  }
})
</script>

<style scoped>
/* 订单列表样式 */
.order-card {
  background: #fff;
  border-radius: 12px;
  margin-bottom: 16px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  overflow: hidden;
  transition: all 0.3s ease;
  border: none;
  position: relative;
}

.order-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  transform: translateY(-2px);
}

/* 状态色彩指示条 */
.processing-order {
  border-left: 4px solid #e6a23c;
}

.order-header {
  padding: 12px 15px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #fafafa;
  border-bottom: 1px solid #f0f0f0;
}

.order-info {
  display: flex;
  align-items: center;
}

.order-number {
  font-weight: 600;
  font-size: 14px;
  color: #333;
}

.order-time {
  font-size: 13px;
  color: #999;
  margin-left: 10px;
}

/* 状态标签 */
.order-status :deep(.el-tag) {
  border-radius: 4px;
  font-weight: 500;
  padding: 2px 8px;
}

.order-content {
  padding: 15px;
}

/* 客户信息和总价 */
.order-customer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.customer-info {
  display: flex;
  align-items: center;
}

.customer-name {
  font-size: 14px;
  font-weight: 500;
  color: #333;
}

.order-identifier {
  font-size: 12px;
  color: #999;
  margin-left: 8px;
}

.meal-info {
  display: flex;
  align-items: center;
  margin-left: 8px;
}

.dining-type {
  background: #f0f7ff;
  color: #1a6fc9;
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 4px;
  margin-right: 6px;
}

.pickup-time {
  background: #f0f9ff;
  color: #0369a1;
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 4px;
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 订单计时显示 */
.order-timer {
  display: flex;
  align-items: center;
  background: #fef5eb;
  color: #e6a23c;
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.order-timer .el-icon {
  margin-right: 4px;
  font-size: 14px;
}

/* 订单商品列表 */
.order-items {
  background: #fcfcfc;
  border-radius: 8px;
  padding: 8px 12px;
  margin-bottom: 12px;
}

.order-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 6px 0;
  border-bottom: 1px dashed #f0f0f0;
}

.order-item:last-child {
  border-bottom: none;
}

.item-info {
  display: flex;
  align-items: center;
}

.item-name {
  font-size: 14px;
  color: #333;
}

.item-price {
  color: #666;
  margin-left: 8px;
  font-size: 13px;
}

.item-quantity {
  background: #f5f5f5;
  color: #666;
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
}

/* 备注区域 */
.order-remarks {
  background: #fff9f9;
  padding: 10px 12px;
  border-radius: 8px;
  border-left: 3px solid #ffccc7;
  margin-bottom: 0;
}

.remark-label {
  font-weight: 600;
  font-size: 13px;
  color: #ff6b61;
  margin-right: 6px;
}

.remark-content {
  font-size: 13px;
  color: #666;
  line-height: 1.5;
}

/* 底部按钮区域 */
.order-footer {
  padding: 12px 15px;
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 10px;
  background: #fafafa;
  border-top: 1px solid #f0f0f0;
}

/* 按钮样式优化 */
.order-footer :deep(.el-button) {
  border-radius: 20px;
  padding: 8px 16px;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.2s ease;
}

.order-footer :deep(.el-button--success) {
  background: #67c23a;
  border: 1px solid #67c23a;
}

.order-footer :deep(.el-button:hover) {
  transform: translateY(-1px);
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
  opacity: 0.95;
}

.order-footer :deep(.el-button:active) {
  transform: translateY(0);
  opacity: 0.9;
}

/* 空状态优化 */
.empty-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  color: #909399;
}

.empty-placeholder .el-icon {
  font-size: 48px;
  margin-bottom: 12px;
  color: #dcdfe6;
}

/* 加载状态优化 */
.loading-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  color: #909399;
}

.loading-placeholder .el-icon {
  font-size: 24px;
  margin-bottom: 12px;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .order-header {
    padding: 10px 12px;
  }
  
  .order-content {
    padding: 12px;
  }
  
  .order-footer {
    padding: 10px 12px;
  }
  
  .order-footer :deep(.el-button) {
    padding: 6px 12px;
    font-size: 13px;
  }
}
</style> 