<template>
  <div class="bank-accounts-container">
    <!-- 页面标题栏 -->
    <div class="page-header">
      <el-button class="back-button" link @click="handleBack">
        <el-icon><ArrowLeft /></el-icon>
      </el-button>
      <span class="page-title">收款账户</span>
      <el-button class="add-button" link @click="handleAdd">
        <el-icon><Plus /></el-icon>
      </el-button>
    </div>

    <!-- 账户列表 -->
    <div v-loading="pageLoading" element-loading-text="加载中..." element-loading-background="rgba(0, 0, 0, 0.3)" class="loading-container">
      <div v-if="accounts.length > 0" class="accounts-list">
        <div v-for="account in accounts" :key="account.id" class="account-item">
          <div class="account-info">
            <div class="bank-icon-wrapper">
              <img :src="account.icon || '/icons/default.png'" :alt="account.bankName || account.label" class="bank-icon">
            </div>
            <div class="account-detail">
              <div class="bank-name">{{ account.bankName || account.label }}</div>
              <div class="account-number">{{ account.accountNumber }}</div>
              <div v-if="account.holderName" class="holder-name">{{ account.holderName }}</div>
            </div>
          </div>
          <div class="account-actions">
            <el-tag 
              v-if="account.isDefault" 
              size="small" 
              type="success"
              class="default-tag">
              默认
            </el-tag>
            <el-dropdown trigger="click" @command="(cmd) => handleCommand(cmd, account)" placement="bottom-end">
              <el-button type="primary" link class="more-button">
                <el-icon><More /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item 
                    v-if="!account.isDefault"
                    command="setDefault"
                    class="dropdown-item">
                    <el-icon><Check /></el-icon>
                    设为默认
                  </el-dropdown-item>
                  <el-dropdown-item command="delete" class="danger dropdown-item">
                    <el-icon><Delete /></el-icon>
                    删除账户
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <el-empty 
        v-else 
        description="暂无绑定账户" 
        :image-size="120">
        <template #description>
          <p class="empty-description">您还没有添加任何收款账户</p>
          <p class="empty-tip">添加银行卡、支付宝或微信，方便您收款提现</p>
        </template>
        <el-button type="primary" @click="handleAdd" class="add-account-btn">
          <el-icon><Plus /></el-icon>
          添加账户
        </el-button>
      </el-empty>
    </div>

    <!-- 添加账户对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="90%"
      :close-on-click-modal="false"
      class="add-account-dialog">
      <div class="account-type-selector" v-if="step === 1">
        <div 
          v-for="type in accountTypes" 
          :key="type.value"
          class="type-item"
          :class="{ active: selectedType === type.value, [type.value]: true }"
          @click="selectAccountType(type.value)">
          <div class="type-icon-wrapper">
            <el-icon class="type-icon">
              <component :is="type.icon" />
            </el-icon>
          </div>
          <span class="type-name">{{ type.label }}</span>
          <div v-if="selectedType === type.value" class="selected-indicator">
            <el-icon><Check /></el-icon>
          </div>
        </div>
      </div>

      <el-form
        v-else
        ref="formRef"
        :model="form"
        :rules="rules"
        label-position="top">
        <template v-if="selectedType === 'bank'">
          <el-form-item label="开户银行" prop="bankName">
            <el-select v-model="form.bankName" placeholder="请选择开户银行">
              <el-option
                v-for="bank in bankList"
                :key="bank.code"
                :label="bank.name"
                :value="bank.code">
                {{ bank.name }}
              </el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="持卡人姓名" prop="holderName">
            <el-input v-model="form.holderName" placeholder="请输入持卡人姓名" />
          </el-form-item>
          <el-form-item label="银行卡号" prop="accountNumber">
            <el-input v-model="form.accountNumber" placeholder="请输入银行卡号" />
          </el-form-item>
        </template>

        <template v-if="selectedType === 'alipay'">
          <el-form-item label="支付宝账号" prop="alipayAccount">
            <el-input v-model="form.alipayAccount" placeholder="请输入支付宝账号" />
          </el-form-item>
          <el-form-item label="真实姓名" prop="realName">
            <el-input v-model="form.realName" placeholder="请输入真实姓名" />
          </el-form-item>
        </template>

        <template v-if="selectedType === 'wechat'">
          <div class="wechat-bind-tip">
            <el-alert
              title="请使用微信扫描下方二维码进行账号绑定"
              type="info"
              :closable="false"
              center>
            </el-alert>
            <div class="qrcode-container">
              <el-image 
                :src="wechatQRCode" 
                fit="contain"
                class="qrcode"
                :preview-src-list="[wechatQRCode]">
                <template #error>
                  <div class="qrcode-placeholder">
                    <el-icon :size="40"><Warning /></el-icon>
                    <span>二维码加载失败</span>
                  </div>
                </template>
              </el-image>
            </div>
          </div>
        </template>
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="handlePrevStep" v-if="step === 2">上一步</el-button>
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button 
            type="primary" 
            @click="handleNextStep"
            :loading="loading">
            {{ step === 1 ? '下一步' : '确认绑定' }}
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'
import {
  ArrowLeft,
  Plus,
  More,
  Money,
  ChatDotRound,
  CreditCard,
  Warning,
  Check,
  Delete
} from '@element-plus/icons-vue'
import {
  getWindowBankCards,
  addBankCard,
  addAlipayAccount,
  addWechatAccount,
  setDefaultBankCard,
  deleteBankCard
} from '@/api/withdraw'
import { formatBankCardList } from '@/utils/bankUtils'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

// 响应式数据
const accounts = ref([])
const loading = ref(false)
const pageLoading = ref(true)

// 账户类型选项
const accountTypes = [
  { label: '银行卡', value: 'bank', icon: 'CreditCard' },
  { label: '支付宝', value: 'alipay', icon: 'Money' },
  { label: '微信', value: 'wechat', icon: 'ChatDotRound' }
]

// 银行列表
const bankList = [
  { code: 'ICBC', name: '工商银行' },
  { code: 'ABC', name: '农业银行' },
  { code: 'BOC', name: '中国银行' },
  { code: 'CCB', name: '建设银行' },
  { code: 'CMB', name: '招商银行' },
  { code: 'PSBC', name: '邮政储蓄银行' },
  { code: 'COMM', name: '交通银行' },
  { code: 'SPDB', name: '浦发银行' },
  { code: 'CMBC', name: '民生银行' },
  { code: 'CIB', name: '兴业银行' }
]

// 表单数据
const dialogVisible = ref(false)
const step = ref(1)
const selectedType = ref('')
const formRef = ref(null)

const form = reactive({
  bankName: '',
  holderName: '',
  accountNumber: '',
  alipayAccount: '',
  realName: ''
})

const rules = {
  bankName: [{ required: true, message: '请选择开户银行' }],
  holderName: [{ required: true, message: '请输入持卡人姓名' }],
  accountNumber: [
    { required: true, message: '请输入银行卡号' },
    { pattern: /^\d{16,19}$/, message: '请输入正确的银行卡号' }
  ],
  alipayAccount: [
    { required: true, message: '请输入支付宝账号' },
    { type: 'email', message: '请输入正确的邮箱格式' }
  ],
  realName: [{ required: true, message: '请输入真实姓名' }]
}

const dialogTitle = computed(() => {
  if (step.value === 1) return '添加收款账户'
  return selectedType.value === 'bank' ? '添加银行卡' : 
         selectedType.value === 'alipay' ? '绑定支付宝' : '绑定微信'
})

const wechatQRCode = 'https://example.com/wechat-qr.png'

// 加载银行卡列表
const loadBankCards = async () => {
  try {
    pageLoading.value = true
    
    // 确保用户信息已初始化
    if (!userStore.userInfo) {
      await userStore.initUserInfo()
    }
    
    // 检查用户是否有窗口权限
    if (!userStore.hasWindowAccess()) {
      ElMessage.warning('您当前未分配到任何窗口，无法使用银行卡功能')
      return
    }
    
    const result = await getWindowBankCards()
    
    if (result.code === 200) {
      accounts.value = formatBankCardList(result.data || [])
    } else {
      ElMessage.error(result.message || '加载银行卡列表失败')
    }
  } catch (error) {
    console.error('加载银行卡列表失败：', error)
    ElMessage.error('加载银行卡列表失败，请刷新重试')
  } finally {
    pageLoading.value = false
  }
}

// 处理返回
const handleBack = () => {
  router.push('/m/admin/profile')
}

// 处理添加账户
const handleAdd = () => {
  step.value = 1
  selectedType.value = ''
  dialogVisible.value = true
  if (formRef.value) {
    formRef.value.resetFields()
  }
}

// 选择账户类型
const selectAccountType = (type) => {
  selectedType.value = type
}

// 处理下一步
const handleNextStep = async () => {
  if (step.value === 1) {
    if (!selectedType.value) {
      ElMessage.warning('请选择账户类型')
      return
    }
    step.value = 2
    return
  }

  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    loading.value = true
    
    let result
    
    if (selectedType.value === 'bank') {
      result = await addBankCard({
        bankName: form.bankName,
        bankCode: form.bankName,
        accountNumber: form.accountNumber,
        holderName: form.holderName,
        accountType: 'bank'
      })
    } else if (selectedType.value === 'alipay') {
      result = await addAlipayAccount({
        alipayAccount: form.alipayAccount,
        realName: form.realName
      })
    } else if (selectedType.value === 'wechat') {
      result = await addWechatAccount({
        wechatOpenId: 'mock-openid', // 实际应该从微信授权获取
        realName: form.realName || '微信用户'
      })
    }
    
    if (result && result.code === 200) {
      ElMessage.success('添加成功')
      dialogVisible.value = false
      step.value = 1
      
      // 重新加载银行卡列表
      await loadBankCards()
    } else {
      ElMessage.error(result?.message || '添加失败')
    }
    
  } catch (error) {
    console.error('添加失败：', error)
    ElMessage.error('添加失败，请重试')
  } finally {
    loading.value = false
  }
}

// 处理上一步
const handlePrevStep = () => {
  step.value = 1
}

// 处理账户操作
const handleCommand = async (command, account) => {
  if (command === 'setDefault') {
    try {
      const result = await setDefaultBankCard(account.id)
      
      if (result.code === 200) {
        ElMessage.success('设置成功')
        // 重新加载银行卡列表
        await loadBankCards()
      } else {
        ElMessage.error(result.message || '设置失败')
      }
    } catch (error) {
      console.error('设置默认失败：', error)
      ElMessage.error('设置失败，请重试')
    }
  } else if (command === 'delete') {
    try {
      await ElMessageBox.confirm(
        '确定要删除该账户吗？',
        '提示',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }
      )
      
      const result = await deleteBankCard(account.id)
      
      if (result.code === 200) {
        ElMessage.success('删除成功')
        // 重新加载银行卡列表
        await loadBankCards()
      } else {
        ElMessage.error(result.message || '删除失败')
      }
    } catch (error) {
      if (error !== 'cancel') {
        console.error('删除失败：', error)
        ElMessage.error('删除失败，请重试')
      }
    }
  }
}

// 组件挂载时加载数据
onMounted(() => {
  loadBankCards()
})
</script>

<style scoped>
.bank-accounts-container {
  padding: 0;
  background: #f8f9fa;
  min-height: 100vh;
}

.page-header {
  position: sticky;
  top: 0;
  z-index: 100;
  background: #fff;
  height: 44px;
  display: flex;
  align-items: center;
  padding: 0 4px;
  box-shadow: 0 1px 2px rgba(0,0,0,0.05);
}

.back-button {
  font-size: 20px;
  height: 44px;
  color: #2c3e50;
}

.page-title {
  font-size: 16px;
  font-weight: 500;
  color: #2c3e50;
  flex: 1;
  text-align: center;
  margin-right: 40px;
}

.add-button {
  font-size: 20px;
  height: 44px;
  color: #2c3e50;
  position: absolute;
  right: 4px;
}

.loading-container {
  padding: 16px;
  min-height: 300px;
}

.accounts-list {
  padding: 16px;
}

.account-item {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 12px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
}

.account-info {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
}

.bank-icon-wrapper {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  border-radius: 6px;
  background: #f5f7fa;
}

.bank-icon {
  width: 24px;
  height: 24px;
  object-fit: contain;
  border-radius: 4px;
}

.account-detail {
  display: flex;
  flex-direction: column;
  gap: 2px;
  flex: 1;
}

.bank-name {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  line-height: 1.4;
}

.account-number {
  font-size: 12px;
  color: #909399;
  line-height: 1.4;
}

.holder-name {
  font-size: 12px;
  color: #909399;
  line-height: 1.4;
  font-style: italic;
}

.account-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.default-tag {
  font-size: 12px;
  height: 20px;
  padding: 0 6px;
  border-radius: 4px;
}

.more-button {
  padding: 4px;
  border-radius: 6px;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.more-button:hover {
  background: #f5f7fa;
}

/* 下拉菜单项样式 */
.dropdown-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 16px;
}

/* 空状态优化 */
:deep(.el-empty) {
  padding: 60px 20px 40px;
  background: #fff;
  margin: 16px;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
}

:deep(.el-empty__image) {
  width: 80px;
  height: 80px;
}

.empty-description {
  margin: 0 0 8px 0;
  color: #606266;
  font-size: 14px;
  font-weight: 500;
}

.empty-tip {
  margin: 0 0 20px 0;
  color: #909399;
  font-size: 13px;
  line-height: 1.5;
}

.add-account-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  border-radius: 8px;
  padding: 8px 16px;
}

/* 账户类型选择器样式 */
.account-type-selector {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
  padding: 0 12px;
}

.type-item {
  background: #f5f7fa;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  transition: all 0.2s ease;
  border: 2px solid transparent;
  position: relative;
}

.type-item:hover {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}

.type-item.active {
  background: #fff;
  border-color: #409EFF;
  box-shadow: 0 2px 12px rgba(64, 158, 255, 0.15);
}

.type-icon-wrapper {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.8);
  transition: all 0.2s ease;
}

.type-item.active .type-icon-wrapper {
  background: #fff;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.2);
}

.type-icon {
  font-size: 24px;
  color: #909399;
  transition: color 0.2s ease;
}

.type-item.active .type-icon {
  color: #409EFF;
}

.type-item.bank .type-icon {
  color: #409EFF;
}

.type-item.alipay .type-icon {
  color: #1677ff;
}

.type-item.wechat .type-icon {
  color: #07c160;
}

.type-name {
  font-size: 14px;
  color: #606266;
  font-weight: 400;
  margin-top: 4px;
}

.type-item.active .type-name {
  color: #409EFF;
  font-weight: 500;
}

.selected-indicator {
  position: absolute;
  top: 8px;
  right: 8px;
  width: 16px;
  height: 16px;
  background: #409EFF;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 10px;
}

/* 微信绑定样式 */
.wechat-bind-tip {
  text-align: center;
  padding: 20px 0;
}

.qrcode-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

.qrcode {
  width: 200px;
  height: 200px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.qrcode-placeholder {
  width: 200px;
  height: 200px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
  color: #909399;
  border-radius: 8px;
  border: 1px dashed #d9d9d9;
}

.qrcode-placeholder span {
  margin-top: 8px;
  font-size: 14px;
}

/* 对话框样式 */
:deep(.el-dialog) {
  margin: 20px auto !important;
  max-width: calc(100vw - 40px);
  border-radius: 12px;
}

:deep(.el-dialog__header) {
  padding: 20px 20px 0;
}

:deep(.el-dialog__body) {
  padding: 20px;
}

:deep(.el-dialog__footer) {
  padding: 0 20px 20px;
}

/* 表单样式统一 */
:deep(.el-form-item) {
  margin-bottom: 16px;
}

:deep(.el-form-item:last-child) {
  margin-bottom: 0;
}

:deep(.el-form-item__label) {
  font-weight: 500;
  color: #303133;
}

:deep(.el-input__wrapper) {
  border-radius: 8px;
}

:deep(.el-select .el-input__wrapper) {
  border-radius: 8px;
}

/* 下拉菜单样式 */
:deep(.el-dropdown-menu) {
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);
}

.danger {
  color: #f56c6c !important;
}

.danger:hover {
  background: #fff1f0 !important;
}

/* 安全区域适配 */
@supports (padding-bottom: env(safe-area-inset-bottom)) {
  .bank-accounts-container {
    padding-bottom: calc(12px + env(safe-area-inset-bottom));
  }
}

/* 更好的触摸体验 */
@media (hover: none) {
  .account-item:active {
    background: #f5f7fa;
    transform: scale(0.98);
    transition: all 0.1s ease;
  }
  
  .type-item:active {
    transform: scale(0.95);
    transition: all 0.1s ease;
  }
}
</style> 