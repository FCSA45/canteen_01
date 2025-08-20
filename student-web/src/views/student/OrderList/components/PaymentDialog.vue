<template>
  <el-dialog
    v-model="dialogVisible"
    title="订单支付"
    width="400px"
    :close-on-click-modal="false"
    :close-on-press-escape="false"
    class="payment-dialog"
    @close="handleClose">
    
    <div class="payment-container" v-if="order">
      <!-- 订单信息 -->
      <div class="order-summary">
        <div class="order-header">
          <span class="order-no">订单号：{{ order.orderNumber || order.orderNo }}</span>
          <span class="order-amount">¥{{ order.totalPrice.toFixed(2) }}</span>
        </div>
        <div class="order-details">
          <div class="restaurant-info">
            <el-icon><Shop /></el-icon>
            <span>{{ order.canteenName }} · {{ order.windowName }}</span>
          </div>
          <div class="dishes-info">
            {{ dishesText }}
          </div>
          <!-- 添加就餐信息显示 -->
          <div class="dining-info">
            <div class="dining-item">
              <el-icon><KnifeFork /></el-icon>
              <span class="dining-label">就餐方式：</span>
              <span class="dining-value">{{ getDiningTypeText(order.mealType || order.diningType) }}</span>
            </div>
            <div v-if="order.pickupTime || order.reservedTime" class="dining-item">
              <el-icon><Clock /></el-icon>
              <span class="dining-label">预约时间：</span>
              <span class="dining-value">{{ formatPickupTime(order.pickupTime || order.reservedTime) }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 支付方式选择 -->
      <div class="payment-methods">
        <h4>选择支付方式</h4>
        <div class="method-list">
          <!-- 余额支付 -->
          <div 
            class="payment-method"
            :class="{ active: selectedMethod === 'balance' }"
            @click="selectMethod('balance')">
            <div class="method-left">
              <el-icon class="method-icon balance-icon"><Wallet /></el-icon>
              <div class="method-info">
                <span class="method-name">余额支付</span>
                <span class="method-desc">余额：¥{{ userBalance.toFixed(2) }}</span>
              </div>
            </div>
            <el-radio 
              v-model="selectedMethod" 
              value="balance"
              @click.stop />
          </div>

          <!-- 支付宝 -->
          <div 
            class="payment-method"
            :class="{ active: selectedMethod === 'alipay' }"
            @click="selectMethod('alipay')">
            <div class="method-left">
              <el-icon class="method-icon alipay-icon"><Money /></el-icon>
              <div class="method-info">
                <span class="method-name">支付宝</span>
                <span class="method-desc">使用支付宝安全支付</span>
              </div>
            </div>
            <el-radio 
              v-model="selectedMethod" 
              value="alipay"
              @click.stop />
          </div>

          <!-- 微信支付 -->
          <div 
            class="payment-method"
            :class="{ active: selectedMethod === 'wechat' }"
            @click="selectMethod('wechat')">
            <div class="method-left">
              <el-icon class="method-icon wechat-icon"><ChatDotSquare /></el-icon>
              <div class="method-info">
                <span class="method-name">微信支付</span>
                <span class="method-desc">使用微信安全支付</span>
              </div>
            </div>
            <el-radio 
              v-model="selectedMethod" 
              value="wechat"
              @click.stop />
          </div>
        </div>
      </div>

      <!-- 支付密码输入（余额支付时显示） -->
      <div v-if="selectedMethod === 'balance'" class="password-section">
        <h4>输入支付密码</h4>
        <el-input
          v-model="paymentPassword"
          type="password"
          placeholder="请输入6位支付密码"
          maxlength="6"
          show-password
          @keyup.enter="handlePayment" />
        <div class="password-tips">
          <el-icon><InfoFilled /></el-icon>
          <span>请输入您的6位数字支付密码</span>
        </div>
      </div>

      <!-- 余额不足提示 -->
      <div v-if="selectedMethod === 'balance' && !isBalanceSufficient" class="insufficient-balance">
        <el-icon class="warning-icon"><WarningFilled /></el-icon>
        <span>余额不足，请选择其他支付方式或充值</span>
        <el-button size="small" type="primary" link @click="goToRecharge">去充值</el-button>
      </div>
    </div>

    <template #footer>
      <div class="payment-footer">
        <el-button @click="handleClose" :disabled="paying">取消</el-button>
        <el-button 
          type="primary" 
          @click="handlePayment"
          :loading="paying"
          :disabled="!canPay">
          {{ paymentButtonText }}
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Shop, Wallet, Money, ChatDotSquare, InfoFilled, WarningFilled, KnifeFork, Clock 
} from '@element-plus/icons-vue'
import { initiatePayment } from '@/api/order'
import { balancePay } from '@/api/payment'
import { getBalance } from '@/api/user'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  order: {
    type: Object,
    default: null
  }
})

const emit = defineEmits(['update:modelValue', 'payment-success', 'close'])

const dialogVisible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

// 支付状态
const selectedMethod = ref('balance')
const paymentPassword = ref('')
const paying = ref(false)
const userBalance = ref(0)

// 计算属性
const dishesText = computed(() => {
  if (!props.order?.dishes) return ''
  const dishes = props.order.dishes
  if (dishes.length <= 2) {
    return dishes.map(dish => 
      `${dish.name}${dish.quantity > 1 ? `×${dish.quantity}` : ''}`
    ).join('、')
  } else {
    const firstTwo = dishes.slice(0, 2)
    return firstTwo.map(dish => 
      `${dish.name}${dish.quantity > 1 ? `×${dish.quantity}` : ''}`
    ).join('、') + ` 等${dishes.length}样`
  }
})

const isBalanceSufficient = computed(() => {
  return userBalance.value >= (props.order?.totalPrice || 0)
})

const canPay = computed(() => {
  if (!props.order) return false
  if (selectedMethod.value === 'balance') {
    return isBalanceSufficient.value && paymentPassword.value.length === 6 && !paying.value
  }
  return !paying.value
})

const paymentButtonText = computed(() => {
  if (paying.value) {
    return '支付中...'
  }
  if (selectedMethod.value === 'balance' && !isBalanceSufficient.value) {
    return '余额不足'
  }
  const amount = props.order?.totalPrice?.toFixed(2) || '0.00'
  return `支付 ¥${amount}`
})

// 方法
const selectMethod = (method) => {
  selectedMethod.value = method
  paymentPassword.value = ''
}

const loadUserBalance = async () => {
  try {
    console.log('正在获取用户余额...')
    const response = await getBalance()
    console.log('余额API响应:', response)
    
    if (response.code === 200 && response.data) {
      // 确保从正确的字段获取余额数据
      const balance = response.data.balance || response.data.current_balance || response.data.available_balance || 0
      console.log('解析的余额数据:', balance, '数据类型:', typeof balance)
      
      // 确保余额是数字类型
      userBalance.value = Number(balance) || 0
      console.log('设置的用户余额:', userBalance.value)
    } else {
      console.warn('余额API返回异常:', response)
      userBalance.value = 0
    }
  } catch (error) {
    console.error('获取用户余额失败:', error)
    userBalance.value = 0
  }
}

const handlePayment = async () => {
  if (!canPay.value) return

  paying.value = true
  
  try {
    let result
    
    if (selectedMethod.value === 'balance') {
      // 余额支付
      result = await balancePay({
        orderId: props.order.id,
        amount: props.order.totalPrice,
        password: paymentPassword.value
      })
    } else {
      // 第三方支付
      result = await initiatePayment({
        orderId: props.order.id,
        paymentMethod: selectedMethod.value,
        amount: props.order.totalPrice
      })
    }

    if (result.code === 200) {
      if (selectedMethod.value === 'balance') {
        // 余额支付直接成功
        ElMessage.success('支付成功！')
        emit('payment-success', {
          order: props.order,
          paymentMethod: selectedMethod.value,
          result: result.data
        })
        handleClose()
      } else {
        // 第三方支付需要跳转
        if (result.data.needAction) {
          if (selectedMethod.value === 'alipay' && result.data.paymentUrl) {
            window.open(result.data.paymentUrl, '_blank')
          } else if (selectedMethod.value === 'wechat' && result.data.jumpInfo?.qrCode) {
            // 显示微信支付二维码
            await showWechatQRCode(result.data.jumpInfo.qrCode)
          }
          
          // 等待支付结果
          await waitForPaymentResult(result.data.paymentNo)
        }
      }
    } else {
      throw new Error(result.message || '支付失败')
    }
  } catch (error) {
    console.error('支付失败:', error)
    ElMessage.error(error.message || '支付失败，请重试')
  } finally {
    paying.value = false
  }
}

const showWechatQRCode = async (qrCode) => {
  return new Promise((resolve) => {
    ElMessageBox.alert(
      `<div style="text-align: center; padding: 20px;">
        <div style="margin-bottom: 16px; font-size: 16px; color: #303133;">请使用微信扫码支付</div>
        <div style="margin-bottom: 16px;">
          <img src="https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=${encodeURIComponent(qrCode)}" 
               style="width: 200px; height: 200px; border: 1px solid #ddd;" />
        </div>
        <div style="color: #909399; font-size: 14px;">扫码后请在微信中完成支付</div>
      </div>`,
      '微信支付',
      {
        dangerouslyUseHTMLString: true,
        confirmButtonText: '已完成支付',
        cancelButtonText: '取消支付',
        showCancelButton: true,
        beforeClose: (action, instance, done) => {
          resolve(action === 'confirm')
          done()
        }
      }
    )
  })
}

const waitForPaymentResult = async (paymentNo) => {
  // 这里应该轮询支付状态或使用WebSocket
  // 简化实现，实际项目中需要完善
  setTimeout(() => {
    ElMessage.success('支付成功！')
    emit('payment-success', {
      order: props.order,
      paymentMethod: selectedMethod.value,
      paymentNo
    })
    handleClose()
  }, 3000)
}

const goToRecharge = () => {
  // 跳转到充值页面
  handleClose()
  // router.push('/student/recharge')
  ElMessage.info('跳转到充值页面...')
}

const handleClose = () => {
  dialogVisible.value = false
  selectedMethod.value = 'balance'
  paymentPassword.value = ''
  paying.value = false
  emit('close')
}

// 获取就餐方式文本
const getDiningTypeText = (mealType) => {
  const diningTypeMap = {
    'dine_in': '堂食',
    'takeout': '外带',
    'take_out': '外带',
    'reservation': '预约'
  }
  return diningTypeMap[mealType] || mealType || '未设置'
}

// 格式化预约时间
const formatPickupTime = (pickupTime) => {
  if (!pickupTime) return '未设置'
  
  try {
    const date = new Date(pickupTime)
    if (isNaN(date.getTime())) return '未设置'
    
    const now = new Date()
    const today = new Date(now.getFullYear(), now.getMonth(), now.getDate())
    const tomorrow = new Date(today.getTime() + 24 * 60 * 60 * 1000)
    const pickupDate = new Date(date.getFullYear(), date.getMonth(), date.getDate())
    
    let dateStr = ''
    if (pickupDate.getTime() === today.getTime()) {
      dateStr = '今天'
    } else if (pickupDate.getTime() === tomorrow.getTime()) {
      dateStr = '明天'
    } else {
      const month = (date.getMonth() + 1).toString().padStart(2, '0')
      const day = date.getDate().toString().padStart(2, '0')
      dateStr = `${month}-${day}`
    }
    
    const hours = date.getHours().toString().padStart(2, '0')
    const minutes = date.getMinutes().toString().padStart(2, '0')
    
    return `${dateStr} ${hours}:${minutes}`
  } catch (error) {
    console.error('格式化时间失败:', error)
    return '未设置'
  }
}

// 监听弹窗打开，加载用户余额
watch(() => props.modelValue, (newVal) => {
  if (newVal && props.order) {
    loadUserBalance()
  }
})

onMounted(() => {
  if (props.modelValue && props.order) {
    loadUserBalance()
  }
})
</script>

<style scoped>
.payment-dialog {
  --el-dialog-border-radius: 12px;
}

.payment-container {
  padding: 0;
}

/* 订单摘要 */
.order-summary {
  background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 20px;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.order-no {
  font-size: 14px;
  color: var(--el-text-color-regular);
}

.order-amount {
  font-size: 20px;
  font-weight: 600;
  color: var(--el-color-danger);
}

.order-details {
  space-y: 8px;
}

.restaurant-info {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: var(--el-text-color-primary);
  margin-bottom: 4px;
}

.dishes-info {
  font-size: 13px;
  color: var(--el-text-color-regular);
  line-height: 1.4;
}

/* 就餐信息样式 */
.dining-info {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid var(--el-border-color-lighter);
}

.dining-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: var(--el-text-color-regular);
  margin-bottom: 6px;
}

.dining-item:last-child {
  margin-bottom: 0;
}

.dining-label {
  color: var(--el-text-color-secondary);
  min-width: 70px;
}

.dining-value {
  color: var(--el-text-color-primary);
  font-weight: 500;
}

/* 支付方式 */
.payment-methods h4 {
  margin: 0 0 12px 0;
  font-size: 16px;
  color: var(--el-text-color-primary);
}

.method-list {
  space-y: 8px;
}

.payment-method {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px;
  border: 1px solid var(--el-border-color-light);
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s ease;
  margin-bottom: 8px;
}

.payment-method:hover {
  border-color: var(--el-color-primary);
  background-color: var(--el-color-primary-light-9);
}

.payment-method.active {
  border-color: var(--el-color-primary);
  background-color: var(--el-color-primary-light-9);
}

.method-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.method-icon {
  width: 32px;
  height: 32px;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
}

.balance-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.alipay-icon {
  background: linear-gradient(135deg, #1677ff 0%, #69b1ff 100%);
  color: white;
}

.wechat-icon {
  background: linear-gradient(135deg, #52c41a 0%, #95de64 100%);
  color: white;
}

.method-info {
  display: flex;
  flex-direction: column;
}

.method-name {
  font-size: 14px;
  font-weight: 500;
  color: var(--el-text-color-primary);
}

.method-desc {
  font-size: 12px;
  color: var(--el-text-color-regular);
}

/* 支付密码 */
.password-section {
  margin-top: 20px;
}

.password-section h4 {
  margin: 0 0 12px 0;
  font-size: 16px;
  color: var(--el-text-color-primary);
}

.password-tips {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-top: 8px;
  font-size: 12px;
  color: var(--el-text-color-placeholder);
}

/* 余额不足提示 */
.insufficient-balance {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 12px;
  padding: 8px 12px;
  background-color: var(--el-color-warning-light-9);
  border: 1px solid var(--el-color-warning-light-5);
  border-radius: 6px;
  font-size: 13px;
  color: var(--el-color-warning-dark-2);
}

.warning-icon {
  color: var(--el-color-warning);
}

/* 底部操作 */
.payment-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}
</style> 