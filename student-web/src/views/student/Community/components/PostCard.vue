<template>
  <div class="post-card" @click="handleClick">
    <!-- 置顶标识 -->
    <div v-if="isTop" class="top-badge">
      <el-icon><Top /></el-icon>
      <span>置顶</span>
    </div>

    <!-- 精华标识 -->
    <div v-if="post.isEssence" class="essence-badge">
      <el-icon><Star /></el-icon>
      <span>精华</span>
    </div>

    <!-- 用户信息 -->
    <div class="user-info">
      <el-avatar 
        :src="post.userAvatar" 
        :size="36"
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

    <!-- 帖子内容 -->
    <div class="post-content">
      <h3 v-if="post.title" class="post-title">{{ post.title }}</h3>
      <div class="post-text" :class="{ expanded: showFullContent }">
        {{ post.content }}
      </div>
      <div 
        v-if="post.content && post.content.length > 200" 
        class="expand-btn"
        @click.stop="toggleContent"
      >
        {{ showFullContent ? '收起' : '展开' }}
      </div>
    </div>

    <!-- 图片网格 -->
    <div v-if="parsedImages && parsedImages.length > 0" class="image-grid">
      <div 
        v-for="(image, index) in displayImages" 
        :key="index"
        class="image-item"
        :class="getImageClass(parsedImages.length)"
        @click.stop="previewImage(index)"
      >
        <el-image
          :src="image"
          fit="cover"
          lazy
          class="post-image"
          :preview-src-list="parsedImages"
          :initial-index="index"
          @error="handleImageError"
        />
        <!-- 更多图片遮罩 -->
        <div 
          v-if="index === 8 && parsedImages.length > 9" 
          class="more-images-overlay"
        >
          +{{ parsedImages.length - 9 }}
        </div>
      </div>
    </div>

    <!-- 视频 -->
    <div v-if="post.videos && post.videos.length > 0" class="video-container">
      <video 
        :src="post.videos[0]" 
        controls 
        preload="metadata"
        class="post-video"
        @click.stop
      />
    </div>

    <!-- 标签 -->
    <div v-if="parsedTags && parsedTags.length > 0" class="tags-container">
      <el-tag
        v-for="tag in parsedTags"
        :key="tag"
        size="small"
        type="info"
        effect="light"
        class="post-tag"
      >
        #{{ tag }}
      </el-tag>
    </div>

    <!-- 交互按钮 -->
    <div class="action-bar">
      <div class="action-left">
        <button 
          class="action-btn like-btn"
          :class="{ active: post.isLiked }"
          @click.stop="handleLike"
        >
          <el-icon><StarFilled /></el-icon>
          <span>{{ post.likeCount || 0 }}</span>
        </button>
        
        <button 
          class="action-btn comment-btn"
          @click.stop="handleComment"
        >
          <el-icon><ChatLineRound /></el-icon>
          <span>{{ post.commentCount || 0 }}</span>
        </button>
        
        <button 
          class="action-btn view-btn"
        >
          <el-icon><View /></el-icon>
          <span>{{ post.viewCount || 0 }}</span>
        </button>
      </div>
      
      <div class="action-right">
        <button 
          class="action-btn collect-btn"
          :class="{ active: post.isCollected }"
          @click.stop="handleCollect"
        >
          <el-icon><Star /></el-icon>
        </button>
        
        <button 
          class="action-btn share-btn"
          @click.stop="handleShare"
        >
          <el-icon><Share /></el-icon>
        </button>
      </div>
    </div>

    <!-- 评论预览 -->
    <div v-if="recentComments.length > 0" class="comments-preview">
      <div class="preview-header">
        <span class="preview-title">热门评论</span>
        <span class="view-all" @click.stop="handleComment">查看全部 {{ post.commentCount || 0 }} 条</span>
      </div>
      
      <div class="preview-comments">
        <div 
          v-for="comment in recentComments" 
          :key="comment.id"
          class="preview-comment"
        >
          <el-avatar 
            :src="comment.userAvatar" 
            :size="24"
            class="comment-avatar"
          >
            {{ comment.userName?.charAt(0) }}
          </el-avatar>
          
          <div class="comment-content">
            <span class="comment-user">{{ comment.userName || '匿名用户' }}</span>
            <span class="comment-text">{{ comment.content }}</span>
          </div>
          
          <div class="comment-meta">
            <span class="comment-time">{{ formatTime(comment.createdAt) }}</span>
            <div v-if="comment.likeCount > 0" class="comment-likes">
              <el-icon><StarFilled /></el-icon>
              <span>{{ comment.likeCount }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { 
  Top, 
  Star, 
  Location, 
  StarFilled, 
  ChatLineRound, 
  View, 
  Share 
} from '@element-plus/icons-vue'
import { getCommentList } from '@/api/community'

export default {
  name: 'PostCard',
  components: {
    Top,
    Star,
    Location,
    StarFilled,
    ChatLineRound,
    View,
    Share
  },
  props: {
    post: {
      type: Object,
      required: true
    },
    isTop: {
      type: Boolean,
      default: false
    }
  },
  emits: ['like', 'collect', 'comment', 'click'],
  setup(props, { emit }) {
    const showFullContent = ref(false)
    const recentComments = ref([])

    // 加载最近评论
    const loadRecentComments = async () => {
      if (!props.post.id || (props.post.commentCount || 0) === 0) {
        recentComments.value = []
        return
      }

      try {
        const response = await getCommentList(props.post.id, {
          current: 1,
          size: 2,
          orderBy: 'hot'
        })
        
        if (response.code === 200) {
          recentComments.value = response.data.records || []
        }
      } catch (error) {
        console.error('加载评论预览失败:', error)
      }
    }

    // 解析标签
    const parsedTags = computed(() => {
      if (!props.post.tags) return []
      
      // 如果是字符串，尝试解析JSON
      if (typeof props.post.tags === 'string') {
        try {
          return JSON.parse(props.post.tags)
        } catch (e) {
          console.warn('标签解析失败:', e)
          return []
        }
      }
      
      // 如果已经是数组，直接返回
      if (Array.isArray(props.post.tags)) {
        return props.post.tags
      }
      
      return []
    })

    // 解析图片
    const parsedImages = computed(() => {
      if (!props.post.images) return []
      
      // 如果是字符串，尝试解析JSON
      if (typeof props.post.images === 'string') {
        try {
          return JSON.parse(props.post.images)
        } catch (e) {
          console.warn('图片解析失败:', e)
          return []
        }
      }
      
      // 如果已经是数组，直接返回
      if (Array.isArray(props.post.images)) {
        return props.post.images
      }
      
      return []
    })

    // 计算显示的图片列表（最多显示9张）
    const displayImages = computed(() => {
      if (!parsedImages.value) return []
      return parsedImages.value.slice(0, 9)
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

    // 获取图片网格样式类
    const getImageClass = (count) => {
      if (count === 1) return 'single'
      if (count === 2) return 'double'
      if (count === 3) return 'triple'
      if (count === 4) return 'quad'
      return 'grid'
    }

    // 处理图片加载错误
    const handleImageError = (e) => {
      console.warn('图片加载失败:', e.target.src)
      // 可以设置默认图片
      e.target.src = '/default-image.png'
    }

    // 切换内容展开状态
    const toggleContent = () => {
      showFullContent.value = !showFullContent.value
    }

    // 预览图片
    const previewImage = (index) => {
      // Element Plus 的图片组件会自动处理预览
    }

    // 处理点赞
    const handleLike = () => {
      emit('like', props.post)
    }

    // 处理收藏
    const handleCollect = () => {
      emit('collect', props.post)
    }

    // 处理评论
    const handleComment = () => {
      emit('comment', props.post)
    }

    // 处理分享
    const handleShare = () => {
      if (navigator.share) {
        navigator.share({
          title: props.post.title,
          text: props.post.content,
          url: window.location.href
        }).catch(err => {
          console.log('分享失败:', err)
          copyToClipboard()
        })
      } else {
        copyToClipboard()
      }
    }

    // 复制链接到剪贴板
    const copyToClipboard = () => {
      const url = `${window.location.origin}/student/post/${props.post.id}`
      navigator.clipboard.writeText(url).then(() => {
        ElMessage.success('链接已复制到剪贴板')
      }).catch(() => {
        ElMessage.error('复制失败')
      })
    }

    // 处理卡片点击
    const handleClick = () => {
      emit('click', props.post)
    }

    // 组件挂载时加载评论预览
    onMounted(() => {
      if (props.post.commentCount > 0) {
        loadRecentComments()
      }
    })

    return {
      showFullContent,
      parsedTags,
      parsedImages,
      displayImages,
      recentComments,
      formatTime,
      getImageClass,
      handleImageError,
      toggleContent,
      previewImage,
      handleLike,
      handleCollect,
      handleComment,
      handleShare,
      handleClick,
      loadRecentComments
    }
  }
}
</script>

<style scoped>
.post-card {
  background: white;
  border-radius: 16px;
  padding: 16px;
  margin-bottom: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
  position: relative;
  border: 1px solid rgba(0, 0, 0, 0.04);
}

.post-card:hover {
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
  transform: translateY(-4px);
  border-color: rgba(64, 158, 255, 0.2);
}

.top-badge, .essence-badge {
  position: absolute;
  top: 12px;
  right: 12px;
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 6px 10px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.top-badge {
  background: linear-gradient(135deg, #ff6b6b, #feca57);
  color: white;
}

.essence-badge {
  background: linear-gradient(135deg, #feca57, #ff9ff3);
  color: white;
  top: 12px;
  right: 90px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.user-avatar {
  flex-shrink: 0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.user-details {
  flex: 1;
  min-width: 0;
}

.user-name {
  font-weight: 600;
  color: #1a1a1a;
  font-size: 15px;
  margin-bottom: 2px;
}

.post-meta {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 12px;
  color: #8a8a8a;
  flex-wrap: wrap;
}

.category {
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: white;
  padding: 3px 8px;
  border-radius: 12px;
  font-size: 11px;
  font-weight: 500;
}

.location {
  display: flex;
  align-items: center;
  gap: 3px;
  color: #409eff;
}

.post-content {
  margin-bottom: 16px;
}

.post-title {
  font-size: 17px;
  font-weight: 600;
  color: #1a1a1a;
  margin: 0 0 10px 0;
  line-height: 1.5;
  letter-spacing: 0.3px;
}

.post-text {
  color: #4a4a4a;
  line-height: 1.7;
  font-size: 14px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 4;
  -webkit-box-orient: vertical;
  word-break: break-word;
}

.post-text.expanded {
  -webkit-line-clamp: unset;
  display: block;
}

.expand-btn {
  color: #409eff;
  font-size: 13px;
  cursor: pointer;
  margin-top: 8px;
  user-select: none;
  font-weight: 500;
  padding: 4px 8px;
  border-radius: 8px;
  display: inline-block;
  transition: all 0.2s;
}

.expand-btn:hover {
  background: rgba(64, 158, 255, 0.1);
  transform: translateX(2px);
}

.image-grid {
  display: grid;
  gap: 6px;
  margin-bottom: 16px;
  border-radius: 12px;
  overflow: hidden;
}

.image-grid.single {
  grid-template-columns: 1fr;
  max-width: 400px;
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
  grid-template-rows: 1fr 1fr;
}

.image-grid.grid {
  grid-template-columns: repeat(3, 1fr);
}

.image-item {
  position: relative;
  aspect-ratio: 1;
  overflow: hidden;
  border-radius: 8px;
  cursor: pointer;
  transition: transform 0.2s;
}

.image-item:hover {
  transform: scale(1.02);
}

.image-grid.single .image-item {
  aspect-ratio: 16/10;
  max-height: 180px;
}

.image-grid.double .image-item {
  max-height: 120px;
}

.image-grid.triple .image-item,
.image-grid.quad .image-item,
.image-grid.grid .image-item {
  max-height: 100px;
}

.post-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: filter 0.2s;
}

.image-item:hover .post-image {
  filter: brightness(1.1);
}

.more-images-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.7);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 20px;
  font-weight: bold;
  backdrop-filter: blur(2px);
}

.video-container {
  margin-bottom: 16px;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

.post-video {
  width: 100%;
  max-height: 300px;
  object-fit: cover;
}

.tags-container {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 16px;
}

.post-tag {
  font-size: 12px;
  border: none;
  background: linear-gradient(135deg, #f1f3f4, #e8eaed);
  color: #409eff;
  border-radius: 16px;
  padding: 4px 12px;
  font-weight: 500;
  transition: all 0.2s;
  cursor: pointer;
}

.post-tag:hover {
  background: linear-gradient(135deg, #409eff, #667eea);
  color: white;
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.3);
}

.action-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 16px;
  border-top: 1px solid #f0f2f5;
}

.action-left, .action-right {
  display: flex;
  gap: 20px;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 12px;
  border: none;
  background: none;
  color: #8a8a8a;
  font-size: 13px;
  cursor: pointer;
  border-radius: 12px;
  transition: all 0.2s;
  font-weight: 500;
}

.action-btn:hover {
  background: rgba(64, 158, 255, 0.08);
  color: #409eff;
  transform: translateY(-1px);
}

.action-btn.active {
  color: #409eff;
  background: rgba(64, 158, 255, 0.1);
}

.like-btn.active {
  color: #ff4757;
  background: rgba(255, 71, 87, 0.1);
}

.collect-btn.active {
  color: #ffa502;
  background: rgba(255, 165, 2, 0.1);
}

/* 移动端优化 */
@media (max-width: 768px) {
  .post-card {
    padding: 14px;
    margin-bottom: 10px;
    border-radius: 12px;
  }
  
  .user-info {
    gap: 10px;
    margin-bottom: 12px;
  }
  
  .user-avatar {
    width: 32px !important;
    height: 32px !important;
  }
  
  .user-name {
    font-size: 14px;
  }
  
  .post-meta {
    gap: 8px;
    font-size: 11px;
  }
  
  .post-title {
    font-size: 16px;
    margin-bottom: 8px;
  }
  
  .post-text {
    font-size: 13px;
    line-height: 1.6;
    -webkit-line-clamp: 3;
  }
  
  .image-grid {
    gap: 4px;
    margin-bottom: 12px;
  }
  
  .image-grid.single {
    max-width: 100%;
  }
  
  .image-grid.single .image-item {
    max-height: 200px;
  }
  
  .tags-container {
    gap: 6px;
    margin-bottom: 12px;
  }
  
  .post-tag {
    font-size: 11px;
    padding: 3px 10px;
  }
  
  .action-left, .action-right {
    gap: 16px;
  }
  
  .action-btn {
    font-size: 12px;
    padding: 6px 8px;
    gap: 4px;
  }
  
  .top-badge, .essence-badge {
    font-size: 11px;
    padding: 4px 8px;
  }
  
  .essence-badge {
    right: 75px;
  }
}

@media (max-width: 480px) {
  .post-card {
    padding: 12px;
    margin-bottom: 8px;
  }
  
  .action-left, .action-right {
    gap: 12px;
  }
  
  .action-btn {
    padding: 4px 6px;
  }
  
  .post-tag {
    font-size: 10px;
    padding: 2px 8px;
  }
  
  .image-grid.single .image-item {
    max-height: 180px;
  }
}

/* 深色模式适配 */
@media (prefers-color-scheme: dark) {
  .post-card {
    background: #2a2a2a;
    border-color: rgba(255, 255, 255, 0.1);
  }
  
  .user-name {
    color: #e8e8e8;
  }
  
  .post-title {
    color: #f0f0f0;
  }
  
  .post-text {
    color: #c0c0c0;
  }
  
  .action-bar {
    border-top-color: #404040;
  }
}

/* 评论预览样式 */
.comments-preview {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #f0f2f5;
}

.preview-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.preview-title {
  font-size: 13px;
  font-weight: 600;
  color: #666;
}

.view-all {
  font-size: 12px;
  color: #409eff;
  cursor: pointer;
  transition: color 0.2s;
}

.view-all:hover {
  color: #347ec4;
}

.preview-comments {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.preview-comment {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 6px 8px;
  background: #f8f9fa;
  border-radius: 8px;
  transition: background 0.2s;
}

.preview-comment:hover {
  background: #f0f2f5;
}

.comment-avatar {
  flex-shrink: 0;
  margin-top: 2px;
}

.comment-content {
  flex: 1;
  min-width: 0;
}

.comment-user {
  font-size: 12px;
  font-weight: 600;
  color: #666;
  margin-right: 6px;
}

.comment-text {
  font-size: 12px;
  color: #333;
  line-height: 1.4;
  word-break: break-word;
}

.comment-meta {
  display: flex;
  align-items: center;
  gap: 6px;
  flex-shrink: 0;
  margin-left: auto;
}

.comment-time {
  font-size: 11px;
  color: #999;
}

.comment-likes {
  display: flex;
  align-items: center;
  gap: 2px;
  font-size: 11px;
  color: #ff4757;
}
</style> 