<template>
  <div class="profile-container">
    <div class="profile-header">
      <div class="merchant-info">
        <el-avatar :size="64" :src="userInfo.avatar" class="merchant-avatar" @error="handleAvatarError">
          {{ userInfo.name && userInfo.name.length > 0 ? userInfo.name.charAt(0) : '用' }}
        </el-avatar>
        <div class="merchant-detail">
          <div class="merchant-name">{{ userInfo.name || '未设置姓名' }}</div>
          <div class="merchant-id">学号: {{ userInfo.studentId || '未设置' }}</div>
          <div class="registration-date">注册日期: {{ userInfo.registrationDate || '未知' }}</div>
        </div>
        <el-button class="edit-profile-btn" type="primary" link @click="navigateToEditProfile">
          <el-icon><Edit /></el-icon>
        </el-button>
      </div>
      <div class="income-overview">
        <div class="overview-item">
          <div class="item-value">¥{{ (userInfo.balance || 0).toFixed(2) }}</div>
          <div class="item-label">账户余额</div>
        </div>
        <div class="overview-item">
          <div class="item-value">{{ userInfo.points || 0 }}</div>
          <div class="item-label">积分</div>
        </div>
      </div>
    </div>

    <!-- 主要功能区域 -->
    <div class="feature-section main-features">
      <div class="section-title">常用功能</div>
      <div class="feature-grid">
        <div class="feature-item primary" @click="navigateTo('/student/wallet')">
          <div class="icon-container wallet">
            <el-icon class="menu-icon"><WalletFilled /></el-icon>
          </div>
          <span>我的钱包</span>
        </div>
        <div class="feature-item primary" @click="navigateTo('/student/transactions')">
          <div class="icon-container transactions">
            <el-icon class="menu-icon"><Document /></el-icon>
          </div>
          <span>消费记录</span>
        </div>
        <div class="feature-item primary" @click="navigateTo('/student/favorites')">
          <div class="icon-container favorites">
            <el-icon class="menu-icon"><StarFilled /></el-icon>
          </div>
          <span>我的收藏</span>
        </div>
        <div class="feature-item primary" @click="navigateTo('/student/reviews')">
          <div class="icon-container reviews">
            <el-icon class="menu-icon"><ChatDotSquare /></el-icon>
          </div>
          <span>历史评价</span>
          <el-badge v-if="unreadCount > 0" :value="unreadCount" class="notification-badge" />
        </div>
      </div>
    </div>

    <!-- 积分与优惠 -->
    <div class="feature-section points-section">
      <div class="section-title">积分与反馈</div>
      <div class="feature-grid">
        <div class="feature-item" @click="navigateTo('/student/points-history')">
          <div class="icon-container points">
            <el-icon class="menu-icon"><Histogram /></el-icon>
          </div>
          <span>积分历史</span>
        </div>
        <div class="feature-item" @click="navigateTo('/student/points-rules')">
          <div class="icon-container rules">
            <el-icon class="menu-icon"><Document /></el-icon>
          </div>
          <span>积分规则</span>
        </div>
        <div class="feature-item" @click="navigateTo('/student/points-exchange')">
          <div class="icon-container exchange">
            <el-icon class="menu-icon"><Present /></el-icon>
          </div>
          <span>积分兑换</span>
        </div>
        <div class="feature-item" @click="navigateTo('/student/submit-feedback')">
          <div class="icon-container feedback">
            <el-icon class="menu-icon"><EditPen /></el-icon>
          </div>
          <span>提交建议</span>
        </div>
      </div>
    </div>

    <!-- 设置和系统 -->
    <div class="feature-section settings-section">
      <div class="section-title">设置与系统</div>
      <div class="feature-grid">
        <div class="feature-item" @click="navigateTo('/student/community/identity-manager')">
          <div class="icon-container identity">
            <el-icon class="menu-icon"><User /></el-icon>
          </div>
          <span>身份管理</span>
        </div>
        <div class="feature-item" @click="navigateTo('/student/about-us')">
          <div class="icon-container about">
            <el-icon class="menu-icon"><InfoFilled /></el-icon>
          </div>
          <span>关于我们</span>
        </div>
        <div class="feature-item" @click="navigateTo('/student/feedback-list')">
          <div class="icon-container feedback-list">
            <el-icon class="menu-icon"><Document /></el-icon>
          </div>
          <span>我的建议</span>
        </div>
      </div>
    </div>

    <!-- 账号安全 -->
    <div class="feature-section account-section">
      <div class="section-title">账号安全</div>
      <div class="feature-grid">
        <div class="feature-item" @click="navigateTo('/student/change-password')">
          <div class="icon-container password">
            <el-icon class="menu-icon"><Edit /></el-icon>
          </div>
          <span>修改密码</span>
        </div>
        <div class="feature-item" @click="navigateTo('/student/payment-password')">
          <div class="icon-container payment-password">
            <el-icon class="menu-icon"><Lock /></el-icon>
          </div>
          <span>支付密码</span>
        </div>
        <div class="feature-item" @click="navigateTo('/student/bind-phone')">
          <div class="icon-container phone">
            <el-icon class="menu-icon"><Phone /></el-icon>
          </div>
          <span>绑定手机</span>
        </div>
        <div class="feature-item" @click="navigateTo('/student/bind-email')">
          <div class="icon-container email">
            <el-icon class="menu-icon"><Message /></el-icon>
          </div>
          <span>绑定邮箱</span>
        </div>
      </div>
    </div>

    <!-- 退出登录按钮 - 独立显示 -->
    <div class="logout-container">
      <div class="button-group">
        <el-button type="primary" class="switch-button" @click="handleSwitchAccount">
          <el-icon class="switch-icon"><Switch /></el-icon>
          切换账号
        </el-button>
        <el-button type="danger" class="logout-button" @click="handleLogout">
          <el-icon class="logout-icon"><SwitchButton /></el-icon>
          退出登录
        </el-button>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  WalletFilled,
  List,
  StarFilled,
  ChatDotSquare,
  EditPen,
  Message,
  InfoFilled,
  Plus,
  ArrowRight,
  ChatSquare,
  Edit,
  Medal,
  Document,
  Histogram,
  Present,
  Phone,
  Share,
  SwitchButton,
  Switch,
  School,
  User,
  Lock
} from '@element-plus/icons-vue'
import { useStore } from 'vuex'
import { computed } from 'vue'
import { getUserInfo } from '@/api/userInfo'

export default {
  name: 'UserProfile',
  components: {
    WalletFilled,
    List,
    StarFilled,
    ChatDotSquare,
    EditPen,
    Message,
    InfoFilled,
    Plus,
    ArrowRight,
    ChatSquare,
    Edit,
    Medal,
    Document,
    Histogram,
    Present,
    Phone,
    Share,
    SwitchButton,
    Switch,
    School,
    User,
    Lock
  },
  setup() {
    const router = useRouter()
    const store = useStore()

    // 定义 unreadCount
    const unreadCount = ref(0); // 初始化为 0，您可以根据需要更新这个值

    const userInfo = computed(() => {
      try {
        const storeUserInfo = store?.getters?.['user/userInfo'] || {}
        return {
          name: storeUserInfo.name || storeUserInfo.realName || storeUserInfo.nickname || '用户',
          studentId: storeUserInfo.studentId || '未设置',
          avatar: storeUserInfo.avatar || storeUserInfo.avatarUrl || '',
          balance: storeUserInfo.balance || 0,
          points: storeUserInfo.points || 0,
          registrationDate: storeUserInfo.registrationDate || '未知',
          phone: storeUserInfo.phone || '',
          email: storeUserInfo.email || ''
        }
      } catch (error) {
        console.error('Failed to get user info:', error)
        return {
          name: '用户',
          studentId: '未设置',
          avatar: '',
          balance: 0,
          points: 0,
          registrationDate: '未知',
          phone: '',
          email: ''
        }
      }
    })

    // 加载用户信息
    const loadUserInfo = async () => {
      try {
        const response = await getUserInfo()
        if (response.code === 200) {
          const userData = response.data
          // 更新store中的用户信息，统一字段映射
          await store.dispatch('user/updateUserInfo', {
            name: userData.realName || userData.name || userData.nickname,
            studentId: userData.studentId,
            avatar: userData.avatar,
            balance: userData.balance || 0,
            points: userData.points || 0,
            registrationDate: userData.registrationDate ? userData.registrationDate.split('T')[0] : '未知',
            phone: userData.phone || '',
            email: userData.email || ''
          })
        } else {
          console.error('获取用户信息失败:', response.message)
        }
      } catch (error) {
        console.error('加载用户信息失败:', error)
        ElMessage.warning('获取用户信息失败，显示默认信息')
      }
    }

    // 添加错误处理的 store dispatch 包装函数
    const safeDispatch = async (action, payload) => {
      try {
        if (!store) {
          throw new Error('Store is not initialized')
        }
        return await store.dispatch(action, payload)
      } catch (error) {
        console.error(`Failed to dispatch ${action}:`, error)
        ElMessage.error('操作失败，请重试')
        throw error
      }
    }

    // 充值相关
    const rechargeVisible = ref(false)
    const rechargeForm = ref({
      amount: 50
    })

    // 反馈相关
    const feedbackVisible = ref(false)
    const feedbackForm = ref({
      canteen: '',
      window: '',
      type: '',
      content: '',
      images: []
    })

    // 测试数据
    const canteens = [
      { id: 1, name: '中央食堂' },
      { id: 2, name: '沁园餐厅' },
      // ... 其他食堂
    ]

    const getWindows = (canteenId) => {
      // 模拟根据食堂获取窗口列表
      return [
        { id: 1, name: '特色炒菜' },
        { id: 2, name: '食档口' },
        // ... 其他窗口
      ]
    }

    const showRecharge = () => {
      rechargeVisible.value = true
    }

    // 修改使用 store 的函数
    const handleRecharge = async () => {
      if (!rechargeForm.value.amount || rechargeForm.value.amount <= 0) {
        ElMessage.warning('请输入有效的充值金额')
        return
      }
      
      try {
        await safeDispatch('user/updateBalance', userInfo.value.balance + rechargeForm.value.amount)
        ElMessage.success(`成功充值 ${rechargeForm.value.amount} 元`)
        rechargeVisible.value = false
      } catch (error) {
        // 错误已在 safeDispatch 中处理
      }
    }

    const showFeedbackDialog = () => {
      feedbackVisible.value = true
    }

    const handleImageChange = (file) => {
      // 处理图片上传
      feedbackForm.value.images.push(file)
    }

    const submitFeedback = () => {
      // 添加表单验证
      if (!feedbackForm.value.type) {
        ElMessage.warning('请选择建议类型')
        return
      }
      if (!feedbackForm.value.content || feedbackForm.value.content.trim() === '') {
        ElMessage.warning('请填写建议内容')
        return
      }
      
      ElMessage.success('感谢您的建议，我们会认真考虑')
      feedbackVisible.value = false
      feedbackForm.value = {
        canteen: '',
        window: '',
        type: '',
        content: '',
        images: []
      }
    }

    const showAbout = () => {
      ElMessage({
        message: '校园食堂点餐系统 v1.0.0',
        type: 'info'
      })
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

        await safeDispatch('user/logout')
        
        ElMessage.success('已退出登录')
        
        // 使用 replace 而不是 push，避免返回到登出前的页面
        router.replace({
          path: '/login',
          query: { t: Date.now() }
        })

      } catch (error) {
        if (error !== 'cancel') {
          console.error('退出登录失败:', error)
          ElMessage.error('退出失败，请重试')
        }
      }
    }

    const navigateTo = (path) => {
      router.push(path)
    }

    const navigateToEditProfile = () => {
      router.push('/student/edit-profile')
    }

    const pointsRulesVisible = ref(false)
    const pointsExchangeVisible = ref(false)
    const exchangeItems = ref([
      {
        id: 1,
        name: '5元代金券',
        description: '可用于抵扣订单金额',
        points: 500,
        image: '/images/voucher.png'
      },
      {
        id: 2,
        name: '10元代金券',
        description: '可用于抵扣订单金额',
        points: 1000,
        image: '/images/voucher.png'
      },
      {
        id: 3,
        name: '免配送费券',
        description: '单次订单免配送费',
        points: 200,
        image: '/images/delivery.png'
      }
    ])

    const showPointsRules = () => {
      pointsRulesVisible.value = true
    }

    const showPointsExchange = () => {
      pointsExchangeVisible.value = true
    }

    const handleExchange = async (item) => {
      try {
        await safeDispatch('user/exchangePoints', {
          itemId: item.id,
          points: item.points
        })
        ElMessage.success('兑换成功')
      } catch (error) {
        // 错误已在 safeDispatch 中处理
      }
    }

    const accountManagementItems = [
      { id: 1, label: '我的钱包', value: '¥{{ userInfo.balance }}', command: 'wallet', icon: WalletFilled },
      { id: 2, label: '消费记录', command: 'transactions', icon: List },
      { id: 3, label: '我的收藏', value: '{{ userInfo.favorites }}个菜品', command: 'favorites', icon: StarFilled },
      { id: 4, label: '历史评价', command: 'reviews', icon: ChatDotSquare }
    ];

    const feedbackItems = [
      { id: 5, label: '提交建议', command: 'feedback', icon: EditPen },
      { id: 6, label: '我的建议', value: '{{ userInfo.feedbacks }}条', command: 'my-feedbacks', icon: Message }
    ];

    const settingsItems = [
      // 已删除通知设置和偏好设置功能
    ];

    const informationItems = [
      { id: 9, label: '关于我们', command: 'about', icon: InfoFilled },
      { id: 10, label: '积分历史', command: 'points-history', icon: Histogram },
      { id: 11, label: '积分规则', command: 'points-rules', icon: Document },
      { id: 12, label: '积分兑换', command: 'points-exchange', icon: Present }
    ];

    const menuItems = [
      ...accountManagementItems,
      ...feedbackItems,
      ...settingsItems,
      ...informationItems
    ];

    const otherServiceItems = [
      { id: 1, label: '帮助中心', command: 'help-center', icon: 'HelpIcon' },
      { id: 2, label: '关于我们', command: 'about-us', icon: 'InfoIcon' }
    ];

    const handleSwitchAccount = async () => {
      try {
        await ElMessageBox.confirm(
          '切换账号将清除当前登录状态，确定要继续吗？',
          '切换账号',
          {
            confirmButtonText: '确定切换',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )

        // 清除当前用户状态
        await safeDispatch('user/logout')
        
        ElMessage.success('正在切换账号，请重新登录')
        
        // 跳转到登录页面，添加切换账号标识
        router.replace({
          path: '/login',
          query: { 
            switchAccount: 'true',
            from: 'profile',
            t: Date.now()
          }
        })

      } catch (error) {
        if (error !== 'cancel') {
          console.error('切换账号失败:', error)
          ElMessage.error('切换账号失败，请重试')
        }
      }
    }

    // 头像加载错误处理
    const handleAvatarError = () => {
      console.log('头像加载失败，可能是网络问题或文件不存在')
    }

    // 页面挂载时加载用户信息
    onMounted(() => {
      loadUserInfo()
    })

    return {
      userInfo,
      unreadCount,
      rechargeVisible,
      rechargeForm,
      feedbackVisible,
      feedbackForm,
      canteens,
      showRecharge,
      handleRecharge,
      showFeedbackDialog,
      handleImageChange,
      submitFeedback,
      showAbout,
      handleLogout,
      getWindows,
      navigateTo,
      navigateToEditProfile,
      pointsRulesVisible,
      pointsExchangeVisible,
      exchangeItems,
      showPointsRules,
      showPointsExchange,
      handleExchange,
      menuItems,
      otherServiceItems,
      handleSwitchAccount,
      handleAvatarError
    }
  }
}
</script>

<style scoped>
.profile-container {
  min-height: 100vh;
  background: #f8f9fa;
  padding: 16px;
  padding-bottom: 50px;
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

.registration-date {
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

/* 功能区域增强样式 */
.feature-section {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: rgba(0, 0, 0, 0.85);
  margin-bottom: 16px;
  position: relative;
  padding-left: 12px;
}

.section-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 4px;
  height: 16px;
  background: #ffbb00;
  border-radius: 2px;
}

.feature-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
  padding: 4px 0;
}

.feature-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 16px 8px;
  cursor: pointer;
  border-radius: 12px;
  transition: all 0.2s ease;
  position: relative;
  background: #f9f9f9;
  min-height: 90px;
}

.feature-item.empty {
  background: transparent;
  box-shadow: none;
  cursor: default;
}

.feature-item:not(.empty):hover {
  transform: translateY(-2px);
  background: #f5f5f5;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.08);
}

.icon-container {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 4px;
  transition: all 0.3s ease;
  background: #f0f0f0;
}

.menu-icon {
  font-size: 24px;
  color: #606266;
}

.feature-item span {
  font-size: 13px;
  color: #606266;
  margin-top: 4px;
}

/* 主要功能区颜色 */
.main-features .feature-item {
  background: #fff;
  border: 1px solid #f0f0f0;
}

.main-features .icon-container.wallet {
  background: rgba(255, 152, 0, 0.1);
}

.main-features .icon-container.wallet .menu-icon {
  color: #ff9800;
}

.main-features .icon-container.transactions {
  background: rgba(3, 169, 244, 0.1);
}

.main-features .icon-container.transactions .menu-icon {
  color: #03a9f4;
}

.main-features .icon-container.favorites {
  background: rgba(233, 30, 99, 0.1);
}

.main-features .icon-container.favorites .menu-icon {
  color: #e91e63;
}

.main-features .icon-container.reviews {
  background: rgba(76, 175, 80, 0.1);
}

.main-features .icon-container.reviews .menu-icon {
  color: #4caf50;
}

/* 积分区域 */
.points-section .icon-container.points {
  background: rgba(156, 39, 176, 0.1);
}

.points-section .icon-container.points .menu-icon {
  color: #9c27b0;
}

.points-section .icon-container.rules {
  background: rgba(33, 150, 243, 0.1);
}

.points-section .icon-container.rules .menu-icon {
  color: #2196f3;
}

.points-section .icon-container.exchange {
  background: rgba(255, 87, 34, 0.1);
}

.points-section .icon-container.exchange .menu-icon {
  color: #ff5722;
}

.points-section .icon-container.feedback {
  background: rgba(0, 150, 136, 0.1);
}

.points-section .icon-container.feedback .menu-icon {
  color: #009688;
}

/* 设置区域 */
.settings-section .icon-container.identity {
  background: rgba(103, 194, 58, 0.1);
}

.settings-section .icon-container.identity .menu-icon {
  color: #67c23a;
}

.settings-section .icon-container.about {
  background: rgba(63, 81, 181, 0.1);
}

.settings-section .icon-container.about .menu-icon {
  color: #3f51b5;
}

.settings-section .icon-container.feedback-list {
  background: rgba(121, 85, 72, 0.1);
}

.settings-section .icon-container.feedback-list .menu-icon {
  color: #795548;
}

/* 账户区域 */
.account-section .icon-container.password {
  background: rgba(0, 188, 212, 0.1);
}

.account-section .icon-container.password .menu-icon {
  color: #00bcd4;
}

.account-section .icon-container.payment-password {
  background: rgba(103, 194, 58, 0.1);
}

.account-section .icon-container.payment-password .menu-icon {
  color: #67c23a;
}

.account-section .icon-container.phone {
  background: rgba(139, 195, 74, 0.1);
}

.account-section .icon-container.phone .menu-icon {
  color: #8bc34a;
}

.account-section .icon-container.email {
  background: rgba(255, 87, 34, 0.1);
}

.account-section .icon-container.email .menu-icon {
  color: #ff5722;
}

.account-section .icon-container.wechat {
  background: rgba(76, 175, 80, 0.1);
}

.account-section .icon-container.wechat .menu-icon {
  color: #4caf50;
}

.account-section .feature-item.logout .icon-container {
  background: rgba(244, 67, 54, 0.1);
}

.account-section .feature-item.logout .menu-icon {
  color: #f44336;
}

.account-section .feature-item.logout:hover {
  background: rgba(244, 67, 54, 0.05);
}

.notification-badge {
  position: absolute;
  top: 8px;
  right: 8px;
}

/* 弹窗样式 */
.avatar-uploader .avatar {
  width: 120px;
  height: 120px;
  border-radius: 50%;
}

.avatar-uploader .el-upload {
  border: 1px dashed var(--el-border-color);
  border-radius: 50%;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  width: 120px;
  height: 120px;
}

.avatar-uploader .avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 100px;
  height: 100px;
  line-height: 100px;
  text-align: center;
}

.upload-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 8px;
}

.avatar-uploader :deep(.el-upload:hover) {
  border-color: var(--el-color-primary);
}

/* 响应式布局 - 始终保持4列布局 */
@media screen and (max-width: 768px) {
  .feature-grid {
    grid-template-columns: repeat(4, 1fr);
    gap: 8px;
  }
  
  .feature-item {
    padding: 10px 4px;
    min-height: 70px;
  }
  
  .icon-container {
    width: 36px;
    height: 36px;
  }
  
  .menu-icon {
    font-size: 18px;
  }
  
  .feature-item span {
    font-size: 11px;
  }
  
  .logout-container {
    margin: 20px 0;
  }
  
  .logout-button {
    width: 80%;
    height: 46px;
    border-radius: 23px;
  }
}

@media screen and (max-width: 576px) {
  .profile-container {
    padding: 12px 8px;
    padding-bottom: 80px; /* Increased bottom padding for mobile */
  }
  
  .feature-section {
    padding: 12px 8px;
    margin-bottom: 10px;
  }
  
  .feature-grid {
    grid-template-columns: repeat(4, 1fr);
    gap: 4px;
    padding: 2px 0;
  }
  
  .feature-item {
    padding: 8px 2px;
    min-height: 60px;
    gap: 4px;
  }
  
  .icon-container {
    width: 28px;
    height: 28px;
    margin-bottom: 2px;
    border-radius: 8px;
  }
  
  .menu-icon {
    font-size: 14px;
  }
  
  .feature-item span {
    font-size: 10px;
    margin-top: 2px;
  }
  
  .section-title {
    font-size: 14px;
    margin-bottom: 10px;
  }
  
  /* 移动端退出登录按钮样式优化 */
  .logout-container {
    margin: 24px 0 70px; /* Increased bottom margin */
    padding: 0 16px;
    position: relative;
    z-index: 10; /* Ensure it appears above other elements */
  }
  
  .button-group {
    flex-direction: column;
    gap: 12px;
  }
  
  .logout-button, .switch-button {
    width: 100%;
    height: 48px;
    font-size: 16px;
    font-weight: 600;
    letter-spacing: 1px;
    border-radius: 24px;
    position: relative;
    overflow: hidden;
  }
  
  .logout-button {
    background: linear-gradient(135deg, #ff5252, #ff1744);
    box-shadow: 0 4px 16px rgba(255, 23, 68, 0.4), 0 2px 4px rgba(0, 0, 0, 0.1);
  }
  
  .switch-button {
    background: linear-gradient(135deg, #2196f3, #0d47a1);
    box-shadow: 0 4px 16px rgba(33, 150, 243, 0.4), 0 2px 4px rgba(0, 0, 0, 0.1);
  }
  
  .logout-button::before, .switch-button::before {
    content: '';
    position: absolute;
    top: 0;
    left: -100%;
    width: 100%;
    height: 100%;
    background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
    transition: 0.5s;
  }
  
  .logout-button:active, .switch-button:active {
    transform: scale(0.98);
  }
  
  .logout-button:active {
    box-shadow: 0 2px 8px rgba(255, 23, 68, 0.4);
  }
  
  .switch-button:active {
    box-shadow: 0 2px 8px rgba(33, 150, 243, 0.4);
  }
  
  .logout-button:active::before, .switch-button:active::before {
    left: 100%;
  }
  
  .logout-icon, .switch-icon {
    margin-right: 10px;
    font-size: 18px;
    filter: drop-shadow(0 1px 1px rgba(0, 0, 0, 0.1));
  }
}

/* 退出登录按钮样式 */
.logout-container {
  display: flex;
  justify-content: center;
  margin: 24px 0;
}

.button-group {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 16px;
  width: 100%;
  max-width: 500px;
}

.logout-button, .switch-button {
  flex: 1;
  height: 50px;
  font-size: 16px;
  font-weight: 500;
  border-radius: 25px;
  border: none;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.logout-button {
  background: linear-gradient(45deg, #ff5252, #ff1744);
  box-shadow: 0 4px 12px rgba(255, 23, 68, 0.3);
   margin-left: 0px;
}

.switch-button {
  background: linear-gradient(45deg, #2196f3, #0d47a1);
  box-shadow: 0 4px 12px rgba(33, 150, 243, 0.3);
}

.logout-button:hover, .switch-button:hover {
  transform: translateY(-2px);
}

.logout-button:hover {
  box-shadow: 0 6px 16px rgba(255, 23, 68, 0.4);
  background: linear-gradient(45deg, #ff1744, #d50000);
}

.switch-button:hover {
  box-shadow: 0 6px 16px rgba(33, 150, 243, 0.4);
  background: linear-gradient(45deg, #1976d2, #0d47a1);
}

.logout-icon, .switch-icon {
  margin-right: 8px;
  font-size: 18px;
}
</style> 