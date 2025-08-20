<template>
  <el-dialog
    v-model="visible"
    title="编辑社区身份"
    width="480px"
    :close-on-click-modal="false"
    @close="handleClose"
  >
    <el-form
      ref="formRef"
      :model="formData"
      :rules="formRules"
      label-width="100px"
      label-position="top"
      v-if="profile"
    >
      <!-- 头像选择 -->
      <el-form-item label="头像">
        <div class="avatar-upload">
          <div class="avatar-preview" :style="{ backgroundColor: formData.backgroundColor }">
            <img 
              v-if="formData.communityAvatar" 
              :src="formData.communityAvatar" 
              alt="头像"
              class="avatar-img"
            />
            <div v-else class="avatar-placeholder">
              {{ formData.communityNickname ? formData.communityNickname.charAt(0) : '头' }}
            </div>
          </div>
          
          <div class="avatar-actions">
            <el-upload
              ref="uploadRef"
              :show-file-list="false"
              :before-upload="handleAvatarUpload"
              accept="image/jpeg,image/jpg,image/png"
              :disabled="uploading"
            >
              <el-button size="small" :loading="uploading">
                <el-icon><Upload /></el-icon>
                更换头像
              </el-button>
            </el-upload>
            <el-button 
              v-if="formData.communityAvatar" 
              size="small" 
              type="danger" 
              plain
              @click="removeAvatar"
            >
              <el-icon><Delete /></el-icon>
              移除
            </el-button>
          </div>
        </div>
        <div class="form-tip">
          支持 JPG、PNG 格式，文件大小不超过 2MB
        </div>
      </el-form-item>

      <!-- 昵称 -->
      <el-form-item label="社区昵称" prop="communityNickname">
        <el-input
          v-model="formData.communityNickname"
          placeholder="请输入社区昵称"
          maxlength="50"
          show-word-limit
          @input="handleNicknameChange"
        />
        <div v-if="nicknameChecking" class="form-tip">
          <el-icon class="is-loading"><Loading /></el-icon>
          检查昵称可用性...
        </div>
        <div v-else-if="nicknameCheckResult === false" class="form-tip error">
          <el-icon><WarningFilled /></el-icon>
          该昵称已存在，请选择其他昵称
        </div>
        <div v-else-if="nicknameCheckResult === true && hasNicknameChanged" class="form-tip success">
          <el-icon><CircleCheckFilled /></el-icon>
          昵称可用
        </div>
      </el-form-item>

      <!-- 个人简介 -->
      <el-form-item label="个人简介">
        <el-input
          v-model="formData.bio"
          type="textarea"
          placeholder="介绍一下这个身份的特点..."
          :rows="3"
          maxlength="200"
          show-word-limit
        />
      </el-form-item>

      <!-- 个性标签 -->
      <el-form-item label="个性标签">
        <div class="tags-input">
          <el-tag
            v-for="tag in selectedTags"
            :key="tag"
            closable
            @close="removeTag(tag)"
            class="tag-item"
          >
            {{ tag }}
          </el-tag>
          
          <el-input
            v-if="tagInputVisible"
            ref="tagInputRef"
            v-model="tagInputValue"
            size="small"
            @keyup.enter="addTag"
            @blur="addTag"
            class="tag-input"
            placeholder="输入标签"
            maxlength="10"
          />
          
          <el-button
            v-else
            size="small"
            @click="showTagInput"
            :disabled="selectedTags.length >= 5"
            class="add-tag-btn"
          >
            <el-icon><Plus /></el-icon>
            添加标签
          </el-button>
        </div>
        
        <div class="suggested-tags">
          <span class="suggestion-label">建议标签：</span>
          <el-tag
            v-for="tag in suggestedTags"
            :key="tag"
            size="small"
            @click="addSuggestedTag(tag)"
            :class="{ disabled: selectedTags.includes(tag) || selectedTags.length >= 5 }"
            class="suggested-tag"
          >
            {{ tag }}
          </el-tag>
        </div>
        
        <div class="form-tip">
          最多添加5个标签，用于展示身份特点
        </div>
      </el-form-item>

      <!-- 背景颜色 -->
      <el-form-item label="主题颜色">
        <div class="color-picker">
          <div
            v-for="color in presetColors"
            :key="color"
            class="color-option"
            :class="{ active: formData.backgroundColor === color }"
            :style="{ backgroundColor: color }"
            @click="selectColor(color)"
          />
          
          <el-color-picker
            v-model="formData.backgroundColor"
            :show-alpha="false"
            class="custom-color-picker"
          />
        </div>
        <div class="form-tip">
          选择一个代表这个身份的主题颜色
        </div>
      </el-form-item>

      <!-- 身份状态 -->
      <el-form-item label="身份状态">
        <el-switch
          v-model="formData.isActive"
          :active-text="formData.isActive ? '激活' : ''"
          :inactive-text="!formData.isActive ? '停用' : ''"
          active-color="#13ce66"
          inactive-color="#ff4949"
        />
        <div class="form-tip">
          停用后将无法在发帖评论时选择此身份
        </div>
      </el-form-item>

      <!-- 默认身份设置 -->
      <el-form-item v-if="formData.isActive">
        <el-checkbox v-model="formData.isDefault">
          设为默认身份
        </el-checkbox>
        <div class="form-tip">
          默认身份将在发帖评论时自动选中
        </div>
      </el-form-item>

      <!-- 统计信息展示 -->
      <el-form-item label="使用统计">
        <div class="stats-display">
          <div class="stat-item">
            <span class="stat-label">发帖数：</span>
            <span class="stat-value">{{ profile.postCount || 0 }}</span>
          </div>
          <div class="stat-item">
            <span class="stat-label">评论数：</span>
            <span class="stat-value">{{ profile.commentCount || 0 }}</span>
          </div>
          <div class="stat-item">
            <span class="stat-label">获赞数：</span>
            <span class="stat-value">{{ profile.likeReceivedCount || 0 }}</span>
          </div>
          <div class="stat-item">
            <span class="stat-label">创建时间：</span>
            <span class="stat-value">{{ formatDate(profile.createdAt) }}</span>
          </div>
        </div>
      </el-form-item>
    </el-form>

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="handleClose">取消</el-button>
        <el-button 
          type="primary" 
          @click="handleSubmit"
          :loading="submitting"
          :disabled="!canSubmit"
        >
          保存修改
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script>
import { ref, reactive, computed, watch, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { 
  Upload, 
  Delete, 
  Plus, 
  Loading, 
  WarningFilled, 
  CircleCheckFilled 
} from '@element-plus/icons-vue'
import { useCommunityIdentityStore } from '@/stores/community-identity'
import { uploadProfileAvatar } from '@/api/community-identity'

export default {
  name: 'EditProfileModal',
  components: {
    Upload,
    Delete,
    Plus,
    Loading,
    WarningFilled,
    CircleCheckFilled
  },
  props: {
    modelValue: {
      type: Boolean,
      default: false
    },
    profile: {
      type: Object,
      default: null
    }
  },
  emits: ['update:modelValue', 'success'],
  setup(props, { emit }) {
    const identityStore = useCommunityIdentityStore()
    
    // 响应式数据
    const visible = computed({
      get: () => props.modelValue,
      set: (value) => emit('update:modelValue', value)
    })
    
    const formRef = ref()
    const uploadRef = ref()
    const tagInputRef = ref()
    
    const formData = reactive({
      communityNickname: '',
      communityAvatar: '',
      bio: '',
      backgroundColor: '#409eff',
      isDefault: false,
      isActive: true
    })
    
    const originalNickname = ref('')
    const uploading = ref(false)
    const submitting = ref(false)
    const tagInputVisible = ref(false)
    const tagInputValue = ref('')
    const selectedTags = ref([])
    const nicknameChecking = ref(false)
    const nicknameCheckResult = ref(null)
    
    // 预设颜色
    const presetColors = [
      '#409eff', '#67c23a', '#e6a23c', '#f56c6c', 
      '#909399', '#c71585', '#8a2be2', '#00ced1',
      '#ff6347', '#32cd32', '#ffa500', '#ff69b4'
    ]
    
    // 建议标签
    const suggestedTags = [
      '美食达人', '校园生活', '学习交流', '运动爱好者', '摄影爱好', 
      '音乐爱好', '游戏玩家', '读书分享', '旅行记录', '技术宅',
      '搞笑段子', '治愈系', '励志正能量', '吃货本色', '夜猫子'
    ]
    
    // 表单验证规则
    const formRules = {
      communityNickname: [
        { required: true, message: '请输入社区昵称', trigger: 'blur' },
        { min: 2, max: 50, message: '昵称长度为2-50个字符', trigger: 'blur' },
        {
          validator: (rule, value, callback) => {
            if (hasNicknameChanged.value && nicknameCheckResult.value === false) {
              callback(new Error('昵称已存在'))
            } else {
              callback()
            }
          },
          trigger: 'blur'
        }
      ]
    }
    
    // 计算属性
    const hasNicknameChanged = computed(() => {
      return formData.communityNickname !== originalNickname.value
    })
    
    const canSubmit = computed(() => {
      return formData.communityNickname.trim().length >= 2 && 
             (!hasNicknameChanged.value || nicknameCheckResult.value === true) &&
             !nicknameChecking.value &&
             !submitting.value
    })
    
    // 监听profile变化，初始化表单
    watch(() => props.profile, (newProfile) => {
      if (newProfile) {
        initializeForm(newProfile)
      }
    }, { immediate: true })
    
    // 初始化表单数据
    const initializeForm = (profile) => {
      Object.assign(formData, {
        communityNickname: profile.communityNickname || '',
        communityAvatar: profile.communityAvatar || '',
        bio: profile.bio || '',
        backgroundColor: profile.backgroundColor || '#409eff',
        isDefault: profile.isDefault || false,
        isActive: profile.isActive !== false
      })
      
      originalNickname.value = profile.communityNickname || ''
      
      // 解析个性标签
      try {
        const tags = profile.personalityTags ? JSON.parse(profile.personalityTags) : []
        selectedTags.value = Array.isArray(tags) ? tags : []
      } catch (error) {
        selectedTags.value = []
      }
      
      // 重置验证状态
      nicknameCheckResult.value = null
      nicknameChecking.value = false
    }
    
    // 格式化日期
    const formatDate = (dateString) => {
      if (!dateString) return '-'
      try {
        return new Date(dateString).toLocaleDateString('zh-CN')
      } catch (error) {
        return '-'
      }
    }
    
    // 防抖函数
    const debounce = (func, delay) => {
      let timeoutId
      return (...args) => {
        clearTimeout(timeoutId)
        timeoutId = setTimeout(() => func.apply(null, args), delay)
      }
    }
    
    // 检查昵称可用性（防抖）
    const checkNicknameAvailability = debounce(async (nickname) => {
      if (!nickname || nickname.length < 2 || nickname === originalNickname.value) {
        nicknameCheckResult.value = null
        return
      }
      
      try {
        nicknameChecking.value = true
        const isAvailable = await identityStore.validateNickname(nickname, props.profile?.id)
        nicknameCheckResult.value = isAvailable
      } catch (error) {
        console.error('检查昵称失败:', error)
        nicknameCheckResult.value = null
      } finally {
        nicknameChecking.value = false
      }
    }, 500)
    
    // 监听昵称变化
    const handleNicknameChange = (value) => {
      if (value === originalNickname.value) {
        nicknameCheckResult.value = null
        return
      }
      
      nicknameCheckResult.value = null
      if (value && value.length >= 2) {
        checkNicknameAvailability(value)
      }
    }
    
    // 头像上传处理
    const handleAvatarUpload = async (file) => {
      // 验证文件类型
      const isValidType = ['image/jpeg', 'image/jpg', 'image/png'].includes(file.type)
      if (!isValidType) {
        ElMessage.error('只支持 JPG、PNG 格式的图片')
        return false
      }
      
      // 验证文件大小
      const isValidSize = file.size <= 2 * 1024 * 1024
      if (!isValidSize) {
        ElMessage.error('图片大小不能超过 2MB')
        return false
      }
      
      try {
        uploading.value = true
        
        // 直接上传头像
        const uploadResult = await uploadProfileAvatar(props.profile.id, file)
        if (uploadResult.success) {
          formData.communityAvatar = uploadResult.data
          ElMessage.success('头像上传成功')
        } else {
          throw new Error(uploadResult.message || '上传失败')
        }
      } catch (error) {
        console.error('头像上传失败:', error)
        ElMessage.error('头像上传失败：' + error.message)
      } finally {
        uploading.value = false
      }
      
      return false // 阻止默认上传行为
    }
    
    // 移除头像
    const removeAvatar = () => {
      formData.communityAvatar = ''
    }
    
    // 选择颜色
    const selectColor = (color) => {
      formData.backgroundColor = color
    }
    
    // 标签管理
    const showTagInput = () => {
      tagInputVisible.value = true
      nextTick(() => {
        tagInputRef.value?.focus()
      })
    }
    
    const addTag = () => {
      const value = tagInputValue.value.trim()
      if (value && !selectedTags.value.includes(value) && selectedTags.value.length < 5) {
        selectedTags.value.push(value)
      }
      tagInputVisible.value = false
      tagInputValue.value = ''
    }
    
    const removeTag = (tag) => {
      const index = selectedTags.value.indexOf(tag)
      if (index > -1) {
        selectedTags.value.splice(index, 1)
      }
    }
    
    const addSuggestedTag = (tag) => {
      if (!selectedTags.value.includes(tag) && selectedTags.value.length < 5) {
        selectedTags.value.push(tag)
      }
    }
    
    // 表单提交
    const handleSubmit = async () => {
      try {
        await formRef.value.validate()
        
        submitting.value = true
        
        // 准备提交数据
        const submitData = {
          communityNickname: formData.communityNickname,
          communityAvatar: formData.communityAvatar,
          bio: formData.bio,
          backgroundColor: formData.backgroundColor,
          personalityTags: JSON.stringify(selectedTags.value)
        }
        
        // 更新身份信息
        await identityStore.updateProfile(props.profile.id, submitData)
        
        // 如果需要设置为默认身份
        if (formData.isDefault && !props.profile.isDefault) {
          await identityStore.setDefaultProfile(props.profile.id)
        }
        
        // 如果需要更改激活状态
        if (formData.isActive !== props.profile.isActive) {
          await identityStore.setProfileActive(props.profile.id, formData.isActive)
        }
        
        ElMessage.success('身份信息更新成功')
        emit('success')
        handleClose()
        
      } catch (error) {
        console.error('更新身份失败:', error)
        ElMessage.error(error.message || '更新身份失败')
      } finally {
        submitting.value = false
      }
    }
    
    // 关闭对话框
    const handleClose = () => {
      visible.value = false
      resetValidation()
    }
    
    // 重置验证状态
    const resetValidation = () => {
      nicknameCheckResult.value = null
      nicknameChecking.value = false
      tagInputVisible.value = false
      tagInputValue.value = ''
      formRef.value?.clearValidate()
    }
    
    return {
      visible,
      formRef,
      uploadRef,
      tagInputRef,
      formData,
      formRules,
      uploading,
      submitting,
      tagInputVisible,
      tagInputValue,
      selectedTags,
      nicknameChecking,
      nicknameCheckResult,
      hasNicknameChanged,
      presetColors,
      suggestedTags,
      canSubmit,
      formatDate,
      handleNicknameChange,
      handleAvatarUpload,
      removeAvatar,
      selectColor,
      showTagInput,
      addTag,
      removeTag,
      addSuggestedTag,
      handleSubmit,
      handleClose
    }
  }
}
</script>

<style scoped>
.avatar-upload {
  display: flex;
  align-items: center;
  gap: 16px;
}

.avatar-preview {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  position: relative;
}

.avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-placeholder {
  color: white;
  font-size: 24px;
  font-weight: bold;
}

.avatar-actions {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.tags-input {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: center;
  min-height: 32px;
}

.tag-item {
  margin: 0;
}

.tag-input {
  width: 100px;
}

.add-tag-btn {
  height: 24px;
  padding: 0 8px;
  font-size: 12px;
}

.suggested-tags {
  margin-top: 8px;
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  align-items: center;
}

.suggestion-label {
  font-size: 12px;
  color: #909399;
  margin-right: 4px;
}

.suggested-tag {
  cursor: pointer;
  transition: all 0.2s ease;
}

.suggested-tag:hover:not(.disabled) {
  background-color: #409eff;
  color: white;
}

.suggested-tag.disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.color-picker {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: center;
}

.color-option {
  width: 28px;
  height: 28px;
  border-radius: 4px;
  cursor: pointer;
  border: 2px solid transparent;
  transition: all 0.2s ease;
}

.color-option:hover {
  transform: scale(1.1);
}

.color-option.active {
  border-color: #303133;
  transform: scale(1.1);
}

.custom-color-picker {
  margin-left: 8px;
}

.stats-display {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.stat-item {
  display: flex;
  align-items: center;
}

.stat-label {
  font-size: 14px;
  color: #606266;
  margin-right: 8px;
}

.stat-value {
  font-size: 14px;
  color: #303133;
  font-weight: 500;
}

.form-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
  display: flex;
  align-items: center;
  gap: 4px;
}

.form-tip.error {
  color: #f56c6c;
}

.form-tip.success {
  color: #67c23a;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}

/* 表单布局优化 */
:deep(.el-form-item__label) {
  font-weight: 500;
  color: #303133;
  margin-bottom: 8px;
}

:deep(.el-form-item) {
  margin-bottom: 24px;
}

:deep(.el-textarea__inner) {
  resize: none;
}

:deep(.el-switch__label) {
  font-size: 12px;
  color: #606266;
}

/* 基础模态框样式保障 */
:deep(.el-dialog__wrapper) {
  position: fixed !important;
  top: 0 !important;
  left: 0 !important;
  width: 100% !important;
  height: 100% !important;
  z-index: 2000 !important;
  background: rgba(0, 0, 0, 0.5) !important;
  display: flex !important;
  align-items: center !important;
  justify-content: center !important;
}

:deep(.el-dialog) {
  position: relative !important;
  z-index: 2001 !important;
  background: white !important;
  border-radius: 8px !important;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15) !important;
  margin: 0 !important;
}

:deep(.el-dialog__header) {
  position: relative !important;
  z-index: 2002 !important;
  background: white !important;
  border-radius: 8px 8px 0 0 !important;
}

:deep(.el-dialog__body) {
  position: relative !important;
  z-index: 2002 !important;
  background: white !important;
}

:deep(.el-dialog__footer) {
  position: relative !important;
  z-index: 2002 !important;
  background: white !important;
  border-radius: 0 0 8px 8px !important;
}

/* 移动端适配 */
@media (max-width: 768px) {
  :deep(.el-dialog) {
    width: 95% !important;
    margin: 20px auto !important;
    max-height: 90vh;
    overflow-y: auto;
    position: relative !important;
    z-index: 2001 !important;
    background: white !important;
    border-radius: 12px !important;
    box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2) !important;
  }
  
  :deep(.el-dialog__wrapper) {
    position: fixed !important;
    top: 0 !important;
    left: 0 !important;
    width: 100% !important;
    height: 100% !important;
    z-index: 2000 !important;
    background: rgba(0, 0, 0, 0.5) !important;
    display: flex !important;
    align-items: flex-start !important;
    justify-content: center !important;
    padding-top: 20px !important;
    overflow-y: auto !important;
  }
  
  :deep(.el-dialog__header) {
    padding: 16px 20px 12px;
    position: relative !important;
    z-index: 2002 !important;
  }
  
  :deep(.el-dialog__title) {
    font-size: 16px;
  }
  
  :deep(.el-dialog__body) {
    padding: 0 20px 20px;
    max-height: calc(90vh - 120px);
    overflow-y: auto;
    position: relative !important;
    z-index: 2002 !important;
  }
  
  :deep(.el-form-item) {
    margin-bottom: 20px;
  }
  
  :deep(.el-form-item__label) {
    font-size: 14px;
    margin-bottom: 6px;
  }
  
  .avatar-upload {
    flex-direction: column;
    align-items: center;
    gap: 12px;
  }
  
  .avatar-preview {
    width: 70px;
    height: 70px;
  }
  
  .avatar-placeholder {
    font-size: 20px;
  }
  
  .avatar-actions {
    flex-direction: row;
    gap: 12px;
  }
  
  .tags-input {
    min-height: 40px;
  }
  
  .tag-item {
    font-size: 11px;
    padding: 4px 8px;
  }
  
  .add-tag-btn {
    font-size: 11px;
    padding: 2px 6px;
  }
  
  .suggested-tags {
    margin-top: 6px;
  }
  
  .suggested-tag {
    font-size: 11px;
    padding: 2px 6px;
    margin: 2px;
  }
  
  .color-picker {
    flex-wrap: wrap;
  }
  
  .color-option {
    width: 24px;
    height: 24px;
  }
  
  .stats-display {
    grid-template-columns: 1fr;
    gap: 8px;
  }
  
  .stat-item {
    justify-content: space-between;
    padding: 8px 12px;
    background: #f8f9fa;
    border-radius: 8px;
  }
  
  .stat-label,
  .stat-value {
    font-size: 13px;
  }
  
  .form-tip {
    font-size: 11px;
    margin-top: 6px;
  }
  
  .dialog-footer {
    padding: 16px 20px;
    gap: 12px;
    position: relative !important;
    z-index: 2002 !important;
    background: white !important;
    border-top: 1px solid #ebeef5 !important;
    border-radius: 0 0 12px 12px !important;
  }
  
  .dialog-footer .el-button {
    flex: 1;
    padding: 10px;
    font-size: 14px;
  }
}

@media (max-width: 480px) {
  :deep(.el-dialog) {
    width: 98% !important;
    margin: 10px auto !important;
    max-height: 95vh;
    position: relative !important;
    z-index: 2001 !important;
    background: white !important;
    border-radius: 12px !important;
    box-shadow: 0 10px 30px rgba(0, 0, 0, 0.25) !important;
  }
  
  :deep(.el-dialog__wrapper) {
    position: fixed !important;
    top: 0 !important;
    left: 0 !important;
    width: 100% !important;
    height: 100% !important;
    z-index: 2000 !important;
    background: rgba(0, 0, 0, 0.6) !important;
    display: flex !important;
    align-items: flex-start !important;
    justify-content: center !important;
    padding-top: 10px !important;
    overflow-y: auto !important;
  }
  
  :deep(.el-dialog__header) {
    padding: 12px 16px 8px;
    position: relative !important;
    z-index: 2002 !important;
  }
  
  :deep(.el-dialog__title) {
    font-size: 15px;
  }
  
  :deep(.el-dialog__body) {
    padding: 0 16px 16px;
    max-height: calc(95vh - 100px);
    position: relative !important;
    z-index: 2002 !important;
  }
  
  :deep(.el-form-item) {
    margin-bottom: 16px;
  }
  
  :deep(.el-form-item__label) {
    font-size: 13px;
  }
  
  .avatar-preview {
    width: 60px;
    height: 60px;
  }
  
  .avatar-placeholder {
    font-size: 18px;
  }
  
  .avatar-actions .el-button {
    font-size: 12px;
    padding: 6px 10px;
  }
  
  .color-option {
    width: 20px;
    height: 20px;
  }
  
  .stat-item {
    padding: 6px 10px;
  }
  
  .stat-label,
  .stat-value {
    font-size: 12px;
  }
  
  .dialog-footer {
    padding: 12px 16px;
    position: relative !important;
    z-index: 2002 !important;
    background: white !important;
    border-top: 1px solid #ebeef5 !important;
    border-radius: 0 0 12px 12px !important;
  }
  
  .dialog-footer .el-button {
    padding: 8px;
    font-size: 13px;
  }
}
</style> 