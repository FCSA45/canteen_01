<!-- 待处理订单列表组件 -->
<template>
  <div class="orders-list">
    <div v-if="orders.length === 0 && !loading" class="empty-placeholder">
      <el-icon><Document /></el-icon>
      <p>暂无待处理订单</p>
    </div>
    
    <div v-else-if="loading" class="loading-placeholder">
      <el-icon class="is-loading"><Loading /></el-icon>
      <p>加载中...</p>
    </div>
    
    <div v-else v-for="order in orders" :key="order.id" class="order-card pending-order">
      <div class="order-header">
        <div class="order-info">
          <span class="order-number">订单号: {{ order.order_no || order.orderNo || 'N/A' }}</span>
          <span class="order-time">{{ formatOrderTime(order.created_at || order.createTime) }}</span>
        </div>
        <div class="order-status">
          <el-tag size="small" type="danger">待处理</el-tag>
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
          <div class="order-amount">
            <span class="amount-label">总计:</span>
            <span class="amount-value">¥{{ order.total_amount || order.totalAmount || 0 }}</span>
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
        <el-button size="small" type="danger" @click="handleReject(order)" :loading="order.rejecting">拒单</el-button>
        <el-button size="small" type="primary" @click="handleAccept(order)" :loading="order.accepting">接单</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, defineProps, defineEmits } from 'vue'
import { Document, Loading } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { mobileOrderAPI } from '@/api/mobileOrder'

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

const emit = defineEmits(['accept', 'reject', 'refresh'])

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

// 获取就餐方式文本
const getDiningTypeText = (mealType) => {
  const diningTypeMap = {
    'dine_in': '堂食',
    'takeout': '外带',
    'take_out': '外带'  // 兼容不同的命名方式
  }
  return diningTypeMap[mealType] || mealType || '未知'
}

// 接单处理
const handleAccept = async (order) => {
  try {
    // 设置单个订单的loading状态
    order.accepting = true
    
    // 询问预计制作时间
    const { value: estimatedTime } = await ElMessageBox.prompt(
      '请输入预计制作时间（分钟）',
      '接单确认',
      {
        confirmButtonText: '确定接单',
        cancelButtonText: '取消',
        inputPattern: /^\d+$/,
        inputErrorMessage: '请输入有效的分钟数',
        inputValue: '15'
      }
    )

    const acceptData = {
      windowId: props.windowId,
      estimatedTime: parseInt(estimatedTime),
      remark: '已接单，正在准备制作'
    }

    const response = await mobileOrderAPI.acceptOrder(order.id, acceptData)
    
    if (response.code === 200) {
      ElMessage.success('接单成功')
      emit('accept', order)
      emit('refresh') // 刷新列表
    } else {
      throw new Error(response.message || '接单失败')
    }
  } catch (error) {
    if (error !== 'cancel') { // 用户取消操作不显示错误
      console.error('接单失败:', error)
      ElMessage.error(error.message || '接单失败')
    }
  } finally {
    order.accepting = false
  }
}

// 拒单处理
const handleReject = async (order) => {
  try {
    // 设置单个订单的loading状态
    order.rejecting = true
    
    // 询问拒单原因
    const { value: reason } = await ElMessageBox.prompt(
      '请输入拒单原因',
      '拒单确认',
      {
        confirmButtonText: '确定拒单',
        cancelButtonText: '取消',
        inputPlaceholder: '如：菜品已售完、制作时间过长等',
        inputValidator: (value) => {
          if (!value || value.trim() === '') {
            return '请输入拒单原因'
          }
          return true
        }
      }
    )

    const rejectData = {
      reason: reason,
      remark: '商家拒单',
      refund: true // 自动退款
    }

    const response = await mobileOrderAPI.rejectOrder(order.id, rejectData)
    
    if (response.code === 200) {
      ElMessage.success('拒单成功，系统将自动退款给用户')
      emit('reject', order)
      emit('refresh') // 刷新列表
    } else {
      throw new Error(response.message || '拒单失败')
    }
  } catch (error) {
    if (error !== 'cancel') { // 用户取消操作不显示错误
      console.error('拒单失败:', error)
      ElMessage.error(error.message || '拒单失败')
    }
  } finally {
    order.rejecting = false
  }
}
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
.pending-order {
  border-left: 4px solid #ff6b61;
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
  font-size: 13px;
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

.order-amount {
  display: flex;
  align-items: center;
}

.amount-label {
  font-size: 13px;
  color: #666;
  margin-right: 4px;
}

.amount-value {
  font-size: 16px;
  font-weight: 600;
  color: #ff6b61;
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

.order-footer :deep(.el-button--danger) {
  background: #fff;
  border: 1px solid #ff4d4f;
  color: #ff4d4f;
}

.order-footer :deep(.el-button--primary) {
  background: #1a6fc9;
  border: 1px solid #1a6fc9;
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