<!-- 打印设置控制组件 -->
<template>
  <div class="print-settings-launcher">
    <!-- 打印状态卡片 -->
    <div class="print-status-card" v-if="showStatus">
      <div class="status-header">
        <div class="status-info">
          <el-icon class="status-icon" :class="getStatusClass()">
            <component :is="getStatusIcon()" />
          </el-icon>
          <div class="status-text">
            <div class="status-title">{{ getStatusTitle() }}</div>
            <div class="status-subtitle">{{ getStatusSubtitle() }}</div>
          </div>
        </div>
        <el-button 
          size="small" 
          type="primary" 
          link 
          @click="toggleStatus"
          class="toggle-btn"
        >
          {{ printEnabled ? '关闭' : '开启' }}
        </el-button>
      </div>
      
      <!-- 快捷操作 -->
      <div class="quick-actions" v-if="printEnabled">
        <el-button 
          size="small" 
          @click="handleTestPrint"
          :loading="testPrinting"
          class="action-btn"
        >
          <el-icon><Printer /></el-icon>
          测试打印
        </el-button>
        
        <el-button 
          size="small" 
          @click="showTemplatePreview"
          :loading="loadingPreview"
          class="action-btn"
        >
          <el-icon><View /></el-icon>
          模板预览
        </el-button>
      </div>
    </div>
    
    <!-- 主设置按钮 -->
    <el-button 
      type="primary" 
      @click="navigateToPrintSettings"
      icon="Setting"
      class="print-settings-button"
    >
      {{ showStatus ? '详细设置' : '自动打印设置' }}
    </el-button>
    
    <!-- 模板预览对话框 -->
    <el-dialog
      v-model="previewDialogVisible"
      title="打印模板预览"
      width="400px"
      :show-close="true"
      class="preview-dialog"
    >
      <div v-if="loadingPreview" class="preview-loading">
        <el-icon class="is-loading"><Loading /></el-icon>
        <span>生成预览中...</span>
      </div>
      
      <div v-else-if="previewError" class="preview-error">
        <el-icon><Warning /></el-icon>
        <span>{{ previewError }}</span>
        <el-button size="small" @click="generatePreview">重试</el-button>
      </div>
      
      <div v-else-if="previewHtml" class="preview-content" v-html="previewHtml"></div>
      
      <template #footer>
        <el-button @click="previewDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="navigateToPrintSettings">编辑设置</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, defineProps, defineEmits } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Printer, Setting, View, Loading, Warning, CircleCheck, CircleClose } from '@element-plus/icons-vue'
import PrintService from '@/services/PrintService'

const props = defineProps({
  windowId: {
    type: Number,
    required: true
  },
  windowData: {
    type: Object,
    default: () => ({})
  },
  showStatus: {
    type: Boolean,
    default: true
  },
  autoLoad: {
    type: Boolean,
    default: true
  }
})

const emit = defineEmits(['settings-change', 'print-test', 'preview-generated'])

const router = useRouter()

// 打印状态
const printEnabled = ref(false)
const printSettings = ref({
  autoPrint: false,
  templateId: 'order-receipt',
  printerId: null,
  copies: 1,
  printContent: ['orderInfo', 'customerInfo', 'items']
})

// 操作状态
const testPrinting = ref(false)
const loadingPreview = ref(false)
const previewDialogVisible = ref(false)
const previewHtml = ref('')
const previewError = ref('')

// 模板和打印机列表
const availableTemplates = ref([])
const availablePrinters = ref([])

// 计算属性
const currentTemplate = computed(() => {
  return availableTemplates.value.find(t => t.id === printSettings.value.templateId) || null
})

// 获取状态图标
const getStatusIcon = () => {
  return printEnabled.value ? CircleCheck : CircleClose
}

// 获取状态样式类
const getStatusClass = () => {
  return printEnabled.value ? 'status-enabled' : 'status-disabled'
}

// 获取状态标题
const getStatusTitle = () => {
  return printEnabled.value ? '自动打印已开启' : '自动打印已关闭'
}

// 获取状态副标题
const getStatusSubtitle = () => {
  if (!printEnabled.value) {
    return '点击开启自动打印功能'
  }
  
  const template = currentTemplate.value
  return template ? `使用模板: ${template.name}` : '请配置打印模板'
}

// 加载打印设置
const loadPrintSettings = async () => {
  try {
    // 从localStorage或API加载设置
    const savedSettings = localStorage.getItem(`printSettings_${props.windowId}`)
    if (savedSettings) {
      const settings = JSON.parse(savedSettings)
      printSettings.value = { ...printSettings.value, ...settings }
      printEnabled.value = settings.autoPrint || false
    }
    
    // 加载可用模板
    await loadTemplates()
    
    emit('settings-change', printSettings.value)
  } catch (error) {
    console.error('加载打印设置失败:', error)
  }
}

// 加载打印模板
const loadTemplates = async () => {
  try {
    const result = await PrintService.getTemplates()
    if (result.success) {
      availableTemplates.value = result.templates || []
    }
  } catch (error) {
    console.error('加载打印模板失败:', error)
  }
}

// 保存打印设置
const savePrintSettings = () => {
  try {
    const settings = {
      ...printSettings.value,
      autoPrint: printEnabled.value
    }
    localStorage.setItem(`printSettings_${props.windowId}`, JSON.stringify(settings))
    emit('settings-change', settings)
  } catch (error) {
    console.error('保存打印设置失败:', error)
  }
}

// 切换打印状态
const toggleStatus = () => {
  if (!printEnabled.value) {
    // 开启前检查设置
    if (!printSettings.value.templateId) {
      ElMessage.warning('请先配置打印模板')
      navigateToPrintSettings()
      return
    }
  }
  
  printEnabled.value = !printEnabled.value
  savePrintSettings()
  
  ElMessage.success(printEnabled.value ? '自动打印已开启' : '自动打印已关闭')
}

// 测试打印
const handleTestPrint = async () => {
  if (testPrinting.value) return
  
  try {
    testPrinting.value = true
    
    const options = {
      templateId: printSettings.value.templateId,
      printerId: printSettings.value.printerId,
      windowInfo: props.windowData
    }
    
    const result = await PrintService.printTestPage(options)
    
    if (result.success) {
      emit('print-test', { success: true, options })
    } else {
      throw new Error(result.error?.message || '测试打印失败')
    }
  } catch (error) {
    console.error('测试打印失败:', error)
    ElMessage.error(error.message || '测试打印失败')
    emit('print-test', { success: false, error })
  } finally {
    testPrinting.value = false
  }
}

// 显示模板预览
const showTemplatePreview = () => {
  previewDialogVisible.value = true
  generatePreview()
}

// 生成预览
const generatePreview = async () => {
  if (loadingPreview.value) return
  
  try {
    loadingPreview.value = true
    previewError.value = ''
    previewHtml.value = ''
    
    // 创建示例订单数据
    const sampleOrder = {
      orderNo: 'DD' + Date.now().toString().slice(-8),
      customerName: '张三',
      diningType: '堂食',
      totalAmount: '25.50',
      items: [
        { name: '宫保鸡丁', quantity: 1, price: 18.00 },
        { name: '白米饭', quantity: 1, price: 2.50 },
        { name: '紫菜蛋花汤', quantity: 1, price: 5.00 }
      ],
      remark: '少辣，谢谢！'
    }
    
    const options = {
      templateId: printSettings.value.templateId,
      windowInfo: props.windowData,
      printContent: printSettings.value.printContent
    }
    
    const result = await PrintService.getPrintPreview(sampleOrder, options)
    
    if (result.success) {
      previewHtml.value = result.previewHtml || ''
      emit('preview-generated', { success: true, html: previewHtml.value })
    } else {
      throw new Error(result.error?.message || '生成预览失败')
    }
  } catch (error) {
    console.error('生成预览失败:', error)
    previewError.value = error.message || '生成预览失败'
    emit('preview-generated', { success: false, error })
  } finally {
    loadingPreview.value = false
  }
}

// 跳转到打印设置页面
const navigateToPrintSettings = () => {
  router.push({
    path: '/m/admin/order/print-settings',
    query: {
      windowId: props.windowId,
      from: router.currentRoute.value.fullPath
    }
  })
}

// 组件挂载时加载设置
onMounted(() => {
  if (props.autoLoad) {
    loadPrintSettings()
  }
})

// 暴露方法给父组件
defineExpose({
  loadPrintSettings,
  savePrintSettings,
  toggleStatus,
  handleTestPrint,
  showTemplatePreview,
  printEnabled: computed(() => printEnabled.value),
  printSettings: computed(() => printSettings.value)
})
</script>

<style scoped>
.print-settings-launcher {
  padding: 16px;
  margin-bottom: 16px;
}

.print-status-card {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  border: 1px solid #f0f0f0;
}

.status-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.status-info {
  display: flex;
  align-items: center;
  flex: 1;
}

.status-icon {
  font-size: 20px;
  margin-right: 12px;
  transition: color 0.3s ease;
}

.status-icon.status-enabled {
  color: #67c23a;
}

.status-icon.status-disabled {
  color: #909399;
}

.status-text {
  flex: 1;
}

.status-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 4px;
}

.status-subtitle {
  font-size: 13px;
  color: #666;
}

.toggle-btn {
  padding: 4px 12px;
  font-size: 13px;
}

.quick-actions {
  display: flex;
  gap: 8px;
  padding-top: 12px;
  border-top: 1px solid #f5f5f5;
}

.action-btn {
  flex: 1;
  height: 36px;
  font-size: 13px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
}

.print-settings-button {
  width: 100%;
  height: 44px;
  border-radius: 8px;
  font-size: 16px;
  transition: all 0.3s ease;
}

.print-settings-button:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

/* 预览对话框 */
.preview-dialog :deep(.el-dialog) {
  border-radius: 12px;
}

.preview-loading,
.preview-error {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  text-align: center;
  color: #666;
}

.preview-loading .el-icon {
  font-size: 24px;
  margin-bottom: 12px;
}

.preview-error {
  color: #f56c6c;
}

.preview-error .el-icon {
  font-size: 20px;
  margin-bottom: 8px;
}

.preview-error .el-button {
  margin-top: 12px;
}

.preview-content {
  max-height: 60vh;
  overflow-y: auto;
  display: flex;
  justify-content: center;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
}

.preview-content :deep(div) {
  background: white;
  border: 1px solid #ddd;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

/* 响应式适配 */
@media screen and (max-width: 480px) {
  .print-settings-launcher {
    padding: 12px;
  }
  
  .print-status-card {
    padding: 12px;
  }
  
  .status-title {
    font-size: 15px;
  }
  
  .status-subtitle {
    font-size: 12px;
  }
  
  .quick-actions {
    flex-direction: column;
  }
  
  .action-btn {
    height: 32px;
    font-size: 12px;
  }
  
  .print-settings-button {
    height: 40px;
    font-size: 15px;
  }
  
  .preview-dialog :deep(.el-dialog) {
    width: 95vw !important;
    margin: 0 auto;
  }
}

@media screen and (max-width: 360px) {
  .status-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
  
  .toggle-btn {
    align-self: flex-end;
  }
}
</style> 