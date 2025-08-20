<template>
  <div class="bind-email-container">
    <div class="page-header">
      <el-button 
        link 
        @click="goBack" 
        class="back-button">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
      <h1 class="page-title">绑定邮箱</h1>
    </div>

    <div class="bind-content">
      <!-- 当前邮箱状态 -->
      <div class="current-status" v-if="currentEmail">
        <div class="status-card">
          <div class="status-icon">
            <el-icon class="icon-check"><SuccessFilled /></el-icon>
          </div>
          <div class="status-info">
            <h3>当前绑定邮箱</h3>
            <p class="email-text">{{ maskedEmail }}</p>
            <p class="bind-time">绑定时间：{{ bindTime }}</p>
          </div>
        </div>
        <el-button 
          type="warning" 
          class="change-button"
          @click="showChangeForm = true"
          :disabled="loading">
          更换邮箱
        </el-button>
      </div>

      <!-- 绑定表单 -->
      <div class="bind-form" v-if="!currentEmail || showChangeForm">
        <div class="form-header">
          <h3>{{ currentEmail ? '更换邮箱' : '绑定邮箱' }}</h3>
          <p class="form-desc">
            {{ currentEmail ? '请输入新的邮箱地址并验证' : '绑定邮箱后可用于登录和找回密码' }}
          </p>
        </div>

        <el-form 
          ref="bindFormRef"
          :model="bindForm"
          :rules="bindRules"
          label-position="top"
          class="email-form">
          
          <el-form-item label="邮箱地址" prop="email">
            <el-input
              v-model="bindForm.email"
              placeholder="请输入邮箱地址"
              size="large"
              :disabled="loading"
              @blur="validateEmail">
              <template #prefix>
                <el-icon class="input-icon"><Message /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item label="邮箱验证码" prop="code">
            <div class="code-input-group">
              <el-input
                v-model="bindForm.code"
                placeholder="请输入6位验证码"
                size="large"
                maxlength="6"
                :disabled="loading">
                <template #prefix>
                  <el-icon class="input-icon"><Key /></el-icon>
                </template>
              </el-input>
              <el-button
                type="primary"
                size="large"
                :disabled="!canSendCode || countdown > 0"
                :loading="sendingCode"
                @click="sendVerificationCode"
                class="send-code-btn">
                {{ countdown > 0 ? `${countdown}s后重发` : '获取验证码' }}
              </el-button>
            </div>
          </el-form-item>

          <div class="form-actions">
            <el-button 
              v-if="showChangeForm"
              size="large" 
              @click="cancelChange"
              :disabled="loading"
              class="cancel-btn">
              取消
            </el-button>
            <el-button 
              type="primary" 
              size="large"
              :loading="loading"
              @click="handleBind"
              class="bind-btn">
              {{ currentEmail ? '确认更换' : '确认绑定' }}
            </el-button>
          </div>
        </el-form>
      </div>

      <!-- 安全提示 -->
      <div class="security-tips">
        <div class="tips-header">
          <el-icon class="tips-icon"><InfoFilled /></el-icon>
          <span>安全提示</span>
        </div>
        <ul class="tips-list">
          <li>邮箱绑定后可用于账户登录和密码找回</li>
          <li>请确保邮箱地址真实有效，避免影响账户安全</li>
          <li>验证码有效期为5分钟，请及时使用</li>
          <li>如需更换邮箱，需要验证新邮箱地址</li>
        </ul>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  ArrowLeft, 
  Message, 
  Key, 
  InfoFilled,
  SuccessFilled 
} from '@element-plus/icons-vue'
import { sendEmailCode, bindEmail, getUserInfo } from '@/api/auth'

const router = useRouter()

// 响应式数据
const loading = ref(false)
const sendingCode = ref(false)
const countdown = ref(0)
const showChangeForm = ref(false)
const currentEmail = ref('')
const bindTime = ref('')

// 表单数据
const bindForm = ref({
  email: '',
  code: ''
})

const bindFormRef = ref(null)

// 验证规则
const bindRules = {
  email: [
    { required: true, message: '请输入邮箱地址', trigger: 'blur' },
    { 
      pattern: /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/, 
      message: '请输入有效的邮箱地址', 
      trigger: 'blur' 
    }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { pattern: /^\d{6}$/, message: '请输入6位数字验证码', trigger: 'blur' }
  ]
}

// 计算属性
const maskedEmail = computed(() => {
  if (!currentEmail.value) return ''
  const [username, domain] = currentEmail.value.split('@')
  if (username.length <= 3) {
    return `${username.charAt(0)}***@${domain}`
  }
  return `${username.substring(0, 3)}***@${domain}`
})

const canSendCode = computed(() => {
  return bindForm.value.email && 
         /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/.test(bindForm.value.email)
})

// 定时器
let timer = null

// 方法
const goBack = () => {
  router.back()
}

const validateEmail = () => {
  if (bindFormRef.value) {
    bindFormRef.value.validateField('email')
  }
}

const sendVerificationCode = async () => {
  if (!canSendCode.value) {
    ElMessage.warning('请先输入有效的邮箱地址')
    return
  }

  sendingCode.value = true
  try {
    await sendEmailCode({
      email: bindForm.value.email
    })
    
    ElMessage.success('验证码已发送到您的邮箱')
    
    // 开始倒计时
    countdown.value = 60
    timer = setInterval(() => {
      countdown.value--
      if (countdown.value <= 0) {
        clearInterval(timer)
        timer = null
      }
    }, 1000)
    
  } catch (error) {
    console.error('发送验证码失败:', error)
    ElMessage.error(error.response?.data?.message || '发送验证码失败，请稍后重试')
  } finally {
    sendingCode.value = false
  }
}

const handleBind = async () => {
  if (!bindFormRef.value) return
  
  await bindFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const response = await bindEmail({
          email: bindForm.value.email,
          code: bindForm.value.code
        })
        
        if (response.code === 200) {
          ElMessage.success(currentEmail.value ? '邮箱更换成功' : '邮箱绑定成功')
          
          // 更新当前邮箱信息
          currentEmail.value = bindForm.value.email
          bindTime.value = new Date().toLocaleString()
          showChangeForm.value = false
          
          // 重置表单
          bindForm.value = {
            email: '',
            code: ''
          }
          
          // 刷新用户信息
          await loadUserInfo()
          
        } else {
          ElMessage.error(response.message || '操作失败')
        }
      } catch (error) {
        console.error('绑定邮箱失败:', error)
        ElMessage.error(error.message || '操作失败，请稍后重试')
      } finally {
        loading.value = false
      }
    }
  })
}

const cancelChange = () => {
  showChangeForm.value = false
  bindForm.value = {
    email: '',
    code: ''
  }
  
  // 清除倒计时
  if (timer) {
    clearInterval(timer)
    timer = null
    countdown.value = 0
  }
}

const loadUserInfo = async () => {
  try {
    const response = await getUserInfo()
    if (response.code === 200 && response.data) {
      const userInfo = response.data
      if (userInfo.email) {
        currentEmail.value = userInfo.email
        bindTime.value = userInfo.emailBindTime || '未知'
      }
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
  }
}

// 生命周期
onMounted(() => {
  loadUserInfo()
})

onUnmounted(() => {
  if (timer) {
    clearInterval(timer)
  }
})
</script>

<style scoped>
.bind-email-container {
  min-height: 100vh;
  background: #f8f9fa;
  padding: 0 16px 80px;
}

.page-header {
  display: flex;
  align-items: center;
  padding: 16px 0 8px;
  position: sticky;
  top: 0;
  background: #f8f9fa;
  z-index: 100;
  margin-bottom: 16px;
}

.back-button {
  font-size: 16px;
  color: #666;
  padding: 8px;
  margin-right: 12px;
}

.page-title {
  font-size: 20px;
  font-weight: 600;
  color: #2c3e50;
  margin: 0;
}

.bind-content {
  max-width: 500px;
  margin: 0 auto;
}

/* 当前状态卡片 */
.current-status {
  margin-bottom: 24px;
}

.status-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: flex-start;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  margin-bottom: 16px;
}

.status-icon {
  width: 48px;
  height: 48px;
  background: rgba(67, 160, 71, 0.1);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
  flex-shrink: 0;
}

.icon-check {
  font-size: 24px;
  color: #43a047;
}

.status-info {
  flex: 1;
}

.status-info h3 {
  font-size: 16px;
  font-weight: 600;
  color: #2c3e50;
  margin: 0 0 8px 0;
}

.email-text {
  font-size: 15px;
  color: #606266;
  margin: 0 0 4px 0;
  font-family: 'Monaco', 'Menlo', monospace;
}

.bind-time {
  font-size: 13px;
  color: #909399;
  margin: 0;
}

.change-button {
  width: 100%;
  height: 44px;
  border-radius: 8px;
  font-weight: 500;
}

/* 绑定表单 */
.bind-form {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  margin-bottom: 24px;
}

.form-header {
  text-align: center;
  margin-bottom: 24px;
}

.form-header h3 {
  font-size: 18px;
  font-weight: 600;
  color: #2c3e50;
  margin: 0 0 8px 0;
}

.form-desc {
  font-size: 14px;
  color: #909399;
  margin: 0;
  line-height: 1.5;
}

.email-form {
  margin-top: 20px;
}

.input-icon {
  color: #c0c4cc;
}

.code-input-group {
  display: flex;
  gap: 12px;
  align-items: stretch; /* 确保元素高度一致 */
}

.code-input-group .el-input {
  flex: 1;
  min-width: 0; /* 防止输入框过宽 */
}

.send-code-btn {
  width: 120px;
  flex-shrink: 0;
  height: auto; /* 让按钮高度与输入框一致 */
  white-space: nowrap; /* 防止按钮文字换行 */
}

.form-actions {
  display: flex;
  gap: 12px;
  margin-top: 24px;
}

.cancel-btn {
  flex: 1;
  height: 44px;
  border-radius: 8px;
  font-weight: 500;
}

.bind-btn {
  flex: 2;
  height: 44px;
  border-radius: 8px;
  font-weight: 500;
}

/* 安全提示 */
.security-tips {
  background: rgba(24, 144, 255, 0.05);
  border: 1px solid rgba(24, 144, 255, 0.1);
  border-radius: 12px;
  padding: 20px;
}

.tips-header {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
}

.tips-icon {
  font-size: 18px;
  color: #1890ff;
  margin-right: 8px;
}

.tips-header span {
  font-size: 15px;
  font-weight: 600;
  color: #1890ff;
}

.tips-list {
  margin: 0;
  padding-left: 16px;
  color: #666;
}

.tips-list li {
  font-size: 14px;
  line-height: 1.6;
  margin-bottom: 6px;
}

.tips-list li:last-child {
  margin-bottom: 0;
}

/* 响应式设计 */
@media screen and (max-width: 768px) {
  .bind-email-container {
    padding: 0 12px 80px;
  }
  
  .bind-content {
    max-width: 100%;
  }
  
  .code-input-group {
    display: flex;
    gap: 8px;
    align-items: stretch;
  }
  
  .code-input-group .el-input {
    flex: 1;
    min-width: 0; /* 防止输入框过宽 */
  }
  
  .send-code-btn {
    width: 100px; /* 减小按钮宽度以适应移动端 */
    flex-shrink: 0;
    font-size: 12px; /* 减小字体以适应更小的按钮 */
    padding: 0 8px; /* 减小内边距 */
  }
  
  .form-actions {
    flex-direction: column;
  }
  
  .cancel-btn,
  .bind-btn {
    flex: none;
    width: 100%;
  }
}

/* 超小屏幕优化 */
@media screen and (max-width: 480px) {
  .bind-email-container {
    padding: 0 8px 80px;
  }
  
  .bind-form {
    padding: 16px;
  }
  
  .code-input-group {
    gap: 6px;
  }
  
  .send-code-btn {
    width: 90px;
    font-size: 11px;
    padding: 0 6px;
  }
  
  .form-header h3 {
    font-size: 16px;
  }
  
  .form-desc {
    font-size: 13px;
  }
}

/* Element Plus 样式覆盖 */
:deep(.el-form-item__label) {
  font-weight: 600;
  color: #2c3e50;
}

:deep(.el-input__wrapper) {
  border-radius: 8px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

:deep(.el-input__wrapper:hover) {
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
}

:deep(.el-input.is-focus .el-input__wrapper) {
  box-shadow: 0 0 0 2px rgba(24, 144, 255, 0.2);
}

:deep(.el-button) {
  transition: all 0.3s ease;
}

:deep(.el-button:hover) {
  transform: translateY(-1px);
}

/* 确保验证码输入区域在移动端的完美对齐 */
:deep(.code-input-group .el-input .el-input__wrapper) {
  display: flex;
  align-items: center;
}

:deep(.send-code-btn) {
  display: flex;
  align-items: center;
  justify-content: center;
}

/* 移动端特殊样式 */
@media screen and (max-width: 768px) {
  :deep(.code-input-group .el-input .el-input__wrapper) {
    height: 40px; /* 确保输入框高度 */
  }
  
  :deep(.send-code-btn) {
    height: 40px; /* 确保按钮高度与输入框一致 */
    min-height: 40px;
  }
}
</style> 