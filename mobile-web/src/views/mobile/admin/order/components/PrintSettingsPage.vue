<!-- 自动打印设置页面组件 -->
<template>
  <div class="print-settings-page">
    <!-- 顶部导航栏 -->
    <div class="page-header">
      <div class="header-left">
        <el-button @click="handleBack" text>
          <el-icon size="22"><ArrowLeft /></el-icon>
        </el-button>
      </div>
      <div class="header-title">自动打印设置</div>
      <div class="header-right">
        <el-button 
          v-if="printSettingsModel.autoPrint && !loading" 
          @click="handleSaveSettings" 
          text
          :disabled="!printSettingsModel.autoPrint"
        >
          <el-icon size="18"><Check /></el-icon>
        </el-button>
      </div>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading && !dataLoaded" class="loading-container">
      <el-icon class="is-loading"><Loading /></el-icon>
      <span>加载设置中...</span>
    </div>

    <!-- 内容区域 -->
    <div v-else class="page-content">
      <!-- 自动打印开关卡片 -->
      <div class="setting-card auto-print-card">
        <div class="setting-header">
          <div class="setting-title">
            <el-icon size="22"><Printer /></el-icon>
            <span>自动打印</span>
          </div>
          <el-switch
            v-model="printSettingsModel.autoPrint"
            @change="handleAutoPrintChange"
            active-color="#13ce66"
            :disabled="loading"
          />
        </div>
        <div class="setting-desc">开启后，系统将自动打印新订单和状态变更</div>
      </div>
      
      <!-- 仅在自动打印开启时显示设置内容 -->
      <template v-if="printSettingsModel.autoPrint">
        <div class="section-title">
          <div class="section-line"></div>
          <span>打印机设置</span>
          <div class="section-line"></div>
        </div>
      
        <div class="setting-card">
          <!-- 选择打印机 -->
          <el-form :model="printSettingsModel" label-position="top" size="large">
            <el-form-item label="选择打印机" class="form-item">
              <el-select 
                v-model="printSettingsModel.printerId" 
                placeholder="请选择打印机"
                :disabled="printers.length === 0 || loading"
                class="full-width"
                popper-class="mobile-select-dropdown"
                @change="handlePrinterChange"
              >
                <el-option
                  v-for="printer in printers"
                  :key="printer.id"
                  :label="printer.name"
                  :value="printer.id"
                >
                  <div class="printer-option">
                    <span>{{ printer.name }}</span>
                    <span class="printer-info">{{ getPrinterTypeLabel(printer.type) }} | {{ printer.status || '在线' }}</span>
                  </div>
                </el-option>
              </el-select>
              <div class="no-printer-tip" v-if="printers.length === 0">
                <el-alert
                  title="未找到可用打印机"
                  type="info"
                  :closable="false"
                  show-icon
                >
                  <template #default>
                    请先在<el-link type="primary" @click="handleGoToPrinterSettings">打印机设置</el-link>中添加打印机
                  </template>
                </el-alert>
              </div>
            </el-form-item>
            
            <el-form-item label="打印份数" class="form-item">
              <el-input-number
                v-model="printSettingsModel.copies"
                :min="1"
                :max="5"
                controls-position="right"
                class="full-width"
                :disabled="loading"
              />
            </el-form-item>
            
            <el-form-item label="打印模板" class="form-item">
              <el-select 
                v-model="printSettingsModel.templateId" 
                placeholder="请选择打印模板"
                class="full-width"
                popper-class="mobile-select-dropdown"
                :disabled="loading"
                @change="handleTemplateChange"
              >
                <el-option
                  v-for="template in printTemplates"
                  :key="template.id"
                  :label="template.name"
                  :value="template.id"
                >
                  <div class="template-option">
                    <span>{{ template.name }}</span>
                    <span class="template-desc">{{ template.description }}</span>
                  </div>
                </el-option>
              </el-select>
            </el-form-item>
            
            <div class="section-title">
              <div class="section-line"></div>
              <span>打印时机</span>
              <div class="section-line"></div>
            </div>
            
            <el-form-item class="form-item checkbox-group-item">
              <div class="checkbox-container">
                <el-checkbox 
                  v-for="option in printTriggerOptions" 
                  :key="option.value"
                  v-model="printSettingsModel.printTriggers"
                  :label="option.value"
                  class="custom-checkbox"
                  :disabled="loading"
                >
                  {{ option.label }}
                </el-checkbox>
              </div>
            </el-form-item>
            
            <div class="section-title">
              <div class="section-line"></div>
              <span>打印内容设置</span>
              <div class="section-line"></div>
            </div>
            
            <el-form-item class="form-item checkbox-group-item">
              <div class="checkbox-container">
                <el-checkbox 
                  v-for="option in printContentOptions" 
                  :key="option.value"
                  v-model="printSettingsModel.printContent"
                  :label="option.value"
                  class="custom-checkbox"
                  :disabled="loading"
                >
                  {{ option.label }}
                </el-checkbox>
              </div>
            </el-form-item>
            
            <div class="section-title">
              <div class="section-line"></div>
              <span>页眉页脚</span>
              <div class="section-line"></div>
            </div>
            
            <el-form-item class="form-item">
              <el-input
                v-model="printSettingsModel.header"
                placeholder="页眉内容（如餐厅名称）"
                class="mb-2"
                :disabled="loading"
              />
              <el-input
                v-model="printSettingsModel.footer"
                placeholder="页脚内容（如联系方式）"
                :disabled="loading"
              />
            </el-form-item>
          </el-form>
        </div>
        
        <!-- 测试和预览功能 -->
        <div class="action-card">
          <div class="action-heading">功能测试</div>
          <div class="action-buttons">
            <el-button 
              @click="handleTestPrint"
              :disabled="!printSettingsModel.printerId || loading"
              :loading="testPrinting"
              class="action-btn test-print-btn">
              <el-icon class="button-icon"><Printer /></el-icon>
              <span>打印测试页</span>
            </el-button>
            <div class="preview-btn-wrapper">
              <el-button 
                type="info" 
                plain
                @click="handlePreview"
                :disabled="!printSettingsModel.printerId || loading"
                :loading="previewing"
                class="action-btn preview-btn">
                <el-icon class="button-icon"><Picture /></el-icon>
                <span>预览效果</span>
              </el-button>
            </div>
          </div>
        </div>
      </template>
      
      <!-- 底部保存按钮 -->
      <div class="bottom-action" v-if="printSettingsModel.autoPrint">
        <el-button 
          type="primary" 
          @click="handleSaveSettings"
          :loading="saving"
          class="save-btn">
          保存设置
        </el-button>
      </div>
      
      <!-- 底部额外空间 -->
      <div class="bottom-spacing"></div>
    </div>

    <!-- 预览对话框 -->
    <el-dialog
      v-model="previewDialogVisible"
      title="打印预览"
      width="400px"
      :show-close="true"
      class="preview-dialog"
    >
      <div v-if="previewing" class="preview-loading">
        <el-icon class="is-loading"><Loading /></el-icon>
        <span>生成预览中...</span>
      </div>
      
      <div v-else-if="previewError" class="preview-error">
        <el-icon><Warning /></el-icon>
        <span>{{ previewError }}</span>
        <el-button size="small" @click="handlePreview">重试</el-button>
      </div>
      
      <div v-else-if="previewHtml" class="preview-content" v-html="previewHtml"></div>
      
      <template #footer>
        <el-button @click="previewDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="handleTestPrint" :disabled="!printSettingsModel.printerId">
          打印测试
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, defineProps, defineEmits, nextTick } from 'vue'
import { Printer, Picture, ArrowLeft, Check, Loading, Warning } from '@element-plus/icons-vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import PrintService from '@/services/PrintService'
import { mobileWindowApi } from '@/api/mobileWindow'

const props = defineProps({
  windowId: {
    type: Number,
    default: null
  }
})

const emit = defineEmits(['settings-saved', 'settings-error'])

const router = useRouter()
const route = useRoute()

// 获取windowId
const getWindowId = () => {
  return props.windowId || parseInt(route.query.windowId) || 1
}

// 窗口信息
const windowInfo = ref({
  canteen: {
    id: 1,
    name: '第一食堂'
  },
  floor: 2,
  name: '炒菜窗口',
  operatingHours: '10:00 - 13:30, 17:00 - 19:30',
  status: 'open'
})

// 状态管理
const loading = ref(false)
const saving = ref(false)
const testPrinting = ref(false)
const previewing = ref(false)
const dataLoaded = ref(false)

// 预览相关
const previewDialogVisible = ref(false)
const previewHtml = ref('')
const previewError = ref('')

// 初始化设置
const printSettingsModel = ref({
  autoPrint: false,
  printerId: '',
  copies: 1,
  templateId: 'order-receipt',
  printTriggers: ['newOrder', 'acceptOrder', 'completeOrder'],
  printContent: ['orderInfo', 'customerInfo', 'items', 'remarks', 'qrcode'],
  header: '',
  footer: ''
})

// 打印机和模板数据
const printers = ref([])
const printTemplates = ref([])

// 打印触发选项
const printTriggerOptions = [
  { label: '收到新订单时', value: 'newOrder' },
  { label: '接单后', value: 'acceptOrder' },
  { label: '订单完成时', value: 'completeOrder' }
]

// 打印内容选项
const printContentOptions = [
  { label: '订单基本信息', value: 'orderInfo' },
  { label: '顾客信息', value: 'customerInfo' },
  { label: '菜品详情', value: 'items' },
  { label: '订单备注', value: 'remarks' },
  { label: '订单二维码', value: 'qrcode' }
]

// 加载窗口信息
const loadWindowInfo = async () => {
  try {
    const windowId = getWindowId()
    const response = await mobileWindowApi.getWindowById(windowId)
    
    if (response.code === 200 && response.data) {
      windowInfo.value = {
        ...windowInfo.value,
        ...response.data
      }
      
      // 如果页眉为空，预设为当前窗口位置信息
      if (!printSettingsModel.value.header) {
        printSettingsModel.value.header = `${windowInfo.value.restaurantName || '餐厅'}-${windowInfo.value.floor || 1}层-${windowInfo.value.name || '窗口'}`
      }
    }
  } catch (error) {
    console.error('加载窗口信息失败:', error)
    // 使用默认值，不影响其他功能
  }
}

// 加载打印机列表
const loadPrinters = async () => {
  try {
    // 模拟API调用，实际项目中应该调用真实API
    await new Promise(resolve => setTimeout(resolve, 500))
    printers.value = [
      { id: '1', name: '前台打印机', type: '热敏', address: '192.168.1.100', status: '在线' },
      { id: '2', name: '厨房打印机', type: '热敏', address: '192.168.1.101', status: '在线' },
      { id: '3', name: '备用打印机', type: '针式', address: '192.168.1.102', status: '离线' }
    ]
  } catch (error) {
    console.error('加载打印机列表失败:', error)
    ElMessage.error('加载打印机列表失败')
  }
}

// 加载打印模板列表
const loadPrintTemplates = async () => {
  try {
    const result = await PrintService.getTemplates()
    if (result.success) {
      printTemplates.value = result.templates || []
    } else {
      throw new Error(result.error?.message || '获取模板失败')
    }
  } catch (error) {
    console.error('加载打印模板失败:', error)
    ElMessage.error('加载打印模板失败')
    
    // 使用默认模板
    printTemplates.value = [
      { id: 'order-receipt', name: '标准订单小票', description: '完整详细的订单信息' },
      { id: 'kitchen-order', name: '厨房制作单', description: '用于后厨制作的详细单据' },
      { id: 'compact-receipt', name: '简洁小票', description: '简化版订单小票，节省纸张' }
    ]
  }
}

// 加载保存的打印设置
const loadPrintSettings = async () => {
  try {
    const windowId = getWindowId()
    const savedPrintSettings = localStorage.getItem(`printSettings_${windowId}`)
    
    if (savedPrintSettings) {
      const parsedSettings = JSON.parse(savedPrintSettings)
      printSettingsModel.value = { ...printSettingsModel.value, ...parsedSettings }
    }
  } catch (error) {
    console.error('加载打印设置失败:', error)
    ElMessage.error('加载打印设置失败')
  }
}

// 获取打印机类型标签
const getPrinterTypeLabel = (type) => {
  switch (type) {
    case '热敏':
      return '热敏打印机'
    case '喷墨':
      return '喷墨打印机'
    case '针式':
      return '针式打印机'
    default:
      return '打印机'
  }
}

// 处理自动打印设置变化
const handleAutoPrintChange = (value) => {
  if (value && !printSettingsModel.value.printerId && printers.value.length > 0) {
    // 如果启用了自动打印但没有选择打印机，默认选中第一个在线打印机
    const onlinePrinter = printers.value.find(p => p.status === '在线')
    if (onlinePrinter) {
      printSettingsModel.value.printerId = onlinePrinter.id
    } else {
      printSettingsModel.value.printerId = printers.value[0].id
    }
  }
}

// 处理打印机变化
const handlePrinterChange = (printerId) => {
  const printer = printers.value.find(p => p.id === printerId)
  if (printer && printer.status === '离线') {
    ElMessage.warning('所选打印机处于离线状态，可能影响打印功能')
  }
}

// 处理模板变化
const handleTemplateChange = (templateId) => {
  // 可以在这里添加模板变化的处理逻辑
  console.log('模板已切换:', templateId)
}

// 保存设置
const handleSaveSettings = async () => {
  if (!printSettingsModel.value.autoPrint) {
    ElMessage.warning('请先开启自动打印')
    return
  }
  
  if (!printSettingsModel.value.printerId) {
    ElMessage.warning('请选择打印机')
    return
  }

  if (printSettingsModel.value.printTriggers.length === 0) {
    ElMessage.warning('请至少选择一个打印时机')
    return
  }

  if (printSettingsModel.value.printContent.length === 0) {
    ElMessage.warning('请至少选择一项打印内容')
    return
  }
  
  saving.value = true
  try {
    const windowId = getWindowId()
    
    // 保存到localStorage
    localStorage.setItem(`printSettings_${windowId}`, JSON.stringify(printSettingsModel.value))
    
    // 这里可以添加API调用保存到后端
    // await printSettingsApi.savePrintSettings(windowId, printSettingsModel.value)
    
    ElMessage.success('打印设置已保存')
    emit('settings-saved', printSettingsModel.value)
    
    // 延迟返回，给用户时间看到成功消息
    setTimeout(() => {
      handleBack()
    }, 800)
  } catch (error) {
    console.error('保存打印设置失败:', error)
    ElMessage.error('保存打印设置失败')
    emit('settings-error', error)
  } finally {
    saving.value = false
  }
}

// 测试打印
const handleTestPrint = async () => {
  if (!printSettingsModel.value.printerId) {
    ElMessage.warning('请先选择打印机')
    return
  }
  
  testPrinting.value = true
  try {
    const options = {
      printerId: printSettingsModel.value.printerId,
      templateId: printSettingsModel.value.templateId,
      header: printSettingsModel.value.header,
      footer: printSettingsModel.value.footer,
      printContent: printSettingsModel.value.printContent,
      windowInfo: windowInfo.value
    }
    
    const result = await PrintService.printTestPage(options)
    
    if (result.success) {
      ElMessage.success('测试页打印成功')
    } else {
      throw new Error(result.error?.message || '测试打印失败')
    }
  } catch (error) {
    console.error('测试打印失败:', error)
    ElMessage.error(error.message || '测试打印失败')
  } finally {
    testPrinting.value = false
  }
}

// 预览
const handlePreview = async () => {
  if (!printSettingsModel.value.printerId) {
    ElMessage.warning('请先选择打印机')
    return
  }
  
  if (!previewDialogVisible.value) {
    previewDialogVisible.value = true
  }
  
  previewing.value = true
  previewError.value = ''
  previewHtml.value = ''
  
  try {
    // 创建一个示例订单用于预览
    const sampleOrder = {
      orderNo: 'DD' + dayjs().format('YYYYMMDDHHmmss'),
      createTime: new Date().getTime(),
      customerName: '测试顾客',
      diningType: '堂食',
      totalAmount: 26.00,
      items: [
        { name: '宫保鸡丁', price: 18.00, quantity: 1 },
        { name: '白米饭', price: 2.50, quantity: 1 },
        { name: '紫菜蛋花汤', price: 5.50, quantity: 1 }
      ],
      remark: '少辣，谢谢！'
    }
    
    const options = {
      templateId: printSettingsModel.value.templateId || 'order-receipt',
      header: printSettingsModel.value.header,
      footer: printSettingsModel.value.footer,
      printContent: printSettingsModel.value.printContent,
      windowInfo: windowInfo.value
    }
    
    const result = await PrintService.getPrintPreview(sampleOrder, options)
    
    if (result.success && result.previewHtml) {
      previewHtml.value = result.previewHtml
    } else {
      throw new Error(result.error?.message || '生成预览失败')
    }
  } catch (error) {
    console.error('获取打印预览失败:', error)
    previewError.value = error.message || '获取打印预览失败'
  } finally {
    previewing.value = false
  }
}

// 跳转到打印机设置页面
const handleGoToPrinterSettings = () => {
  router.push('/m/admin/profile/printer')
}

// 返回上一页
const handleBack = () => {
  router.back()
}

// 针对iOS设备的特殊调整
const setupIOSFixes = () => {
  const isIOS = /iPad|iPhone|iPod/.test(navigator.userAgent) && !window.MSStream
  if (isIOS) {
    document.body.classList.add('ios-device')
    
    document.addEventListener('touchmove', (e) => {
      const pageContent = document.querySelector('.page-content')
      if (pageContent) {
        const isAtTop = pageContent.scrollTop <= 0
        const isAtBottom = pageContent.scrollHeight - pageContent.scrollTop <= pageContent.clientHeight + 5
        
        if ((isAtTop && e.touches[0].clientY > 100) || 
            (isAtBottom && e.touches[0].clientY < window.innerHeight - 100)) {
          e.preventDefault()
        }
      }
    }, { passive: false })
  }
}

// 页面加载
onMounted(async () => {
  loading.value = true
  try {
    await Promise.all([
      loadWindowInfo(),
      loadPrinters(),
      loadPrintTemplates(),
      loadPrintSettings()
    ])
    
    dataLoaded.value = true
  } catch (error) {
    console.error('加载数据失败:', error)
    ElMessage.error('加载数据失败，请重试')
  } finally {
    loading.value = false
  }
  
  nextTick(() => {
    setupIOSFixes()
  })
})
</script>

<style scoped>
/* 页面容器 */
.print-settings-page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background-color: #f5f7fa;
  -webkit-tap-highlight-color: transparent;
  position: relative;
  overflow: hidden;
}

/* 加载状态 */
.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  text-align: center;
  color: #666;
}

.loading-container .el-icon {
  font-size: 32px;
  margin-bottom: 16px;
}

/* 顶部导航栏 */
.page-header {
  display: flex;
  align-items: center;
  height: 56px;
  padding: 0 16px;
  background-color: #fff;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-left {
  width: 40px;
  display: flex;
  align-items: center;
}

.header-title {
  flex: 1;
  text-align: center;
  font-size: 18px;
  font-weight: 500;
}

.header-right {
  width: 40px;
  display: flex;
  justify-content: flex-end;
  align-items: center;
}

/* 内容区域 */
.page-content {
  flex: 1;
  padding: 16px;
  overflow-y: auto;
  -webkit-overflow-scrolling: touch;
  position: relative;
  overscroll-behavior: contain;
  scroll-behavior: smooth;
}

/* 卡片样式 */
.setting-card {
  margin-bottom: 16px;
  background-color: #fff;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.auto-print-card {
  margin-bottom: 24px;
}

.setting-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.setting-title {
  display: flex;
  align-items: center;
  font-size: 16px;
  font-weight: 600;
}

.setting-title .el-icon {
  margin-right: 12px;
  font-size: 22px;
  color: #1a6fc9;
}

.setting-desc {
  color: #909399;
  font-size: 14px;
  line-height: 1.5;
  margin-bottom: 4px;
}

/* 部分标题样式 */
.section-title {
  display: flex;
  align-items: center;
  margin: 20px 0;
  color: #606266;
  font-size: 16px;
  font-weight: 500;
}

.section-line {
  flex: 1;
  height: 1px;
  background-color: #e4e7ed;
}

.section-title span {
  padding: 0 12px;
  white-space: nowrap;
}

/* 表单控件样式优化 */
.form-item {
  margin-bottom: 20px;
}

.checkbox-group-item {
  margin-top: -4px;
}

:deep(.el-form-item__label) {
  padding-bottom: 10px;
  font-size: 15px;
  font-weight: 500;
  color: #303133;
}

.checkbox-container {
  display: flex;
  flex-direction: column;
  width: 100%;
  padding: 8px 0;
}

.custom-checkbox {
  margin-right: 0 !important; 
  margin-bottom: 16px !important;
  height: auto;
  display: flex !important;
  align-items: flex-start !important;
}

.custom-checkbox:last-child {
  margin-bottom: 0 !important;
}

:deep(.custom-checkbox .el-checkbox__label) {
  padding-left: 10px !important;
  line-height: 1.5;
  font-size: 15px;
  white-space: normal !important;
  display: inline-block !important;
  word-break: break-word !important;
}

:deep(.custom-checkbox .el-checkbox__input) {
  margin-top: 2px !important;
}

:deep(.el-select) {
  width: 100%;
}

:deep(.el-input-number) {
  width: 100%;
}

:deep(.el-input__inner),
:deep(.el-select__input) {
  font-size: 15px;
  height: 44px;
  line-height: 44px;
}

.el-button {
  min-height: 46px;
}

/* 打印机选项样式 */
.printer-option {
  display: flex;
  flex-direction: column;
}

.printer-info {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.no-printer-tip {
  margin-top: 12px;
}

.mb-2 {
  margin-bottom: 16px;
}

.full-width {
  width: 100%;
}

/* 操作按钮区域 */
.action-card {
  background-color: #fff;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 24px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.action-heading {
  font-size: 16px;
  font-weight: 500;
  margin-bottom: 16px;
  color: #303133;
}

.action-buttons {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.action-buttons .el-button {
  justify-content: flex-start;
  font-size: 15px;
  padding-left: 20px;
  padding-right: 20px;
  display: flex;
  align-items: center;
}

/* 统一按钮样式 */
.action-btn {
  width: 100%;
  height: 46px;
}

.action-buttons .button-icon {
  margin-right: 8px;
  width: 20px;
  display: flex;
  justify-content: center;
}

/* 使用包装器实现左移 */
.preview-btn-wrapper {
  position: relative;
  width: 100%;
  left: 0px;
  margin-right: -5px;
}

/* 底部操作区 */
.bottom-action {
  position: sticky;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 16px;
  background-color: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.05);
  z-index: 10;
  margin: 0 -16px;
}

.bottom-action .save-btn {
  width: 100%;
  height: 46px;
  font-size: 16px;
  border-radius: 8px;
}

/* 底部额外空间 */
.bottom-spacing {
  height: 40px;
  width: 100%;
}

/* 模板选项样式 */
.template-option {
  display: flex;
  flex-direction: column;
}

.template-desc {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

/* 下拉菜单样式 */
:deep(.mobile-select-dropdown) {
  border-radius: 8px !important;
}

:deep(.mobile-select-dropdown .el-select-dropdown__item) {
  padding: 12px 16px !important;
  font-size: 15px !important;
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

/* iOS设备特殊样式 */
:deep(.ios-device) {
  -webkit-overflow-scrolling: touch;
}

:deep(.ios-device .page-content) {
  padding-bottom: 40px;
}

/* 小屏幕设备适配 */
@media screen and (max-width: 480px) {
  .page-content {
    padding: 12px;
  }
  
  .setting-title {
    font-size: 15px;
  }
  
  .setting-desc {
    font-size: 13px;
    margin-top: 4px;
  }

  :deep(.custom-checkbox .el-checkbox__label) {
    font-size: 14px;
  }

  .section-title {
    font-size: 15px;
  }

  .bottom-action {
    padding: 12px;
    margin: 0 -12px;
  }
  
  :deep(.el-form-item__label) {
    font-size: 14px;
  }

  :deep(.el-input__inner),
  :deep(.el-select__input) {
    font-size: 14px;
    height: 44px;
  }
  
  .printer-option,
  .template-option {
    font-size: 14px;
  }
  
  .printer-info,
  .template-desc {
    font-size: 12px;
  }
  
  .action-heading {
    font-size: 15px;
  }
}

/* 防止iOS弹性滚动 */
@supports (-webkit-touch-callout: none) {
  .print-settings-page {
    height: -webkit-fill-available;
  }
  
  .bottom-spacing {
    height: 80px;
  }
}
</style> 