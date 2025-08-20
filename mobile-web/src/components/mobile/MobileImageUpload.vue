<template>
  <div class="mobile-image-upload">
    <!-- 图片展示区域 -->
    <div v-if="imageUrl" class="image-preview">
      <el-image 
        :src="imageUrl" 
        fit="cover"
        class="preview-image"
        :preview-src-list="[imageUrl]">
        <template #error>
          <div class="image-slot">
            <el-icon><Picture /></el-icon>
            <div>图片加载失败</div>
          </div>
        </template>
      </el-image>
      <div class="image-actions">
        <el-button 
          type="danger" 
          circle
          size="small"
          @click="handleRemoveImage">
          <el-icon><Delete /></el-icon>
        </el-button>
      </div>
    </div>

    <!-- 上传按钮区域 -->
    <div v-else class="upload-area">
      <el-upload
        :show-file-list="false"
        :before-upload="beforeUpload"
        :on-success="handleUploadSuccess"
        :on-error="handleUploadError"
        :custom-request="customUpload"
        accept="image/*"
        class="image-uploader">
        <div class="upload-placeholder" :class="{ uploading: uploading }">
          <el-icon v-if="!uploading" class="upload-icon"><Plus /></el-icon>
          <el-icon v-else class="upload-icon loading"><Loading /></el-icon>
          <div class="upload-text">
            {{ uploading ? '上传中...' : '点击上传图片' }}
          </div>
        </div>
      </el-upload>
    </div>

    <!-- 上传提示 -->
    <div class="upload-tips">
      <span>支持 JPG、PNG、GIF 格式，文件大小不超过 {{ maxSize }}MB</span>
    </div>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Picture, Delete, Loading } from '@element-plus/icons-vue'
import { mobileWindowApi } from '@/api/mobileWindow'

// Props
const props = defineProps({
  // 窗口ID
  windowId: {
    type: Number,
    required: true
  },
  // 初始图片URL
  modelValue: {
    type: String,
    default: ''
  },
  // 最大文件大小(MB)
  maxSize: {
    type: Number,
    default: 5
  }
})

// Emits
const emit = defineEmits(['update:modelValue', 'upload-success', 'upload-error'])

// 响应式数据
const imageUrl = ref(props.modelValue)
const uploading = ref(false)

// 监听props变化
watch(() => props.modelValue, (newVal) => {
  imageUrl.value = newVal
})

/**
 * 上传前检查
 */
const beforeUpload = (file) => {
  // 检查文件类型
  const isImage = file.type.startsWith('image/')
  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }

  // 检查文件大小
  const isLtMaxSize = file.size / 1024 / 1024 < props.maxSize
  if (!isLtMaxSize) {
    ElMessage.error(`图片大小不能超过 ${props.maxSize}MB!`)
    return false
  }

  return true
}

/**
 * 自定义上传
 */
const customUpload = async (options) => {
  const { file } = options
  
  try {
    uploading.value = true
    const response = await mobileWindowApi.uploadWindowImage(props.windowId, file)
    
    if (response.success) {
      handleUploadSuccess(response)
    } else {
      handleUploadError(new Error(response.message || '上传失败'))
    }
  } catch (error) {
    handleUploadError(error)
  } finally {
    uploading.value = false
  }
}

/**
 * 上传成功处理
 */
const handleUploadSuccess = (response) => {
  const url = response.data
  imageUrl.value = url
  emit('update:modelValue', url)
  emit('upload-success', url)
  ElMessage.success('图片上传成功!')
}

/**
 * 上传失败处理
 */
const handleUploadError = (error) => {
  console.error('图片上传失败:', error)
  emit('upload-error', error)
  ElMessage.error(error.message || '图片上传失败!')
}

/**
 * 移除图片
 */
const handleRemoveImage = () => {
  imageUrl.value = ''
  emit('update:modelValue', '')
  ElMessage.success('图片已移除')
}
</script>

<style scoped>
.mobile-image-upload {
  width: 100%;
}

.image-preview {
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

.upload-area {
  width: 100%;
  max-width: 300px;
  margin: 0 auto;
}

.image-uploader {
  width: 100%;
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

.upload-placeholder:hover {
  border-color: #409eff;
  background-color: #f5f7fa;
}

.upload-placeholder.uploading {
  border-color: #409eff;
  background-color: #f0f9ff;
  cursor: not-allowed;
}

.upload-icon {
  font-size: 32px;
  color: #8c939d;
  margin-bottom: 8px;
}

.upload-icon.loading {
  color: #409eff;
  animation: rotating 2s linear infinite;
}

@keyframes rotating {
  0% {
    transform: rotate(0deg);
  }
  100% {
    transform: rotate(360deg);
  }
}

.upload-text {
  font-size: 14px;
  color: #8c939d;
}

.upload-tips {
  margin-top: 8px;
  text-align: center;
  font-size: 12px;
  color: #909399;
}

.image-slot {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #909399;
}

.image-slot .el-icon {
  font-size: 32px;
  margin-bottom: 8px;
}
</style> 