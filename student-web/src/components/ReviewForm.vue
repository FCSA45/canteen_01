<template>
  <div class="review-form">
    <el-form :model="reviewForm" :rules="rules" ref="formRef" label-width="100px">
      <!-- 总体评分 -->
      <el-form-item label="总体评分" prop="rating" class="rating-item">
        <div class="rating-section">
          <el-rate
            v-model="reviewForm.rating"
            :texts="['很差', '一般', '满意', '很好', '完美']"
            :colors="['#ff4757', '#ffa726', '#42a5f5', '#26a69a', '#66bb6a']"
            show-text
            text-color="#ff9900"
            class="custom-rate">
          </el-rate>
          <span class="rating-desc">{{ getRatingDesc(reviewForm.rating) }}</span>
        </div>
      </el-form-item>

      <!-- 详细评分 -->
      <el-form-item label="详细评分" class="detail-rating-item">
        <div class="detail-ratings">
          <div class="rating-row">
            <span class="rating-label">口味：</span>
            <el-rate
              v-model="reviewForm.tasteRating"
              :size="16"
              :colors="['#ff4757', '#ffa726', '#66bb6a']">
            </el-rate>
          </div>
          <div class="rating-row">
            <span class="rating-label">服务：</span>
            <el-rate
              v-model="reviewForm.serviceRating"
              :size="16"
              :colors="['#ff4757', '#ffa726', '#66bb6a']">
            </el-rate>
          </div>
          <div class="rating-row">
            <span class="rating-label">速度：</span>
            <el-rate
              v-model="reviewForm.speedRating"
              :size="16"
              :colors="['#ff4757', '#ffa726', '#66bb6a']">
            </el-rate>
          </div>
        </div>
      </el-form-item>

      <!-- 评价内容 -->
      <el-form-item label="评价内容" prop="content">
        <el-input
          v-model="reviewForm.content"
          type="textarea"
          :rows="4"
          placeholder="分享你的用餐体验吧～"
          maxlength="500"
          show-word-limit
          class="review-textarea">
        </el-input>
      </el-form-item>

      <!-- 评价标签 -->
      <el-form-item label="评价标签">
        <div class="tag-section">
          <div class="tag-groups">
            <div class="tag-group" v-for="(group, index) in tagGroups" :key="index">
              <h4 class="group-title">{{ group.title }}</h4>
              <div class="tags">
                <el-tag
                  v-for="tag in group.tags"
                  :key="tag"
                  :type="selectedTags.includes(tag) ? 'success' : ''"
                  :effect="selectedTags.includes(tag) ? 'dark' : 'plain'"
                  @click="toggleTag(tag)"
                  class="tag-item">
                  {{ tag }}
                </el-tag>
              </div>
            </div>
          </div>
          <div class="selected-tags" v-if="selectedTags.length > 0">
            <span class="selected-label">已选标签：</span>
            <el-tag
              v-for="tag in selectedTags"
              :key="tag"
              type="success"
              closable
              @close="removeTag(tag)"
              size="small">
              {{ tag }}
            </el-tag>
          </div>
        </div>
      </el-form-item>

      <!-- 图片上传 -->
      <el-form-item label="上传图片">
        <div class="image-upload-section">
          <el-upload
            ref="uploadRef"
            action="#"
            :auto-upload="false"
            :on-change="handleImageChange"
            :on-remove="handleImageRemove"
            :before-upload="beforeImageUpload"
            list-type="picture-card"
            :limit="4"
            :on-exceed="handleExceed"
            accept=".jpg,.jpeg,.png"
            v-loading="imageUploading"
            element-loading-text="正在处理图片...">
            <template #default>
              <div class="upload-trigger">
                <el-icon><Plus /></el-icon>
                <div class="upload-text">点击上传</div>
              </div>
            </template>
            <template #file="{ file }">
              <div class="upload-preview-wrapper">
                <img 
                  v-if="file.url" 
                  class="upload-preview" 
                  :src="file.url" 
                  alt="预览图"
                  @load="handleImageLoad(file)"
                  @error="handleImageError(file)"/>
                <div v-else class="upload-loading">
                  <el-icon class="is-loading"><Loading /></el-icon>
                </div>
                <div class="upload-overlay">
                  <el-icon @click="handleImagePreview(file)"><ZoomIn /></el-icon>
                  <el-icon @click="handleImageRemove(file)"><Delete /></el-icon>
                </div>
              </div>
            </template>
          </el-upload>
          <div class="upload-tip">
            支持 JPG/PNG 格式，单张不超过 5MB，最多上传4张图片
            <span v-if="uploadError" class="upload-error">{{ uploadError }}</span>
          </div>
        </div>
      </el-form-item>

      <!-- 匿名选项 -->
      <el-form-item label="匿名评价">
        <el-switch
          v-model="reviewForm.isAnonymous"
          active-text="匿名"
          inactive-text="实名">
        </el-switch>
      </el-form-item>

      <!-- 提交按钮 -->
      <el-form-item class="submit-section">
        <el-button 
          type="primary" 
          @click="handleSubmitReview" 
          :loading="submitting" 
          :disabled="imageUploading"
          size="large">
          {{ submitting ? '提交中...' : '提交评价' }}
        </el-button>
        <el-button @click="cancelReview" size="large">取消</el-button>
      </el-form-item>
    </el-form>

    <!-- 图片预览对话框 -->
    <el-dialog
      v-model="imagePreviewVisible"
      title="图片预览"
      width="80%"
      class="image-preview-dialog"
      append-to-body>
      <img 
        v-if="previewImageUrl" 
        :src="previewImageUrl" 
        alt="预览图片"
        class="preview-image"/>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Loading, ZoomIn, Delete } from '@element-plus/icons-vue'
// 避免与本地提交函数重名，给接口方法起别名
import { submitReview as apiSubmitReview, uploadReviewImage } from '@/api/review'

export default {
  name: 'ReviewForm',
  components: {
    Plus,
    Loading,
    ZoomIn,
    Delete
  },
  props: {
    orderId: {
      type: Number,
      required: true
    },
    userId: {
      type: Number,
      required: true
    },
    restaurantId: {
      type: Number,
      required: true
    },
    windowId: {
      type: Number,
      required: true
    },
    initialData: {
      type: Object,
      default: () => ({})
    }
  },
  emits: ['success', 'cancel'],
  setup(props, { emit }) {
    const formRef = ref()
    const submitting = ref(false)
    const imageUploading = ref(false)
    const uploadError = ref(null)
    const previewImageUrl = ref(null)
    const imagePreviewVisible = ref(false)
    const fileList = ref([])
    const selectedTags = ref([])

    // 表单数据
    const reviewForm = reactive({
      userId: props.userId,
      userType: 'campus',
      orderId: props.orderId,
      restaurantId: props.restaurantId,
      windowId: props.windowId,
      type: 'order',
      rating: props.initialData.rating || 5,
      tasteRating: props.initialData.tasteRating || 5,
      serviceRating: props.initialData.serviceRating || 5,
      speedRating: props.initialData.speedRating || 5,
      content: props.initialData.content || '',
      images: [],
      tags: [],
      isAnonymous: props.initialData.isAnonymous || false
    })

    // 表单验证规则
    const rules = reactive({
      rating: [
        { required: true, message: '请选择评分', trigger: 'change' }
      ],
      content: [
        { required: true, message: '请输入评价内容', trigger: 'blur' },
        { min: 10, message: '评价内容至少10个字符', trigger: 'blur' }
      ]
    })

    // 标签分组
    const tagGroups = ref([
      {
        title: '口味',
        tags: ['味道不错', '很香', '清爽', '偏甜', '偏咸', '偏辣', '偏油腻', '口感一般']
      },
      {
        title: '服务',
        tags: ['服务热情', '态度很好', '效率高', '很专业', '有耐心', '服务一般', '态度冷淡']
      },
      {
        title: '环境',
        tags: ['环境整洁', '位置方便', '装修不错', '很安静', '环境一般', '比较吵闹']
      },
      {
        title: '其他',
        tags: ['分量足', '性价比高', '包装精美', '出餐快', '值得推荐', '还会再来']
      }
    ])

    // 获取评分描述
    const getRatingDesc = (rating) => {
      const descs = {
        1: '很不满意',
        2: '不满意',
        3: '一般',
        4: '满意',
        5: '非常满意'
      }
      return descs[rating] || ''
    }

    // 切换标签选择
    const toggleTag = (tag) => {
      const index = selectedTags.value.indexOf(tag)
      if (index > -1) {
        selectedTags.value.splice(index, 1)
      } else {
        selectedTags.value.push(tag)
      }
    }

    // 移除标签
    const removeTag = (tag) => {
      const index = selectedTags.value.indexOf(tag)
      if (index > -1) {
        selectedTags.value.splice(index, 1)
      }
    }

    // 处理图片变化
    const handleImageChange = async (file, fileList) => {
      uploadError.value = null
      
      // 检查文件大小
      const isLt5M = file.size / 1024 / 1024 < 5
      if (!isLt5M) {
        ElMessage.warning('图片大小不能超过 5MB!')
        return false
      }
      
      // 检查文件类型
      const isValidType = ['image/jpeg', 'image/jpg', 'image/png'].includes(file.raw.type)
      if (!isValidType) {
        ElMessage.warning('只能上传 JPG/PNG 格式的图片!')
        return false
      }

      try {
        imageUploading.value = true
        
        // 创建预览URL
        const previewUrl = URL.createObjectURL(file.raw)
        file.url = previewUrl
        
        // 立即更新视图
        nextTick(() => {
          // 确保图片添加到数组中并触发视图更新
          const existingIndex = reviewForm.images.findIndex(item => item.uid === file.uid)
          if (existingIndex === -1) {
            reviewForm.images.push({
              ...file,
              url: previewUrl,
              status: 'success'
            })
          } else {
            reviewForm.images[existingIndex] = {
              ...file,
              url: previewUrl,
              status: 'success'
            }
          }
        })
        
        ElMessage.success('图片添加成功')
      } catch (error) {
        console.error('处理图片失败:', error)
        uploadError.value = '图片处理失败'
        ElMessage.error('图片处理失败')
      } finally {
        imageUploading.value = false
      }
    }

    // 处理图片移除
    const handleImageRemove = (file) => {
      try {
        // 清理预览URL
        if (file.url && file.url.startsWith('blob:')) {
          URL.revokeObjectURL(file.url)
        }
        
        // 从数组中移除
        const index = reviewForm.images.findIndex(item => item.uid === file.uid)
        if (index > -1) {
          reviewForm.images.splice(index, 1)
        }
        
        ElMessage.success('图片已移除')
      } catch (error) {
        console.error('移除图片失败:', error)
      }
    }

    // 处理图片上传前的验证
    const beforeImageUpload = (file) => {
      const isImage = file.type.startsWith('image/')
      if (!isImage) {
        ElMessage.error('请上传图片格式')
        return false
      }
      const isLt5M = file.size / 1024 / 1024 < 5
      if (!isLt5M) {
        ElMessage.error('图片大小不能超过 5MB')
        return false
      }
      return true
    }

    // 处理图片加载
    const handleImageLoad = (file) => {
      // 更新文件状态为加载完成
      const index = reviewForm.images.findIndex(item => item.uid === file.uid)
      if (index > -1) {
        reviewForm.images[index].status = 'success'
      }
    }

    // 处理图片错误
    const handleImageError = (file) => {
      console.error('图片加载失败:', file)
      uploadError.value = '图片加载失败'
      
      // 移除失败的图片
      const index = reviewForm.images.findIndex(item => item.uid === file.uid)
      if (index > -1) {
        reviewForm.images.splice(index, 1)
      }
      
      ElMessage.error('图片加载失败，已自动移除')
    }

    // 处理图片预览
    const handleImagePreview = (file) => {
      previewImageUrl.value = file.url
      imagePreviewVisible.value = true
    }

    // 处理图片超出限制
    const handleExceed = (files) => {
      ElMessage.error('最多只能上传4张图片')
    }

    // 清理所有blob URL的函数
    const cleanupBlobUrls = () => {
      // 清理表单中的图片blob URL
      reviewForm.images.forEach(file => {
        if (file.url && file.url.startsWith('blob:')) {
          URL.revokeObjectURL(file.url)
        }
      })
      
      // 清理预览图片的blob URL
      if (previewImageUrl.value && previewImageUrl.value.startsWith('blob:')) {
        URL.revokeObjectURL(previewImageUrl.value)
      }
      
      // 清理文件列表中的blob URL
      fileList.value.forEach(file => {
        if (file.url && file.url.startsWith('blob:')) {
          URL.revokeObjectURL(file.url)
        }
      })
    }

    // 组件销毁时清理blob URL
    onUnmounted(() => {
      cleanupBlobUrls()
    })

    // 提交评价
  const handleSubmitReview = async () => {
      try {
        const valid = await formRef.value.validate()
        if (!valid) return

        submitting.value = true

        // 先上传图片到MinIO
        let imageUrls = []
        if (reviewForm.images.length > 0) {
          try {
            ElMessage.info('正在上传图片...')
            
            // 逐个上传图片到MinIO
            for (const fileObj of reviewForm.images) {
              const uploadResult = await uploadReviewImage(fileObj.raw || fileObj.file)
              
              if (uploadResult.code === 200 && uploadResult.data) {
                // 处理MinIO返回的URL
                const imageUrl = uploadResult.data.url || uploadResult.data.imageUrl || uploadResult.data
                imageUrls.push(imageUrl)
              } else {
                throw new Error(uploadResult.message || '图片上传失败')
              }
            }
            
            ElMessage.success(`成功上传 ${imageUrls.length} 张图片`)
          } catch (error) {
            console.error('图片上传失败:', error)
            ElMessage.error('图片上传失败：' + error.message)
            return
          }
        }

        // 准备提交数据
        const submitData = {
          ...reviewForm,
          tags: JSON.stringify(selectedTags.value),
          images: JSON.stringify(imageUrls) // MinIO图片URL数组
        }

        console.log('提交评价数据:', submitData)

  const response = await apiSubmitReview(submitData)

        if (response.code === 200) {
          ElMessage.success('评价提交成功！')
          
          // 清理预览URL
          reviewForm.images.forEach(file => {
            if (file.url && file.url.startsWith('blob:')) {
              URL.revokeObjectURL(file.url)
            }
          })
          
          emit('success')
        } else {
          ElMessage.error(response.message || '评价提交失败')
        }
      } catch (error) {
        console.error('提交评价失败:', error)
        ElMessage.error('评价提交失败，请稍后重试')
      } finally {
        submitting.value = false
      }
    }

    // 取消评价
    const cancelReview = () => {
      // 清理预览URL
      reviewForm.images.forEach(file => {
        if (file.url && file.url.startsWith('blob:')) {
          URL.revokeObjectURL(file.url)
        }
      })
      
      emit('cancel')
    }

    return {
      formRef,
      submitting,
      imageUploading,
      uploadError,
      previewImageUrl,
      imagePreviewVisible,
      fileList,
      selectedTags,
      reviewForm,
      rules,
      tagGroups,
      getRatingDesc,
      toggleTag,
      removeTag,
      handleImageChange,
      handleImageRemove,
      beforeImageUpload,
      handleImageLoad,
      handleImageError,
      handleImagePreview,
      handleExceed,
  handleSubmitReview,
      cancelReview
    }
  }
}
</script>

<style scoped>
.review-form {
  padding: 20px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.rating-item {
  margin-bottom: 30px;
}

.rating-section {
  display: flex;
  align-items: center;
  gap: 15px;
}

.custom-rate {
  font-size: 18px;
}

.rating-desc {
  font-size: 16px;
  color: #409eff;
  font-weight: 500;
}

.detail-rating-item {
  margin-bottom: 30px;
}

.detail-ratings {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.rating-row {
  display: flex;
  align-items: center;
  gap: 10px;
}

.rating-label {
  width: 50px;
  font-size: 14px;
  color: #666;
}

.review-textarea {
  font-size: 14px;
}

.tag-section {
  width: 100%;
}

.tag-groups {
  margin-bottom: 20px;
}

.tag-group {
  margin-bottom: 20px;
}

.group-title {
  font-size: 14px;
  color: #333;
  margin: 0 0 10px 0;
  font-weight: 500;
}

.tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.tag-item {
  cursor: pointer;
  transition: all 0.3s ease;
  user-select: none;
}

.tag-item:hover {
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.selected-tags {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
  border: 1px dashed #e4e7ed;
}

.selected-label {
  font-size: 14px;
  color: #666;
  margin-right: 10px;
}

.image-upload-section {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.upload-tip {
  font-size: 12px;
  color: #999;
}

.upload-trigger {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  color: #8c939d;
  transition: color 0.3s;
}

.upload-trigger:hover {
  color: #409eff;
}

.upload-text {
  font-size: 12px;
  color: inherit;
  margin-top: 4px;
  text-align: center;
}

.upload-preview-wrapper {
  position: relative;
  width: 100%;
  height: 100%;
  border-radius: 6px;
  overflow: hidden;
}

.upload-preview {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 6px;
}

.upload-loading {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  background: #f5f7fa;
  color: #909399;
}

.upload-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.6);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  opacity: 0;
  transition: opacity 0.3s;
}

.upload-preview-wrapper:hover .upload-overlay {
  opacity: 1;
}

.upload-overlay .el-icon {
  color: #fff;
  font-size: 16px;
  cursor: pointer;
  padding: 4px;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.upload-overlay .el-icon:hover {
  background: rgba(255, 255, 255, 0.2);
}

.upload-error {
  color: #f56c6c;
  display: block;
  margin-top: 4px;
}

/* 图片上传组件样式增强 */
.image-upload-section :deep(.el-upload-list--picture-card) {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.image-upload-section :deep(.el-upload--picture-card) {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  background: #f8f9fb;
  border: 1px dashed #d9e1ec;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-direction: column;
}

.image-upload-section :deep(.el-upload--picture-card:hover) {
  transform: translateY(-2px);
  border-color: #409eff;
  background: #f0f9ff;
}

.submit-section {
  margin-top: 30px;
  text-align: center;
}

.submit-section .el-button {
  min-width: 120px;
  height: 42px;
  font-size: 16px;
  transition: all 0.3s;
}

.submit-section .el-button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

/* 图片预览弹窗样式 */
.image-preview-dialog :deep(.el-dialog) {
  position: fixed !important;
  top: 50% !important;
  left: 50% !important;
  transform: translate(-50%, -50%) !important;
  margin: 0 !important;
  border-radius: 8px;
  overflow: hidden;
}

.image-preview-dialog :deep(.el-dialog__body) {
  padding: 0;
  display: flex;
  justify-content: center;
  align-items: center;
  background: #000;
}

.preview-image {
  max-width: 100%;
  max-height: 70vh;
  object-fit: contain;
}

/* 移动端适配 */
@media (max-width: 768px) {
  .review-form {
    padding: 16px;
  }

  .rating-section {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .detail-ratings {
    gap: 15px;
  }

  .rating-row {
    justify-content: space-between;
    width: 100%;
  }

  .rating-label {
    width: auto;
  }

  .tags {
    gap: 6px;
  }

  .tag-item {
    font-size: 12px;
    padding: 4px 8px;
  }

  .selected-tags {
    flex-direction: column;
    align-items: flex-start;
  }

  .submit-section .el-button {
    width: 100%;
    margin-bottom: 10px;
  }

  .image-upload-section :deep(.el-upload--picture-card) {
    width: 70px;
    height: 70px;
  }

  .image-preview-dialog :deep(.el-dialog) {
    width: 95% !important;
    max-width: none !important;
  }
  
  .preview-image {
    max-height: 60vh;
  }
}

/* 确保弹窗始终在视口中心 */
.el-overlay {
  position: fixed !important;
  top: 0 !important;
  left: 0 !important;
  right: 0 !important;
  bottom: 0 !important;
  z-index: 2000;
}

/* 滚动时保持弹窗位置 */
.image-preview-dialog :deep(.el-dialog) {
  position: fixed !important;
  top: 50% !important;
  left: 50% !important;
  transform: translate(-50%, -50%) !important;
  margin: 0 !important;
}
</style> 