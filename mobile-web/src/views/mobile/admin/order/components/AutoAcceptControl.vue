<template>
  <div class="auto-accept-control">
    <el-card class="control-card" shadow="never">
      <!-- 可点击的头部区域 -->
      <template #header>
        <div class="card-header" @click="toggleExpanded">
          <div class="header-left">
            <el-icon class="header-icon" :class="{ 'active': autoAcceptEnabled }">
              <Timer />
            </el-icon>
            <span class="header-title">自动接单</span>
            <!-- 折叠状态下的快速状态显示 -->
            <span v-if="!expanded" class="quick-status">
              <el-tag 
                :type="autoAcceptEnabled ? 'success' : 'info'" 
                effect="light" 
                size="small">
                {{ autoAcceptEnabled ? '已启用' : '已禁用' }}
              </el-tag>
              <span v-if="autoAcceptEnabled" class="quick-info">
                {{ defaultEstimatedTime }}分钟 / {{ autoAcceptDelay }}秒延迟
              </span>
            </span>
          </div>
          <div class="header-right">
            <!-- 折叠状态下的开关 -->
            <el-switch
              v-if="!expanded"
              v-model="autoAcceptEnabled"
              :loading="switching"
              @change="handleSwitchChange"
              @click.stop
              active-text=""
              inactive-text=""
              active-color="#67c23a"
              inactive-color="#dcdfe6"
              size="small"
            />
            <!-- 折叠/展开按钮 -->
            <el-icon class="expand-icon" :class="{ 'expanded': expanded }">
              <ArrowDown />
            </el-icon>
          </div>
        </div>
      </template>

      <!-- 可折叠的内容区域 -->
      <el-collapse-transition>
        <div v-show="expanded" class="control-content">
          <!-- 开关控制区域 -->
          <div class="switch-section">
            <div class="switch-row">
              <span class="switch-label">启用自动接单</span>
              <el-switch
                v-model="autoAcceptEnabled"
                :loading="switching"
                @change="handleSwitchChange"
                active-color="#67c23a"
                inactive-color="#dcdfe6"
              />
            </div>
          </div>

          <!-- 状态显示区域 -->
          <div class="status-section">
            <div class="status-row">
              <div class="status-item">
                <span class="status-label">状态:</span>
                <span class="status-value" :style="{ color: autoAcceptEnabled ? '#67c23a' : '#909399' }">
                  {{ autoAcceptEnabled ? '已启用' : '已禁用' }}
                </span>
              </div>
              <div class="status-item">
                <span class="status-label">预计时间:</span>
                <span class="status-value">{{ defaultEstimatedTime }}分钟</span>
              </div>
              <div class="status-item">
                <span class="status-label">延迟:</span>
                <span class="status-value">{{ autoAcceptDelay }}秒</span>
              </div>
            </div>
          </div>

          <!-- 设置区域 -->
          <div v-if="autoAcceptEnabled" class="settings-section">
            <div class="settings-row">
              <span class="setting-label">预计时间</span>
              <div class="setting-control">
                <el-input-number
                  v-model="tempEstimatedTime"
                  :min="5"
                  :max="120"
                  :step="1"
                  size="small"
                  style="width: 100px;"
                  @change="updateEstimatedTime"
                  :loading="updating"
                />
                <span class="unit">分钟</span>
              </div>
            </div>
            
            <div class="settings-row">
              <span class="setting-label">接单延迟</span>
              <div class="setting-control">
                <el-input-number
                  v-model="tempAutoAcceptDelay"
                  :min="5"
                  :max="300"
                  :step="5"
                  size="small"
                  style="width: 100px;"
                  @change="updateAutoAcceptDelay"
                  :loading="updating"
                />
                <span class="unit">秒</span>
              </div>
            </div>
          </div>

          <!-- 说明区域 -->
          <div class="description-section">
            <div class="description-compact">
              <el-text type="info" size="small">
                <el-icon><InfoFilled /></el-icon>
                开启后将在订单支付{{ autoAcceptDelay }}秒后自动接单，预计制作时间{{ defaultEstimatedTime }}分钟
              </el-text>
            </div>
          </div>
        </div>
      </el-collapse-transition>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Timer, Clock, InfoFilled, ArrowDown } from '@element-plus/icons-vue'
import { autoAcceptAPI } from '@/api/autoAccept'

const props = defineProps({
  windowId: {
    type: Number,
    required: true
  }
})

const emit = defineEmits(['status-change'])

// 响应式数据
const autoAcceptEnabled = ref(false)
const defaultEstimatedTime = ref(15)
const tempEstimatedTime = ref(15)
const autoAcceptDelay = ref(30)
const tempAutoAcceptDelay = ref(30)
const switching = ref(false)
const updating = ref(false)
const expanded = ref(true)

// 加载自动接单状态
const loadAutoAcceptStatus = async () => {
  try {
    const response = await autoAcceptAPI.getAutoAcceptStatus(props.windowId)
    if (response.code === 200) {
      autoAcceptEnabled.value = response.data.enabled
      defaultEstimatedTime.value = response.data.defaultEstimatedTime
      tempEstimatedTime.value = response.data.defaultEstimatedTime
      autoAcceptDelay.value = response.data.autoAcceptDelay
      tempAutoAcceptDelay.value = response.data.autoAcceptDelay
    } else {
      console.error('获取自动接单状态失败:', response.message)
    }
  } catch (error) {
    console.error('获取自动接单状态失败:', error)
  }
}

// 处理开关变化
const handleSwitchChange = async (enabled) => {
  switching.value = true
  try {
    if (enabled) {
      // 启用自动接单
      const response = await autoAcceptAPI.enableAutoAccept(props.windowId, defaultEstimatedTime.value)
      if (response.code === 200) {
        ElMessage.success('自动接单已开启')
        emit('status-change', { enabled: true, defaultTime: defaultEstimatedTime.value })
      } else {
        throw new Error(response.message || '启用失败')
      }
    } else {
      // 禁用自动接单
      const response = await autoAcceptAPI.disableAutoAccept(props.windowId)
      if (response.code === 200) {
        ElMessage.success('自动接单已关闭')
        emit('status-change', { enabled: false })
      } else {
        throw new Error(response.message || '关闭失败')
      }
    }
  } catch (error) {
    console.error('切换自动接单状态失败:', error)
    ElMessage.error(error.message || '操作失败')
    // 恢复开关状态
    autoAcceptEnabled.value = !enabled
  } finally {
    switching.value = false
  }
}

// 更新预计时间
const updateEstimatedTime = async () => {
  if (tempEstimatedTime.value < 5 || tempEstimatedTime.value > 120) {
    ElMessage.warning('预计时间必须在5-120分钟之间')
    return
  }

  updating.value = true
  try {
    const response = await autoAcceptAPI.setDefaultEstimatedTime(props.windowId, tempEstimatedTime.value)
    if (response.code === 200) {
      defaultEstimatedTime.value = tempEstimatedTime.value
      ElMessage.success('预计时间已更新')
      emit('status-change', { enabled: autoAcceptEnabled.value, defaultTime: defaultEstimatedTime.value })
    } else {
      throw new Error(response.message || '更新失败')
    }
  } catch (error) {
    console.error('更新预计时间失败:', error)
    ElMessage.error(error.message || '更新失败')
    // 恢复原值
    tempEstimatedTime.value = defaultEstimatedTime.value
  } finally {
    updating.value = false
  }
}

// 更新自动接单延迟时间
const updateAutoAcceptDelay = async () => {
  if (tempAutoAcceptDelay.value < 5 || tempAutoAcceptDelay.value > 300) {
    ElMessage.warning('延迟时间必须在5-300秒之间')
    return
  }

  updating.value = true
  try {
    const response = await autoAcceptAPI.setAutoAcceptDelay(props.windowId, tempAutoAcceptDelay.value)
    if (response.code === 200) {
      autoAcceptDelay.value = tempAutoAcceptDelay.value
      ElMessage.success('延迟时间已更新')
      emit('status-change', { 
        enabled: autoAcceptEnabled.value, 
        defaultTime: defaultEstimatedTime.value,
        delaySeconds: autoAcceptDelay.value 
      })
    } else {
      throw new Error(response.message || '更新失败')
    }
  } catch (error) {
    console.error('更新延迟时间失败:', error)
    ElMessage.error(error.message || '更新失败')
    // 恢复原值
    tempAutoAcceptDelay.value = autoAcceptDelay.value
  } finally {
    updating.value = false
  }
}

// 切换折叠状态
const toggleExpanded = () => {
  expanded.value = !expanded.value
}

// 监听windowId变化
watch(() => props.windowId, (newWindowId) => {
  if (newWindowId) {
    loadAutoAcceptStatus()
  }
}, { immediate: true })

// 组件挂载时加载状态
onMounted(() => {
  if (props.windowId) {
    loadAutoAcceptStatus()
  }
})
</script>

<style scoped>
.auto-accept-control {
  margin-bottom: 12px;
}

.control-card {
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  background: #ffffff;
}

.control-card :deep(.el-card__header) {
  padding: 12px 16px;
  border-bottom: 1px solid #f0f0f0;
  background: #fafafa;
  cursor: pointer;
  user-select: none;
  transition: background-color 0.2s;
}

.control-card :deep(.el-card__header):hover {
  background: #f5f5f5;
}

.control-card :deep(.el-card__body) {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
  min-width: 0;
}

.header-icon {
  font-size: 18px;
  color: #909399;
  transition: color 0.3s;
}

.header-icon.active {
  color: #67c23a;
}

.header-title {
  font-weight: 500;
  color: #303133;
  font-size: 15px;
}

.quick-status {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-left: 8px;
  flex: 1;
  min-width: 0;
}

.quick-info {
  font-size: 12px;
  color: #909399;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

.expand-icon {
  font-size: 16px;
  color: #909399;
  transition: transform 0.3s, color 0.3s;
  cursor: pointer;
}

.expand-icon:hover {
  color: #606266;
}

.expand-icon.expanded {
  transform: rotate(180deg);
}

.control-content {
  padding: 16px;
}

.switch-section {
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f0f0;
}

.switch-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.switch-label {
  font-weight: 500;
  color: #303133;
  font-size: 14px;
}

.status-section {
  margin-bottom: 16px;
}

.status-row {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
}

.status-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.status-label {
  font-size: 13px;
  color: #909399;
  white-space: nowrap;
}

.status-value {
  font-size: 13px;
  font-weight: 500;
  color: #303133;
}

.settings-section {
  margin-bottom: 16px;
  padding: 12px;
  background: #f8f9fa;
  border-radius: 6px;
  border: 1px solid #e9ecef;
}

.settings-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.settings-row:last-child {
  margin-bottom: 0;
}

.setting-label {
  font-size: 14px;
  color: #303133;
  font-weight: 500;
  min-width: 80px;
}

.setting-control {
  display: flex;
  align-items: center;
  gap: 6px;
}

.unit {
  font-size: 13px;
  color: #909399;
  white-space: nowrap;
}

.description-section {
  border-top: 1px solid #f0f0f0;
  padding-top: 12px;
}

.description-compact {
  display: flex;
  align-items: flex-start;
  gap: 6px;
}

.description-compact .el-text {
  line-height: 1.4;
  display: flex;
  align-items: flex-start;
  gap: 4px;
}

.description-compact .el-icon {
  margin-top: 1px;
  flex-shrink: 0;
}

/* 响应式布局 */
@media (max-width: 480px) {
  .quick-status {
    flex-direction: column;
    align-items: flex-start;
    gap: 4px;
  }
  
  .status-row {
    flex-direction: column;
    gap: 8px;
    align-items: flex-start;
  }
  
  .status-item {
    width: 100%;
    justify-content: space-between;
  }
  
  .settings-row {
    flex-direction: column;
    gap: 8px;
    align-items: flex-start;
  }
  
  .setting-control {
    width: 100%;
    justify-content: flex-end;
  }
}

/* 动画效果 */
.el-collapse-transition {
  transition: all 0.3s ease-in-out;
}

/* 卡片悬停效果 */
.control-card:hover {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

/* 开关样式优化 */
.control-card :deep(.el-switch) {
  --el-switch-on-color: #67c23a;
  --el-switch-off-color: #dcdfe6;
}

/* 输入框样式优化 */
.control-card :deep(.el-input-number) {
  --el-input-border-color: #dcdfe6;
  --el-input-hover-border-color: #c0c4cc;
  --el-input-focus-border-color: #409eff;
}

/* 标签样式优化 */
.control-card :deep(.el-tag) {
  border: none;
  font-weight: 500;
}
</style> 