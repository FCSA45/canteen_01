<template>
  <div class="profile-container">
    <!-- 头部信息卡片 -->
    <div class="profile-header">
      <div class="merchant-info">
        <el-avatar :size="64" :src="merchantInfo.image" class="merchant-avatar">
          {{ merchantInfo.name?.[0]?.toUpperCase() }}
        </el-avatar>
        <div class="merchant-detail">
          <div class="merchant-name">{{ merchantInfo.name }}</div>
          <div class="merchant-id">窗口ID: {{ merchantInfo.id }}</div>
        </div>
        <el-button class="edit-profile-btn" type="primary" link @click="handleEditProfile">
          <el-icon><Edit /></el-icon>
        </el-button>
      </div>
      
      <!-- 收入概览卡片 -->
      <div class="income-overview">
        <div class="overview-item">
          <div class="item-value">¥{{ balanceStats.balance?.toFixed(2) || '0.00' }}</div>
          <div class="item-label">账户余额</div>
        </div>
        <div class="overview-item">
          <div class="item-value">¥{{ balanceStats.todayIncome?.toFixed(2) || '0.00' }}</div>
          <div class="item-label">今日收入</div>
        </div>
        <div class="overview-item">
          <div class="item-value">¥{{ balanceStats.monthIncome?.toFixed(2) || '0.00' }}</div>
          <div class="item-label">本月收入</div>
        </div>
      </div>
    </div>

    <!-- 功能菜单 -->
    <div class="feature-section">
      <div class="section-title">账户管理</div>
      <div class="feature-grid">
        <div class="feature-item" @click="handleWithdraw">
          <el-icon><Money /></el-icon>
          <span>提现管理</span>
        </div>
        <div class="feature-item" @click="handleBankAccounts">
          <el-icon><CreditCard /></el-icon>
          <span>收款账户</span>
        </div>
        <div class="feature-item" @click="handleSecurity">
          <el-icon><Lock /></el-icon>
          <span>安全设置</span>
        </div>
        <div class="feature-item" @click="handleNotifications">
          <el-icon><Bell /></el-icon>
          <span>消息通知</span>
          <el-badge v-if="unreadCount > 0" :value="unreadCount" class="notification-badge" />
        </div>
      </div>
    </div>

    <div class="feature-section">
      <div class="section-title">商家服务</div>
      <div class="feature-list">
        <div class="list-item" @click="handleWindowManage">
          <div class="item-left">
            <el-icon><Shop /></el-icon>
            <span>窗口管理</span>
          </div>
          <el-icon class="arrow-icon"><ArrowRight /></el-icon>
        </div>
        <div class="list-item" @click="handleBusinessTime">
          <div class="item-left">
            <el-icon><Timer /></el-icon>
            <span>营业时间</span>
          </div>
          <el-icon class="arrow-icon"><ArrowRight /></el-icon>
        </div>
        <div class="list-item" @click="handlePrinterSettings">
          <div class="item-left">
            <el-icon><Printer /></el-icon>
            <span>打印机设置</span>
          </div>
          <el-icon class="arrow-icon"><ArrowRight /></el-icon>
        </div>
      </div>
    </div>

    <div class="feature-section">
      <div class="section-title">其他服务</div>
      <div class="feature-list">
        <div class="list-item" @click="handleHelp">
          <div class="item-left">
            <el-icon><QuestionFilled /></el-icon>
            <span>帮助中心</span>
          </div>
          <el-icon class="arrow-icon"><ArrowRight /></el-icon>
        </div>
        <div class="list-item" @click="handleAbout">
          <div class="item-left">
            <el-icon><InfoFilled /></el-icon>
            <span>关于我们</span>
          </div>
          <el-icon class="arrow-icon"><ArrowRight /></el-icon>
        </div>
      </div>
    </div>

    <el-button class="logout-button" type="danger" plain @click="handleLogout">退出登录</el-button>

    <!-- 编辑窗口信息对话框 -->
    <el-dialog
      v-model="editDialogVisible"
      title="编辑窗口信息"
      width="90%"
      :close-on-click-modal="false">
      <el-form
        ref="editFormRef"
        :model="editForm"
        :rules="editRules"
        label-position="top">
        <el-form-item label="窗口头像">
          <el-upload
            class="avatar-uploader"
            action="/api/upload"
            :show-file-list="false"
            :on-success="handleAvatarSuccess"
            :before-upload="beforeAvatarUpload">
            <img v-if="editForm.image" :src="editForm.image" class="avatar" />
            <div v-else class="avatar-placeholder">
              <el-icon class="avatar-uploader-icon"><Plus /></el-icon>
              <span>点击上传头像</span>
            </div>
          </el-upload>
        </el-form-item>
        <el-form-item label="窗口名称" prop="name">
          <el-input v-model="editForm.name" placeholder="请输入窗口名称" />
        </el-form-item>
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="editForm.contactPhone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="窗口描述" prop="description">
          <el-input
            v-model="editForm.description"
            type="textarea"
            rows="4"
            placeholder="请输入窗口描述" />
        </el-form-item>
        <el-form-item label="窗口类型" prop="windowType">
          <el-input v-model="editForm.windowType" placeholder="请输入窗口类型" />
        </el-form-item>
        <el-form-item label="位置描述" prop="position">
          <el-input v-model="editForm.position" placeholder="请输入位置描述" />
        </el-form-item>
        <el-form-item label="窗口状态" prop="status">
          <el-select v-model="editForm.status" placeholder="请选择窗口状态" style="width: 100%">
            <el-option label="营业中" value="open" />
            <el-option label="暂停营业" value="closed" />
            <el-option label="维护中" value="maintenance" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="editDialogVisible = false">取消</el-button>
          <el-button 
            type="primary" 
            @click="handleSaveProfile"
            :loading="loading">
            保存
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import {
  Edit,
  Money,
  CreditCard,
  Lock,
  Bell,
  Shop,
  Timer,
  Printer,
  QuestionFilled,
  InfoFilled,
  ArrowRight,
  Plus
} from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

// 响应式数据
const merchantInfo = ref({
  id: null,
  name: '',
  image: '',
  contactPhone: '',
  description: '',
  windowType: '',
  position: '',
  status: 'open'
})

const balanceStats = ref({
  balance: 0,
  todayIncome: 0,
  monthIncome: 0,
  totalIncome: 0,
  availableBalance: 0
})

const unreadCount = ref(0)
const editDialogVisible = ref(false)
const loading = ref(false)
const pageLoading = ref(false)
const editFormRef = ref(null)

// 编辑表单
const editForm = reactive({
  image: '',
  name: '',
  contactPhone: '',
  description: '',
  windowType: '',
  position: '',
  status: 'open'
})

// 表单校验规则
const editRules = {
  name: [
    { required: true, message: '请输入窗口名称', trigger: 'blur' },
    { min: 2, max: 20, message: '长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  contactPhone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ]
}

// API调用方法
const getWindowId = () => {
  const user = userStore.userInfo
  if (!user || !user.windowId) {
    ElMessage.error('获取窗口信息失败，请重新登录')
    return null
  }
  return user.windowId
}

const loadWindowInfo = async () => {
  try {
    pageLoading.value = true
    const windowId = getWindowId()
    console.log('【Profile】准备加载窗口信息，窗口ID:', windowId)
    if (!windowId) return
    
    const apiUrl = `/api/mobile/windows/${windowId}/full-info`
    console.log('【Profile】API请求URL:', apiUrl)
    
    const response = await fetch(apiUrl)
    console.log('【Profile】原始响应状态:', response.status, response.statusText)
    
    const result = await response.json()
    console.log('【Profile】API响应结果:', result)
    
    if (result.code === 200) {
      const data = result.data
      console.log('【Profile】响应数据详情:', data)
      
      // 构建窗口信息对象
      const newMerchantInfo = {
        id: data.window_id,
        name: data.window_name || '',
        image: data.image || '',
        contactPhone: data.contact_phone || '',
        description: data.description || '',
        windowType: data.window_type || '',
        position: data.position || '',
        status: data.status || 'open'
      }
      console.log('【Profile】构建的窗口信息:', newMerchantInfo)
      
      // 构建余额统计对象
      const newBalanceStats = {
        balance: data.balance || 0,
        todayIncome: data.today_income || 0,
        monthIncome: data.month_income || 0,
        totalIncome: data.total_income || 0,
        availableBalance: data.available_balance || 0
      }
      console.log('【Profile】构建的余额统计:', newBalanceStats)
      
      // 更新响应式数据
      merchantInfo.value = newMerchantInfo
      balanceStats.value = newBalanceStats
      
      console.log('【Profile】数据更新完成')
      console.log('【Profile】当前merchantInfo.value:', merchantInfo.value)
      console.log('【Profile】当前balanceStats.value:', balanceStats.value)
      
      ElMessage.success('窗口信息加载成功')
    } else {
      console.error('【Profile】API返回错误:', result.message || '获取窗口信息失败')
      ElMessage.error(result.message || '获取窗口信息失败')
    }
  } catch (error) {
    console.error('【Profile】获取窗口信息失败：', error)
    ElMessage.error('获取窗口信息失败')
  } finally {
    pageLoading.value = false
    console.log('【Profile】加载完成，pageLoading设为false')
  }
}

// 可选：使用专门的余额统计API (如果需要单独获取余额信息)
const loadBalanceStatsAlternative = async () => {
  try {
    const windowId = getWindowId()
    if (!windowId) return
    
    // 引入余额API
    // import { windowBalanceAPI } from '@/api/windowBalance'
    
    // 使用专门的余额统计API
    // const response = await windowBalanceAPI.getBalanceStats(windowId)
    // 
    // if (response.code === 200) {
    //   const stats = response.data
    //   balanceStats.value = {
    //     balance: stats.balance || 0,
    //     todayIncome: stats.todayIncome || 0,
    //     monthIncome: stats.monthIncome || 0,
    //     totalIncome: stats.totalIncome || 0,
    //     availableBalance: stats.availableBalance || 0
    //   }
    //   console.log('【Profile】使用专门余额API获取数据成功:', balanceStats.value)
    // } else {
    //   console.error('【Profile】余额API返回错误:', response.message)
    // }
    
    console.log('【Profile】备用余额API方法（当前未启用）')
  } catch (error) {
    console.error('【Profile】使用专门余额API失败：', error)
  }
}

// 处理各种点击事件
const handleEditProfile = () => {
  editDialogVisible.value = true
  editForm.image = merchantInfo.value.image
  editForm.name = merchantInfo.value.name
  editForm.contactPhone = merchantInfo.value.contactPhone
  editForm.description = merchantInfo.value.description
  editForm.windowType = merchantInfo.value.windowType
  editForm.position = merchantInfo.value.position
  editForm.status = merchantInfo.value.status
}

const handleWithdraw = () => {
  router.push('/m/admin/profile/withdraw')
}

const handleBankAccounts = () => {
  router.push('/m/admin/profile/bank-accounts')
}

const handleSecurity = () => {
  router.push('/m/admin/profile/security')
}

const handleNotifications = () => {
  router.push('/m/admin/profile/notifications')
}

const handleWindowManage = () => {
  router.push('/m/admin/profile/window')
}

const handleBusinessTime = () => {
  router.push('/m/admin/profile/business-time')
}

const handlePrinterSettings = () => {
  router.push('/m/admin/profile/printer')
}

const handleHelp = () => {
  router.push('/m/admin/profile/help')
}

const handleAbout = () => {
  router.push('/m/admin/profile/about')
}

const handleLogout = async () => {
  try {
    await ElMessageBox.confirm(
      '确定要退出登录吗？',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    // 清除登录信息
    userStore.logout()
    // 跳转到登录页
    router.push('/login')
    ElMessage.success('已退出登录')
  } catch {
    // 用户取消退出
  }
}

// 头像上传相关方法
const handleAvatarSuccess = (response) => {
  if (response.code === 0 || response.status === 'success') {
    editForm.image = response.url || response.data.url
    ElMessage.success('头像上传成功')
  } else {
    ElMessage.error(response.message || '头像上传失败')
  }
}

const beforeAvatarUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isImage) {
    ElMessage.error('上传头像图片只能是图片格式!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('上传头像图片大小不能超过 2MB!')
    return false
  }
  
  // 显示上传前的预览图
  const reader = new FileReader()
  reader.readAsDataURL(file)
  reader.onload = () => {
    // 临时预览
    editForm.image = reader.result
  }
  
  return true
}

// 保存窗口信息
const handleSaveProfile = async () => {
  if (!editFormRef.value) return
  
  try {
    await editFormRef.value.validate()
    loading.value = true
    
    const windowId = getWindowId()
    if (!windowId) return
    
    const response = await fetch(`/api/mobile/windows/${windowId}`, {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({
        name: editForm.name,
        contactPhone: editForm.contactPhone,
        description: editForm.description,
        windowType: editForm.windowType,
        position: editForm.position,
        status: editForm.status,
        image: editForm.image
      })
    })
    
    const result = await response.json()
    
    if (result.code === 200) {
      // 更新本地数据
      merchantInfo.value = {
        ...merchantInfo.value,
        name: editForm.name,
        contactPhone: editForm.contactPhone,
        description: editForm.description,
        windowType: editForm.windowType,
        position: editForm.position,
        status: editForm.status,
        image: editForm.image
      }
      
      ElMessage.success('窗口信息更新成功')
      editDialogVisible.value = false
    } else {
      ElMessage.error(result.message || '更新窗口信息失败')
    }
  } catch (error) {
    console.error('更新窗口信息失败：', error)
    ElMessage.error('更新窗口信息失败')
  } finally {
    loading.value = false
  }
}

// 页面加载时初始化数据
onMounted(() => {
  loadWindowInfo()
})
</script>

<style scoped>
.profile-container {
  min-height: 100vh;
  background: #f8f9fa;
  padding: 16px;
  padding-bottom: calc(76px + env(safe-area-inset-bottom));
}

.profile-header {
  background: linear-gradient(135deg, #ffd000, #ffbb00);
  border-radius: 16px;
  padding: 20px;
  margin-bottom: 16px;
  color: #2c3e50;
}

.merchant-info {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  position: relative;
}

.merchant-avatar {
  border: 2px solid rgba(255, 255, 255, 0.8);
  background: #fff;
  color: #e17b00;
  font-weight: 600;
}

.merchant-detail {
  margin-left: 16px;
  flex: 1;
}

.merchant-name {
  font-size: 20px;
  font-weight: 600;
  color: rgba(0, 0, 0, 0.9);
  margin-bottom: 4px;
}

.merchant-id {
  font-size: 13px;
  color: rgba(0, 0, 0, 0.6);
}

.edit-profile-btn {
  position: absolute;
  right: 0;
  top: 50%;
  transform: translateY(-50%);
  font-size: 18px;
  color: rgba(0, 0, 0, 0.7);
}

.income-overview {
  display: flex;
  justify-content: space-between;
  background: rgba(255, 255, 255, 0.9);
  border-radius: 12px;
  padding: 16px;
}

.overview-item {
  flex: 1;
  text-align: center;
}

.item-value {
  font-size: 18px;
  font-weight: 600;
  color: rgba(0, 0, 0, 0.9);
  margin-bottom: 4px;
}

.item-label {
  font-size: 12px;
  color: rgba(0, 0, 0, 0.6);
}

.feature-section {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 12px;
}

.section-title {
  font-size: 15px;
  font-weight: 500;
  color: rgba(0, 0, 0, 0.85);
  margin-bottom: 16px;
}

.feature-grid {
  display: flex;
  justify-content: space-between;
  gap: 8px;
  padding: 4px 0;
}

.feature-item {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  padding: 12px 4px;
  cursor: pointer;
  border-radius: 8px;
  transition: all 0.2s ease;
  position: relative;
}

.feature-item:active {
  background: #f5f7fa;
}

.feature-item .el-icon {
  font-size: 22px;
  color: #e17b00;
}

.feature-item span {
  font-size: 12px;
  color: rgba(0, 0, 0, 0.75);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  width: 100%;
  text-align: center;
}

.notification-badge {
  position: absolute;
  top: 8px;
  right: 16px;
}

.feature-list {
  display: flex;
  flex-direction: column;
}

.list-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 0;
  cursor: pointer;
  transition: all 0.2s ease;
}

.list-item:not(:last-child) {
  border-bottom: 1px solid rgba(0, 0, 0, 0.05);
}

.item-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.item-left .el-icon {
  font-size: 18px;
  color: #e17b00;
}

.item-left span {
  font-size: 14px;
  color: rgba(0, 0, 0, 0.85);
}

.arrow-icon {
  color: rgba(0, 0, 0, 0.25);
  transition: transform 0.2s ease;
}

.list-item:active .arrow-icon {
  transform: translateX(4px);
}

.logout-button {
  width: 100%;
  margin-top: 24px;
  --el-button-hover-bg-color: #fff1f0;
  --el-button-hover-border-color: #ff4d4f;
}

@supports (padding-bottom: env(safe-area-inset-bottom)) {
  .profile-container {
    padding-bottom: calc(92px + env(safe-area-inset-bottom));
  }
}

/* 头像上传样式 */
.avatar-uploader {
  border: 1px dashed rgba(0,0,0,0.15);
  border-radius: 16px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  width: 120px;
  height: 120px;
  display: flex;
  justify-content: center;
  align-items: center;
  background: #fff;
  transition: all 0.3s ease;
}

.avatar-uploader:hover {
  border-color: #ffa600;
  background: #fffbf0;
}

.avatar-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  color: rgba(0,0,0,0.45);
  transition: transform 0.2s ease;
}

.avatar-uploader:hover .avatar-placeholder {
  transform: scale(1.05);
  color: #e17b00;
}

.avatar-uploader-icon {
  font-size: 32px;
  margin-bottom: 8px;
}

.avatar {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.avatar:hover {
  transform: scale(1.02);
}

/* 对话框样式 */
:deep(.el-dialog) {
  border-radius: 16px;
  overflow: hidden;
}

:deep(.el-dialog__header) {
  padding: 20px 20px 12px;
  margin: 0;
  border-bottom: 1px solid #f0f0f0;
}

:deep(.el-dialog__title) {
  font-weight: 600;
  font-size: 16px;
}

:deep(.el-dialog__body) {
  padding: 24px 20px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}
</style> 