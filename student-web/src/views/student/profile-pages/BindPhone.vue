<template>
  <div class="bind-phone-container">
    <back-header title="绑定手机号" />
    
    <!-- 当前绑定状态显示 -->
    <div class="current-status-card">
      <div class="status-header">
        <el-icon class="status-icon" :class="hasPhone ? 'bound' : 'unbound'">
          <Phone />
        </el-icon>
        <div class="status-info">
          <h3>{{ hasPhone ? '已绑定手机号' : '未绑定手机号' }}</h3>
          <p v-if="hasPhone" class="current-phone">{{ maskPhoneNumber(currentPhone) }}</p>
          <p v-else class="no-phone">暂未绑定手机号，建议绑定以保障账户安全</p>
        </div>
      </div>
      
      <el-button 
        v-if="hasPhone" 
        type="warning" 
        plain 
        class="change-button"
        @click="startRebind"
      >
        更换手机号
      </el-button>
      <el-button 
        v-else 
        type="primary" 
        class="bind-button"
        @click="startBind"
      >
        立即绑定
      </el-button>
    </div>

    <!-- 绑定流程 -->
    <div v-if="showBindProcess" class="bind-process">
      <!-- 简化的步骤指示器 -->
      <div class="simple-steps">
        <div class="step-item" :class="{ active: currentStep >= 0, completed: currentStep > 0 }">
          <div class="step-number">1</div>
          <span>验证手机号</span>
        </div>
        <div class="step-line" :class="{ completed: currentStep > 0 }"></div>
        <div class="step-item" :class="{ active: currentStep >= 1, completed: currentStep > 1 }">
          <div class="step-number">2</div>
          <span>确认绑定</span>
        </div>
        <div class="step-line" :class="{ completed: currentStep > 1 }"></div>
        <div class="step-item" :class="{ active: currentStep >= 2, completed: currentStep > 2 }">
          <div class="step-number">3</div>
          <span>绑定完成</span>
        </div>
      </div>

      <!-- 步骤内容 -->
      <div class="step-content-wrapper">
        <!-- 步骤1：验证手机号 -->
        <transition name="slide-fade" mode="out-in">
          <div v-if="currentStep === 0" key="step1" class="step-content">
            <div class="content-header">
              <h3>{{ hasPhone ? '验证新手机号' : '验证手机号' }}</h3>
              <p>请输入{{ hasPhone ? '新的' : '' }}手机号码并获取验证码</p>
            </div>
            
            <el-form :model="form" ref="verifyFormRef" :rules="verifyRules" class="form-container">
              <el-form-item prop="phoneNumber">
                <div class="input-group">
                  <el-icon class="input-icon"><Phone /></el-icon>
                  <el-input 
                    v-model="form.phoneNumber" 
                    placeholder="请输入手机号"
                    maxlength="11"
                    :disabled="isGettingCode"
                    class="phone-input"
                  />
                </div>
              </el-form-item>
              
              <el-form-item prop="verificationCode">
                <div class="code-input-group">
                  <div class="input-group flex-1">
                    <el-icon class="input-icon"><Key /></el-icon>
                    <el-input 
                      v-model="form.verificationCode" 
                      placeholder="请输入验证码"
                      maxlength="6"
                      class="code-input"
                    />
                  </div>
                  <el-button 
                    type="primary" 
                    class="get-code-btn"
                    :disabled="isGettingCode || countdown > 0 || !isValidPhone"
                    @click="getVerificationCode"
                  >
                    <span v-if="countdown > 0">{{ countdown }}秒</span>
                    <span v-else>获取验证码</span>
                  </el-button>
                </div>
              </el-form-item>
              
              <div class="button-group">
                <el-button 
                  type="primary" 
                  @click="verifyPhone" 
                  class="primary-btn"
                  :loading="isVerifying"
                  block
                >
                  下一步
                </el-button>
                <el-button 
                  @click="cancelBind" 
                  class="cancel-btn"
                  plain
                  block
                >
                  取消
                </el-button>
              </div>
            </el-form>
          </div>
        </transition>

        <!-- 步骤2：确认绑定 -->
        <transition name="slide-fade" mode="out-in">
          <div v-if="currentStep === 1" key="step2" class="step-content">
            <div class="content-header">
              <h3>确认绑定信息</h3>
              <p>请确认要绑定的手机号码</p>
            </div>
            
            <div class="confirm-info">
              <div class="phone-preview">
                <el-icon class="phone-icon"><Phone /></el-icon>
                <span class="phone-number">{{ form.phoneNumber }}</span>
              </div>
              
              <div class="feature-list">
                <div class="feature-item">
                  <el-icon><Check /></el-icon>
                  <span>可用于登录验证</span>
                </div>
                <div class="feature-item">
                  <el-icon><Check /></el-icon>
                  <span>接收安全通知</span>
                </div>
                <div class="feature-item">
                  <el-icon><Check /></el-icon>
                  <span>找回账户密码</span>
                </div>
              </div>
            </div>
            
            <div class="button-group">
              <el-button 
                type="primary" 
                @click="confirmBind" 
                class="primary-btn"
                :loading="isBinding"
                block
              >
                确认绑定
              </el-button>
              <el-button 
                @click="currentStep = 0" 
                class="back-btn"
                plain
                block
              >
                返回修改
              </el-button>
            </div>
          </div>
        </transition>

        <!-- 步骤3：绑定成功 -->
        <transition name="slide-fade" mode="out-in">
          <div v-if="currentStep === 2" key="step3" class="step-content success-step">
            <div class="success-animation">
              <el-icon class="success-icon"><CircleCheck /></el-icon>
            </div>
            <h2>绑定成功</h2>
            <p class="success-desc">手机号 {{ maskPhoneNumber(form.phoneNumber) }} 已成功绑定到您的账户</p>
            
            <el-button 
              type="primary" 
              @click="goToProfile" 
              class="primary-btn"
              block
            >
              完成
            </el-button>
          </div>
        </transition>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { useStore } from 'vuex'
import { Phone, Key, CircleCheck, Check } from '@element-plus/icons-vue'
import BackHeader from '@/views/student/components/BackHeader.vue'
import { bindPhone, sendSmsCode } from '@/api/auth'

export default {
  name: 'BindPhone',
  components: {
    BackHeader,
    Phone,
    Key,
    CircleCheck,
    Check
  },
  setup() {
    const router = useRouter()
    const store = useStore()
    const verifyFormRef = ref(null)
    const currentStep = ref(0)
    const showBindProcess = ref(false)
    const isVerifying = ref(false)
    const isBinding = ref(false)
    const isGettingCode = ref(false)
    const countdown = ref(0)
    let countdownTimer = null

    const form = ref({
      phoneNumber: '',
      verificationCode: ''
    })

    // 获取当前用户信息
    const userInfo = computed(() => store.getters['user/userInfo'] || {})
    const currentPhone = computed(() => userInfo.value.phone || '')
    const hasPhone = computed(() => !!currentPhone.value)

    // 验证手机号格式
    const isValidPhone = computed(() => {
      return /^1[3-9]\d{9}$/.test(form.value.phoneNumber)
    })

    const verifyRules = {
      phoneNumber: [
        { required: true, message: '请输入手机号', trigger: 'blur' },
        { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
      ],
      verificationCode: [
        { required: true, message: '请输入验证码', trigger: 'blur' },
        { len: 6, message: '验证码长度应为6位', trigger: 'blur' },
        { pattern: /^\d{6}$/, message: '验证码应为6位数字', trigger: 'blur' }
      ]
    }

    // 手机号加密显示
    const maskPhoneNumber = (phone) => {
      if (!phone) return ''
      return phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
    }

    const startCountdown = () => {
      countdown.value = 60
      countdownTimer = setInterval(() => {
        if (countdown.value > 0) {
          countdown.value--
        } else {
          clearInterval(countdownTimer)
        }
      }, 1000)
    }

    const startBind = () => {
      showBindProcess.value = true
      currentStep.value = 0
    }

    const startRebind = () => {
      ElMessage.info('开始更换手机号流程')
      showBindProcess.value = true
      currentStep.value = 0
    }

    const cancelBind = () => {
      showBindProcess.value = false
      currentStep.value = 0
      form.value = {
        phoneNumber: '',
        verificationCode: ''
      }
      if (countdownTimer) {
        clearInterval(countdownTimer)
        countdown.value = 0
      }
    }

    const getVerificationCode = async () => {
      if (!isValidPhone.value) {
        ElMessage.warning('请输入正确的手机号')
        return
      }

      try {
        isGettingCode.value = true
        
        await sendSmsCode({
          phone: form.value.phoneNumber,
          type: 'bind'
        })
        
        ElMessage.success('验证码已发送，有效期1分钟')
        startCountdown()
      } catch (error) {
        console.error('获取验证码失败:', error)
        ElMessage.error(error.message || '获取验证码失败，请重试')
      } finally {
        isGettingCode.value = false
      }
    }

    const verifyPhone = async () => {
      if (!verifyFormRef.value) return
      
      try {
        await verifyFormRef.value.validate()
        isVerifying.value = true
        
        currentStep.value = 1
      } catch (error) {
        if (error.errorFields) {
          ElMessage.error('请检查输入是否正确')
        }
      } finally {
        isVerifying.value = false
      }
    }

    const confirmBind = async () => {
      try {
        isBinding.value = true
        
        const response = await bindPhone({
          phone: form.value.phoneNumber,
          code: form.value.verificationCode
        })
        
        if (response.code === 200) {
          // 更新store中的用户信息
          await store.dispatch('user/updateUserInfo', {
            phone: form.value.phoneNumber
          })
          
          ElMessage.success('手机号绑定成功')
          currentStep.value = 2
        } else {
          ElMessage.error(response.message || '绑定失败，请重试')
        }
      } catch (error) {
        console.error('绑定手机号失败:', error)
        ElMessage.error(error.message || '绑定失败，请重试')
      } finally {
        isBinding.value = false
      }
    }

    const goToProfile = () => {
      router.push('/student/profile')
    }

    return {
      currentStep,
      showBindProcess,
      form,
      verifyFormRef,
      verifyRules,
      isVerifying,
      isBinding,
      isGettingCode,
      countdown,
      isValidPhone,
      currentPhone,
      hasPhone,
      maskPhoneNumber,
      startBind,
      startRebind,
      cancelBind,
      getVerificationCode,
      verifyPhone,
      confirmBind,
      goToProfile
    }
  }
}
</script>

<style scoped>
.bind-phone-container {
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  min-height: 100vh;
  padding-bottom: 32px;
}

/* 当前状态卡片 */
.current-status-card {
  margin: 20px;
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.status-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 20px;
}

.status-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  flex-shrink: 0;
}

.status-icon.bound {
  background: linear-gradient(135deg, #67c23a, #85ce61);
  color: white;
}

.status-icon.unbound {
  background: linear-gradient(135deg, #e6a23c, #f0a020);
  color: white;
}

.status-info h3 {
  margin: 0 0 8px 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.current-phone {
  font-size: 16px;
  color: #67c23a;
  font-weight: 500;
  margin: 0;
}

.no-phone {
  font-size: 14px;
  color: #909399;
  margin: 0;
}

.change-button, .bind-button {
  height: 40px;
  border-radius: 20px;
  font-weight: 500;
  padding: 0 20px;
  font-size: 14px;
}

.bind-button {
  background: linear-gradient(135deg, #409eff, #007aff);
  border: none;
  color: white;
}

/* 绑定流程 */
.bind-process {
  margin: 20px;
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
}

/* 简化步骤指示器 */
.simple-steps {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
  background: linear-gradient(135deg, #f8f9fa, #e9ecef);
}

.step-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  transition: all 0.3s ease;
}

.step-number {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  font-size: 14px;
  background: #f0f0f0;
  color: #909399;
  transition: all 0.3s ease;
}

.step-item.active .step-number {
  background: linear-gradient(135deg, #409eff, #007aff);
  color: white;
}

.step-item.completed .step-number {
  background: linear-gradient(135deg, #67c23a, #85ce61);
  color: white;
}

.step-item span {
  font-size: 12px;
  color: #909399;
  font-weight: 500;
}

.step-item.active span {
  color: #409eff;
}

.step-item.completed span {
  color: #67c23a;
}

.step-line {
  width: 60px;
  height: 2px;
  background: #f0f0f0;
  transition: all 0.3s ease;
}

.step-line.completed {
  background: linear-gradient(135deg, #67c23a, #85ce61);
}

/* 步骤内容 */
.step-content-wrapper {
  position: relative;
  overflow: hidden;
}

.step-content {
  padding: 32px 24px;
}

.content-header {
  text-align: center;
  margin-bottom: 32px;
}

.content-header h3 {
  margin: 0 0 8px 0;
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

.content-header p {
  margin: 0;
  font-size: 14px;
  color: #909399;
}

/* 表单样式 */
.form-container {
  max-width: 360px;
  margin: 0 auto;
}

.input-group {
  display: flex;
  align-items: center;
  background: #f8f9fa;
  border-radius: 12px;
  padding: 12px 16px;
  gap: 12px;
  transition: all 0.3s ease;
  border: 2px solid transparent;
  height: 48px;
  box-sizing: border-box;
}

.input-group:focus-within {
  background: #fff;
  border-color: #409eff;
  box-shadow: 0 0 0 3px rgba(64, 158, 255, 0.1);
}

.input-icon {
  color: #909399;
  font-size: 18px;
  flex-shrink: 0;
}

.input-group:focus-within .input-icon {
  color: #409eff;
}

.phone-input, .code-input {
  flex: 1;
}

.phone-input :deep(.el-input__wrapper),
.code-input :deep(.el-input__wrapper) {
  background: transparent;
  box-shadow: none;
  padding: 0;
}

.code-input-group {
  display: flex;
  gap: 12px;
  align-items: stretch;
}

.flex-1 {
  flex: 1;
}

.get-code-btn {
  height: 48px;
  border-radius: 12px;
  font-weight: 500;
  white-space: nowrap;
  min-width: 100px;
  flex-shrink: 0;
}

/* 按钮组 */
.button-group {
  margin-top: 32px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.primary-btn {
  height: 48px;
  border-radius: 24px;
  font-size: 16px;
  font-weight: 600;
  background: linear-gradient(135deg, #409eff, #007aff);
  border: none;
  color: white;
  transition: all 0.3s ease;
}

.primary-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(64, 158, 255, 0.3);
}

.cancel-btn, .back-btn {
  height: 44px;
  border-radius: 22px;
  color: #909399;
  border: 1px solid #e4e7ed;
  background: #fff;
}

.cancel-btn:hover, .back-btn:hover {
  color: #409eff;
  border-color: #409eff;
}

/* 确认信息 */
.confirm-info {
  margin: 32px 0;
}

.phone-preview {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  padding: 20px;
  background: linear-gradient(135deg, #f0f9ff, #e0f2fe);
  border-radius: 16px;
  margin-bottom: 24px;
}

.phone-icon {
  font-size: 24px;
  color: #409eff;
}

.phone-number {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.feature-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  background: #f8f9fa;
  border-radius: 12px;
}

.feature-item .el-icon {
  color: #67c23a;
  font-size: 18px;
}

.feature-item span {
  color: #606266;
  font-size: 14px;
}

/* 成功步骤 */
.success-step {
  text-align: center;
  padding: 40px 24px;
}

.success-animation {
  margin-bottom: 24px;
}

.success-icon {
  font-size: 80px;
  color: #67c23a;
  animation: successPulse 2s ease-in-out infinite;
}

@keyframes successPulse {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.1);
  }
}

.success-step h2 {
  margin: 0 0 16px 0;
  font-size: 24px;
  font-weight: 600;
  color: #303133;
}

.success-desc {
  margin: 0 0 32px 0;
  font-size: 16px;
  color: #606266;
  line-height: 1.5;
}

/* 过渡动画 */
.slide-fade-enter-active, .slide-fade-leave-active {
  transition: all 0.3s ease;
}

.slide-fade-enter-from {
  opacity: 0;
  transform: translateX(20px);
}

.slide-fade-leave-to {
  opacity: 0;
  transform: translateX(-20px);
}

/* 响应式 */
@media (max-width: 480px) {
  .current-status-card,
  .bind-process {
    margin: 16px 12px;
  }
  
  .current-status-card {
    padding: 20px;
  }
  
  .step-content {
    padding: 24px 16px;
  }
  
  .form-container {
    max-width: 100%;
  }
  
  .code-input-group {
    flex-direction: row;
    gap: 8px;
  }
  
  .get-code-btn {
    width: auto;
    min-width: 80px;
    font-size: 12px;
    padding: 0 8px;
  }
  
  .success-icon {
    font-size: 60px;
  }
  
  .success-step h2 {
    font-size: 20px;
  }
}

/* Element Plus 样式重写 */
.bind-phone-container :deep(.el-form-item) {
  margin-bottom: 20px;
}

.bind-phone-container :deep(.el-form-item__error) {
  margin-top: 8px;
  margin-left: 16px;
}

.bind-phone-container :deep(.el-button.is-loading) {
  pointer-events: none;
}
</style> 