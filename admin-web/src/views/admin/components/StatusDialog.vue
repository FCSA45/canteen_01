<template>
  <el-dialog
    v-model="visible"
    title="状态管理"
    width="400px"
    @close="handleClose"
  >
    <div class="status-management">
      <div class="item-info">
        <h4>{{ item?.name }}</h4>
        <p class="item-desc">编码：{{ item?.code }}</p>
        <p class="current-status">
          当前状态：
          <el-tag :type="getStatusType(item?.status)">
            {{ getStatusLabel(item?.status) }}
          </el-tag>
        </p>
      </div>

      <el-divider />

      <el-form :model="form" label-width="80px">
        <el-form-item label="新状态">
          <el-radio-group v-model="form.status">
            <el-radio value="active">
              <div class="status-option">
                <el-tag type="success">正常</el-tag>
                <span class="status-desc">物品正常销售，用户可以兑换</span>
              </div>
            </el-radio>
            <el-radio value="inactive">
              <div class="status-option">
                <el-tag type="warning">下架</el-tag>
                <span class="status-desc">暂时下架，用户无法看到和兑换</span>
              </div>
            </el-radio>
            <el-radio value="sold_out">
              <div class="status-option">
                <el-tag type="danger">售罄</el-tag>
                <span class="status-desc">库存不足，暂停兑换</span>
              </div>
            </el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="操作原因">
          <el-input 
            v-model="form.reason" 
            type="textarea" 
            :rows="3"
            placeholder="请输入状态变更原因（选填）"
          />
        </el-form-item>
      </el-form>
    </div>

    <template #footer>
      <span class="dialog-footer">
        <el-button @click="handleClose">取消</el-button>
        <el-button 
          type="primary" 
          @click="handleSubmit" 
          :loading="loading"
          :disabled="form.status === item?.status"
        >
          确认更新
        </el-button>
      </span>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { exchangeAPI } from '@/api/exchange'

const props = defineProps({
  modelValue: Boolean,
  item: Object
})

const emit = defineEmits(['update:modelValue', 'success'])

// 响应式数据
const visible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

const loading = ref(false)

const form = reactive({
  status: '',
  reason: ''
})

// 监听物品变化
watch(() => props.item, (newItem) => {
  if (newItem) {
    form.status = newItem.status || 'active'
    form.reason = ''
  }
}, { immediate: true })

// 状态类型映射
const getStatusType = (status) => {
  const map = {
    active: 'success',
    inactive: 'warning',
    sold_out: 'danger'
  }
  return map[status] || 'info'
}

const getStatusLabel = (status) => {
  const map = {
    active: '正常',
    inactive: '下架',
    sold_out: '售罄'
  }
  return map[status] || status
}

// 方法
const handleSubmit = async () => {
  if (form.status === props.item?.status) {
    ElMessage.warning('状态未发生变化')
    return
  }

  loading.value = true
  try {
    await exchangeAPI.updateItemStatus(props.item.id, form.status)
    
    ElMessage.success(`状态已更新为：${getStatusLabel(form.status)}`)
    emit('success')
    handleClose()
  } catch (error) {
    ElMessage.error(error.message || '状态更新失败')
  } finally {
    loading.value = false
  }
}

const handleClose = () => {
  visible.value = false
  form.reason = ''
}
</script>

<style scoped>
.status-management {
  padding: 10px 0;
}

.item-info {
  text-align: center;
  margin-bottom: 15px;
}

.item-info h4 {
  margin: 0 0 10px 0;
  color: #303133;
  font-size: 16px;
}

.item-desc {
  margin: 5px 0;
  color: #909399;
  font-size: 14px;
}

.current-status {
  margin: 10px 0;
  color: #606266;
  font-size: 14px;
}

.status-option {
  display: flex;
  flex-direction: column;
  gap: 5px;
  margin-left: 5px;
}

.status-desc {
  font-size: 12px;
  color: #909399;
}

:deep(.el-radio) {
  display: flex;
  align-items: flex-start;
  margin-bottom: 15px;
  height: auto;
}

:deep(.el-radio__label) {
  padding-left: 10px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style> 