<template>
  <div class="create-post-page">
    <div class="form-container">
      <el-form
        :model="formData"
        :rules="formRules"
        ref="formRef"
        label-position="top"
        class="post-form"
      >
        <!-- 身份选择 -->
        <div class="form-card">
          <el-form-item label="发布身份">
            <IdentitySelector @change="handleIdentityChange" />
            <div class="identity-hint">
              <el-icon><InfoFilled /></el-icon>
              选择用于发布此帖子的身份，发布后不可更改
            </div>
          </el-form-item>
        </div>

        <!-- 分类选择（横向滚动更紧凑） -->
        <div class="form-card">
          <el-form-item label="分类" prop="categoryId">
            <div class="category-grid">
              <div
                v-for="category in categories"
                :key="category.id"
                class="category-item"
                :class="{ active: formData.categoryId === category.id }"
                @click="selectCategory(category.id)"
              >
                <span class="category-icon">{{ category.icon }}</span>
                <span class="category-name">{{ category.name }}</span>
              </div>
            </div>
          </el-form-item>
        </div>

        <!-- 标题 -->
        <div class="form-card">
          <el-form-item label="标题" prop="title">
            <el-input
              v-model="formData.title"
              placeholder="请输入帖子标题..."
              maxlength="100"
              show-word-limit
              clearable
            />
          </el-form-item>
        </div>

        <!-- 内容 -->
        <div class="form-card">
          <el-form-item label="内容" prop="content">
            <el-input
              v-model="formData.content"
              type="textarea"
              :rows="6"
              placeholder="分享你的想法、经历或见解..."
              maxlength="2000"
              show-word-limit
              resize="none"
            />
          </el-form-item>
        </div>

        <!-- 图片上传 -->
        <div class="form-card">
          <el-form-item label="图片（最多9张）">
            <div class="upload-container">
              <div class="image-list">
                <div
                  v-for="(image, index) in formData.images"
                  :key="index"
                  class="image-item"
                >
                  <img :src="image" alt="上传图片" />
                  <div class="image-overlay">
                    <el-icon @click="removeImage(index)" class="remove-btn">
                      <Close />
                    </el-icon>
                  </div>
                </div>

                <div
                  v-if="formData.images.length < 9"
                  class="upload-btn"
                  @click="triggerFileInput"
                >
                  <el-icon><Plus /></el-icon>
                  <span>添加图片</span>
                </div>
              </div>

              <input
                ref="fileInput"
                type="file"
                accept="image/*"
                multiple
                @change="handleImageUpload"
                style="display: none"
              />
            </div>
          </el-form-item>
        </div>

        <!-- 标签 -->
        <div class="form-card">
          <el-form-item label="标签（选填）">
            <!-- 推荐标签 -->
            <div class="recommended-tags" v-if="recommendedTags.length > 0">
              <div class="recommended-title">推荐标签：</div>
              <div class="recommended-list">
                <el-tag
                  v-for="tag in recommendedTags"
                  :key="tag"
                  @click="addRecommendedTag(tag)"
                  :class="{ disabled: formData.tags.includes(tag) }"
                  class="recommended-tag"
                  size="small"
                >
                  <el-icon><Plus /></el-icon>
                  {{ tag }}
                </el-tag>
              </div>
            </div>

            <div class="tag-input-container">
              <div class="selected-tags">
                <el-tag
                  v-for="tag in formData.tags"
                  :key="tag"
                  closable
                  @close="removeTag(tag)"
                  class="tag-item"
                >
                  #{{ tag }}
                </el-tag>

                <!-- 空状态提示 -->
                <div v-if="formData.tags.length === 0" class="empty-tags-hint">
                  <el-icon><PriceTag /></el-icon>
                  <span>添加标签让更多人发现你的帖子</span>
                </div>
              </div>

              <div class="tag-input-wrapper">
                <el-input
                  v-model="tagInput"
                  placeholder="输入标签"
                  @keyup.enter="addTag"
                  @blur="addTag"
                  size="small"
                  class="tag-input"
                  maxlength="10"
                  :disabled="formData.tags.length >= 5"
                >
                  <template #prefix>
                    <el-icon><PriceTag /></el-icon>
                  </template>
                </el-input>
                <div class="tag-counter">{{ formData.tags.length }}/5</div>
              </div>
            </div>

            <div class="tag-hint">
              <el-icon><InfoFilled /></el-icon>
              最多添加5个标签，每个标签不超过10个字符，标签可以帮助更多用户发现你的内容
            </div>
          </el-form-item>
        </div>

        <!-- 位置信息 -->
        <div class="form-card">
          <el-form-item label="位置（选填）">
            <el-input
              v-model="formData.location"
              placeholder="添加位置信息..."
              maxlength="50"
              clearable
              class="location-input"
            >
              <template #prefix>
                <el-icon class="location-icon"><Location /></el-icon>
              </template>
              <template #suffix>
                <el-button
                  link
                  @click="getCurrentLocation"
                  :loading="locationLoading"
                  class="location-btn"
                >
                  <el-icon><Aim /></el-icon>
                  定位
                </el-button>
              </template>
            </el-input>
            <div class="location-hint">
              <el-icon><InfoFilled /></el-icon>
              位置信息可以帮助同校用户找到相关内容
            </div>
          </el-form-item>
        </div>

        <!-- 发布设置 -->
        <div class="form-card">
          <div class="settings-header">
            <h4>发布设置</h4>
            <el-icon><Setting /></el-icon>
          </div>

          <div class="publish-settings">
            <div class="setting-item">
              <div class="setting-info">
                <span class="setting-label">匿名发布</span>
                <div class="setting-description">隐藏你的身份信息，以匿名方式发布</div>
              </div>
              <el-switch v-model="formData.isAnonymous" />
            </div>

            <div class="setting-item">
              <div class="setting-info">
                <span class="setting-label">允许评论</span>
                <div class="setting-description">其他用户可以在你的帖子下方评论互动</div>
              </div>
              <el-switch v-model="formData.allowComment" />
            </div>

            <div class="setting-item">
              <div class="setting-info">
                <span class="setting-label">推送通知</span>
                <div class="setting-description">有新的点赞、评论时通知我</div>
              </div>
              <el-switch v-model="formData.enableNotification" />
            </div>
          </div>
        </div>
      </el-form>

      <!-- 底部粘性操作栏（放在滚动容器内） -->
      <div class="fixed-bottom-bar">
        <div class="bottom-actions">
          <el-button
            @click="saveAsDraft"
            class="bottom-draft-btn"
            :loading="draftSaving"
          >
            <el-icon><DocumentCopy /></el-icon>
            保存草稿
          </el-button>

          <el-button
            type="primary"
            @click="publishPost"
            :disabled="publishing"
            :loading="publishing"
            class="bottom-publish-btn"
          >
            <el-icon v-if="!publishing"><Position /></el-icon>
            {{ publishing ? '发布中...' : '发布帖子' }}
          </el-button>
        </div>

        <!-- 进度指示器 -->
        <div class="progress-indicator">
          <div class="progress-bar" :style="{ width: publishProgress + '%' }"></div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  ArrowLeft, 
  Plus, 
  Close, 
  Location,
  Setting,
  InfoFilled,
  PriceTag,
  DocumentCopy,
  Position,
  Aim
} from '@element-plus/icons-vue'
import { createPost, getCategoryList, uploadImages } from '@/api/community'
import IdentitySelector from '@/components/Community/IdentitySelector.vue'

export default {
  name: 'CreatePost',
  components: {
    ArrowLeft,
    Plus,
    Close,
    Location,
    Setting,
    InfoFilled,
    PriceTag,
    DocumentCopy,
    Position,
    Aim,
    IdentitySelector
  },
  setup() {
    const router = useRouter()
    const formRef = ref(null)
  const fileInput = ref(null)
  const imageFiles = ref([]) // 原始图片文件列表，用于上传
    const publishing = ref(false)
    const tagInput = ref('')
    const locationLoading = ref(false)

    // 表单数据
    const formData = reactive({
      categoryId: null,
      title: '',
      content: '',
      images: [],
      tags: [],
      location: '',
      isAnonymous: false,
      allowComment: true,
      enableNotification: true,
      identityType: 'real',
      communityProfileId: null
    })

    // 分类列表
    const categories = ref([])
    const defaultCategories = [
      { id: 101, name: '校园生活', icon: '🏫' },
      { id: 102, name: '美食', icon: '🍜' },
      { id: 103, name: '学习', icon: '📚' },
      { id: 104, name: '求助', icon: '🆘' },
      { id: 105, name: '通知', icon: '📣' }
    ]

    // 推荐标签
    const recommendedTags = ref([
      '美食', '食堂', '校园生活', '学习', '社团活动',
      '求助', '分享', '吐槽', '建议', '通知'
    ])

    // 草稿保存状态
    const draftSaving = ref(false)

    // 表单验证规则
    const formRules = {
      categoryId: [
        { required: true, message: '请选择分类', trigger: 'change' }
      ],
      title: [
        { required: true, message: '请输入标题', trigger: 'blur' },
        { min: 5, max: 100, message: '标题长度在 5 到 100 个字符', trigger: 'blur' }
      ],
      content: [
        { required: true, message: '请输入内容', trigger: 'blur' },
        { min: 10, max: 2000, message: '内容长度在 10 到 2000 个字符', trigger: 'blur' }
      ]
    }

    // 计算属性
    const canPublish = computed(() => {
      return formData.title.trim() && 
             formData.content.trim() && 
             formData.categoryId
    })
    
    // 发布进度计算
    const publishProgress = computed(() => {
      let progress = 0
      if (formData.categoryId) progress += 25
      if (formData.title.trim()) progress += 25
      if (formData.content.trim()) progress += 25
      if (formData.tags.length > 0) progress += 15
      if (formData.images.length > 0) progress += 10
      return Math.min(progress, 100)
    })

    // 加载分类列表
    const loadCategories = async () => {
      try {
        const response = await getCategoryList()
        if (response.code === 200) {
          const list = Array.isArray(response.data)
            ? response.data
            : (response.data && Array.isArray(response.data.records) ? response.data.records : [])

          if (!list || list.length === 0) {
            // 后端暂无分类，先展示默认占位分类，避免空白
            categories.value = defaultCategories
          } else {
            categories.value = list.map(cat => ({
              id: cat.id,
              name: cat.name || cat.categoryName || '未命名',
              icon: cat.icon || '📝'
            }))
          }
          // 若未选择分类，自动选中第一个，减少必填失败
          if (categories.value.length > 0 && !formData.categoryId) {
            formData.categoryId = categories.value[0].id
          }
        }
      } catch (error) {
        console.error('加载分类失败:', error)
        // 网络或接口失败时，也展示默认占位分类
        categories.value = defaultCategories
        if (!formData.categoryId && categories.value.length > 0) {
          formData.categoryId = categories.value[0].id
        }
        ElMessage.warning('分类加载失败，已显示默认分类')
      }
    }

    // 选择分类
    const selectCategory = (categoryId) => {
      formData.categoryId = categoryId
    }

    // 触发文件选择
    const triggerFileInput = () => {
      fileInput.value?.click()
    }

    // 处理图片上传
  const handleImageUpload = (event) => {
      const files = Array.from(event.target.files)
      const remainingSlots = 9 - formData.images.length
      
      if (files.length > remainingSlots) {
        ElMessage.warning(`最多只能上传${remainingSlots}张图片`)
        files.splice(remainingSlots)
      }

    files.forEach(file => {
        if (file.type.startsWith('image/')) {
          if (file.size > 5 * 1024 * 1024) {
            ElMessage.warning('图片大小不能超过5MB')
            return
          }

          const reader = new FileReader()
          reader.onload = (e) => {
            formData.images.push(e.target.result)
          }
          reader.readAsDataURL(file)
      imageFiles.value.push(file)
        } else {
          ElMessage.warning('请选择图片文件')
        }
      })

      // 清空input值，允许重复选择同一文件
      event.target.value = ''
    }

    // 移除图片
    const removeImage = (index) => {
      formData.images.splice(index, 1)
      if (index >= 0 && index < imageFiles.value.length) {
        imageFiles.value.splice(index, 1)
      }
    }

    // 添加推荐标签
    const addRecommendedTag = (tag) => {
      if (formData.tags.length >= 5) {
        ElMessage.warning('最多只能添加5个标签')
        return
      }
      
      if (!formData.tags.includes(tag)) {
        formData.tags.push(tag)
        ElMessage.success(`已添加标签: ${tag}`)
      }
    }

    // 添加标签
    const addTag = () => {
      const tag = tagInput.value.trim()
      if (!tag) return

      if (formData.tags.length >= 5) {
        ElMessage.warning('最多只能添加5个标签')
        tagInput.value = ''
        return
      }

      if (formData.tags.includes(tag)) {
        ElMessage.warning('标签已存在')
        tagInput.value = ''
        return
      }

      if (tag.length > 10) {
        ElMessage.warning('标签长度不能超过10个字符')
        return
      }

      formData.tags.push(tag)
      tagInput.value = ''
    }

    // 移除标签
    const removeTag = (tag) => {
      const index = formData.tags.indexOf(tag)
      if (index > -1) {
        formData.tags.splice(index, 1)
      }
    }

    // 保存草稿
    const saveAsDraft = async () => {
      draftSaving.value = true
      try {
        const draftData = {
          ...formData,
          savedAt: new Date().toISOString()
        }
        localStorage.setItem('community_draft', JSON.stringify(draftData))
        ElMessage.success('草稿已保存')
      } catch (error) {
        console.error('保存草稿失败:', error)
        ElMessage.error('保存草稿失败')
      } finally {
        draftSaving.value = false
      }
    }

    // 加载草稿
    const loadDraft = () => {
      try {
        const draft = localStorage.getItem('community_draft')
        if (draft) {
          const draftData = JSON.parse(draft)
          Object.assign(formData, draftData)
          ElMessage.info('已加载草稿内容')
        }
      } catch (error) {
        console.error('加载草稿失败:', error)
      }
    }

    // 发布帖子
    const publishPost = async () => {
      if (!formRef.value) return

      try {
        await formRef.value.validate()
        
        publishing.value = true

  // 允许占位分类直接发布：后端若校验失败会返回明确信息

        // 先上传图片，获取服务器URL
        let imagesField = null
        if (imageFiles.value.length > 0) {
          try {
            const uploadRes = await uploadImages(imageFiles.value)
            if (uploadRes && uploadRes.code === 200 && Array.isArray(uploadRes.data)) {
              imagesField = JSON.stringify(uploadRes.data)
            } else {
              ElMessage.error(uploadRes?.message || '图片上传失败')
              publishing.value = false
              return
            }
          } catch (e) {
            console.error('上传图片失败:', e)
            ElMessage.error('上传图片失败')
            publishing.value = false
            return
          }
        }

        const postData = {
          categoryId: formData.categoryId,
          title: formData.title.trim(),
          content: formData.content.trim(),
          images: imagesField,
          tags: formData.tags.length > 0 ? JSON.stringify(formData.tags) : null,
          location: formData.location.trim() || null,
          isAnonymous: formData.isAnonymous,
          allowComment: formData.allowComment,
          contentType: 'text',
          identityType: formData.identityType,
          communityProfileId: formData.communityProfileId
        }

        const response = await createPost(postData)
        
        if (response.code === 200) {
          ElMessage.success('发布成功！')
          // 清除草稿
          localStorage.removeItem('community_draft')
          // 重置本地状态
          imageFiles.value = []
          formData.images = []
          // 跳转到帖子详情或社区首页
          router.push('/student/community')
        } else {
          ElMessage.error(response.message || '发布失败')
        }
      } catch (error) {
        console.error('发布失败:', error)
        // 表单校验失败时，Element Plus 会返回各字段的错误对象
        if (error && typeof error === 'object' && Object.keys(error).length > 0) {
          const firstKey = Object.keys(error)[0]
          const firstMsg = error[firstKey]?.[0]?.message || '表单校验未通过'
          ElMessage.error(firstMsg)
        } else {
          ElMessage.error('发布失败，请检查表单或稍后重试')
        }
      } finally {
        publishing.value = false
      }
    }

    // 返回处理
    const handleBack = async () => {
      // 检查是否有未保存的内容
      const hasContent = formData.title.trim() || 
                        formData.content.trim() || 
                        formData.images.length > 0

      if (hasContent) {
        try {
          await ElMessageBox.confirm(
            '您有未保存的内容，是否保存为草稿？',
            '提示',
            {
              confirmButtonText: '保存草稿',
              cancelButtonText: '直接退出',
              type: 'warning'
            }
          )
          saveAsDraft()
        } catch (action) {
          // 用户选择直接退出
        }
      }
      
      router.back()
    }

    // 获取当前位置
    const getCurrentLocation = async () => {
      if (navigator.geolocation) {
        locationLoading.value = true
        try {
          const position = await new Promise((resolve, reject) => {
            navigator.geolocation.getCurrentPosition(resolve, reject)
          })
          const latitude = position.coords.latitude
          const longitude = position.coords.longitude
          formData.location = `${latitude},${longitude}`
        } catch (error) {
          console.error('获取位置失败:', error)
          ElMessage.error('获取位置失败')
        } finally {
          locationLoading.value = false
        }
      } else {
        ElMessage.error('浏览器不支持获取位置')
      }
    }

    // 身份选择处理
    const handleIdentityChange = (identity) => {
      formData.identityType = identity.type
      formData.communityProfileId = identity.type === 'community' ? identity.id : null
    }

    // 组件挂载时加载数据
    onMounted(async () => {
      await loadCategories()
      loadDraft()
    })

    return {
      formRef,
      fileInput,
  imageFiles,
      formData,
      formRules,
      categories,
      recommendedTags,
      publishing,
      tagInput,
      locationLoading,
      draftSaving,
      canPublish,
      publishProgress,
      selectCategory,
      triggerFileInput,
      handleImageUpload,
      removeImage,
      addRecommendedTag,
      addTag,
      removeTag,
      saveAsDraft,
      publishPost,
      handleBack,
      getCurrentLocation,
      handleIdentityChange
    }
  }
}
</script>

<style scoped>
.create-post-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  display: flex;
  flex-direction: column;
  position: relative;
}

.create-post-page::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: radial-gradient(circle at 30% 70%, rgba(64, 158, 255, 0.1), transparent 50%),
              radial-gradient(circle at 70% 30%, rgba(82, 196, 26, 0.08), transparent 50%);
  pointer-events: none;
  z-index: 0;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid rgba(0, 0, 0, 0.06);
  position: sticky;
  top: 0;
  z-index: 100;
  box-shadow: 0 2px 20px rgba(0, 0, 0, 0.08);
}

.left-action, .right-action {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 12px 16px;
  border-radius: 16px;
  transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
  background: #f8f9fa;
  color: #666;
  font-weight: 600;
  font-size: 14px;
}

.left-action:hover, .right-action:hover {
  background: rgba(64, 158, 255, 0.1);
  color: #409eff;
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(64, 158, 255, 0.2);
}

.right-action {
  background: linear-gradient(135deg, #409eff, #667eea);
  color: white;
  min-width: 80px;
  justify-content: center;
}

.right-action:hover {
  background: linear-gradient(135deg, #409eff, #667eea);
  color: white;
}

.right-action.disabled {
  background: rgba(200, 200, 200, 0.8);
  color: #999;
  cursor: not-allowed;
  transform: none;
}

.right-action.disabled:hover {
  background: rgba(200, 200, 200, 0.8);
  transform: none;
  box-shadow: none;
}

.page-title {
  font-size: 18px;
  font-weight: 700;
  color: #1a1a1a;
}

.form-container {
  flex: 1;
  padding: 0 0 16px 0;
  overflow-y: auto;
  position: relative;
  z-index: 1;
}

.post-form {
  max-width: 100%;
  margin: 0 auto;
}

.form-card {
  background: white;
  border-radius: 16px;
  padding: 24px;
  margin: 16px 20px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  border: 1px solid rgba(0, 0, 0, 0.06);
  position: relative;
  /* 允许下拉面板溢出显示，避免被裁剪 */
  overflow: visible;
  animation: slideInUp 0.6s cubic-bezier(0.25, 0.8, 0.25, 1);
}

.form-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: linear-gradient(90deg, #409eff, #667eea, #52c41a);
  border-radius: 16px 16px 0 0;
}

@keyframes slideInUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.form-card:nth-child(2) { animation-delay: 0.1s; }
.form-card:nth-child(3) { animation-delay: 0.2s; }
.form-card:nth-child(4) { animation-delay: 0.3s; }
.form-card:nth-child(5) { animation-delay: 0.4s; }
.form-card:nth-child(6) { animation-delay: 0.5s; }
.form-card:nth-child(7) { animation-delay: 0.6s; }

/* 表单标签样式 */
.form-card :deep(.el-form-item__label) {
  font-weight: 700;
  color: #1a1a1a;
  font-size: 16px;
  margin-bottom: 12px;
}

/* 身份选择提示样式 */
.identity-hint {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-top: 8px;
  font-size: 12px;
  color: #909399;
  background: rgba(64, 158, 255, 0.1);
  padding: 8px 12px;
  border-radius: 8px;
}

/* 输入框样式 */
.form-card :deep(.el-input__wrapper) {
  background: #f8f9fa;
  border: 1px solid rgba(0, 0, 0, 0.06);
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
  padding: 12px 16px;
}

.form-card :deep(.el-input__wrapper:hover) {
  border-color: #409eff;
  box-shadow: 0 4px 16px rgba(64, 158, 255, 0.2);
}

.form-card :deep(.el-input__wrapper.is-focus) {
  border-color: #409eff;
  box-shadow: 0 0 0 3px rgba(64, 158, 255, 0.1);
  background: white;
}

.form-card :deep(.el-textarea__inner) {
  background: #f8f9fa;
  border: 1px solid rgba(0, 0, 0, 0.06);
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
  padding: 16px;
  font-size: 14px;
  line-height: 1.6;
  resize: none;
}

.form-card :deep(.el-textarea__inner:hover) {
  border-color: #409eff;
  box-shadow: 0 4px 16px rgba(64, 158, 255, 0.2);
}

.form-card :deep(.el-textarea__inner:focus) {
  border-color: #409eff;
  box-shadow: 0 0 0 3px rgba(64, 158, 255, 0.1);
  background: white;
}

.category-grid {
  display: flex;
  gap: 12px;
  margin-top: 8px;
  overflow-x: auto;
  padding: 4px 2px;
  scroll-snap-type: x proximity;
}

.category-grid::-webkit-scrollbar {
  height: 6px;
}
.category-grid::-webkit-scrollbar-thumb {
  background: rgba(0,0,0,0.15);
  border-radius: 4px;
}

.category-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 14px;
  border: 1px solid rgba(0, 0, 0, 0.08);
  border-radius: 999px;
  cursor: pointer;
  transition: all 0.2s ease;
  background: #f8f9fa;
  color: #1a1a1a;
  flex: 0 0 auto;
  scroll-snap-align: start;
  box-shadow: 0 1px 3px rgba(0,0,0,0.06);
}

.category-item:hover {
  border-color: #409eff;
  background: rgba(64, 158, 255, 0.08);
}

.category-item.active {
  border-color: #409eff;
  background: linear-gradient(135deg, #409eff, #667eea);
  color: white;
  box-shadow: 0 4px 14px rgba(64, 158, 255, 0.25);
}

.category-icon {
  font-size: 18px;
}

.category-name {
  font-size: 14px;
  font-weight: 600;
}

.upload-container {
  width: 100%;
  margin-top: 6px;
}

.image-list {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 10px;
}

.image-item {
  position: relative;
  aspect-ratio: 1;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
}

.image-item:hover {
  transform: scale(1.02);
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.15);
}

.image-item img {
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
  transition: all 0.3s ease;
  backdrop-filter: blur(4px);
}

.image-item:hover .image-overlay {
  opacity: 1;
}

.remove-btn {
  color: white;
  font-size: 24px;
  cursor: pointer;
  padding: 8px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.2);
  transition: all 0.3s ease;
}

.remove-btn:hover {
  background: rgba(239, 68, 68, 0.8);
  transform: scale(1.1);
}

.upload-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  aspect-ratio: 1;
  border: 2px dashed rgba(64, 158, 255, 0.35);
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
  gap: 8px;
  color: #409eff;
  background: rgba(64, 158, 255, 0.04);
  position: relative;
  overflow: hidden;
}

.upload-btn:hover {
  border-color: #409eff;
  background: rgba(64, 158, 255, 0.1);
  transform: translateY(-4px);
  box-shadow: 0 6px 20px rgba(64, 158, 255, 0.2);
}

.upload-btn .el-icon {
  font-size: 32px;
}

.upload-btn span {
  font-size: 13px;
  font-weight: 600;
}

.tag-input-container {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-top: 8px;
}

.selected-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  min-height: 32px;
  padding: 8px;
  background: #f8f9fa;
  border-radius: 12px;
  border: 1px solid rgba(0, 0, 0, 0.06);
}

.tag-item {
  font-size: 13px;
  background: rgba(64, 158, 255, 0.1);
  color: #409eff;
  border: 1px solid rgba(64, 158, 255, 0.2);
  border-radius: 16px;
  padding: 6px 12px;
  font-weight: 600;
  transition: all 0.3s ease;
}

.tag-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
  background: rgba(64, 158, 255, 0.2);
}

.tag-input {
  max-width: 250px;
}

.tag-hint {
  font-size: 12px;
  color: #718096;
  font-style: italic;
  margin-top: 4px;
  padding: 8px 12px;
  background: rgba(113, 128, 150, 0.1);
  border-radius: 8px;
  border-left: 3px solid #409eff;
}

.publish-settings {
  display: flex;
  flex-direction: column;
  gap: 20px;
  margin-top: 8px;
}

.setting-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  background: #f8f9fa;
  border-radius: 12px;
  border: 1px solid rgba(0, 0, 0, 0.06);
  transition: all 0.3s ease;
}

.setting-item:hover {
  background: white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.setting-label {
  font-size: 15px;
  color: #1a1a1a;
  font-weight: 600;
}

.setting-description {
  font-size: 12px;
  color: #718096;
  margin-top: 2px;
}

/* 开关样式 */
.setting-item :deep(.el-switch__core) {
  background: rgba(200, 200, 200, 0.5);
}

.setting-item :deep(.el-switch.is-checked .el-switch__core) {
  background: linear-gradient(135deg, #409eff, #667eea);
}

.publish-actions {
  display: flex;
  gap: 16px;
  margin-top: 8px;
}

.draft-btn, .publish-btn {
  flex: 1;
  height: 44px;
  border-radius: 20px;
  font-weight: 600;
  font-size: 14px;
  border: none;
  transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
  position: relative;
  overflow: hidden;
}

.draft-btn {
  background: white;
  color: #409eff;
  border: 1px solid rgba(64, 158, 255, 0.3);
}

.draft-btn:hover {
  background: rgba(64, 158, 255, 0.1);
  border-color: #409eff;
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(64, 158, 255, 0.2);
}

.publish-btn {
  background: linear-gradient(135deg, #409eff, #667eea);
  color: white;
}

.publish-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(64, 158, 255, 0.3);
}

.publish-btn:disabled {
  background: rgba(200, 200, 200, 0.5);
  color: #999;
  cursor: not-allowed;
}

.draft-btn::before, .publish-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.3), transparent);
  transition: left 0.5s;
}

.draft-btn:hover::before, .publish-btn:hover::before {
  left: 100%;
}

/* 底部粘性操作栏（不遮挡内容） */
.fixed-bottom-bar {
  position: sticky;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 16px 20px calc(12px + env(safe-area-inset-bottom));
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-top: 1px solid rgba(0, 0, 0, 0.06);
  box-shadow: 0 -2px 20px rgba(0, 0, 0, 0.08);
  z-index: 5;
}

.bottom-actions {
  display: flex;
  gap: 12px;
  max-width: 600px;
  margin: 0 auto;
}

.bottom-draft-btn, .bottom-publish-btn {
  flex: 1;
  height: 44px;
  border-radius: 20px;
  font-weight: 600;
  font-size: 14px;
  border: none;
  transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
  position: relative;
  overflow: hidden;
}

.bottom-draft-btn {
  background: white;
  color: #409eff;
  border: 1px solid rgba(64, 158, 255, 0.3);
}

.bottom-publish-btn {
  background: linear-gradient(135deg, #409eff, #667eea);
  color: white;
}

.bottom-publish-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(64, 158, 255, 0.3);
}

.bottom-publish-btn:disabled {
  background: rgba(200, 200, 200, 0.5);
  color: #999;
  cursor: not-allowed;
}

/* 进度指示器 */
.progress-indicator {
  margin-top: 8px;
  height: 3px;
  background: rgba(0, 0, 0, 0.1);
  border-radius: 2px;
  overflow: hidden;
}

.progress-bar {
  height: 100%;
  background: linear-gradient(90deg, #409eff, #667eea, #52c41a);
  border-radius: 2px;
  transition: width 0.3s ease;
  position: relative;
}

.progress-bar::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.5), transparent);
  animation: progressShine 2s infinite;
}

/* 删除占位符，改用粘性定位避免重叠 */

@keyframes progressShine {
  0% { transform: translateX(-100%); }
  100% { transform: translateX(100%); }
}

/* 推荐标签样式 */
.recommended-tags {
  margin-bottom: 16px;
  padding: 16px;
  background: rgba(64, 158, 255, 0.05);
  border-radius: 12px;
  border: 1px solid rgba(64, 158, 255, 0.1);
}

.recommended-title {
  font-size: 13px;
  font-weight: 600;
  color: #4a5568;
  margin-bottom: 8px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.recommended-title::before {
  content: '🏷️';
  font-size: 14px;
}

.recommended-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.recommended-tag {
  cursor: pointer;
  transition: all 0.3s ease;
  background: white;
  border: 1px solid rgba(64, 158, 255, 0.3);
  color: #409eff;
  font-weight: 500;
}

.recommended-tag:hover:not(.disabled) {
  background: #409eff;
  color: white;
  transform: translateY(-1px);
  box-shadow: 0 4px 8px rgba(64, 158, 255, 0.3);
}

.recommended-tag.disabled {
  background: rgba(200, 200, 200, 0.5);
  color: #999;
  cursor: not-allowed;
  opacity: 0.6;
}

.empty-tags-hint {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #a0aec0;
  font-size: 13px;
  font-style: italic;
  padding: 12px;
  background: rgba(160, 174, 192, 0.1);
  border-radius: 8px;
  border: 1px dashed rgba(160, 174, 192, 0.3);
}

.tag-input-wrapper {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 8px;
}

.tag-input {
  flex: 1;
}

.tag-counter {
  font-size: 12px;
  color: #718096;
  font-weight: 600;
  padding: 4px 8px;
  background: rgba(113, 128, 150, 0.1);
  border-radius: 8px;
  min-width: 40px;
  text-align: center;
}

/* 位置输入样式 */
.location-input :deep(.el-input__wrapper) {
  padding-right: 80px;
}

.location-icon {
  color: #409eff;
}

.location-btn {
  color: #409eff;
  font-size: 12px;
  font-weight: 600;
  padding: 4px 8px;
  border-radius: 6px;
  transition: all 0.3s ease;
}

.location-btn:hover {
  background: rgba(64, 158, 255, 0.1);
  color: #409eff;
}

.location-hint {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #718096;
  margin-top: 8px;
  padding: 8px 12px;
  background: rgba(113, 128, 150, 0.1);
  border-radius: 8px;
  border-left: 3px solid #409eff;
}

/* 设置区域样式 */
.settings-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 1px solid rgba(0, 0, 0, 0.06);
}

.settings-header h4 {
  margin: 0;
  font-size: 16px;
  font-weight: 700;
  color: #1a1a1a;
}

.settings-header .el-icon {
  color: #409eff;
  font-size: 18px;
}

.setting-info {
  flex: 1;
}

.setting-description {
  font-size: 12px;
  color: #718096;
  margin-top: 2px;
  line-height: 1.4;
}

/* 移动端适配 */
@media (max-width: 768px) {
  .form-container {
  padding: 0 0 calc(80px + env(safe-area-inset-bottom)) 0;
  }
  
  .form-card {
    margin: 12px 16px;
    padding: 20px;
    border-radius: 16px;
  }
  
  .category-grid {
    gap: 10px;
    padding-bottom: 6px;
  }
  .category-item {
    padding: 10px 12px;
  }
  .category-icon {
    font-size: 16px;
  }
  
  .image-list {
    grid-template-columns: repeat(3, 1fr);
    gap: 8px;
  }
  
  .upload-btn .el-icon {
    font-size: 28px;
  }
  
  .page-header {
    padding: 12px 16px;
  }
  
  .left-action, .right-action {
    padding: 10px 12px;
    font-size: 13px;
  }
  
  .fixed-bottom-bar {
  padding: 12px 16px calc(12px + env(safe-area-inset-bottom));
  }
  
  .bottom-actions {
    gap: 10px;
  }
  
  .bottom-draft-btn, .bottom-publish-btn {
    height: 40px;
    font-size: 13px;
    border-radius: 16px;
  }
}

/* 深色模式适配 */
@media (prefers-color-scheme: dark) {
  .create-post-page {
    background: linear-gradient(135deg, #2d3748 0%, #4a5568 100%);
  }
  
  .page-header {
    background: rgba(45, 55, 72, 0.95);
  }
  
  .form-card {
    background: rgba(45, 55, 72, 0.9);
    border-color: rgba(226, 232, 240, 0.1);
  }
  
  .form-card :deep(.el-form-item__label) {
    color: #e2e8f0;
  }
  
  .page-title {
    color: #e2e8f0;
  }
  
  .category-item {
    background: rgba(74, 85, 104, 0.8);
    border-color: rgba(226, 232, 240, 0.2);
    color: #e2e8f0;
  }
  
  .setting-item {
    background: rgba(74, 85, 104, 0.8);
    border-color: rgba(226, 232, 240, 0.2);
  }
  
  .setting-label {
    color: #e2e8f0;
  }
  
  .setting-description {
    color: #a0aec0;
  }
  
  .selected-tags {
    background: rgba(74, 85, 104, 0.8);
    border-color: rgba(226, 232, 240, 0.2);
  }
  
  .fixed-bottom-bar {
    background: rgba(45, 55, 72, 0.95);
  }
  
  .left-action, .right-action {
    background: rgba(74, 85, 104, 0.8);
    color: #e2e8f0;
  }
  
  .left-action:hover {
    background: rgba(64, 158, 255, 0.2);
    color: #90cdf4;
  }
}
</style> 