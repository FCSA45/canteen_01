<template>
  <div class="printer-settings-container">
    <div class="page-header">
      <el-button class="back-button" link @click="handleBack">
        <el-icon><ArrowLeft /></el-icon>
      </el-button>
      <span class="page-title">打印机设置</span>
      <el-button class="add-button" link @click="handleAdd">
        <el-icon><Plus /></el-icon>
      </el-button>
    </div>

    <div class="printer-content">
      <!-- 加载状态 -->
      <div v-if="loading" class="loading-container">
        <el-skeleton :rows="3" animated />
      </div>

      <!-- 打印机列表 -->
      <div class="printer-list" v-if="!loading && printers.length > 0">
        <div 
          v-for="printer in printers" 
          :key="printer.id"
          class="printer-item"
          :class="{ 'disabled': !printer.isEnabled }">
          <div class="printer-info">
            <div class="printer-icon" :class="{ 'disabled': !printer.isEnabled }">
              <el-icon><Printer /></el-icon>
            </div>
            <div class="printer-detail">
              <div class="printer-name">{{ printer.name }}</div>
              <div class="printer-desc">
                <span class="printer-type">{{ getPrinterTypeLabel(printer.type) }}</span>
                <span class="printer-address">{{ printer.address }}</span>
              </div>
              <div class="printer-extra" v-if="printer.copies > 1">
                <el-tag size="small" class="copies-tag">{{ printer.copies }}份</el-tag>
              </div>
            </div>
          </div>
          <div class="printer-actions">
            <el-switch
              v-model="printer.isEnabled"
              @change="(val) => handleStatusChange(val, printer)"
              class="status-switch"
            />
            <el-dropdown trigger="click" @command="(cmd) => handleCommand(cmd, printer)">
              <el-button type="primary" link>
                <el-icon><More /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="test">
                    <el-icon><Document /></el-icon>
                    打印测试页
                  </el-dropdown-item>
                  <el-dropdown-item command="edit">
                    <el-icon><Edit /></el-icon>
                    编辑打印机
                  </el-dropdown-item>
                  <el-dropdown-item command="delete" class="danger">
                    <el-icon><Delete /></el-icon>
                    删除打印机
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <el-empty 
        v-if="!loading && printers.length === 0" 
        description="暂无打印机设备" 
        :image-size="120">
        <div class="empty-description">
          <p>您尚未添加任何打印机设备</p>
          <p>添加打印机后可以实现自动打印订单小票功能</p>
        </div>
        <el-button type="primary" @click="handleAdd" class="empty-add-btn">添加打印机</el-button>
      </el-empty>
    </div>

    <!-- 添加/编辑打印机对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑打印机' : '添加打印机'"
      width="90%"
      :close-on-click-modal="false">
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-position="top">
        <el-form-item label="打印机名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入打印机名称" />
        </el-form-item>
        <el-form-item label="打印机类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择打印机类型">
            <el-option
              v-for="type in printerTypes"
              :key="type.value"
              :label="type.label"
              :value="type.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="打印机地址" prop="address">
          <el-input 
            v-model="form.address" 
            placeholder="请输入打印机IP地址或串口地址">
            <template #append v-if="form.type === 'network'">
              <el-button @click="testConnection" :loading="testingConnection">
                测试连接
              </el-button>
            </template>
          </el-input>
          <div class="address-help" v-if="form.type">
            <el-icon><InfoFilled /></el-icon>
            <span v-if="form.type === 'usb'">USB打印机请输入端口号，如 COM3</span>
            <span v-else-if="form.type === 'network'">网络打印机请输入IP地址，如 192.168.1.100</span>
            <span v-else-if="form.type === 'bluetooth'">蓝牙打印机请输入MAC地址或设备名称</span>
          </div>
        </el-form-item>
        <el-form-item label="打印份数" prop="copies">
          <el-input-number 
            v-model="form.copies" 
            :min="1" 
            :max="5"
            :step="1"
            step-strictly />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button 
            type="primary" 
            @click="handleSave"
            :loading="loading">
            保存
          </el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 打印测试页对话框 -->
    <el-dialog
      v-model="testPrintDialogVisible"
      title="打印测试页"
      width="90%"
      :close-on-click-modal="false">
      <div class="test-print-content">
        <div class="test-print-preview">
          <h4>测试页预览</h4>
          <div class="test-ticket">
            <div class="ticket-header">
              <div class="ticket-title">校园食堂</div>
              <div class="ticket-subtitle">打印测试</div>
            </div>
            <div class="ticket-body">
              <div class="ticket-row">
                <span>日期:</span>
                <span>{{ formatDate(new Date()) }}</span>
              </div>
              <div class="ticket-row">
                <span>时间:</span>
                <span>{{ formatTime(new Date()) }}</span>
              </div>
              <div class="ticket-divider"></div>
              <div class="ticket-item">
                <div class="item-name">测试菜品1</div>
                <div class="item-quantity">x1</div>
                <div class="item-price">¥10.00</div>
              </div>
              <div class="ticket-item">
                <div class="item-name">测试菜品2</div>
                <div class="item-quantity">x2</div>
                <div class="item-price">¥16.00</div>
              </div>
              <div class="ticket-divider"></div>
              <div class="ticket-total">
                <span>总计:</span>
                <span>¥26.00</span>
              </div>
            </div>
            <div class="ticket-footer">
              <p>打印测试成功!</p>
              <p>谢谢使用</p>
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="testPrintDialogVisible = false">取消</el-button>
          <el-button 
            type="primary" 
            @click="confirmTestPrint"
            :loading="printing">
            确认打印
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox, ElNotification } from 'element-plus'
import {
  ArrowLeft,
  Plus,
  Printer,
  More,
  Document,
  Edit,
  Delete,
  InfoFilled
} from '@element-plus/icons-vue'

const router = useRouter()

// 状态变量
const loading = ref(false)
const testingConnection = ref(false)
const printing = ref(false)
const printers = ref([])
const testPrintDialogVisible = ref(false)
const selectedPrinter = ref(null)

// 打印机列表数据（初始为空，通过API加载）
onMounted(async () => {
  await fetchPrinters()
})

// 获取打印机列表
const fetchPrinters = async () => {
  loading.value = true
  try {
    // 实际项目中应该调用API
    // const { data } = await http.get('/api/printers')
    // printers.value = data
    
    // 模拟API请求延迟
    await new Promise(resolve => setTimeout(resolve, 800))
    
    // 模拟数据
    printers.value = [
      {
        id: 1,
        name: '前台打印机',
        type: 'usb',
        address: 'COM3',
        copies: 1,
        isEnabled: true
      },
      {
        id: 2,
        name: '厨房打印机',
        type: 'network',
        address: '192.168.1.100',
        copies: 2,
        isEnabled: true
      }
    ]
  } catch (error) {
    console.error('获取打印机列表失败:', error)
    ElMessage.error('获取打印机列表失败')
  } finally {
    loading.value = false
  }
}

// 打印机类型选项
const printerTypes = [
  { label: 'USB打印机', value: 'usb' },
  { label: '网络打印机', value: 'network' },
  { label: '蓝牙打印机', value: 'bluetooth' }
]

// 表单数据
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

const form = reactive({
  id: null,
  name: '',
  type: '',
  address: '',
  copies: 1
})

const rules = {
  name: [
    { required: true, message: '请输入打印机名称', trigger: 'blur' },
    { min: 2, max: 20, message: '长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  type: [
    { required: true, message: '请选择打印机类型', trigger: 'change' }
  ],
  address: [
    { required: true, message: '请输入打印机地址', trigger: 'blur' }
  ]
}

// 处理返回
const handleBack = () => {
  router.push('/m/admin/profile')
}

// 处理添加打印机
const handleAdd = () => {
  isEdit.value = false
  form.id = null
  form.name = ''
  form.type = ''
  form.address = ''
  form.copies = 1
  dialogVisible.value = true
  if (formRef.value) {
    formRef.value.resetFields()
  }
}

// 处理打印机状态改变
const handleStatusChange = async (value, printer) => {
  try {
    await ElMessageBox.confirm(
      `确定要${value ? '启用' : '禁用'}该打印机吗？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: value ? 'success' : 'warning'
      }
    )
    
    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 500))
    
    // 实际项目中应该调用API
    // await http.put(`/api/printers/${printer.id}/status`, { isEnabled: value })
    
    ElMessage.success(`已${value ? '启用' : '禁用'}打印机`)
  } catch (error) {
    if (error !== 'cancel') {
      console.error('更新打印机状态失败:', error)
      ElMessage.error('更新打印机状态失败')
    }
    // 取消操作或发生错误时，回滚状态
    printer.isEnabled = !value
  }
}

// 处理打印机操作
const handleCommand = async (command, printer) => {
  switch (command) {
    case 'test':
      selectedPrinter.value = printer
      testPrintDialogVisible.value = true
      break
    case 'edit':
      isEdit.value = true
      form.id = printer.id
      form.name = printer.name
      form.type = printer.type
      form.address = printer.address
      form.copies = printer.copies
      dialogVisible.value = true
      break
    case 'delete':
      try {
        await ElMessageBox.confirm(
          '确定要删除该打印机吗？删除后将无法恢复。',
          '删除确认',
          {
            confirmButtonText: '确定删除',
            cancelButtonText: '取消',
            type: 'warning',
            confirmButtonClass: 'el-button--danger'
          }
        )
        
        loading.value = true
        
        // 实际项目中应该调用API
        // await http.delete(`/api/printers/${printer.id}`)
        
        // 模拟API调用延迟
        await new Promise(resolve => setTimeout(resolve, 500))
        
        printers.value = printers.value.filter(p => p.id !== printer.id)
        
        ElMessage.success('删除成功')
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除打印机失败:', error)
          ElMessage.error('删除打印机失败')
        }
      } finally {
        loading.value = false
      }
      break
  }
}

// 处理保存
const handleSave = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    loading.value = true
    
    // 模拟API调用延迟
    await new Promise(resolve => setTimeout(resolve, 800))
    
    if (isEdit.value) {
      // 更新现有打印机
      // 实际项目中应该调用API
      // await http.put(`/api/printers/${form.id}`, form)
      
      const index = printers.value.findIndex(p => p.id === form.id)
      if (index !== -1) {
        printers.value[index] = {
          ...printers.value[index],
          name: form.name,
          type: form.type,
          address: form.address,
          copies: form.copies
        }
      }
      
      ElMessage.success('打印机更新成功')
    } else {
      // 添加新打印机
      // 实际项目中应该调用API
      // const { data } = await http.post('/api/printers', form)
      // printers.value.push(data)
      
      const newPrinter = {
        id: Date.now(),
        name: form.name,
        type: form.type,
        address: form.address,
        copies: form.copies,
        isEnabled: true
      }
      
      printers.value.push(newPrinter)
      
      ElMessage.success('打印机添加成功')
      
      // 显示指引通知
      ElNotification({
        title: '添加成功',
        message: '您可以点击"打印测试页"按钮测试打印机是否工作正常',
        type: 'success',
        duration: 5000
      })
    }
    
    dialogVisible.value = false
  } catch (error) {
    console.error('保存失败：', error)
    ElMessage.error('表单验证失败，请检查输入')
  } finally {
    loading.value = false
  }
}

// 处理测试连接
const testConnection = async () => {
  if (!form.address) {
    ElMessage.warning('请先输入打印机地址')
    return
  }
  
  testingConnection.value = true
  
  try {
    // 实际项目中应该调用API测试连接
    // const { data } = await http.post('/api/printers/test-connection', {
    //   type: form.type,
    //   address: form.address
    // })
    
    // 模拟API调用延迟
    await new Promise(resolve => setTimeout(resolve, 1500))
    
    // 随机模拟连接成功或失败（80%成功率）
    const isSuccess = Math.random() < 0.8
    
    if (isSuccess) {
      ElMessage.success('连接成功，打印机响应正常')
    } else {
      ElMessage.error('连接失败，请检查打印机地址或网络状态')
    }
  } catch (error) {
    console.error('测试连接失败:', error)
    ElMessage.error('测试连接失败')
  } finally {
    testingConnection.value = false
  }
}

// 处理确认测试打印
const confirmTestPrint = async () => {
  if (!selectedPrinter.value) {
    ElMessage.error('未选择打印机')
    return
  }
  
  printing.value = true
  
  try {
    // 实际项目中应该调用API进行测试打印
    // await http.post(`/api/printers/${selectedPrinter.value.id}/test-print`)
    
    // 模拟API调用延迟
    await new Promise(resolve => setTimeout(resolve, 2000))
    
    // 显示成功消息
    ElMessage.success('测试页已发送至打印机')
    
    // 关闭对话框
    testPrintDialogVisible.value = false
  } catch (error) {
    console.error('测试打印失败:', error)
    ElMessage.error('测试打印失败，请检查打印机状态')
  } finally {
    printing.value = false
  }
}

// 获取打印机类型标签
const getPrinterTypeLabel = (type) => {
  const printerType = printerTypes.find(t => t.value === type)
  return printerType ? printerType.label : type
}

// 格式化日期
const formatDate = (date) => {
  return date.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit'
  })
}

// 格式化时间
const formatTime = (date) => {
  return date.toLocaleTimeString('zh-CN', {
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}
</script>

<style scoped>
.printer-settings-container {
  min-height: 100vh;
  background: #f8f9fa;
  display: flex;
  flex-direction: column;
}

.page-header {
  position: sticky;
  top: 0;
  left: 0;
  right: 0;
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

.add-button {
  font-size: 20px;
  height: 44px;
  color: #2c3e50;
  position: absolute;
  right: 4px;
}

.printer-content {
  flex: 1;
  padding: 12px;
  margin-top: 44px;
  padding-bottom: env(safe-area-inset-bottom, 0);
}

.printer-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.printer-item {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 1px 3px rgba(0,0,0,0.05);
  transition: all 0.2s ease;
}

.printer-item:active {
  transform: scale(0.99);
  box-shadow: 0 1px 2px rgba(0,0,0,0.1);
}

.printer-item.disabled {
  opacity: 0.7;
  background: #f9f9f9;
}

.printer-info {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
  min-width: 0;
}

.printer-icon {
  width: 40px;
  height: 40px;
  min-width: 40px;
  border-radius: 20px;
  background: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s ease;
}

.printer-icon .el-icon {
  font-size: 24px;
  color: #e17b00;
  transition: all 0.2s ease;
}

.printer-icon.disabled .el-icon {
  color: #b2b2b2;
}

.printer-detail {
  display: flex;
  flex-direction: column;
  gap: 4px;
  min-width: 0;
  flex: 1;
}

.printer-name {
  font-size: 15px;
  font-weight: 500;
  color: #2c3e50;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.printer-desc {
  font-size: 13px;
  color: #909399;
  display: flex;
  gap: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.printer-type {
  color: #606266;
  font-weight: 500;
}

.printer-address {
  color: #909399;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.printer-extra {
  margin-top: 4px;
}

.copies-tag {
  font-size: 12px;
  height: 22px;
  line-height: 20px;
  background-color: #f0f9eb;
  color: #67c23a;
  border-color: #e1f3d8;
}

.printer-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.loading-container {
  margin: 40px 0;
  padding: 0 20px;
}

:deep(.el-skeleton__item) {
  margin-bottom: 12px;
}

:deep(.el-dialog) {
  margin: 20px auto !important;
  max-width: calc(100vw - 40px);
  border-radius: 16px;
  overflow: hidden;
}

:deep(.el-dialog__header) {
  padding: 16px 20px;
  margin: 0;
  border-bottom: 1px solid #f0f0f0;
}

:deep(.el-dialog__body) {
  padding: 20px;
}

:deep(.el-dialog__footer) {
  padding: 16px 20px;
  border-top: 1px solid #f0f0f0;
}

:deep(.el-select) {
  width: 100%;
}

:deep(.el-input-number) {
  width: 100%;
}

:deep(.el-form-item__label) {
  font-weight: 500;
  padding-bottom: 4px;
}

:deep(.el-form-item) {
  margin-bottom: 24px;
}

:deep(.el-form-item:last-child) {
  margin-bottom: 0;
}

.danger {
  color: #f56c6c !important;
}

.danger:hover {
  background: #fff1f0 !important;
}

:deep(.el-dropdown-menu__item .el-icon) {
  margin-right: 6px;
}

.loading-container {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px;
}

.empty-description {
  text-align: center;
  margin-bottom: 20px;
  color: #909399;
  font-size: 14px;
  line-height: 1.5;
}

.empty-description p {
  margin: 6px 0;
}

.empty-add-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
}

.test-print-content {
  padding: 0;
}

.test-print-preview {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.test-print-preview h4 {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
  margin: 0 0 16px 0;
  align-self: flex-start;
}

.test-ticket {
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 16px;
  width: 100%;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  font-family: 'Courier New', monospace;
}

.ticket-header {
  margin-bottom: 12px;
  text-align: center;
}

.ticket-title {
  font-size: 18px;
  font-weight: 700;
  margin-bottom: 4px;
}

.ticket-subtitle {
  font-size: 14px;
  color: #606266;
}

.ticket-body {
  margin-bottom: 12px;
}

.ticket-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 4px;
  font-size: 14px;
}

.ticket-divider {
  height: 1px;
  background: #ebeef5;
  margin: 8px 0;
}

.ticket-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
  font-size: 14px;
}

.item-name {
  flex: 3;
  font-weight: 500;
}

.item-quantity {
  flex: 1;
  text-align: center;
}

.item-price {
  flex: 1;
  text-align: right;
}

.ticket-total {
  display: flex;
  justify-content: space-between;
  font-weight: 700;
  margin-top: 8px;
  font-size: 16px;
}

.ticket-footer {
  text-align: center;
  margin-top: 16px;
  font-size: 14px;
}

.ticket-footer p {
  margin: 4px 0;
}

.address-help {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.address-help .el-icon {
  font-size: 14px;
  color: #409EFF;
}

:deep(.el-input-group__append) {
  padding: 0;
}

:deep(.el-input-group__append .el-button) {
  margin: 0;
  border: none;
  height: 32px;
  padding: 0 15px;
}

:deep(.status-switch .el-switch__core) {
  width: 40px;
  height: 20px;
}

:deep(.status-switch .el-switch__core .el-switch__action) {
  width: 16px;
  height: 16px;
}

@supports (padding-bottom: env(safe-area-inset-bottom)) {
  .printer-content {
    padding-bottom: calc(12px + env(safe-area-inset-bottom));
  }
}
</style> 