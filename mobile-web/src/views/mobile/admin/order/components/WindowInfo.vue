<!-- 窗口信息组件 - 商家控制功能区域 -->
<template>
  <div class="window-control">
    <div v-if="loading" class="loading-container">
      <el-icon class="is-loading"><Loading /></el-icon>
      <span>加载窗口信息中...</span>
    </div>
    
    <div v-else-if="error" class="error-container">
      <el-icon><Warning /></el-icon>
      <span>{{ error }}</span>
      <el-button size="small" type="primary" @click="refreshWindowInfo">重新加载</el-button>
    </div>
    
    <div v-else class="window-info">
      <!-- 餐厅位置信息和营业时间 -->
      <div class="header-top">
        <div class="header-top-row">
          <div class="location-info clickable" @click="handleEditLocation">
            <el-icon><Location /></el-icon>
            <span class="canteen-name">{{ windowData.restaurantName || '餐厅名称' }}</span>
            <el-divider direction="vertical" />
            <span class="floor-info">{{ windowData.floor || 1 }}层</span>
            <el-icon class="edit-icon"><Edit /></el-icon>
          </div>
          <div class="status-controls">
            <el-tag size="small" :type="getStatusTagType(windowData.status)">
              {{ getStatusText(windowData.status) }}
            </el-tag>
            <el-switch
              v-model="windowStatus"
              @change="handleWindowStatusChange"
              class="status-switch"
              :loading="statusUpdating"
              :style="{
                '--el-switch-on-color': '#07c160',
                '--el-switch-off-color': 'rgba(0,0,0,0.25)'
              }"
            />
          </div>
        </div>
        <div class="operation-time clickable" @click="handleEditTime">
          <el-icon><Timer /></el-icon>
          <span>{{ formatOperatingHours(windowData) }}</span>
          <el-icon class="edit-icon"><Edit /></el-icon>
        </div>
      </div>
      
      <!-- 窗口名称和状态 -->
      <div class="header-bottom">
        <span class="window-name clickable" @click="handleEditName">
          {{ windowData.name || '窗口名称' }}
          <el-icon class="edit-icon"><Edit /></el-icon>
        </span>
        <el-dropdown @command="handleCommand" trigger="click" class="more-dropdown">
          <el-button size="small" type="primary" plain>
            <el-icon><Setting /></el-icon>
          </el-button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="editWindow">
                <el-icon><Edit /></el-icon>编辑窗口
              </el-dropdown-item>
              <el-dropdown-item command="printSettings">
                <el-icon><Printer /></el-icon>打印设置
              </el-dropdown-item>
              <el-dropdown-item command="refreshInfo">
                <el-icon><Refresh /></el-icon>刷新信息
              </el-dropdown-item>
              <el-dropdown-item command="logout" divided>
                <el-icon><SwitchButton /></el-icon>退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>
    
    <!-- 窗口编辑对话框 -->
    <WindowEditDialog
      v-model="editDialogVisible"
      :window-data="windowData"
      @update="handleWindowUpdate"
    />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch, defineProps, defineEmits } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Location, Timer, Edit, Setting, Printer, SwitchButton, Loading, Warning, Refresh } from '@element-plus/icons-vue'
import { mobileWindowApi } from '@/api/mobileWindow'
import WindowEditDialog from './WindowEditDialog.vue'

const props = defineProps({
  windowId: {
    type: Number,
    required: true
  },
  autoRefresh: {
    type: Boolean,
    default: false
  },
  refreshInterval: {
    type: Number,
    default: 300000 // 5分钟
  }
})

const emit = defineEmits([
  'edit-location', 
  'edit-time', 
  'edit-name', 
  'status-change', 
  'edit-window', 
  'open-print-settings', 
  'logout',
  'window-updated',
  'data-loaded',
  'data-error'
])

// 数据状态
const loading = ref(false)
const error = ref('')
const windowData = ref({
  id: null,
  name: '',
  status: 'closed',
  restaurantName: '',
  floor: 1,
  operatingHours: '',
  description: '',
  position: '',
  contactPhone: '',
  capacity: 0,
  windowType: '',
  isPopular: false
})

// 操作状态
const statusUpdating = ref(false)
const editDialogVisible = ref(false)
let refreshTimer = null

// 计算属性
const windowStatus = computed({
  get: () => windowData.value.status === 'open',
  set: (value) => {
    // 这里只更新显示状态，实际更新通过API调用
  }
})

// 获取状态标签类型
const getStatusTagType = (status) => {
  const statusMap = {
    'open': 'success',
    'closed': 'danger',
    'maintenance': 'warning'
  }
  return statusMap[status] || 'info'
}

// 获取状态文本
const getStatusText = (status) => {
  const statusMap = {
    'open': '营业中',
    'closed': '已打烊',
    'maintenance': '维护中'
  }
  return statusMap[status] || '未知状态'
}

// 格式化营业时间
const formatOperatingHours = (windowData) => {
  // 优先使用后端格式化后的完整营业时间（支持多时间段）
  if (windowData && windowData.businessHoursFormatted) {
    return windowData.businessHoursFormatted
  }
  
  // 其次使用openTime和closeTime字段（单时间段兼容）
  if (windowData && windowData.openTime && windowData.closeTime) {
    return `${windowData.openTime} - ${windowData.closeTime}`
  }
  
  // 兼容旧的operatingHours字段
  const hours = windowData?.operatingHours
  if (!hours) return '营业时间未设置'
  
  // 如果是简单的字符串，直接返回
  if (typeof hours === 'string') {
    return hours
  }
  
  // 如果是对象格式，进行格式化
  if (typeof hours === 'object' && hours.start && hours.end) {
    return `${hours.start} - ${hours.end}`
  }
  
  return '营业时间未设置'
}

// 加载窗口信息
const loadWindowInfo = async () => {
  if (!props.windowId) {
    error.value = '窗口ID不能为空'
    return
  }

  try {
    loading.value = true
    error.value = ''
    
    const response = await mobileWindowApi.getWindowById(props.windowId)
    
    if (response.code === 200 && response.data) {
      windowData.value = {
        ...windowData.value,
        ...response.data
      }
      
      emit('data-loaded', windowData.value)
    } else {
      throw new Error(response.message || '获取窗口信息失败')
    }
  } catch (err) {
    console.error('加载窗口信息失败:', err)
    error.value = err.message || '加载窗口信息失败'
    emit('data-error', err)
  } finally {
    loading.value = false
  }
}

// 刷新窗口信息
const refreshWindowInfo = () => {
  loadWindowInfo()
}

// 启动自动刷新
const startAutoRefresh = () => {
  if (props.autoRefresh && !refreshTimer) {
    refreshTimer = setInterval(loadWindowInfo, props.refreshInterval)
  }
}

// 停止自动刷新
const stopAutoRefresh = () => {
  if (refreshTimer) {
    clearInterval(refreshTimer)
    refreshTimer = null
  }
}

// 处理位置编辑
const handleEditLocation = () => {
  emit('edit-location', windowData.value)
}

// 处理时间编辑
const handleEditTime = () => {
  emit('edit-time', windowData.value)
}

// 处理名称编辑
const handleEditName = () => {
  emit('edit-name', windowData.value)
}

// 处理窗口状态变更
const handleWindowStatusChange = async (value) => {
  if (statusUpdating.value) return
  
  try {
    statusUpdating.value = true
    const newStatus = value ? 'open' : 'closed'
    
    const response = await mobileWindowApi.updateWindowStatus(props.windowId, newStatus)
    
    if (response.code === 200) {
      windowData.value.status = newStatus
      ElMessage.success(value ? '窗口已开启' : '窗口已关闭')
      emit('status-change', newStatus, windowData.value)
    } else {
      throw new Error(response.message || '状态更新失败')
    }
  } catch (err) {
    console.error('状态更新失败:', err)
    ElMessage.error(err.message || '状态更新失败')
    
    // 恢复原状态
    windowData.value.status = windowData.value.status
  } finally {
    statusUpdating.value = false
  }
}

// 处理窗口信息更新
const handleWindowUpdate = async (updatedData) => {
  try {
    const response = await mobileWindowApi.updateWindow(props.windowId, updatedData)
    
    if (response.code === 200) {
      windowData.value = { ...windowData.value, ...updatedData }
      ElMessage.success('窗口信息更新成功')
      emit('window-updated', windowData.value)
    } else {
      throw new Error(response.message || '更新失败')
    }
  } catch (err) {
    console.error('窗口信息更新失败:', err)
    ElMessage.error(err.message || '更新失败')
  }
}

// 处理更多操作菜单
const handleCommand = (command) => {
  switch (command) {
    case 'editWindow':
      editDialogVisible.value = true
      emit('edit-window', windowData.value)
      break
    case 'printSettings':
      emit('open-print-settings', windowData.value)
      break
    case 'refreshInfo':
      refreshWindowInfo()
      break
    case 'logout':
      ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        emit('logout')
      }).catch(() => {})
      break
  }
}

// 监听windowId变化
watch(() => props.windowId, (newId) => {
  if (newId) {
    loadWindowInfo()
  }
}, { immediate: true })

// 组件挂载
onMounted(() => {
  if (props.windowId) {
    loadWindowInfo()
  }
  startAutoRefresh()
})

// 组件卸载
onUnmounted(() => {
  stopAutoRefresh()
})

// 暴露方法给父组件
defineExpose({
  refreshWindowInfo,
  loadWindowInfo,
  startAutoRefresh,
  stopAutoRefresh,
  windowData: computed(() => windowData.value)
})
</script>

<style scoped>
/* 顶部窗口信息区域 */
.window-control {
  background: linear-gradient(120deg, #1a6fc9 0%, #2484e4 100%);
  padding: 20px 16px;
  border-radius: 0 0 20px 20px;
  box-shadow: 0 4px 20px rgba(26, 111, 201, 0.2);
  color: #fff;
  margin-bottom: 20px;
  min-height: 120px;
  position: relative;
}

.window-info {
  width: 100%;
}

/* 加载和错误状态 */
.loading-container,
.error-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 20px;
  text-align: center;
  min-height: 80px;
}

.loading-container .el-icon {
  font-size: 24px;
  margin-bottom: 8px;
}

.error-container {
  color: #ffcccb;
}

.error-container .el-icon {
  font-size: 20px;
  margin-bottom: 8px;
}

.error-container .el-button {
  margin-top: 10px;
  color: #fff;
  border-color: rgba(255, 255, 255, 0.3);
  background: rgba(255, 255, 255, 0.1);
}

.error-container .el-button:hover {
  background: rgba(255, 255, 255, 0.2);
  border-color: rgba(255, 255, 255, 0.5);
}

.header-top {
  margin-bottom: 12px;
}

.header-top-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.location-info {
  display: flex;
  align-items: center;
  font-size: 14px;
  transition: all 0.2s ease;
}

.location-info:hover {
  opacity: 0.9;
}

.canteen-name {
  font-weight: 600;
  margin: 0 8px;
}

.floor-info {
  margin: 0 8px;
}

.operation-time {
  display: flex;
  align-items: center;
  font-size: 13px;
  opacity: 0.9;
  transition: all 0.2s ease;
}

.operation-time:hover {
  opacity: 1;
}

.operation-time .el-icon {
  margin-right: 8px;
}

.header-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
  
.window-name {
  font-size: 20px;
  font-weight: 700;
  display: flex;
  align-items: center;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.1);
  transition: all 0.2s ease;
}

.window-name:hover {
  opacity: 0.9;
}

.status-controls {
  display: flex;
  align-items: center;
  gap: 10px;
}

.status-switch {
  margin-left: 10px;
}

:deep(.status-switch.is-disabled) {
  opacity: 0.6;
}

.edit-icon {
  font-size: 14px;
  margin-left: 5px;
  opacity: 0.7;
  transition: opacity 0.2s;
}

.clickable {
  cursor: pointer;
  transition: opacity 0.2s;
  user-select: none;
}

.clickable:hover .edit-icon {
  opacity: 1;
}

.clickable:active {
  opacity: 0.8;
}

.more-dropdown :deep(.el-button) {
  background: rgba(255, 255, 255, 0.1);
  border-color: rgba(255, 255, 255, 0.3);
  color: #fff;
  transition: all 0.2s ease;
}

.more-dropdown :deep(.el-button:hover) {
  background: rgba(255, 255, 255, 0.2);
  border-color: rgba(255, 255, 255, 0.5);
}

/* 响应式适配 */
@media screen and (max-width: 480px) {
  .window-control {
    padding: 15px 12px;
    min-height: 100px;
  }
  
  .header-bottom {
    margin-top: 10px;
  }
  
  .window-name {
    font-size: 18px;
  }
  
  .canteen-name, .floor-info {
    margin: 0 5px;
  }
  
  .loading-container,
  .error-container {
    padding: 15px;
    min-height: 60px;
  }
  
  .loading-container .el-icon {
    font-size: 20px;
  }
  
  .error-container .el-icon {
    font-size: 18px;
  }
}

@media screen and (max-width: 360px) {
  .window-control {
    padding: 12px 10px;
  }
  
  .window-name {
    font-size: 16px;
  }
  
  .location-info,
  .operation-time {
    font-size: 13px;
  }
}
</style> 