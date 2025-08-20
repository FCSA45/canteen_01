<template>
  <div class="post-detail-page">
    <!-- 顶部导航栏 -->
    <div class="page-header">
      <div class="left-action" @click="handleBack">
        <el-icon><ArrowLeft /></el-icon>
      </div>
      <div class="page-title">帖子详情</div>
      <div class="right-action" @click="showMoreActions">
        <el-icon><MoreFilled /></el-icon>
      </div>
    </div>

    <!-- 内容区域 -->
    <div class="content-container" v-loading="loading">
      <el-scrollbar class="detail-scrollbar">
        <div class="post-detail-content">
          <!-- 帖子内容 -->
          <div v-if="post" class="post-section">
            <!-- 置顶/精华标识 -->
            <div class="badges" v-if="post.isTop || post.isEssence">
              <el-tag v-if="post.isTop" type="warning" size="small">
                <el-icon><Top /></el-icon>
                置顶
              </el-tag>
              <el-tag v-if="post.isEssence" type="success" size="small">
                <el-icon><Star /></el-icon>
                精华
              </el-tag>
            </div>

            <!-- 用户信息 -->
            <div class="user-info">
              <el-avatar 
                :src="post.userAvatar" 
                :size="40"
                class="user-avatar"
              >
                {{ post.userName?.charAt(0) }}
              </el-avatar>
              <div class="user-details">
                <div class="user-name">{{ post.userName || '匿名用户' }}</div>
                <div class="post-meta">
                  <span class="post-time">{{ formatTime(post.createdAt) }}</span>
                  <span v-if="post.categoryName" class="category">
                    {{ post.categoryName }}
                  </span>
                  <span v-if="post.location" class="location">
                    <el-icon><Location /></el-icon>
                    {{ post.location }}
                  </span>
                </div>
              </div>
              </div>

            <!-- 帖子标题 -->
            <h1 v-if="post.title" class="post-title">{{ post.title }}</h1>

            <!-- 帖子内容 -->
            <div class="post-content">
              <div class="post-text">{{ post.content }}</div>
            </div>

            <!-- 图片展示 -->
            <div v-if="post.images && post.images.length > 0" class="image-gallery">
              <div class="image-grid" :class="getImageGridClass(post.images.length)">
                <div
                  v-for="(image, index) in post.images"
                  :key="index"
                  class="image-item"
                  @click="previewImage(index)"
                >
                  <el-image
                    :src="image"
                    fit="cover"
                    lazy
                    class="gallery-image"
                    :preview-src-list="post.images"
                    :initial-index="index"
                  />
                </div>
              </div>
            </div>

            <!-- 视频展示 -->
            <div v-if="post.videos && post.videos.length > 0" class="video-container">
              <video 
                :src="post.videos[0]" 
                controls 
                preload="metadata"
                class="post-video"
              />
            </div>

            <!-- 标签 -->
            <div v-if="post.tags && post.tags.length > 0" class="tags-section">
              <el-tag
                v-for="tag in post.tags"
                :key="tag"
                size="small"
                type="info"
                class="post-tag"
              >
                #{{ tag }}
              </el-tag>
            </div>

            <!-- 统计信息 -->
            <div class="stats-section">
              <div class="stat-item">
                <el-icon><View /></el-icon>
                <span>{{ post.viewCount || 0 }}次浏览</span>
              </div>
              <div class="stat-item">
                <el-icon><StarFilled /></el-icon>
                <span>{{ post.likeCount || 0 }}个赞</span>
              </div>
              <div class="stat-item">
                <el-icon><ChatLineRound /></el-icon>
                <span>{{ commentTotal || post.commentCount || 0 }}条评论</span>
              </div>
              <div class="stat-item">
                <el-icon><Star /></el-icon>
                <span>{{ post.collectCount || 0 }}次收藏</span>
              </div>
            </div>

            <!-- 交互按钮 -->
            <div class="action-bar">
              <el-button 
                :type="post.isLiked ? 'danger' : 'default'"
                :icon="StarFilled"
                @click="toggleLike"
                :loading="likeLoading"
                class="action-btn"
              >
                {{ post.isLiked ? '已赞' : '点赞' }}
              </el-button>
              
              <el-button 
                :type="post.isCollected ? 'warning' : 'default'"
                :icon="Star"
                @click="toggleCollect"
                :loading="collectLoading"
                class="action-btn"
              >
                {{ post.isCollected ? '已收藏' : '收藏' }}
              </el-button>
              
              <el-button 
                type="primary"
                :icon="ChatLineRound"
                @click="focusCommentInput"
                class="action-btn"
              >
                评论
              </el-button>
              
              <el-button 
                :icon="Share"
                @click="sharePost"
                class="action-btn"
              >
                分享
              </el-button>
            </div>
          </div>

          <!-- 评论区域 -->
          <div class="comments-section">
            <div class="comments-header">
              <h3>评论 ({{ commentTotal }})</h3>
              <el-select
                v-model="commentSort"
                @change="loadComments(true)"
                size="small"
                class="sort-select"
              >
                <el-option label="最新" value="latest" />
                <el-option label="最热" value="hot" />
              </el-select>
            </div>
            
            <CommentSection
              v-if="post"
              :post-id="post.id"
              :sort="commentSort"
              @comment-added="handleCommentAdded"
              @comment-deleted="handleCommentDeleted"
              ref="commentSectionRef"
            />
          </div>
        </div>
      </el-scrollbar>
    </div>

    <!-- 更多操作菜单 -->
    <el-drawer
      v-model="showActions"
      direction="btt"
      size="auto"
      class="action-drawer"
    >
      <div class="action-menu">
        <div v-if="isOwnPost" class="action-item" @click="editPost">
          <el-icon><Edit /></el-icon>
          <span>编辑帖子</span>
        </div>
        <div v-if="isOwnPost" class="action-item danger" @click="deletePost">
          <el-icon><Delete /></el-icon>
          <span>删除帖子</span>
        </div>
        <div v-if="!isOwnPost" class="action-item danger" @click="reportPost">
          <el-icon><Warning /></el-icon>
          <span>举报帖子</span>
        </div>
        <div class="action-item" @click="copyLink">
          <el-icon><Link /></el-icon>
          <span>复制链接</span>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script>
import { ref, reactive, onMounted, computed, nextTick } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  ArrowLeft, 
  MoreFilled,
  Top, 
  Star, 
  Location, 
  StarFilled, 
  ChatLineRound, 
  View, 
  Share,
  Edit,
  Delete,
  Warning,
  Link
} from '@element-plus/icons-vue'
import CommentSection from './components/CommentSection.vue'
import { 
  getPostDetail, 
  togglePostLike, 
  togglePostCollection,
  deletePost as deletePostApi,
  reportPost as reportPostApi,
  incrementPostView
} from '@/api/community'

export default {
  name: 'PostDetail',
  components: {
    CommentSection,
    ArrowLeft,
    MoreFilled,
    Top,
    Star,
    Location,
    StarFilled,
    ChatLineRound,
    View,
    Share,
    Edit,
    Delete,
    Warning,
    Link
  },
  setup() {
    const router = useRouter()
    const route = useRoute()
    const commentSectionRef = ref(null)
    
    const loading = ref(false)
    const likeLoading = ref(false)
    const collectLoading = ref(false)
    const showActions = ref(false)
    const commentSort = ref('latest')
    const commentTotal = ref(0)
    
    const post = ref(null)
    const currentUser = JSON.parse(localStorage.getItem('user') || '{}')

    // 计算是否为自己的帖子
    const isOwnPost = computed(() => {
      return post.value && post.value.userId === currentUser?.id
    })

    // 格式化时间
    const formatTime = (time) => {
      if (!time) return ''
      
      const now = new Date()
      const postTime = new Date(time)
      const diff = now.getTime() - postTime.getTime()
      
      const minutes = Math.floor(diff / (1000 * 60))
      const hours = Math.floor(diff / (1000 * 60 * 60))
      const days = Math.floor(diff / (1000 * 60 * 60 * 24))
      
      if (minutes < 1) return '刚刚'
      if (minutes < 60) return `${minutes}分钟前`
      if (hours < 24) return `${hours}小时前`
      if (days < 7) return `${days}天前`
      
      return postTime.toLocaleDateString()
    }

    // 获取图片网格样式
    const getImageGridClass = (count) => {
      if (count === 1) return 'single'
      if (count === 2) return 'double'
      if (count === 3) return 'triple'
      if (count === 4) return 'quad'
      return 'grid'
    }

    // 预览图片
    const previewImage = (index) => {
      // Element Plus 图片组件自动处理
    }

    // 加载帖子详情
    const loadPost = async () => {
      const postId = route.params.id
      if (!postId) {
        ElMessage.error('帖子ID不存在')
        router.back()
        return
      }

      loading.value = true
      try {
        // 增加浏览量
        await incrementPostView(postId)
        
        // 获取帖子详情
        const response = await getPostDetail(postId)
        if (response.code === 200) {
          post.value = response.data
          
          // 初始化评论总数
          commentTotal.value = post.value.commentCount || 0
          
          // 解析图片JSON字符串
          if (post.value.images) {
            if (typeof post.value.images === 'string') {
              try {
                post.value.images = JSON.parse(post.value.images)
              } catch (e) {
                console.warn('图片解析失败，尝试分割字符串:', e)
                post.value.images = post.value.images.split(',').filter(img => img.trim())
              }
            }
            // 确保是数组格式
            if (!Array.isArray(post.value.images)) {
              post.value.images = []
            }
          } else {
            post.value.images = []
          }
          
          // 解析标签JSON字符串
          if (post.value.tags) {
            if (typeof post.value.tags === 'string') {
              try {
                post.value.tags = JSON.parse(post.value.tags)
              } catch (e) {
                console.warn('标签解析失败，尝试分割字符串:', e)
                post.value.tags = post.value.tags.split(',').filter(tag => tag.trim())
              }
            }
            // 确保是数组格式
            if (!Array.isArray(post.value.tags)) {
              post.value.tags = []
            }
          } else {
            post.value.tags = []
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

    // 切换点赞
    const toggleLike = async () => {
      if (!post.value) return
      
      likeLoading.value = true
      try {
        const response = await togglePostLike(post.value.id)
        if (response.code === 200) {
          post.value.isLiked = !post.value.isLiked
          post.value.likeCount += post.value.isLiked ? 1 : -1
          ElMessage.success(post.value.isLiked ? '点赞成功' : '取消点赞')
        }
      } catch (error) {
        console.error('点赞操作失败:', error)
        ElMessage.error('操作失败')
      } finally {
        likeLoading.value = false
      }
    }

    // 切换收藏
    const toggleCollect = async () => {
      if (!post.value) return
      
      collectLoading.value = true
      try {
        const response = await togglePostCollection(post.value.id)
        if (response.code === 200) {
          post.value.isCollected = !post.value.isCollected
          post.value.collectCount += post.value.isCollected ? 1 : -1
          ElMessage.success(post.value.isCollected ? '收藏成功' : '取消收藏')
        }
      } catch (error) {
        console.error('收藏操作失败:', error)
        ElMessage.error('操作失败')
      } finally {
        collectLoading.value = false
      }
    }

    // 分享帖子
    const sharePost = () => {
      if (navigator.share) {
        navigator.share({
          title: post.value.title,
          text: post.value.content,
          url: window.location.href
        }).catch(err => {
          console.log('分享失败:', err)
          copyLink()
        })
      } else {
        copyLink()
      }
    }

    // 复制链接
    const copyLink = () => {
      const url = window.location.href
      navigator.clipboard.writeText(url).then(() => {
        ElMessage.success('链接已复制到剪贴板')
        showActions.value = false
      }).catch(() => {
        ElMessage.error('复制失败')
      })
    }

    // 编辑帖子
    const editPost = () => {
      showActions.value = false
      router.push(`/student/edit-post/${post.value.id}`)
    }

    // 删除帖子
    const deletePost = async () => {
      showActions.value = false
      
      try {
        await ElMessageBox.confirm(
          '确定要删除这个帖子吗？删除后无法恢复。',
          '确认删除',
          {
            confirmButtonText: '删除',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )

        const response = await deletePostApi(post.value.id)
        if (response.code === 200) {
          ElMessage.success('删除成功')
          router.back()
        } else {
          ElMessage.error(response.message || '删除失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除帖子失败:', error)
          ElMessage.error('删除失败')
        }
      }
    }

    // 举报帖子
    const reportPost = async () => {
      showActions.value = false
      
      try {
        const { value: reason } = await ElMessageBox.prompt(
          '请说明举报原因',
          '举报帖子',
          {
            confirmButtonText: '提交举报',
            cancelButtonText: '取消',
            inputType: 'textarea',
            inputPlaceholder: '请详细描述举报原因...'
          }
        )

        if (reason?.trim()) {
          const response = await reportPostApi(post.value.id, {
            reason: reason.trim(),
            type: 'inappropriate'
          })
          
          if (response.code === 200) {
            ElMessage.success('举报已提交，我们会尽快处理')
          } else {
            ElMessage.error(response.message || '举报失败')
          }
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('举报失败:', error)
          ElMessage.error('举报失败')
        }
      }
    }

    // 聚焦评论输入框
    const focusCommentInput = () => {
      nextTick(() => {
        commentSectionRef.value?.focusInput()
      })
    }

    // 处理评论添加
    const handleCommentAdded = () => {
      if (post.value) {
        post.value.commentCount = (post.value.commentCount || 0) + 1
        commentTotal.value = post.value.commentCount
      }
    }

    // 处理评论删除
    const handleCommentDeleted = () => {
      if (post.value && post.value.commentCount > 0) {
        post.value.commentCount = Math.max(0, (post.value.commentCount || 1) - 1)
        commentTotal.value = post.value.commentCount
      }
    }

    // 显示更多操作
    const showMoreActions = () => {
      showActions.value = true
    }

    // 返回
    const handleBack = () => {
      router.back()
    }

    // 组件挂载时加载数据
    onMounted(() => {
      loadPost()
    })

    return {
      loading,
      likeLoading,
      collectLoading,
      showActions,
      commentSort,
      commentTotal,
      post,
      isOwnPost,
      commentSectionRef,
      formatTime,
      getImageGridClass,
      previewImage,
      toggleLike,
      toggleCollect,
      sharePost,
      copyLink,
      editPost,
      deletePost,
      reportPost,
      focusCommentInput,
      handleCommentAdded,
      handleCommentDeleted,
      showMoreActions,
      handleBack,
      StarFilled,
      Star,
      ChatLineRound,
      Share
    }
  }
}
</script>

<style scoped>
.post-detail-page {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  position: relative;
}

.post-detail-page::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: radial-gradient(circle at 30% 70%, rgba(64, 158, 255, 0.1), transparent 50%),
              radial-gradient(circle at 70% 30%, rgba(82, 196, 26, 0.08), transparent 50%);
  pointer-events: none;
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
  padding: 10px;
  border-radius: 12px;
  transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
  background: #f8f9fa;
  color: #666;
}

.left-action:hover, .right-action:hover {
  background: rgba(64, 158, 255, 0.1);
  color: #409eff;
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(64, 158, 255, 0.2);
}

.page-title {
  font-size: 18px;
  font-weight: 700;
  color: #1a1a1a;
}

.content-container {
  flex: 1;
  overflow: hidden;
  position: relative;
  z-index: 1;
}

.detail-scrollbar {
  height: 100%;
}

.post-detail-content {
  padding: 0 20px 20px;
}

.post-section {
  background: white;
  border-radius: 16px;
  padding: 24px;
  margin-top: 20px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  border: 1px solid rgba(0, 0, 0, 0.06);
  position: relative;
  overflow: hidden;
  animation: slideInUp 0.6s cubic-bezier(0.25, 0.8, 0.25, 1);
}

.post-section::before {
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

.badges {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
}

.badges .el-tag {
  border: none;
  background: linear-gradient(135deg, #fff5f5, #ffe7e7);
  color: #ff4757;
  font-weight: 600;
  padding: 6px 12px;
  border-radius: 16px;
  border-left: 3px solid #ff4757;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
  padding: 16px 0;
}

.user-avatar {
  border: 2px solid rgba(64, 158, 255, 0.2);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

.user-avatar:hover {
  transform: scale(1.05);
  box-shadow: 0 6px 24px rgba(64, 158, 255, 0.2);
  border-color: #409eff;
}

.user-details {
  flex: 1;
  min-width: 0;
}

.user-name {
  font-weight: 700;
  color: #2d3748;
  font-size: 16px;
  margin-bottom: 4px;
}

.post-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 14px;
  color: #718096;
}

.category {
  background: rgba(64, 158, 255, 0.1);
  color: #409eff;
  padding: 4px 12px;
  border-radius: 16px;
  font-size: 12px;
  font-weight: 600;
  border: 1px solid rgba(64, 158, 255, 0.2);
}

.location {
  display: flex;
  align-items: center;
  gap: 4px;
  background: rgba(82, 196, 26, 0.1);
  color: #52c41a;
  padding: 4px 8px;
  border-radius: 12px;
}

.post-title {
  font-size: 24px;
  font-weight: 800;
  color: #2d3748;
  margin: 0 0 20px 0;
  line-height: 1.4;
  background: linear-gradient(135deg, #2d3748, #4a5568);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.post-content {
  margin-bottom: 24px;
}

.post-text {
  color: #4a5568;
  line-height: 1.8;
  font-size: 16px;
  white-space: pre-wrap;
  letter-spacing: 0.3px;
}

.image-gallery {
  margin-bottom: 24px;
}

.image-grid {
  display: grid;
  gap: 12px;
  border-radius: 20px;
  overflow: hidden;
}

.image-grid.single {
  grid-template-columns: 1fr;
}

.image-grid.double {
  grid-template-columns: 1fr 1fr;
}

.image-grid.triple {
  grid-template-columns: 2fr 1fr 1fr;
}

.image-grid.triple .image-item:first-child {
  grid-row: span 2;
}

.image-grid.quad {
  grid-template-columns: 1fr 1fr;
}

.image-grid.grid {
  grid-template-columns: repeat(3, 1fr);
}

.image-item {
  aspect-ratio: 1;
  overflow: hidden;
  border-radius: 16px;
  cursor: pointer;
  position: relative;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.image-grid.single .image-item {
  aspect-ratio: 16/9;
  max-height: 300px;
}

.image-grid.double .image-item {
  max-height: 200px;
}

.image-grid.triple .image-item,
.image-grid.quad .image-item,
.image-grid.grid .image-item {
  max-height: 150px;
}

.image-item:hover {
  transform: scale(1.02);
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.15);
}

.gallery-image {
  width: 100%;
  height: 100%;
  transition: transform 0.5s cubic-bezier(0.4, 0, 0.2, 1);
}

.image-item:hover .gallery-image {
  transform: scale(1.1);
}

.video-container {
  margin-bottom: 24px;
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.1);
}

.post-video {
  width: 100%;
  max-height: 400px;
}

.tags-section {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 24px;
}

.post-tag {
  font-size: 13px;
  border: none;
  background: rgba(64, 158, 255, 0.1);
  color: #409eff;
  padding: 6px 12px;
  border-radius: 16px;
  font-weight: 600;
  transition: all 0.3s ease;
  cursor: pointer;
  border: 1px solid rgba(64, 158, 255, 0.2);
}

.post-tag:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
  background: rgba(64, 158, 255, 0.2);
}

.stats-section {
  display: flex;
  justify-content: space-around;
  padding: 20px 0;
  background: #f8f9fa;
  border-radius: 12px;
  margin-bottom: 24px;
  border: 1px solid rgba(0, 0, 0, 0.06);
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #4a5568;
  font-weight: 600;
}

.stat-item .el-icon {
  font-size: 20px;
  color: #409eff;
}

.action-bar {
  display: flex;
  gap: 12px;
}

.action-btn {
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

.action-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.15);
}

.action-btn.el-button--danger {
  background: linear-gradient(135deg, #ff4757, #ff6b6b);
  color: white;
}

.action-btn.el-button--warning {
  background: linear-gradient(135deg, #ffa726, #ffb74d);
  color: white;
}

.action-btn.el-button--primary {
  background: linear-gradient(135deg, #409eff, #667eea);
  color: white;
}

.action-btn.el-button--default {
  background: white;
  color: #409eff;
  border: 1px solid rgba(64, 158, 255, 0.3);
}

.action-btn.el-button--default:hover {
  background: rgba(64, 158, 255, 0.1);
  border-color: #409eff;
}

.comments-section {
  background: white;
  border-radius: 16px;
  padding: 24px;
  margin-top: 20px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  border: 1px solid rgba(0, 0, 0, 0.06);
  animation: slideInUp 0.6s cubic-bezier(0.25, 0.8, 0.25, 1) 0.2s both;
}

.comments-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid rgba(0, 0, 0, 0.06);
}

.comments-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 700;
  color: #1a1a1a;
}

.sort-select {
  width: 100px;
}

.sort-select :deep(.el-input__wrapper) {
  background: #f8f9fa;
  border: 1px solid rgba(0, 0, 0, 0.06);
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.sort-select :deep(.el-input__wrapper:hover) {
  border-color: #409eff;
  box-shadow: 0 4px 16px rgba(64, 158, 255, 0.2);
}

.action-drawer :deep(.el-drawer__body) {
  padding: 0;
  background: rgba(255, 255, 255, 0.98);
  backdrop-filter: blur(10px);
}

.action-menu {
  padding: 20px 0;
}

.action-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 24px;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
}

.action-item::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 3px;
  background: #409eff;
  transform: scaleY(0);
  transition: transform 0.3s ease;
}

.action-item:hover {
  background: rgba(64, 158, 255, 0.1);
  transform: translateX(8px);
}

.action-item:hover::before {
  transform: scaleY(1);
}

.action-item.danger {
  color: #ff4757;
}

.action-item.danger:hover {
  background: rgba(255, 71, 87, 0.1);
}

.action-item.danger::before {
  background: #ff4757;
}

/* 移动端适配 */
@media (max-width: 768px) {
  .post-detail-content {
    padding: 0 16px 16px;
  }
  
  .post-section {
    padding: 20px;
    margin-top: 16px;
    border-radius: 16px;
  }
  
  .post-title {
    font-size: 20px;
  }
  
  .post-text {
    font-size: 14px;
  }
  
  .comments-section {
    padding: 20px;
    margin-top: 16px;
    border-radius: 16px;
  }
  
  .action-bar {
    gap: 8px;
  }
  
  .action-btn {
    height: 40px;
    font-size: 13px;
    border-radius: 16px;
  }
  
  .page-header {
    padding: 12px 16px;
  }
  
  .left-action, .right-action {
    padding: 8px;
  }
  
  .user-info {
    gap: 12px;
  }
  
  .stats-section {
    padding: 16px 0;
  }
  
  .stat-item {
    font-size: 12px;
  }
  
  .stat-item .el-icon {
    font-size: 18px;
  }
}

/* 深色模式适配 */
@media (prefers-color-scheme: dark) {
  .post-detail-page {
    background: linear-gradient(135deg, #2d3748 0%, #4a5568 100%);
  }
  
  .page-header {
    background: rgba(45, 55, 72, 0.95);
  }
  
  .post-section,
  .comments-section {
    background: rgba(45, 55, 72, 0.9);
    border-color: rgba(226, 232, 240, 0.1);
  }
  
  .page-title,
  .comments-header h3,
  .post-title,
  .user-name {
    color: #e2e8f0;
  }
  
  .post-text {
    color: #a0aec0;
  }
  
  .left-action, .right-action {
    background: rgba(74, 85, 104, 0.8);
    color: #e2e8f0;
  }
  
  .left-action:hover, .right-action:hover {
    background: rgba(64, 158, 255, 0.2);
    color: #90cdf4;
  }
}
</style> 