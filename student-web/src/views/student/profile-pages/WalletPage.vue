<template>
  <div class="wallet-page">
    <!-- 顶部导航栏 -->
    <div class="page-header">
      <el-button class="back-btn" link @click="handleBack">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
      <h2 class="page-title">我的钱包</h2>
    </div>

    <!-- 余额卡片 -->
    <div class="balance-card">
      <div class="balance-header">
        <span class="label">当前余额</span>
        <el-button type="primary" link @click="showRechargeDialog">
          <el-icon><Plus /></el-icon>
          充值
        </el-button>
      </div>
      <div class="balance-amount">¥{{ balanceInfo.balance.toFixed(2) }}</div>
      <div class="balance-tips">
        <el-icon><InfoFilled /></el-icon>
        <span>余额不足{{ lowBalanceThreshold }}元时将收到提醒</span>
      </div>
    </div>

    <!-- 快捷功能 -->
    <div class="quick-actions">
      <el-row :gutter="16">
        <el-col :span="8" v-for="action in quickActions" :key="action.name">
          <div class="action-item" @click="action.handler">
            <el-icon><component :is="action.icon" /></el-icon>
            <span>{{ action.name }}</span>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 充值卡片 -->
    <div class="recharge-section">
      <h3>快捷充值</h3>
      <div class="recharge-options">
        <div 
          v-for="amount in rechargeOptions" 
          :key="amount"
          class="recharge-option"
          :class="{ active: selectedAmount === amount }"
          @click="handleAmountSelect(amount)"
        >
          <span class="amount">¥{{ amount }}</span>
          <span v-if="amount >= 100" class="bonus">送{{ calculateBonus(amount) }}元</span>
        </div>
      </div>
      
      <!-- 添加充值按钮 -->
      <el-button 
        type="primary" 
        class="recharge-button"
        size="large" 
        :disabled="!selectedAmount"
        @click="showRechargeDialog"
      >
        立即充值 ¥{{ selectedAmount }}
      </el-button>
    </div>

    <!-- 充值说明 -->
    <div class="recharge-notice">
      <h3>充值说明</h3>
      <ul>
        <li v-for="(notice, index) in rechargeNotices" :key="index">{{ notice }}</li>
      </ul>
    </div>

    <!-- 充值对话框 -->
    <el-dialog v-model="rechargeVisible" title="余额充值" width="90%" :show-close="false">
      <div class="recharge-dialog-content">
        <div class="amount-display">
          <span class="currency">¥</span>
          <span class="amount">{{ selectedAmount.toFixed(2) }}</span>
        </div>
        <div class="bonus-info" v-if="selectedAmount >= 100">
          <el-icon><Money /></el-icon>
          赠送{{ calculateBonus(selectedAmount) }}元
        </div>
        <div class="payment-methods">
          <div 
            v-for="method in paymentMethods" 
            :key="method.id"
            class="method-item"
            :class="{ active: selectedPaymentMethod === method.id }"
            :data-method="method.id"
            @click="selectPaymentMethod(method.id)"
          >
            <el-icon class="payment-icon" :style="{ color: method.color }">
              <component :is="method.icon" />
            </el-icon>
            <span>{{ method.name }}</span>
            <el-icon v-if="selectedPaymentMethod === method.id"><Select /></el-icon>
          </div>
          
          <div v-if="paymentStatus.error" class="payment-error">
            {{ paymentStatus.error }}
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="closeRechargeDialog">取消</el-button>
        <el-button type="primary" @click="handleRecharge" :loading="recharging">
          确认支付
        </el-button>
      </template>
    </el-dialog>

    <!-- 自动充值设置对话框 -->
    <el-dialog v-model="autoRechargeVisible" title="自动充值设置" width="90%">
      <el-form :model="autoRechargeForm" label-width="120px">
        <el-form-item label="开启自动充值">
          <el-switch v-model="autoRechargeForm.enabled" />
        </el-form-item>
        <template v-if="autoRechargeForm.enabled">
          <el-form-item label="触发余额">
            <el-input-number 
              v-model="autoRechargeForm.threshold" 
              :min="10" 
              :max="100"
              :step="10"
            >
              <template #prefix>低于</template>
              <template #suffix>元时</template>
            </el-input-number>
          </el-form-item>
          <el-form-item label="自动充值金额">
            <el-input-number 
              v-model="autoRechargeForm.amount" 
              :min="50" 
              :step="50"
            >
              <template #suffix>元</template>
            </el-input-number>
          </el-form-item>
        </template>
      </el-form>
      <template #footer>
        <el-button @click="closeAutoRechargeDialog">取消</el-button>
        <el-button type="primary" @click="saveAutoRechargeSettings">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  ArrowLeft,
  Plus,
  InfoFilled,
  List,
  SetUp,
  Bell,
  Select,
  Money,
  ChatDotSquare
} from '@element-plus/icons-vue'
import { 
  getBalance,
  recharge,
  getBalanceHistory
} from '@/api/user'

export default {
  name: 'WalletPage',
  
  components: {
    ArrowLeft,
    Plus,
    InfoFilled,
    List,
    SetUp,
    Bell,
    Select,
    Money,
    ChatDotSquare
  },

  setup() {
    const userStore = useUserStore()
    const router = useRouter()
    
    // 响应式数据
    const loading = ref(false)
    const balanceInfo = ref({
      balance: 0,
      frozenBalance: 0,
      totalRecharge: 0,
      totalConsumption: 0,
      status: 'normal'
    })
    const rechargeVisible = ref(false)
    const autoRechargeVisible = ref(false)
    const selectedAmount = ref(50)
    const recharging = ref(false)
    const selectedPaymentMethod = ref('alipay')
    
    // 检查登录状态（基础API通过token自动识别用户）
    const currentUser = computed(() => userStore.userInfo)
    const isLoggedIn = computed(() => userStore.isLoggedIn)
    
    // 获取用户余额信息
    const fetchUserBalance = async () => {
      try {
        loading.value = true
        
        // 检查用户登录状态
        if (!isLoggedIn.value) {
          ElMessage.error('请先登录')
          router.push('/login')
          return
        }
        
        const response = await getBalance()
        if (response.code === 200) {
          balanceInfo.value = response.data
        } else {
          ElMessage.error(response.message || '获取余额信息失败')
        }
      } catch (error) {
        console.error('获取余额信息失败:', error)
        
        // 如果是401认证错误，跳转到登录页
        if (error.response?.status === 401 || error.message?.includes('未登录')) {
          ElMessage.error('登录已过期，请重新登录')
          router.push('/login')
        } else {
          ElMessage.error('获取余额信息失败')
        }
      } finally {
        loading.value = false
      }
    }
    
    // 获取消费统计（从余额历史中计算）
    const fetchConsumptionStats = async () => {
      try {
        const response = await getBalanceHistory({ type: 'payment', limit: 100 })
        if (response.code === 200) {
          const records = response.data.records || response.data || []
          
          // 从交易记录中计算统计信息
          let totalConsumption = 0
          let totalRecharge = 0
          let transactionCount = records.length
          
          records.forEach(record => {
            if (record.type === 'payment' || record.type === 'consume') {
              totalConsumption += Math.abs(record.amount || 0)
            } else if (record.type === 'recharge') {
              totalRecharge += (record.amount || 0)
            }
          })
          
          balanceInfo.value.totalConsumption = totalConsumption
          balanceInfo.value.totalRecharge = totalRecharge
          balanceInfo.value.transactionCount = transactionCount
        }
      } catch (error) {
        console.error('获取消费统计失败:', error)
        // 设置默认值避免显示错误
        balanceInfo.value.totalConsumption = 0
        balanceInfo.value.totalRecharge = 0
        balanceInfo.value.transactionCount = 0
      }
    }
    
    // 处理充值
    const handleRecharge = async () => {
      if (selectedAmount.value < 10) {
        ElMessage.warning('充值金额不能低于10元')
        return
      }

      recharging.value = true

      try {
        const response = await recharge({
          amount: selectedAmount.value, 
          paymentMethod: selectedPaymentMethod.value
        })
        
        if (response.code === 200) {
          ElMessage.success('充值订单创建成功')
          rechargeVisible.value = false
          // 刷新余额信息
          await fetchUserBalance()
        } else {
          ElMessage.error(response.message || '充值失败')
        }
      } catch (error) {
        console.error('充值失败:', error)
        ElMessage.error('充值失败，请重试')
      } finally {
        recharging.value = false
      }
    }
    
    // 导航到其他页面
    const navigateTo = (path) => {
      router.push(path)
    }
    
    // 组件挂载时获取数据
    onMounted(() => {
      fetchUserBalance()
      fetchConsumptionStats()
    })
    
    return {
      loading,
      balanceInfo,
      rechargeVisible,
      autoRechargeVisible,
      selectedAmount,
      recharging,
      selectedPaymentMethod,
      handleRecharge,
      navigateTo,
      fetchUserBalance
    }
  },

  data() {
    return {
      lowBalanceThreshold: 20,

      // 快捷功能配置
      quickActions: [
        { name: '交易记录', icon: 'List', handler: () => this.navigateTo('/student/transaction-list') },
        { name: '自动充值', icon: 'SetUp', handler: this.showAutoRechargeSettings },
        { name: '余额提醒', icon: 'Bell', handler: this.showBalanceAlert }
      ],

      // 充值金额选项
      rechargeOptions: [20, 50, 100, 200, 300, 500],

      // 支付方式
      paymentMethods: [
        { 
          id: 'alipay', 
          name: '支付宝支付', 
          icon: 'Money',
          color: '#1677FF'
        },
        { 
          id: 'wechat', 
          name: '微信支付', 
          icon: 'ChatDotSquare',
          color: '#07C160'
        }
      ],

      // 充值说明
      rechargeNotices: [
        '单次充值金额不低于10元',
        '充值满100元赠送5元',
        '赠送金额将在充值成功后立即到账',
        '充值金额实时到账，可用于校园内消费'
      ],

      // 自动充值表单
      autoRechargeForm: {
        enabled: false,
        threshold: 20,
        amount: 50
      },

      // 支付状态
      paymentStatus: {
        loading: false,
        error: null
      }
    }
  },

  methods: {
    handleBack() {
      this.$router.back()
    },

    showRechargeDialog() {
      this.rechargeVisible = true
    },

    closeRechargeDialog() {
      this.rechargeVisible = false
      this.selectedAmount = 50
    },

    handleAmountSelect(amount) {
      this.selectedAmount = amount
    },

    calculateBonus(amount) {
      return Math.floor(amount/100) * 5
    },

    selectPaymentMethod(methodId) {
      this.selectedPaymentMethod = methodId
    },

    showAutoRechargeSettings() {
      this.autoRechargeVisible = true
    },

    closeAutoRechargeDialog() {
      this.autoRechargeVisible = false
    },

    saveAutoRechargeSettings() {
      ElMessage.success('设置已保存')
      this.closeAutoRechargeDialog()
    },

    showBalanceAlert() {
      ElMessageBox.alert('余额提醒功能正在开发中', '提示')
    }
  }
}
</script>
<style scoped>
.wallet-page {
  padding: 8px;
  background: #f5f7fa;
  max-width: 800px;
  margin: 0 auto;
  min-height: 100vh;
}

.page-header {
  display: flex;
  align-items: center;
  padding: 8px 0;
  background: white;
  border-radius: 8px;
  margin-bottom: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.back-btn {
  padding: 6px 12px;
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

.balance-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 12px;
  position: relative;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(102, 126, 234, 0.3);
}

.balance-card::before {
  content: '';
  position: absolute;
  top: -50%;
  right: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle, rgba(255,255,255,0.1) 0%, transparent 70%);
  animation: shimmer 3s ease-in-out infinite;
}

@keyframes shimmer {
  0%, 100% { transform: rotate(0deg); }
  50% { transform: rotate(180deg); }
}

.balance-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.balance-header .label {
  font-size: 13px;
  opacity: 0.9;
}

.balance-header .el-button {
  color: white;
  border-color: rgba(255, 255, 255, 0.3);
  font-size: 12px;
  height: 28px;
  padding: 0 12px;
}

.balance-amount {
  font-size: 28px;
  font-weight: bold;
  margin: 8px 0;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}

.balance-tips {
  display: flex;
  align-items: center;
  font-size: 11px;
  opacity: 0.8;
  margin-top: 8px;
}

.balance-tips .el-icon {
  margin-right: 4px;
  font-size: 12px;
}

.quick-actions {
  background: white;
  border-radius: 10px;
  padding: 12px;
  margin: 12px 0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 12px 8px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  text-align: center;
}

.action-item:hover {
  background: #f0f7ff;
  transform: translateY(-2px);
}

.action-item .el-icon {
  font-size: 20px;
  color: #409eff;
  margin-bottom: 6px;
}

.action-item span {
  font-size: 12px;
  color: #606266;
  font-weight: 500;
}

.recharge-section {
  background: white;
  border-radius: 10px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  margin-bottom: 12px;
}

.recharge-section h3 {
  margin: 0 0 12px;
  font-size: 15px;
  color: #303133;
  font-weight: 600;
}

.recharge-options {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
  padding: 0;
  margin: 12px 0;
}

.recharge-option {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 12px 8px;
  border: 2px solid #e4e7ed;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  position: relative;
  background: white;
}

.recharge-option:hover {
  border-color: #409eff;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.2);
}

.recharge-option.active {
  border-color: #409eff;
  background: linear-gradient(135deg, #f0f7ff 0%, #e6f2ff 100%);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
}

.recharge-option .amount {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
}

.recharge-option .bonus {
  font-size: 10px;
  color: #f56c6c;
  background: #fef0f0;
  padding: 2px 6px;
  border-radius: 10px;
  font-weight: 500;
}

.recharge-button {
  width: 100%;
  height: 40px;
  margin-top: 12px;
  font-size: 14px;
  font-weight: 600;
  background: linear-gradient(135deg, #409eff 0%, #1890ff 100%);
  border: none;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
}

.recharge-notice {
  background: white;
  border-radius: 10px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.recharge-notice h3 {
  margin: 0 0 12px;
  font-size: 15px;
  color: #303133;
  font-weight: 600;
}

.recharge-notice ul {
  margin: 0;
  padding: 0 0 0 16px;
  list-style: none;
}

.recharge-notice li {
  position: relative;
  font-size: 12px;
  color: #606266;
  line-height: 1.5;
  margin-bottom: 6px;
  padding-left: 12px;
}

.recharge-notice li::before {
  content: '•';
  position: absolute;
  left: 0;
  color: #409eff;
  font-weight: bold;
}

/* 对话框样式优化 */
:deep(.el-dialog) {
  border-radius: 12px;
}

:deep(.el-dialog__header) {
  padding: 16px 20px 8px;
  border-bottom: 1px solid #f0f0f0;
}

:deep(.el-dialog__body) {
  padding: 16px 20px;
}

.recharge-dialog-content {
  text-align: center;
}

.amount-display {
  margin-bottom: 20px;
}

.amount-display .currency {
  font-size: 20px;
  color: #909399;
  margin-right: 4px;
}

.amount-display .amount {
  font-size: 32px;
  font-weight: bold;
  color: #409eff;
}

.bonus-info {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  margin-bottom: 20px;
  color: #f56c6c;
  font-size: 13px;
  font-weight: 500;
}

.payment-methods {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.method-item {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  border: 2px solid #e4e7ed;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.method-item:hover {
  border-color: #409eff;
  background: #f0f7ff;
}

.method-item.active {
  border-color: #409eff;
  background: linear-gradient(135deg, #f0f7ff 0%, #e6f2ff 100%);
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.2);
}

.payment-icon {
  font-size: 20px;
  margin-right: 12px;
}

.method-item span {
  flex: 1;
  font-size: 14px;
  color: #303133;
  font-weight: 500;
}

.payment-error {
  color: #f56c6c;
  font-size: 12px;
  text-align: center;
  margin-top: 8px;
  padding: 8px;
  background: #fef0f0;
  border-radius: 6px;
}

:deep(.el-dialog__footer) {
  padding: 12px 20px 16px;
  border-top: 1px solid #f0f0f0;
}

:deep(.el-dialog__footer .el-button) {
  height: 36px;
  padding: 0 20px;
  font-size: 13px;
}

/* 移动端优化 */
@media (max-width: 768px) {
  .wallet-page {
    padding: 6px;
  }

  .page-header {
    padding: 6px 8px;
    margin-bottom: 6px;
  }

  .page-title {
    font-size: 15px;
  }

  .balance-card {
    padding: 14px;
    margin-bottom: 10px;
  }

  .balance-amount {
    font-size: 24px;
  }

  .quick-actions {
    padding: 10px;
    margin: 10px 0;
  }

  .action-item {
    padding: 10px 6px;
  }

  .action-item .el-icon {
    font-size: 18px;
    margin-bottom: 4px;
  }

  .action-item span {
    font-size: 11px;
  }

  .recharge-section, .recharge-notice {
    padding: 12px;
    margin-bottom: 10px;
  }

  .recharge-section h3, .recharge-notice h3 {
    font-size: 14px;
    margin-bottom: 10px;
  }

  .recharge-options {
    gap: 6px;
    margin: 10px 0;
  }

  .recharge-option {
    padding: 10px 6px;
  }

  .recharge-option .amount {
    font-size: 14px;
  }

  .recharge-button {
    height: 36px;
    font-size: 13px;
    margin-top: 10px;
  }
}

@media (max-width: 480px) {
  .wallet-page {
    padding: 4px;
  }

  .page-header {
    padding: 4px 6px;
  }

  .page-title {
    font-size: 14px;
  }

  .balance-card {
    padding: 12px;
    margin-bottom: 8px;
  }

  .balance-amount {
    font-size: 22px;
  }

  .quick-actions {
    padding: 8px;
    margin: 8px 0;
  }

  .action-item {
    padding: 8px 4px;
  }

  .recharge-section, .recharge-notice {
    padding: 10px;
    margin-bottom: 8px;
  }

  .recharge-options {
    grid-template-columns: repeat(2, 1fr);
    gap: 6px;
  }

  .recharge-option {
    padding: 8px 4px;
  }

  .recharge-option .amount {
    font-size: 13px;
  }

  .recharge-option .bonus {
    font-size: 9px;
    padding: 1px 4px;
  }
}
</style>