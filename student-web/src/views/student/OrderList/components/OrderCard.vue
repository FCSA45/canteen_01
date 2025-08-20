<template>
  <div 
    class="order-card compact" 
    :class="{ 
      'ready-status': order.status === 'ready',
      'mobile-device': isMobile
    }">

    <!-- 紧凑状态栏 -->
    <div class="compact-status-bar" :class="order.status">
      <div class="status-info">
        <span class="status-badge" :class="order.status">
          <el-icon class="status-icon">
            <component :is="getStatusIcon(order.status)"></component>
          </el-icon>
          {{ getStatusText(order.status) }}
        </span>
        <span class="order-time">{{ formatTime(order.createTime) }}</span>
      </div>
      <div class="price-info">
        <span class="price-value">¥{{ order.totalPrice.toFixed(2) }}</span>
      </div>
    </div>
    
    <!-- 紧凑信息层 -->
    <div class="compact-info-layer">
      <div class="location-row">
        <div class="location-text">
          <el-icon class="location-icon"><Shop /></el-icon>
          <span class="canteen-name">{{ order.canteenName }}</span>
          <span class="separator">·</span>
          <span class="window-name">{{ order.windowName }}</span>
        </div>
        <div class="progress-indicator" v-if="order.status === 'preparing'">
          <el-icon class="timer-icon"><Timer /></el-icon>
          <span class="estimated-time">{{ getEstimatedCompletionTime(order) }}</span>
        </div>
      </div>
      
      <div class="dishes-row">
        <div class="dishes-text">{{ dishesText }}</div>
        <div class="dishes-count" v-if="order.dishes.length > 1">
          共{{ order.dishes.length }}样
        </div>
      </div>

      <!-- 待取餐特殊提示 -->
      <div class="pickup-alert" v-if="order.status === 'ready'">
        <div class="pickup-status">
          <el-icon class="bell-icon"><Bell /></el-icon>
          <span class="alert-text">餐品已就绪</span>
          <span class="pickup-location">{{ order.pickupLocation || '一楼取餐处' }}</span>
        </div>
        
        <!-- 取餐码显示 -->
        <div v-if="order.pickupCode" class="pickup-code-display">
          <div class="pickup-code-label">
            <el-icon><Key /></el-icon>
            <span>取餐码</span>
          </div>
          <div class="pickup-code-value" @click="copyPickupCode(order.pickupCode)">
            {{ formatPickupCode(order.pickupCode) }}
          </div>
          <div class="pickup-code-hint">点击复制</div>
        </div>
      </div>

      <!-- 简化进度指示器 -->
      <div class="progress-dots" v-if="order.status !== 'ready'">
        <div class="progress-dot" :class="{'active': stepActive('ordered')}"></div>
        <div class="progress-line" :class="{'active': stepActive('preparing')}"></div>
        <div class="progress-dot" :class="{'active': stepActive('preparing')}"></div>
        <div class="progress-line" :class="{'active': stepActive('ready')}"></div>
        <div class="progress-dot" :class="{'active': stepActive('ready')}"></div>
      </div>
    </div>

    <!-- 紧凑操作层 -->
    <div class="compact-actions">
      <!-- 去支付按钮 - 仅在未支付状态显示 -->
      <button 
        v-if="order.status === 'pending_payment'" 
        type="button" 
        class="action-btn pay-btn"
        @click.stop="$emit('go-payment', order)">
        <el-icon><CreditCard /></el-icon>
        <span>去支付</span>
      </button>
      
      <!-- 确认收货按钮 - 仅在ready状态显示 -->
      <button 
        v-if="order.status === 'ready'" 
        type="button" 
        class="action-btn confirm-btn"
        @click.stop="$emit('confirm-pickup', order)">
        <el-icon><Check /></el-icon>
        <span>确认收货</span>
      </button>
      
      <!-- 取消订单按钮 -->
      <el-popconfirm
        v-if="order.status === 'pending_payment' || order.status === 'ordered' || order.status === 'preparing'"
        title="确定要取消订单吗？"
        confirm-button-text="确定"
        cancel-button-text="再想想"
        @confirm="$emit('cancel-order', order)">
        <template #reference>
          <button type="button" class="action-icon-btn cancel-btn">
            <el-icon><Close /></el-icon>
          </button>
        </template>
      </el-popconfirm>
      
      <!-- 查看详情按钮 -->
      <button 
        type="button" 
        class="action-icon-btn detail-btn"
        @click.stop="$emit('view-detail', order)">
        <el-icon><View /></el-icon>
      </button>
    </div>
  </div>
</template>

<script setup>
import { Shop, Timer, Bell, Ticket, Check, Loading, WarningFilled, 
         Location, ArrowDown, Close, View, CreditCard, Key } from '@element-plus/icons-vue'
import { computed, ref, onMounted } from 'vue'
import { 
  formatTime, 
  getDefaultImage, 
  getStepTimeText, 
  getStatusText, 
  getProgressStep 
} from '../utils/orderUtils'
import { ElMessage } from 'element-plus'

const props = defineProps({
  order: {
    type: Object,
    required: true
  }
})

defineEmits(['cancel-order', 'view-detail', 'go-payment', 'confirm-pickup'])

// 移动端检测
const isMobile = ref(false)
const isExpanded = ref(false)

onMounted(() => {
  checkIfMobile()
  window.addEventListener('resize', checkIfMobile)
  
  // 如果是待取餐状态，默认展开
  if (props.order.status === 'ready') {
    isExpanded.value = true
  }
})

const checkIfMobile = () => {
  isMobile.value = window.innerWidth <= 768
}

// 切换展开/折叠状态
const toggleExpanded = () => {
  if (isMobile.value) {
    isExpanded.value = !isExpanded.value
  }
}

// 只显示前3个菜品
const slicedDishes = computed(() => {
  return props.order.dishes.slice(0, 3)
})

// 菜品文字简化显示
const dishesText = computed(() => {
  if (props.order.dishes.length <= 2) {
    return props.order.dishes.map(dish => 
      `${dish.name}${dish.quantity > 1 ? `×${dish.quantity}` : ''}`
    ).join('、')
  } else {
    const firstTwo = props.order.dishes.slice(0, 2)
    const remaining = props.order.dishes.length - 2
    return firstTwo.map(dish => 
      `${dish.name}${dish.quantity > 1 ? `×${dish.quantity}` : ''}`
    ).join('、') + ` 等${remaining + 2}样`
  }
})

// 状态图标
const getStatusIcon = (status) => {
  const icons = {
    'ordered': Check,
    'preparing': Loading,
    'ready': Bell,
    'cancelled': WarningFilled
  }
  return icons[status] || Check
}

// 状态激活判断
const stepActive = (step) => {
  const statusOrder = ['ordered', 'preparing', 'ready']
  const currentIndex = statusOrder.indexOf(props.order.status)
  const stepIndex = statusOrder.indexOf(step)
  return currentIndex >= stepIndex
}

// 格式化取餐码
const formatPickupCode = (code) => {
  if (!code || code.length !== 6) {
    return code
  }
  return code.substring(0, 3) + ' ' + code.substring(3)
}

// 复制取餐码
const copyPickupCode = async (code) => {
  try {
    if (navigator.clipboard && window.isSecureContext) {
      // 使用现代Clipboard API
      await navigator.clipboard.writeText(code)
    } else {
      // 回退到传统方法
      const tempInput = document.createElement('input')
      tempInput.value = code
      document.body.appendChild(tempInput)
      tempInput.select()
      document.execCommand('copy')
      document.body.removeChild(tempInput)
    }
    
    // 使用Element Plus的消息提示
    ElMessage({
      message: `取餐码 ${code} 已复制到剪贴板`,
      type: 'success',
      duration: 2000
    })
  } catch (err) {
    console.error('复制失败:', err)
    ElMessage({
      message: '复制失败，请手动记录取餐码',
      type: 'error',
      duration: 3000
    })
  }
}

// 获取预计完成时间
const getEstimatedCompletionTime = (order) => {
  // 如果没有预计时间，显示默认提示
  if (!order.estimatedTime) {
    return '制作中'
  }
  
  // 获取接单时间（从支付时间或创建时间推算）
  const startTime = order.paidAt || order.createTime
  if (!startTime) {
    return `预计${order.estimatedTime}分钟`
  }
  
  try {
    // 计算预计完成时间
    const start = new Date(startTime)
    const estimatedCompletion = new Date(start.getTime() + order.estimatedTime * 60 * 1000)
    const now = new Date()
    
    // 如果预计完成时间已过，显示"即将完成"
    if (estimatedCompletion <= now) {
      return '即将完成'
    }
    
    // 计算剩余时间
    const remainingMinutes = Math.ceil((estimatedCompletion - now) / (60 * 1000))
    
    // 格式化显示
    if (remainingMinutes <= 0) {
      return '即将完成'
    } else if (remainingMinutes <= 60) {
      return `约${remainingMinutes}分钟`
    } else {
      const hours = Math.floor(remainingMinutes / 60)
      const minutes = remainingMinutes % 60
      return `约${hours}小时${minutes}分钟`
    }
  } catch (error) {
    console.error('计算预计完成时间失败:', error)
    return `预计${order.estimatedTime}分钟`
  }
}
</script>

<style scoped>
.order-card.compact {
  background: var(--el-bg-color, white);
  border-radius: 8px;
  border: 1px solid var(--el-border-color-lighter, #ebeef5);
  overflow: hidden;
  transition: all 0.2s ease;
  margin-bottom: 6px;
}

.order-card.compact:hover {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  transform: translateY(-1px);
}

.order-card.compact.ready-status {
  border-color: var(--el-color-success, #67c23a);
  background: linear-gradient(135deg, #f0f9ff 0%, #e6f7ff 100%);
  box-shadow: 0 3px 12px rgba(103, 194, 58, 0.15);
  animation: readyPulse 2s infinite;
}

@keyframes readyPulse {
  0%, 100% {
    transform: translateY(0);
    box-shadow: 0 3px 12px rgba(103, 194, 58, 0.15);
  }
  50% {
    transform: translateY(-1px);
    box-shadow: 0 4px 16px rgba(103, 194, 58, 0.25);
  }
}

.order-card.compact.ready-status::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: linear-gradient(90deg, var(--el-color-success, #67c23a), #95d475);
  animation: progressBar 2s linear infinite;
  z-index: 2;
}

@keyframes progressBar {
  0% { transform: translateX(-100%); }
  100% { transform: translateX(100%); }
}

.compact-status-bar {
  height: 28px;
  padding: 0 8px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 12px;
  background: var(--el-bg-color-page, #f5f7fa);
  border-bottom: 1px solid var(--el-border-color-lighter, #ebeef5);
}

.compact-status-bar.preparing {
  background: linear-gradient(90deg, #fff7e6 0%, #fef9f0 100%);
}

.compact-status-bar.ready {
  background: linear-gradient(90deg, #e6f7ff 0%, #f0f9ff 100%);
  border-bottom-color: var(--el-color-success-light-7, #c2e7b0);
}

.status-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.status-badge {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 2px 6px;
  border-radius: 10px;
  font-size: 11px;
  font-weight: 500;
}

.status-badge.preparing {
  background: var(--el-color-warning-light-9, #fdf6ec);
  color: var(--el-color-warning, #e6a23c);
}

.status-badge.ready {
  background: var(--el-color-success-light-9, #f0f9ff);
  color: var(--el-color-success, #67c23a);
}

.status-icon {
  font-size: 10px;
}

.order-time {
  color: var(--el-text-color-regular, #606266);
  font-size: 11px;
}

.price-info {
  font-weight: 600;
  color: var(--el-color-danger, #f56c6c);
}

.price-value {
  font-size: 14px;
}

/* 紧凑信息层 */
.compact-info-layer {
  padding: 8px;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.location-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

.location-text {
  display: flex;
  align-items: center;
  gap: 4px;
  flex: 1;
  min-width: 0;
}

.location-icon {
  font-size: 12px;
  color: var(--el-color-primary, #409eff);
  flex-shrink: 0;
}

.canteen-name {
  font-size: 13px;
  font-weight: 500;
  color: var(--el-text-color-primary, #303133);
}

.separator {
  color: var(--el-text-color-placeholder, #c0c4cc);
  margin: 0 2px;
}

.window-name {
  font-size: 12px;
  color: var(--el-text-color-regular, #606266);
  flex-shrink: 0;
}

.progress-indicator {
  display: flex;
  align-items: center;
  gap: 4px;
  flex-shrink: 0;
}

.timer-icon {
  font-size: 12px;
  color: var(--el-color-warning, #e6a23c);
}

.estimated-time {
  font-size: 11px;
  color: var(--el-color-warning, #e6a23c);
  font-weight: 500;
}

.dishes-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

.dishes-text {
  font-size: 12px;
  color: var(--el-text-color-regular, #606266);
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.dishes-count {
  font-size: 11px;
  color: var(--el-text-color-placeholder, #c0c4cc);
  flex-shrink: 0;
}

/* 待取餐提示 */
.pickup-alert {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 12px;
  background: linear-gradient(135deg, var(--el-color-success-light-9, #f0f9ff) 0%, #e1f3d8 100%);
  border: 1px solid var(--el-color-success-light-7, #c2e7b0);
  border-radius: 8px;
  font-size: 12px;
  box-shadow: 0 2px 8px rgba(103, 194, 58, 0.1);
}

.pickup-status {
  display: flex;
  align-items: center;
  gap: 6px;
}

.bell-icon {
  font-size: 14px;
  color: var(--el-color-success, #67c23a);
  animation: bellRing 2s infinite;
}

@keyframes bellRing {
  0%, 50%, 100% {
    transform: rotate(0);
  }
  5%, 15% {
    transform: rotate(8deg);
  }
  10%, 20% {
    transform: rotate(-8deg);
  }
}

.alert-text {
  font-weight: 500;
  color: var(--el-color-success, #67c23a);
}

.pickup-location {
  color: var(--el-text-color-regular, #606266);
  margin-left: auto;
}

/* 取餐码显示样式 */
.pickup-code-display {
  background: linear-gradient(135deg, #fff3cd 0%, #ffeaa7 100%);
  border: 2px solid #f39c12;
  border-radius: 8px;
  padding: 12px;
  text-align: center;
  margin-top: 8px;
  box-shadow: 0 2px 8px rgba(243, 156, 18, 0.2);
}

.pickup-code-label {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
  margin-bottom: 8px;
  color: #d68910;
  font-weight: 600;
  font-size: 13px;
}

.pickup-code-label .el-icon {
  font-size: 16px;
}

.pickup-code-value {
  font-size: 28px;
  font-weight: 700;
  color: #d68910;
  letter-spacing: 6px;
  font-family: 'Courier New', monospace;
  background: rgba(255, 255, 255, 0.8);
  padding: 8px 16px;
  border-radius: 6px;
  border: 2px dashed #f39c12;
  margin: 8px 0;
  cursor: pointer;
  transition: all 0.3s ease;
  user-select: none;
}

.pickup-code-value:hover {
  background: rgba(255, 255, 255, 1);
  transform: scale(1.05);
  box-shadow: 0 2px 8px rgba(243, 156, 18, 0.3);
}

.pickup-code-hint {
  font-size: 11px;
  color: #d68910;
  opacity: 0.8;
  margin-top: 4px;
}

/* 进度点指示器 */
.progress-dots {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-top: 2px;
}

.progress-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--el-border-color, #dcdfe6);
  transition: all 0.3s ease;
}

.progress-dot.active {
  background: var(--el-color-primary, #409eff);
}

.progress-line {
  width: 16px;
  height: 2px;
  background: var(--el-border-color, #dcdfe6);
  transition: all 0.3s ease;
}

.progress-line.active {
  background: var(--el-color-primary, #409eff);
}

/* 紧凑操作层 */
.compact-actions {
  padding: 6px 8px;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 6px;
  border-top: 1px solid var(--el-border-color-lighter, #ebeef5);
  background: var(--el-bg-color-page, #f5f7fa);
}

/* 支付按钮样式 */
.action-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 6px 12px;
  border-radius: 6px;
  border: 1px solid var(--el-border-color, #dcdfe6);
  background: var(--el-bg-color, white);
  color: var(--el-text-color-regular, #606266);
  cursor: pointer;
  transition: all 0.2s ease;
  font-size: 12px;
  height: 28px;
}

.action-btn.pay-btn {
  background: linear-gradient(135deg, var(--el-color-primary-light-9, #ecf5ff) 0%, var(--el-color-primary-light-8, #d9ecff) 100%);
  border-color: var(--el-color-primary, #409eff);
  color: var(--el-color-primary, #409eff);
  font-weight: 500;
}

.action-btn.pay-btn:hover {
  background: var(--el-color-primary, #409eff);
  color: white;
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.3);
}

.action-btn.confirm-btn {
  background: linear-gradient(135deg, var(--el-color-success-light-9, #f0f9ff) 0%, var(--el-color-success-light-8, #e1f3d8) 100%);
  border-color: var(--el-color-success, #67c23a);
  color: var(--el-color-success, #67c23a);
  font-weight: 500;
}

.action-btn.confirm-btn:hover {
  background: var(--el-color-success, #67c23a);
  color: white;
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(103, 194, 58, 0.3);
}

.action-icon-btn {
  width: 28px;
  height: 28px;
  border-radius: 6px;
  border: 1px solid var(--el-border-color, #dcdfe6);
  background: var(--el-bg-color, white);
  color: var(--el-text-color-regular, #606266);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s ease;
  font-size: 12px;
}

.action-icon-btn:hover {
  border-color: var(--el-color-primary, #409eff);
  color: var(--el-color-primary, #409eff);
  transform: translateY(-1px);
}

.action-icon-btn.cancel-btn:hover {
  border-color: var(--el-color-danger, #f56c6c);
  color: var(--el-color-danger, #f56c6c);
}

.action-icon-btn.qr-btn {
  background: var(--el-color-success-light-9, #f0f9ff);
  border-color: var(--el-color-success, #67c23a);
  color: var(--el-color-success, #67c23a);
}

.action-icon-btn.qr-btn:hover {
  background: var(--el-color-success, #67c23a);
  color: white;
}

/* 响应式设计 */
@media screen and (max-width: 768px) {
  .compact-info-layer {
    padding: 6px;
  }
  
  .location-row {
    flex-direction: column;
    align-items: flex-start;
    gap: 4px;
  }
  
  .progress-indicator {
    align-self: flex-end;
  }
  
  /* 移动端取餐码优化 */
  .pickup-code-display {
    padding: 10px;
    margin-top: 6px;
  }
  
  .pickup-code-value {
    font-size: 24px;
    letter-spacing: 4px;
    padding: 6px 12px;
  }
  
  .pickup-code-label {
    font-size: 12px;
    margin-bottom: 6px;
  }
  
  .pickup-code-hint {
    font-size: 10px;
  }
}
</style> 