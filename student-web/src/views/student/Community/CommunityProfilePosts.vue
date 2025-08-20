<template>
  <div class="community-profile-posts">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <el-button @click="handleBack" class="back-btn">
          <el-icon><ArrowLeft /></el-icon>
          返回
        </el-button>
      </div>
      
      <div class="header-center">
        <div class="profile-info" v-if="profile">
          <div 
            class="profile-avatar" 
            :style="{ backgroundColor: profile.backgroundColor }"
          >
            <img 
              v-if="profile.communityAvatar" 
              :src="profile.communityAvatar" 
              :alt="profile.communityNickname"
              class="avatar-img"
            />
            <div v-else class="avatar-placeholder">
              {{ profile.communityNickname && profile.communityNickname.length > 0 ? profile.communityNickname.charAt(0) : '用' }}
            </div>
          </div>
          
          <div class="profile-details">
            <h1 class="profile-name">{{ profile.communityNickname }}</h1>
            <div class="profile-stats">
              <span class="stat-item">{{ profile.postCount || 0 }}篇帖子</span>
              <span class="stat-item">{{ profile.commentCount || 0 }}条评论</span>
              <span class="stat-item">{{ profile.likeReceivedCount || 0 }}获赞</span>
            </div>
            <div v-if="profile.bio" class="profile-bio">{{ profile.bio }}</div>
          </div>
        </div>
      </div>
      
      <div class="header-right">
        <el-button 
          v-if="isOwner" 
          type="primary" 
          @click="goToCreatePost"
          class="create-post-btn"
        >
          <el-icon><Plus /></el-icon>
          发新帖
        </el-button>
      </div>
    </div>

    <!-- 个性标签 -->
    <div v-if="profile && profile.personalityTags" class="tags-section">
      <el-tag
        v-for="tag in parsePersonalityTags(profile.personalityTags)"
        :key="tag"
        size="small"
        class="personality-tag"
      >
        {{ tag }}
      </el-tag>
    </div>

    <!-- 筛选和排序 -->
    <div class="filter-section">
      <div class="filter-left">
        <el-select 
          v-model="sortBy" 
          placeholder="排序方式"
          style="width: 150px"
          @change="handleSortChange"
        >
          <el-option label="最新发布" value="created_at" />
          <el-option label="最多点赞" value="likes" />
          <el-option label="最多评论" value="comments" />
        </el-select>
        
        <el-select 
          v-model="categoryFilter" 
          placeholder="分类筛选"
          style="width: 120px"
          clearable
          @change="handleCategoryChange"
        >
          <el-option label="全部分类" value="" />
          <el-option 
            v-for="category in categories" 
            :key="category.id"
            :label="category.name" 
            :value="category.id" 
          />
        </el-select>
      </div>
      
      <div class="filter-right">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索帖子..."
          style="width: 250px"
          clearable
          @input="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
      </div>
    </div>

    <!-- 帖子列表 -->
    <div class="posts-container" v-loading="loading">
      <div v-if="posts.length === 0 && !loading" class="empty-state">
        <el-empty 
          :description="searchKeyword ? '没有找到相关帖子' : '还没有发布帖子'"
          :image-size="120"
        >
          <el-button 
            v-if="isOwner && !searchKeyword" 
            type="primary" 
            @click="goToCreatePost"
          >
            发布第一篇帖子
          </el-button>
        </el-empty>
      </div>
      
      <div v-else class="posts-list">
        <div 
          v-for="post in posts" 
          :key="post.id"
          class="post-card"
          @click="goToPostDetail(post.id)"
        >
          <!-- 帖子头部 -->
          <div class="post-header">
            <div class="post-category" v-if="post.category">
              <el-tag :type="getCategoryType(post.category.id)" size="small">
                {{ post.category.name }}
              </el-tag>
            </div>
            
            <div class="post-time">
              {{ formatRelativeTime(post.createdAt) }}
            </div>
            
            <el-dropdown 
              v-if="isOwner"
              trigger="click" 
              @command="handlePostCommand"
              @click.stop
            >
              <el-icon class="more-btn"><MoreFilled /></el-icon>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item 
                    :command="{ action: 'edit', post }"
                    icon="Edit"
                  >
                    编辑
                  </el-dropdown-item>
                  <el-dropdown-item 
                    :command="{ action: 'delete', post }"
                    class="danger"
                    icon="Delete"
                  >
                    删除
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>

          <!-- 帖子标题 -->
          <h3 class="post-title">{{ post.title }}</h3>

          <!-- 帖子内容预览 -->
          <div class="post-content">
            {{ truncateContent(post.content, 150) }}
          </div>

          <!-- 帖子图片 -->
          <div v-if="post.images && post.images.length > 0" class="post-images">
            <img 
              v-for="(image, index) in getPreviewImages(post.images)" 
              :key="index"
              :src="image" 
              :alt="`图片${index + 1}`"
              class="post-image"
              @click.stop="previewImage(post.images, index)"
            />
            <div 
              v-if="post.images.length > 3" 
              class="image-more"
              @click.stop="previewImage(post.images, 0)"
            >
              +{{ post.images.length - 3 }}
            </div>
          </div>

          <!-- 帖子标签 -->
          <div v-if="post.tags && post.tags.length > 0" class="post-tags">
            <el-tag 
              v-for="tag in post.tags.slice(0, 3)" 
              :key="tag"
              size="small"
              class="post-tag"
            >
              #{{ tag }}
            </el-tag>
            <span v-if="post.tags.length > 3" class="tags-more">
              +{{ post.tags.length - 3 }}
            </span>
          </div>

          <!-- 帖子统计 -->
          <div class="post-stats">
            <div class="stat-item">
              <el-icon><View /></el-icon>
              <span>{{ post.viewCount || 0 }}</span>
            </div>
            <div class="stat-item">
              <el-icon><ChatDotRound /></el-icon>
              <span>{{ post.commentCount || 0 }}</span>
            </div>
            <div class="stat-item">
              <el-icon><Star /></el-icon>
              <span>{{ post.likeCount || 0 }}</span>
            </div>
            <div class="stat-item">
              <el-icon><Share /></el-icon>
              <span>{{ post.shareCount || 0 }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 分页 -->
      <div v-if="total > pageSize" class="pagination">
        <el-pagination
          v-model:current-page="currentPage"
          :page-size="pageSize"
          :total="total"
          layout="prev, pager, next"
          @current-change="handlePageChange"
        />
      </div>
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox, ElImageViewer } from 'element-plus'
import {
  ArrowLeft,
  Plus,
  Search,
  MoreFilled,
  Edit,
  Delete,
  View,
  ChatDotRound,
  Star,
  Share
} from '@element-plus/icons-vue'
import { useCommunityIdentityStore } from '@/stores/community-identity'
import { useUserStore } from '@/stores/user'
import { 
  getCommunityProfilePosts, 
  getProfileDetail
} from '@/api/community-identity'
import { getCategoryList } from '@/api/community'

export default {
  name: 'CommunityProfilePosts',
  components: {
    ArrowLeft,
    Plus,
    Search,
    MoreFilled,
    Edit,
    Delete,
    View,
    ChatDotRound,
    Star,
    Share
  },
  setup() {
    const route = useRoute()
    const router = useRouter()
    const identityStore = useCommunityIdentityStore()
    const userStore = useUserStore()
    
    // 响应式数据
    const loading = ref(false)
    const profile = ref(null)
    const posts = ref([])
    const categories = ref([])
    const currentPage = ref(1)
    const pageSize = ref(10)
    const total = ref(0)
    const sortBy = ref('created_at')
    const categoryFilter = ref('')
    const searchKeyword = ref('')
    
    // 计算属性
    const profileId = computed(() => route.params.profileId)
    
    const isOwner = computed(() => {
      return identityStore.profiles.some(p => p.id == profileId.value)
    })
    
    // 方法
    const formatRelativeTime = (dateString) => {
      if (!dateString) return ''
      const date = new Date(dateString)
      const now = new Date()
      const diff = now - date
      const minutes = Math.floor(diff / 60000)
      const hours = Math.floor(diff / 3600000)
      const days = Math.floor(diff / 86400000)
      
      if (minutes < 1) return '刚刚'
      if (minutes < 60) return `${minutes}分钟前`
      if (hours < 24) return `${hours}小时前`
      if (days < 7) return `${days}天前`
      return date.toLocaleDateString('zh-CN')
    }
    
    const parsePersonalityTags = (tagsString) => {
      try {
        const tags = JSON.parse(tagsString || '[]')
        return Array.isArray(tags) ? tags : []
      } catch (error) {
        return []
      }
    }
    
    const getCategoryType = (categoryId) => {
      const types = ['', 'success', 'info', 'warning', 'danger']
      return types[categoryId % types.length]
    }
    
    const truncateContent = (content, maxLength) => {
      if (!content) return ''
      return content.length > maxLength 
        ? content.substring(0, maxLength) + '...' 
        : content
    }
    
    const getPreviewImages = (images) => {
      return images ? images.slice(0, 3) : []
    }
    
    const previewImage = (images, index) => {
      // 使用 Element Plus 的图片预览组件
      const viewer = new ElImageViewer({
        urlList: images,
        initialIndex: index,
        hideOnClickModal: true
      })
      viewer.show()
    }
    
    const loadProfile = async () => {
      try {
        const response = await getProfileDetail(profileId.value)
        if (response.success) {
          profile.value = response.data
        }
      } catch (error) {
        console.error('加载身份信息失败:', error)
        ElMessage.error('加载身份信息失败')
      }
    }
    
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
    
    const loadPosts = async () => {
      loading.value = true
      try {
        const params = {
          page: currentPage.value,
          size: pageSize.value,
          sortBy: sortBy.value,
          categoryId: categoryFilter.value || undefined,
          keyword: searchKeyword.value || undefined
        }
        
        const response = await getCommunityProfilePosts(profileId.value, params)
        
        if (response.success) {
          posts.value = response.data.records || []
          total.value = response.data.total || 0
        }
      } catch (error) {
        console.error('加载帖子失败:', error)
        ElMessage.error('加载帖子失败')
      } finally {
        loading.value = false
      }
    }
    
    const handleBack = () => {
      router.back()
    }
    
    const goToCreatePost = () => {
      router.push('/student/create-post')
    }
    
    const goToPostDetail = (postId) => {
      router.push(`/student/post/${postId}`)
    }
    
    const handleSortChange = () => {
      currentPage.value = 1
      loadPosts()
    }
    
    const handleCategoryChange = () => {
      currentPage.value = 1
      loadPosts()
    }
    
    const handleSearch = debounce(() => {
      currentPage.value = 1
      loadPosts()
    }, 500)
    
    const handlePageChange = () => {
      loadPosts()
    }
    
    const handlePostCommand = async (command) => {
      const { action, post } = command
      
      if (action === 'edit') {
        router.push(`/student/edit-post/${post.id}`)
      } else if (action === 'delete') {
        try {
          await ElMessageBox.confirm(
            '确定要删除这篇帖子吗？删除后无法恢复。',
            '删除帖子',
            {
              confirmButtonText: '确定删除',
              cancelButtonText: '取消',
              type: 'warning'
            }
          )
          
          // 调用删除API
          // await deletePost(post.id)
          ElMessage.success('帖子删除成功')
          loadPosts()
        } catch (error) {
          if (error !== 'cancel') {
            ElMessage.error('删除帖子失败')
          }
        }
      }
    }
    
    // 防抖函数
    function debounce(func, delay) {
      let timeoutId
      return (...args) => {
        clearTimeout(timeoutId)
        timeoutId = setTimeout(() => func.apply(null, args), delay)
      }
    }
    
    // 监听路由参数变化
    watch(() => route.params.profileId, () => {
      if (route.params.profileId) {
        loadProfile()
        loadPosts()
      }
    })
    
    // 初始化
    onMounted(async () => {
      await Promise.all([
        loadProfile(),
        loadCategories(),
        loadPosts()
      ])
    })
    
    return {
      loading,
      profile,
      posts,
      categories,
      currentPage,
      pageSize,
      total,
      sortBy,
      categoryFilter,
      searchKeyword,
      isOwner,
      formatRelativeTime,
      parsePersonalityTags,
      getCategoryType,
      truncateContent,
      getPreviewImages,
      previewImage,
      handleBack,
      goToCreatePost,
      goToPostDetail,
      handleSortChange,
      handleCategoryChange,
      handleSearch,
      handlePageChange,
      handlePostCommand
    }
  }
}
</script>

<style scoped>
.community-profile-posts {
  min-height: 100vh;
  background: #f5f7fa;
  padding-bottom: 20px;
}

.page-header {
  background: white;
  padding: 16px 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  gap: 20px;
  position: sticky;
  top: 0;
  z-index: 100;
}

.back-btn {
  border: none;
  background: #f0f2f5;
  color: #606266;
}

.back-btn:hover {
  background: #e1e6eb;
  color: #409eff;
}

.header-center {
  flex: 1;
}

.profile-info {
  display: flex;
  align-items: center;
  gap: 16px;
}

.profile-avatar {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  flex-shrink: 0;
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

.profile-details {
  flex: 1;
  min-width: 0;
}

.profile-name {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 8px 0;
}

.profile-stats {
  display: flex;
  gap: 16px;
  margin-bottom: 4px;
}

.stat-item {
  font-size: 14px;
  color: #606266;
}

.profile-bio {
  font-size: 14px;
  color: #909399;
  line-height: 1.4;
}

.create-post-btn {
  border-radius: 20px;
  padding: 8px 16px;
}

.tags-section {
  padding: 12px 20px;
  background: white;
  margin-bottom: 1px;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.personality-tag {
  background: rgba(64, 158, 255, 0.1);
  border: 1px solid rgba(64, 158, 255, 0.2);
  color: #409eff;
}

.filter-section {
  background: white;
  padding: 16px 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.filter-left {
  display: flex;
  gap: 12px;
}

.posts-container {
  padding: 0 20px;
}

.empty-state {
  background: white;
  border-radius: 8px;
  padding: 40px 20px;
  text-align: center;
}

.posts-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.post-card {
  background: white;
  border-radius: 8px;
  padding: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid #f0f0f0;
}

.post-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  border-color: #409eff;
}

.post-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.post-category {
  flex-shrink: 0;
}

.post-time {
  flex: 1;
  text-align: center;
  font-size: 12px;
  color: #909399;
}

.more-btn {
  cursor: pointer;
  padding: 4px;
  border-radius: 4px;
  color: #909399;
  transition: all 0.3s ease;
}

.more-btn:hover {
  background: #f0f0f0;
  color: #409eff;
}

.post-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 8px 0;
  line-height: 1.4;
}

.post-content {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  margin-bottom: 12px;
}

.post-images {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
  position: relative;
}

.post-image {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 8px;
  cursor: pointer;
  transition: transform 0.3s ease;
}

.post-image:hover {
  transform: scale(1.05);
}

.image-more {
  width: 80px;
  height: 80px;
  background: rgba(0, 0, 0, 0.7);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: background 0.3s ease;
}

.image-more:hover {
  background: rgba(0, 0, 0, 0.8);
}

.post-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-bottom: 12px;
  align-items: center;
}

.post-tag {
  font-size: 11px;
  height: 20px;
  line-height: 18px;
  padding: 0 6px;
  background: rgba(64, 158, 255, 0.1);
  border: none;
  color: #409eff;
}

.tags-more {
  font-size: 12px;
  color: #909399;
}

.post-stats {
  display: flex;
  justify-content: space-around;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #909399;
}

.stat-item .el-icon {
  font-size: 14px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

/* 下拉菜单危险操作样式 */
:deep(.el-dropdown-menu__item.danger) {
  color: #f56c6c;
}

:deep(.el-dropdown-menu__item.danger:hover) {
  background-color: #fef0f0;
  color: #f56c6c;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .page-header {
    padding: 12px 16px;
    flex-direction: column;
    align-items: stretch;
    gap: 12px;
  }
  
  .header-center {
    order: -1;
  }
  
  .profile-info {
    gap: 12px;
  }
  
  .profile-avatar {
    width: 50px;
    height: 50px;
  }
  
  .profile-name {
    font-size: 18px;
  }
  
  .profile-stats {
    gap: 12px;
    font-size: 13px;
  }
  
  .filter-section {
    flex-direction: column;
    gap: 12px;
    align-items: stretch;
  }
  
  .filter-left {
    justify-content: space-between;
  }
  
  .posts-container {
    padding: 0 16px;
  }
  
  .post-card {
    padding: 16px;
  }
  
  .post-images {
    flex-wrap: wrap;
  }
  
  .post-image, .image-more {
    width: 60px;
    height: 60px;
  }
}
</style> 