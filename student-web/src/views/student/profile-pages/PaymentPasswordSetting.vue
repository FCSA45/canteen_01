<template>
  <div class="payment-password-setting">
    <!-- 顶部导航栏 -->
    <div class="page-header">
      <el-button class="back-btn" link @click="$router.back()">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
      <h2 class="page-title">支付密码设置</h2>
    </div>

    <!-- 主要内容区域 -->
    <div class="main-content">
      <!-- 状态卡片 -->
      <div class="status-card">
        <div class="card-header">
          <div class="status-icon" :class="hasPaymentPassword ? 'active' : 'inactive'">
            <el-icon v-if="hasPaymentPassword"><Lock /></el-icon>
            <el-icon v-else><Unlock /></el-icon>
          </div>
          <div class="status-info">
            <h3>{{ hasPaymentPassword ? '已设置支付密码' : '未设置支付密码' }}</h3>
            <p>{{ hasPaymentPassword ? '您的账户已设置支付密码，可以安全地进行支付操作' : '为了保障您的账户安全，请设置支付密码' }}</p>
          </div>
        </div>
      </div>

      <!-- 设置/修改密码表单 -->
      <div class="form-section">
        <div class="section-title">
          {{ hasPaymentPassword ? '修改支付密码' : '设置支付密码' }}
        </div>
        
        <el-form ref="passwordForm" :model="form" :rules="rules" label-width="100px">
          <!-- 验证方式选择 -->
          <el-form-item label="验证方式" prop="verifyType">
            <el-radio-group v-model="form.verifyType">
              <el-radio value="email" :disabled="!userInfo.email">
                <el-icon><Message /></el-icon>
                邮箱验证
                <span class="contact-info">{{ userInfo.email || '未绑定' }}</span>
              </el-radio>
              <el-radio value="sms" :disabled="!userInfo.phone">
                <el-icon><Phone /></el-icon>
                短信验证
                <span class="contact-info">{{ userInfo.phone || '未绑定' }}</span>
              </el-radio>
            </el-radio-group>
          </el-form-item>

          <!-- 验证码输入 -->
          <el-form-item label="验证码" prop="verifyCode">
            <div class="verify-code-input">
              <el-input
                v-model="form.verifyCode"
                placeholder="请输入验证码"
                maxlength="6"
                clearable
              />
              <el-button
                type="primary"
                :disabled="!canSendCode"
                :loading="sendingCode"
                @click="sendVerifyCode"
              >
                {{ codeButtonText }}
              </el-button>
            </div>
          </el-form-item>

          <!-- 原密码输入（修改时需要） -->
          <el-form-item
            v-if="hasPaymentPassword"
            label="原密码"
            prop="oldPassword"
          >
            <el-input
              v-model="form.oldPassword"
              type="password"
              placeholder="请输入原支付密码"
              maxlength="6"
              show-password
              clearable
            />
            <div class="forgot-password-link">
              <el-button 
                type="primary" 
                link 
                @click="goToForgotPassword"
                size="small"
              >
                忘记支付密码？
              </el-button>
            </div>
          </el-form-item>

          <!-- 新密码输入 -->
          <el-form-item label="新密码" prop="newPassword">
            <el-input
              v-model="form.newPassword"
              type="password"
              placeholder="请输入6位数字密码"
              maxlength="6"
              show-password
              clearable
            />
          </el-form-item>

          <!-- 确认密码 -->
          <el-form-item label="确认密码" prop="confirmPassword">
            <el-input
              v-model="form.confirmPassword"
              type="password"
              placeholder="请再次输入密码"
              maxlength="6"
              show-password
              clearable
            />
          </el-form-item>

          <!-- 提交按钮 -->
          <el-form-item>
            <el-button
              type="primary"
              size="large"
              :loading="submitting"
              @click="submitPassword"
              class="submit-btn"
            >
              {{ hasPaymentPassword ? '修改密码' : '设置密码' }}
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 安全提示 -->
      <div class="security-tips">
        <div class="tips-title">
          <el-icon><InfoFilled /></el-icon>
          安全提示
        </div>
        <ul class="tips-list">
          <li>支付密码用于支付时的身份验证，请妥善保管</li>
          <li>支付密码必须是6位数字组合</li>
          <li>请勿使用生日、手机号等容易被猜到的数字</li>
          <li>建议定期更换支付密码以保障账户安全</li>
        </ul>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, Lock, Unlock, Message, Phone, InfoFilled } from '@element-plus/icons-vue'
import { checkPaymentPassword, sendPaymentCode, setPaymentPassword, changePaymentPassword } from '@/api/user'

export default {
  name: 'PaymentPasswordSetting',
  components: {
    ArrowLeft,
    Lock,
    Unlock,
    Message,
    Phone,
    InfoFilled
  },
  setup() {
    const router = useRouter()
    
    // 创建表单引用
    const passwordForm = ref(null)
    
    // 响应式数据
    const hasPaymentPassword = ref(false)
    const userInfo = reactive({
      phone: '',
      email: ''
    })
    
    const form = reactive({
      verifyType: 'email',
      verifyCode: '',
      oldPassword: '',
      newPassword: '',
      confirmPassword: ''
    })
    
    const submitting = ref(false)
    const sendingCode = ref(false)
    const countdown = ref(0)
    const countdownTimer = ref(null)
    
    // 计算属性
    const canSendCode = computed(() => {
      if (form.verifyType === 'email') {
        return userInfo.email && countdown.value === 0
      } else {
        return userInfo.phone && countdown.value === 0
      }
    })
    
    const codeButtonText = computed(() => {
      if (countdown.value > 0) {
        return `${countdown.value}s后重发`
      }
      return '发送验证码'
    })
    
    // 表单验证规则
    const rules = {
      verifyType: [
        { required: true, message: '请选择验证方式', trigger: 'change' }
      ],
      verifyCode: [
        { required: true, message: '请输入验证码', trigger: 'blur' },
        { pattern: /^\d{6}$/, message: '验证码必须是6位数字', trigger: 'blur' }
      ],
      oldPassword: [
        { required: true, message: '请输入原支付密码', trigger: 'blur' },
        { pattern: /^\d{6}$/, message: '支付密码必须是6位数字', trigger: 'blur' }
      ],
      newPassword: [
        { required: true, message: '请输入新支付密码', trigger: 'blur' },
        { pattern: /^\d{6}$/, message: '支付密码必须是6位数字', trigger: 'blur' }
      ],
      confirmPassword: [
        { required: true, message: '请确认支付密码', trigger: 'blur' },
        {
          validator: (rule, value, callback) => {
            if (value !== form.newPassword) {
              callback(new Error('两次输入的密码不一致'))
            } else {
              callback()
            }
          },
          trigger: 'blur'
        }
      ]
    }
    
    // 检查支付密码状态
    const checkPasswordStatus = async () => {
      try {
        const response = await checkPaymentPassword()
        if (response.code === 200) {
          hasPaymentPassword.value = response.data.hasPaymentPassword
          userInfo.phone = response.data.phone
          userInfo.email = response.data.email
          
          // 根据可用的联系方式设置默认验证方式
          if (userInfo.email) {
            form.verifyType = 'email'
          } else if (userInfo.phone) {
            form.verifyType = 'sms'
          }
        }
      } catch (error) {
        console.error('检查支付密码状态失败:', error)
        ElMessage.error('获取账户信息失败')
      }
    }
    
    // 发送验证码
    const sendVerifyCode = async () => {
      if (!canSendCode.value) return
      
      try {
        sendingCode.value = true
        
        const contact = form.verifyType === 'email' ? userInfo.email : userInfo.phone
        const response = await sendPaymentCode({
          type: form.verifyType,
          contact: contact
        })
        
        if (response.code === 200) {
          ElMessage.success('验证码发送成功')
          startCountdown()
        } else {
          ElMessage.error(response.message || '验证码发送失败')
        }
      } catch (error) {
        console.error('发送验证码失败:', error)
        ElMessage.error('验证码发送失败')
      } finally {
        sendingCode.value = false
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
    
    // 提交密码设置
    const submitPassword = async () => {
      try {
        // 表单验证
        await passwordForm.value.validate()
        
        submitting.value = true
        
        const contact = form.verifyType === 'email' ? userInfo.email : userInfo.phone
        const requestData = {
          type: form.verifyType,
          contact: contact,
          code: form.verifyCode,
          password: form.newPassword
        }
        
        let response
        if (hasPaymentPassword.value) {
          // 修改密码
          requestData.oldPassword = form.oldPassword
          requestData.newPassword = form.newPassword
          response = await changePaymentPassword(requestData)
        } else {
          // 设置密码
          response = await setPaymentPassword(requestData)
        }
        
        if (response.code === 200) {
          ElMessage.success(hasPaymentPassword.value ? '密码修改成功' : '密码设置成功')
          
          // 询问是否返回上一页
          ElMessageBox.confirm(
            '密码设置成功，是否返回上一页？',
            '提示',
            {
              confirmButtonText: '返回',
              cancelButtonText: '继续设置',
              type: 'success'
            }
          ).then(() => {
            router.back()
          }).catch(() => {
            // 重新检查状态
            checkPasswordStatus()
            // 重置表单
            resetForm()
          })
        } else {
          ElMessage.error(response.message || '操作失败')
        }
      } catch (error) {
        console.error('提交失败:', error)
        ElMessage.error('操作失败')
      } finally {
        submitting.value = false
      }
    }
    
    // 重置表单
    const resetForm = () => {
      form.verifyCode = ''
      form.oldPassword = ''
      form.newPassword = ''
      form.confirmPassword = ''
    }

    // 跳转到忘记支付密码页面
    const goToForgotPassword = () => {
      router.push('/student/forgot-payment-password')
    }
    
    // 组件挂载时检查状态
    onMounted(() => {
      checkPasswordStatus()
    })
    
    return {
      passwordForm,
      hasPaymentPassword,
      userInfo,
      form,
      rules,
      submitting,
      sendingCode,
      canSendCode,
      codeButtonText,
      sendVerifyCode,
      submitPassword,
      goToForgotPassword
    }
  }
}
</script>

<style scoped>
.payment-password-setting {
  min-height: 100vh;
  background: #f5f7fa;
  padding: 8px;
}

.page-header {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  background: white;
  border-radius: 8px;
  margin-bottom: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.back-btn {
  padding: 8px 12px;
  font-size: 14px;
  color: #606266;
}

.page-title {
  flex: 1;
  text-align: center;
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.main-content {
  max-width: 600px;
  margin: 0 auto;
}

.status-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.card-header {
  display: flex;
  align-items: center;
  gap: 16px;
}

.status-icon {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.status-icon.active {
  background: linear-gradient(135deg, #67c23a, #85ce61);
  color: white;
}

.status-icon.inactive {
  background: linear-gradient(135deg, #f56c6c, #f78989);
  color: white;
}

.status-info h3 {
  margin: 0 0 8px 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.status-info p {
  margin: 0;
  font-size: 14px;
  color: #606266;
  line-height: 1.5;
}

.form-section {
  background: white;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 1px solid #ebeef5;
}

.contact-info {
  font-size: 12px;
  color: #909399;
  margin-left: 8px;
}

.verify-code-input {
  display: flex;
  gap: 10px;
  align-items: center;
}

.verify-code-input .el-input {
  flex: 1;
}

.forgot-password-link {
  margin-top: 8px;
  text-align: right;
}

.forgot-password-link .el-button {
  padding: 0;
  font-size: 14px;
}

.submit-btn {
  width: 100%;
  margin-top: 20px;
}

.security-tips {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.tips-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
}

.tips-title .el-icon {
  color: #409eff;
}

.tips-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.tips-list li {
  padding: 8px 0;
  font-size: 14px;
  color: #606266;
  line-height: 1.5;
  position: relative;
  padding-left: 16px;
}

.tips-list li::before {
  content: '•';
  position: absolute;
  left: 0;
  color: #409eff;
  font-weight: bold;
}

/* 移动端适配 */
@media (max-width: 768px) {
  .payment-password-setting {
    padding: 4px;
  }

  .page-header {
    padding: 8px 12px;
    margin-bottom: 8px;
  }

  .page-title {
    font-size: 15px;
  }

  .status-card,
  .form-section,
  .security-tips {
    padding: 16px;
    margin-bottom: 12px;
  }

  .status-icon {
    width: 40px;
    height: 40px;
    font-size: 20px;
  }

  .status-info h3 {
    font-size: 16px;
  }

  .verify-code-input {
    flex-direction: column;
    gap: 8px;
  }

  .verify-code-input .el-button {
    min-width: auto;
  }
}
</style> 