<template>
  <div class="login-container">
    <div class="login-content">
      <!-- 左侧介绍区域 -->
      <div class="login-left">
        <div class="image-carousel">
          <transition-group name="fade-slide">
            <img v-if="currentImage === 0" 
                 :key="0"
                 src="@/imgs/相思湖.jpg" 
                 alt="相思湖" 
                 class="carousel-image" />
            <img v-if="currentImage === 1" 
                 :key="1"
                 src="@/imgs/图书馆.jpg" 
                 alt="图书馆" 
                 class="carousel-image" />
          </transition-group>
        </div>
        <h2>智慧食堂管理系统</h2>
        <div class="slogan-carousel">
          <transition-group name="fade-slide">
            <div v-if="currentSlogan === 0" :key="0" class="slogan-item">智能化管理</div>
            <div v-if="currentSlogan === 1" :key="1" class="slogan-item">数字化运营</div>
            <div v-if="currentSlogan === 2" :key="2" class="slogan-item">便捷化服务</div>
            <div v-if="currentSlogan === 3" :key="3" class="slogan-item">人性化体验</div>
          </transition-group>
        </div>
        <p class="intro-primary">为高校食堂提供智能化、数字化的管理解决方案</p>
        <p class="intro-secondary">提升管理效率，优化用餐体验</p>
        <div class="feature-list">
          <div class="feature-item">
            <i class="feature-icon">📱</i>
            <span>移动支付</span>
          </div>
          <div class="feature-item">
            <i class="feature-icon">📊</i>
            <span>数据分析</span>
          </div>
          <div class="feature-item">
            <i class="feature-icon">🏃</i>
            <span>实时监控</span>
          </div>
          <div class="feature-item">
            <i class="feature-icon">💡</i>
            <span>智能预测</span>
          </div>
        </div>
      </div>
      
      <!-- 右侧登录框 -->
      <div class="login-box">
        <div class="login-header">
          <div class="logo-wrapper">
            <img src="https://th.bing.com/th/id/OIP.ARBeb4kYTCd8Zi8zzZd3UQAAAA?rs=1&pid=ImgDetMain" 
                 alt="GUET Logo" 
                 class="logo" />
          </div>
          <h1 class="title">桂林电子科技大学</h1>
          <h2 class="subtitle">智慧食堂管理系统</h2>
        </div>
        
        <div v-if="isRegistering">
          <div class="register-header">
            <h3>注册新账号</h3>
            <el-button link @click="isRegistering = false">返回登录</el-button>
          </div>
          <div class="register-wrapper">
            <!-- 注册方式选择 -->
            <el-tabs v-model="registerTab" class="register-tabs">
              <el-tab-pane label="手机号注册" name="phone">
                <el-form
                  ref="registerFormRef"
                  :model="registerForm"
                  :rules="registerRules"
                  label-width="0"
                  class="register-form">
                  <el-form-item prop="username">
                    <el-input
                      v-model="registerForm.username"
                      placeholder="请输入工号"
                      :prefix-icon="User"
                      class="custom-input"
                    />
                  </el-form-item>
                  <el-form-item prop="realName">
                    <el-input
                      v-model="registerForm.realName"
                      placeholder="请输入真实姓名"
                      :prefix-icon="User"
                      class="custom-input"
                    />
                  </el-form-item>
                  <el-form-item prop="password">
                    <el-input
                      v-model="registerForm.password"
                      type="password"
                      placeholder="请输入密码"
                      :prefix-icon="Lock"
                      show-password
                      class="custom-input"
                    />
                  </el-form-item>
                  <el-form-item prop="confirmPassword">
                    <el-input
                      v-model="registerForm.confirmPassword"
                      type="password"
                      placeholder="请确认密码"
                      :prefix-icon="Lock"
                      show-password
                      class="custom-input"
                    />
                  </el-form-item>
                  <el-form-item prop="phone">
                    <el-input
                      v-model="registerForm.phone"
                      placeholder="请输入手机号"
                      :prefix-icon="Iphone"
                      class="custom-input"
                    />
                  </el-form-item>
                  <el-form-item prop="code" class="verify-code-item">
                    <div class="code-input-wrapper">
                      <el-input
                        v-model="registerForm.code"
                        placeholder="请输入验证码"
                        :prefix-icon="Message"
                        class="custom-input code-input-field"
                      />
                      <el-button
                        type="primary"
                        class="code-button"
                        :disabled="!!registerCountdown"
                        @click="sendRegisterCode"
                      >
                        {{ registerCountdown ? `${registerCountdown}s后重新获取` : '获取验证码' }}
                      </el-button>
                    </div>
                  </el-form-item>
                  <el-form-item class="register-button-item">
                    <el-button 
                      type="primary" 
                      class="login-button register-submit-btn"
                      :loading="registerLoading"
                      @click="handleRegister">
                      注册
                    </el-button>
                  </el-form-item>
                </el-form>
              </el-tab-pane>

              <el-tab-pane label="邮箱注册" name="email">
                <el-form
                  ref="emailRegisterFormRef"
                  :model="emailRegisterForm"
                  :rules="emailRegisterRules"
                  label-width="0"
                  class="register-form">
                  <el-form-item prop="username">
                    <el-input
                      v-model="emailRegisterForm.username"
                      placeholder="请输入工号"
                      :prefix-icon="User"
                      class="custom-input"
                    />
                  </el-form-item>
                  <el-form-item prop="realName">
                    <el-input
                      v-model="emailRegisterForm.realName"
                      placeholder="请输入真实姓名"
                      :prefix-icon="User"
                      class="custom-input"
                    />
                  </el-form-item>
                  <el-form-item prop="nickname">
                    <el-input
                      v-model="emailRegisterForm.nickname"
                      placeholder="请输入昵称（可选）"
                      :prefix-icon="User"
                      class="custom-input"
                    />
                  </el-form-item>
                  <el-form-item prop="password">
                    <el-input
                      v-model="emailRegisterForm.password"
                      type="password"
                      placeholder="请输入密码"
                      :prefix-icon="Lock"
                      show-password
                      class="custom-input"
                    />
                  </el-form-item>
                  <el-form-item prop="confirmPassword">
                    <el-input
                      v-model="emailRegisterForm.confirmPassword"
                      type="password"
                      placeholder="请确认密码"
                      :prefix-icon="Lock"
                      show-password
                      class="custom-input"
                    />
                  </el-form-item>
                  <el-form-item prop="email">
                    <el-input
                      v-model="emailRegisterForm.email"
                      placeholder="请输入邮箱地址"
                      :prefix-icon="Message"
                      class="custom-input"
                    />
                  </el-form-item>
                  <el-form-item prop="code" class="verify-code-item">
                    <div class="code-input-wrapper">
                      <el-input
                        v-model="emailRegisterForm.code"
                        placeholder="请输入验证码"
                        :prefix-icon="Lock"
                        class="custom-input code-input-field"
                      />
                      <el-button
                        type="primary"
                        class="code-button"
                        :disabled="!!emailRegisterCountdown"
                        @click="sendEmailRegisterCode"
                      >
                        {{ emailRegisterCountdown ? `${emailRegisterCountdown}s后重新获取` : '获取验证码' }}
                      </el-button>
                    </div>
                  </el-form-item>
                  <el-form-item class="register-button-item">
                    <el-button 
                      type="primary" 
                      class="login-button register-submit-btn"
                      :loading="emailRegisterLoading"
                      @click="handleEmailRegister">
                      注册
                    </el-button>
                  </el-form-item>
                </el-form>
              </el-tab-pane>
            </el-tabs>
          </div>
        </div>
        
        <el-tabs v-else v-model="activeTab" class="login-tabs" @tab-click="handleTabChange">
          <el-tab-pane label="账号密码登录" name="account">
            <transition name="fade-transform" mode="out-in">
              <div v-if="!isRegistering" key="login">
                <el-form 
                  ref="accountFormRef"
                  :model="accountForm"
                  :rules="accountRules"
                  class="login-form">
                  <el-form-item prop="username">
                    <el-input 
                      v-model="accountForm.username"
                      placeholder="请输入工号"
                      :prefix-icon="User"
                      class="custom-input"
                      @input="validateUsername"
                      aria-label="学号输入框"
                      aria-required="true"
                      role="textbox" />
                  </el-form-item>
                  <el-form-item prop="password">
                    <el-input 
                      v-model="accountForm.password"
                      type="password"
                      placeholder="请输入密码"
                      :prefix-icon="Lock"
                      show-password
                      class="custom-input"
                      @input="validatePassword"
                      aria-label="密码输入框"
                      aria-required="true"
                      role="textbox" />
                  </el-form-item>
                  <div class="form-options">
                    <el-checkbox v-model="rememberMe">记住我</el-checkbox>
                    <el-button link type="primary" @click="forgotPassword">忘记密码？</el-button>
                  </div>
            
                  <div class="form-actions">
                    <el-button 
                      type="primary" 
                      class="login-button"
                      :loading="loading"
                      @click="handleAccountLogin">
                      登录
                    </el-button>
                    <div class="form-divider">或</div>
                    <el-button 
                      class="register-button"
                      @click="showRegisterForm">
                      注册账号
                    </el-button>
                  </div>
                </el-form>
              </div>
            </transition>
          </el-tab-pane>
          
          <el-tab-pane label="手机号登录" name="phone">
            <transition name="fade-transform" mode="out-in">
              <el-form 
                ref="phoneFormRef"
                :model="phoneForm"
                :rules="phoneRules"
                class="login-form">
                <el-form-item prop="phone">
                  <el-input 
                    v-model="phoneForm.phone"
                    placeholder="请输入手机号"
                    :prefix-icon="Iphone"
                    class="custom-input"
                    @focus="handlePhoneFocus" />
                </el-form-item>
                <el-form-item prop="code">
                  <div class="code-input">
                    <el-input 
                      v-model="phoneForm.code"
                      placeholder="请输入验证码"
                      :prefix-icon="Message"
                      class="custom-input" />
                    <el-button 
                      type="primary" 
                      class="code-button"
                      :disabled="!!countdown"
                      @click="sendCode">
                      {{ countdown ? `${countdown}s后重新获取` : '获取验证码' }}
                    </el-button>
                  </div>
                </el-form-item>
                <el-form-item>
                  <el-button 
                    type="primary" 
                    class="login-button"
                    :loading="loading"
                    @click="handlePhoneLogin">
                    登录
                  </el-button>
                </el-form-item>
              </el-form>
            </transition>
          </el-tab-pane>

          <el-tab-pane label="邮箱登录" name="email">
            <transition name="fade-transform" mode="out-in">
              <el-form 
                ref="emailFormRef"
                :model="emailForm"
                :rules="emailRules"
                class="login-form">
                <el-form-item prop="email">
                  <el-input 
                    v-model="emailForm.email"
                    placeholder="请输入邮箱地址"
                    :prefix-icon="Message"
                    class="custom-input" />
                </el-form-item>
                <el-form-item prop="code">
                  <div class="code-input">
                    <el-input 
                      v-model="emailForm.code"
                      placeholder="请输入验证码"
                      :prefix-icon="Lock"
                      class="custom-input" />
                    <el-button 
                      type="primary" 
                      class="code-button"
                      :disabled="!!emailCountdown"
                      @click="sendEmailCodeFn">
                      {{ emailCountdown ? `${emailCountdown}s后重新获取` : '获取验证码' }}
                    </el-button>
                  </div>
                </el-form-item>
                <el-form-item>
                  <el-button 
                    type="primary" 
                    class="login-button"
                    :loading="loading"
                    @click="handleEmailLogin">
                    登录
                  </el-button>
                </el-form-item>
              </el-form>
            </transition>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>
    
    <!-- 页脚 -->
    <div class="login-footer">
      <p class="copyright">Copyright © {{ new Date().getFullYear() }} 桂林电子科技大学</p>
      <div class="footer-links">
        <el-button link type="primary" @click="showPrivacyPolicy">隐私政策</el-button>
        <el-divider direction="vertical" />
        <el-button link type="primary" @click="showUserAgreement">用户协议</el-button>
        <el-divider direction="vertical" />
        <el-button link type="primary" @click="showHelp">帮助中心</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { User, Lock, Iphone, Message } from '@element-plus/icons-vue'
import { login, loginWithCode, register, emailLogin, sendEmailCode, emailRegister } from '@/api/common/auth'
import { sendLoginVerifyCode, sendRegisterVerifyCode } from '@/api/common/phone'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const activeTab = ref('account')
const loading = ref(false)
const countdown = ref(0)
const rememberMe = ref(false)
const isRegistering = ref(false)

// 添加轮播逻辑
const currentSlogan = ref(0)
const currentImage = ref(0)

// 定时器变量
let carouselTimer = null
let imageTimer = null
let countdownTimer = null // 登录验证码倒计时定时器
let registerCountdownTimer = null // 注册验证码倒计时定时器
let emailCountdownTimer = null // 邮箱验证码倒计时定时器
let emailRegisterCountdownTimer = null // 邮箱注册验证码倒计时定时器

// 账号密码登录表单
const accountFormRef = ref(null)
const accountForm = ref({
  username: '',
  password: ''
})
const accountRules = {
  username: [
    { required: true, message: '请输入工号', trigger: 'blur' },
    { pattern: /^\d{10}$/, message: '请输入10位数字学号', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6个字符', trigger: 'blur' }
  ]
}

// 手机号登录表单
const phoneFormRef = ref(null)
const phoneForm = ref({
  phone: '',
  code: ''
})
const phoneRules = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { len: 6, message: '验证码长度应为6位', trigger: 'blur' }
  ]
}

// 邮箱登录表单
const emailFormRef = ref(null)
const emailForm = ref({
  email: '',
  code: ''
})
const emailRules = {
  email: [
    { required: true, message: '请输入邮箱地址', trigger: 'blur' },
    { type: 'email', message: '请输入有效的邮箱地址', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { len: 6, message: '验证码长度应为6位', trigger: 'blur' }
  ]
}

// 添加邮箱验证码倒计时
const emailCountdown = ref(0)

// 发送邮箱验证码
const sendEmailCodeFn = async () => {
  if (!emailForm.value.email) {
    ElMessage.warning('请先输入邮箱地址')
    return
  }
  
  if (!/^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/.test(emailForm.value.email)) {
    ElMessage.warning('请输入正确的邮箱地址')
    return
  }
  
  try {
    const { code, message } = await sendEmailCode(emailForm.value.email)
    if (code === 200) {
      ElMessage.success('验证码已发送，请查看邮箱')
      // 开始倒计时
      emailCountdown.value = 60
      
      // 清理之前的定时器
      if (emailCountdownTimer) {
        clearInterval(emailCountdownTimer)
      }
      
      emailCountdownTimer = setInterval(() => {
        emailCountdown.value--
        if (emailCountdown.value <= 0) {
          clearInterval(emailCountdownTimer)
          emailCountdownTimer = null
          emailCountdown.value = 0
        }
      }, 1000)
    }
  } catch (error) {
    console.error('发送邮箱验证码失败:', error)
    ElMessage.error('发送邮箱验证码失败')
  }
}

// 邮箱登录
const handleEmailLogin = async () => {
  if (!emailFormRef.value) return
  
  try {
    await emailFormRef.value.validate()
    loading.value = true
    
    const { code, data } = await emailLogin({
      email: emailForm.value.email,
      code: emailForm.value.code,
      userType: 'admin'
    })
    
    if (code === 200) {
      // 保存登录状态到localStorage和Pinia store
      localStorage.setItem('token', data.token)
      localStorage.setItem('user', JSON.stringify(data.userInfo))
      
      // 同步到Pinia store
      userStore.setToken(data.token)
      userStore.setUserInfo(data.userInfo)
      
      ElMessage.success('登录成功')
      router.push('/admin/menus')
    }
  } catch (error) {
    console.error('邮箱登录失败:', error)
    ElMessage.error(error.message || '邮箱登录失败')
  } finally {
    loading.value = false
  }
}

// 账号密码登录
const handleAccountLogin = async () => {
  if (!accountFormRef.value) return
  
  try {
    await accountFormRef.value.validate()
    loading.value = true
    
  
    
    // 原有的登录逻辑
    const { code, data } = await login({
      username: accountForm.value.username,
      password: accountForm.value.password,
      userType: 'admin'
    })
    
    if (code === 200) {
      // 保存登录状态到localStorage和Pinia store
      localStorage.setItem('token', data.token)
      localStorage.setItem('user', JSON.stringify(data.userInfo))
      
      // 同步到Pinia store
      userStore.setToken(data.token)
      userStore.setUserInfo(data.userInfo)
      
      if (rememberMe.value) {
        localStorage.setItem('rememberedUsername', accountForm.value.username)
      } else {
        localStorage.removeItem('rememberedUsername')
      }
      
      ElMessage.success('登录成功')
      // 确保在状态更新后再跳转
      await nextTick()
      // 使用 replace 而不是 push，并强制刷新
      await router.replace('/admin/menus')
    }
  } catch (error) {
    console.error('登录失败:', error)
    ElMessage.error(error.message || '登录失败')
  } finally {
    loading.value = false
  }
}

// 发送验证码
const sendCode = async () => {
  if (!phoneForm.value.phone) {
    ElMessage.warning('请先输入手机号')
    return
  }
  
  if (!/^1[3-9]\d{9}$/.test(phoneForm.value.phone)) {
    ElMessage.warning('请输入正确的手机号')
    return
  }
  
  try {
    const { code, message } = await sendLoginVerifyCode(phoneForm.value.phone)
    if (code === 200) {
      ElMessage.success(message)
      // 开始倒计时
      countdown.value = 60
      
      // 清理之前的定时器
      if (countdownTimer) {
        clearInterval(countdownTimer)
      }
      
      countdownTimer = setInterval(() => {
        countdown.value--
        if (countdown.value <= 0) {
          clearInterval(countdownTimer)
          countdownTimer = null
          countdown.value = 0 // 确保不会变成负数
        }
      }, 1000)
    }
  } catch (error) {
    console.error('发送验证码失败:', error)
    ElMessage.error('发送验证码失败')
  }
}

// 手机号登录
const handlePhoneLogin = async () => {
  if (!phoneFormRef.value) return
  
  try {
    await phoneFormRef.value.validate()
    loading.value = true
    
    const { code, data } = await loginWithCode({
      phone: phoneForm.value.phone,
      code: phoneForm.value.code,
      userType: 'admin'
    })
    
    if (code === 200) {
      // 保存登录状态到localStorage和Pinia store
      localStorage.setItem('token', data.token)
      localStorage.setItem('user', JSON.stringify(data.userInfo))
      
      // 同步到Pinia store
      userStore.setToken(data.token)
      userStore.setUserInfo(data.userInfo)
      
      ElMessage.success('登录成功')
      router.push('/admin/dishes')
    }
  } catch (error) {
    console.error('登录失败:', error)
    ElMessage.error(error.message || '登录失败')
  } finally {
    loading.value = false
  }
}

// 监听标签页切换
const handleTabChange = (tab) => {
  // 标签页切换处理（微信相关逻辑已删除）
}

// 忘记密码
const forgotPassword = () => {
  ElMessageBox.alert(
    '请联系系统管理员重置密码',
    '忘记密码',
    {
      confirmButtonText: '确定',
      type: 'info'
    }
  )
}

// 显示隐私政策
const showPrivacyPolicy = () => {
  ElMessageBox.alert(
    '这里是隐私政策内容...',
    '隐私政策',
    {
      confirmButtonText: '我已阅读并同意'
    }
  )
}

// 显示用户协议
const showUserAgreement = () => {
  ElMessage.alert(
    '这里是用户协议内容...',
    '用户协议',
    {
      confirmButtonText: '我已阅读并同意'
    }
  )
}

// 显示帮助中心
const showHelp = () => {
  ElMessageBox.alert(
    '如需帮助，请联系系统管理员',
    '帮助中心',
    {
      confirmButtonText: '确定'
    }
  )
}

// 显示注册表单
const showRegisterForm = () => {
  isRegistering.value = true
  // 重置注册表单
  registerForm.value = {
    username: '',
    realName: '',
    password: '',
    confirmPassword: '',
    phone: '',
    code: ''
  }
  // 重置邮箱注册表单
  emailRegisterForm.value = {
    username: '',
    realName: '',
    nickname: '',
    password: '',
    confirmPassword: '',
    email: '',
    code: ''
  }
  // 重置注册选项卡
  registerTab.value = 'phone'
  // 下一个 tick 后重置表单的校验结果
  nextTick(() => {
    registerFormRef.value?.resetFields()
    emailRegisterFormRef.value?.resetFields()
  })
}

// 注册账号
const registerFormRef = ref(null)
const registerForm = ref({
  username: '',
  password: '',
  confirmPassword: '',
  phone: '',
  code: '',
  realName:''
})
const registerRules = {
  username: [
    { required: true, message: '请输入工号', trigger: 'blur' },
    { pattern: /^\d{10}$/, message: '请输入10位数字学号', trigger: 'blur' }
  ],
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' },
    { min: 2, max: 20, message: '姓名长度在2到20个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6个字符', trigger: 'blur' }
  ],
  confirmPassword: [ 
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: (rule, value) => {
      if (value !== registerForm.value.password) {
        return Promise.reject('两次输入的密码不一致')
      }
      return Promise.resolve()
    }, trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { len: 6, message: '验证码长度应为6位', trigger: 'blur' }
  ]
}
const registerCountdown = ref(0)
const registerLoading = ref(false)

// 注册选项卡
const registerTab = ref('phone')

// 邮箱注册表单
const emailRegisterFormRef = ref(null)
const emailRegisterForm = ref({
  username: '',
  realName: '',
  nickname: '',
  password: '',
  confirmPassword: '',
  email: '',
  code: ''
})
const emailRegisterRules = {
  username: [
    { required: true, message: '请输入工号', trigger: 'blur' },
    { pattern: /^\d{10}$/, message: '请输入10位数字学号', trigger: 'blur' }
  ],
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' },
    { min: 2, max: 20, message: '姓名长度在2到20个字符', trigger: 'blur' }
  ],
  nickname: [
    { min: 2, max: 20, message: '昵称长度在2到20个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6个字符', trigger: 'blur' }
  ],
  confirmPassword: [ 
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: (rule, value) => {
      if (value !== emailRegisterForm.value.password) {
        return Promise.reject('两次输入的密码不一致')
      }
      return Promise.resolve()
    }, trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱地址', trigger: 'blur' },
    { type: 'email', message: '请输入有效的邮箱地址', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { len: 6, message: '验证码长度应为6位', trigger: 'blur' }
  ]
}
const emailRegisterCountdown = ref(0)
const emailRegisterLoading = ref(false)

const sendRegisterCode = async () => {
  if (!registerForm.value.phone) {
    ElMessage.warning('请先输入手机号')
    return
  }
  
  if (!/^1[3-9]\d{9}$/.test(registerForm.value.phone)) {
    ElMessage.warning('请输入正确的手机号')
    return
  }
  
  try {
    // 先调用API，成功后再开始倒计时
    const { code, message } = await sendRegisterVerifyCode(registerForm.value.phone)
    
    if (code === 200) {
      ElMessage({
        message: '验证码已发送，请查看后端控制台日志',
        type: 'success'
      })
      
      // API调用成功后开始倒计时
      registerCountdown.value = 60 // 改回60秒正常倒计时
      
      // 清理之前的定时器
      if (registerCountdownTimer) {
        clearInterval(registerCountdownTimer)
      }
      
      registerCountdownTimer = setInterval(() => {
        registerCountdown.value--
        if (registerCountdown.value <= 0) {
          clearInterval(registerCountdownTimer)
          registerCountdownTimer = null
          registerCountdown.value = 0 // 确保不会变成负数
        }
      }, 1000)
    } else {
      ElMessage.error(message || '发送验证码失败')
    }
  } catch (error) {
    console.error('发送验证码失败:', error)
    ElMessage.error('发送验证码失败，请检查后端服务是否在8080端口启动')
  }
}

const handleRegister = async () => {
  if (!registerFormRef.value) return
  
  try {
    await registerFormRef.value.validate()
    registerLoading.value = true
    
    // 调用注册API
    const { code, message, data } = await register({
      username: registerForm.value.username,
      realName: registerForm.value.realName,
      password: registerForm.value.password,
      phone: registerForm.value.phone,
      code: registerForm.value.code
    })
    
    if (code === 200) {
      ElMessage.success(message)
      isRegistering.value = false
      
      // 自动填充登录表单
      activeTab.value = 'account'
      accountForm.value.username = data.username
      accountForm.value.password = ''
    } else {
      ElMessage.error(message || '注册失败')
    }
  } catch (error) {
    console.error('注册失败:', error)
    ElMessage.error(error.message || '注册失败')
  } finally {
    registerLoading.value = false
  }
}

// 发送邮箱注册验证码
const sendEmailRegisterCode = async () => {
  if (!emailRegisterForm.value.email) {
    ElMessage.warning('请先输入邮箱地址')
    return
  }
  
  if (!/^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/.test(emailRegisterForm.value.email)) {
    ElMessage.warning('请输入正确的邮箱地址')
    return
  }
  
  try {
    const { code, message } = await sendEmailCode(emailRegisterForm.value.email)
    if (code === 200) {
      ElMessage.success('验证码已发送，请查看邮箱')
      // 开始倒计时
      emailRegisterCountdown.value = 60
      
      // 清理之前的定时器
      if (emailRegisterCountdownTimer) {
        clearInterval(emailRegisterCountdownTimer)
      }
      
      emailRegisterCountdownTimer = setInterval(() => {
        emailRegisterCountdown.value--
        if (emailRegisterCountdown.value <= 0) {
          clearInterval(emailRegisterCountdownTimer)
          emailRegisterCountdownTimer = null
          emailRegisterCountdown.value = 0
        }
      }, 1000)
    }
  } catch (error) {
    console.error('发送邮箱验证码失败:', error)
    ElMessage.error('发送邮箱验证码失败')
  }
}

// 邮箱注册
const handleEmailRegister = async () => {
  if (!emailRegisterFormRef.value) return
  
  try {
    await emailRegisterFormRef.value.validate()
    emailRegisterLoading.value = true
    
    // 调用邮箱注册API
    const { code, message, data } = await emailRegister({
      username: emailRegisterForm.value.username,
      realName: emailRegisterForm.value.realName,
      nickname: emailRegisterForm.value.nickname,
      password: emailRegisterForm.value.password,
      email: emailRegisterForm.value.email,
      code: emailRegisterForm.value.code
    })
    
    if (code === 200) {
      ElMessage.success(message)
      isRegistering.value = false
      
      // 自动填充登录表单
      activeTab.value = 'account'
      accountForm.value.username = data.username
      accountForm.value.password = ''
    } else {
      ElMessage.error(message || '邮箱注册失败')
    }
  } catch (error) {
    console.error('邮箱注册失败:', error)
    ElMessage.error(error.message || '邮箱注册失败')
  } finally {
    emailRegisterLoading.value = false
  }
}

// 手机号输入框聚焦处理
const handlePhoneFocus = () => {
  if (window.innerWidth < 768) {
    setTimeout(() => {
      window.scrollTo({
        top: document.documentElement.scrollHeight,
        behavior: 'smooth'
      })
    }, 300)
  }
}

// 在 script 部分添加验证函数
const validateUsername = (value) => {
  if (accountFormRef.value) {
    accountFormRef.value.validateField('username')
  }
}

const validatePassword = (value) => {
  if (accountFormRef.value) {
    accountFormRef.value.validateField('password')
  }
}

// 在 script 部分添加测试按钮的逻辑
const isDev = ref(process.env.NODE_ENV === 'development')

onMounted(() => {
  // 重置倒计时，确保按钮可点击
  registerCountdown.value = 0;
  countdown.value = 0;
  
  // 检查是否有记住的用户名
  const rememberedUsername = localStorage.getItem('rememberedUsername')
  if (rememberedUsername) {
    accountForm.value.username = rememberedUsername
    rememberMe.value = true
  }
  
  // 启动轮播
  carouselTimer = setInterval(() => {
    currentSlogan.value = (currentSlogan.value + 1) % 4
  }, 3000)

  // 添加图片轮播逻辑
  imageTimer = setInterval(() => {
    currentImage.value = (currentImage.value + 1) % 2
  }, 5000)
})

onUnmounted(() => {
  // 清理所有定时器
  if (carouselTimer) {
    clearInterval(carouselTimer)
    carouselTimer = null
  }
  
  if (imageTimer) {
    clearInterval(imageTimer)
    imageTimer = null
  }
  
  if (countdownTimer) {
    clearInterval(countdownTimer)
    countdownTimer = null
  }
  
  if (registerCountdownTimer) {
    clearInterval(registerCountdownTimer)
    registerCountdownTimer = null
  }
  
  if (emailCountdownTimer) {
    clearInterval(emailCountdownTimer)
    emailCountdownTimer = null
  }
  
  if (emailRegisterCountdownTimer) {
    clearInterval(emailRegisterCountdownTimer)
    emailRegisterCountdownTimer = null
  }
})

// 在script部分添加重置函数
const resetRegisterCountdown = () => {
  // 清理定时器
  if (registerCountdownTimer) {
    clearInterval(registerCountdownTimer)
    registerCountdownTimer = null
  }
  registerCountdown.value = 0
  ElMessage.info('计时器已重置，现在可以重新获取验证码')
}
</script>

<style scoped>
/* 重置样式 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body {
  height: 100%;
  overflow: hidden;
}

.login-container {
  min-height: 100vh;
  width: 100vw;
  display: flex;
  justify-content: center;
  align-items: center;
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  overflow: auto;
  padding: 0;
  background-image: url('https://static-data.eol.cn/upload/school/201919/1552983424_8414_thumb.jpg');
  background-size: contain;  /* 改为 contain 确保图片完整显示 */
  background-position: center;
  background-repeat: no-repeat;
  background-color: #f0f2f5;  /* 添加背景色填充空白区域 */
  animation: fadeIn 1s ease-out;
}

.login-container::before {
  content: '';
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, 
    rgba(30, 60, 114, 0.65) 0%, 
    rgba(42, 82, 152, 0.65) 100%
  );
  backdrop-filter: blur(6px);
  z-index: 0;
  animation: fadeIn 1.5s ease-out;
}

.login-content {
  position: relative;
  z-index: 1;
  width: 1000px;
  height: auto;
  min-height: 600px;
  margin: 20px auto;
  display: flex;
  flex-direction: row;
  gap: 0;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  padding: 0;
  transition: all 0.3s ease;
}

.login-left {
  flex: 2;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  padding: 40px;
  background: #f5f7fa;
  border-radius: 8px 0 0 8px;
  position: relative;
}

.login-left img {
  width: 100%;
  max-width: 100%;
  height: 280px;
  margin-bottom: 20px;
  object-fit: cover;
  border-radius: 4px;
}

.logo-wrapper {
  width: 50px;
  height: 50px;
  margin: 0 auto 10px;
}

.title {
  font-size: 20px;
  margin: 0 0 4px;
}

.subtitle {
  font-size: 14px;
  margin-bottom: 20px;
}

.slogan-carousel {
  width: 100%;
  height: 32px;
  margin: 10px 0;
  position: relative;
  overflow: hidden;
}

.slogan-item {
  position: absolute;
  width: 100%;
  text-align: center;
  font-size: 20px;
  font-weight: 600;
  color: #1e3c72;
  background: linear-gradient(135deg, #1e3c72 0%, #2a5298 50%, #4776E6 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  animation: slideInRight 0.5s ease-out;
}

.intro-primary {
  font-size: clamp(14px, 1.2vw, 16px);
  color: #445577;
  text-align: center;
  line-height: 1.8;
  margin: 15px 0 10px;
  max-width: 85%;
  letter-spacing: 0.3px;
  font-weight: 500;
}

.intro-secondary {
  font-size: clamp(13px, 1.1vw, 15px);
  color: #5d6d8f;
  text-align: center;
  line-height: 1.8;
  margin-bottom: 20px;
  max-width: 80%;
  letter-spacing: 0.3px;
}

.feature-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
  margin-top: 15px;
  width: 100%;
  max-width: 360px;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 15px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  backdrop-filter: blur(8px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  transition: all 0.3s ease;
}

.feature-item:hover {
  transform: translateY(-2px);
  background: rgba(255, 255, 255, 0.2);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.feature-icon {
  font-size: 20px;
  line-height: 1;
}

.feature-item span {
  font-size: 15px;
  color: #1e3c72;
  font-weight: 500;
}

/* 轮播动画 */
.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: all 0.5s ease;
}

.fade-slide-enter-from {
  opacity: 0;
  transform: translateX(30px);
}

.fade-slide-leave-to {
  opacity: 0;
  transform: translateX(-30px);
}

@keyframes slideInRight {
  from {
    opacity: 0;
    transform: translateX(30px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

@media (max-width: 768px) {
  .slogan-carousel {
    height: 32px;
    margin: 10px 0;
  }

  .slogan-item {
    font-size: 20px;
  }

  .feature-list {
    gap: 15px;
    margin-top: 15px;
  }

  .feature-item {
    padding: 10px 15px;
  }

  .feature-icon {
    font-size: 18px;
  }

  .feature-item span {
    font-size: 14px;
  }
}

/* 修改登录表单区域样式 */
.el-tabs__content {
  height: 320px;
  position: relative;
  overflow: hidden;
}

.el-tab-pane {
  height: 100%;
  position: relative;
  width: 100%;
}

.login-form {
  height: 100%;
  display: flex;
  flex-direction: column;
  position: relative;
}

.login-form .el-form-item {
  margin-bottom: 16px;
}

.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin: 12px 0;
}

.form-actions {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-top: auto;
  padding-top: 16px;
}

.code-button:disabled {
  cursor: not-allowed;
  opacity: 0.7;
  background-color: #a0cfff;
}

.login-footer {
  position: fixed;
  bottom: clamp(10px, 2vh, 20px);
  left: 0;
  right: 0;
  text-align: center;
  z-index: 10;
  animation: fadeIn 1s ease-out;
}

.copyright {
  color: rgba(255, 255, 255, 0.8);
  margin: 0 0 12px;
  font-size: 14px;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.15);
}

.footer-links {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 8px;
}

.footer-links :deep(.el-button) {
  color: rgba(255, 255, 255, 0.8) !important;
  transition: all 0.3s ease;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.15);
}

.footer-links :deep(.el-button:hover) {
  color: #fff !important;
  transform: translateY(-1px);
}

.footer-links :deep(.el-divider) {
  background-color: rgba(255, 255, 255, 0.3);
}

/* 动画 */
.fade-transform-enter-active,
.fade-transform-leave-active {
  transition: all 0.3s;
}

.fade-transform-enter-from {
  opacity: 0;
  transform: translateX(-20px);
}

.fade-transform-leave-to {
  opacity: 0;
  transform: translateX(20px);
}

@keyframes rotate {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes fadeInLeft {
  from {
    opacity: 0;
    transform: translateX(-30px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

@keyframes fadeInRight {
  from {
    opacity: 0;
    transform: translateX(30px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

@keyframes fadeInDown {
  from {
    opacity: 0;
    transform: translateY(-20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes bounceIn {
  0% {
    opacity: 0;
    transform: scale(0.3);
  }
  50% {
    opacity: 0.9;
    transform: scale(1.1);
  }
  80% {
    opacity: 1;
    transform: scale(0.89);
  }
  100% {
    opacity: 1;
    transform: scale(1);
  }
}

/* 响应式布局优化 */
@media (max-width: 1200px) {
  .login-content {
    width: 90%;
  }
}

/* 适配不同高度的屏幕 */
@media (max-height: 700px) {
  .login-container {
    align-items: flex-start;
  }

  .login-content {
    margin: 10px auto;
    min-height: auto;
  }
}

/* 适配超宽屏幕 */
@media (min-width: 1600px) {
  .login-content {
    max-width: 1200px;
  }
}

/* 暗色模式支持 */
@media (prefers-color-scheme: dark) {
  .login-content {
    background: rgba(40, 40, 40, 0.95);
    color: #e0e0e0;
  }

  .login-box {
    background: transparent;
  }

  .custom-input :deep(.el-input__wrapper) {
    background: rgba(255,255,255,0.1);
    box-shadow: 0 2px 8px rgba(0,0,0,0.3);
  }

  .custom-input :deep(.el-input__wrapper:focus-within) {
    box-shadow: 0 0 0 2px rgba(30,60,114,0.3) !important;
  }

  .title {
    color: #a8c7fa;
  }

  .subtitle {
    color: #888;
  }

  .el-tabs__item {
    color: #888 !important;
  }

  .el-tabs__item.is-active {
    color: #a8c7fa !important;
  }

  .el-button:focus {
    outline: 2px solid rgba(30,60,114,0.5);
    outline-offset: 2px;
  }

  .login-button {
    background: linear-gradient(135deg, #2a5298 0%, #1e3c72 100%);
  }

  .register-button {
    border-color: #a8c7fa;
    color: #a8c7fa;
  }

  .register-button:hover {
    background: rgba(168,199,250,0.1);
  }

  .form-divider {
    color: #888;
  }

  .form-divider::before,
  .form-divider::after {
    background: #444;
  }
}

/* 注册对话框样式优化 */
.register-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 16px 20px;
  background: linear-gradient(135deg, rgba(30, 60, 114, 0.05) 0%, rgba(42, 82, 152, 0.05) 100%);
  border-radius: 12px;
  border: 1px solid rgba(30, 60, 114, 0.1);
  box-shadow: 0 2px 8px rgba(30, 60, 114, 0.08);
}

.register-header h3 {
  font-size: 18px;
  color: #1e3c72;
  margin: 0;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 8px;
}

.register-header h3::before {
  content: '👤';
  font-size: 20px;
}

.register-header .el-button {
  color: #666 !important;
  font-size: 13px;
  padding: 6px 12px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.8);
  border: 1px solid rgba(30, 60, 114, 0.2);
  transition: all 0.3s ease;
}

.register-header .el-button:hover {
  color: #1e3c72 !important;
  background: rgba(255, 255, 255, 1);
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(30, 60, 114, 0.15);
}

.register-wrapper {
  animation: slideInUp 0.4s ease-out;
  height: auto;
  max-height: 420px;
  overflow-y: auto;
  padding: 0 4px 8px 4px;
  scrollbar-width: thin;
  scrollbar-color: rgba(30, 60, 114, 0.3) transparent;
  border: 1px solid rgba(30, 60, 114, 0.08);
  border-radius: 12px;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.5) 0%, rgba(248, 250, 252, 0.5) 100%);
  box-shadow: inset 0 1px 3px rgba(30, 60, 114, 0.05);
}

.register-wrapper::-webkit-scrollbar {
  width: 4px;
}

.register-wrapper::-webkit-scrollbar-track {
  background: transparent;
}

.register-wrapper::-webkit-scrollbar-thumb {
  background: rgba(30, 60, 114, 0.3);
  border-radius: 2px;
}

.register-wrapper::-webkit-scrollbar-thumb:hover {
  background: rgba(30, 60, 114, 0.5);
}

.register-form {
  padding: 16px;
}

.register-form .el-form-item {
  margin-bottom: 18px;
  width: 100%;
  position: relative;
}

.register-form .el-form-item::before {
  content: '';
  position: absolute;
  top: 0;
  left: -2px;
  width: 2px;
  height: 100%;
  background: linear-gradient(135deg, #1e3c72 0%, #2a5298 100%);
  border-radius: 1px;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.register-form .el-form-item:focus-within::before {
  opacity: 1;
}

.register-form .custom-input {
  position: relative;
  overflow: hidden;
}

.register-form .custom-input :deep(.el-input__wrapper) {
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.95) 0%, rgba(248, 250, 252, 0.95) 100%);
  border: 2px solid rgba(30, 60, 114, 0.08);
  border-radius: 12px;
  padding: 0px 0px;
  height: 44px !important;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.register-form .custom-input :deep(.el-input__wrapper::before) {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(30, 60, 114, 0.1), transparent);
  transition: left 0.6s ease;
}

.register-form .custom-input :deep(.el-input__wrapper:hover::before) {
  left: 100%;
}

.register-form .custom-input :deep(.el-input__wrapper:hover) {
  transform: translateY(-1px);
  border-color: rgba(30, 60, 114, 0.2);
  box-shadow: 0 4px 12px rgba(30, 60, 114, 0.12);
}

.register-form .custom-input :deep(.el-input__wrapper:focus-within) {
  transform: translateY(-2px);
  border-color: #1e3c72;
  box-shadow: 0 6px 20px rgba(30, 60, 114, 0.2);
  background: linear-gradient(135deg, rgba(255, 255, 255, 1) 0%, rgba(248, 250, 252, 1) 100%);
}

.register-form .custom-input :deep(.el-input__inner) {
  font-size: 14px;
  color: #333;
  font-weight: 500;
}

.register-form .custom-input :deep(.el-input__inner::placeholder) {
  color: #999;
  font-weight: 400;
}

.register-form .custom-input :deep(.el-input__prefix) {
  display: flex;
  align-items: center;
  color: #1e3c72;
  margin-left: 14px;
  margin-right: 6px;
}

.register-form .verify-code-item {
  margin-bottom: 20px;
  position: relative;
}

.register-form .code-input-wrapper {
  display: flex;
  gap: 10px;
  align-items: center;
  width: 100%;
  height: 44px;
}

.register-form .code-input-field {
  flex: 1;
  min-width: 0;
  height: 44px;
}

.register-form .code-input-field :deep(.el-input__wrapper) {
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.95) 0%, rgba(248, 250, 252, 0.95) 100%);
  border: 2px solid rgba(30, 60, 114, 0.08);
  border-radius: 12px;
  padding: 0px 0px;
  height: 44px !important;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.register-form .code-button {
  flex-shrink: 0;
  width: 120px;
  height: 44px !important;
  border-radius: 12px;
  font-size: 13px;
  font-weight: 600;
  background: linear-gradient(135deg, #1e3c72 0%, #2a5298 50%, #4776E6 100%);
  border: none;
  color: white;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0;
}

.register-form .code-button::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  transition: left 0.6s ease;
}

.register-form .code-button:not(:disabled):hover::before {
  left: 100%;
}

.register-form .code-button:not(:disabled):hover {
  transform: translateY(-1px) scale(1.01);
  box-shadow: 0 4px 15px rgba(30, 60, 114, 0.3);
}

.register-form .code-button:disabled {
  background: linear-gradient(135deg, #c0c4cc 0%, #909399 100%);
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

.register-form .code-button:disabled::before {
  display: none;
}

.register-form .reset-timer {
  position: absolute;
  right: 0;
  top: 48px;
  color: #1e3c72;
  font-size: 11px;
  padding: 3px 6px;
  border-radius: 4px;
  background: rgba(30, 60, 114, 0.05);
  border: 1px solid rgba(30, 60, 114, 0.1);
  transition: all 0.3s ease;
}

.register-form .reset-timer:hover {
  color: #fff;
  background: #1e3c72;
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(30, 60, 114, 0.3);
}

.register-form .register-button-item {
  margin-bottom: 0;
  margin-top: 8px;
}

.register-form .register-submit-btn {
  width: 100% !important;
  height: 48px !important;
  font-size: 16px !important;
  font-weight: 600;
  margin-top: 0;
  padding: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 12px;
  background: linear-gradient(135deg, #1e3c72 0%, #2a5298 50%, #4776E6 100%);
  border: none;
  color: white;
  position: relative;
  overflow: hidden;
  transition: all 0.4s ease;
}

.register-form .register-submit-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.3), transparent);
  transition: left 0.8s ease;
}

.register-form .register-submit-btn:hover::before {
  left: 100%;
}

.register-form .register-submit-btn span {
  font-size: 16px !important;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 6px;
}

.register-form .register-submit-btn span::after {
  content: '🚀';
  font-size: 14px;
  transition: transform 0.3s ease;
}

.register-form .register-submit-btn:hover {
  transform: translateY(-2px) scale(1.01);
  box-shadow: 0 8px 25px rgba(30, 60, 114, 0.4);
}

.register-form .register-submit-btn:hover span::after {
  transform: translateX(3px);
}

.register-form .register-submit-btn.is-loading {
  background: linear-gradient(135deg, #4776E6 0%, #1e3c72 100%);
  animation: pulse 1.5s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.02); }
}

@keyframes slideInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 表单验证样式优化 */
.register-form :deep(.el-form-item__error) {
  font-size: 11px;
  color: #f56565;
  background: rgba(245, 101, 101, 0.1);
  padding: 3px 6px;
  border-radius: 4px;
  margin-top: 3px;
  border-left: 2px solid #f56565;
  animation: shake 0.3s ease-in-out;
}

@keyframes shake {
  0%, 100% { transform: translateX(0); }
  25% { transform: translateX(-3px); }
  75% { transform: translateX(3px); }
}

/* 响应式优化 */
@media (max-width: 480px) {
  .register-form .code-input-wrapper {
    flex-direction: column;
    gap: 10px;
  }
  
  .register-form .code-button {
    width: 100%;
  }
  
  .register-form .reset-timer {
    position: static;
    margin-top: 6px;
    align-self: flex-end;
  }
}

@keyframes loadingShimmer {
  0% { transform: translateX(-100%); }
  100% { transform: translateX(100%); }
}

/* 过渡动画样式 */
.fade-transform-enter-active,
.fade-transform-leave-active {
  transition: all 0.3s;
}

.fade-transform-enter-from {
  opacity: 0;
  transform: translateX(30px);
}

.fade-transform-leave-to {
  opacity: 0;
  transform: translateX(-30px);
}

/* 轮播动画样式 */
.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: all 0.5s ease;
  position: absolute;
  width: 100%;
}

.fade-slide-enter-from {
  opacity: 0;
  transform: scale(1.1);
}

.fade-slide-leave-to {
  opacity: 0;
  transform: scale(0.9);
}

/* 确保所有表单元素使用更紧凑的样式 */
:deep(.el-form-item__content) {
  line-height: 32px;
}

:deep(.el-button) {
  padding: 8px 16px;
}

/* 添加媒体查询以优化不同屏幕比例下的显示效果 */
@media (min-aspect-ratio: 16/9) {
  .login-container {
    background-size: cover;
  }
}

@media (max-aspect-ratio: 16/9) {
  .login-container {
    background-size: contain;
  }
}

.image-carousel {
  width: 100%;
  height: 280px;
  position: relative;
  overflow: hidden;
  border-radius: 8px;
  margin-bottom: 20px;
}

.carousel-image {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 8px;
  transition: all 0.5s ease;
  transform: translateX(0px);
}

.login-box {
  flex: 1;
  background: #fff;
  padding: 40px;
  width: 400px;
  min-width: 400px;
  max-width: 400px;
  display: flex;
  flex-direction: column;
  border-radius: 0 8px 8px 0;
}

.login-header {
  text-align: center;
  margin-bottom: 20px;
}

.logo {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 50%;
  transform: scale(1.2);  /* 稍微放大以消除边缘空白 */
}

.login-tabs {
  margin-bottom: clamp(15px, 2vh, 20px);
}

.login-tabs :deep(.el-tabs__nav) {
  width: 100%;
  display: flex;
}

.login-tabs :deep(.el-tabs__item) {
  flex: 1;
  text-align: center;
  font-size: 14px;
  padding: 12px 8px;  /* 减小内边距 */
  min-width: 90px;    /* 确保最小宽度 */
  white-space: nowrap; /* 防止文字换行 */
}

.login-tabs :deep(.el-tabs__nav-wrap::after) {
  height: 1px;  /* 减小底部线的高度 */
}

.login-tabs :deep(.el-tabs__active-bar) {
  height: 2px;  /* 调整活动标签底部线的高度 */
}

.login-tabs :deep(.el-tabs__item:hover) {
  transform: translateY(-1px);
}

.login-tabs :deep(.el-tabs__item.is-active) {
  transform: translateY(-2px);
}

.login-form {
  margin-top: clamp(20px, 3vh, 30px);
  width: 100%;
}

.login-form :deep(.el-form-item) {
  margin-bottom: 16px;
}

.custom-input :deep(.el-input__wrapper) {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  border-radius: 8px;
  padding: 0px;
  height: 40px;
  transition: all 0.3s ease;
}

.custom-input :deep(.el-input__wrapper:hover) {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.custom-input :deep(.el-input__wrapper:focus-within) {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(30, 60, 114, 0.15);
}

.form-divider {
  display: flex;
  align-items: center;
  margin: 8px 0;
  color: #666;
  font-size: 14px;
}

.form-divider::before,
.form-divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background: #ddd;
  margin: 0 8px;
}

.form-divider::before {
  margin-right: 8px;
}

.form-divider::after {
  margin-left: 8px;
}

.login-button {
  position: relative;
  overflow: hidden;
  width: 100%;
  height: 48px;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
  background: linear-gradient(135deg, #1e3c72 0%, #2a5298 50%, #4776E6 100%);
  border: none;
  color: white;
  transition: all 0.3s ease;
  margin-top: clamp(15px, 2vh, 20px);
  display: flex;
  align-items: center;
  justify-content: center;
}

.login-button::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.3), transparent);
  transition: left 0.8s ease;
}

.login-button:hover::before {
  left: 100%;
}

.login-button:hover {
  transform: translateY(-2px) scale(1.02);
  box-shadow: 0 6px 15px rgba(30, 60, 114, 0.4);
}

.login-button.is-loading {
  background: linear-gradient(135deg, #4776E6 0%, #1e3c72 100%);
  animation: pulse 1.5s ease-in-out infinite;
}

.login-button.is-loading::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 200%;
  height: 100%;
  background: linear-gradient(
    90deg,
    transparent,
    rgba(255,255,255,0.2),
    transparent
  );
  animation: loadingShimmer 1.5s infinite;
}

.code-input {
  display: flex;
  gap: 8px;
}

.code-button {
  flex-shrink: 0;
  width: 120px;
  height: 44px !important;
  border-radius: 12px;
  font-size: 13px;
  font-weight: 600;
  background: linear-gradient(135deg, #1e3c72 0%, #2a5298 50%, #4776E6 100%);
  border: none;
  color: white;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0;
}

.code-button:not(:disabled):hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(30, 60, 114, 0.2);
}

.reset-timer {
  margin-top: -10px;
  margin-bottom: 10px;
  color: #909399;
  font-size: 12px;
}

.reset-timer:hover {
  color: #409EFF;
}

.code-button:disabled {
  cursor: not-allowed;
  opacity: 0.7;
  background-color: #a0cfff;
}
</style>