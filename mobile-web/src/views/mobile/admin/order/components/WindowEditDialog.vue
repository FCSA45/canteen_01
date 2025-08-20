<!-- 窗口编辑对话框组件 -->
<template>
  <el-dialog
    v-model="dialogVisible"
    title="编辑窗口信息"
    width="90%"
    class="window-edit-dialog"
    :close-on-click-modal="false"
    :close-on-press-escape="false"
    top="10vh">
    
    <!-- 加载状态 -->
    <div v-if="loading" class="loading-container">
      <el-icon class="is-loading"><Loading /></el-icon>
      <span>加载数据中...</span>
    </div>
    
    <!-- 表单内容 -->
    <el-form 
      v-else
      ref="formRef"
      :model="editFormModel" 
      :rules="formRules"
      label-width="4.5em" 
      class="window-edit-form">
      
      <el-form-item label="图片">
        <!-- 直接集成的图片上传功能 -->
        <div class="image-upload-section">
          <!-- 当前图片显示 -->
          <div v-if="currentImageUrl" class="current-image">
            <el-image 
              :src="currentImageUrl" 
              fit="cover"
              class="preview-image"
              :preview-src-list="[currentImageUrl]">
              <template #error>
                <div class="image-error">
                  <el-icon><Picture /></el-icon>
                  <div>图片加载失败</div>
                </div>
              </template>
            </el-image>
            <div class="image-actions">
              <el-button 
                type="primary" 
                circle
                size="small"
                @click="triggerFileInput"
                :disabled="saving || uploading"
                title="重新选择图片">
                <el-icon><Plus /></el-icon>
              </el-button>
              <el-button 
                type="danger" 
                circle
                size="small"
                @click="handleRemoveImage"
                :disabled="saving || uploading"
                title="移除图片">
                <el-icon><Delete /></el-icon>
              </el-button>
            </div>
          </div>
          
          <!-- 图片上传区域 -->
          <div v-else class="upload-section">
            <div class="upload-placeholder" @click="triggerFileInput" :class="{ disabled: saving || uploading }">
              <el-icon class="upload-icon"><Plus /></el-icon>
              <div class="upload-text">点击选择图片</div>
            </div>
          </div>
          
          <!-- 隐藏的文件输入框 -->
          <input
            ref="fileInput"
            type="file"
            accept="image/*"
            style="display: none"
            @change="handleFileSelect"
            :disabled="saving || uploading"
          />
          
          <!-- 上传进度显示 -->
          <div v-if="uploading" class="upload-progress">
            <el-progress 
              :percentage="uploadProgress" 
              :format="percentageFormat"
              status="warning"
              :stroke-width="15"
              class="progress-bar"
            />
            <div class="progress-text">正在上传图片，请勿关闭页面...</div>
          </div>
          
          <!-- 已选择的文件信息 -->
          <div v-else-if="selectedFile" class="selected-file">
            <span class="file-name">{{ selectedFile.name }}</span>
            <el-button size="small" type="danger" @click="clearSelectedFile" :disabled="saving">
              <el-icon><Delete /></el-icon>
            </el-button>
          </div>
          
          <!-- 上传提示 -->
          <div class="upload-tips">
            <span>支持 JPG、PNG、GIF 格式，文件大小不超过 5MB</span>
          </div>
        </div>
      </el-form-item>
      
      <el-form-item label="餐厅" prop="restaurantId">
        <el-input 
          v-model="editFormModel.restaurantName"
          class="full-width-input"
          placeholder="餐厅名称"
          :disabled="true"
          maxlength="50"
          show-word-limit />
      </el-form-item>
      
      <el-form-item label="楼层" prop="floor">
        <el-input 
          v-model="editFormModel.floor"
          class="full-width-input"
          placeholder="楼层"
          :disabled="true"
          maxlength="2"
          show-word-limit />
      </el-form-item>
      
      <el-form-item label="名称" prop="name">
        <el-input 
          v-model="editFormModel.name"
          class="full-width-input"
          placeholder="请输入窗口名称"
          :disabled="saving"
          maxlength="50"
          show-word-limit />
      </el-form-item>
      
      <el-form-item label="类型" prop="windowType">
        <el-input 
          v-model="editFormModel.windowType" 
          placeholder="窗口类型由管理端设置"
          class="full-width-input"
          :disabled="true"
          readonly>
          <template #suffix>
            <el-tooltip content="窗口类型由admin管理端设置，此处仅显示" placement="top">
              <el-icon><InfoFilled /></el-icon>
            </el-tooltip>
          </template>
        </el-input>
        <div class="field-tip">窗口类型由admin管理端设置，此处仅显示当前值</div>
      </el-form-item>
      
      <el-form-item label="位置">
        <el-input 
          v-model="editFormModel.position"
          class="full-width-input"
          placeholder="请输入位置描述"
          :disabled="saving"
          maxlength="100"
          show-word-limit />
      </el-form-item>
      
      <el-form-item label="电话">
        <el-input 
          v-model="editFormModel.contactPhone"
          class="full-width-input"
          placeholder="请输入联系电话"
          :disabled="saving"
          maxlength="20" />
      </el-form-item>
      
      <el-form-item label="时间" prop="operatingPeriods">
        <div class="time-periods-container">
          <div 
            v-for="(period, index) in editFormModel.operatingPeriods" 
            :key="index" 
            class="time-period">
            <div class="time-pickers">
              <el-time-picker
                v-model="period.startTime"
                format="HH:mm"
                placeholder="开始时间"
                :clearable="false"
                class="time-picker"
                :disabled="saving"
              />
              <span class="time-separator">至</span>
              <el-time-picker
                v-model="period.endTime"
                format="HH:mm"
                placeholder="结束时间"
                :clearable="false"
                class="time-picker"
                :disabled="saving"
              />
            </div>
            <el-button 
              v-if="editFormModel.operatingPeriods.length > 1"
              type="danger" 
              circle 
              size="small"
              class="delete-time-btn"
              :disabled="saving"
              @click="removePeriod(index)">
              <el-icon><Delete /></el-icon>
            </el-button>
          </div>
          <el-button 
            v-if="editFormModel.operatingPeriods.length < 3"
            type="primary" 
            link
            size="small"
            class="add-time-btn"
            :disabled="saving"
            @click="addPeriod">
            <el-icon><Plus /></el-icon>添加时间段
          </el-button>
        </div>
      </el-form-item>
      
      <el-form-item label="描述">
        <el-input
          v-model="editFormModel.description"
          type="textarea"
          :rows="3"
          placeholder="请输入窗口描述"
          class="full-width-input"
          :disabled="saving"
          maxlength="200"
          show-word-limit
        />
      </el-form-item>
    </el-form>
    
    <template #footer>
      <div class="dialog-footer">
        <!-- 添加应急关闭按钮 -->
        <el-button 
          v-if="saving || uploading" 
          type="danger" 
          @click="handleEmergencyClose">
          强制关闭
        </el-button>
        <el-button @click="handleCancel" :disabled="saving || uploading">取消</el-button>
        <el-button 
          type="primary" 
          @click="handleSave" 
          :loading="saving">
          {{ selectedFile ? '保存并上传图片' : '保存' }}
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed, watch, onMounted, defineProps, defineEmits } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Delete, Plus, Picture, Loading, InfoFilled } from '@element-plus/icons-vue'
import { mobileWindowApi } from '@/api/mobileWindow'
import { compressImage } from '@/utils/imageOptimizer' // 导入图片压缩工具

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  windowData: {
    type: Object,
    required: true
  }
})

const emit = defineEmits(['update:modelValue', 'update', 'updated'])

// 状态管理
const loading = ref(false)
const saving = ref(false)
const uploading = ref(false)
const uploadProgress = ref(0)
const saveStatus = ref('') // 'saving', 'timeout', 'error', 'success'
const fileInput = ref(null)
const formRef = ref(null)
const selectedFile = ref(null)

// 数据状态
const currentImageUrl = ref('')
const initialData = ref({})

// 对话框显示状态
const dialogVisible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

// 表单数据模型（移除不需要的字段）
const editFormModel = ref({
  id: null,
  name: '',
  restaurantId: null,  // 只读
  restaurantName: '',  // 只读
  floor: 1,            // 只读
  windowType: '',
  position: '',
  contactPhone: '',
  operatingPeriods: [
    { startTime: new Date(2000, 0, 1, 10, 0), endTime: new Date(2000, 0, 1, 13, 30) },
    { startTime: new Date(2000, 0, 1, 17, 0), endTime: new Date(2000, 0, 1, 19, 30) }
  ],
  description: '',
  image: ''
})

// 表单验证规则（移除不需要的验证）
const formRules = {
  name: [
    { required: true, message: '请输入窗口名称', trigger: 'blur' },
    { min: 2, max: 50, message: '窗口名称长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  windowType: [
    { required: true, message: '请选择窗口类型', trigger: 'change' }
  ],
  operatingPeriods: [
    { 
      type: 'array', 
      required: true, 
      message: '请设置营业时间', 
      trigger: 'change',
      validator: (rule, value, callback) => {
        if (!value || value.length === 0) {
          callback(new Error('请至少设置一个营业时间段'))
          return
        }
        
        for (let i = 0; i < value.length; i++) {
          const period = value[i]
          if (!period.startTime || !period.endTime) {
            callback(new Error(`第${i + 1}个时间段不完整`))
            return
          }
          
          // 处理Date对象比较
          const startTime = period.startTime instanceof Date ? period.startTime : new Date(period.startTime)
          const endTime = period.endTime instanceof Date ? period.endTime : new Date(period.endTime)
          
          if (startTime >= endTime) {
            callback(new Error(`第${i + 1}个时间段结束时间必须晚于开始时间`))
            return
          }
        }
        
        callback()
      }
    }
  ]
}

// 初始化表单数据
const initializeFormData = () => {
  if (props.windowData && props.windowData.id) {
    // 深拷贝窗口数据
    editFormModel.value = {
      id: props.windowData.id,
      name: props.windowData.name || '',
      restaurantId: props.windowData.restaurantId || null,
      restaurantName: props.windowData.restaurantName || '',
      floor: props.windowData.floor || 1,
      windowType: props.windowData.windowType || '',
      position: props.windowData.position || '',
      contactPhone: props.windowData.contactPhone || '',
      operatingPeriods: parseOperatingHours(props.windowData.operatingHours),
      description: props.windowData.description || '',
      image: props.windowData.image || ''
    }
    
    // 设置当前图片URL
    currentImageUrl.value = props.windowData.image || ''
    
    // 保存初始数据用于检查是否有变更
    initialData.value = JSON.parse(JSON.stringify(editFormModel.value))
  }
}

// 解析营业时间字符串
const parseOperatingHours = (hoursStr) => {
  if (!hoursStr) {
    return [
      { startTime: new Date(2000, 0, 1, 10, 0), endTime: new Date(2000, 0, 1, 13, 30) }, 
      { startTime: new Date(2000, 0, 1, 17, 0), endTime: new Date(2000, 0, 1, 19, 30) }
    ]
  }
  
  try {
    // 支持多种格式: "10:00-13:30, 17:00-19:30" 或 "10:00 - 13:30, 17:00 - 19:30"
    const periods = hoursStr.split(',').map(period => {
      const times = period.trim().split(/\s*[-–]\s*/)
      if (times.length === 2) {
        // 确保时间格式正确，转换为Date对象
        const startTime = formatTimeString(times[0].trim())
        const endTime = formatTimeString(times[1].trim())
        return { startTime, endTime }
      }
      return null
    }).filter(p => p !== null)
    
    return periods.length > 0 ? periods : [{ startTime: new Date(2000, 0, 1, 10, 0), endTime: new Date(2000, 0, 1, 13, 30) }]
  } catch (error) {
    console.warn('解析营业时间失败:', error)
    return [{ startTime: new Date(2000, 0, 1, 10, 0), endTime: new Date(2000, 0, 1, 13, 30) }]
  }
}

// 格式化时间字符串，确保为正确的Date对象格式
const formatTimeString = (timeStr) => {
  if (!timeStr) return new Date(2000, 0, 1, 10, 0) // 默认10:00
  
  try {
    // 如果是字符串格式 "HH:mm"
    if (typeof timeStr === 'string') {
      const timeMatch = timeStr.match(/^(\d{1,2}):(\d{2})/)
      if (timeMatch) {
        const hours = parseInt(timeMatch[1], 10)
        const minutes = parseInt(timeMatch[2], 10)
        return new Date(2000, 0, 1, hours, minutes)
      }
    }
    
    // 如果已经是Date对象
    if (timeStr instanceof Date) {
      return timeStr
    }
    
    // 尝试解析为Date
    const date = new Date(timeStr)
    if (!isNaN(date.getTime())) {
      return date
    }
  } catch (error) {
    console.warn('时间格式转换失败:', error)
  }
  
  // 返回默认值
  return new Date(2000, 0, 1, 10, 0)
}

// 将Date对象转换为HH:mm字符串
const formatTimeToString = (dateObj) => {
  if (!dateObj || !(dateObj instanceof Date)) {
    return '10:00'
  }
  
  const hours = String(dateObj.getHours()).padStart(2, '0')
  const minutes = String(dateObj.getMinutes()).padStart(2, '0')
  return `${hours}:${minutes}`
}

// 监听窗口数据变化
watch(() => props.windowData, () => {
  initializeFormData()
}, { deep: true, immediate: true })

// 监听对话框显示状态
watch(dialogVisible, async (visible) => {
  if (visible) {
    await refreshWindowData()  // 重新从后端获取窗口信息
  } else {
    // 对话框关闭时重置状态
    selectedFile.value = null
    if (fileInput.value) {
      fileInput.value.value = ''
    }
    // 重置预览图片为原始图片
    currentImageUrl.value = props.windowData?.image || ''
  }
})

// 从后端重新获取窗口信息
const refreshWindowData = async () => {
  if (!props.windowData?.id) {
    console.warn('窗口ID无效，无法刷新窗口数据')
    initializeFormData()  // 使用传入的数据
    return
  }
  
  try {
    loading.value = true
    const response = await mobileWindowApi.getWindowById(props.windowData.id)
    
    if (response.code === 200) {
      const windowData = response.data
      
      // 更新表单数据
      editFormModel.value = {
        id: windowData.id,
        name: windowData.name || '',
        restaurantId: windowData.restaurantId || windowData.restaurant_id,
        restaurantName: windowData.restaurantName || windowData.restaurant_name || '',
        floor: windowData.floor || 1,
        windowType: windowData.windowType || windowData.window_type || '',
        position: windowData.position || '',
        contactPhone: windowData.contactPhone || windowData.contact_phone || '',
        operatingPeriods: parseOperatingHours(windowData.operatingHours || windowData.business_hours),
        description: windowData.description || '',
        image: windowData.image || ''
      }
      
      // 更新图片URL
      currentImageUrl.value = windowData.image || ''
      
      // 保存初始数据
      initialData.value = JSON.parse(JSON.stringify(editFormModel.value))
      
      console.log('刷新窗口数据成功:', editFormModel.value)
    } else {
      console.error('获取窗口信息失败:', response.message)
      ElMessage.error('获取最新窗口信息失败')
      initializeFormData()  // 回退到使用传入的数据
    }
  } catch (error) {
    console.error('刷新窗口数据失败:', error)
    ElMessage.error('获取最新窗口信息失败')
    initializeFormData()  // 回退到使用传入的数据
  } finally {
    loading.value = false
  }
}

// 检查数据是否有变更
const hasChanges = () => {
  return JSON.stringify(editFormModel.value) !== JSON.stringify(initialData.value) || selectedFile.value !== null
}

// 触发文件选择
const triggerFileInput = () => {
  if (!saving.value) {
    fileInput.value?.click()
  }
}

// 处理文件选择 - 添加立即预览功能
const handleFileSelect = async (event) => {
  const file = event.target.files[0]
  if (!file) return

  // 验证文件类型
  if (!file.type.startsWith('image/')) {
    ElMessage.error('只能选择图片文件!')
    if (fileInput.value) {
      fileInput.value.value = ''
    }
    return
  }

  // 验证文件大小
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.error('图片大小不能超过 5MB!')
    if (fileInput.value) {
      fileInput.value.value = ''
    }
    return
  }

  try {
    // 显示压缩中提示
    const compressingMsg = ElMessage({
      type: 'info',
      message: '正在优化图片，请稍候...',
      duration: 0
    })
    
    // 压缩图片
    const compressedFile = await compressImage(file, {
      maxWidth: 1200,
      maxHeight: 1200,
      quality: 0.8,
      convertToWebP: true
    })
    
    // 关闭压缩提示
    compressingMsg.close()
    
    // 创建新的File对象，保留原始文件名和类型
    const optimizedFile = new File(
      [compressedFile], 
      file.name, 
      { type: compressedFile.type || file.type }
    )
    
    console.log('图片压缩前大小:', Math.round(file.size / 1024), 'KB')
    console.log('图片压缩后大小:', Math.round(optimizedFile.size / 1024), 'KB')
    
    // 使用压缩后的文件
    selectedFile.value = optimizedFile
    
    // 创建本地预览URL
    const reader = new FileReader()
    reader.onload = (e) => {
      currentImageUrl.value = e.target.result
      ElMessage.success(`图片已优化 (${Math.round(optimizedFile.size / 1024)}KB) 并预览`)
    }
    reader.readAsDataURL(optimizedFile)
  } catch (error) {
    console.error('图片处理失败:', error)
    ElMessage.error('图片处理失败，请重试')
    if (fileInput.value) {
      fileInput.value.value = ''
    }
  }
}

// 清除选择的文件 - 修复预览清除
const clearSelectedFile = () => {
  selectedFile.value = null
  if (fileInput.value) {
    fileInput.value.value = ''
  }
  // 如果当前显示的是预览图片，也要清除
  if (currentImageUrl.value && currentImageUrl.value.startsWith('data:')) {
    currentImageUrl.value = props.windowData?.image || ''
  }
}

// 移除当前图片
const handleRemoveImage = async () => {
  try {
    await ElMessageBox.confirm('确定要移除当前图片吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    // 清除当前图片URL和选择的文件
    currentImageUrl.value = ''
    editFormModel.value.image = ''
    selectedFile.value = null
    if (fileInput.value) {
      fileInput.value.value = ''
    }
    
    ElMessage.success('图片已移除')
  } catch {
    // 用户取消
  }
}

// 添加时间段 - 使用正确的Date格式
const addPeriod = () => {
  if (editFormModel.value.operatingPeriods.length < 3) {
    editFormModel.value.operatingPeriods.push({ 
      startTime: new Date(2000, 0, 1, 10, 0), 
      endTime: new Date(2000, 0, 1, 13, 30) 
    })
  }
}

// 移除时间段
const removePeriod = (index) => {
  if (editFormModel.value.operatingPeriods.length > 1) {
    editFormModel.value.operatingPeriods.splice(index, 1)
  }
}

// 取消编辑
const handleCancel = async () => {
  if (hasChanges()) {
    try {
      await ElMessageBox.confirm('有未保存的更改，确定要取消吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '继续编辑',
        type: 'warning'
      })
      
      dialogVisible.value = false
    } catch {
      // 用户选择继续编辑
    }
  } else {
    dialogVisible.value = false
  }
}

// 格式化百分比
const percentageFormat = (percentage) => {
  return percentage === 100 ? '处理中...' : `${percentage}%`
}

// 应急关闭对话框
const handleEmergencyClose = async () => {
  try {
    await ElMessageBox.confirm(
      '强制关闭可能会导致数据丢失或不完整，确定要关闭吗？',
      '警告',
      {
        confirmButtonText: '确定关闭',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    // 重置所有状态
    saving.value = false
    uploading.value = false
    uploadProgress.value = 0
    
    // 关闭对话框
    dialogVisible.value = false
    
    ElMessage.warning('已强制关闭对话框')
  } catch {
    // 用户取消强制关闭
  }
}

// 保存编辑
const handleSave = async () => {
  if (!formRef.value) return
  
  try {
    // 表单验证
    await formRef.value.validate()
    
    saving.value = true
    saveStatus.value = 'saving'
    
    if (!editFormModel.value.id) {
      ElMessage.error('窗口ID不能为空')
      saving.value = false
      saveStatus.value = 'error'
      return
    }

    console.log('=== 开始保存窗口信息 ===')
    console.log('窗口ID:', editFormModel.value.id)
    console.log('是否有选择的文件:', selectedFile.value ? '是' : '否')
    if (selectedFile.value) {
      console.log('文件名:', selectedFile.value.name)
      console.log('文件大小:', selectedFile.value.size)
      console.log('文件类型:', selectedFile.value.type)
    }

    // 准备要保存的数据
    const saveData = {
      name: editFormModel.value.name,
      restaurantId: editFormModel.value.restaurantId,
      floor: editFormModel.value.floor,
      windowType: editFormModel.value.windowType,
      position: editFormModel.value.position,
      contactPhone: editFormModel.value.contactPhone,
      operatingHours: editFormModel.value.operatingPeriods?.map(p => 
        `${formatTimeToString(p.startTime)}-${formatTimeToString(p.endTime)}`
      ).join(', '),
      description: editFormModel.value.description
    }

    console.log('保存的数据:', saveData)

    // 设置保存超时
    const saveTimeout = setTimeout(() => {
      if (saving.value) {
        saveStatus.value = 'timeout'
        ElMessage.warning({
          message: '保存操作耗时较长，请耐心等待...',
          duration: 0,
          showClose: true
        })
      }
    }, 5000) // 5秒后如果还在保存，显示提示
    
    // 设置最长保存时间
    const maxSaveTimeout = setTimeout(() => {
      if (saving.value) {
        ElMessageBox.confirm(
          '保存操作已经运行很长时间，是否继续等待？',
          '操作超时',
          {
            confirmButtonText: '继续等待',
            cancelButtonText: '取消操作',
            type: 'warning'
          }
        ).catch(() => {
          // 用户选择取消操作
          saving.value = false
          saveStatus.value = 'error'
          ElMessage.info('已取消保存操作')
        })
      }
    }, 30000) // 30秒后提示用户是否继续等待

    try {
      // 第一步：更新窗口基本信息
      console.log('调用基本信息更新接口...')
      const updateResponse = await mobileWindowApi.updateWindow(editFormModel.value.id, saveData)
      
      console.log('基本信息更新响应:', updateResponse)
      
      if (updateResponse.code !== 200) {
        throw new Error(updateResponse.message || '更新窗口信息失败')
      }
      
      // 第二步：如果有选择文件，单独上传图片
      let imageUrl = currentImageUrl.value
      if (selectedFile.value) {
        try {
          console.log('开始上传图片...')
          
          // 设置上传状态
          uploading.value = true
          uploadProgress.value = 0
          
          // 定义上传进度回调
          const onUploadProgress = (progressEvent) => {
            const percentCompleted = Math.round((progressEvent.loaded * 100) / progressEvent.total)
            console.log(`上传进度: ${percentCompleted}%`)
            uploadProgress.value = percentCompleted
          }
          
          const imageResponse = await mobileWindowApi.uploadWindowImage(
            editFormModel.value.id, 
            selectedFile.value,
            onUploadProgress
          )
          
          console.log('图片上传响应:', imageResponse)
          
          if (imageResponse.code === 200 && imageResponse.data && imageResponse.data.imageUrl) {
            imageUrl = imageResponse.data.imageUrl
            console.log('图片上传成功，新URL:', imageUrl)
          } else {
            console.warn('图片上传失败:', imageResponse.message)
            ElMessage.warning('窗口信息更新成功，但图片上传失败：' + (imageResponse.message || '未知错误'))
          }
        } catch (uploadError) {
          console.error('图片上传失败:', uploadError)
          ElMessage.warning('窗口信息更新成功，但图片上传失败：' + (uploadError.message || '未知错误'))
        } finally {
          uploading.value = false
          uploadProgress.value = 0
        }
      }
      
      // 更新当前图片URL和表单数据
      currentImageUrl.value = imageUrl
      editFormModel.value.image = imageUrl
      
      // 清除选择的文件
      selectedFile.value = null
      if (fileInput.value) {
        fileInput.value.value = ''
      }
      
      // 更新初始数据
      initialData.value = JSON.parse(JSON.stringify(editFormModel.value))
      
      saveStatus.value = 'success'
      ElMessage.success('保存成功')
      
      // 发射更新事件
      emit('update', editFormModel.value)
      emit('updated', {
        ...editFormModel.value,
        image: imageUrl
      })
      
      console.log('=== 保存窗口信息完成 ===')
      
      // 关闭对话框
      dialogVisible.value = false
    } finally {
      // 清除超时
      clearTimeout(saveTimeout)
      clearTimeout(maxSaveTimeout)
    }
    
  } catch (error) {
    console.error('保存失败:', error)
    saveStatus.value = 'error'
    
    // 增强错误处理
    let errorMessage = '保存失败'
    
    if (error.message) {
      errorMessage = error.message
    } else if (error.response) {
      errorMessage = `保存失败: ${error.response.status} ${error.response.statusText}`
    } else if (error.request) {
      errorMessage = '网络请求失败，请检查网络连接'
    }
    
    ElMessage.error(errorMessage)
  } finally {
    saving.value = false
  }
}

// 组件挂载时加载窗口类型列表
onMounted(() => {
  initializeFormData()
})
</script>

<style scoped>
/* 窗口编辑对话框样式 */
:deep(.el-dialog__body) {
  padding-top: 10px;
  padding-bottom: 15px;
}

:deep(.el-dialog__header) {
  padding: 15px 20px;
  margin-right: 0;
  border-bottom: 1px solid #f0f0f0;
}

:deep(.el-dialog__title) {
  font-weight: 600;
  font-size: 16px;
}

:deep(.el-dialog__footer) {
  padding: 15px 20px;
  border-top: 1px solid #f0f0f0;
}

/* 加载状态 */
.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  text-align: center;
  color: #666;
}

.loading-container .el-icon {
  font-size: 24px;
  margin-bottom: 12px;
}

.window-edit-form {
  max-height: 60vh;
  overflow-y: auto;
  padding: 0 5px;
}

:deep(.el-form-item__label) {
  font-weight: 500;
}

.loading-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.field-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
  line-height: 1.4;
}

/* 图片上传区块样式 */
.image-upload-section {
  width: 100%;
}

.current-image {
  position: relative;
  width: 100%;
  max-width: 300px;
  margin: 0 auto;
}

.preview-image {
  width: 100%;
  height: 200px;
  border: 1px solid #dcdfe6;
  border-radius: 8px;
}

.image-actions {
  position: absolute;
  top: 8px;
  right: 8px;
  display: flex;
  gap: 8px;
}

.upload-section {
  width: 100%;
  max-width: 300px;
  margin: 0 auto;
}

.upload-placeholder {
  width: 100%;
  height: 200px;
  border: 2px dashed #dcdfe6;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  background-color: #fafafa;
}

.upload-placeholder:hover:not(.disabled) {
  border-color: #409eff;
  background-color: #f5f7fa;
}

.upload-placeholder.disabled {
  cursor: not-allowed;
  opacity: 0.6;
}

.upload-icon {
  font-size: 32px;
  color: #8c939d;
  margin-bottom: 8px;
}

.upload-text {
  font-size: 14px;
  color: #8c939d;
}

.selected-file {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 8px;
  padding: 8px 12px;
  background-color: #f0f9ff;
  border: 1px solid #b3d8ff;
  border-radius: 4px;
}

.file-name {
  font-size: 13px;
  color: #409eff;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.upload-tips {
  margin-top: 8px;
  text-align: center;
  font-size: 12px;
  color: #909399;
}

.image-error {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #909399;
}

.image-error .el-icon {
  font-size: 32px;
  margin-bottom: 8px;
}

.full-width-input {
  width: 100%;
}

.time-periods-container {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.time-period {
  display: flex;
  align-items: center;
  gap: 10px;
  background-color: #f9f9f9;
  padding: 10px;
  border-radius: 8px;
}

.time-pickers {
  display: flex;
  align-items: center;
  flex: 1;
}

.time-picker {
  width: 45%;
}

.time-separator {
  margin: 0 5px;
  color: #909399;
}

.delete-time-btn {
  flex-shrink: 0;
}

.add-time-btn {
  margin-top: 5px;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

/* 响应式适配 */
@media screen and (max-width: 768px) {
  .time-period {
    flex-direction: column;
    align-items: stretch;
  }
  
  .time-pickers {
    width: 100%;
    justify-content: space-between;
  }
  
  .time-picker {
    width: 45%;
  }
  
  .delete-time-btn {
    align-self: center;
    margin-top: 8px;
  }
}

/* 上传进度条样式 */
.upload-progress {
  margin-top: 10px;
  padding: 10px;
  background-color: #f8f9fa;
  border-radius: 4px;
  border: 1px solid #e9ecef;
}

.progress-bar {
  margin-bottom: 8px;
}

.progress-text {
  font-size: 12px;
  color: #606266;
  text-align: center;
}
</style> 