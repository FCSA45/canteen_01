<template>
  <div class="forgot-payment-password-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <button class="back-button" @click="goBack">
        <i class="icon-arrow-left"></i>
      </button>
      <h1 class="page-title">忘记支付密码</h1>
    </div>

    <!-- 进度指示器 -->
    <div class="progress-indicator">
      <div class="step" :class="{ active: currentStep >= 1, completed: currentStep > 1 }">
        <div class="step-number">1</div>
        <div class="step-text">验证身份</div>
      </div>
      <div class="progress-line" :class="{ active: currentStep > 1 }"></div>
      <div class="step" :class="{ active: currentStep >= 2, completed: currentStep > 2 }">
        <div class="step-number">2</div>
        <div class="step-text">重置密码</div>
      </div>
      <div class="progress-line" :class="{ active: currentStep > 2 }"></div>
      <div class="step" :class="{ active: currentStep >= 3 }">
        <div class="step-number">3</div>
        <div class="step-text">完成</div>
      </div>
    </div>

    <!-- 步骤1：验证身份 -->
    <div v-if="currentStep === 1" class="step-content">
      <div class="step-header">
        <h2>验证身份</h2>
        <p>请选择验证方式来确认您的身份</p>
      </div>

      <!-- 验证方式选择 -->
      <div class="verification-methods">
        <div class="method-card" 
             :class="{ active: selectedMethod === 'email' }"
             @click="selectMethod('email')"
             v-if="userInfo.email">
          <div class="method-icon">
            <i class="icon-email"></i>
          </div>
          <div class="method-info">
            <div class="method-title">邮箱验证</div>
            <div class="method-desc">发送验证码到 {{ maskEmail(userInfo.email) }}</div>
          </div>
          <div class="method-radio">
            <div class="radio-dot" :class="{ active: selectedMethod === 'email' }"></div>
          </div>
        </div>

        <div class="method-card" 
             :class="{ active: selectedMethod === 'sms' }"
             @click="selectMethod('sms')"
             v-if="userInfo.phone">
          <div class="method-icon">
            <i class="icon-phone"></i>
          </div>
          <div class="method-info">
            <div class="method-title">短信验证</div>
            <div class="method-desc">发送验证码到 {{ maskPhone(userInfo.phone) }}</div>
          </div>
          <div class="method-radio">
            <div class="radio-dot" :class="{ active: selectedMethod === 'sms' }"></div>
          </div>
        </div>
      </div>

      <!-- 验证码输入 -->
      <div class="verification-code-section" v-if="selectedMethod">
        <div class="input-group">
          <label class="input-label">验证码</label>
          <div class="code-input-container">
            <input 
              type="text" 
              class="code-input"
              v-model="verificationCode"
              placeholder="请输入6位验证码"
              maxlength="6"
              @input="onCodeInput"
            >
            <button 
              class="send-code-btn"
              :class="{ disabled: isSendingCode || countdown > 0 }"
              :disabled="isSendingCode || countdown > 0"
              @click="sendVerificationCode"
            >
              {{ countdown > 0 ? `${countdown}s` : '发送验证码' }}
            </button>
          </div>
        </div>

        <div class="verification-tip">
          <i class="icon-info"></i>
          <span>验证码有效期为5分钟，请及时输入</span>
        </div>
      </div>

      <!-- 下一步按钮 -->
      <div class="step-actions">
        <button 
          class="next-btn"
          :class="{ disabled: !canProceedStep1 }"
          :disabled="!canProceedStep1"
          @click="verifyIdentity"
        >
          验证身份
        </button>
      </div>
    </div>

    <!-- 步骤2：重置密码 -->
    <div v-if="currentStep === 2" class="step-content">
      <div class="step-header">
        <h2>重置支付密码</h2>
        <p>请设置新的6位数字支付密码</p>
      </div>

      <div class="password-form">
        <div class="input-group">
          <label class="input-label">新支付密码</label>
          <div class="password-input-container">
            <input 
              :type="showPassword ? 'text' : 'password'"
              class="password-input"
              v-model="newPassword"
              placeholder="请输入6位数字密码"
              maxlength="6"
              @input="onPasswordInput"
            >
            <button 
              class="toggle-password-btn"
              @click="togglePasswordVisibility"
            >
              <i :class="showPassword ? 'icon-eye-off' : 'icon-eye'"></i>
            </button>
          </div>
        </div>

        <div class="input-group">
          <label class="input-label">确认支付密码</label>
          <div class="password-input-container">
            <input 
              :type="showConfirmPassword ? 'text' : 'password'"
              class="password-input"
              v-model="confirmPassword"
              placeholder="请再次输入6位数字密码"
              maxlength="6"
              @input="onConfirmPasswordInput"
            >
            <button 
              class="toggle-password-btn"
              @click="toggleConfirmPasswordVisibility"
            >
              <i :class="showConfirmPassword ? 'icon-eye-off' : 'icon-eye'"></i>
            </button>
          </div>
        </div>

        <!-- 密码强度提示 -->
        <div class="password-rules">
          <div class="rule-item" :class="{ valid: passwordRules.length }">
            <i class="rule-icon"></i>
            <span>密码长度为6位数字</span>
          </div>
          <div class="rule-item" :class="{ valid: passwordRules.numbers }">
            <i class="rule-icon"></i>
            <span>仅包含数字0-9</span>
          </div>
          <div class="rule-item" :class="{ valid: passwordRules.match }">
            <i class="rule-icon"></i>
            <span>两次输入的密码一致</span>
          </div>
        </div>
      </div>

      <!-- 重置按钮 -->
      <div class="step-actions">
        <button 
          class="back-step-btn"
          @click="goBackStep"
        >
          上一步
        </button>
        <button 
          class="reset-btn"
          :class="{ disabled: !canProceedStep2 }"
          :disabled="!canProceedStep2"
          @click="resetPassword"
        >
          重置密码
        </button>
      </div>
    </div>

    <!-- 步骤3：完成 -->
    <div v-if="currentStep === 3" class="step-content">
      <div class="success-content">
        <div class="success-icon">
          <i class="icon-check-circle"></i>
        </div>
        <h2>重置成功</h2>
        <p>您的支付密码已成功重置，请妥善保管</p>
        
        <div class="success-actions">
          <button class="done-btn" @click="goToPaymentSettings">
            返回支付设置
          </button>
          <button class="test-btn" @click="testPassword">
            测试新密码
          </button>
        </div>
      </div>
    </div>

    <!-- 加载遮罩 -->
    <div v-if="isLoading" class="loading-overlay">
      <div class="loading-spinner"></div>
      <div class="loading-text">{{ loadingText }}</div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { checkPaymentPassword, sendForgotPaymentCode, forgotPaymentPassword } from '@/api/user'

const router = useRouter()

// 响应式数据
const currentStep = ref(1)
const selectedMethod = ref('')
const verificationCode = ref('')
const newPassword = ref('')
const confirmPassword = ref('')
const showPassword = ref(false)
const showConfirmPassword = ref(false)
const isLoading = ref(false)
const loadingText = ref('处理中...')
const isSendingCode = ref(false)
const countdown = ref(0)
const countdownTimer = ref(null)

// 用户信息
const userInfo = reactive({
  email: '',
  phone: '',
  hasPaymentPassword: false
})

// 计算属性
const canProceedStep1 = computed(() => {
  return selectedMethod.value && verificationCode.value.length === 6
})

const canProceedStep2 = computed(() => {
  return passwordRules.length && passwordRules.numbers && passwordRules.match
})

const passwordRules = computed(() => {
  return {
    length: newPassword.value.length === 6,
    numbers: /^\d{6}$/.test(newPassword.value),
    match: newPassword.value === confirmPassword.value && newPassword.value.length > 0
  }
})

// 页面初始化
onMounted(async () => {
  await loadUserInfo()
})

// 加载用户信息
const loadUserInfo = async () => {
  try {
    isLoading.value = true
    loadingText.value = '加载用户信息...'
    
    const response = await checkPaymentPassword()
    if (response.code === 200) {
      userInfo.email = response.data.email
      userInfo.phone = response.data.phone
      userInfo.hasPaymentPassword = response.data.hasPaymentPassword
    }
  } catch (error) {
    console.error('加载用户信息失败:', error)
    ElMessage.error('加载用户信息失败')
  } finally {
    isLoading.value = false
  }
}

// 选择验证方式
const selectMethod = (method) => {
  selectedMethod.value = method
  verificationCode.value = ''
  // 重置倒计时
  if (countdownTimer.value) {
    clearInterval(countdownTimer.value)
    countdown.value = 0
  }
}

// 发送验证码
const sendVerificationCode = async () => {
  if (isSendingCode.value || countdown.value > 0) return
  
  try {
    isSendingCode.value = true
    loadingText.value = '发送验证码中...'
    
    const contact = selectedMethod.value === 'email' ? userInfo.email : userInfo.phone
    
    const response = await sendForgotPaymentCode({
      type: selectedMethod.value,
      contact: contact
    })
    
    if (response.code === 200) {
      ElMessage.success('验证码发送成功')
      startCountdown()
    } else {
      ElMessage.error(response.message || '发送验证码失败')
    }
  } catch (error) {
    console.error('发送验证码失败:', error)
    ElMessage.error('发送验证码失败，请稍后重试')
  } finally {
    isSendingCode.value = false
  }
}

// 开始倒计时
const startCountdown = () => {
  countdown.value = 60
  countdownTimer.value = setInterval(() => {
    countdown.value--
    if (countdown.value <= 0) {
      clearInterval(countdownTimer.value)
      countdownTimer.value = null
    }
  }, 1000)
}

// 验证身份
const verifyIdentity = async () => {
  try {
    isLoading.value = true
    loadingText.value = '验证身份中...'
    
    // 这里可以添加验证码验证逻辑
    // 由于实际验证会在重置密码时进行，这里只是UI流程
    
    await new Promise(resolve => setTimeout(resolve, 1000)) // 模拟验证过程
    
    currentStep.value = 2
    ElMessage.success('身份验证成功')
  } catch (error) {
    console.error('身份验证失败:', error)
    ElMessage.error('身份验证失败，请重试')
  } finally {
    isLoading.value = false
  }
}

// 重置密码
const resetPassword = async () => {
  if (!canProceedStep2.value) return
  
  try {
    isLoading.value = true
    loadingText.value = '重置密码中...'
    
    const contact = selectedMethod.value === 'email' ? userInfo.email : userInfo.phone
    
    const response = await forgotPaymentPassword({
      type: selectedMethod.value,
      contact: contact,
      code: verificationCode.value,
      newPassword: newPassword.value
    })
    
    if (response.code === 200) {
      currentStep.value = 3
      ElMessage.success('支付密码重置成功')
    } else {
      ElMessage.error(response.message || '重置密码失败')
    }
  } catch (error) {
    console.error('重置密码失败:', error)
    ElMessage.error('重置密码失败，请稍后重试')
  } finally {
    isLoading.value = false
  }
}

// 输入处理
const onCodeInput = () => {
  verificationCode.value = verificationCode.value.replace(/\D/g, '')
}

const onPasswordInput = () => {
  newPassword.value = newPassword.value.replace(/\D/g, '')
}

const onConfirmPasswordInput = () => {
  confirmPassword.value = confirmPassword.value.replace(/\D/g, '')
}

// 切换密码可见性
const togglePasswordVisibility = () => {
  showPassword.value = !showPassword.value
}

const toggleConfirmPasswordVisibility = () => {
  showConfirmPassword.value = !showConfirmPassword.value
}

// 返回上一步
const goBackStep = () => {
  if (currentStep.value > 1) {
    currentStep.value--
  }
}

// 返回按钮
const goBack = () => {
  router.go(-1)
}

// 完成后的操作
const goToPaymentSettings = () => {
  router.push('/profile/payment-password')
}

const testPassword = () => {
  // 可以跳转到支付测试页面
  ElMessage.info('请在实际支付时测试新密码')
  goToPaymentSettings()
}

// 工具函数
const maskEmail = (email) => {
  if (!email) return ''
  const [username, domain] = email.split('@')
  const maskedUsername = username.substring(0, 2) + '*'.repeat(username.length - 2)
  return `${maskedUsername}@${domain}`
}

const maskPhone = (phone) => {
  if (!phone) return ''
  return phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
}

// 组件销毁时清理定时器
import { onUnmounted } from 'vue'
onUnmounted(() => {
  if (countdownTimer.value) {
    clearInterval(countdownTimer.value)
  }
})
</script>

<style scoped>
.forgot-payment-password-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.page-header {
  display: flex;
  align-items: center;
  margin-bottom: 30px;
  color: white;
}

.back-button {
  background: none;
  border: none;
  color: white;
  font-size: 24px;
  cursor: pointer;
  padding: 8px;
  margin-right: 15px;
  border-radius: 50%;
  transition: background-color 0.3s;
}

.back-button:hover {
  background-color: rgba(255, 255, 255, 0.1);
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  margin: 0;
}

.progress-indicator {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 40px;
  padding: 0 20px;
}

.step {
  display: flex;
  flex-direction: column;
  align-items: center;
  color: rgba(255, 255, 255, 0.6);
  transition: all 0.3s;
}

.step.active {
  color: white;
}

.step.completed {
  color: #4CAF50;
}

.step-number {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  margin-bottom: 8px;
  transition: all 0.3s;
}

.step.active .step-number {
  background: white;
  color: #667eea;
}

.step.completed .step-number {
  background: #4CAF50;
  color: white;
}

.step-text {
  font-size: 14px;
  text-align: center;
}

.progress-line {
  width: 60px;
  height: 2px;
  background: rgba(255, 255, 255, 0.3);
  margin: 0 20px;
  transition: all 0.3s;
}

.progress-line.active {
  background: #4CAF50;
}

.step-content {
  background: white;
  border-radius: 16px;
  padding: 30px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
  max-width: 500px;
  margin: 0 auto;
}

.step-header {
  text-align: center;
  margin-bottom: 30px;
}

.step-header h2 {
  font-size: 24px;
  color: #333;
  margin: 0 0 10px 0;
}

.step-header p {
  color: #666;
  margin: 0;
}

.verification-methods {
  margin-bottom: 30px;
}

.method-card {
  display: flex;
  align-items: center;
  padding: 20px;
  border: 2px solid #f0f0f0;
  border-radius: 12px;
  margin-bottom: 15px;
  cursor: pointer;
  transition: all 0.3s;
}

.method-card:hover {
  border-color: #667eea;
}

.method-card.active {
  border-color: #667eea;
  background: #f8f9ff;
}

.method-icon {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  background: #f0f0f0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: #666;
  margin-right: 15px;
}

.method-card.active .method-icon {
  background: #667eea;
  color: white;
}

.method-info {
  flex: 1;
}

.method-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 5px;
}

.method-desc {
  font-size: 14px;
  color: #666;
}

.method-radio {
  width: 20px;
  height: 20px;
}

.radio-dot {
  width: 20px;
  height: 20px;
  border-radius: 50%;
  border: 2px solid #ddd;
  position: relative;
  transition: all 0.3s;
}

.radio-dot.active {
  border-color: #667eea;
}

.radio-dot.active::after {
  content: '';
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: #667eea;
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
}

.verification-code-section {
  margin-bottom: 30px;
}

.input-group {
  margin-bottom: 20px;
}

.input-label {
  display: block;
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin-bottom: 8px;
}

.code-input-container {
  display: flex;
  gap: 10px;
}

.code-input {
  flex: 1;
  padding: 15px;
  border: 2px solid #f0f0f0;
  border-radius: 8px;
  font-size: 16px;
  transition: border-color 0.3s;
}

.code-input:focus {
  outline: none;
  border-color: #667eea;
}

.send-code-btn {
  padding: 15px 20px;
  background: #667eea;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s;
  white-space: nowrap;
}

.send-code-btn:hover:not(.disabled) {
  background: #5a67d8;
}

.send-code-btn.disabled {
  background: #ccc;
  cursor: not-allowed;
}

.verification-tip {
  display: flex;
  align-items: center;
  color: #666;
  font-size: 14px;
  margin-top: 10px;
}

.verification-tip i {
  margin-right: 8px;
  color: #667eea;
}

.password-form {
  margin-bottom: 30px;
}

.password-input-container {
  display: flex;
  align-items: center;
  position: relative;
}

.password-input {
  flex: 1;
  padding: 15px;
  border: 2px solid #f0f0f0;
  border-radius: 8px;
  font-size: 16px;
  transition: border-color 0.3s;
}

.password-input:focus {
  outline: none;
  border-color: #667eea;
}

.toggle-password-btn {
  position: absolute;
  right: 15px;
  background: none;
  border: none;
  color: #666;
  cursor: pointer;
  font-size: 18px;
  padding: 5px;
}

.password-rules {
  margin-top: 15px;
}

.rule-item {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
  font-size: 14px;
  color: #666;
}

.rule-item.valid {
  color: #4CAF50;
}

.rule-icon {
  width: 16px;
  height: 16px;
  border-radius: 50%;
  border: 2px solid #ddd;
  margin-right: 10px;
  position: relative;
}

.rule-item.valid .rule-icon {
  border-color: #4CAF50;
  background: #4CAF50;
}

.rule-item.valid .rule-icon::after {
  content: '✓';
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  color: white;
  font-size: 10px;
  font-weight: bold;
}

.step-actions {
  display: flex;
  gap: 15px;
  justify-content: center;
}

.next-btn, .reset-btn, .done-btn {
  flex: 1;
  padding: 15px;
  background: #667eea;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
}

.next-btn:hover:not(.disabled), .reset-btn:hover:not(.disabled), .done-btn:hover {
  background: #5a67d8;
}

.next-btn.disabled, .reset-btn.disabled {
  background: #ccc;
  cursor: not-allowed;
}

.back-step-btn {
  padding: 15px 30px;
  background: #f0f0f0;
  color: #666;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  cursor: pointer;
  transition: all 0.3s;
}

.back-step-btn:hover {
  background: #e0e0e0;
}

.success-content {
  text-align: center;
}

.success-icon {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background: #4CAF50;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
  font-size: 40px;
  color: white;
}

.success-content h2 {
  font-size: 24px;
  color: #333;
  margin: 0 0 10px 0;
}

.success-content p {
  color: #666;
  margin-bottom: 30px;
}

.success-actions {
  display: flex;
  gap: 15px;
}

.test-btn {
  padding: 15px 30px;
  background: #f0f0f0;
  color: #666;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  cursor: pointer;
  transition: all 0.3s;
}

.test-btn:hover {
  background: #e0e0e0;
}

.loading-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  z-index: 9999;
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 4px solid rgba(255, 255, 255, 0.3);
  border-top: 4px solid white;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 20px;
}

.loading-text {
  color: white;
  font-size: 16px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .forgot-payment-password-container {
    padding: 15px;
  }
  
  .step-content {
    padding: 20px;
  }
  
  .progress-indicator {
    padding: 0 10px;
  }
  
  .progress-line {
    width: 40px;
    margin: 0 10px;
  }
  
  .step-actions {
    flex-direction: column;
  }
  
  .success-actions {
    flex-direction: column;
  }
}
</style> 