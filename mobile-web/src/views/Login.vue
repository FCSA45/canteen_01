<template>
  <div class="mobile-login">
    <!-- 背景装饰 -->
    <div class="login-bg">
      <div class="circle circle-1"></div>
      <div class="circle circle-2"></div>
      <div class="circle circle-3"></div>
    </div>

    <!-- 顶部 Logo 区域 -->
    <div class="login-header">
      <div class="logo-wrapper">
        <img src="@/assets/images/logo.png" alt="智慧食堂" class="school-logo">
      </div>
      <h2 class="title">智慧食堂管理系统</h2>
      <p class="subtitle">窗口工作人员端</p>
    </div>

    <!-- 登录卡片 -->
    <div class="login-card">
      <el-tabs v-model="activeTab" class="login-tabs">
        <el-tab-pane label="账号密码登录" name="account">
          <el-form ref="accountFormRef" :model="accountForm" :rules="accountRules">
            <el-form-item prop="account">
              <el-input 
                v-model="accountForm.account"
                placeholder="请输入账号/工号/手机号"
                :prefix-icon="User"
                class="custom-input">
              </el-input>
            </el-form-item>
            <el-form-item prop="password">
              <el-input 
                v-model="accountForm.password"
                type="password"
                placeholder="请输入密码"
                :prefix-icon="Lock"
                show-password
                class="custom-input">
              </el-input>
            </el-form-item>
          </el-form>
          <el-button 
            type="primary" 
            class="submit-btn"
            :loading="loading"
            @click="handleAccountLogin">
            登录
          </el-button>
        </el-tab-pane>

        <el-tab-pane label="手机号登录" name="phone">
          <el-form ref="phoneFormRef" :model="phoneForm" :rules="phoneRules">
            <el-form-item prop="phone">
              <el-input 
                v-model="phoneForm.phone"
                placeholder="请输入手机号"
                :prefix-icon="Phone"
                class="custom-input">
              </el-input>
            </el-form-item>
            <el-form-item prop="code">
              <div class="code-input">
                <el-input 
                  v-model="phoneForm.code"
                  placeholder="请输入验证码"
                  :prefix-icon="Message"
                  class="custom-input">
                </el-input>
                <el-button 
                  type="primary" 
                  :disabled="!!countdown"
                  @click="sendCode"
                  class="code-btn">
                  {{ countdown ? `${countdown}s` : '获取验证码' }}
                </el-button>
              </div>
            </el-form-item>
          </el-form>
          <el-button 
            type="primary" 
            class="submit-btn"
            :loading="loading"
            @click="handlePhoneLogin">
            登录
          </el-button>
        </el-tab-pane>

        <el-tab-pane label="邮箱登录" name="email">
          <el-form ref="emailFormRef" :model="emailForm" :rules="emailRules">
            <el-form-item prop="email">
              <el-input 
                v-model="emailForm.email"
                placeholder="请输入邮箱地址"
                :prefix-icon="Message"
                class="custom-input">
              </el-input>
            </el-form-item>
            <el-form-item prop="code">
              <div class="code-input">
                <el-input 
                  v-model="emailForm.code"
                  placeholder="请输入验证码"
                  :prefix-icon="Warning"
                  class="custom-input">
                </el-input>
                <el-button 
                  type="primary" 
                  :disabled="!!emailCountdown"
                  @click="sendEmailCode"
                  class="code-btn">
                  {{ emailCountdown ? `${emailCountdown}s` : '获取验证码' }}
                </el-button>
              </div>
            </el-form-item>
          </el-form>
          <el-button 
            type="primary" 
            class="submit-btn"
            :loading="loading"
            @click="handleEmailLogin">
            登录
          </el-button>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 底部操作区 -->
    <div class="login-footer">
      <el-button link class="footer-btn" @click="showResetDialog">忘记密码</el-button>
    </div>

    <!-- 重置密码对话框 -->
    <el-dialog
      v-model="resetVisible"
      title="重置密码"
      width="90%"
      :show-close="false"
      class="reset-dialog">
      <el-form 
        ref="resetFormRef"
        :model="resetForm"
        :rules="resetRules"
        label-position="top">
        <el-form-item label="手机号" prop="phone">
          <div class="code-input">
            <el-input 
              v-model="resetForm.phone"
              placeholder="请输入手机号"
              :prefix-icon="Phone">
            </el-input>
            <el-button 
              type="primary" 
              :disabled="!!resetCountdown"
              @click="sendResetCode">
              {{ resetCountdown ? `${resetCountdown}s` : '获取验证码' }}
            </el-button>
          </div>
        </el-form-item>
        <el-form-item label="验证码" prop="code">
          <el-input 
            v-model="resetForm.code"
            placeholder="请输入验证码"
            :prefix-icon="Message">
          </el-input>
        </el-form-item>
        <el-form-item label="新密码" prop="password">
          <el-input 
            v-model="resetForm.password"
            type="password"
            placeholder="请设置新密码"
            :prefix-icon="Lock"
            show-password>
          </el-input>
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input 
            v-model="resetForm.confirmPassword"
            type="password"
            placeholder="请再次输入密码"
            :prefix-icon="Lock"
            show-password>
          </el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="resetVisible = false">取消</el-button>
          <el-button 
            type="primary" 
            :loading="resetLoading"
            @click="handleReset">
            重置密码
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import '@/assets/mobile.css'
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Phone, Message, Warning } from '@element-plus/icons-vue'
import { authAPI } from '@/api/auth'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const activeTab = ref('account')
const loading = ref(false)

// 账号密码登录表单
const accountFormRef = ref(null)
const accountForm = reactive({
  account: '',
  password: ''
})

const accountRules = {
  account: [
    { required: true, message: '请输入账号/工号/手机号', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ]
}

// 手机号登录表单
const phoneFormRef = ref(null)
const phoneForm = reactive({
  phone: '',
  code: ''
})

const phoneRules = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { pattern: /^\d{6}$/, message: '验证码格式不正确', trigger: 'blur' }
  ]
}

// 倒计时
const countdown = ref(0)
let timer = null

// 发送验证码
const sendCode = async () => {
  try {
    await phoneFormRef.value.validateField('phone')
    
    const result = await authAPI.sendSmsCode({ phone: phoneForm.phone })
    if (result.code === 200) {
      countdown.value = 60
      timer = setInterval(() => {
        countdown.value--
        if (countdown.value <= 0) {
          clearInterval(timer)
        }
      }, 1000)
      
      ElMessage.success('验证码已发送，请查看控制台获取验证码（开发环境）')
    } else {
      ElMessage.error(result.message || '发送验证码失败')
    }
  } catch (error) {
    console.error('发送验证码失败:', error)
    ElMessage.error(error.message || '发送验证码失败')
  }
}

// 账号密码登录
const handleAccountLogin = async () => {
  if (!accountFormRef.value) return
  
  try {
    await accountFormRef.value.validate()
    loading.value = true
    
    const result = await authAPI.login({
      account: accountForm.account,
      password: accountForm.password
    })
    
    if (result.code === 200) {
      const userInfo = result.data.userInfo
      
      // 使用用户store设置token和用户信息
      userStore.setToken(result.data.token)
      userStore.setUserInfo(userInfo)
      
      // 为了兼容性，也保存到原有的键名
      localStorage.setItem('user', JSON.stringify(userInfo))
      
      ElMessage.success('登录成功')
      console.log('登录成功，用户信息:', userInfo)
      
      // 如果没有windowId，也允许登录，在Order页面会显示相应提示
      if (!userInfo.windowId) {
        console.log('用户未分配窗口，将在工作台显示提示信息')
      }
      
      router.push('/m/admin/orders')
    } else {
      ElMessage.error(result.message || '登录失败')
    }
    
  } catch (error) {
    console.error('登录失败:', error)
    ElMessage.error(error.message || '登录失败')
  } finally {
    loading.value = false
  }
}

// 手机号登录
const handlePhoneLogin = async () => {
  if (!phoneFormRef.value) return
  
  try {
    await phoneFormRef.value.validate()
    loading.value = true
    
    const result = await authAPI.phoneLogin({
      phone: phoneForm.phone,
      code: phoneForm.code
    })
    
    if (result.code === 200) {
      const userInfo = result.data.userInfo
      
      // 使用用户store设置token和用户信息
      userStore.setToken(result.data.token)
      userStore.setUserInfo(userInfo)
      
      // 为了兼容性，也保存到原有的键名
      localStorage.setItem('user', JSON.stringify(userInfo))
      
      ElMessage.success('登录成功')
      console.log('登录成功，用户信息:', userInfo)
      
      // 如果没有windowId，也允许登录，在Order页面会显示相应提示
      if (!userInfo.windowId) {
        console.log('用户未分配窗口，将在工作台显示提示信息')
      }
      
      router.push('/m/admin/orders')
    } else {
      ElMessage.error(result.message || '登录失败')
    }
  } catch (error) {
    console.error('登录失败:', error)
    ElMessage.error(error.message || '登录失败')
  } finally {
    loading.value = false
  }
}

// 重置密码相关
const resetVisible = ref(false)
const resetLoading = ref(false)
const resetFormRef = ref(null)
const resetForm = reactive({
  phone: '',
  code: '',
  password: '',
  confirmPassword: ''
})

const resetRules = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { pattern: /^\d{6}$/, message: '验证码格式不正确', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== resetForm.password) {
          callback(new Error('两次输入密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const resetCountdown = ref(0)
let resetTimer = null

const sendResetCode = async () => {
  try {
    await resetFormRef.value.validateField('phone')
    
    const result = await authAPI.sendResetCode({ phone: resetForm.phone })
    if (result.code === 200) {
      resetCountdown.value = 60
      resetTimer = setInterval(() => {
        resetCountdown.value--
        if (resetCountdown.value <= 0) {
          clearInterval(resetTimer)
        }
      }, 1000)
      
      ElMessage.success('验证码已发送')
    } else {
      ElMessage.error(result.message || '发送验证码失败')
    }
  } catch (error) {
    console.error('发送验证码失败:', error)
    ElMessage.error(error.message || '发送验证码失败')
  }
}

const showResetDialog = () => {
  resetVisible.value = true
  if (resetFormRef.value) {
    resetFormRef.value.resetFields()
  }
}

const handleReset = async () => {
  if (!resetFormRef.value) return
  
  try {
    await resetFormRef.value.validate()
    resetLoading.value = true
    
    const result = await authAPI.resetPassword({
      phone: resetForm.phone,
      code: resetForm.code,
      password: resetForm.password
    })
    
    if (result.code === 200) {
      ElMessage.success('密码重置成功，请使用新密码登录')
      resetVisible.value = false
      // 清空重置表单
      resetFormRef.value.resetFields()
      // 清除倒计时
      if (resetTimer) {
        clearInterval(resetTimer)
        resetCountdown.value = 0
      }
    } else {
      ElMessage.error(result.message || '重置密码失败')  
    }
  } catch (error) {
    console.error('重置密码失败:', error)
    ElMessage.error(error.message || '重置密码失败')
  } finally {
    resetLoading.value = false
  }
}

// 使用测试账号
const useTestAccount = () => {
  accountForm.account = testAccount.account
  accountForm.password = testAccount.password
  ElMessage({
    message: '已填入测试账号（支持用户名/工号/手机号登录），点击登录按钮即可登录',
    type: 'info'
  })
}

// 邮箱登录表单
const emailFormRef = ref(null)
const emailForm = reactive({
  email: '',
  code: ''
})

const emailRules = {
  email: [
    { required: true, message: '请输入邮箱地址', trigger: 'blur' },
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { pattern: /^\d{6}$/, message: '验证码格式不正确', trigger: 'blur' }
  ]
}

// 邮箱验证码倒计时
const emailCountdown = ref(0)
let emailTimer = null

// 发送邮箱验证码
const sendEmailCode = async () => {
  try {
    await emailFormRef.value.validateField('email')
    
    const result = await authAPI.sendEmailCode({ email: emailForm.email })
    if (result.code === 200) {
      emailCountdown.value = 60
      emailTimer = setInterval(() => {
        emailCountdown.value--
        if (emailCountdown.value <= 0) {
          clearInterval(emailTimer)
        }
      }, 1000)
      
      ElMessage.success('验证码已发送到您的邮箱')
    } else {
      ElMessage.error(result.message || '发送验证码失败')
    }
  } catch (error) {
    console.error('发送邮箱验证码失败:', error)
    ElMessage.error(error.message || '发送验证码失败')
  }
}

// 邮箱登录
const handleEmailLogin = async () => {
  if (!emailFormRef.value) return
  
  try {
    await emailFormRef.value.validate()
    loading.value = true
    
    const result = await authAPI.emailCodeLogin({
      email: emailForm.email,
      code: emailForm.code
    })
    
    if (result.code === 200) {
      const userInfo = result.data.userInfo
      
      // 使用用户store设置token和用户信息
      userStore.setToken(result.data.token)
      userStore.setUserInfo(userInfo)
      
      // 为了兼容性，也保存到原有的键名
      localStorage.setItem('user', JSON.stringify(userInfo))
      
      ElMessage.success('登录成功')
      console.log('登录成功，用户信息:', userInfo)
      
      // 如果没有windowId，也允许登录，在Order页面会显示相应提示
      if (!userInfo.windowId) {
        console.log('用户未分配窗口，将在工作台显示提示信息')
      }
      
      router.push('/m/admin/orders')
    } else {
      ElMessage.error(result.message || '登录失败')
    }
  } catch (error) {
    console.error('邮箱登录失败:', error)
    ElMessage.error(error.message || '登录失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.mobile-login {
  min-height: 100vh;
  background: #f5f7fa;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 40px 20px;
  box-sizing: border-box;
  position: relative;
  overflow: hidden;
}

/* 背景装饰 */
.login-bg {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 0;
  overflow: hidden;
}

.circle {
  position: absolute;
  border-radius: 50%;
  background: linear-gradient(45deg, #409EFF, #36D1DC);
  opacity: 0.1;
}

.circle-1 {
  width: 300px;
  height: 300px;
  top: -100px;
  right: -100px;
  animation: float 6s ease-in-out infinite;
}

.circle-2 {
  width: 200px;
  height: 200px;
  bottom: -50px;
  left: -50px;
  animation: float 8s ease-in-out infinite;
}

.circle-3 {
  width: 150px;
  height: 150px;
  top: 40%;
  right: -30px;
  animation: float 7s ease-in-out infinite;
}

@keyframes float {
  0% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-20px) rotate(5deg); }
  100% { transform: translateY(0) rotate(0deg); }
}

.login-header {
  text-align: center;
  margin-bottom: 40px;
  position: relative;
  z-index: 1;
  padding-top: 20px;
}

.logo-wrapper {
  width: 120px;
  height: 120px;
  margin: 0 auto 24px;
  background: #fff;
  border-radius: 24px;
  padding: 16px;
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.08);
  display: flex;
  align-items: center;
  justify-content: center;
}

.school-logo {
  width: 100%;
  height: 100%;
  object-fit: contain;
}

.title {
  font-size: 24px;
  color: #333;
  margin: 0 0 8px;
  font-weight: 600;
}

.subtitle {
  font-size: 16px;
  color: #666;
  margin: 0;
}

.login-card {
  width: 100%;
  max-width: 400px;
  background: white;
  border-radius: 20px;
  padding: 30px 20px;
  box-shadow: 0 4px 30px rgba(0, 0, 0, 0.05);
  position: relative;
  z-index: 1;
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.3);
}

:deep(.el-tabs__nav-wrap::after) {
  display: none;
}

:deep(.el-tabs__active-bar) {
  height: 3px;
  border-radius: 3px;
}

:deep(.el-tabs__item) {
  font-size: 16px;
  color: #606266;
}

:deep(.el-tabs__item.is-active) {
  font-weight: 600;
  color: #409EFF;
}

 :deep(.el-input__wrapper) {
  background: #f5f7fa;
  border: none;
  border-radius: 12px;
  padding: 12px;
  box-shadow: none;
  transition: all 0.3s ease;
}

.custom-input :deep(.el-input__wrapper:hover),
.custom-input :deep(.el-input__wrapper.is-focus) {
  background: #fff;
  box-shadow: 0 0 0 1px #409EFF;
}

.submit-btn {
  width: 100%;
  margin-top: 30px;
  height: 44px;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
  background: linear-gradient(45deg, #409EFF, #36D1DC);
  border: none;
  transition: transform 0.3s ease;
}

.submit-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
}

.login-footer {
  margin-top: 30px;
  position: relative;
  z-index: 1;
}

.footer-btn {
  color: #909399;
  font-size: 14px;
  transition: color 0.3s ease;
  padding: 0;
}

.footer-btn:hover {
  color: #409EFF;
}

/* 适配 iPhone 安全区域 */
@supports (padding-bottom: env(safe-area-inset-bottom)) {
  .mobile-login {
    padding-bottom: calc(20px + env(safe-area-inset-bottom));
  }
}

/* 登录方式标签页样式优化 */
:deep(.el-tabs__nav) {
  width: 100%;
  display: flex;
}

:deep(.el-tabs__item) {
  flex: 1;
  text-align: center;
  font-size: 14px;
  padding: 0 10px;
}

/* 验证码输入框组样式 */
.code-input {
  display: flex;
  gap: 8px;
  align-items: stretch;
}

.code-input .el-input {
  flex: 1;
}

.code-btn {
  width: 100px;
  padding: 0;
  font-size: 12px;
  border-radius: 8px;
  height: auto;
  margin: 0;
}

.code-input :deep(.el-input__wrapper) {
  height: 100%;
}

/* 二维码容器样式 */
.qrcode-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px 0;
}

.qrcode-wrapper {
  width: 200px;
  height: 200px;
  padding: 10px;
  background: white;
  border-radius: 12px;
  box-shadow: var(--shadow-sm);
  margin-bottom: 16px;
  transition: transform 0.3s ease;
}

.qrcode-wrapper:hover {
  transform: scale(1.02);
  box-shadow: var(--shadow-md);
}

.qrcode {
  width: 100%;
  height: 100%;
  object-fit: contain;
}

.qrcode-tip {
  color: var(--text-secondary);
  font-size: 14px;
  margin: 0;
}

/* 移动端优化 */
@media screen and (max-width: 480px) {
  .logo-wrapper {
    width: 100px;
    height: 100px;
    padding: 14px;
  }
  
  .title {
    font-size: 20px;
  }
  
  .subtitle {
    font-size: 14px;
  }
  
  .qrcode-wrapper {
    width: 180px;
    height: 180px;
  }
  
  :deep(.el-tabs__item) {
    font-size: 13px;
  }
  
  .code-btn {
    width: 90px;
    font-size: 11px;
  }
}

.test-account {
  margin-top: 16px;
  text-align: center;
}

.test-btn {
  color: #909399;
  font-size: 14px;
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.test-btn:hover {
  color: #409EFF;
}

.test-btn .el-icon {
  font-size: 16px;
}
</style>