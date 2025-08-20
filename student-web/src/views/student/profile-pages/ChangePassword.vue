<template>
  <div class="change-password-page">
    <!-- 背景装饰 -->
    <div class="background-decoration">
      <div class="decoration-circle circle-1"></div>
      <div class="decoration-circle circle-2"></div>
      <div class="decoration-circle circle-3"></div>
    </div>

    <!-- 主要内容 -->
    <div class="main-container">
      <!-- 页面头部 -->
      <div class="page-header">
        <button @click="$router.go(-1)" class="back-button">
          <el-icon><ArrowLeft /></el-icon>
        </button>
        <h1 class="page-title">修改密码</h1>
      </div>

      <!-- 未绑定手机号提示 -->
      <div v-if="!hasBindPhone" class="no-phone-card">
        <div class="no-phone-icon">
          <el-icon><Phone /></el-icon>
        </div>
        <h3>需要绑定手机号</h3>
        <p>为了您的账户安全，修改密码需要先绑定手机号进行身份验证</p>
        <button @click="goToBindPhone" class="bind-phone-btn">
          立即绑定手机号
        </button>
      </div>

      <!-- 修改密码表单 -->
      <div v-if="hasBindPhone" class="password-form-card">
        <!-- 表单头部 -->
        <div class="form-header">
          <div class="header-icon">
            <el-icon><Lock /></el-icon>
          </div>
          <h2>修改登录密码</h2>
          <p>为了保护您的账户安全，请完成身份验证</p>
        </div>

        <!-- 成功状态 -->
        <div v-if="isSuccess" class="success-section">
          <div class="success-icon">
            <el-icon><CircleCheck /></el-icon>
          </div>
          <h3>密码修改成功</h3>
          <p>您的密码已更新，{{ logoutCountdown }}秒后将自动退出登录</p>
          <div class="success-actions">
            <button @click="goToLogin" class="primary-button">
              立即重新登录
            </button>
          </div>
        </div>

        <!-- 表单内容 -->
        <div v-if="!isSuccess" class="form-content">
          <el-form :model="form" ref="formRef" :rules="formRules" @submit.prevent>
            
            <!-- 身份验证区域 -->
            <div class="form-section">
              <div class="section-title">
                <el-icon><User /></el-icon>
                <span>身份验证</span>
              </div>
              
              <div class="phone-display">
                <span class="phone-label">绑定手机号</span>
                <span class="phone-number">{{ maskPhoneNumber(form.phone) }}</span>
              </div>

              <div class="verification-group">
                <el-form-item prop="verificationCode" class="code-input">
                  <el-input
                    v-model="form.verificationCode"
                    placeholder="请输入6位验证码"
                    maxlength="6"
                    class="modern-input"
                    size="large"
                  >
                    <template #prefix>
                      <el-icon><Key /></el-icon>
                    </template>
                  </el-input>
                </el-form-item>
                
                <button 
                  type="button"
                  @click="getVerificationCode"
                  :disabled="isGettingCode || countdown > 0"
                  class="send-code-btn"
                  :class="{ 'counting': countdown > 0 }"
                >
                  <span v-if="countdown > 0">{{ countdown }}秒后重试</span>
                  <span v-else-if="isGettingCode">发送中...</span>
                  <span v-else>获取验证码</span>
                </button>
              </div>
            </div>

            <!-- 新密码设置区域 -->
            <div class="form-section" :class="{ 'disabled': !codeVerified }">
              <div class="section-title">
                <el-icon><Lock /></el-icon>
                <span>设置新密码</span>
              </div>

              <el-form-item prop="newPassword">
                <el-input
                  v-model="form.newPassword"
                  type="password"
                  placeholder="请输入新密码"
                  show-password
                  class="modern-input"
                  size="large"
                  @input="checkPasswordStrength"
                >
                  <template #prefix>
                    <el-icon><Lock /></el-icon>
                  </template>
                </el-input>
              </el-form-item>

              <!-- 密码强度指示器 -->
              <div v-if="form.newPassword" class="password-strength">
                <div class="strength-header">
                  <span class="strength-label">密码强度</span>
                  <span class="strength-text" :class="getStrengthClass(passwordStrength)">
                    {{ getStrengthText(passwordStrength) }}
                  </span>
                </div>
                <div class="strength-bar">
                  <div 
                    class="strength-progress"
                    :class="getStrengthClass(passwordStrength)"
                    :style="{ width: (passwordStrength / 3 * 100) + '%' }"
                  ></div>
                </div>
                <div class="password-requirements">
                  <div class="requirement" :class="{ 'met': hasLength }">
                    <el-icon><component :is="hasLength ? 'Check' : 'Close'" /></el-icon>
                    <span>至少8位字符</span>
                  </div>
                  <div class="requirement" :class="{ 'met': hasUpperCase && hasLowerCase }">
                    <el-icon><component :is="hasUpperCase && hasLowerCase ? 'Check' : 'Close'" /></el-icon>
                    <span>包含大小写字母</span>
                  </div>
                  <div class="requirement" :class="{ 'met': hasNumber }">
                    <el-icon><component :is="hasNumber ? 'Check' : 'Close'" /></el-icon>
                    <span>包含数字</span>
                  </div>
                </div>
              </div>

              <el-form-item prop="confirmPassword">
                <el-input
                  v-model="form.confirmPassword"
                  type="password"
                  placeholder="请再次输入新密码"
                  show-password
                  class="modern-input"
                  size="large"
                >
                  <template #prefix>
                    <el-icon><Lock /></el-icon>
                  </template>
                </el-input>
              </el-form-item>
            </div>

            <!-- 提交按钮 -->
            <div class="form-actions">
              <button 
                type="button"
                @click="submitPasswordChange"
                :disabled="!canSubmit"
                :class="['primary-button', 'submit-button', { 'loading': isSubmitting }]"
              >
                <el-icon v-if="isSubmitting" class="loading-icon"><Loading /></el-icon>
                <span v-if="isSubmitting">修改中...</span>
                <span v-else>确认修改密码</span>
              </button>
            </div>
          </el-form>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted, onUnmounted } from 'vue';
import { ElMessage } from 'element-plus';
import { useRouter } from 'vue-router';
import { useUserStore } from '@/stores/user';
import { 
  ArrowLeft, Phone, Lock, Key, User, CircleCheck, Check, Close, Loading
} from '@element-plus/icons-vue';
import { sendSmsCode, changePassword } from '@/api/auth';

export default {
  name: 'ChangePassword',
  components: {
    ArrowLeft,
    Phone,
    Lock,
    Key,
    User,
    CircleCheck,
    Check,
    Close,
    Loading
  },
  setup() {
    const router = useRouter();
    const userStore = useUserStore();
    const formRef = ref(null);
    const isSuccess = ref(false);
    const isSubmitting = ref(false);
    const isGettingCode = ref(false);
    const countdown = ref(0);
    const logoutCountdown = ref(5);
    const hasBindPhone = ref(false);
    let countdownTimer = null;
    let logoutTimer = null;

    const form = ref({
      phone: '',
      verificationCode: '',
      newPassword: '',
      confirmPassword: ''
    });

    // 检查手机号绑定状态
    const checkPhoneBinding = () => {
      const userInfo = userStore.userInfo || {};
      const phoneNumber = userInfo.phone;
      
      if (phoneNumber) {
        hasBindPhone.value = true;
        form.value.phone = phoneNumber;
      } else {
        hasBindPhone.value = false;
      }
    };

    // 验证码是否已验证
    const codeVerified = computed(() => {
      return form.value.verificationCode && form.value.verificationCode.length === 6;
    });

    // 是否可以提交
    const canSubmit = computed(() => {
      return codeVerified.value && 
             form.value.newPassword && 
             form.value.confirmPassword && 
             form.value.newPassword === form.value.confirmPassword &&
             passwordStrength.value >= 2;
    });

    // 手机号加密显示
    const maskPhoneNumber = (phone) => {
      return phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2');
    };

    // 密码强度检查
    const passwordStrength = ref(0);
    const hasLength = computed(() => form.value.newPassword.length >= 8);
    const hasUpperCase = computed(() => /[A-Z]/.test(form.value.newPassword));
    const hasLowerCase = computed(() => /[a-z]/.test(form.value.newPassword));
    const hasNumber = computed(() => /\d/.test(form.value.newPassword));

    const checkPasswordStrength = () => {
      let strength = 0;
      if (!form.value.newPassword) {
        passwordStrength.value = 0;
        return;
      }

      if (hasLength.value) strength++;
      if (hasUpperCase.value && hasLowerCase.value) strength++;
      if (hasNumber.value) strength++;

      passwordStrength.value = strength;
    };

    const getStrengthClass = (strength) => {
      const classes = ['weak', 'medium', 'strong'];
      return classes[strength - 1] || 'weak';
    };

    const getStrengthText = (strength) => {
      const texts = ['弱', '中', '强'];
      return texts[strength - 1] || '弱';
    };

    // 表单验证规则
    const formRules = {
      verificationCode: [
        { required: true, message: '请输入验证码', trigger: 'blur' },
        { len: 6, message: '验证码长度应为6位', trigger: 'blur' },
        { pattern: /^\d{6}$/, message: '验证码应为6位数字', trigger: 'blur' }
      ],
      newPassword: [
        { required: true, message: '请输入新密码', trigger: 'blur' },
        { min: 8, message: '密码长度不能小于8位', trigger: 'blur' },
        { 
          validator: (rule, value, callback) => {
            if (!/^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)[a-zA-Z\d@$!%*?&]{8,}$/.test(value)) {
              callback(new Error('密码必须包含大小写字母和数字'));
            } else {
              callback();
            }
          },
          trigger: 'blur'
        }
      ],
      confirmPassword: [
        { required: true, message: '请确认新密码', trigger: 'blur' },
        {
          validator: (rule, value, callback) => {
            if (value !== form.value.newPassword) {
              callback(new Error('两次输入的密码不一致'));
            } else {
              callback();
            }
          },
          trigger: 'blur'
        }
      ]
    };

    // 倒计时
    const startCountdown = () => {
      countdown.value = 60;
      countdownTimer = setInterval(() => {
        if (countdown.value > 0) {
          countdown.value--;
        } else {
          clearInterval(countdownTimer);
        }
      }, 1000);
    };

    // 获取验证码
    const getVerificationCode = async () => {
      try {
        isGettingCode.value = true;
        
        await sendSmsCode({
          phone: form.value.phone,
          type: 'change-password'
        });
        
        ElMessage.success('验证码已发送到您的手机，有效期1分钟');
        startCountdown();
      } catch (error) {
        console.error('获取验证码失败:', error);
        ElMessage.error(error.message || '获取验证码失败，请重试');
      } finally {
        isGettingCode.value = false;
      }
    };

    // 提交密码修改
    const submitPasswordChange = async () => {
      if (!formRef.value) return;
      
      try {
        await formRef.value.validate();
        isSubmitting.value = true;
        
        const response = await changePassword({
          phone: form.value.phone,
          code: form.value.verificationCode,
          newPassword: form.value.newPassword
        });
        
        if (response.code === 200) {
          ElMessage.success('密码修改成功');
          isSuccess.value = true;
          startLogoutCountdown();
        } else {
          ElMessage.error(response.message || '密码修改失败');
        }
      } catch (error) {
        console.error('修改密码失败:', error);
        ElMessage.error(error.message || '密码修改失败，请重试');
      } finally {
        isSubmitting.value = false;
      }
    };

    // 自动登出倒计时
    const startLogoutCountdown = () => {
      logoutTimer = setInterval(() => {
        if (logoutCountdown.value > 0) {
          logoutCountdown.value--;
        } else {
          clearInterval(logoutTimer);
          goToLogin();
        }
      }, 1000);
    };

    // 跳转到登录页面
    const goToLogin = () => {
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      userStore.clearUserInfo();
      router.push('/login');
    };

    // 跳转到绑定手机号页面
    const goToBindPhone = () => {
      router.push('/student/bind-phone');
    };

    onMounted(() => {
      checkPhoneBinding();
    });

    onUnmounted(() => {
      if (countdownTimer) clearInterval(countdownTimer);
      if (logoutTimer) clearInterval(logoutTimer);
    });

    return {
      form,
      formRef,
      formRules,
      isSuccess,
      isSubmitting,
      isGettingCode,
      countdown,
      logoutCountdown,
      hasBindPhone,
      codeVerified,
      canSubmit,
      passwordStrength,
      hasLength,
      hasUpperCase,
      hasLowerCase,
      hasNumber,
      maskPhoneNumber,
      checkPasswordStrength,
      getStrengthClass,
      getStrengthText,
      getVerificationCode,
      submitPasswordChange,
      goToLogin,
      goToBindPhone
    };
  }
};
</script>

<style scoped>
.change-password-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  position: relative;
  overflow: hidden;
}

/* 背景装饰 */
.background-decoration {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 1;
}

.decoration-circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
  animation: float 6s ease-in-out infinite;
}

.circle-1 {
  width: 120px;
  height: 120px;
  top: 10%;
  left: 10%;
  animation-delay: 0s;
}

.circle-2 {
  width: 80px;
  height: 80px;
  top: 60%;
  right: 15%;
  animation-delay: 2s;
}

.circle-3 {
  width: 200px;
  height: 200px;
  bottom: 10%;
  left: 50%;
  animation-delay: 4s;
  opacity: 0.05;
}

@keyframes float {
  0%, 100% { transform: translateY(0px) rotate(0deg); }
  50% { transform: translateY(-20px) rotate(180deg); }
}

/* 主容器 */
.main-container {
  position: relative;
  z-index: 2;
  padding: 20px;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

/* 页面头部 */
.page-header {
  display: flex;
  align-items: center;
  margin-bottom: 30px;
  padding-top: 20px;
}

.back-button {
  background: rgba(255, 255, 255, 0.2);
  border: none;
  color: white;
  width: 40px;
  height: 40px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
  backdrop-filter: blur(10px);
  transition: all 0.3s ease;
  cursor: pointer;
}

.back-button:hover {
  background: rgba(255, 255, 255, 0.3);
  transform: translateY(-2px);
}

.page-title {
  color: white;
  font-size: 24px;
  font-weight: 600;
  margin: 0;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

/* 未绑定手机号提示卡片 */
.no-phone-card {
  background: white;
  border-radius: 24px;
  padding: 40px 30px;
  text-align: center;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
  backdrop-filter: blur(10px);
  max-width: 400px;
  margin: 0 auto;
}

.no-phone-icon {
  width: 80px;
  height: 80px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
  color: white;
  font-size: 32px;
}

.no-phone-card h3 {
  color: #303133;
  font-size: 20px;
  font-weight: 600;
  margin: 0 0 12px 0;
}

.no-phone-card p {
  color: #606266;
  font-size: 14px;
  line-height: 1.6;
  margin: 0 0 30px 0;
}

.bind-phone-btn {
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: white;
  border: none;
  padding: 14px 32px;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
}

.bind-phone-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.4);
}

/* 密码表单卡片 */
.password-form-card {
  background: white;
  border-radius: 24px;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
  backdrop-filter: blur(10px);
  max-width: 500px;
  margin: 0 auto;
  overflow: hidden;
}

/* 表单头部 */
.form-header {
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: white;
  padding: 30px;
  text-align: center;
}

.header-icon {
  width: 60px;
  height: 60px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 16px;
  font-size: 24px;
  backdrop-filter: blur(10px);
}

.form-header h2 {
  font-size: 22px;
  font-weight: 600;
  margin: 0 0 8px 0;
}

.form-header p {
  font-size: 14px;
  opacity: 0.9;
  margin: 0;
}

/* 成功状态 */
.success-section {
  padding: 40px 30px;
  text-align: center;
}

.success-icon {
  width: 80px;
  height: 80px;
  background: linear-gradient(135deg, #67c23a, #85ce61);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
  color: white;
  font-size: 32px;
  animation: successPulse 2s ease-in-out infinite;
}

@keyframes successPulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.05); }
}

.success-section h3 {
  color: #303133;
  font-size: 20px;
  font-weight: 600;
  margin: 0 0 12px 0;
}

.success-section p {
  color: #606266;
  font-size: 14px;
  margin: 0 0 30px 0;
}

/* 表单内容 */
.form-content {
  padding: 30px;
}

.form-section {
  margin-bottom: 30px;
  transition: all 0.3s ease;
}

.form-section.disabled {
  opacity: 0.5;
  pointer-events: none;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #303133;
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 16px;
}

.section-title .el-icon {
  color: #667eea;
  font-size: 18px;
}

/* 手机号显示 */
.phone-display {
  background: #f8f9fa;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.phone-label {
  color: #606266;
  font-size: 14px;
}

.phone-number {
  color: #303133;
  font-weight: 500;
  font-family: monospace;
}

/* 验证码组 */
.verification-group {
  display: flex;
  gap: 12px;
  align-items: flex-start;
}

.code-input {
  flex: 1;
}

.send-code-btn {
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: white;
  border: none;
  padding: 12px 20px;
  border-radius: 12px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  white-space: nowrap;
  height: 48px;
  min-width: 120px;
}

.send-code-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(102, 126, 234, 0.4);
}

.send-code-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none;
}

.send-code-btn.counting {
  background: #909399;
}

/* 现代输入框 */
.modern-input :deep(.el-input__wrapper) {
  border-radius: 12px;
  padding: 0 16px;
  height: 48px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  border: 1px solid #e4e7ed;
  transition: all 0.3s ease;
}

.modern-input :deep(.el-input__wrapper:hover) {
  border-color: #667eea;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.15);
}

.modern-input :deep(.el-input__wrapper.is-focus) {
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

/* 密码强度 */
.password-strength {
  margin-top: 16px;
  padding: 16px;
  background: #f8f9fa;
  border-radius: 12px;
}

.strength-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.strength-label {
  color: #606266;
  font-size: 13px;
}

.strength-text {
  font-size: 13px;
  font-weight: 500;
}

.strength-text.weak { color: #f56c6c; }
.strength-text.medium { color: #e6a23c; }
.strength-text.strong { color: #67c23a; }

.strength-bar {
  height: 4px;
  background: #e4e7ed;
  border-radius: 2px;
  overflow: hidden;
  margin-bottom: 12px;
}

.strength-progress {
  height: 100%;
  border-radius: 2px;
  transition: all 0.3s ease;
}

.strength-progress.weak { background: #f56c6c; }
.strength-progress.medium { background: #e6a23c; }
.strength-progress.strong { background: #67c23a; }

.password-requirements {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8px;
}

.requirement {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #909399;
  transition: all 0.3s ease;
}

.requirement.met {
  color: #67c23a;
}

.requirement .el-icon {
  font-size: 14px;
}

/* 按钮样式 */
.primary-button {
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: white;
  border: none;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.primary-button:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.4);
}

.primary-button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none;
}

.submit-button {
  width: 100%;
  height: 50px;
  margin-top: 20px;
}

.success-actions .primary-button {
  padding: 14px 32px;
}

.loading-icon {
  animation: spin 1s linear infinite;
  margin-right: 8px;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

/* 表单项样式 */
:deep(.el-form-item) {
  margin-bottom: 20px;
}

:deep(.el-form-item__error) {
  font-size: 12px;
  color: #f56c6c;
  margin-top: 4px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .main-container {
    padding: 16px;
  }
  
  .password-form-card,
  .no-phone-card {
    margin: 0 8px;
  }
  
  .form-content,
  .no-phone-card {
    padding: 20px;
  }
  
  .verification-group {
    flex-direction: column;
  }
  
  .send-code-btn {
    width: 100%;
  }
  
  .password-requirements {
    grid-template-columns: 1fr;
  }
  
  .page-title {
    font-size: 20px;
  }
}

@media (max-width: 480px) {
  .form-header {
    padding: 20px;
  }
  
  .form-header h2 {
    font-size: 18px;
  }
  
  .header-icon {
    width: 50px;
    height: 50px;
    font-size: 20px;
  }
}
</style> 