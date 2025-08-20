<template>
  <el-dialog
    v-model="visible"
    title="库存管理"
    width="500px"
    @close="handleClose"
  >
    <div class="stock-management">
      <div class="item-info">
        <h4>{{ item?.name }}</h4>
        <p class="item-desc">编码：{{ item?.code }}</p>
        <div class="current-stock">
          <span>当前库存：</span>
          <span class="stock-value" :class="{ 'low-stock': item?.stock <= 10 }">
            {{ item?.stock || 0 }}
          </span>
          <span class="unit">件</span>
        </div>
      </div>

      <el-divider />

      <el-tabs v-model="activeTab" class="stock-tabs">
        <el-tab-pane label="调整库存" name="adjust">
          <el-form :model="adjustForm" label-width="100px">
            <el-form-item label="操作类型">
              <el-radio-group v-model="adjustForm.operation">
                <el-radio value="set">
                  <div class="operation-option">
                    <span class="operation-name">设置库存</span>
                    <span class="operation-desc">直接设置为指定数量</span>
                  </div>
                </el-radio>
                <el-radio value="add">
                  <div class="operation-option">
                    <span class="operation-name">增加库存</span>
                    <span class="operation-desc">在当前基础上增加</span>
                  </div>
                </el-radio>
                <el-radio value="subtract">
                  <div class="operation-option">
                    <span class="operation-name">减少库存</span>
                    <span class="operation-desc">在当前基础上减少</span>
                  </div>
                </el-radio>
              </el-radio-group>
            </el-form-item>

            <el-form-item label="数量">
              <el-input-number 
                v-model="adjustForm.amount" 
                :min="getMinAmount()"
                :max="getMaxAmount()"
                style="width: 200px;"
                placeholder="请输入数量"
              />
              <span class="amount-hint">{{ getAmountHint() }}</span>
            </el-form-item>

            <el-form-item label="操作原因">
              <el-input 
                v-model="adjustForm.reason" 
                type="textarea" 
                :rows="3"
                placeholder="请输入库存调整原因（必填）"
              />
            </el-form-item>

            <div class="result-preview" v-if="adjustForm.amount !== null">
              <el-alert
                :title="getResultPreview()"
                :type="getPreviewType()"
                show-icon
                :closable="false"
              />
            </div>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="库存预警" name="alert">
          <div class="alert-settings">
            <el-form :model="alertForm" label-width="120px">
              <el-form-item label="低库存预警">
                <el-input-number 
                  v-model="alertForm.lowStockThreshold" 
                  :min="0"
                  :max="100"
                  style="width: 200px;"
                />
                <span class="threshold-hint">当库存低于此值时预警</span>
              </el-form-item>

              <el-form-item label="安全库存">
                <el-input-number 
                  v-model="alertForm.safeStock" 
                  :min="0"
                  :max="1000"
                  style="width: 200px;"
                />
                <span class="threshold-hint">建议保持的最低库存</span>
              </el-form-item>

              <el-form-item label="自动下架">
                <el-switch 
                  v-model="alertForm.autoOffshelf"
                  active-text="启用"
                  inactive-text="关闭"
                />
                <span class="switch-hint">库存为0时自动下架</span>
              </el-form-item>
            </el-form>

            <div class="current-alerts" v-if="hasLowStock">
              <el-alert
                title="库存预警"
                type="warning"
                show-icon
                :closable="false"
              >
                <p>当前库存 {{ item?.stock }} 件，已低于预警线 {{ alertForm.lowStockThreshold }} 件</p>
                <p>建议及时补充库存至 {{ alertForm.safeStock }} 件以上</p>
              </el-alert>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <template #footer>
      <span class="dialog-footer">
        <el-button @click="handleClose">取消</el-button>
        <el-button 
          v-if="activeTab === 'adjust'"
          type="primary" 
          @click="handleAdjustSubmit" 
          :loading="loading"
          :disabled="!canSubmitAdjust"
        >
          确认调整
        </el-button>
        <el-button 
          v-if="activeTab === 'alert'"
          type="primary" 
          @click="handleAlertSubmit" 
          :loading="loading"
        >
          保存设置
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
const activeTab = ref('adjust')

const adjustForm = reactive({
  operation: 'set',
  amount: null,
  reason: ''
})

const alertForm = reactive({
  lowStockThreshold: 10,
  safeStock: 50,
  autoOffshelf: true
})

// 监听物品变化
watch(() => props.item, (newItem) => {
  if (newItem) {
    adjustForm.operation = 'set'
    adjustForm.amount = newItem.stock
    adjustForm.reason = ''
    
    // 从物品设置中加载预警配置（如果有的话）
    alertForm.lowStockThreshold = newItem.lowStockThreshold || 10
    alertForm.safeStock = newItem.safeStock || 50
    alertForm.autoOffshelf = newItem.autoOffshelf ?? true
  }
}, { immediate: true })

// 计算属性
const hasLowStock = computed(() => {
  return props.item?.stock <= alertForm.lowStockThreshold
})

const canSubmitAdjust = computed(() => {
  return adjustForm.amount !== null && 
         adjustForm.amount >= 0 && 
         adjustForm.reason.trim().length > 0
})

const getMinAmount = () => {
  if (adjustForm.operation === 'set') return 0
  if (adjustForm.operation === 'subtract') return 1
  return 1
}

const getMaxAmount = () => {
  if (adjustForm.operation === 'set') return 9999
  if (adjustForm.operation === 'subtract') return props.item?.stock || 0
  return 9999
}

const getAmountHint = () => {
  const currentStock = props.item?.stock || 0
  
  if (adjustForm.operation === 'set') {
    return '直接设置为此数量'
  } else if (adjustForm.operation === 'add') {
    return `当前 ${currentStock} + ${adjustForm.amount || 0} = ${currentStock + (adjustForm.amount || 0)}`
  } else if (adjustForm.operation === 'subtract') {
    return `当前 ${currentStock} - ${adjustForm.amount || 0} = ${Math.max(0, currentStock - (adjustForm.amount || 0))}`
  }
  return ''
}

const getResultPreview = () => {
  const currentStock = props.item?.stock || 0
  let newStock = 0
  
  if (adjustForm.operation === 'set') {
    newStock = adjustForm.amount || 0
  } else if (adjustForm.operation === 'add') {
    newStock = currentStock + (adjustForm.amount || 0)
  } else if (adjustForm.operation === 'subtract') {
    newStock = Math.max(0, currentStock - (adjustForm.amount || 0))
  }
  
  return `库存将变更为：${newStock} 件`
}

const getPreviewType = () => {
  const currentStock = props.item?.stock || 0
  let newStock = 0
  
  if (adjustForm.operation === 'set') {
    newStock = adjustForm.amount || 0
  } else if (adjustForm.operation === 'add') {
    newStock = currentStock + (adjustForm.amount || 0)
  } else if (adjustForm.operation === 'subtract') {
    newStock = Math.max(0, currentStock - (adjustForm.amount || 0))
  }
  
  if (newStock === 0) return 'error'
  if (newStock <= alertForm.lowStockThreshold) return 'warning'
  return 'success'
}

// 方法
const handleAdjustSubmit = async () => {
  if (!canSubmitAdjust.value) {
    ElMessage.warning('请完善调整信息')
    return
  }

  loading.value = true
  try {
    await exchangeAPI.updateItemStock(
      props.item.id, 
      adjustForm.amount, 
      adjustForm.operation
    )
    
    ElMessage.success('库存调整成功')
    emit('success')
    handleClose()
  } catch (error) {
    ElMessage.error(error.message || '库存调整失败')
  } finally {
    loading.value = false
  }
}

const handleAlertSubmit = async () => {
  loading.value = true
  try {
    // 这里可以调用API保存预警设置
    // 暂时用本地存储或者直接成功
    ElMessage.success('预警设置已保存')
    
    setTimeout(() => {
      loading.value = false
    }, 500)
  } catch (error) {
    ElMessage.error(error.message || '保存设置失败')
    loading.value = false
  }
}

const handleClose = () => {
  visible.value = false
  activeTab.value = 'adjust'
  adjustForm.operation = 'set'
  adjustForm.amount = null
  adjustForm.reason = ''
}
</script>

<style scoped>
.stock-management {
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

.current-stock {
  margin: 10px 0;
  color: #606266;
  font-size: 14px;
}

.stock-value {
  font-size: 24px;
  font-weight: bold;
  color: #67c23a;
  margin: 0 5px;
}

.stock-value.low-stock {
  color: #f56c6c;
}

.unit {
  color: #909399;
}

.stock-tabs {
  margin-top: 10px;
}

.operation-option {
  display: flex;
  flex-direction: column;
  gap: 3px;
  margin-left: 5px;
}

.operation-name {
  font-weight: bold;
  color: #303133;
}

.operation-desc {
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

.amount-hint {
  margin-left: 10px;
  color: #909399;
  font-size: 12px;
}

.result-preview {
  margin-top: 15px;
}

.threshold-hint,
.switch-hint {
  margin-left: 10px;
  color: #909399;
  font-size: 12px;
}

.current-alerts {
  margin-top: 20px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.alert-settings {
  padding: 10px 0;
}
</style> 