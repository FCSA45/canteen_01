<template>
  <el-dialog
    v-model="dialogVisible"
    :title="isEditing ? '编辑菜品' : '添加菜品'"
    width="600px"
    :close-on-click-modal="false"
    :close-on-press-escape="false"
    @close="handleClose"
  >
    <el-form
      ref="formRef"
      :model="formData"
      :rules="formRules"
      label-width="80px"
      label-position="left"
    >
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="菜品名称" prop="name">
            <el-input
              v-model="formData.name"
              placeholder="请输入菜品名称"
              maxlength="50"
              show-word-limit
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="价格" prop="price">
            <el-input-number
              v-model="formData.price"
              :precision="2"
              :step="0.5"
              :min="0"
              :max="9999.99"
              controls-position="right"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="分类" prop="category">
            <el-select
              v-model="formData.category"
              placeholder="请选择分类"
              style="width: 100%"
              filterable
              allow-create
              default-first-option
            >
              <el-option
                v-for="category in categoryOptions"
                :key="category.value"
                :label="category.label"
                :value="category.value"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="状态" prop="status">
            <el-select v-model="formData.status" style="width: 100%">
              <el-option label="可售" value="available" />
              <el-option label="售罄" value="sold_out" />
              <el-option label="停售" value="discontinued" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>

      <el-form-item label="菜品图片">
        <div class="image-upload-container">
          <el-upload
            ref="uploadRef"
            :action="uploadAction"
            :headers="uploadHeaders"
            :data="uploadData"
            :on-success="handleUploadSuccess"
            :on-error="handleUploadError"
            :before-upload="beforeUpload"
            :show-file-list="false"
            accept="image/*"
            :disabled="uploading"
          >
            <div class="upload-area" :class="{ 'uploading': uploading }">
              <div v-if="formData.image && !uploading" class="image-preview">
                <img :src="formData.image" alt="菜品图片" />
                <div class="image-overlay">
                  <el-button type="danger" size="small" icon="Delete" circle @click.stop="removeImage" />
                </div>
              </div>
              <div v-else-if="uploading" class="upload-loading">
                <el-icon class="is-loading"><Loading /></el-icon>
                <p>上传中...</p>
              </div>
              <div v-else class="upload-placeholder">
                <el-icon><Plus /></el-icon>
                <p>点击上传图片</p>
                <p class="upload-tip">支持 JPG、PNG 格式，大小不超过 5MB</p>
              </div>
            </div>
          </el-upload>
        </div>
      </el-form-item>

      <el-form-item label="菜品描述">
        <el-input
          v-model="formData.description"
          type="textarea"
          :rows="3"
          placeholder="请输入菜品描述（可选）"
          maxlength="200"
          show-word-limit
        />
      </el-form-item>

      <el-form-item label="营养信息" v-if="showAdvanced">
        <el-row :gutter="10">
          <el-col :span="6">
            <el-input
              v-model="formData.nutrition.calories"
              placeholder="卡路里"
              addon-after="kcal"
            />
          </el-col>
          <el-col :span="6">
            <el-input
              v-model="formData.nutrition.protein"
              placeholder="蛋白质"
              addon-after="g"
            />
          </el-col>
          <el-col :span="6">
            <el-input
              v-model="formData.nutrition.fat"
              placeholder="脂肪"
              addon-after="g"
            />
          </el-col>
          <el-col :span="6">
            <el-input
              v-model="formData.nutrition.carbs"
              placeholder="碳水"
              addon-after="g"
            />
          </el-col>
        </el-row>
      </el-form-item>

      <el-form-item>
        <el-button type="text" @click="showAdvanced = !showAdvanced">
          {{ showAdvanced ? '收起' : '展开' }}高级选项
          <el-icon>
            <ArrowUp v-if="showAdvanced" />
            <ArrowDown v-else />
          </el-icon>
        </el-button>
      </el-form-item>
    </el-form>

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="handleClose">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">
          {{ isEditing ? '保存' : '添加' }}
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script>
import { ref, reactive, computed, watch, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Loading, Delete, ArrowUp, ArrowDown } from '@element-plus/icons-vue'
import { menuAPI } from '@/api/menu'

export default {
  name: 'DishEditDialog',
  components: {
    Plus, Loading, Delete, ArrowUp, ArrowDown
  },
  props: {
    modelValue: {
      type: Boolean,
      default: false
    },
    dish: {
      type: Object,
      default: null
    }
  },
  emits: ['update:modelValue', 'success'],
  setup(props, { emit }) {
    const formRef = ref(null)
    const uploadRef = ref(null)
    const submitting = ref(false)
    const uploading = ref(false)
    const showAdvanced = ref(false)

    // 表单数据
    const formData = reactive({
      name: '',
      price: 0,
      category: '',
      status: 'available',
      image: '',
      description: '',
      nutrition: {
        calories: '',
        protein: '',
        fat: '',
        carbs: ''
      }
    })

    // 表单验证规则
    const formRules = {
      name: [
        { required: true, message: '请输入菜品名称', trigger: 'blur' },
        { min: 2, max: 50, message: '菜品名称长度在 2 到 50 个字符', trigger: 'blur' }
      ],
      price: [
        { required: true, message: '请输入菜品价格', trigger: 'blur' },
        { type: 'number', min: 0, max: 9999.99, message: '价格范围在 0 到 9999.99 之间', trigger: 'blur' }
      ],
      category: [
        { required: true, message: '请选择菜品分类', trigger: 'change' }
      ]
    }

    // 分类选项
    const categoryOptions = ref([
      { label: '主食', value: '主食' },
      { label: '荤菜', value: '荤菜' },
      { label: '素菜', value: '素菜' },
      { label: '汤品', value: '汤品' },
      { label: '小食', value: '小食' },
      { label: '饮品', value: '饮品' },
      { label: '甜品', value: '甜品' }
    ])

    // 计算属性
    const dialogVisible = computed({
      get: () => props.modelValue,
      set: (value) => emit('update:modelValue', value)
    })

    const isEditing = computed(() => !!props.dish)

    const uploadAction = computed(() => {
      // 这里应该是你的图片上传接口地址
      return '/api/upload/dish-image'
    })

    const uploadHeaders = computed(() => {
      // 如果需要认证头，在这里添加
      return {
        'Authorization': `Bearer ${localStorage.getItem('token') || ''}`
      }
    })

    const uploadData = computed(() => {
      return {
        type: 'dish-image'
      }
    })

    // 重置表单
    const resetForm = () => {
      Object.assign(formData, {
        name: '',
        price: 0,
        category: '',
        status: 'available',
        image: '',
        description: '',
        nutrition: {
          calories: '',
          protein: '',
          fat: '',
          carbs: ''
        }
      })
      showAdvanced.value = false
      
      nextTick(() => {
        formRef.value?.clearValidate()
      })
    }

    // 监听菜品变化，初始化表单
    watch(() => props.dish, (newDish) => {
      if (newDish) {
        Object.assign(formData, {
          name: newDish.name || '',
          price: newDish.price || 0,
          category: newDish.category || '',
          status: newDish.status || 'available',
          image: newDish.image || '',
          description: newDish.description || '',
          nutrition: {
            calories: newDish.nutrition?.calories || '',
            protein: newDish.nutrition?.protein || '',
            fat: newDish.nutrition?.fat || '',
            carbs: newDish.nutrition?.carbs || ''
          }
        })
      } else {
        resetForm()
      }
    }, { immediate: true })

    // 图片上传前验证
    const beforeUpload = (file) => {
      const isImage = file.type.startsWith('image/')
      const isLt5M = file.size / 1024 / 1024 < 5

      if (!isImage) {
        ElMessage.error('只能上传图片文件!')
        return false
      }
      if (!isLt5M) {
        ElMessage.error('图片大小不能超过 5MB!')
        return false
      }

      uploading.value = true
      return true
    }

    // 图片上传成功
    const handleUploadSuccess = (response) => {
      uploading.value = false
      
      if (response.code === 200) {
        formData.image = response.data.url
        ElMessage.success('图片上传成功')
      } else {
        ElMessage.error(response.message || '图片上传失败')
      }
    }

    // 图片上传失败
    const handleUploadError = (error) => {
      uploading.value = false
      console.error('图片上传失败:', error)
      ElMessage.error('图片上传失败，请重试')
    }

    // 移除图片
    const removeImage = () => {
      formData.image = ''
    }

    // 关闭对话框
    const handleClose = () => {
      resetForm()
      dialogVisible.value = false
    }

    // 提交表单
    const handleSubmit = async () => {
      try {
        const valid = await formRef.value.validate()
        if (!valid) return

        submitting.value = true

        const submitData = {
          name: formData.name,
          price: formData.price,
          category: formData.category,
          status: formData.status,
          image: formData.image,
          description: formData.description
        }

        // 如果有营养信息，添加到提交数据中
        if (formData.nutrition.calories || formData.nutrition.protein || 
            formData.nutrition.fat || formData.nutrition.carbs) {
          submitData.nutrition = formData.nutrition
        }

        let response
        if (isEditing.value) {
          response = await menuAPI.updateDish(props.dish.id, submitData)
        } else {
          response = await menuAPI.addDish(submitData)
        }

        if (response.code === 200) {
          ElMessage.success(isEditing.value ? '菜品更新成功' : '菜品添加成功')
          emit('success', response.data)
          handleClose()
        } else {
          throw new Error(response.message || '操作失败')
        }
      } catch (error) {
        console.error('提交菜品失败:', error)
        ElMessage.error('操作失败: ' + (error.message || error))
      } finally {
        submitting.value = false
      }
    }

    return {
      formRef,
      uploadRef,
      submitting,
      uploading,
      showAdvanced,
      formData,
      formRules,
      categoryOptions,
      dialogVisible,
      isEditing,
      uploadAction,
      uploadHeaders,
      uploadData,
      resetForm,
      beforeUpload,
      handleUploadSuccess,
      handleUploadError,
      removeImage,
      handleClose,
      handleSubmit
    }
  }
}
</script>

<style scoped>
.image-upload-container {
  width: 100%;
}

.upload-area {
  width: 150px;
  height: 150px;
  border: 2px dashed #d9d9d9;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  transition: border-color 0.3s ease;
  cursor: pointer;
}

.upload-area:hover {
  border-color: #409eff;
}

.upload-area.uploading {
  border-color: #409eff;
  cursor: not-allowed;
}

.image-preview {
  width: 100%;
  height: 100%;
  position: relative;
  border-radius: 6px;
  overflow: hidden;
}

.image-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.image-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.6);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.image-preview:hover .image-overlay {
  opacity: 1;
}

.upload-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  color: #409eff;
}

.upload-loading .el-icon {
  font-size: 24px;
}

.upload-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  color: #8c939d;
  text-align: center;
}

.upload-placeholder .el-icon {
  font-size: 28px;
}

.upload-placeholder p {
  margin: 0;
  font-size: 13px;
}

.upload-tip {
  color: #c0c4cc !important;
  font-size: 11px !important;
}

.dialog-footer {
  text-align: right;
}

/* 营养信息输入框样式调整 */
:deep(.el-input-group__append) {
  padding: 0 8px;
  font-size: 12px;
}

/* 高级选项按钮样式 */
:deep(.el-button--text) {
  padding: 0;
  font-size: 13px;
}
</style>
