<template>
  <el-dialog
    :model-value="visible"
    @update:model-value="$emit('update:visible', $event)"
    title="确认订单"
    :width="dialogWidth"
    :close-on-click-modal="false"
    :top="isMobile ? 'auto' : '50px'"
    class="checkout-dialog"
    :class="{'mobile-dialog': isMobile}"
    :append-to-body="true">
    <div class="checkout-content">
      <!-- 商品列表区域 -->
      <div class="checkout-card">
        <div class="checkout-section-title">
          <span class="title-text">已选商品</span>
          <span class="items-count">共{{ selectedItems.length }}件</span>
        </div>
        <div class="items-list">
          <div v-for="item in selectedItems" 
              :key="item.id" 
              class="checkout-item">
            <div class="item-left">
              <el-image 
                :src="item.dishImage" 
                class="item-image"
                fit="cover">
                <template #error>
                  <div class="image-placeholder">
                    <el-icon><Picture /></el-icon>
                  </div>
                </template>
              </el-image>
              <div class="item-info">
                <span class="item-name">{{ item.dishName || '未知菜品' }}</span>
                <span class="item-spec" v-if="item.specifications">{{ item.specifications }}</span>
                <span class="item-window" v-if="item.windowName">{{ item.windowName }}</span>
                <span class="item-price">¥{{ formatPrice(item.price) }}</span>
              </div>
            </div>
            <div class="item-right">
              <span class="item-quantity">x{{ item.quantity }}</span>
              <span class="item-total">¥{{ formatPrice(item.totalPrice || item.price * item.quantity) }}</span>
            </div>
          </div>
        </div>
        <div class="checkout-total">
          <div class="total-left">
            <span>合计</span>
            <span class="items-small-count">({{ selectedItems.length }}件)</span>
          </div>
          <div class="total-amount">¥{{ totalPrice.toFixed(2) }}</div>
        </div>
      </div>
      
      <!-- 就餐信息区域 -->
      <div class="checkout-card">
        <div class="checkout-section-title">
          <span class="title-text">就餐信息</span>
        </div>
        
        <div class="checkout-form">
          <el-form :model="form" :rules="rules" ref="formRef" label-position="top">
            <el-form-item label="预计取餐时间" prop="pickupDateTime" class="form-item">
              <!-- 时间选择切换按钮 -->
              <div class="time-selector-header">
                <el-button 
                  type="text" 
                  class="time-selector-toggle"
                  @click="toggleTimeSelector">
                  <span>{{ showTimeSelector ? '收起取餐时间' : '选择取餐时间' }}</span>
                  <el-icon :class="{'rotate-180': showTimeSelector}">
                    <ArrowDown />
                  </el-icon>
                </el-button>
                <!-- 显示已选时间 -->
                <div v-if="!showTimeSelector && form.pickupDateTime.dateLabel" class="selected-time-display">
                  <span class="selected-time-text">{{ form.pickupDateTime.dateLabel }} {{ form.pickupDateTime.timeLabel }}</span>
                </div>
              </div>
              
              <!-- 时间选择器区域 -->
              <transition name="slide-fade">
                <div v-if="showTimeSelector" class="time-selector-container">
                  <DateTimeSelector 
                    v-model="form.pickupDateTime"
                    :window-id="getWindowId()"
                    @change="onPickupTimeChange" />
                </div>
              </transition>
            </el-form-item>
            
            <el-form-item label="就餐方式" prop="diningType" class="form-item">
              <div class="custom-radio-group">
                <div 
                  class="custom-radio-item" 
                  :class="{'active': form.diningType === 'dine_in'}"
                  @click="form.diningType = 'dine_in'">
                  <div class="radio-icon">
                    <el-icon><KnifeFork /></el-icon>
                  </div>
                  <div class="radio-text">堂食</div>
                </div>
                <div 
                  class="custom-radio-item" 
                  :class="{'active': form.diningType === 'take_out'}"
                  @click="form.diningType = 'take_out'">
                  <div class="radio-icon">
                    <el-icon><TakeawayBox /></el-icon>
                  </div>
                  <div class="radio-text">外带</div>
                </div>
              </div>
            </el-form-item>

            <el-form-item label="支付方式" prop="paymentMethod" class="form-item">
              <div class="payment-methods">
                <div 
                  class="payment-method-item" 
                  :class="{'active': form.paymentMethod === 'alipay'}"
                  @click="selectPaymentMethod('alipay')">
                  <div class="payment-icon alipay-icon">支</div>
                  <div class="payment-text">支付宝</div>
                </div>
                <div 
                  class="payment-method-item" 
                  :class="{'active': form.paymentMethod === 'wechat'}"
                  @click="selectPaymentMethod('wechat')">
                  <div class="payment-icon wechat-icon">微</div>
                  <div class="payment-text">微信支付</div>
                </div>
                <div 
                  class="payment-method-item" 
                  :class="{'active': form.paymentMethod === 'balance', 'loading': balanceLoading}"
                  @click="selectPaymentMethod('balance')">
                  <div class="payment-icon balance-icon">余</div>
                  <div class="payment-text">
                    余额支付
                    <div v-if="userBalance !== null" class="balance-amount">
                      (余额: ¥{{ userBalance.toFixed(2) }})
                    </div>
                  </div>
                </div>
              </div>
            </el-form-item>

            <el-form-item label="备注信息" prop="remark" class="form-item">
              <el-input
                v-model="form.remark"
                type="textarea"
                :rows="2"
                maxlength="50"
                show-word-limit
                placeholder="可以告诉我们您的特殊需求（选填）"
                resize="none"
                class="remark-input">
              </el-input>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </div>
    
    <template #footer>
      <div class="dialog-footer">
        <div class="footer-left">
          <div class="total-label">需支付：</div>
          <div class="total-price">¥{{ totalPrice.toFixed(2) }}</div>
        </div>
        <div class="footer-right">
          <el-button class="cancel-btn" @click="handleCancel">取消</el-button>
          <el-button class="submit-btn" type="primary" @click="handleSubmit" :loading="submitting || paymentLoading">
            {{ (submitting || paymentLoading) ? '处理中...' : '提交订单' }}
          </el-button>
        </div>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed, reactive, onMounted, onUnmounted } from 'vue';
import { Picture, KnifeFork, TakeawayBox, ArrowDown } from '@element-plus/icons-vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import DateTimeSelector from './DateTimeSelector.vue';
import { getBalance } from '@/api/user';
import { alipayPay, wechatPay, balancePay } from '@/api/payment';

const props = defineProps({
  visible: {
    type: Boolean,
    required: true
  },
  selectedItems: {
    type: Array,
    default: () => []
  },
  submitting: {
    type: Boolean,
    default: false
  }
});

const emit = defineEmits(['update:visible', 'submit', 'cancel']);

// 响应式窗口宽度
const windowWidth = ref(window.innerWidth);
const isMobile = computed(() => windowWidth.value <= 480);
const isSmallScreen = computed(() => windowWidth.value <= 768);

// 动态计算对话框宽度
const dialogWidth = computed(() => {
  if (isMobile.value) {
    return '100%';
  } else if (isSmallScreen.value) {
    return '95%';
  } else {
    return '500px';
  }
});

// 监听窗口大小变化
const handleResize = () => {
  windowWidth.value = window.innerWidth;
};

onMounted(() => {
  window.addEventListener('resize', handleResize);
});

onUnmounted(() => {
  window.removeEventListener('resize', handleResize);
});

// 表单引用
const formRef = ref(null);

// 时间选择器展开状态
const showTimeSelector = ref(false);

// 支付相关状态
const userBalance = ref(null);
const balanceLoading = ref(false);
const paymentLoading = ref(false);

// 表单数据
const form = reactive({
  pickupDateTime: { date: '', time: '', dateLabel: '', timeLabel: '' },
  diningType: 'dine_in',
  paymentMethod: 'alipay',
  remark: ''
});

// 验证规则
const rules = {
  pickupDateTime: [
    { 
      required: true, 
      validator: (rule, value, callback) => {
        if (!value || !value.date || !value.time) {
          callback(new Error('请选择取餐日期和时间'));
          return;
        }
        callback();
      },
      trigger: 'change' 
    }
  ],
  diningType: [
    { required: true, message: '请选择就餐方式', trigger: 'change' }
  ]
};

// 计算总价
const totalPrice = computed(() => {
  return props.selectedItems.reduce((total, item) => {
    // 优先使用后端计算的totalPrice，如果没有则使用price * quantity
    const itemTotal = item.totalPrice || (item.price * item.quantity);
    return total + itemTotal;
  }, 0);
});

// 处理取消
const handleCancel = () => {
  emit('update:visible', false);
  emit('cancel');
};

// 选择支付方式
const selectPaymentMethod = async (method) => {
  form.paymentMethod = method;
  
  // 如果选择余额支付，获取用户余额信息
  if (method === 'balance' && userBalance.value === null) {
    await loadUserBalance();
  }
};

// 获取用户余额
const loadUserBalance = async () => {
  try {
    balanceLoading.value = true;
    console.log('CheckoutDialog - 正在获取用户余额...');
    const response = await getBalance();
    console.log('CheckoutDialog - 余额API响应:', response);
    
    if (response.code === 200 && response.data) {
      // 确保从正确的字段获取余额数据
      const balance = response.data.balance || response.data.current_balance || response.data.available_balance || 0;
      console.log('CheckoutDialog - 解析的余额数据:', balance, '数据类型:', typeof balance);
      
      // 确保余额是数字类型
      userBalance.value = Number(balance) || 0;
      console.log('CheckoutDialog - 设置的用户余额:', userBalance.value);
    } else {
      console.warn('CheckoutDialog - 余额API返回异常:', response);
      userBalance.value = 0;
    }
  } catch (error) {
    console.error('CheckoutDialog - 获取余额失败:', error);
    ElMessage.error('获取余额信息失败');
    userBalance.value = 0;
  } finally {
    balanceLoading.value = false;
  }
};

// 处理支付
const handlePayment = async (orderData) => {
  try {
    paymentLoading.value = true;
    let paymentResult;
    
    switch (form.paymentMethod) {
      case 'alipay':
        paymentResult = await handleAlipayPayment(orderData);
        break;
      case 'wechat':
        paymentResult = await handleWechatPayment(orderData);
        break;
      case 'balance':
        paymentResult = await handleBalancePayment(orderData);
        break;
      default:
        throw new Error('不支持的支付方式');
    }
    
    if (paymentResult.success) {
      ElMessage.success('支付成功');
      emit('update:visible', false);
      // 可以在这里触发订单刷新等操作
    }
    
    return paymentResult;
  } catch (error) {
    console.error('支付失败:', error);
    ElMessage.error(error.message || '支付失败，请重试');
    throw error;
  } finally {
    paymentLoading.value = false;
  }
};

// 支付宝支付处理
const handleAlipayPayment = async (orderData) => {
  const paymentData = {
    orderId: orderData.orderId,
    amount: totalPrice.value,
    subject: `餐厅订单支付`,
    returnUrl: window.location.origin + '/student/order/success'
  };
  
  const response = await alipayPay(paymentData);
  if (response.code === 200) {
    // 跳转到支付宝支付页面
    if (response.data.paymentUrl) {
      window.open(response.data.paymentUrl, '_blank');
    }
    return { success: true, data: response.data };
  }
  throw new Error(response.message || '支付宝支付失败');
};

// 微信支付处理
const handleWechatPayment = async (orderData) => {
  const paymentData = {
    orderId: orderData.orderId,
    amount: totalPrice.value,
    description: `餐厅订单支付`
  };
  
  const response = await wechatPay(paymentData);
  if (response.code === 200) {
    // 根据环境调用微信支付
    if (response.data.mweb_url) {
      // H5支付
      window.open(response.data.mweb_url, '_blank');
    } else if (response.data.qr_code) {
      // 显示二维码支付
      await showWechatQRCode(response.data.qr_code);
    }
    return { success: true, data: response.data };
  }
  throw new Error(response.message || '微信支付失败');
};

// 余额支付处理
const handleBalancePayment = async (orderData) => {
  // 检查余额是否足够
  if (userBalance.value < totalPrice.value) {
    throw new Error('余额不足，请选择其他支付方式');
  }
  
  // 弹出支付密码确认框
  const password = await showBalancePaymentDialog();
  
  const paymentData = {
    orderId: orderData.orderId,
    amount: totalPrice.value,
    password: password
  };
  
  const response = await balancePay(paymentData);
  if (response.code === 200) {
    // 更新本地余额
    userBalance.value = response.data.balance_after;
    return { success: true, data: response.data };
  }
  throw new Error(response.message || '余额支付失败');
};

// 显示余额支付确认对话框
const showBalancePaymentDialog = async () => {
  return new Promise((resolve, reject) => {
    ElMessageBox.prompt(
      `确认使用余额支付 ¥${totalPrice.value.toFixed(2)}？\n当前余额：¥${userBalance.value.toFixed(2)}`,
      '余额支付确认',
      {
        confirmButtonText: '确认支付',
        cancelButtonText: '取消',
        inputPlaceholder: '请输入支付密码',
        inputType: 'password',
        inputValidator: (value) => {
          if (!value) {
            return '请输入支付密码';
          }
          if (value.length < 6) {
            return '支付密码不能少于6位';
          }
          return true;
        }
      }
    ).then(({ value }) => {
      resolve(value);
    }).catch(() => {
      reject(new Error('用户取消支付'));
    });
  });
};

// 显示微信二维码支付
const showWechatQRCode = async (qrCode) => {
  return new Promise((resolve) => {
    ElMessageBox.alert(
      `<div style="text-align: center;">
        <p>请使用微信扫码支付</p>
        <img src="${qrCode}" style="width: 200px; height: 200px; margin: 10px auto;" />
        <p style="color: #909399; font-size: 12px;">扫码后请在微信中完成支付</p>
      </div>`,
      '微信支付',
      {
        dangerouslyUseHTMLString: true,
        confirmButtonText: '已完成支付',
        callback: () => {
          resolve();
        }
      }
    );
  });
};

// 处理提交
const handleSubmit = async () => {
  if (!formRef.value) return;
  
  try {
    await formRef.value.validate();
    
    const orderData = {
      items: props.selectedItems,
      pickupDate: form.pickupDateTime.date,
      pickupTimeSlot: form.pickupDateTime.time,
      dateLabel: form.pickupDateTime.dateLabel,
      timeLabel: form.pickupDateTime.timeLabel,
      diningType: form.diningType,
      paymentMethod: form.paymentMethod,
      remark: form.remark,
      windowId: getWindowId(),
      restaurantId: props.selectedItems?.[0]?.restaurantId || null,
      type: form.diningType === 'dine_in' ? 1 : 2
    };
    
    // 先提交订单，获取订单ID后进行支付
    emit('submit', orderData);
  } catch (error) {
    console.error('表单验证失败:', error);
  }
};

// 格式化价格
const formatPrice = (price) => {
  if (typeof price !== 'number' || isNaN(price)) {
    return '0.00';
  }
  return price.toFixed(2);
};

// 获取窗口ID（从选中商品中获取）
const getWindowId = () => {
  return props.selectedItems?.[0]?.windowId || null;
};

// 切换时间选择器显示状态
const toggleTimeSelector = () => {
  showTimeSelector.value = !showTimeSelector.value;
};

// 处理取餐时间变化
const onPickupTimeChange = (timeData) => {
  form.pickupDateTime = timeData;
  // 选择时间后自动收起
  if (timeData.date && timeData.time) {
    showTimeSelector.value = false;
  }
};
</script>

<style scoped>
.checkout-dialog {
  /* 应用Element Plus对话框的CSS变量覆盖 */
  --el-dialog-width: 50%;
  --el-dialog-margin-top: 15vh;
  --el-dialog-bg-color: var(--el-bg-color);
  --el-dialog-box-shadow: var(--el-box-shadow);
  --el-dialog-title-font-size: var(--el-font-size-large);
  --el-dialog-content-font-size: 48px; /* 按要求设置为48px */
  --el-dialog-font-line-height: var(--el-font-line-height-primary);
  --el-dialog-padding-primary: 16px; /* 按要求设置为16px */
  --el-dialog-border-radius: var(--el-border-radius-base);
}

.checkout-dialog :deep(.el-dialog) {
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.12);
  margin-top: 0 !important;
  margin-bottom: 0 !important; /* 保留底部留白修复 */
  padding: 0 !important; /* 保留内边距修复 */
  width: var(--el-dialog-width, 500px); /* 使用CSS变量，默认500px */
  background: var(--el-dialog-bg-color);
}

.checkout-dialog :deep(.el-dialog__header) {
  padding: var(--el-dialog-padding-primary, 16px) var(--el-dialog-padding-primary, 20px);
  margin-right: 0;
  border-bottom: 1px solid #f4f4f4;
  background: #fff;
}

.checkout-dialog :deep(.el-dialog__title) {
  font-size: var(--el-dialog-title-font-size, 18px);
  font-weight: 600;
  color: #333;
}

.checkout-dialog :deep(.el-dialog__headerbtn) {
  top: 16px;
  right: 16px;
}

.checkout-dialog :deep(.el-dialog__body) {
  padding: 0;
  max-height: calc(90vh - 130px);
  overflow-y: auto;
  font-size: var(--el-dialog-content-font-size, 16px); /* 应用内容字体大小 */
}

.checkout-dialog :deep(.el-dialog__footer) {
  padding: 8px 20px 15px;
  border-top: 1px solid #f4f4f4;
  background: #fff;
}

.checkout-content {
  padding: 0 0 0 0;
}

/* 卡片式设计 */
.checkout-card {
  margin: 16px 16px 16px;
  padding: 16px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.checkout-card:last-child {
  margin-bottom: 0;
}

/* 标题样式 */
.checkout-section-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.title-text {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.items-count {
  font-size: 14px;
  color: #909399;
}

/* 商品列表样式 */
.items-list {
  max-height: 300px;
  overflow-y: auto;
  padding: 0;
  border-radius: 8px;
}

.checkout-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f5f5f5;
}

.checkout-item:last-child {
  border-bottom: none;
}

.item-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.item-image {
  width: 50px;
  height: 50px;
  border-radius: 8px;
  overflow: hidden;
  flex-shrink: 0;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.08);
}

.image-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f5f7fa;
  color: #909399;
}

.item-info {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.item-name {
  font-size: 15px;
  color: #333;
  font-weight: 500;
}

.item-spec {
  font-size: 14px;
  color: #909399;
}

.item-window {
  font-size: 14px;
  color: #909399;
}

.item-price {
  font-size: 14px;
  color: #ff4d4f;
}

.item-right {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 5px;
}

.item-quantity {
  font-size: 14px;
  color: #606266;
}

.item-total {
  font-size: 15px;
  color: #ff4d4f;
  font-weight: 600;
}

/* 总计样式 */
.checkout-total {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid #f5f5f5;
  font-weight: 600;
}

.total-left {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 16px;
  color: #333;
}

.items-small-count {
  font-size: 14px;
  color: #909399;
  font-weight: normal;
}

.total-amount {
  font-size: 20px;
  color: #ff4d4f;
}

/* 表单样式 */
.checkout-form {
  padding: 0 0 0 0;
}

.form-item {
  margin-bottom: 20px;
}

.form-item:last-child {
  margin-bottom: 0;
}

/* 时间选择器样式 */
.time-select {
  width: 100%;
}

.time-select :deep(.el-input__wrapper) {
  padding: 8px 12px;
  border-radius: 8px;
  box-shadow: 0 0 0 1px rgba(0, 0, 0, 0.08) inset;
}

.time-select :deep(.el-input__inner) {
  height: 24px;
  font-size: 15px;
}

/* 支付方式样式 */
.payment-methods {
  display: flex;
  gap: 15px;
  width: 100%;
}

.payment-method-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 15px 10px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
  border: 1px solid #e4e7ed;
  background: #f9f9f9;
  position: relative;
}

.payment-method-item.active {
  border-color: #ff4d4f;
  background: rgba(255, 77, 79, 0.05);
  box-shadow: 0 2px 8px rgba(255, 77, 79, 0.1);
}

.payment-method-item.loading {
  opacity: 0.7;
  cursor: not-allowed;
}

.payment-icon {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  font-weight: bold;
  color: #fff;
}

.alipay-icon {
  background: #1677ff;
}

.wechat-icon {
  background: #07c160;
}

.balance-icon {
  background: #ff6b35;
}

.payment-text {
  font-size: 14px;
  color: #606266;
  text-align: center;
}

.payment-method-item.active .payment-text {
  color: #ff4d4f;
  font-weight: 500;
}

.balance-amount {
  font-size: 12px;
  color: #909399;
  margin-top: 2px;
}

.payment-method-item.active .balance-amount {
  color: #ff4d4f;
}

/* 自定义单选按钮组 */
.custom-radio-group {
  display: flex;
  gap: 15px;
  width: 100%;
}

.custom-radio-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 15px 10px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
  border: 1px solid #e4e7ed;
  background: #f9f9f9;
}

.custom-radio-item.active {
  border-color: #ff4d4f;
  background: rgba(255, 77, 79, 0.05);
  box-shadow: 0 2px 8px rgba(255, 77, 79, 0.1);
}

.radio-icon {
  font-size: 24px;
  color: #666;
}

.custom-radio-item.active .radio-icon {
  color: #ff4d4f;
}

.radio-text {
  font-size: 15px;
  color: #606266;
}

.custom-radio-item.active .radio-text {
  color: #ff4d4f;
  font-weight: 500;
}

/* 时间选择器相关样式 */
.time-selector-header {
  margin-bottom: 10px;
}

.time-selector-toggle {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  color: #409eff;
  font-size: 15px;
  font-weight: 500;
  transition: all 0.3s;
}

.time-selector-toggle:hover {
  color: #66b1ff;
  background-color: rgba(64, 158, 255, 0.05);
}

.time-selector-toggle .el-icon {
  font-size: 16px;
  transition: transform 0.3s ease;
}

.time-selector-toggle .el-icon.rotate-180 {
  transform: rotate(180deg);
}

.selected-time-display {
  margin-top: 8px;
  padding: 10px 12px;
  background: #f5f7fa;
  border-radius: 8px;
  border: 1px solid #e4e7ed;
}

.selected-time-text {
  font-size: 14px;
  color: #606266;
  font-weight: 500;
}

.time-selector-container {
  margin-top: 10px;
  padding: 12px;
  background: #f9f9f9;
  border-radius: 8px;
  border: 1px solid #e4e7ed;
}

/* 时间选择器展开/收起动画 */
.slide-fade-enter-active {
  transition: all 0.3s ease;
}

.slide-fade-leave-active {
  transition: all 0.3s ease;
}

.slide-fade-enter-from {
  transform: translateY(-20px);
  opacity: 0;
}

.slide-fade-leave-to {
  transform: translateY(-20px);
  opacity: 0;
}

/* 备注输入框样式 */
.remark-input :deep(.el-textarea__inner) {
  padding: 12px;
  border-radius: 8px;
  resize: none;
  box-shadow: 0 0 0 1px rgba(0, 0, 0, 0.08) inset;
}

/* 底部样式 */
.dialog-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.footer-left {
  display: flex;
  align-items: baseline;
  gap: 5px;
}

.total-label {
  font-size: 14px;
  color: #606266;
}

.total-price {
  font-size: 22px;
  color: #ff4d4f;
  font-weight: 600;
}

.footer-right {
  display: flex;
  gap: 12px;
}

.cancel-btn {
  border-radius: 20px;
  padding: 10px 20px;
  height: auto;
  font-size: 15px;
  border: 1px solid #dcdfe6;
}

.submit-btn {
  border-radius: 20px;
  padding: 10px 20px;
  height: auto;
  font-size: 15px;
  background: #ff4d4f;
  border-color: #ff4d4f;
  font-weight: 500;
  min-width: 100px;
  transition: all 0.3s;
}

.submit-btn:hover {
  background: #ff6b6b;
  border-color: #ff6b6b;
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(255, 77, 79, 0.2);
}

.submit-btn:active {
  transform: translateY(0);
}

/* 移动端对话框特殊样式 */
.mobile-dialog :deep(.el-dialog) {
  width: 100% !important;
  margin: 0 !important;
  border-radius: 12px 12px 0 0 !important;
  position: fixed !important;
  bottom: 0 !important;
  top: auto !important;
  max-height: 90vh !important;
  transform: translateX(0) translateY(0) !important;
  padding: 0 !important;
}

/* 移动端适配 */
@media (max-width: 768px) {
  .checkout-dialog {
    --el-dialog-width: 95%; /* 移动端宽度覆盖 */
    --el-dialog-content-font-size: 43px; /* 移动端稍微缩小字体 */
  }
  
  .checkout-dialog :deep(.el-dialog) {
    width: 95% !important;
    margin: 0 auto !important;
    border-radius: 12px;
    max-width: none !important;
  }
  
  .payment-methods {
    flex-direction: column;
    gap: 10px;
  }
  
  .payment-method-item {
    flex-direction: row;
    justify-content: flex-start;
    padding: 12px 15px;
    gap: 15px;
  }
  
  .payment-text {
    text-align: left;
  }
  
  .balance-amount {
    margin-top: 0;
    margin-left: 5px;
  }
  
  .time-selector-toggle {
    font-size: 14px;
  }
  
  .checkout-dialog :deep(.el-dialog__header) {
    padding: 14px 16px;
  }
  
  .checkout-dialog :deep(.el-dialog__body) {
    max-height: calc(95vh - 120px);
  }
  
  .checkout-dialog :deep(.el-dialog__footer) {
    padding: 6px 15px 12px;
  }
  
  .checkout-card {
    margin: 12px 12px 12px;
    padding: 14px;
    box-shadow: 0 1px 8px rgba(0, 0, 0, 0.04);
  }
  
  .checkout-card:last-child {
    margin-bottom: 0;
  }
  
  .item-image {
    width: 45px;
    height: 45px;
  }
  
  .item-name {
    font-size: 14px;
  }
  
  .custom-radio-item {
    padding: 12px 8px;
  }
  
  .total-price {
    font-size: 20px;
  }
  
  .cancel-btn,
  .submit-btn {
    padding: 8px 15px;
    font-size: 14px;
  }
}

/* 中等手机屏幕适配 */
@media (max-width: 480px) {
  .checkout-dialog {
    --el-dialog-width: 100%; /* 小屏幕宽度覆盖 */
    --el-dialog-padding-primary: 12px; /* 小屏幕内边距覆盖 */
    --el-dialog-content-font-size: 40px; /* 进一步减小字体大小 */
  }
  
  .checkout-dialog :deep(.el-dialog) {
    width: 100% !important;
    margin: 0 !important;
    border-radius: 12px 12px 0 0 !important;
    position: fixed !important;
    bottom: 0 !important;
    top: auto !important;
    max-height: 90vh !important;
    transform: translateX(0) translateY(0) !important;
    padding: 0 !important;
  }
  
  .checkout-dialog :deep(.el-dialog__header) {
    padding: 12px;
  }
  
  .checkout-dialog :deep(.el-dialog__body) {
    max-height: calc(90vh - 110px);
  }
  
  .checkout-dialog :deep(.el-dialog__headerbtn) {
    top: 12px;
    right: 12px;
  }
  
  .checkout-dialog :deep(.el-dialog__footer) {
    padding: 5px 15px 12px;
  }
  
  .checkout-card {
    margin: 10px 10px 10px;
    padding: 12px;
    border-radius: 10px;
  }
  
  .checkout-card:last-child {
    margin-bottom: 0;
  }
  
  .items-list {
    max-height: 40vh;
  }
  
  .item-image {
    width: 42px;
    height: 42px;
    border-radius: 6px;
  }
  
  .item-left {
    gap: 8px;
  }
  
  .custom-radio-group {
    gap: 10px;
  }
  
  .custom-radio-item {
    padding: 10px 6px;
  }
  
  .radio-icon {
    font-size: 22px;
  }
  
  .radio-text {
    font-size: 14px;
  }
  
  .cancel-btn,
  .submit-btn {
    padding: 8px 12px;
  }
}

/* 小屏幕手机适配 */
@media (max-width: 359px) {
  .checkout-dialog {
    --el-dialog-content-font-size: 36px; /* 小屏幕上更小的字体 */
  }
  
  .checkout-card {
    margin: 8px 8px 8px;
    padding: 10px;
  }
  
  .checkout-card:last-child {
    margin-bottom: 0;
  }
  
  .item-image {
    width: 40px;
    height: 40px;
  }
  
  .custom-radio-group {
    flex-direction: column;
    gap: 8px;
  }
  
  .custom-radio-item {
    flex-direction: row;
    justify-content: flex-start;
    padding: 10px;
    gap: 15px;
  }
  
  .footer-right {
    gap: 8px;
  }
  
  .cancel-btn,
  .submit-btn {
    padding: 6px 10px;
    min-width: auto;
    font-size: 13px;
  }
  
  .total-price {
    font-size: 18px;
  }
}

/* 深色模式样式 */
@media (prefers-color-scheme: dark) {
  .checkout-dialog {
    --el-dialog-bg-color: #1a1a1a; /* 深色模式背景颜色 */
  }
  
  .checkout-dialog :deep(.el-dialog) {
    margin-bottom: 0 !important;
    padding: 0 !important;
  }
  
  .checkout-dialog :deep(.el-dialog__header),
  .checkout-dialog :deep(.el-dialog__footer) {
    background: #1a1a1a;
    border-color: #333;
  }
  
  .checkout-dialog :deep(.el-dialog__title) {
    color: #e0e0e0;
  }
  
  .checkout-card {
    background: #242424;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.15);
  }
  
  .checkout-item {
    border-bottom-color: #333;
  }
  
  .checkout-total {
    border-top-color: #333;
  }
  
  .title-text,
  .item-name,
  .total-left {
    color: #e0e0e0;
  }
  
  .custom-radio-item {
    background: #333;
    border-color: #444;
  }
  
  .custom-radio-item.active {
    background: rgba(255, 77, 79, 0.15);
  }
  
  .image-placeholder {
    background-color: #333;
    color: #aaa;
  }
}
</style> 