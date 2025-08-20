<template>
  <div class="edit-post-page">
    <!-- 顶部导航栏 -->
    <div class="page-header">
      <div class="left-action" @click="handleBack">
        <el-icon><ArrowLeft /></el-icon>
      </div>
      <div class="page-title">编辑帖子</div>
      <div class="right-action" @click="updatePost" :class="{ disabled: !canUpdate }">
        <span>{{ updating ? '更新中...' : '更新' }}</span>
      </div>
    </div>

    <!-- 表单内容区域 -->
    <div class="form-container">
      <el-scrollbar class="form-scrollbar" v-loading="loading">
        <div class="form-content">
          <el-form 
            :model="formData" 
            :rules="formRules"
            ref="formRef"
            label-position="top"
            class="post-form"
          >
            <!-- 分类选择 -->
            <div class="form-section">
              <div class="section-header">
                <h3 class="section-title">选择分类</h3>
                <span class="section-desc">选择最适合的分类</span>
              </div>
              <el-form-item prop="categoryId">
                <div class="category-grid">
                  <div
                    v-for="category in categories"
                    :key="category.id"
                    class="category-card"
                    :class="{ active: formData.categoryId === category.id }"
                    @click="selectCategory(category.id)"
                  >
                    <div class="category-icon">{{ category.icon }}</div>
                    <div class="category-name">{{ category.name }}</div>
                    <div class="category-check" v-if="formData.categoryId === category.id">
                      <el-icon><Check /></el-icon>
                    </div>
                  </div>
                </div>
              </el-form-item>
            </div>

            <!-- 标题 -->
            <div class="form-section">
              <div class="section-header">
                <h3 class="section-title">标题</h3>
                <span class="section-desc">一个好的标题能吸引更多人关注</span>
              </div>
              <el-form-item prop="title">
                <el-input 
                  v-model="formData.title" 
                  placeholder="请输入帖子标题..."
                  maxlength="100"
                  show-word-limit
                  clearable
                  size="large"
                  class="title-input"
                />
              </el-form-item>
            </div>

            <!-- 内容 -->
            <div class="form-section">
              <div class="section-header">
                <h3 class="section-title">内容</h3>
                <span class="section-desc">详细描述你的想法和经历</span>
              </div>
              <el-form-item prop="content">
                <el-input
                  v-model="formData.content"
                  type="textarea"
                  :rows="8"
                  placeholder="分享你的想法、经历或见解...&#10;&#10;小贴士：可以分享美食体验、服务评价、环境感受等"
                  maxlength="2000"
                  show-word-limit
                  resize="none"
                  class="content-textarea"
                />
              </el-form-item>
            </div>

            <!-- 图片上传 -->
            <div class="form-section">
              <div class="section-header">
                <h3 class="section-title">图片</h3>
                <span class="section-desc">最多上传9张图片，支持JPG、PNG格式</span>
              </div>
              <el-form-item>
                <div class="upload-container">
                  <div class="image-grid">
                    <div
                      v-for="(image, index) in formData.images"
                      :key="index"
                      class="image-item"
                    >
                      <div class="image-wrapper">
                        <img :src="image" alt="上传图片" />
                        <div class="image-overlay">
                          <div class="image-actions">
                            <el-button
                              circle
                              size="small"
                              type="danger"
                              @click="removeImage(index)"
                            >
                              <el-icon><Delete /></el-icon>
                            </el-button>
                          </div>
                        </div>
                      </div>
                    </div>
                    
                    <div
                      v-if="formData.images.length < 9"
                      class="upload-placeholder"
                      @click="triggerFileInput"
                    >
                      <div class="upload-icon">
                        <el-icon><Plus /></el-icon>
                      </div>
                      <div class="upload-text">添加图片</div>
                    </div>
                  </div>
                  
                  <input
                    ref="fileInput"
                    type="file"
                    accept="image/jpeg,image/jpg,image/png,image/webp"
                    multiple
                    @change="handleImageUpload"
                    style="display: none"
                  />
                </div>
              </el-form-item>
            </div>

            <!-- 标签 -->
            <div class="form-section">
              <div class="section-header">
                <h3 class="section-title">标签</h3>
                <span class="section-desc">添加相关标签，让帖子更容易被发现</span>
              </div>
              <el-form-item>
                <div class="tag-container">
                  <div class="tag-list" v-if="formData.tags.length > 0">
                    <el-tag
                      v-for="tag in formData.tags"
                      :key="tag"
                      closable
                      @close="removeTag(tag)"
                      class="tag-item"
                      effect="light"
                      type="primary"
                    >
                      #{{ tag }}
                    </el-tag>
                  </div>
                  
                  <div class="tag-input-wrapper">
                    <el-input
                      v-model="tagInput"
                      placeholder="输入标签，按回车添加"
                      @keyup.enter="addTag"
                      @blur="addTag"
                      size="default"
                      class="tag-input"
                      maxlength="10"
                    >
                      <template #suffix>
                        <el-button 
                          v-if="tagInput.trim()"
                          link 
                          type="primary" 
                          @click="addTag"
                          size="small"
                        >
                          添加
                        </el-button>
                      </template>
                    </el-input>
                  </div>
                  
                  <div class="tag-suggestions">
                    <span class="suggestions-label">推荐标签：</span>
                    <el-tag
                      v-for="suggestion in tagSuggestions"
                      :key="suggestion"
                      size="small"
                      effect="plain"
                      class="suggestion-tag"
                      @click="addSuggestionTag(suggestion)"
                    >
                      {{ suggestion }}
                    </el-tag>
                  </div>
                </div>
              </el-form-item>
            </div>

            <!-- 位置信息 -->
            <div class="form-section">
              <div class="section-header">
                <h3 class="section-title">位置</h3>
                <span class="section-desc">添加位置信息，让其他人更容易找到</span>
              </div>
              <el-form-item>
                <el-input
                  v-model="formData.location"
                  placeholder="如：第一食堂、第二食堂..."
                  maxlength="50"
                  clearable
                  size="large"
                  class="location-input"
                >
                  <template #prefix>
                    <el-icon><Location /></el-icon>
                  </template>
                </el-input>
              </el-form-item>
            </div>

            <!-- 发布设置 -->
            <div class="form-section">
              <div class="section-header">
                <h3 class="section-title">发布设置</h3>
                <span class="section-desc">自定义帖子的发布选项</span>
              </div>
              <el-form-item>
                <div class="settings-grid">
                  <div class="setting-card">
                    <div class="setting-info">
                      <div class="setting-title">允许评论</div>
                      <div class="setting-desc">其他用户可以评论你的帖子</div>
                    </div>
                    <el-switch v-model="formData.allowComment" size="large" />
                  </div>
                  
                  <div class="setting-card">
                    <div class="setting-info">
                      <div class="setting-title">匿名发布</div>
                      <div class="setting-desc">不显示你的用户名和头像</div>
                    </div>
                    <el-switch v-model="formData.isAnonymous" size="large" />
                  </div>
                </div>
              </el-form-item>
            </div>
          </el-form>
        </div>
      </el-scrollbar>
    </div>

    <!-- 底部操作栏 -->
    <div class="bottom-actions">
      <el-button 
        @click="handleBack" 
        class="cancel-btn"
        size="large"
      >
        取消编辑
      </el-button>
      
      <el-button 
        type="primary" 
        @click="updatePost"
        :disabled="!canUpdate"
        :loading="updating"
        class="update-btn"
        size="large"
      >
        {{ updating ? '更新中...' : '更新帖子' }}
      </el-button>
    </div>
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  ArrowLeft, 
  Plus, 
  Close,
  Delete,
  Location,
  Check
} from '@element-plus/icons-vue'
import { 
  getPostDetail,
  updatePost as updatePostApi,
  getCategoryList,
  uploadImages
} from '@/api/community'

export default {
  name: 'EditPost',
  components: {
    ArrowLeft,
    Plus,
    Close,
    Delete,
    Location,
    Check
  },
  setup() {
    const router = useRouter()
    const route = useRoute()
    const formRef = ref(null)
    const fileInput = ref(null)
    
    const loading = ref(false)
    const updating = ref(false)
    const tagInput = ref('')
    
    const formData = reactive({
      id: null,
      title: '',
      content: '',
      categoryId: null,
      images: [],
      tags: [],
      location: '',
      allowComment: true,
      isAnonymous: false
    })
    
    const categories = ref([])
    
    // 标签推荐
    const tagSuggestions = computed(() => {
      const baseSuggestions = ['美食分享', '环境评价', '服务体验', '性价比', '推荐']
      return baseSuggestions.filter(tag => 
        !formData.tags.includes(tag) && 
        !tagInput.value.includes(tag)
      )
    })
    
    // 表单验证规则
    const formRules = {
      categoryId: [
        { required: true, message: '请选择分类', trigger: 'change' }
      ],
      title: [
        { required: true, message: '请输入标题', trigger: 'blur' },
        { min: 5, max: 100, message: '标题长度为5-100个字符', trigger: 'blur' }
      ],
      content: [
        { required: true, message: '请输入内容', trigger: 'blur' },
        { min: 10, max: 2000, message: '内容长度为10-2000个字符', trigger: 'blur' }
      ]
    }
    
    // 计算是否可以更新
    const canUpdate = computed(() => {
      return formData.title.trim() && 
             formData.content.trim() && 
             formData.categoryId &&
             !updating.value
    })
    
    // 加载分类数据
    const loadCategories = async () => {
      try {
        const response = await getCategoryList()
        if (response.code === 200) {
          categories.value = response.data
        }
      } catch (error) {
        console.error('加载分类失败:', error)
      }
    }
    
    // 加载帖子数据
    const loadPostData = async () => {
      const postId = route.params.id
      if (!postId) {
        ElMessage.error('帖子ID不存在')
        router.back()
        return
      }
      
      loading.value = true
      try {
        const response = await getPostDetail(postId)
        if (response.code === 200) {
          const post = response.data
          
          // 填充表单数据
          formData.id = post.id
          formData.title = post.title || ''
          formData.content = post.content || ''
          formData.categoryId = post.categoryId
          formData.location = post.location || ''
          formData.allowComment = post.allowComment !== false
          formData.isAnonymous = post.isAnonymous || false
          
          // 解析图片
          if (post.images) {
            if (typeof post.images === 'string') {
              try {
                formData.images = JSON.parse(post.images)
              } catch (e) {
                formData.images = post.images.split(',').filter(img => img.trim())
              }
            } else if (Array.isArray(post.images)) {
              formData.images = [...post.images]
            }
          }
          
          // 解析标签
          if (post.tags) {
            if (typeof post.tags === 'string') {
              try {
                formData.tags = JSON.parse(post.tags)
              } catch (e) {
                formData.tags = post.tags.split(',').filter(tag => tag.trim())
              }
            } else if (Array.isArray(post.tags)) {
              formData.tags = [...post.tags]
            }
          }
          
        } else {
          ElMessage.error(response.message || '加载帖子失败')
          router.back()
        }
      } catch (error) {
        console.error('加载帖子失败:', error)
        ElMessage.error('加载帖子失败')
        router.back()
      } finally {
        loading.value = false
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
    const handleImageUpload = async (event) => {
      const files = Array.from(event.target.files)
      const remainingSlots = 9 - formData.images.length
      
      if (files.length > remainingSlots) {
        ElMessage.warning(`最多只能上传${remainingSlots}张图片`)
        files.splice(remainingSlots)
      }
      
      if (files.length === 0) return
      
      const loadingMsg = ElMessage.loading('正在上传图片...')
      
      try {
        const response = await uploadImages(files)
        if (response.code === 200 && response.data) {
          formData.images.push(...response.data)
          ElMessage.success('图片上传成功')
        } else {
          ElMessage.error('图片上传失败')
        }
      } catch (error) {
        console.error('图片上传失败:', error)
        ElMessage.error('图片上传失败')
      } finally {
        loadingMsg.close()
        // 清空input的值，允许重复选择同一文件
        event.target.value = ''
      }
    }
    
    // 删除图片
    const removeImage = (index) => {
      formData.images.splice(index, 1)
    }
    
    // 添加标签
    const addTag = () => {
      const tag = tagInput.value.trim()
      if (!tag) return
      
      if (formData.tags.length >= 5) {
        ElMessage.warning('最多只能添加5个标签')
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
    
    // 添加推荐标签
    const addSuggestionTag = (tag) => {
      if (formData.tags.length >= 5) {
        ElMessage.warning('最多只能添加5个标签')
        return
      }
      
      formData.tags.push(tag)
    }
    
    // 删除标签
    const removeTag = (tag) => {
      const index = formData.tags.indexOf(tag)
      if (index > -1) {
        formData.tags.splice(index, 1)
      }
    }
    
    // 更新帖子
    const updatePost = async () => {
      if (!formRef.value) return
      
      try {
        const valid = await formRef.value.validate()
        if (!valid) return
      } catch (error) {
        return
      }
      
      updating.value = true
      
      try {
        const postData = {
          id: formData.id,
          title: formData.title.trim(),
          content: formData.content.trim(),
          categoryId: formData.categoryId,
          images: JSON.stringify(formData.images),
          tags: JSON.stringify(formData.tags),
          location: formData.location.trim(),
          allowComment: formData.allowComment,
          isAnonymous: formData.isAnonymous
        }
        
        const response = await updatePostApi(formData.id, postData)
        if (response.code === 200) {
          ElMessage.success('帖子更新成功')
          router.push(`/student/post/${formData.id}`)
        } else {
          ElMessage.error(response.message || '更新失败')
        }
      } catch (error) {
        console.error('更新帖子失败:', error)
        ElMessage.error('更新失败')
      } finally {
        updating.value = false
      }
    }
    
    // 返回上一页
    const handleBack = () => {
      ElMessageBox.confirm(
        '确定要离开吗？未保存的更改将会丢失。',
        '确认离开',
        {
          confirmButtonText: '离开',
          cancelButtonText: '继续编辑',
          type: 'warning'
        }
      ).then(() => {
        router.back()
      }).catch(() => {
        // 用户选择继续编辑
      })
    }
    
    // 组件挂载时加载数据
    onMounted(async () => {
      await Promise.all([
        loadCategories(),
        loadPostData()
      ])
    })
    
    return {
      formRef,
      fileInput,
      loading,
      updating,
      tagInput,
      formData,
      categories,
      tagSuggestions,
      formRules,
      canUpdate,
      selectCategory,
      triggerFileInput,
      handleImageUpload,
      removeImage,
      addTag,
      addSuggestionTag,
      removeTag,
      updatePost,
      handleBack
    }
  }
}
</script>

<style scoped>
.edit-post-page {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
}

/* 顶部导航 */
.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-bottom: 1px solid rgba(0, 0, 0, 0.06);
  box-shadow: 0 2px 20px rgba(0, 0, 0, 0.08);
  position: sticky;
  top: 0;
  z-index: 100;
}

.left-action {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 8px;
  border-radius: 12px;
  transition: all 0.3s;
  color: #666;
}

.left-action:hover {
  background: rgba(64, 158, 255, 0.1);
  color: #409eff;
}

.page-title {
  font-size: 18px;
  font-weight: 600;
  color: #1a1a1a;
}

.right-action {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 8px 16px;
  border-radius: 20px;
  background: linear-gradient(135deg, #409eff, #667eea);
  color: white;
  font-weight: 600;
  transition: all 0.3s;
}

.right-action:hover:not(.disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 32px rgba(64, 158, 255, 0.4);
}

.right-action.disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* 表单容器 */
.form-container {
  flex: 1;
  overflow: hidden;
}

.form-scrollbar {
  height: 100%;
}

.form-content {
  max-width: 800px;
  margin: 0 auto;
  padding: 24px 20px 120px;
}

/* 表单区块 */
.form-section {
  background: white;
  border-radius: 20px;
  padding: 24px;
  margin-bottom: 20px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  border: 1px solid rgba(0, 0, 0, 0.04);
  transition: all 0.3s;
}

.form-section:hover {
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.12);
  transform: translateY(-2px);
}

.section-header {
  margin-bottom: 20px;
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: #1a1a1a;
  margin: 0 0 4px 0;
}

.section-desc {
  font-size: 14px;
  color: #8a8a8a;
}

/* 分类网格 */
.category-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(120px, 1fr));
  gap: 12px;
}

.category-card {
  position: relative;
  padding: 20px 16px;
  border: 2px solid #f0f2f5;
  border-radius: 16px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
  background: #fafbfc;
}

.category-card:hover {
  border-color: #409eff;
  background: rgba(64, 158, 255, 0.05);
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(64, 158, 255, 0.2);
}

.category-card.active {
  border-color: #409eff;
  background: linear-gradient(135deg, rgba(64, 158, 255, 0.1), rgba(102, 126, 234, 0.1));
  box-shadow: 0 8px 24px rgba(64, 158, 255, 0.3);
}

.category-icon {
  font-size: 24px;
  margin-bottom: 8px;
}

.category-name {
  font-size: 14px;
  font-weight: 500;
  color: #333;
}

.category-check {
  position: absolute;
  top: 8px;
  right: 8px;
  width: 20px;
  height: 20px;
  background: #409eff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 12px;
}

/* 标题输入 */
.title-input :deep(.el-input__wrapper) {
  border-radius: 16px;
  padding: 16px 20px;
  font-size: 16px;
  border: 2px solid #f0f2f5;
  transition: all 0.3s;
}

.title-input :deep(.el-input__wrapper:hover) {
  border-color: #409eff;
  box-shadow: 0 4px 16px rgba(64, 158, 255, 0.1);
}

/* 内容文本域 */
.content-textarea :deep(.el-textarea__inner) {
  border-radius: 16px;
  padding: 20px;
  font-size: 15px;
  line-height: 1.7;
  border: 2px solid #f0f2f5;
  transition: all 0.3s;
  resize: none;
}

.content-textarea :deep(.el-textarea__inner:hover) {
  border-color: #409eff;
  box-shadow: 0 4px 16px rgba(64, 158, 255, 0.1);
}

.content-textarea :deep(.el-textarea__inner:focus) {
  border-color: #409eff;
  box-shadow: 0 6px 24px rgba(64, 158, 255, 0.2);
}

/* 图片上传 */
.upload-container {
  width: 100%;
}

.image-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
}

.image-item {
  aspect-ratio: 1;
  border-radius: 12px;
  overflow: hidden;
}

.image-wrapper {
  position: relative;
  width: 100%;
  height: 100%;
}

.image-wrapper img {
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
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s;
}

.image-wrapper:hover .image-overlay {
  opacity: 1;
}

.upload-placeholder {
  aspect-ratio: 1;
  border: 2px dashed #d9d9d9;
  border-radius: 12px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s;
  background: #fafbfc;
}

.upload-placeholder:hover {
  border-color: #409eff;
  background: rgba(64, 158, 255, 0.05);
}

.upload-icon {
  font-size: 24px;
  color: #999;
  margin-bottom: 8px;
}

.upload-text {
  font-size: 14px;
  color: #666;
}

/* 标签 */
.tag-container {
  width: 100%;
}

.tag-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 16px;
}

.tag-item {
  font-size: 14px;
  padding: 8px 12px;
  border-radius: 20px;
  font-weight: 500;
}

.tag-input-wrapper {
  margin-bottom: 16px;
}

.tag-input :deep(.el-input__wrapper) {
  border-radius: 20px;
  padding: 12px 16px;
  border: 2px solid #f0f2f5;
  transition: all 0.3s;
}

.tag-suggestions {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
}

.suggestions-label {
  font-size: 13px;
  color: #666;
  margin-right: 4px;
}

.suggestion-tag {
  cursor: pointer;
  transition: all 0.2s;
}

.suggestion-tag:hover {
  background: #409eff;
  color: white;
}

/* 位置输入 */
.location-input :deep(.el-input__wrapper) {
  border-radius: 16px;
  padding: 16px 20px;
  border: 2px solid #f0f2f5;
  transition: all 0.3s;
}

/* 设置网格 */
.settings-grid {
  display: grid;
  gap: 16px;
}

.setting-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 16px;
  border: 1px solid #f0f2f5;
  transition: all 0.3s;
}

.setting-card:hover {
  background: rgba(64, 158, 255, 0.05);
  border-color: #409eff;
}

.setting-info {
  flex: 1;
}

.setting-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 4px;
}

.setting-desc {
  font-size: 13px;
  color: #666;
}

/* 底部操作栏 */
.bottom-actions {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 20px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-top: 1px solid rgba(0, 0, 0, 0.06);
  box-shadow: 0 -4px 20px rgba(0, 0, 0, 0.08);
  display: flex;
  gap: 16px;
  justify-content: center;
  max-width: 800px;
  margin: 0 auto;
  z-index: 99;
}

.cancel-btn {
  flex: 1;
  max-width: 200px;
  border-radius: 24px;
  border: 2px solid #f0f2f5;
  background: white;
  color: #666;
  font-weight: 600;
  transition: all 0.3s;
}

.cancel-btn:hover {
  border-color: #ff4757;
  color: #ff4757;
  background: rgba(255, 71, 87, 0.05);
}

.update-btn {
  flex: 2;
  max-width: 300px;
  border-radius: 24px;
  background: linear-gradient(135deg, #52c41a, #73d13d);
  border: none;
  font-weight: 600;
  box-shadow: 0 4px 16px rgba(82, 196, 26, 0.3);
  transition: all 0.3s;
}

.update-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 32px rgba(82, 196, 26, 0.4);
}

.update-btn:disabled {
  opacity: 0.5;
}

/* 移动端优化 */
@media (max-width: 768px) {
  .page-header {
    padding: 12px 16px;
  }
  
  .form-content {
    padding: 16px 12px 120px;
  }
  
  .form-section {
    padding: 20px;
    margin-bottom: 16px;
    border-radius: 16px;
  }
  
  .section-title {
    font-size: 16px;
  }
  
  .category-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 8px;
  }
  
  .category-card {
    padding: 16px 12px;
  }
  
  .image-grid {
    grid-template-columns: repeat(3, 1fr);
    gap: 8px;
  }
  
  .bottom-actions {
    padding: 16px;
    gap: 12px;
  }
  
  .cancel-btn,
  .update-btn {
    max-width: none;
  }
}

@media (max-width: 480px) {
  .form-content {
    padding: 12px 8px 120px;
  }
  
  .category-grid {
    grid-template-columns: 1fr;
  }
  
  .image-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

/* 深色模式适配 */
@media (prefers-color-scheme: dark) {
  .edit-post-page {
    background: linear-gradient(135deg, #1a1a1a 0%, #2d3748 100%);
  }
  
  .page-header {
    background: rgba(42, 42, 42, 0.95);
    border-bottom-color: rgba(255, 255, 255, 0.1);
  }
  
  .page-title {
    color: #e8e8e8;
  }
  
  .form-section {
    background: #2a2a2a;
    border-color: rgba(255, 255, 255, 0.1);
  }
  
  .section-title {
    color: #e8e8e8;
  }
  
  .section-desc {
    color: #999;
  }
  
  .category-card {
    background: #3a3a3a;
    border-color: rgba(255, 255, 255, 0.1);
  }
  
  .setting-card {
    background: #3a3a3a;
    border-color: rgba(255, 255, 255, 0.1);
  }
  
  .bottom-actions {
    background: rgba(42, 42, 42, 0.95);
    border-top-color: rgba(255, 255, 255, 0.1);
  }
}

/* 表单项样式重置 */
:deep(.el-form-item) {
  margin-bottom: 0;
}

:deep(.el-form-item__label) {
  color: #333;
  font-weight: 600;
}

/* 滚动条优化 */
:deep(.el-scrollbar__thumb) {
  background: linear-gradient(135deg, #409eff, #667eea);
  border-radius: 8px;
}
</style> 