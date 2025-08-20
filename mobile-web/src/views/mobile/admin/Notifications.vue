<template>
  <div class="notifications-container">
    <div class="page-header">
      <el-button class="back-button" link @click="handleBack">
        <el-icon><ArrowLeft /></el-icon>
      </el-button>
      <span class="page-title">消息通知</span>
      <el-button class="read-all-button" link @click="handleReadAll">
        全部已读
      </el-button>
    </div>

    <!-- 消息类型切换 -->
    <div class="message-tabs">
      <div 
        v-for="tab in tabs" 
        :key="tab.type"
        class="tab-item"
        :class="{ active: activeTab === tab.type }"
        @click="activeTab = tab.type">
        {{ tab.name }}
        <el-badge 
          v-if="tab.unread > 0" 
          :value="tab.unread" 
          class="tab-badge" />
      </div>
    </div>

    <!-- 加载状态 -->
    <div class="loading-container" v-if="loading">
      <el-skeleton :rows="3" animated />
    </div>

    <!-- 消息列表 -->
    <div class="message-list" v-else-if="filteredMessages.length > 0">
      <div 
        v-for="message in filteredMessages" 
        :key="message.id"
        class="message-item"
        :class="{ unread: !message.isRead }"
        @click="handleReadMessage(message)">
        <div class="message-icon">
          <el-icon :class="message.type">
            <component :is="getMessageIcon(message.type)" />
          </el-icon>
        </div>
        <div class="message-content">
          <div class="message-title">{{ message.title }}</div>
          <div class="message-desc">{{ message.content }}</div>
          <div class="message-time">{{ formatTime(message.sendTime || message.createdAt) }}</div>
        </div>
        <div class="message-status">
          <div class="unread-dot" v-if="!message.isRead"></div>
          <el-popconfirm
            :title="`确认删除此消息吗?`"
            @confirm="deleteMessage(message)"
            confirm-button-text="删除"
            cancel-button-text="取消"
            @click.stop
          >
            <template #reference>
              <el-button link size="small" class="delete-button" @click.stop>
                <el-icon><Delete /></el-icon>
              </el-button>
            </template>
          </el-popconfirm>
        </div>
      </div>
      
      <!-- 加载更多 -->
      <div class="load-more" v-if="hasMoreMessages && !loadingMore">
        <el-button link @click="loadMoreMessages">加载更多</el-button>
      </div>
      <div class="loading-more" v-if="loadingMore">
        <el-icon class="is-loading"><Loading /></el-icon>
        <span>加载中...</span>
      </div>
    </div>

    <!-- 空状态 -->
    <el-empty 
      v-else 
      description="暂无消息" 
      :image-size="120">
    </el-empty>

    <!-- 消息详情对话框 -->
    <el-dialog
      v-model="detailVisible"
      :title="currentMessage?.title"
      width="90%"
      :close-on-click-modal="false"
      class="message-detail-dialog">
      <div class="message-detail">
        <div class="detail-time">{{ formatTime(currentMessage?.sendTime || currentMessage?.createdAt) }}</div>
        <div class="detail-content">{{ currentMessage?.content }}</div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import {
  ArrowLeft,
  Bell,
  ShoppingCart,
  Money,
  Warning,
  Delete,
  Loading
} from '@element-plus/icons-vue'
import { 
  getNotifications,
  getUnreadCount,
  markAsRead,
  markAllAsRead, 
  deleteNotification 
} from '@/api/notification'

const router = useRouter()
const windowId = ref(null) // 应从登录用户信息或路由参数获取
const loading = ref(false)
const loadingMore = ref(false)
const hasMoreMessages = ref(true)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 消息类型
const tabs = ref([
  { name: '全部', type: 'all', unread: 0 },
  { name: '订单', type: 'order', unread: 0 },
  { name: '系统', type: 'system', unread: 0 },
  { name: '活动', type: 'activity', unread: 0 }
])

const activeTab = ref('all')

// 消息列表数据
const messages = ref([])

// 根据类型筛选消息
const filteredMessages = computed(() => {
  if (activeTab.value === 'all') {
    return messages.value
  }
  return messages.value.filter(msg => msg.type === activeTab.value)
})

// 当前查看的消息
const currentMessage = ref(null)
const detailVisible = ref(false)

// 初始化获取用户信息和通知数据
onMounted(async () => {
  // 这里可以从用户存储获取窗口ID
  windowId.value = sessionStorage.getItem('windowId') || localStorage.getItem('windowId') || 1; // 作为示例，使用默认值1
  
  await fetchNotifications()
  await updateUnreadCountFromServer()
  
  // 设置定时器，每分钟检查一次新消息
  const timer = setInterval(async () => {
    await updateUnreadCountFromServer()
  }, 60000)
  
  // 组件卸载时清除定时器
  onBeforeUnmount(() => {
    clearInterval(timer)
  })
})

// 监听标签变化
watch(activeTab, async (newValue) => {
  currentPage.value = 1
  messages.value = []
  await fetchNotifications()
})

// 获取通知列表
async function fetchNotifications() {
  try {
    loading.value = true
    
    const params = {
      windowId: windowId.value,
      page: currentPage.value,
      limit: pageSize.value,
      status: 'all',
      type: activeTab.value === 'all' ? '' : activeTab.value
    }
    
    console.log('请求参数:', params)
    const res = await getNotifications(params)
    console.log('API返回数据:', res)
    
    if (res.code === 200) {
      console.log('获取到的通知列表:', res.data.notifications)
      console.log('通知总数:', res.data.total)
      console.log('未读数量:', res.data.unreadCount)
      
      if (currentPage.value === 1) {
        messages.value = res.data.notifications
      } else {
        messages.value = [...messages.value, ...res.data.notifications]
      }
      
      total.value = res.data.total
      hasMoreMessages.value = messages.value.length < total.value
      
      // 调试：检查消息是否正确保存到组件状态
      console.log('组件当前消息列表:', messages.value)
      console.log('过滤后的消息列表:', filteredMessages.value)
    } else {
      ElMessage.error(res.msg || '获取通知列表失败')
    }
  } catch (error) {
    console.error('获取通知列表失败:', error)
    ElMessage.error('获取通知列表失败，请稍后重试')
  } finally {
    loading.value = false
    loadingMore.value = false
  }
}

// 从服务器获取未读消息数量
async function updateUnreadCountFromServer() {
  try {
    console.log('请求未读数量，窗口ID:', windowId.value)
    const res = await getUnreadCount()
    console.log('未读数量API返回:', res)
    
    if (res.code === 200) {
      // 更新全部标签的未读数
      tabs.value[0].unread = res.data.unreadCount || 0
      
      // 获取各类型未读数
      const orderCount = res.data.orderUnread || 0
      const systemCount = res.data.systemUnread || 0
      const activityCount = res.data.activityUnread || 0
      
      // 更新各标签未读数
      tabs.value[1].unread = orderCount
      tabs.value[2].unread = systemCount
      tabs.value[3].unread = activityCount
      
      console.log('更新后的标签未读数:', tabs.value.map(tab => ({ name: tab.name, unread: tab.unread })))
    }
  } catch (error) {
    console.error('获取未读消息数量失败:', error)
  }
}

// 加载更多消息
async function loadMoreMessages() {
  if (loadingMore.value || !hasMoreMessages.value) return
  
  currentPage.value++
  loadingMore.value = true
  await fetchNotifications()
}

// 处理返回
const handleBack = () => {
  router.push('/m/admin/profile')
}

// 处理全部已读
const handleReadAll = async () => {
  try {
    const res = await markAllAsRead()
    
    if (res.code === 200) {
      // 更新本地消息状态
      messages.value.forEach(msg => {
        msg.isRead = true
      })
      
      // 更新未读数量
      await updateUnreadCountFromServer()
      
      ElMessage.success('已全部标记为已读')
    } else {
      ElMessage.error(res.msg || '标记已读失败')
    }
  } catch (error) {
    console.error('标记全部已读失败:', error)
    ElMessage.error('标记全部已读失败，请稍后重试')
  }
}

// 处理阅读消息
const handleReadMessage = async (message) => {
  currentMessage.value = message
  detailVisible.value = true
  
  // 如果未读，则标记为已读
  if (!message.isRead) {
    try {
      const res = await markAsRead(message.id)
      
      if (res.code === 200) {
        // 更新本地状态
        message.isRead = true
        
        // 刷新未读计数
        await updateUnreadCountFromServer()
      }
    } catch (error) {
      console.error('标记已读失败:', error)
    }
  }
}

// 删除消息
const deleteMessage = async (message) => {
  try {
    const res = await deleteNotification(message.id)
    
    if (res.code === 200) {
      // 从列表中移除
      messages.value = messages.value.filter(item => item.id !== message.id)
      ElMessage.success('删除消息成功')
      
      // 刷新未读计数（如果删除的是未读消息）
      if (!message.isRead) {
        await updateUnreadCountFromServer()
      }
    } else {
      ElMessage.error(res.msg || '删除消息失败')
    }
  } catch (error) {
    console.error('删除消息失败:', error)
    ElMessage.error('删除消息失败，请稍后重试')
  }
}

// 获取消息图标
const getMessageIcon = (type) => {
  const icons = {
    order: ShoppingCart,
    system: Warning,
    activity: Bell,
    promotion: Money
  }
  return icons[type] || Bell
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return ''
  const messageTime = dayjs(time)
  const now = dayjs()
  
  if (messageTime.isSame(now, 'day')) {
    return messageTime.format('HH:mm')
  } else if (messageTime.isSame(now.subtract(1, 'day'), 'day')) {
    return '昨天 ' + messageTime.format('HH:mm')
  } else if (messageTime.isSame(now, 'year')) {
    return messageTime.format('MM-DD HH:mm')
  } else {
    return messageTime.format('YYYY-MM-DD HH:mm')
  }
}
</script>

<style scoped>
.notifications-container {
  min-height: 100vh;
  background: #f8f9fa;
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

.read-all-button {
  font-size: 14px;
  color: #909399;
  position: absolute;
  right: 12px;
}

.message-tabs {
  background: #fff;
  padding: 12px;
  display: flex;
  justify-content: space-around;
  border-bottom: 1px solid #f0f0f0;
  position: sticky;
  top: 44px;
  z-index: 10;
}

.tab-item {
  position: relative;
  padding: 8px 16px;
  font-size: 14px;
  color: #606266;
  cursor: pointer;
  transition: all 0.2s ease;
}

.tab-item.active {
  color: #e17b00;
  font-weight: 500;
}

.tab-item.active::after {
  content: '';
  position: absolute;
  bottom: -12px;
  left: 50%;
  transform: translateX(-50%);
  width: 20px;
  height: 2px;
  background: #e17b00;
  border-radius: 1px;
}

.tab-badge {
  position: absolute;
  top: 0;
  right: 0;
  transform: translate(50%, -50%);
}

.loading-container {
  padding: 20px;
}

.message-list {
  padding: 12px;
}

.message-item {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 12px;
  display: flex;
  align-items: flex-start;
  gap: 12px;
  cursor: pointer;
  transition: all 0.2s ease;
  position: relative;
}

.message-item:active {
  opacity: 0.8;
}

.message-icon {
  width: 40px;
  height: 40px;
  border-radius: 20px;
  background: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.message-icon .el-icon {
  font-size: 20px;
}

.message-icon .order {
  color: #409EFF;
}

.message-icon .system {
  color: #E6A23C;
}

.message-icon .activity {
  color: #67C23A;
}

.message-content {
  flex: 1;
  min-width: 0;
}

.message-title {
  font-size: 15px;
  font-weight: 500;
  color: #2c3e50;
  margin-bottom: 4px;
}

.message-desc {
  font-size: 13px;
  color: #909399;
  margin-bottom: 8px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.message-time {
  font-size: 12px;
  color: #c0c4cc;
}

.message-status {
  padding-top: 4px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: space-between;
  height: 100%;
}

.unread-dot {
  width: 8px;
  height: 8px;
  border-radius: 4px;
  background: #e17b00;
  margin-bottom: 20px;
}

.delete-button {
  color: #c0c4cc;
}

.delete-button:hover {
  color: #f56c6c;
}

.message-detail-dialog :deep(.el-dialog__header) {
  padding-bottom: 12px;
  margin-bottom: 0;
  border-bottom: 1px solid #f0f0f0;
}

.message-detail-dialog :deep(.el-dialog__body) {
  padding-top: 16px;
}

.message-detail .detail-time {
  font-size: 13px;
  color: #909399;
  margin-bottom: 12px;
}

.message-detail .detail-content {
  font-size: 14px;
  color: #2c3e50;
  line-height: 1.6;
}

.load-more, .loading-more {
  text-align: center;
  padding: 10px 0;
  color: #909399;
}

.loading-more {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

:deep(.el-dialog) {
  margin: 20px auto !important;
  max-width: calc(100vw - 40px);
}

:deep(.el-badge__content) {
  transform: scale(0.8);
}
</style> 