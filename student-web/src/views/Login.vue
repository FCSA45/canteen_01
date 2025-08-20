<template>
  <div class="login-container">
    <div class="particles"></div>
    
    <div class="top-logo">
      <img src="@/assets/logo.png" alt="桂林电子科技大学" class="school-logo">
    </div>

    <div class="login-box" :class="{ 'register-mode': isRegisterMode }">
      <div class="login-header">
        <h2>GUET智慧食堂</h2>
        <p class="subtitle">桂林电子科技大学</p>
      </div>

      <el-tabs v-model="activeTab" class="login-tabs">
        <el-tab-pane label="学号密码登录" name="account">
          <el-form 
            ref="accountFormRef"
            :model="accountForm"
            :rules="accountRules"
            class="login-form">
            <el-form-item prop="studentId">
              <el-input
                v-model="accountForm.studentId"
                placeholder="请输入学号">
                <template #prefix>
                  <div class="input-icon-wrapper">
                    <el-icon><Cpu /></el-icon>
                  </div>
                </template>
              </el-input>
            </el-form-item>
            <el-form-item prop="password">
              <el-input
                v-model="accountForm.password"
                type="password"
                placeholder="请输入密码"
                show-password>
                <template #prefix>
                  <div class="input-icon-wrapper">
                    <el-icon><Lock /></el-icon>
                  </div>
                </template>
              </el-input>
            </el-form-item>
    
            <el-form-item>
              <el-button 
                type="primary" 
                class="login-button"
                :loading="loading"
                @click="handleAccountLogin">
                登录
              </el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="手机号登录" name="phone">
          <el-form
            ref="phoneFormRef"
            :model="phoneForm"
            :rules="phoneRules"
            class="login-form">
            <el-form-item prop="phone">
              <el-input
                v-model="phoneForm.phone"
                placeholder="请输入手机号">
                <template #prefix>
                  <div class="input-icon-wrapper">
                    <el-icon><Iphone /></el-icon>
                  </div>
                </template>
              </el-input>
            </el-form-item>
            <el-form-item prop="code">
              <div class="code-input">
                <el-input
                  v-model="phoneForm.code"
                  placeholder="请输入验证码">
                  <template #prefix>
                    <div class="input-icon-wrapper">
                      <el-icon><Message /></el-icon>
                    </div>
                  </template>
                </el-input>
                <el-button 
                  type="primary" 
                  :disabled="!!timer"
                  @click="sendCode"
                  class="verify-button">
                  {{ codeText }}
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
        </el-tab-pane>

        <el-tab-pane label="邮箱登录" name="email">
          <el-form
            ref="emailCodeFormRef"
            :model="emailCodeForm"
            :rules="emailCodeRules"
            class="login-form">
            <el-form-item prop="email">
              <el-input
                v-model="emailCodeForm.email"
                placeholder="请输入邮箱地址">
                <template #prefix>
                  <div class="input-icon-wrapper">
                    <el-icon><Message /></el-icon>
                  </div>
                </template>
              </el-input>
            </el-form-item>
            <el-form-item prop="code">
              <div class="code-input">
              <el-input
                  v-model="emailCodeForm.code"
                  placeholder="请输入验证码">
                <template #prefix>
                  <div class="input-icon-wrapper">
                      <el-icon><Message /></el-icon>
                  </div>
                </template>
              </el-input>
                <el-button 
                  type="primary" 
                  :disabled="!!emailTimer"
                  @click="sendEmailCode"
                  class="verify-button">
                  {{ emailCodeText }}
                </el-button>
              </div>
            </el-form-item>
            <el-form-item>
              <el-button 
                type="primary" 
                class="login-button"
                :loading="loading"
                @click="handleEmailCodeLogin">
                登录
              </el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>

      <div class="login-footer" v-if="!isRegisterMode">
        <el-button 
          link 
          type="primary" 
          @click="isRegisterMode = true" 
          class="register-link">
          还没有账号？立即注册
        </el-button>
      </div>
      
      <div class="login-footer" v-else>
        <el-button 
          link 
          type="primary" 
          @click="isRegisterMode = false" 
          class="register-link">
          已有账号？立即登录
        </el-button>
      </div>

      <!-- 注册表单 -->
      <transition name="fade" mode="out-in">
        <div v-if="isRegisterMode" class="register-form-container">
          <div class="register-header">
            <h3>注册账号</h3>
          </div>
          
          <!-- 注册方式选择 -->
          <el-tabs v-model="registerTab" class="register-tabs">
            <el-tab-pane label="手机号注册" name="phone">
          <el-form
            ref="registerFormRef"
            :model="registerForm"
            :rules="registerRules"
            class="login-form">
            <el-form-item prop="studentId">
              <el-input 
                v-model="registerForm.studentId" 
                placeholder="请输入学号">
                <template #prefix>
                  <div class="input-icon-wrapper">
                    <el-icon><Cpu /></el-icon>
                  </div>
                </template>
              </el-input>
            </el-form-item>
            <el-form-item prop="phone">
              <el-input 
                v-model="registerForm.phone" 
                placeholder="请输入手机号">
                <template #prefix>
                  <div class="input-icon-wrapper">
                    <el-icon><Iphone /></el-icon>
                  </div>
                </template>
              </el-input>
            </el-form-item>
            <el-form-item prop="code">
              <div class="code-input">
                <el-input 
                  v-model="registerForm.code" 
                  placeholder="请输入验证码">
                  <template #prefix>
                    <div class="input-icon-wrapper">
                      <el-icon><Message /></el-icon>
                    </div>
                  </template>
                </el-input>
                <el-button 
                  type="primary" 
                  :disabled="!!registerTimer"
                  @click="sendRegisterCode"
                  class="verify-button">
                  {{ registerCodeText }}
                </el-button>
              </div>
            </el-form-item>
                <el-form-item prop="realName">
                  <el-input 
                    v-model="registerForm.realName" 
                    placeholder="请输入真实姓名（可选）">
                    <template #prefix>
                      <div class="input-icon-wrapper">
                        <el-icon><User /></el-icon>
                      </div>
                    </template>
                  </el-input>
                </el-form-item>
            <el-form-item prop="password">
              <el-input
                v-model="registerForm.password"
                type="password"
                placeholder="请设置密码"
                show-password>
                <template #prefix>
                  <div class="input-icon-wrapper">
                    <el-icon><Lock /></el-icon>
                  </div>
                </template>
              </el-input>
            </el-form-item>
            <el-form-item prop="confirmPassword">
              <el-input
                v-model="registerForm.confirmPassword"
                type="password"
                placeholder="请确认密码"
                show-password>
                <template #prefix>
                  <div class="input-icon-wrapper">
                    <el-icon><Lock /></el-icon>
                  </div>
                </template>
              </el-input>
            </el-form-item>
            <el-form-item>
              <el-button 
                type="primary" 
                class="login-button"
                :loading="registering"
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
                class="login-form">
                <el-form-item prop="studentId">
                  <el-input 
                    v-model="emailRegisterForm.studentId" 
                    placeholder="请输入学号">
                    <template #prefix>
                      <div class="input-icon-wrapper">
                        <el-icon><Cpu /></el-icon>
                      </div>
                    </template>
                  </el-input>
                </el-form-item>
                <el-form-item prop="email">
                  <el-input 
                    v-model="emailRegisterForm.email" 
                    placeholder="请输入邮箱地址">
                    <template #prefix>
                      <div class="input-icon-wrapper">
                        <el-icon><Message /></el-icon>
                      </div>
                    </template>
                  </el-input>
                </el-form-item>
                <el-form-item prop="code">
                  <div class="code-input">
                    <el-input 
                      v-model="emailRegisterForm.code" 
                      placeholder="请输入验证码">
                      <template #prefix>
                        <div class="input-icon-wrapper">
                          <el-icon><Message /></el-icon>
                        </div>
                      </template>
                    </el-input>
                    <el-button 
                      type="primary" 
                      :disabled="!!emailRegisterTimer"
                      @click="sendEmailRegisterCode"
                      class="verify-button">
                      {{ emailRegisterCodeText }}
                    </el-button>
                  </div>
                </el-form-item>
                <el-form-item prop="realName">
                  <el-input 
                    v-model="emailRegisterForm.realName" 
                    placeholder="请输入真实姓名（可选）">
                    <template #prefix>
                      <div class="input-icon-wrapper">
                        <el-icon><User /></el-icon>
                      </div>
                    </template>
                  </el-input>
                </el-form-item>
                <el-form-item prop="password">
                  <el-input
                    v-model="emailRegisterForm.password"
                    type="password"
                    placeholder="请设置密码"
                    show-password>
                    <template #prefix>
                      <div class="input-icon-wrapper">
                        <el-icon><Lock /></el-icon>
                      </div>
                    </template>
                  </el-input>
                </el-form-item>
                <el-form-item prop="confirmPassword">
                  <el-input
                    v-model="emailRegisterForm.confirmPassword"
                    type="password"
                    placeholder="请确认密码"
                    show-password>
                    <template #prefix>
                      <div class="input-icon-wrapper">
                        <el-icon><Lock /></el-icon>
                      </div>
                    </template>
                  </el-input>
                </el-form-item>
                <el-form-item>
                  <el-button 
                    type="primary" 
                    class="login-button"
                    :loading="emailRegistering"
                    @click="handleEmailRegister">
                    邮箱注册
                  </el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>
          </el-tabs>
          
          <div class="login-footer">
            <el-button 
              link 
              type="primary" 
              @click="isRegisterMode = false" 
              class="register-link">
              已有账号？立即登录
            </el-button>
          </div>
        </div>
      </transition>
    </div>
  </div>
</template>

<script setup>
import { ref, onUnmounted, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Lock, Iphone, Message, Cpu, Loading, ArrowLeft, User } from '@element-plus/icons-vue'
import { 
  login, 
  smsLogin, 
  emailCodeLogin,
  sendEmailCode as sendEmailCodeAPI,
  register, 
  emailRegister,
  sendSmsCode 
} from '@/api/auth'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()

// 表单数据
const activeTab = ref('account')
const loading = ref(false)
const timer = ref(null)
const registerTimer = ref(null)
const emailTimer = ref(null)
const emailRegisterTimer = ref(null)
const codeText = ref('获取验证码')
const registerCodeText = ref('获取验证码')
const emailCodeText = ref('获取验证码')
const emailRegisterCodeText = ref('获取验证码')
const isRegisterMode = ref(false)
const registering = ref(false)
const emailRegistering = ref(false)
const registerTab = ref('phone')


// 表单ref
const accountFormRef = ref(null)
const phoneFormRef = ref(null)
const registerFormRef = ref(null)
const emailRegisterFormRef = ref(null)
const emailCodeFormRef = ref(null)

// 表单数据
const accountForm = ref({
  studentId: '',
  password: ''
})

const phoneForm = ref({
  phone: '',
  code: ''
})



const emailCodeForm = ref({
  email: '',
  code: ''
})

const registerForm = ref({
  studentId: '',
  phone: '',
  code: '',
  realName: '',
  password: '',
  confirmPassword: ''
})

const emailRegisterForm = ref({
  studentId: '',
  email: '',
  code: '',
  realName: '',
  password: '',
  confirmPassword: ''
})

// 验证规则
const accountRules = {
  studentId: [
    { required: true, message: '请输入学号', trigger: 'blur' },
    { pattern: /^\d{10}$/, message: '请输入正确的学号', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能小于6位', trigger: 'blur' }
  ]
}

const phoneRules = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { pattern: /^\d{6}$/, message: '请输入6位验证码', trigger: 'blur' }
  ]
}



const emailCodeRules = {
  email: [
    { required: true, message: '请输入邮箱地址', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/, message: '请输入有效的邮箱地址', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { pattern: /^\d{6}$/, message: '请输入6位验证码', trigger: 'blur' }
  ]
}

const registerRules = {
  studentId: [
    { required: true, message: '请输入学号', trigger: 'blur' },
    { pattern: /^\d{10}$/, message: '请输入正确的学号', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { pattern: /^\d{6}$/, message: '请输入6位验证码', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能小于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== registerForm.value.password) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const emailRegisterRules = {
  studentId: [
    { required: true, message: '请输入学号', trigger: 'blur' },
    { pattern: /^\d{10}$/, message: '请输入正确的学号', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱地址', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/, message: '请输入有效的邮箱地址', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { pattern: /^\d{6}$/, message: '请输入6位验证码', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度6-20位', trigger: 'blur' },
    { pattern: /^(?=.*[a-zA-Z])(?=.*\d)/, message: '密码必须包含字母和数字', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== emailRegisterForm.value.password) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

// 处理学号密码登录
const handleAccountLogin = async () => {
  if (!accountFormRef.value) return
  await accountFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        // 调用学号密码登录API
        const response = await login({
          studentId: accountForm.value.studentId,
          password: accountForm.value.password,
          loginType: 'student'
        })
        
        // 检查响应格式并保存登录状态（修复Token判断逻辑）
        if (response.code === 200 && response.data) {
          // Token在response.data中
          localStorage.setItem('token', response.data)
          localStorage.setItem('user', JSON.stringify({
            studentId: accountForm.value.studentId,
            verifiedInfo: {
              role: 'student'
            }
          }))
          
          // 同步更新 UserStore（保持与状态管理一致）
          const userStore = useUserStore()
          userStore.setToken(response.data)
          userStore.setUserInfo({
            studentId: accountForm.value.studentId,
            verifiedInfo: {
              role: 'student'
            }
          })
          
          ElMessage.success(response.message || '登录成功')
          
          // 添加调试信息
          console.log('登录成功，准备跳转...')
          console.log('当前路由query:', route.query)
          console.log('Token已保存:', localStorage.getItem('token'))
          console.log('用户信息已保存:', localStorage.getItem('user'))
          
          // 验证重定向地址
          const redirect = route.query.redirect
          if (redirect && redirect.startsWith('/student/')) {
            console.log('重定向到:', redirect)
            router.push(redirect)
          } else {
            console.log('跳转到默认主页:', '/student/home')
            router.push('/student/home')
          }
        } else {
          ElMessage.error(response.message || '登录失败，未获取到有效token')
        }
      } catch (error) {
        console.error('登录错误:', error)
        ElMessage.error(error.message || '登录失败，请检查账号密码')
      } finally {
        loading.value = false
      }
    }
  })
}

// 处理手机号登录
const handlePhoneLogin = async () => {
  if (!phoneFormRef.value) return
  await phoneFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        // 调用手机号验证码登录API
        const response = await smsLogin({
          phone: phoneForm.value.phone,
          code: phoneForm.value.code,
          loginType: 'student'
        })
        
        // 检查响应格式并保存登录状态（与后端返回格式一致）
        if (response.code === 200 && response.data) {
          // Token在response.data中
          localStorage.setItem('token', response.data)
          localStorage.setItem('user', JSON.stringify({
            phone: phoneForm.value.phone,
            verifiedInfo: {
              role: 'student'
            }
          }))
          
          // 同步更新 UserStore（保持与状态管理一致）
          const userStore = useUserStore()
          userStore.setToken(response.data)
          userStore.setUserInfo({
            phone: phoneForm.value.phone,
            verifiedInfo: {
              role: 'student'
            }
          })
          
          ElMessage.success(response.message || '登录成功')
          
          // 验证重定向地址
          const redirect = route.query.redirect
          if (redirect && redirect.startsWith('/student/')) {
            router.push(redirect)
          } else {
            router.push('/student/home')
          }
        } else {
          ElMessage.error(response.message || '登录失败，未获取到有效token')
        }
      } catch (error) {
        console.error('登录错误:', error)
        ElMessage.error(error.message || '登录失败，请检查手机号和验证码')
      } finally {
        loading.value = false
      }
    }
  })
}



// 处理邮箱验证码登录
const handleEmailCodeLogin = async () => {
  if (!emailCodeFormRef.value) return
  await emailCodeFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        // 调用邮箱验证码登录API
        const response = await emailCodeLogin({
          email: emailCodeForm.value.email,
          code: emailCodeForm.value.code,
          loginType: 'student'
        })
        
        // 检查响应格式并保存登录状态（与后端返回格式一致）
        if (response.code === 200 && response.data) {
          // Token在response.data中
          localStorage.setItem('token', response.data)
          localStorage.setItem('user', JSON.stringify({
            email: emailCodeForm.value.email,
            verifiedInfo: {
              role: 'student'
            }
          }))
          
          // 同步更新 UserStore（保持与状态管理一致）
          const userStore = useUserStore()
          userStore.setToken(response.data)
          userStore.setUserInfo({
            email: emailCodeForm.value.email,
            verifiedInfo: {
              role: 'student'
            }
          })
          
          ElMessage.success(response.message || '登录成功')
          
          // 验证重定向地址
          const redirect = route.query.redirect
          if (redirect && redirect.startsWith('/student/')) {
            router.push(redirect)
          } else {
            router.push('/student/home')
          }
        } else {
          ElMessage.error(response.message || '登录失败，未获取到有效token')
        }
      } catch (error) {
        console.error('登录错误:', error)
        ElMessage.error(error.message || '登录失败，请检查邮箱和验证码')
      } finally {
        loading.value = false
      }
    }
  })
}

// 发送邮箱验证码
const sendEmailCode = async () => {
  if (!emailCodeForm.value.email) {
    ElMessage.warning('请先输入邮箱地址')
    return
  }
  
  // 验证邮箱格式
  const emailPattern = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/
  if (!emailPattern.test(emailCodeForm.value.email)) {
    ElMessage.warning('请输入有效的邮箱地址')
    return
  }
  
  try {
    // 调用发送邮箱验证码API
    await sendEmailCodeAPI({
      email: emailCodeForm.value.email
    })
    
    ElMessage.success('验证码已发送到您的邮箱')
    
    // 开始倒计时
    let count = 60
    emailCodeText.value = `${count}s后重新获取`
    emailTimer.value = setInterval(() => {
      count--
      emailCodeText.value = `${count}s后重新获取`
      if (count === 0) {
        clearInterval(emailTimer.value)
        emailTimer.value = null
        emailCodeText.value = '获取验证码'
      }
    }, 1000)
  } catch (error) {
    console.error('发送邮箱验证码错误:', error)
    if (error.response?.data?.message) {
      ElMessage.error(error.response.data.message)
    } else {
      ElMessage.error('发送验证码失败，请稍后重试')
    }
  }
}

// 发送验证码
const sendCode = async () => {
  if (!phoneForm.value.phone) {
    ElMessage.warning('请先输入手机号')
    return
  }
  
  try {
    // 调用发送验证码API
    await sendSmsCode({
      phone: phoneForm.value.phone,
      type: 'login'
    })
    
    ElMessage.success('验证码已发送，有效期1分钟')
    
    // 开始倒计时 - 改为60秒与后端验证码有效期一致
    let count = 60
    codeText.value = `${count}秒后重新获取`
    timer.value = setInterval(() => {
      count--
      if (count > 0) {
        codeText.value = `${count}秒后重新获取`
      } else {
        clearInterval(timer.value)
        timer.value = null
        codeText.value = '获取验证码'
      }
    }, 1000)
  } catch (error) {
    console.error('发送验证码错误:', error)
    if (error.response?.data?.message) {
      ElMessage.error(error.response.data.message)
    } else {
      ElMessage.error('发送验证码失败，请稍后重试')
    }
  }
}

// 发送注册验证码
const sendRegisterCode = async () => {
  if (!registerForm.value.phone) {
    ElMessage.warning('请先输入手机号')
    return
  }
  
  try {
    // 调用发送验证码API
    await sendSmsCode({
      phone: registerForm.value.phone,
      type: 'register'
    })
    
    ElMessage.success('验证码已发送，有效期1分钟')
    
    // 开始倒计时 - 改为60秒与后端验证码有效期一致
    let count = 60
    registerCodeText.value = `${count}秒后重新获取`
    registerTimer.value = setInterval(() => {
      count--
      if (count > 0) {
        registerCodeText.value = `${count}秒后重新获取`
      } else {
        clearInterval(registerTimer.value)
        registerTimer.value = null
        registerCodeText.value = '获取验证码'
      }
    }, 1000)
  } catch (error) {
    console.error('发送验证码错误:', error)
    ElMessage.error(error.message || '发送验证码失败，请稍后重试')
  }
}

// 处理注册
const handleRegister = async () => {
  if (!registerFormRef.value) return
  await registerFormRef.value.validate(async (valid) => {
    if (valid) {
      registering.value = true
      try {
        // 调用注册API
        const response = await register({
          studentId: registerForm.value.studentId,
          phone: registerForm.value.phone,
          code: registerForm.value.code,
          password: registerForm.value.password,
          realName: registerForm.value.realName || undefined,
          userType: 'student'
        })
        
        if (response.code === 200) {
          ElMessage.success(response.message || '注册成功！请登录')
          isRegisterMode.value = false
          
          // 保存手机号用于填入登录表单
          const registeredPhone = registerForm.value.phone
          
          // 重置表单
          registerForm.value = {
            studentId: '',
            phone: '',
            code: '',
            realName: '',
            password: '',
            confirmPassword: ''
          }
          
          // 将手机号填入登录表单
          phoneForm.value.phone = registeredPhone
          activeTab.value = 'phone'
        } else {
          ElMessage.error(response.message || '注册失败')
        }
      } catch (error) {
        console.error('注册错误:', error)
        ElMessage.error(error.message || '注册失败，请稍后重试')
      } finally {
        registering.value = false
      }
    }
  })
}

// 发送邮箱注册验证码
const sendEmailRegisterCode = async () => {
  if (!emailRegisterForm.value.email) {
    ElMessage.warning('请先输入邮箱地址')
    return
  }
  
  // 验证邮箱格式
  const emailPattern = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/
  if (!emailPattern.test(emailRegisterForm.value.email)) {
    ElMessage.warning('请输入有效的邮箱地址')
    return
  }
  
  try {
    // 调用发送邮箱验证码API
    await sendEmailCodeAPI({
      email: emailRegisterForm.value.email
    })
    
    ElMessage.success('验证码已发送到您的邮箱')
    
    // 开始倒计时
    let count = 60
    emailRegisterCodeText.value = `${count}s后重新获取`
    emailRegisterTimer.value = setInterval(() => {
      count--
      emailRegisterCodeText.value = `${count}s后重新获取`
      if (count === 0) {
        clearInterval(emailRegisterTimer.value)
        emailRegisterTimer.value = null
        emailRegisterCodeText.value = '获取验证码'
      }
    }, 1000)
  } catch (error) {
    console.error('发送邮箱验证码错误:', error)
    if (error.response?.data?.message) {
      ElMessage.error(error.response.data.message)
    } else {
      ElMessage.error('发送验证码失败，请稍后重试')
    }
  }
}

// 处理邮箱注册
const handleEmailRegister = async () => {
  if (!emailRegisterFormRef.value) return
  await emailRegisterFormRef.value.validate(async (valid) => {
    if (valid) {
      emailRegistering.value = true
      try {
        // 调用邮箱注册API
        const response = await emailRegister({
          studentId: emailRegisterForm.value.studentId,
          email: emailRegisterForm.value.email,
          code: emailRegisterForm.value.code,
          password: emailRegisterForm.value.password,
          realName: emailRegisterForm.value.realName || undefined
        })
        
        if (response.code === 200) {
          ElMessage.success(response.message || '邮箱注册成功！请登录')
          isRegisterMode.value = false
          
          // 保存邮箱用于填入登录表单
          const registeredEmail = emailRegisterForm.value.email
          
          // 重置表单
          emailRegisterForm.value = {
            studentId: '',
            email: '',
            code: '',
            realName: '',
            password: '',
            confirmPassword: ''
          }
          
          // 将邮箱填入登录表单
          emailCodeForm.value.email = registeredEmail
          activeTab.value = 'email'
        } else {
          ElMessage.error(response.message || '邮箱注册失败')
        }
      } catch (error) {
        console.error('邮箱注册错误:', error)
        ElMessage.error(error.message || '邮箱注册失败，请稍后重试')
      } finally {
        emailRegistering.value = false
      }
    }
  })
}

// 组件卸载时清除定时器
onUnmounted(() => {
  if (timer.value) {
    clearInterval(timer.value)
  }
  if (registerTimer.value) {
    clearInterval(registerTimer.value)
  }
  if (emailTimer.value) {
    clearInterval(emailTimer.value)
  }
  if (emailRegisterTimer.value) {
    clearInterval(emailRegisterTimer.value)
  }
})

const createParticle = () => {
  const particle = document.createElement('div')
  particle.className = 'particle'
  
  // Random starting position
  const startX = Math.random() * window.innerWidth
  const startY = Math.random() * window.innerHeight
  
  // Random ending position
  const endX = (Math.random() - 0.5) * 200
  const endY = (Math.random() - 0.5) * 200
  
  particle.style.setProperty('--end-x', `${endX}px`)
  particle.style.setProperty('--end-y', `${endY}px`)
  particle.style.left = `${startX}px`
  particle.style.top = `${startY}px`
  
  // Random animation duration
  const duration = 3000 + Math.random() * 4000
  particle.style.animation = `particle ${duration}ms linear forwards`
  
  return particle
}

const initParticles = () => {
  const container = document.querySelector('.particles')
  if (!container) return
  
  const addParticle = () => {
    const particle = createParticle()
    container.appendChild(particle)
    
    // Remove particle after animation
    particle.addEventListener('animationend', () => {
      particle.remove()
    })
  }
  
  // Add initial particles
  for (let i = 0; i < 50; i++) {
    addParticle()
  }
  
  // Continuously add new particles
  setInterval(addParticle, 200)
}

onMounted(() => {
  initParticles()
})
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  background: linear-gradient(135deg, #E3F2FD 0%, #BBDEFB 100%);
  padding: 20px;
  position: relative;
  overflow: hidden;
  font-family: -apple-system, BlinkMacSystemFont, "PingFang SC", "Helvetica Neue", "Microsoft YaHei", sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

/* 数字肌理背景 */
.login-container::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: url('@/assets/images/campus-outline.svg') center/cover no-repeat;
  opacity: 0.08;
  mix-blend-mode: overlay;
  animation: backgroundFlow 20s linear infinite;
}

/* 微质感磨砂玻璃层 */
.login-container::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  backdrop-filter: blur(0.8px);
  background: radial-gradient(circle at center, rgba(255,255,255,0.03) 0%, transparent 70%);
  pointer-events: none;
}

@keyframes backgroundFlow {
  0% {
    background-position: 0% 0%;
  }
  100% {
    background-position: 100% 100%;
  }
}

.top-logo {
  width: 100%;
  text-align: center;
  margin-bottom: 30px;
  padding-top: 20px;
  position: relative;
  z-index: 1;
}

.school-logo {
  width: 120px;
  height: 120px;
  object-fit: contain;
  animation: logoEntrance 1.2s cubic-bezier(0.68, -0.55, 0.265, 1.55);
  filter: drop-shadow(0 4px 8px rgba(0, 0, 0, 0.2));
}

@keyframes logoEntrance {
  0% {
    opacity: 0;
    transform: translateY(-40px) scale(0.8);
  }
  100% {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

.login-box {
  width: 380px;
  padding: 24px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 16px;
  box-shadow: 0 12px 24px rgba(30,60,114,0.12);
  backdrop-filter: blur(12px);
  position: relative;
  z-index: 1;
  animation: boxEntrance 0.6s cubic-bezier(0.68, -0.55, 0.265, 1.55) 0.3s backwards;
  transition: all 0.3s ease;
}

.login-box.register-mode {
  width: 420px;
  height: 580px;
  overflow: hidden;
}

@keyframes boxEntrance {
  0% {
    opacity: 0;
    transform: translateY(20px);
  }
  100% {
    opacity: 1;
    transform: translateY(0);
  }
}

.login-header {
  text-align: center;
  margin-bottom: 24px;
}

.login-header h2 {
  background: linear-gradient(135deg, #1E88E5, #1565C0);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  font-size: 24px;
  margin-bottom: 8px;
  font-weight: 600;
  letter-spacing: 0.5px;
}

.subtitle {
  margin: 8px 0 0;
  font-size: 14px;
  color: #546E7A;
  position: relative;
  font-weight: 500;
}

.subtitle::after {
  content: '';
  position: absolute;
  bottom: -4px;
  left: 50%;
  transform: translateX(-50%);
  width: 40px;
  height: 2px;
  background: linear-gradient(90deg, #1E3C72, #2A5298);
  border-radius: 1px;
}

/* 登录表单样式 */
.login-form {
  margin-top: 24px;
}

:deep(.el-input__wrapper) {
  background: rgba(255, 255, 255, 0.8);
  border: 1px solid rgba(30,60,114,0.1);
  transition: all 0.3s ease;
}

:deep(.el-input__wrapper:hover) {
  border-color: rgba(30,60,114,0.2);
  box-shadow: 0 0 0 1px rgba(30,60,114,0.1);
}

:deep(.el-input__wrapper.is-focus) {
  border-color: #1E3C72;
  box-shadow: 0 0 0 1px rgba(30,60,114,0.2);
}

/* 标签页样式优化 */
:deep(.el-tabs__nav-wrap) {
  padding: 0;
  margin-bottom: 20px;
}

:deep(.el-tabs__nav) {
  width: 100%;
  display: flex;
  background: rgba(255, 255, 255, 0.8);
  border-radius: 8px;
  padding: 4px;
}

:deep(.el-tabs__item) {
  flex: 1;
  text-align: center;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  font-size: 14px;
  height: 36px;
  line-height: 36px;
  padding: 0 16px !important;
  color: #606266;
}

:deep(.el-tabs__item.is-active) {
  color: #1E88E5;
  font-weight: 500;
  background: #fff;
  border-radius: 6px;
  box-shadow: 0 2px 8px rgba(30,60,114,0.1);
}

:deep(.el-tabs__active-bar) {
  display: none;
}

.login-button {
  width: 100%;
  height: 40px;
  background: linear-gradient(135deg, #1E3C72, #2A5298);
  border: none;
  font-weight: 500;
  letter-spacing: 1px;
  transition: all 0.3s ease;
}

.login-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(30,60,114,0.2);
}

.login-button:active {
  transform: translateY(0);
}

.code-input {
  display: flex;
  gap: 12px;
}

.code-input .el-input {
  flex: 1;
}

.code-input :deep(.el-button) {
  background: linear-gradient(135deg, #1E3C72, #2A5298);
  border: none;
  color: white;
  transition: all 0.3s ease;
}

.code-input :deep(.el-button:hover) {
  opacity: 0.9;
  transform: translateY(-1px);
}

/* 暗色模式适配 */
@media (prefers-color-scheme: dark) {
  .login-container {
    background: linear-gradient(135deg, #1A237E 0%, #0D47A1 100%);
  }
  
  .login-box {
    background: rgba(26, 32, 44, 0.95);
  }
  
  :deep(.el-input__wrapper) {
    background: rgba(26, 32, 44, 0.8);
    border-color: rgba(255,255,255,0.1);
  }
  
  :deep(.el-tabs__nav) {
    background: rgba(26, 32, 44, 0.6);
  }
  
  :deep(.el-tabs__item.is-active) {
    background: #2A5298;
    color: white;
  }
  
  .subtitle {
    color: rgba(255,255,255,0.7);
  }
}

/* 移动端适配优化 */
@media screen and (max-width: 480px) {
  .school-logo {
    width: 100px;
    height: 100px;
  }

  .login-box {
    width: 95%;
    max-width: 380px;
    padding: 20px;
  }

  :deep(.el-tabs__item) {
    padding: 0 8px !important;
    font-size: 13px;
  }
  
  .login-header h2 {
    font-size: 22px;
  }
  
  .subtitle {
    font-size: 13px;
  }
}

/* 添加粒子动画效果 */
@keyframes particle {
  0% {
    transform: translate(0, 0);
  }
  100% {
    transform: translate(var(--end-x), var(--end-y));
  }
}

.particles {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  overflow: hidden;
  z-index: 0;
}

.particle {
  position: absolute;
  width: 2px;
  height: 2px;
  background: rgba(255, 255, 255, 0.3);
  border-radius: 50%;
  pointer-events: none;
}

.input-icon-wrapper {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 24px;
  height: 24px;
  transition: transform 0.3s ease;
}

:deep(.el-input__prefix) {
  margin-right: 8px;
}

:deep(.el-input:focus-within .input-icon-wrapper) {
  transform: scale(1.1);
}

.verify-button {
  position: relative;
  overflow: hidden;
}

.verify-button::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255,255,255,0.2), transparent);
  transform: translateX(-100%);
}

.verify-button:not(:disabled):hover::before {
  transform: translateX(100%);
  transition: transform 0.6s ease;
}

.register-link {
  position: relative;
  overflow: hidden;
  font-size: 14px;
  color: var(--el-color-primary);
}

.register-link::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  width: 0;
  height: 1px;
  background: currentColor;
  transition: all 0.3s ease;
  transform: translateX(-50%);
}

.register-link:hover::after {
  width: 100%;
}

.register-form-container {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(12px);
  display: flex;
  flex-direction: column;
  padding: 8px;
  border-radius: 16px;
  z-index: 10;
  overflow: hidden;
}

.register-form-container .login-form {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  padding: 4px 0;
}

.register-form-container .login-footer {
  margin-top: 8px;
  padding-top: 8px;
  flex-shrink: 0;
  text-align: center;
}

.login-footer {
  text-align: center;
  margin-top: 16px;
}

.fade-enter-active,
.fade-leave-active {
  transition: all 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
  transform: translateY(10px);
}



/* 暗色模式适配 */
@media (prefers-color-scheme: dark) {
  .register-form-container {
    background: rgba(26, 32, 44, 0.95);
  }
}

.register-header {
  text-align: center;
  margin-bottom: 8px;
  padding: 4px 0;
}

.register-header h3 {
  font-size: 16px;
  color: #1E3C72;
  margin: 0;
  font-weight: 600;
  background: linear-gradient(135deg, #1E88E5, #1565C0);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

/* 暗色模式适配 */
@media (prefers-color-scheme: dark) {
  .register-header h3 {
    background: linear-gradient(135deg, #90CAF9, #42A5F5);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
  }
}

/* 暗色模式适配 */
@media (prefers-color-scheme: dark) {
  .test-account-tip {
    background: rgba(144, 147, 153, 0.05);
  }
}

/* 注册选项卡超紧凑样式 */
.register-tabs {
  margin-bottom: 8px;
}

.register-tabs .el-tabs__header {
  margin: 0 0 8px 0;
}

.register-tabs .el-tabs__nav-wrap {
  padding: 0;
}

.register-tabs .el-tabs__item {
  color: #999;
  font-weight: 500;
  padding: 0 16px;
  height: 28px;
  line-height: 28px;
  border-radius: 6px 6px 0 0;
  transition: all 0.3s ease;
  font-size: 13px;
}

.register-tabs .el-tabs__item:hover {
  color: var(--el-color-primary);
}

.register-tabs .el-tabs__item.is-active {
  color: var(--el-color-primary);
  background: rgba(24, 144, 255, 0.05);
}

.register-tabs .el-tabs__active-bar {
  background: var(--el-color-primary);
}

.register-tabs .el-tab-pane {
  padding: 0;
}

/* 注册表单超紧凑样式 */
.register-form-container .el-form-item {
  margin-bottom: 8px;
}

.register-form-container .el-form-item:last-child {
  margin-bottom: 0;
}

/* 压缩输入框高度 */
.register-form-container :deep(.el-input__wrapper) {
  padding: 6px 8px;
  min-height: 32px;
}

.register-form-container :deep(.el-button) {
  padding: 6px 12px;
  height: 32px;
}

/* 验证码按钮紧凑样式 */
.register-form-container .code-input .verify-button {
  height: 32px;
  padding: 6px 8px;
  font-size: 12px;
  white-space: nowrap;
  min-width: 80px;
}

/* 邮箱注册表单特殊样式 */
.register-tabs .el-tab-pane[aria-labelledby*="email"] .el-form-item {
  margin-bottom: 8px;
}

/* 响应式设计 */
@media (max-width: 480px) {
  .login-box {
    width: 90vw;
    max-width: 380px;
    padding: 20px 16px;
  }
  
  .login-box.register-mode {
    width: 95vw;
    max-width: 420px;
    height: 85vh;
    max-height: 580px;
    overflow: hidden;
  }
  
  .register-form-container {
    padding: 12px;
  }
}

/* 暗色模式适配 */
@media (prefers-color-scheme: dark) {
  .register-tabs .el-tabs__item.is-active {
    background: rgba(144, 202, 249, 0.1);
  }
}
</style>
