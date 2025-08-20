<template>
  <div class="home-container">
    <!-- 欢迎区域 -->
    <el-card class="welcome-card">
      <div class="welcome-header">
        <div class="header-left">
          <h2>欢迎使用智慧食堂管理系统</h2>
          <p>{{ currentTime }}</p>
        </div>
        <div class="header-right">
          <el-avatar :size="64" :src="userInfo?.avatar">
            {{ (userInfo?.realName || userInfo?.name)?.charAt(0) || 'A' }}
          </el-avatar>
          <div class="user-welcome">
            <h3>{{ greeting }}，{{ userInfo?.realName || userInfo?.name || '管理员' }}</h3>
            <p>账号: {{ userInfo?.username || '未知' }} | 上次登录: {{ lastLoginTime }}</p>
          </div>
        </div>
      </div>
    </el-card>

    <!-- 快捷操作区 -->
    <el-row :gutter="20" class="shortcut-section">
      <el-col :span="6" v-for="(shortcut, index) in shortcuts" :key="index">
        <el-card shadow="hover" class="shortcut-card" @click="navigateTo(shortcut.path)">
          <div class="shortcut-content">
            <el-icon :size="32" :color="shortcut.color">
              <component :is="shortcut.icon" />
            </el-icon>
            <div class="shortcut-info">
              <h3>{{ shortcut.title }}</h3>
              <p>{{ shortcut.description }}</p>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 系统概览 -->
    <el-row :gutter="20" class="overview-section">
      <el-col :span="16">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>系统概览</span>
              <el-radio-group v-model="timeRange" size="small">
                <el-radio-button value="today">今日</el-radio-button>
                <el-radio-button value="week">本周</el-radio-button>
                <el-radio-button value="month">本月</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div class="overview-grid">
            <div class="overview-item" v-for="(item, index) in overviewData" :key="index">
              <div class="item-icon" :style="{ backgroundColor: item.bgColor }">
                <el-icon :color="item.iconColor" :size="24">
                  <component :is="item.icon" />
                </el-icon>
              </div>
              <div class="item-content">
                <div class="item-value">{{ item.value }}</div>
                <div class="item-title">{{ item.title }}</div>
              </div>
              <div class="item-trend" :class="{ 'up': item.trend > 0, 'down': item.trend < 0 }">
                <el-icon>
                  <component :is="item.trend > 0 ? 'ArrowUp' : 'ArrowDown'" />
                </el-icon>
                <span>{{ Math.abs(item.trend) }}%</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="quick-note-card">
          <template #header>
            <div class="card-header">
              <span>便签</span>
              <div class="note-actions">
                <el-select v-model="noteFilter" size="small" style="width: 100px; margin-right: 10px;">
                  <el-option label="全部" value="all"></el-option>
                  <el-option label="重要" value="important"></el-option>
                  <el-option label="提醒" value="reminder"></el-option>
                  <el-option label="待办" value="todo"></el-option>
                  <el-option label="置顶" value="pinned"></el-option>
                </el-select>
                <el-switch 
                  v-model="showAllNotes" 
                  size="small" 
                  active-text="显示全部" 
                  inactive-text="仅可见"
                  style="margin-right: 10px;"
                  @change="handleShowAllNotesChange"
                />
                <el-button type="primary" size="small" @click="showNoteDialog">添加</el-button>
              </div>
            </div>
          </template>
          <div class="quick-notes">
            <div v-for="(note, index) in filteredNotes" :key="note.id || index" class="note-item" 
                 :class="{ 'pinned': note.isPinned, 'completed': note.status === 'completed' }" 
                 :style="{ borderLeftColor: note.color || '#409EFF' }">
              <div class="note-header">
                <div class="note-meta">
                  <span class="note-time">{{ formatDateTime(note.createdAt || note.time) }}</span>
                  <el-tag v-if="note.category && note.category !== 'general'" 
                          :type="getCategoryType(note.category)" size="small">
                    {{ getCategoryLabel(note.category) }}
                  </el-tag>
                  <el-tag v-if="note.status === 'completed'" 
                          type="success" size="small" style="margin-left: 5px;">
                    已完成
                  </el-tag>
                  <el-icon v-if="note.isPinned" class="pin-icon" color="#F56C6C">
                    <Star />
                  </el-icon>
                </div>
                <div class="note-actions-btn">
                  <el-button type="primary" link size="small" @click="editNote(note, index)">
                    <el-icon><Edit /></el-icon>
                  </el-button>
                  <el-button 
                    v-if="note.status !== 'completed'" 
                    type="success" 
                    link 
                    size="small" 
                    @click="markNoteCompleted(note, index)"
                    title="标记完成">
                    <el-icon><Check /></el-icon>
                  </el-button>
                  <el-button 
                    v-if="note.status === 'completed'" 
                    type="warning" 
                    link 
                    size="small" 
                    @click="markNoteActive(note, index)"
                    title="重新激活">
                    <el-icon><RefreshLeft /></el-icon>
                  </el-button>
                  <el-button type="warning" link size="small" @click="togglePin(note, index)">
                    <el-icon><Star /></el-icon>
                  </el-button>
                  <el-button type="danger" link size="small" @click="removeNote(index)">
                    <el-icon><Delete /></el-icon>
                  </el-button>
                </div>
              </div>
              <div class="note-title" v-if="note.title">{{ note.title }}</div>
              <div class="note-content">{{ note.content }}</div>
              <div class="note-footer" v-if="note.priority > 1">
                <el-rate v-model="note.priority" :max="3" size="small" disabled show-score></el-rate>
              </div>
            </div>
            <div v-if="filteredNotes.length === 0" class="empty-notes">
              {{ noteFilter === 'all' ? '暂无便签，点击添加按钮创建一个吧！' : '暂无此类型便签' }}
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 系统公告 -->
    <el-card class="announcement-card">
      <template #header>
        <div class="card-header">
          <span>系统公告</span>
          <div class="announcement-actions">
            <el-button type="primary" size="small" @click="loadAnnouncements">刷新</el-button>
            <el-button type="success" size="small" @click="markAllAsRead" v-if="unreadCount > 0">
              全部已读 ({{ unreadCount }})
            </el-button>
            <el-button type="info" size="small" @click="navigateTo('/admin/notifications')">
              通知管理
            </el-button>
          </div>
        </div>
      </template>
      <el-timeline>
        <el-timeline-item
          v-for="(activity, index) in activities"
          :key="activity.id || index"
          :type="getAnnouncementType(activity.type)"
          :color="activity.color"
          :timestamp="formatDateTime(activity.sendTime || activity.timestamp)"
          :class="{ 'unread-announcement': !activity.isRead }"
        >
          <div class="announcement-content">
            <div class="announcement-header">
              <span class="announcement-title" v-if="activity.title">{{ activity.title }}</span>
              <el-tag v-if="activity.type" :type="getAnnouncementTagType(activity.type)" size="small">
                {{ getAnnouncementTypeLabel(activity.type) }}
              </el-tag>
              <div class="announcement-actions-btn">
                <el-button v-if="!activity.isRead && activity.id" 
                         type="primary" link size="small" 
                         @click="markAsRead(activity.id, index)">
                  标记已读
                </el-button>
              </div>
            </div>
            <div class="announcement-text">{{ activity.content }}</div>
          </div>
        </el-timeline-item>
      </el-timeline>
      <div v-if="activities.length === 0" class="empty-announcements">
        暂无系统公告
      </div>
    </el-card>

    <!-- 便签编辑对话框 -->
    <el-dialog v-model="noteDialogVisible" :title="isEditMode ? '编辑便签' : '添加便签'" width="500px">
      <el-form :model="noteForm" :rules="noteRules" ref="noteFormRef" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="noteForm.title" placeholder="请输入便签标题（可选）" maxlength="100"></el-input>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="noteForm.content" type="textarea" :rows="4" 
                    placeholder="请输入便签内容" maxlength="500" show-word-limit></el-input>
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="noteForm.category" placeholder="选择分类">
            <el-option label="普通" value="general"></el-option>
            <el-option label="重要" value="important"></el-option>
            <el-option label="提醒" value="reminder"></el-option>
            <el-option label="待办" value="todo"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="优先级">
          <el-rate v-model="noteForm.priority" :max="3" show-text 
                   :texts="['低', '中', '高']"></el-rate>
        </el-form-item>
        <el-form-item label="颜色">
          <el-color-picker v-model="noteForm.color" :predefine="noteColors"></el-color-picker>
        </el-form-item>
        <el-form-item label="置顶">
          <el-switch v-model="noteForm.isPinned"></el-switch>
        </el-form-item>
        <el-form-item label="提醒时间" v-if="noteForm.category === 'reminder'">
          <el-date-picker v-model="noteForm.remindTime" type="datetime" 
                          placeholder="选择提醒时间" format="YYYY-MM-DD HH:mm" 
                          value-format="YYYY-MM-DD HH:mm:ss"></el-date-picker>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="noteDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveNote" :loading="saving">
            {{ isEditMode ? '更新' : '创建' }}
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElCard, ElRow, ElCol, ElAvatar, ElIcon, ElDivider, ElMessage, ElSelect, ElOption, ElButton, ElTag, ElDatePicker, ElRate, ElDialog, ElForm } from 'element-plus'
import { dashboardAPI } from '@/api/dashboard'
import { notesAPI } from '@/api/notes'
import { notificationsAPI } from '@/api/notifications'
import { 
  Document, 
  ShoppingCart, 
  User, 
  Setting, 
  Goods, 
  Bell, 
  Calendar,
  House,
  Shop, 
  TrendCharts,
  Money,
  ArrowUp,
  ArrowDown,
  Star,
  Check,
  RefreshLeft
} from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const userInfo = computed(() => userStore.userInfo)
const currentTime = ref('')
const timeRange = ref('today')
const timerInterval = ref(null)

// 问候语
const greeting = computed(() => {
  const hour = new Date().getHours()
  if (hour < 6) return '凌晨好'
  if (hour < 9) return '早上好'
  if (hour < 12) return '上午好'
  if (hour < 14) return '中午好'
  if (hour < 17) return '下午好'
  if (hour < 19) return '傍晚好'
  return '晚上好'
})

// 上次登录时间
const lastLoginTime = ref('2024-05-08 10:30:45')

// 快捷入口
const shortcuts = ref([
  {
    title: '餐厅管理',
    description: '管理食堂餐厅信息',
    icon: 'ShoppingBag',
    color: '#409EFF',
    path: '/admin/restaurants'
  },
  {
    title: '菜品管理',
    description: '管理菜品和菜单',
    icon: 'Food',
    color: '#67C23A',
    path: '/admin/dishes'
  },
  {
    title: '订单管理',
    description: '处理订单和评价',
    icon: 'ShoppingCart',
    color: '#E6A23C',
    path: '/admin/orders'
  }
])

// 系统概览数据
const overviewData = ref([
  {
    title: '今日营业额',
    value: '¥12,546',
    icon: 'Money',
    trend: 12.5,
    bgColor: 'rgba(64, 158, 255, 0.1)',
    iconColor: '#409EFF'
  },
  {
    title: '订单总数',
    value: '283',
    icon: 'ShoppingCart',
    trend: 8.2,
    bgColor: 'rgba(103, 194, 58, 0.1)',
    iconColor: '#67C23A'
  },
  {
    title: '客流量',
    value: '1,254',
    icon: 'User',
    trend: -3.1,
    bgColor: 'rgba(230, 162, 60, 0.1)',
    iconColor: '#E6A23C'
  },
  {
    title: '窗口数',
    value: '12',
    icon: 'Shop',
    trend: 0,
    bgColor: 'rgba(245, 108, 108, 0.1)',
    iconColor: '#F56C6C'
  }
])

// 本地模拟数据，在API调用失败时使用
const mockOverviewData = ref([
  {
    title: '今日营业额',
    value: '¥0',
    icon: 'Money',
    trend: 0,
    bgColor: 'rgba(64, 158, 255, 0.1)',
    iconColor: '#409EFF'
  },
  {
    title: '订单总数',
    value: '0',
    icon: 'ShoppingCart',
    trend: 0,
    bgColor: 'rgba(103, 194, 58, 0.1)',
    iconColor: '#67C23A'
  },
  {
    title: '客流量',
    value: '0',
    icon: 'User',
    trend: 0,
    bgColor: 'rgba(230, 162, 60, 0.1)',
    iconColor: '#E6A23C'
  },
  {
    title: '窗口数',
    value: '0',
    icon: 'Shop',
    trend: 0,
    bgColor: 'rgba(245, 108, 108, 0.1)',
    iconColor: '#F56C6C'
  }
])

// 便签数据
const notes = ref([])
const noteFilter = ref('all')
const showAllNotes = ref(false) // 是否显示所有便签（包括隐藏的）
const noteDialogVisible = ref(false)
const isEditMode = ref(false)
const editingIndex = ref(-1)
const saving = ref(false)
const noteFormRef = ref()

// 便签表单数据
const noteForm = ref({
  id: null,
  title: '',
  content: '',
  category: 'general',
  priority: 1,
  color: '#409EFF',
  isPinned: false,
  remindTime: null
})

// 便签表单验证规则
const noteRules = {
  content: [
    { required: true, message: '请输入便签内容', trigger: 'blur' },
    { min: 1, max: 500, message: '内容长度在 1 到 500 个字符', trigger: 'blur' }
  ]
}

// 预定义颜色
const noteColors = [
  '#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#909399',
  '#FF6B6B', '#4ECDC4', '#45B7D1', '#96CEB4', '#FFEAA7'
]

// 计算属性：过滤后的便签
const filteredNotes = computed(() => {
  if (noteFilter.value === 'all') {
    return notes.value
  } else if (noteFilter.value === 'pinned') {
    return notes.value.filter(note => note.isPinned)
  } else {
    return notes.value.filter(note => note.category === noteFilter.value)
  }
})

// 获取分类标签
const getCategoryLabel = (category) => {
  const labels = {
    general: '普通',
    important: '重要',
    reminder: '提醒',
    todo: '待办'
  }
  return labels[category] || '普通'
}

// 获取分类类型
const getCategoryType = (category) => {
  const types = {
    general: '',
    important: 'danger',
    reminder: 'warning',
    todo: 'success'
  }
  return types[category] || ''
}

// 显示便签对话框
const showNoteDialog = () => {
  isEditMode.value = false
  editingIndex.value = -1
  resetNoteForm()
  noteDialogVisible.value = true
}

// 重置便签表单
const resetNoteForm = () => {
  noteForm.value = {
    id: null,
    title: '',
    content: '',
    category: 'general',
    priority: 1,
    color: '#409EFF',
    isPinned: false,
    remindTime: null
  }
  if (noteFormRef.value) {
    noteFormRef.value.resetFields()
  }
}

// 编辑便签
const editNote = (note, index) => {
  isEditMode.value = true
  editingIndex.value = index
  noteForm.value = {
    id: note.id,
    title: note.title || '',
    content: note.content,
    category: note.category || 'general',
    priority: note.priority || 1,
    color: note.color || '#409EFF',
    isPinned: note.isPinned || false,
    remindTime: note.remindTime || null
  }
  noteDialogVisible.value = true
}

// 保存便签
const saveNote = async () => {
  if (!noteFormRef.value) return
  
  try {
    await noteFormRef.value.validate()
    saving.value = true
    
    const noteData = {
      title: noteForm.value.title.trim() || null,
      content: noteForm.value.content.trim(),
      category: noteForm.value.category,
      priority: noteForm.value.priority,
      color: noteForm.value.color,
      isPinned: noteForm.value.isPinned,
      remindTime: noteForm.value.remindTime
    }
    
    let response
    if (isEditMode.value && noteForm.value.id) {
      // 更新便签
      response = await notesAPI.updateNote(noteForm.value.id, noteData)
    } else {
      // 创建便签
      response = await notesAPI.createNote(noteData, 'admin')
    }
    
    if (response.code === 200) {
      ElMessage.success(isEditMode.value ? '便签更新成功' : '便签创建成功')
      noteDialogVisible.value = false
      await loadNotes() // 重新加载便签列表
    } else {
      ElMessage.error(response.msg || '操作失败')
    }
  } catch (error) {
    console.error('保存便签失败:', error)
    ElMessage.error('操作失败')
  } finally {
    saving.value = false
  }
}

// 切换置顶状态
const togglePin = async (note, index) => {
  if (!note.id) {
    ElMessage.warning('本地便签不支持置顶功能')
    return
  }
  
  try {
    const newPinStatus = !note.isPinned
    const response = await notesAPI.togglePin(note.id, newPinStatus)
    
    if (response.code === 200) {
      ElMessage.success(newPinStatus ? '已置顶' : '已取消置顶')
      await loadNotes() // 重新加载便签列表
    } else {
      ElMessage.error(response.msg || '操作失败')
    }
  } catch (error) {
    console.error('切换置顶状态失败:', error)
    ElMessage.error('操作失败')
  }
}

// 删除便签
const removeNote = (index) => {
  const note = notes.value[index]
  
  ElMessage.confirm('确定要删除这条便签吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      if (note.id) {
        const response = await notesAPI.deleteNote(note.id)
        if (response.code === 200) {
          ElMessage.success('便签已删除')
          await loadNotes() // 重新加载便签列表
        } else {
          ElMessage.error('删除失败：' + response.msg)
        }
      } else {
        // 删除本地数据（兼容旧数据）
        notes.value.splice(index, 1)
        ElMessage.success('便签已删除')
      }
    } catch (error) {
      console.error('删除便签失败:', error)
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

// 格式化日期时间
const formatDateTime = (dateTime) => {
  if (!dateTime) return ''
  
  const date = new Date(dateTime)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hour = String(date.getHours()).padStart(2, '0')
  const minute = String(date.getMinutes()).padStart(2, '0')
  
  return `${year}-${month}-${day} ${hour}:${minute}`
}

// 导航到指定页面
const navigateTo = (path) => {
  router.push(path)
}

// 确保首页所有数据都有默认值，防止在API调用失败时页面崩溃
const initDefaultData = () => {
  // 如果用户信息不存在，使用默认值
  if (!userInfo.value) {
    userStore.setUserInfo({
      name: '管理员',
      avatar: '',
      role: 'admin'
    })
  }
}

// 加载概览数据 - 连接真实API
const loadOverviewData = async () => {
  try {
    console.log('尝试从API获取首页概览数据')
    const response = await dashboardAPI.getOverview()
    
    if (response && response.code === 200 && response.data) {
      const data = response.data
      console.log('获取到概览数据:', data)
      
      // 转换API数据为前端需要的格式
      if (data.keyMetrics) {
        const metrics = data.keyMetrics
        overviewData.value = [
          {
            title: '今日营业额',
            value: metrics.totalRevenue ? `¥${metrics.totalRevenue.value || 0}` : '¥0',
            icon: 'Money',
            trend: metrics.totalRevenue?.change || 0,
            bgColor: 'rgba(64, 158, 255, 0.1)',
            iconColor: '#409EFF'
          },
          {
            title: '订单总数',
            value: metrics.totalOrders?.value?.toString() || '0',
            icon: 'ShoppingCart',
            trend: metrics.totalOrders?.change || 0,
            bgColor: 'rgba(103, 194, 58, 0.1)',
            iconColor: '#67C23A'
          },
          {
            title: '客流量',
            value: metrics.totalCustomers?.value?.toString() || '0',
            icon: 'User',
            trend: metrics.totalCustomers?.change || 0,
            bgColor: 'rgba(230, 162, 60, 0.1)',
            iconColor: '#E6A23C'
          },
          {
            title: '窗口数',
            value: data.operationalStatus?.activeWindows?.toString() || '0',
            icon: 'Shop',
            trend: 0,
            bgColor: 'rgba(245, 108, 108, 0.1)',
            iconColor: '#F56C6C'
          }
        ]
      } else {
        // 如果keyMetrics不存在，使用默认数据结构
        overviewData.value = [
          {
            title: '今日营业额',
            value: '¥0',
            icon: 'Money',
            trend: 0,
            bgColor: 'rgba(64, 158, 255, 0.1)',
            iconColor: '#409EFF'
          },
          {
            title: '订单总数',
            value: '0',
            icon: 'ShoppingCart',
            trend: 0,
            bgColor: 'rgba(103, 194, 58, 0.1)',
            iconColor: '#67C23A'
          },
          {
            title: '客流量',
            value: '0',
            icon: 'User',
            trend: 0,
            bgColor: 'rgba(230, 162, 60, 0.1)',
            iconColor: '#E6A23C'
          },
          {
            title: '窗口数',
            value: '0',
            icon: 'Shop',
            trend: 0,
            bgColor: 'rgba(245, 108, 108, 0.1)',
            iconColor: '#F56C6C'
          }
        ]
      }
    } else {
      console.log('API返回数据格式异常，使用模拟数据')
      overviewData.value = mockOverviewData.value
    }
  } catch (error) {
    console.error('加载概览数据失败:', error)
    // 当API调用失败时使用本地模拟数据
    overviewData.value = mockOverviewData.value
    ElMessage.warning('数据加载失败，显示本地缓存数据')
  }
}

// 系统公告数据
const activities = ref([])
const unreadCount = ref(0)

// 获取公告类型对应的Timeline类型
const getAnnouncementType = (type) => {
  const typeMap = {
    meal: 'success',
    order: 'primary',
    promotion: 'warning',
    campus: 'info',
    canteen: 'primary',
    system: 'primary',
    activity: 'success',
    announcement: 'info'
  }
  return typeMap[type] || 'primary'
}

// 获取公告类型对应的Tag类型
const getAnnouncementTagType = (type) => {
  const typeMap = {
    meal: 'success',
    order: '',
    promotion: 'warning',
    campus: 'info',
    canteen: '',
    system: '',
    activity: 'success',
    announcement: 'info'
  }
  return typeMap[type] || ''
}

// 获取公告类型标签
const getAnnouncementTypeLabel = (type) => {
  const labels = {
    meal: '用餐',
    order: '订单',
    promotion: '优惠',
    campus: '校园',
    canteen: '食堂',
    system: '系统',
    activity: '活动',
    announcement: '公告'
  }
  return labels[type] || '系统'
}

// 加载系统公告
const loadAnnouncements = async () => {
  try {
    console.log('加载系统公告')
    const response = await notificationsAPI.getRecentNotifications('admin', 10)
    
    if (response && response.code === 200 && response.data) {
      // 从本地存储获取已读状态
      const readStatus = getReadStatusFromStorage()
      
      activities.value = response.data.map(item => ({
        id: item.id,
        title: item.title,
        content: item.content,
        type: item.type || 'system',
        sendTime: item.sendTime,
        isRead: readStatus[item.id] || false, // 使用本地存储的已读状态
        color: getAnnouncementColor(item.type, readStatus[item.id] || false)
      }))
      
      // 计算未读数量
      unreadCount.value = activities.value.filter(item => !item.isRead).length
      console.log('系统公告加载成功，数量:', activities.value.length, '未读:', unreadCount.value)
    } else {
      console.log('API返回数据格式异常，使用默认公告')
      useDefaultAnnouncements()
    }
  } catch (error) {
    console.error('加载系统公告失败:', error)
    useDefaultAnnouncements()
  }
}

// 从本地存储获取已读状态
const getReadStatusFromStorage = () => {
  try {
    const stored = localStorage.getItem('admin_notifications_read_status')
    return stored ? JSON.parse(stored) : {}
  } catch (error) {
    console.error('获取本地已读状态失败:', error)
    return {}
  }
}

// 保存已读状态到本地存储
const saveReadStatusToStorage = (readStatus) => {
  try {
    localStorage.setItem('admin_notifications_read_status', JSON.stringify(readStatus))
  } catch (error) {
    console.error('保存本地已读状态失败:', error)
  }
}

// 使用默认公告数据
const useDefaultAnnouncements = () => {
  // 从本地存储获取已读状态
  const readStatus = getReadStatusFromStorage()
  
  activities.value = [
    {
      id: 'default_1',
      title: '系统更新通知',
      content: '系统已更新至4.2.0版本，修复了多项已知问题并优化了性能',
      timestamp: '2024-05-08 10:00:00',
      type: 'system',
      color: getAnnouncementColor('system', readStatus['default_1'] || false),
      isRead: readStatus['default_1'] || false
    },
    {
      id: 'default_2',
      title: '活动通知',
      content: '食堂将举办"美食节"活动，5月15日开始，欢迎大家参与品尝各种特色美食',
      timestamp: '2024-05-06 14:30:00',
      type: 'activity',
      color: getAnnouncementColor('activity', readStatus['default_2'] || false),
      isRead: readStatus['default_2'] || false
    },
    {
      id: 'default_3',
      title: '报告提醒',
      content: '本月食堂经营分析报告已生成，请管理员及时查看',
      timestamp: '2024-05-01 09:00:00',
      type: 'announcement',
      color: getAnnouncementColor('announcement', readStatus['default_3'] || false),
      isRead: readStatus['default_3'] || false
    }
  ]
  unreadCount.value = activities.value.filter(item => !item.isRead).length
}

// 获取公告颜色
const getAnnouncementColor = (type, isRead) => {
  if (isRead) {
    return '#909399' // 已读显示灰色
  }
  
  const colorMap = {
    meal: '#67C23A',
    order: '#409EFF',
    promotion: '#E6A23C',
    campus: '#F56C6C',
    canteen: '#409EFF',
    system: '#409EFF',
    activity: '#67C23A',
    announcement: '#F56C6C'
  }
  return colorMap[type] || '#409EFF'
}

// 标记单个公告已读
const markAsRead = async (id, index) => {
  try {
    // 调用后端API（虽然后端不实际处理，但保持接口一致性）
    const response = await notificationsAPI.markAsRead(id)
    if (response.code === 200) {
      // 更新本地状态
      activities.value[index].isRead = true
      activities.value[index].color = '#909399'
      unreadCount.value = activities.value.filter(item => !item.isRead).length
      
      // 保存到本地存储
      const readStatus = getReadStatusFromStorage()
      readStatus[id] = true
      saveReadStatusToStorage(readStatus)
      
      ElMessage.success('已标记为已读')
    } else {
      ElMessage.error('标记失败：' + response.msg)
    }
  } catch (error) {
    console.error('标记公告已读失败:', error)
    // 即使API调用失败，也在本地标记为已读
    activities.value[index].isRead = true
    activities.value[index].color = '#909399'
    unreadCount.value = activities.value.filter(item => !item.isRead).length
    
    // 保存到本地存储
    const readStatus = getReadStatusFromStorage()
    readStatus[id] = true
    saveReadStatusToStorage(readStatus)
    
    ElMessage.success('已标记为已读')
  }
}

// 全部标记已读
const markAllAsRead = async () => {
  try {
    const unreadIds = activities.value
      .filter(item => !item.isRead && item.id)
      .map(item => item.id)
    
    if (unreadIds.length > 0) {
      // 调用后端API（虽然后端不实际处理，但保持接口一致性）
      const response = await notificationsAPI.batchMarkAsRead(unreadIds)
      if (response.code === 200) {
        // 更新本地状态
        const readStatus = getReadStatusFromStorage()
        activities.value.forEach(item => {
          if (!item.isRead) {
            item.isRead = true
            item.color = '#909399'
            readStatus[item.id] = true
          }
        })
        unreadCount.value = 0
        
        // 保存到本地存储
        saveReadStatusToStorage(readStatus)
        
        ElMessage.success('全部标记为已读')
      } else {
        ElMessage.error('批量标记失败：' + response.msg)
      }
    } else {
      ElMessage.success('没有未读公告')
    }
  } catch (error) {
    console.error('批量标记公告已读失败:', error)
    // 即使API调用失败，也在本地标记为已读
    const readStatus = getReadStatusFromStorage()
    activities.value.forEach(item => {
      if (!item.isRead) {
        item.isRead = true
        item.color = '#909399'
        readStatus[item.id] = true
      }
    })
    unreadCount.value = 0
    
    // 保存到本地存储
    saveReadStatusToStorage(readStatus)
    
    ElMessage.success('全部标记为已读')
  }
}

// 加载便签数据
const loadNotes = async () => {
  try {
    // 根据showAllNotes状态选择API接口
    const response = showAllNotes.value 
      ? await notesAPI.getAllNotes('admin')
      : await notesAPI.getNoteList('admin')
      
    if (response.code === 200) {
      notes.value = response.data.map(note => ({
        id: note.id,
        createdAt: note.createdAt,
        updatedAt: note.updatedAt,
        content: note.content,
        title: note.title,
        category: note.category,
        priority: note.priority,
        color: note.color,
        isPinned: note.isPinned,
        remindTime: note.remindTime,
        status: note.status,
        completedAt: note.completedAt
      }))
    }
  } catch (error) {
    console.error('加载便签失败:', error)
    // 使用默认便签数据
    notes.value = [
      {
        id: null,
        time: '2024-05-08 09:30',
        content: '今日第三食堂需要加强卫生检查，上周顾客有投诉。',
        category: 'important',
        priority: 2,
        color: '#E6A23C',
        isPinned: false,
        status: 'active'
      },
      {
        id: null,
        time: '2024-05-07 15:45',
        content: '明天配送新鲜蔬菜，需要提前准备存储空间。',
        category: 'reminder',
        priority: 1,
        color: '#409EFF',
        isPinned: false,
        status: 'active'
      }
    ]
  }
}

// 处理显示所有便签的切换
const handleShowAllNotesChange = async (value) => {
  console.log('切换便签显示模式:', value ? '显示全部' : '仅可见')
  await loadNotes()
}

// 标记便签为已完成
const markNoteCompleted = async (note, index) => {
  if (!note.id) {
    ElMessage.warning('本地便签不支持状态操作')
    return
  }
  
  try {
    const response = await notesAPI.markCompleted(note.id)
    
    if (response.code === 200) {
      ElMessage.success('便签已标记为完成')
      await loadNotes() // 重新加载便签列表
    } else {
      ElMessage.error(response.msg || '操作失败')
    }
  } catch (error) {
    console.error('标记便签完成失败:', error)
    ElMessage.error('操作失败')
  }
}

// 标记便签为活跃状态
const markNoteActive = async (note, index) => {
  if (!note.id) {
    ElMessage.warning('本地便签不支持状态操作')
    return
  }
  
  try {
    const response = await notesAPI.markActive(note.id)
    
    if (response.code === 200) {
      ElMessage.success('便签已重新激活')
      await loadNotes() // 重新加载便签列表
    } else {
      ElMessage.error(response.msg || '操作失败')
    }
  } catch (error) {
    console.error('激活便签失败:', error)
    ElMessage.error('操作失败')
  }
}

// 更新当前时间
const updateCurrentTime = () => {
  const now = new Date()
  const year = now.getFullYear()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  const day = String(now.getDate()).padStart(2, '0')
  const hour = String(now.getHours()).padStart(2, '0')
  const minute = String(now.getMinutes()).padStart(2, '0')
  const second = String(now.getSeconds()).padStart(2, '0')
  const dayOfWeek = ['日', '一', '二', '三', '四', '五', '六'][now.getDay()]
  
  currentTime.value = `${year}年${month}月${day}日 ${hour}:${minute}:${second} 星期${dayOfWeek}`
}

// 组件挂载时处理
onMounted(async () => {
  // 初始化默认数据，确保页面有基本内容
  initDefaultData()
  
  // 更新时间
  updateCurrentTime()
  timerInterval.value = setInterval(updateCurrentTime, 1000)
  
  try {
    // 并行加载数据
    await Promise.all([
      loadOverviewData(),
      loadNotes(),
      loadAnnouncements()
    ])
  } catch (error) {
    console.error('组件初始化错误:', error)
    // 出现错误时使用本地模拟数据
    overviewData.value = mockOverviewData.value
    useDefaultAnnouncements()
  }
})

onUnmounted(() => {
  if (timerInterval.value) {
    clearInterval(timerInterval.value)
  }
})
</script>

<style scoped>
.home-container {
  padding: 10px;
}

.welcome-card {
  margin-bottom: 20px;
}

.welcome-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left h2 {
  margin: 0 0 10px 0;
  color: #303133;
  font-weight: 500;
}

.header-left p {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-welcome {
  margin-left: 15px;
}

.user-welcome h3 {
  margin: 0 0 5px 0;
  font-weight: 500;
  color: #303133;
}

.user-welcome p {
  margin: 0;
  font-size: 12px;
  color: #909399;
}

.shortcut-section {
  margin-bottom: 20px;
}

.shortcut-card {
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;
}

.shortcut-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 15px rgba(0, 0, 0, 0.1);
}

.shortcut-content {
  display: flex;
  align-items: center;
  padding: 5px;
}

.shortcut-info {
  margin-left: 15px;
}

.shortcut-info h3 {
  margin: 0 0 5px 0;
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}

.shortcut-info p {
  margin: 0;
  font-size: 12px;
  color: #909399;
}

.overview-section {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.overview-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
  padding: 10px;
}

.overview-item {
  display: flex;
  align-items: center;
  padding: 15px;
  border-radius: 4px;
  background-color: #fff;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

.item-icon {
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 6px;
}

.item-content {
  flex: 1;
  margin-left: 15px;
}

.item-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
  line-height: 1;
}

.item-title {
  margin-top: 5px;
  font-size: 14px;
  color: #909399;
}

.item-trend {
  display: flex;
  align-items: center;
  font-size: 12px;
}

.item-trend.up {
  color: #67C23A;
}

.item-trend.down {
  color: #F56C6C;
}

.quick-notes {
  max-height: 300px;
  overflow-y: auto;
}

.note-item {
  padding: 10px;
  margin-bottom: 10px;
  background-color: #f9f9f9;
  border-radius: 4px;
  border-left: 3px solid #409EFF;
  transition: all 0.3s ease;
}

.note-item.completed {
  background-color: #f0f9ff;
  opacity: 0.8;
  border-left-color: #67C23A;
}

.note-item.completed .note-content {
  text-decoration: line-through;
  color: #909399;
}

.note-item.completed .note-title {
  text-decoration: line-through;
  color: #909399;
}

.note-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 5px;
}

.note-meta {
  display: flex;
  align-items: center;
}

.note-time {
  font-size: 12px;
  color: #909399;
}

.note-actions-btn {
  display: flex;
  align-items: center;
}

.note-title {
  font-size: 14px;
  color: #606266;
  margin-top: 5px;
  margin-bottom: 5px;
}

.note-content {
  font-size: 14px;
  color: #606266;
  word-break: break-all;
}

.note-footer {
  margin-top: 5px;
}

.empty-notes {
  text-align: center;
  color: #909399;
  padding: 20px 0;
}

.announcement-card {
  margin-bottom: 20px;
}

.note-actions {
  display: flex;
  align-items: center;
}

.note-actions .el-select {
  margin-right: 10px;
}

.note-actions .el-button {
  margin-left: 10px;
}

.note-actions .el-tag {
  margin-left: 10px;
}

.note-actions .el-icon {
  margin-left: 5px;
}

.pin-icon {
  margin-left: 5px;
}

.announcement-card {
  margin-bottom: 20px;
}

.announcement-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.announcement-content {
  width: 100%;
}

.announcement-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
}

.announcement-title {
  font-weight: 500;
  color: #303133;
  margin-right: 10px;
}

.announcement-text {
  color: #606266;
  line-height: 1.5;
}

.announcement-actions-btn {
  display: flex;
  align-items: center;
  gap: 5px;
}

.unread-announcement {
  font-weight: 500;
}

.unread-announcement .announcement-title {
  color: #409EFF;
}

.empty-announcements {
  text-align: center;
  color: #909399;
  padding: 20px 0;
}

.pin-icon {
  margin-left: 5px;
}
</style> 