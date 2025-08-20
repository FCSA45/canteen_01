<!-- 已完成订单列表组件 -->
<template>
  <div class="orders-list">
    <div v-if="orders.length === 0 && !loading" class="empty-placeholder">
      <el-icon><Document /></el-icon>
      <p>暂无已完成订单</p>
    </div>
    
    <div v-else-if="loading" class="loading-placeholder">
      <el-icon class="is-loading"><Loading /></el-icon>
      <p>加载中...</p>
    </div>
    
    <div v-else class="grouped-orders">
      <!-- 待取餐订单组 -->
      <div v-if="readyOrders.length > 0" class="order-group ready-group">
        <div class="group-header">
          <div class="group-title">
            <el-icon class="title-icon"><Timer /></el-icon>
            <span class="group-name">待取餐订单</span>
            <el-tag size="small" type="warning" class="count-tag">{{ readyOrders.length }}</el-tag>
          </div>
          <div class="group-subtitle">制作完成，等待顾客取餐</div>
        </div>
        
        <div v-for="order in readyOrders" :key="order.id" class="order-card ready-order">
      <div class="order-header">
        <div class="order-info">
              <span class="order-number">订单号: {{ order.order_no || order.orderNo || 'N/A' }}</span>
              <span class="order-time">{{ formatOrderTime(order.completed_at || order.completedAt || order.created_at || order.createTime) }}</span>
        </div>
        <div class="order-status">
              <el-tag size="small" type="warning">待取餐</el-tag>
            </div>
          </div>
          
          <!-- 优化后的取餐码显示区域 -->
          <div v-if="order.pickupCode || order.pickup_code" class="pickup-code-section ready-highlight">
            <div class="pickup-code-header">
              <div class="header-left">
                <el-icon><Key /></el-icon>
                <span>取餐码</span>
                <el-tag size="small" type="warning" class="status-tag">待取餐</el-tag>
              </div>
              <div class="header-right">
                <el-text class="remaining-time" type="info">
                  等待 {{ getWaitingTime(order) }}
                </el-text>
              </div>
            </div>
            
            <div class="pickup-code-display">
              <div class="code-container clickable" @click="quickVerify(order)">
                <span class="pickup-code">{{ formatPickupCode(order.pickupCode || order.pickup_code) }}</span>
                <div class="code-undertext">
                  <span class="order-identifier">{{ order.order_no || order.orderNo || 'N/A' }}</span>
                  <span class="click-hint">点击快速验证</span>
                </div>
              </div>
            </div>
            
            <div class="pickup-actions">
              <div class="action-row">
                <el-button 
                  type="success" 
                  size="large"
                  @click="quickVerify(order)"
                  :loading="order.verifying"
                  class="quick-verify-btn">
                  <el-icon><Check /></el-icon>
                  一键验证
                </el-button>
                <el-button 
                  type="primary" 
                  size="large"
                  @click="showVerifyDialog(order)"
                  :loading="order.verifying"
                  class="manual-verify-btn">
                  <el-icon><EditPen /></el-icon>
                  手动验证
                </el-button>
              </div>
              <div class="action-tips">
                <el-text size="small" type="info">一键验证：直接完成取餐 | 手动验证：输入顾客提供的取餐码</el-text>
              </div>
        </div>
      </div>
      
      <div class="order-content">
        <div class="order-customer">
          <div class="customer-info">
                <span class="customer-name">{{ order.customerName || order.customer_name || '未知用户' }}</span>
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
      
      <div class="order-completion-info">
        <span class="completion-time-label">制作用时:</span>
        <span class="completion-time">{{ calculateProcessingTime(order) }}分钟</span>
      </div>
    </div>
      </div>
      
      <!-- 已取餐订单组 -->
      <div v-if="completedOrders.length > 0" class="order-group completed-group">
        <div class="group-header">
          <div class="group-title">
            <el-icon class="title-icon"><CircleCheck /></el-icon>
            <span class="group-name">已取餐订单</span>
            <el-tag size="small" type="success" class="count-tag">{{ completedOrders.length }}</el-tag>
          </div>
          <div class="group-subtitle">顾客已确认取餐完成</div>
        </div>
        
        <div v-for="order in completedOrders" :key="order.id" class="order-card completed-order">
          <div class="order-header">
            <div class="order-info">
              <span class="order-number">订单号: {{ order.order_no || order.orderNo || 'N/A' }}</span>
              <span class="order-time">{{ formatOrderTime(order.completed_at || order.completedAt || order.created_at || order.createTime) }}</span>
            </div>
            <div class="order-status">
              <el-tag size="small" type="success">已完成</el-tag>
            </div>
          </div>
          
          <!-- 简化的取餐码显示（仅展示，无操作） -->
          <div v-if="order.pickupCode || order.pickup_code" class="pickup-code-section completed-code">
            <div class="pickup-code-header">
              <div class="header-left">
                <el-icon><Key /></el-icon>
                <span>取餐码</span>
                <el-tag size="small" type="success" class="status-tag">已完成</el-tag>
              </div>
              <div class="header-right">
                <el-text class="completed-time" type="success">
                  <el-icon><CircleCheck /></el-icon>
                  已取餐
                </el-text>
              </div>
            </div>
            
            <div class="pickup-code-display">
              <div class="code-container completed">
                <span class="pickup-code">{{ formatPickupCode(order.pickupCode || order.pickup_code) }}</span>
                <div class="code-undertext">
                  <span class="order-identifier">{{ order.order_no || order.orderNo || 'N/A' }}</span>
                  <span class="completed-hint">取餐已完成</span>
                </div>
              </div>
            </div>
          </div>
          
          <div class="order-content">
            <div class="order-customer">
              <div class="customer-info">
                <span class="customer-name">{{ order.customerName || order.customer_name || '未知用户' }}</span>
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
          
          <div class="order-completion-info completed-info">
            <span class="completion-time-label">总用时:</span>
            <span class="completion-time">{{ calculateProcessingTime(order) }}分钟</span>
            <span class="pickup-confirmation">
              <el-icon><CircleCheck /></el-icon>
              取餐完成
            </span>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 优化后的取餐码验证弹窗 -->
    <el-dialog
      v-model="verifyDialogVisible"
      title="验证取餐码"
      width="450px"
      :close-on-click-modal="false"
      :append-to-body="true"
      :lock-scroll="true"
      :align-center="true"
      :destroy-on-close="true"
      class="verify-dialog"
      @open="onDialogOpen"
      @close="onDialogClose">
      <div class="verify-dialog-content">
        <!-- 订单信息展示 -->
        <div class="order-info-card">
          <div class="order-summary">
            <div class="order-detail">
              <h4>{{ currentOrder?.customerName || currentOrder?.customer_name || '顾客' }}</h4>
              <p class="order-no">订单号：{{ currentOrder?.order_no || currentOrder?.orderNo }}</p>
              <p class="order-amount">金额：¥{{ currentOrder?.total_amount || currentOrder?.totalAmount || 0 }}</p>
            </div>
            <div class="system-code">
              <div class="code-label">系统取餐码</div>
              <div class="system-pickup-code">{{ formatPickupCode(currentOrder?.pickupCode || currentOrder?.pickup_code) }}</div>
            </div>
          </div>
        </div>

        <!-- 验证方式选择 -->
        <div class="verify-methods">
          <el-radio-group v-model="verifyMethod" size="large" class="method-selector">
            <el-radio-button label="input">输入验证</el-radio-button>
            <el-radio-button label="compare">比对验证</el-radio-button>
          </el-radio-group>
        </div>

        <!-- 输入验证模式 -->
        <div v-if="verifyMethod === 'input'" class="input-verify-section">
          <div class="verify-input-container">
            <div class="input-display">
              <div class="input-code">{{ formatPickupCodeInput(inputPickupCode) }}</div>
              <div class="input-hint">请输入顾客提供的6位取餐码</div>
            </div>
            
            <!-- 数字键盘 -->
            <div class="number-keyboard">
              <div class="keyboard-row" v-for="row in keyboardRows" :key="row.join('')">
                <el-button
                  v-for="key in row"
                  :key="key"
                  @click="handleKeyInput(key)"
                  :class="['key-btn', key === 'clear' ? 'clear-btn' : key === 'delete' ? 'delete-btn' : '']"
                  size="large">
                  <span v-if="key === 'delete'">⌫</span>
                  <span v-else-if="key === 'clear'">清空</span>
                  <span v-else>{{ key }}</span>
                </el-button>
              </div>
            </div>
          </div>
        </div>

        <!-- 比对验证模式 -->
        <div v-if="verifyMethod === 'compare'" class="compare-verify-section">
          <div class="compare-container">
            <div class="code-comparison">
              <div class="compare-item system-side">
                <div class="compare-label">系统取餐码</div>
                <div class="compare-code system-code">{{ formatPickupCode(currentOrder?.pickupCode || currentOrder?.pickup_code) }}</div>
              </div>
              <div class="compare-divider">
                <el-icon><ArrowRight /></el-icon>
              </div>
              <div class="compare-item customer-side">
                <div class="compare-label">顾客提供</div>
                <div class="compare-code customer-code" @click="focusCustomerInput">
                  {{ formatPickupCode(customerProvidedCode) || '点击输入' }}
                </div>
              </div>
            </div>
            
            <div class="quick-input">
              <el-input
                ref="customerInput"
                v-model="customerProvidedCode"
                placeholder="请输入顾客提供的取餐码"
                maxlength="6"
                size="large"
                @input="handleCustomerCodeInput"
                class="customer-input">
                <template #prepend>顾客码</template>
              </el-input>
            </div>
            
            <div class="match-status" v-if="customerProvidedCode">
              <el-alert
                v-if="isCodeMatch"
                title="取餐码匹配成功！"
                type="success"
                :closable="false"
                show-icon
                class="match-alert" />
              <el-alert
                v-else
                title="取餐码不匹配，请核对"
                type="warning"
                :closable="false"
                show-icon
                class="match-alert" />
            </div>
          </div>
        </div>

        <!-- 验证状态提示 -->
        <div class="verify-status" v-if="verifying" v-loading="verifying" element-loading-text="正在验证取餐码...">
          <div class="loading-content">
            <p>正在验证取餐码...</p>
          </div>
        </div>
      </div>
      
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="cancelVerify" size="large">取消</el-button>
          <el-button 
            v-if="verifyMethod === 'input'"
            type="primary" 
            @click="verifyPickupCode"
            :loading="verifying"
            :disabled="inputPickupCode.length !== 6"
            size="large">
            验证取餐码
          </el-button>
          <el-button 
            v-if="verifyMethod === 'compare'"
            type="primary" 
            @click="verifyPickupCode"
            :loading="verifying"
            :disabled="!isCodeMatch"
            size="large">
            {{ isCodeMatch ? '确认取餐' : '代码不匹配' }}
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { defineProps, ref, nextTick, computed } from 'vue'
import { Document, Loading, Key, Check, EditPen, ArrowRight, Timer, CircleCheck } from '@element-plus/icons-vue'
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

// 添加ref引用
const customerInput = ref(null)

// 定义事件
const emit = defineEmits(['refresh'])

// 分组订单的计算属性
const readyOrders = computed(() => {
  return props.orders.filter(order => order.status === 'ready')
})

const completedOrders = computed(() => {
  return props.orders.filter(order => order.status === 'completed')
})

// 取餐码验证相关状态
const verifyDialogVisible = ref(false)
const currentOrder = ref(null)
const inputPickupCode = ref('')
const verifying = ref(false)
const verifyMethod = ref('input')
const customerProvidedCode = ref('')
const isCodeMatch = ref(false)

// 数字键盘布局
const keyboardRows = [
  ['1', '2', '3'],
  ['4', '5', '6'],
  ['7', '8', '9'],
  ['clear', '0', 'delete']
]

// 显示验证弹窗
const showVerifyDialog = (order) => {
  currentOrder.value = order
  inputPickupCode.value = ''
  customerProvidedCode.value = ''
  verifyMethod.value = 'input'
  isCodeMatch.value = false
  verifyDialogVisible.value = true
}

// 快速验证（一键验证）
const quickVerify = async (order) => {
  try {
    // 显示确认对话框
    await ElMessageBox.confirm(
      `确认完成订单取餐？\n取餐码：${formatPickupCode(order.pickupCode || order.pickup_code)}\n订单号：${order.order_no || order.orderNo}`,
      '一键验证确认',
      {
        confirmButtonText: '确认取餐',
        cancelButtonText: '取消',
        type: 'warning',
        customClass: 'quick-verify-msgbox'
      }
    )

    // 执行验证
    order.verifying = true
    const response = await windowOrderAPI.verifyPickupCode(
      order.id,
      props.windowId,
      order.pickupCode || order.pickup_code
    )

    if (response.code === 200) {
      ElMessage.success({
        message: '取餐完成！',
        type: 'success',
        duration: 2000
      })
      
      // 播放成功音效
      playSuccessSound()
      
      emit('refresh')
    } else {
      ElMessage.error(response.message || '验证失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('快速验证失败:', error)
      ElMessage.error('验证失败，请重试')
    }
  } finally {
    if (order.verifying) {
      order.verifying = false
    }
  }
}

// 验证取餐码
const verifyPickupCode = async () => {
  let codeToVerify = ''
  
  if (verifyMethod.value === 'input') {
    if (!inputPickupCode.value || inputPickupCode.value.length !== 6) {
      ElMessage.warning('请输入完整的6位数字取餐码')
      return
    }
    codeToVerify = inputPickupCode.value
  } else if (verifyMethod.value === 'compare') {
    if (!isCodeMatch.value) {
      ElMessage.warning('取餐码不匹配，请重新核对')
      return
    }
    codeToVerify = customerProvidedCode.value
  }

  try {
    verifying.value = true
    
    const response = await windowOrderAPI.verifyPickupCode(
      currentOrder.value.id,
      props.windowId,
      codeToVerify
    )
    
    if (response.code === 200) {
      ElMessage.success({
        message: '取餐码验证成功！',
        type: 'success',
        duration: 2000
      })
      
      // 播放成功音效
      playSuccessSound()
      
      // 关闭弹窗并刷新列表
      cancelVerify()
      emit('refresh')
    } else {
      ElMessage.error(response.message || '验证失败')
      
      // 播放失败音效
      playErrorSound()
    }
  } catch (error) {
    console.error('验证取餐码失败:', error)
    ElMessage.error('验证失败，请重试')
    playErrorSound()
  } finally {
    verifying.value = false
  }
}

// 格式化取餐码显示
const formatPickupCode = (pickupCode) => {
  if (!pickupCode || pickupCode.length !== 6) {
    return pickupCode
  }
  return pickupCode.substring(0, 3) + ' ' + pickupCode.substring(3)
}

// 格式化订单时间
const formatOrderTime = (timestamp) => {
  if (!timestamp) return '--:--'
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

// 计算制作用时
const calculateProcessingTime = (order) => {
  // 如果订单有直接的制作时间字段，优先使用
  if (order.processingTime) {
    return order.processingTime
  }
  
  // 使用准确的时间字段计算制作时长
  const acceptTime = order.paidAt || order.createdAt  // 接单时间（支付时间）
  const readyTime = order.readyAt || order.completedAt || order.completeTime  // 制作完成时间
  
  if (!acceptTime || !readyTime) {
    return order.estimatedTime || 0
  }
  
  const accept = new Date(acceptTime).getTime()
  const ready = new Date(readyTime).getTime()
  const processingMinutes = Math.floor((ready - accept) / (1000 * 60))
  
  return Math.max(processingMinutes, 0)
}

// 获取等待时间
const getWaitingTime = (order) => {
  if (!order.created_at && !order.createTime) return '未知'
  
  const createTime = new Date(order.created_at || order.createTime).getTime()
  const now = Date.now()
  const waitingMinutes = Math.floor((now - createTime) / (1000 * 60))
  
  if (waitingMinutes < 1) return '刚刚'
  if (waitingMinutes < 60) return `${waitingMinutes}分钟`
  
  const hours = Math.floor(waitingMinutes / 60)
  const minutes = waitingMinutes % 60
  return minutes > 0 ? `${hours}小时${minutes}分钟` : `${hours}小时`
}

// 格式化输入验证码显示
const formatPickupCodeInput = (input) => {
  if (!input) return '_ _ _   _ _ _'
  
  const paddedInput = input.padEnd(6, '_')
  return paddedInput.substring(0, 3).split('').join(' ') + '   ' + 
         paddedInput.substring(3, 6).split('').join(' ')
}

// 处理数字键盘输入
const handleKeyInput = (key) => {
  if (key === 'clear') {
    inputPickupCode.value = ''
  } else if (key === 'delete') {
    inputPickupCode.value = inputPickupCode.value.slice(0, -1)
  } else if (inputPickupCode.value.length < 6) {
    inputPickupCode.value += key
  }
  
  // 播放按键音效
  playKeySound()
}

// 处理顾客提供的取餐码输入
const handleCustomerCodeInput = () => {
  // 只允许数字输入
  customerProvidedCode.value = customerProvidedCode.value.replace(/\D/g, '')
  
  if (customerProvidedCode.value.length > 6) {
    customerProvidedCode.value = customerProvidedCode.value.substring(0, 6)
  }
  
  // 检查是否匹配
  const systemCode = currentOrder.value?.pickupCode || currentOrder.value?.pickup_code
  isCodeMatch.value = customerProvidedCode.value.length === 6 && 
                      customerProvidedCode.value === systemCode
  
  // 如果匹配，播放成功音效
  if (isCodeMatch.value) {
    playMatchSound()
  }
}

// 音效播放函数
const playSuccessSound = () => {
  try {
    const audio = new Audio('/sounds/success.mp3')
    audio.volume = 0.5
    audio.play().catch(e => console.log('音效播放失败:', e))
  } catch (e) {
    console.log('音效不可用:', e)
  }
}

const playErrorSound = () => {
  try {
    const audio = new Audio('/sounds/error.mp3')
    audio.volume = 0.5
    audio.play().catch(e => console.log('音效播放失败:', e))
  } catch (e) {
    console.log('音效不可用:', e)
  }
}

const playKeySound = () => {
  try {
    const audio = new Audio('/sounds/key.mp3')
    audio.volume = 0.3
    audio.play().catch(e => console.log('音效播放失败:', e))
  } catch (e) {
    console.log('音效不可用:', e)
  }
}

const playMatchSound = () => {
  try {
    const audio = new Audio('/sounds/match.mp3')
    audio.volume = 0.4
    audio.play().catch(e => console.log('音效播放失败:', e))
  } catch (e) {
    console.log('音效不可用:', e)
  }
}

// 取消验证
const cancelVerify = () => {
  verifyDialogVisible.value = false
  inputPickupCode.value = ''
  customerProvidedCode.value = ''
  verifyMethod.value = 'input'
  isCodeMatch.value = false
}

// 聚焦顾客输入框
const focusCustomerInput = () => {
  nextTick(() => {
    if (customerInput.value) {
      customerInput.value.focus()
    }
  })
}

// 对话框打开时的处理逻辑
const onDialogOpen = () => {
  // 可以添加一些打开对话框时的逻辑
}

// 对话框关闭时的处理逻辑
const onDialogClose = () => {
  // 可以添加一些关闭对话框时的逻辑
}
</script>

<style scoped>
/* 动画关键帧定义 */
@keyframes pulse {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.02);
  }
}

@keyframes codeGlow {
  from {
    box-shadow: 0 4px 8px rgba(253, 126, 20, 0.3);
  }
  to {
    box-shadow: 0 8px 16px rgba(253, 126, 20, 0.6);
  }
}

/* 优化后的取餐码区域样式 */
.pickup-code-section {
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  border: 1px solid #dee2e6;
  border-radius: 16px;
  margin: 10px 15px;
  padding: 16px;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.pickup-code-section.ready-highlight {
  background: linear-gradient(135deg, #fff3cd 0%, #ffeaa7 100%);
  border-color: #ffc107;
  box-shadow: 0 4px 12px rgba(255, 193, 7, 0.3);
  animation: pulse 2s infinite;
}

.pickup-code-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.header-left {
  display: flex;
  align-items: center;
  font-weight: 600;
  color: #495057;
}

.header-left .el-icon {
  margin-right: 6px;
  color: #6c757d;
}

.header-left .status-tag {
  margin-left: 8px;
}

.header-right .remaining-time {
  font-size: 12px;
  background: rgba(255, 255, 255, 0.8);
  padding: 4px 8px;
  border-radius: 12px;
  border: 1px solid rgba(0, 0, 0, 0.1);
}

.pickup-code-display {
  display: flex;
  justify-content: center;
  padding: 12px 0;
}

.code-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  transition: all 0.3s ease;
}

.code-container.clickable {
  cursor: pointer;
}

.code-container.clickable:hover {
  transform: scale(1.05);
}

.pickup-code {
  font-size: 32px;
  font-weight: 700;
  color: #dc3545;
  background: white;
  padding: 12px 20px;
  border-radius: 12px;
  border: 3px solid #dc3545;
  letter-spacing: 6px;
  text-align: center;
  box-shadow: 0 4px 8px rgba(220, 53, 69, 0.2);
  margin-bottom: 8px;
  transition: all 0.3s ease;
}

.ready-highlight .pickup-code {
  color: #fd7e14;
  border-color: #fd7e14;
  background: #fff;
  animation: codeGlow 1.5s ease-in-out infinite alternate;
}

.code-undertext {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.order-identifier {
  font-size: 12px;
  color: #6c757d;
  background: #f8f9fa;
  padding: 4px 8px;
  border-radius: 6px;
  border: 1px solid #dee2e6;
}

.click-hint {
  font-size: 11px;
  color: #28a745;
  font-weight: 500;
  opacity: 0.8;
}

.pickup-actions {
  margin-top: 12px;
}

.action-row {
  display: flex;
  gap: 12px;
  justify-content: center;
  margin-bottom: 8px;
}

.quick-verify-btn, .manual-verify-btn {
  border-radius: 24px;
  font-weight: 600;
  padding: 8px 20px;
  font-size: 14px;
}

.quick-verify-btn {
  background: linear-gradient(135deg, #28a745 0%, #20c997 100%);
  border: none;
  box-shadow: 0 2px 8px rgba(40, 167, 69, 0.3);
}

.manual-verify-btn {
  background: linear-gradient(135deg, #007bff 0%, #6610f2 100%);
  border: none;
  box-shadow: 0 2px 8px rgba(0, 123, 255, 0.3);
}

.action-tips {
  text-align: center;
  padding: 0 8px;
}

/* 优化验证弹窗样式 */
.verify-dialog {
  border-radius: 16px;
  overflow: hidden;
}

.verify-dialog :deep(.el-dialog) {
  position: fixed !important;
  top: 50% !important;
  left: 50% !important;
  transform: translate(-50%, -50%) !important;
  margin: 0 !important;
  max-height: 90vh;
  overflow-y: auto;
}

.verify-dialog :deep(.el-dialog__header) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 20px 24px;
  margin: 0;
}

.verify-dialog :deep(.el-dialog__title) {
  font-weight: 600;
  font-size: 18px;
}

.verify-dialog :deep(.el-dialog__body) {
  padding: 0;
}

.verify-dialog :deep(.el-dialog__footer) {
  padding: 0;
}

.verify-dialog-content {
  padding: 24px;
}

.order-info-card {
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 20px;
  border: 1px solid #dee2e6;
}

.order-summary {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.order-detail h4 {
  margin: 0 0 8px 0;
  color: #333;
  font-size: 16px;
}

.order-detail p {
  margin: 4px 0;
  color: #666;
  font-size: 14px;
}

.system-code {
  text-align: center;
}

.code-label {
  font-size: 12px;
  color: #666;
  margin-bottom: 4px;
}

.system-pickup-code {
  font-size: 24px;
  font-weight: 700;
  color: #dc3545;
  background: white;
  padding: 8px 16px;
  border-radius: 8px;
  border: 2px solid #dc3545;
  letter-spacing: 3px;
}

.verify-methods {
  margin-bottom: 20px;
}

.method-selector {
  width: 100%;
  display: flex;
}

.method-selector :deep(.el-radio-button) {
  flex: 1;
}

.method-selector :deep(.el-radio-button__inner) {
  width: 100%;
  border-radius: 8px;
  font-weight: 600;
  padding: 12px 20px;
}

/* 输入验证模式样式 */
.input-verify-section {
  background: #f8f9fa;
  border-radius: 12px;
  padding: 20px;
}

.input-display {
  text-align: center;
  margin-bottom: 20px;
}

.input-code {
  font-size: 32px;
  font-weight: 700;
  color: #007bff;
  font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
  letter-spacing: 2px;
  margin-bottom: 8px;
  min-height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.input-hint {
  color: #666;
  font-size: 14px;
}

.number-keyboard {
  max-width: 240px;
  margin: 0 auto;
}

.keyboard-row {
  display: flex;
  gap: 8px;
  margin-bottom: 8px;
  justify-content: center;
}

.key-btn {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  font-size: 18px;
  font-weight: 600;
  transition: all 0.2s ease;
  border: 2px solid #e9ecef;
  background: white;
}

.key-btn:hover {
  background: #007bff;
  color: white;
  border-color: #007bff;
  transform: scale(1.05);
}

.clear-btn {
  background: #dc3545;
  color: white;
  border-color: #dc3545;
  font-size: 14px;
}

.delete-btn {
  background: #6c757d;
  color: white;
  border-color: #6c757d;
  font-size: 16px;
}

/* 比对验证模式样式 */
.compare-verify-section {
  background: #f8f9fa;
  border-radius: 12px;
  padding: 20px;
}

.code-comparison {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 20px;
  gap: 16px;
}

.compare-item {
  text-align: center;
  flex: 1;
}

.compare-label {
  font-size: 12px;
  color: #666;
  margin-bottom: 8px;
  font-weight: 500;
}

.compare-code {
  font-size: 20px;
  font-weight: 700;
  padding: 12px 16px;
  border-radius: 8px;
  border: 2px solid;
  letter-spacing: 2px;
  min-height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.system-code {
  color: #dc3545;
  border-color: #dc3545;
  background: white;
}

.customer-code {
  color: #007bff;
  border-color: #007bff;
  background: white;
  cursor: pointer;
  transition: all 0.3s ease;
}

.customer-code:hover {
  background: #e3f2fd;
}

.compare-divider {
  font-size: 24px;
  color: #6c757d;
}

.quick-input {
  margin-bottom: 16px;
}

.customer-input :deep(.el-input__inner) {
  text-align: center;
  letter-spacing: 2px;
  font-weight: 600;
  font-size: 16px;
}

.match-alert {
  border-radius: 8px;
}

.match-alert :deep(.el-alert__title) {
  font-weight: 600;
}

/* 验证状态样式 */
.verify-status {
  text-align: center;
  padding: 20px;
}

.loading-content p {
  margin: 12px 0;
  color: #666;
  font-size: 14px;
}

/* 弹窗底部样式 */
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 16px 24px;
  background: #f8f9fa;
  border-top: 1px solid #dee2e6;
}

.dialog-footer .el-button {
  border-radius: 8px;
  font-weight: 600;
  padding: 10px 24px;
}

/* 移动端响应式优化 */
@media (max-width: 768px) {
  .verify-dialog :deep(.el-dialog) {
    width: 95vw !important;
    max-width: 95vw !important;
    top: 50% !important;
    left: 50% !important;
    transform: translate(-50%, -50%) !important;
    margin: 0 !important;
    max-height: 85vh !important;
    border-radius: 12px;
  }
  
  .verify-dialog-content {
    padding: 16px;
  }
  
  .order-summary {
    flex-direction: column;
    gap: 12px;
    text-align: center;
  }
  
  .code-comparison {
    flex-direction: column;
    gap: 12px;
  }
  
  .compare-code {
    font-size: 18px;
    padding: 10px 12px;
  }
  
  .system-pickup-code {
    font-size: 20px;
    padding: 6px 12px;
  }
  
  .input-code {
    font-size: 28px;
  }
  
  .method-selector :deep(.el-radio-button__inner) {
    padding: 8px 12px;
    font-size: 14px;
  }
  
  .order-header {
    padding: 10px 12px;
  }
  
  .order-content {
    padding: 12px;
  }
  
  .order-completion-info {
    margin: 0 12px 12px;
    padding: 6px 10px;
  }
  
  .pickup-code-section {
    margin: 10px 12px;
    padding: 12px;
  }
  
  .pickup-code {
    font-size: 28px;
    padding: 8px 16px;
    letter-spacing: 4px;
  }
  
  .action-row {
    flex-direction: column;
    gap: 8px;
  }
  
  .quick-verify-btn, .manual-verify-btn {
    width: 100%;
    font-size: 13px;
    padding: 6px 16px;
  }
  
  .order-customer {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
  
  .meal-info {
    margin-left: 0;
    margin-top: 4px;
  }
  
  .order-amount {
    align-self: flex-end;
  }
}

/* 小屏幕优化 */
@media (max-width: 480px) {
  .verify-dialog :deep(.el-dialog) {
    width: 98vw !important;
    max-width: 98vw !important;
    max-height: 90vh !important;
    border-radius: 8px;
  }
  
  .verify-dialog-content {
    padding: 12px;
  }
  
  .order-info-card {
    padding: 12px;
    margin-bottom: 16px;
  }
  
  .number-keyboard {
    max-width: 200px;
  }
  
  .key-btn {
    width: 50px;
    height: 50px;
    font-size: 16px;
  }
  
  .pickup-code {
    font-size: 24px;
    padding: 6px 12px;
    letter-spacing: 3px;
  }
  
  .order-items {
    padding: 6px 8px;
  }
  
  .order-item {
    padding: 4px 0;
  }
  
  .item-name {
    font-size: 13px;
  }
  
  .item-price {
    font-size: 12px;
  }
}

/* 订单列表基础样式 */
.orders-list {
  padding: 0;
  margin: 0;
}

/* 分组样式 */
.grouped-orders {
  padding: 0;
  margin: 0;
}

.order-group {
  margin-bottom: 24px;
}

.group-header {
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  border-radius: 12px 12px 0 0;
  padding: 16px 20px;
  border-bottom: 1px solid #dee2e6;
}

.group-title {
  display: flex;
  align-items: center;
  margin-bottom: 4px;
}

.title-icon {
  font-size: 20px;
  margin-right: 8px;
}

.group-name {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-right: 8px;
}

.count-tag {
  font-weight: 600;
}

.group-subtitle {
  font-size: 13px;
  color: #666;
  margin-left: 28px;
}

/* 待取餐订单组样式 */
.ready-group .group-header {
  background: linear-gradient(135deg, #fff9c4 0%, #fef3c7 100%);
  border-bottom-color: #fcd34d;
}

.ready-group .title-icon {
  color: #f59e0b;
}

.ready-group .group-name {
  color: #92400e;
}

/* 已完成订单组样式 */
.completed-group .group-header {
  background: linear-gradient(135deg, #ecfdf5 0%, #d1fae5 100%);
  border-bottom-color: #a7f3d0;
}

.completed-group .title-icon {
  color: #059669;
}

.completed-group .group-name {
  color: #065f46;
}

/* 订单卡片样式调整 */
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
  transform: translateY(-2px);
}

.ready-order {
  border-left: 4px solid #f59e0b;
  box-shadow: 0 2px 8px rgba(245, 158, 11, 0.1);
}

.ready-order:hover {
  box-shadow: 0 4px 16px rgba(245, 158, 11, 0.15);
}

.completed-order {
  border-left: 4px solid #059669;
  box-shadow: 0 2px 8px rgba(5, 150, 105, 0.1);
  opacity: 0.85;
}

.completed-order:hover {
  opacity: 1;
  box-shadow: 0 4px 12px rgba(5, 150, 105, 0.15);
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

.order-status :deep(.el-tag) {
  border-radius: 4px;
  font-weight: 500;
  padding: 2px 8px;
}

.order-content {
  padding: 15px;
}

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

.order-completion-info {
  background: #f0f9eb;
  padding: 8px 12px;
  border-radius: 8px;
  font-size: 13px;
  color: #67c23a;
  margin: 0 15px 15px;
  display: flex;
  align-items: center;
  justify-content: flex-end;
}

.completion-time-label {
  font-weight: 500;
  margin-right: 4px;
}

.completion-time {
  font-weight: 600;
}

/* 空状态和加载状态 */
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

/* 已完成订单的取餐码样式 */
.completed-code {
  background: linear-gradient(135deg, #ecfdf5 0%, #d1fae5 100%);
  border-color: #a7f3d0;
}

.completed-code .pickup-code {
  color: #059669;
  border-color: #059669;
  background: rgba(255, 255, 255, 0.9);
  opacity: 0.8;
}

.completed-code .code-container.completed {
  cursor: default;
}

.completed-code .code-container.completed:hover {
  transform: none;
}

.completed-hint {
  font-size: 11px;
  color: #059669;
  font-weight: 500;
  opacity: 0.8;
}

.completed-time {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  background: rgba(255, 255, 255, 0.8);
  padding: 4px 8px;
  border-radius: 12px;
  border: 1px solid rgba(5, 150, 105, 0.2);
}

/* 已完成订单信息样式 */
.completed-info {
  background: #ecfdf5;
  color: #059669;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.pickup-confirmation {
  display: flex;
  align-items: center;
  gap: 4px;
  font-weight: 600;
  font-size: 13px;
}
</style> 