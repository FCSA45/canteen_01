<!-- 退款申请订单列表组件 -->
<template>
  <div class="orders-list">
    <div v-if="orders.length === 0 && !loading" class="empty-placeholder">
      <el-icon><Document /></el-icon>
      <p>暂无退款申请</p>
    </div>
    
    <div v-else-if="loading" class="loading-placeholder">
      <el-icon class="is-loading"><Loading /></el-icon>
      <p>加载中...</p>
    </div>
    
    <div v-else v-for="order in orders" :key="order.id" class="order-card refund-order">
      <div class="order-header">
        <div class="order-info">
          <span class="order-number">订单号: {{ order.orderNo }}</span>
          <span class="order-time">{{ formatOrderTime(order.applyTime || order.refundApplyTime) }}</span>
        </div>
        <div class="order-status">
          <el-tag size="small" type="danger">退款申请</el-tag>
        </div>
      </div>
      
      <div class="order-content">
        <div class="order-customer">
          <div class="customer-info">
            <span class="customer-name">{{ order.userName || order.customerName }}</span>
            <span class="user-id">{{ order.userId }}</span>
          </div>
          <div class="refund-amount">
            <span class="amount-label">退款:</span>
            <span class="amount-value">¥{{ order.amount || order.totalAmount }}</span>
          </div>
        </div>
        
        <div class="refund-reason">
          <div class="reason-header">
            <el-icon><InfoFilled /></el-icon>
            <span>退款原因:</span>
          </div>
          <div class="reason-content">{{ order.reason || order.refundReason || '用户申请退款' }}</div>
          <div class="reason-description" v-if="order.description || order.refundDescription">
            {{ order.description || order.refundDescription }}
          </div>
        </div>
        
        <div class="refund-images" v-if="order.images && order.images.length > 0">
          <div class="images-header">
            <el-icon><Picture /></el-icon>
            <span>相关图片:</span>
          </div>
          <div class="images-content">
            <div v-for="(image, index) in order.images" :key="index" class="refund-image-item">
              <el-image 
                :src="image" 
                fit="cover"
                :preview-src-list="order.images"
                :initial-index="index"
              />
            </div>
          </div>
        </div>
      </div>
      
      <div class="order-footer refund-footer">
        <el-button 
          size="small" 
          type="danger" 
          plain 
          @click="handleRefundAction(order, false)"
          :loading="order.rejecting"
        >
          拒绝
        </el-button>
        <el-button 
          size="small" 
          type="success" 
          @click="handleRefundAction(order, true)"
          :loading="order.approving"
        >
          同意退款
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { defineProps, defineEmits } from 'vue'
import { Document, Loading, InfoFilled, Picture } from '@element-plus/icons-vue'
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

const emit = defineEmits(['handle-refund', 'refresh'])

// 格式化订单时间
const formatOrderTime = (timestamp) => {
  if (!timestamp) return '--:--'
  const date = new Date(timestamp)
  const hours = date.getHours().toString().padStart(2, '0')
  const minutes = date.getMinutes().toString().padStart(2, '0')
  return `${hours}:${minutes}`
}

// 处理退款操作
const handleRefundAction = async (order, isApprove) => {
  try {
    // 设置loading状态
    if (isApprove) {
      order.approving = true
    } else {
      order.rejecting = true
    }
    
    let reason = ''
    
    if (isApprove) {
      // 同意退款，询问处理备注
      const result = await ElMessageBox.prompt(
        '请输入处理备注（可选）',
        '同意退款',
        {
          confirmButtonText: '确认同意',
          cancelButtonText: '取消',
          inputPlaceholder: '如：客户要求合理，同意退款',
          inputValidator: () => true // 允许为空
        }
      )
      reason = result.value || '商家同意退款'
    } else {
      // 拒绝退款，必须输入拒绝原因
      const result = await ElMessageBox.prompt(
        '请输入拒绝原因',
        '拒绝退款',
        {
          confirmButtonText: '确认拒绝',
          cancelButtonText: '取消',
          inputPlaceholder: '如：订单已制作完成，不符合退款条件',
          inputValidator: (value) => {
            if (!value || value.trim() === '') {
              return '请输入拒绝原因'
            }
            return true
          }
        }
      )
      reason = result.value
    }

    const refundData = {
      approve: isApprove,
      reason: reason,
      remark: isApprove ? '商家同意退款申请' : '商家拒绝退款申请'
    }

    const response = await mobileOrderAPI.handleRefundRequest(order.id, refundData)
    
    if (response.code === 200) {
      ElMessage.success(isApprove ? '同意退款成功' : '拒绝退款成功')
      emit('handle-refund', order, isApprove)
      emit('refresh') // 刷新列表
    } else {
      throw new Error(response.message || '退款处理失败')
    }
  } catch (error) {
    if (error !== 'cancel') { // 用户取消操作不显示错误
      console.error('退款处理失败:', error)
      ElMessage.error(error.message || '退款处理失败')
    }
  } finally {
    order.approving = false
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
.refund-order {
  border-left: 4px solid #909399;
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

/* 客户信息和退款金额 */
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

.user-id {
  background: #f0f7ff;
  color: #1a6fc9;
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 4px;
  margin-left: 8px;
}

.refund-amount {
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

/* 退款原因区域 */
.refund-reason {
  background: #f5f7fa;
  padding: 12px;
  border-radius: 8px;
  margin-bottom: 12px;
}

.reason-header {
  display: flex;
  align-items: center;
  font-weight: 500;
  font-size: 14px;
  color: #333;
  margin-bottom: 8px;
}

.reason-header .el-icon {
  margin-right: 6px;
  color: #909399;
}

.reason-content {
  font-size: 14px;
  color: #333;
  line-height: 1.5;
  margin-bottom: 4px;
  font-weight: 500;
}

.reason-description {
  font-size: 13px;
  color: #606266;
  line-height: 1.5;
}

/* 退款图片区域 */
.refund-images {
  margin-top: 12px;
}

.images-header {
  display: flex;
  align-items: center;
  font-weight: 500;
  font-size: 14px;
  color: #333;
  margin-bottom: 8px;
}

.images-header .el-icon {
  margin-right: 6px;
  color: #909399;
}

.images-content {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.refund-image-item {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid #eee;
}

.refund-image-item :deep(.el-image) {
  width: 100%;
  height: 100%;
  cursor: pointer;
  transition: all 0.2s;
}

.refund-image-item :deep(.el-image:hover) {
  opacity: 0.9;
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
  
  .refund-image-item {
    width: 60px;
    height: 60px;
  }
}
</style> 