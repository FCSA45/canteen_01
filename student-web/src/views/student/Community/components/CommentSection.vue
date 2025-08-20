<template>
  <div class="comment-section">
    <!-- 评论输入框 -->
    <div class="comment-input-section">
      <div class="input-container">
        <el-avatar 
          :src="currentUser.avatar" 
          :size="32"
          class="user-avatar"
        >
          {{ currentUser.name?.charAt(0) }}
        </el-avatar>
        
        <div class="input-wrapper">
          <el-input
            ref="commentInputRef"
            v-model="commentText"
            type="textarea"
            :rows="replyTo ? 2 : 3"
            :placeholder="replyTo ? `回复 @${replyTo.userName}：` : '写下你的评论...'"
            maxlength="500"
            show-word-limit
            resize="none"
            @keydown.ctrl.enter="submitComment"
            @keydown.meta.enter="submitComment"
          />
          
          <div class="input-actions">
            <div class="left-actions">
              <el-button 
                v-if="replyTo"
                size="small"
                @click="cancelReply"
              >
                取消回复
              </el-button>
            </div>
            
            <div class="right-actions">
              <el-button 
                type="primary" 
                size="small"
                :disabled="!commentText.trim()"
                :loading="submitting"
                @click="submitComment"
              >
                {{ replyTo ? '回复' : '评论' }}
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 评论列表 -->
    <div class="comments-list" v-loading="loading">
      <div 
        v-for="comment in comments" 
        :key="comment.id"
        class="comment-item"
      >
        <!-- 主评论 -->
        <div class="comment-content">
          <el-avatar 
            :src="comment.userAvatar" 
            :size="36"
            class="comment-avatar"
          >
            {{ comment.userName?.charAt(0) }}
          </el-avatar>
          
          <div class="comment-body">
            <div class="comment-header">
              <span class="comment-user">{{ comment.userName || '匿名用户' }}</span>
              <span class="comment-time">{{ formatTime(comment.createdAt) }}</span>
            </div>
            
            <div class="comment-text">
              <span v-if="comment.replyToUserName" class="reply-mention">
                @{{ comment.replyToUserName }}
              </span>
              {{ comment.content }}
            </div>
            
            <div class="comment-actions">
              <button 
                class="action-btn like-btn"
                :class="{ active: comment.isLiked }"
                @click="toggleCommentLike(comment)"
              >
                <el-icon><StarFilled /></el-icon>
                <span v-if="comment.likeCount > 0">{{ comment.likeCount }}</span>
              </button>
              
              <button 
                class="action-btn reply-btn"
                @click="startReply(comment)"
              >
                <el-icon><ChatLineRound /></el-icon>
                <span>回复</span>
              </button>
              
              <button 
                v-if="comment.userId === currentUser.id"
                class="action-btn delete-btn"
                @click="deleteComment(comment)"
              >
                <el-icon><Delete /></el-icon>
                <span>删除</span>
              </button>
              
              <button 
                v-else
                class="action-btn report-btn"
                @click="reportComment(comment)"
              >
                <el-icon><Warning /></el-icon>
                <span>举报</span>
              </button>
            </div>
          </div>
        </div>

        <!-- 子评论 -->
        <div v-if="comment.children && comment.children.length > 0" class="sub-comments">
          <div 
            v-for="subComment in comment.children" 
            :key="subComment.id"
            class="sub-comment-item"
          >
            <el-avatar 
              :src="subComment.userAvatar" 
              :size="28"
              class="sub-comment-avatar"
            >
              {{ subComment.userName?.charAt(0) }}
            </el-avatar>
            
            <div class="sub-comment-body">
              <div class="sub-comment-header">
                <span class="sub-comment-user">{{ subComment.userName || '匿名用户' }}</span>
                <span class="sub-comment-time">{{ formatTime(subComment.createdAt) }}</span>
              </div>
              
              <div class="sub-comment-text">
                <span v-if="subComment.replyToUserName" class="reply-mention">
                  @{{ subComment.replyToUserName }}
                </span>
                {{ subComment.content }}
              </div>
              
              <div class="sub-comment-actions">
                <button 
                  class="action-btn like-btn"
                  :class="{ active: subComment.isLiked }"
                  @click="toggleCommentLike(subComment)"
                >
                  <el-icon><StarFilled /></el-icon>
                  <span v-if="subComment.likeCount > 0">{{ subComment.likeCount }}</span>
                </button>
                
                <button 
                  class="action-btn reply-btn"
                  @click="startReply(subComment, comment)"
                >
                  <el-icon><ChatLineRound /></el-icon>
                  <span>回复</span>
                </button>
                
                <button 
                  v-if="subComment.userId === currentUser.id"
                  class="action-btn delete-btn"
                  @click="deleteComment(subComment)"
                >
                  <el-icon><Delete /></el-icon>
                  <span>删除</span>
                </button>
              </div>
            </div>
          </div>
        </div>

        <!-- 加载更多子评论 -->
        <div 
          v-if="comment.childrenCount > (comment.children?.length || 0)"
          class="load-more-replies"
          @click="loadMoreReplies(comment)"
        >
          <el-button text type="primary" size="small">
            查看更多回复 ({{ comment.childrenCount - (comment.children?.length || 0) }})
          </el-button>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="!loading && comments.length === 0" class="empty-comments">
        <el-empty description="暂无评论" :image-size="80">
          <p>成为第一个评论的人吧！</p>
        </el-empty>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, reactive, onMounted, watch, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  StarFilled, 
  ChatLineRound, 
  Delete, 
  Warning 
} from '@element-plus/icons-vue'
import {
  getCommentTree,
  createComment,
  deleteComment as deleteCommentApi,
  getChildComments,
  toggleCommentLike as toggleCommentLikeApi,
  reportComment as reportCommentApi
} from '@/api/community'
import { useCommunityIdentityStore } from '@/stores/community-identity'

export default {
  name: 'CommentSection',
  components: {
    StarFilled,
    ChatLineRound,
    Delete,
    Warning
  },
  props: {
    postId: {
      type: [String, Number],
      required: true
    },
    sort: {
      type: String,
      default: 'latest'
    }
  },
  emits: ['comment-added', 'comment-deleted'],
  setup(props, { emit, expose }) {
    const commentInputRef = ref(null)
    const identityStore = useCommunityIdentityStore()
    
    const loading = ref(false)
    const submitting = ref(false)
    
    const commentText = ref('')
    const comments = ref([])
    const replyTo = ref(null)
    const parentComment = ref(null)
    
    const currentUser = JSON.parse(localStorage.getItem('user') || '{}')

    // 格式化时间
    const formatTime = (time) => {
      if (!time) return ''
      
      const now = new Date()
      const commentTime = new Date(time)
      const diff = now.getTime() - commentTime.getTime()
      
      const minutes = Math.floor(diff / (1000 * 60))
      const hours = Math.floor(diff / (1000 * 60 * 60))
      const days = Math.floor(diff / (1000 * 60 * 60 * 24))
      
      if (minutes < 1) return '刚刚'
      if (minutes < 60) return `${minutes}分钟前`
      if (hours < 24) return `${hours}小时前`
      if (days < 7) return `${days}天前`
      
      return commentTime.toLocaleDateString()
    }

    // 加载评论列表
    const loadComments = async (refresh = false) => {
      if (loading.value) return
      
      loading.value = true
      
      try {
        const response = await getCommentTree(props.postId)
        
        if (response.code === 200) {
          comments.value = response.data || []
        }
      } catch (error) {
        console.error('加载评论失败:', error)
        ElMessage.error('加载评论失败')
      } finally {
        loading.value = false
      }
    }

    // 加载更多回复
    const loadMoreReplies = async (comment) => {
      try {
        const currentReplies = comment.children?.length || 0
        const params = {
          current: Math.floor(currentReplies / 5) + 1,
          size: 5
        }
        
        const response = await getChildComments(comment.id, params)
        
        if (response.code === 200) {
          const newReplies = response.data.records || []
          if (!comment.children) {
            comment.children = []
          }
          comment.children.push(...newReplies)
        }
      } catch (error) {
        console.error('加载回复失败:', error)
        ElMessage.error('加载回复失败')
      }
    }

    // 提交评论
    const submitComment = async () => {
      if (!commentText.value.trim()) return
      
      submitting.value = true
      
      try {
        // 获取当前身份信息
        const currentIdentity = identityStore.currentIdentity
        
        // 调试信息
        console.log('当前身份信息:', currentIdentity)
        console.log('身份profiles:', identityStore.profiles)
        
        const commentData = {
          content: commentText.value.trim(),
          parentId: replyTo.value?.parentId || replyTo.value?.id || null,
          replyToUserId: replyTo.value?.userId || null,
          replyToUserName: replyTo.value?.userName || null,
          // 添加身份信息
          identityType: currentIdentity.type || 'real',
          communityProfileId: currentIdentity.type === 'community' ? currentIdentity.id : null
        }
        
        console.log('发送的评论数据:', commentData)
        
        const response = await createComment(props.postId, commentData)
        
        if (response.code === 200) {
          ElMessage.success('评论成功')
          
          // 清空输入框
          commentText.value = ''
          cancelReply()
          
          // 刷新评论列表
          await loadComments(true)
          
          // 触发事件
          emit('comment-added')
        } else {
          ElMessage.error(response.message || '评论失败')
        }
      } catch (error) {
        console.error('评论失败:', error)
        ElMessage.error('评论失败')
      } finally {
        submitting.value = false
      }
    }

    // 开始回复
    const startReply = (comment, parent = null) => {
      replyTo.value = comment
      parentComment.value = parent || comment
      
      // 聚焦输入框
      nextTick(() => {
        commentInputRef.value?.focus()
      })
    }

    // 取消回复
    const cancelReply = () => {
      replyTo.value = null
      parentComment.value = null
    }

    // 切换评论点赞
    const toggleCommentLike = async (comment) => {
      try {
        const response = await toggleCommentLikeApi(comment.id)
        if (response.code === 200) {
          comment.isLiked = !comment.isLiked
          comment.likeCount += comment.isLiked ? 1 : -1
        }
      } catch (error) {
        console.error('点赞操作失败:', error)
        ElMessage.error('操作失败')
      }
    }

    // 删除评论
    const deleteComment = async (comment) => {
      try {
        await ElMessageBox.confirm(
          '确定要删除这条评论吗？删除后无法恢复。',
          '确认删除',
          {
            confirmButtonText: '删除',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )

        const response = await deleteCommentApi(comment.id)
        if (response.code === 200) {
          ElMessage.success('删除成功')
          
          // 刷新评论列表
          await loadComments(true)
          
          // 触发事件
          emit('comment-deleted')
        } else {
          ElMessage.error(response.message || '删除失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除评论失败:', error)
          ElMessage.error('删除失败')
        }
      }
    }

    // 举报评论
    const reportComment = async (comment) => {
      try {
        const { value: reason } = await ElMessageBox.prompt(
          '请说明举报原因',
          '举报评论',
          {
            confirmButtonText: '提交举报',
            cancelButtonText: '取消',
            inputType: 'textarea',
            inputPlaceholder: '请详细描述举报原因...'
          }
        )

        if (reason?.trim()) {
          const response = await reportCommentApi(comment.id, {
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

    // 聚焦输入框方法（供父组件调用）
    const focusInput = () => {
      nextTick(() => {
        commentInputRef.value?.focus()
      })
    }

    // 监听排序变化
    watch(() => props.sort, (newSort) => {
      if (newSort) {
        loadComments(true)
      }
    })

    // 组件挂载时加载评论
    onMounted(async () => {
      // 初始化身份store
      try {
        if (identityStore.profiles.length === 0) {
          await identityStore.loadProfiles()
        }
        // 如果当前身份为空，使用默认身份
        if (!identityStore.currentIdentity.type) {
          identityStore.useDefaultIdentity()
        }
      } catch (error) {
        console.error('初始化身份store失败:', error)
      }
      
      // 加载评论
      loadComments(true)
    })

    // 暴露方法给父组件
    expose({
      focusInput,
      loadComments
    })

    return {
      commentInputRef,
      loading,
      submitting,
      commentText,
      comments,
      replyTo,
      currentUser,
      formatTime,
      loadComments,
      loadMoreReplies,
      submitComment,
      startReply,
      cancelReply,
      toggleCommentLike,
      deleteComment,
      reportComment
    }
  }
}
</script>

<style scoped>
.comment-section {
  width: 100%;
}

.comment-input-section {
  margin-bottom: 24px;
  padding-bottom: 20px;
  border-bottom: 1px solid #f0f0f0;
}

.input-container {
  display: flex;
  gap: 12px;
}

.user-avatar {
  flex-shrink: 0;
  margin-top: 4px;
}

.input-wrapper {
  flex: 1;
}

.input-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 8px;
}

.left-actions, .right-actions {
  display: flex;
  gap: 8px;
}

.comments-list {
  min-height: 200px;
}

.comment-item {
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f8f8f8;
}

.comment-item:last-child {
  border-bottom: none;
  margin-bottom: 0;
}

.comment-content {
  display: flex;
  gap: 12px;
}

.comment-avatar {
  flex-shrink: 0;
}

.comment-body {
  flex: 1;
  min-width: 0;
}

.comment-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 6px;
}

.comment-user {
  font-weight: 600;
  color: #333;
  font-size: 14px;
}

.comment-time {
  font-size: 12px;
  color: #999;
}

.comment-text {
  color: #555;
  line-height: 1.6;
  font-size: 14px;
  margin-bottom: 8px;
}

.reply-mention {
  color: #409eff;
  font-weight: 500;
  margin-right: 4px;
}

.comment-actions {
  display: flex;
  gap: 16px;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 4px 8px;
  border: none;
  background: none;
  color: #666;
  font-size: 12px;
  cursor: pointer;
  border-radius: 4px;
  transition: all 0.2s;
}

.action-btn:hover {
  background: #f5f5f5;
  color: #333;
}

.action-btn.active {
  color: #409eff;
}

.like-btn.active {
  color: #ff4757;
}

.sub-comments {
  margin-top: 12px;
  padding-left: 48px;
  border-left: 2px solid #f0f0f0;
}

.sub-comment-item {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
}

.sub-comment-avatar {
  flex-shrink: 0;
  margin-top: 2px;
}

.sub-comment-body {
  flex: 1;
  min-width: 0;
}

.sub-comment-header {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 4px;
}

.sub-comment-user {
  font-weight: 500;
  color: #333;
  font-size: 13px;
}

.sub-comment-time {
  font-size: 11px;
  color: #999;
}

.sub-comment-text {
  color: #555;
  line-height: 1.5;
  font-size: 13px;
  margin-bottom: 6px;
}

.sub-comment-actions {
  display: flex;
  gap: 12px;
}

.load-more-replies {
  margin-top: 8px;
  padding-left: 48px;
}

.empty-comments {
  text-align: center;
  padding: 40px 0;
  color: #999;
}

@media (max-width: 768px) {
  .input-container {
    gap: 8px;
  }
  
  .comment-content {
    gap: 8px;
  }
  
  .sub-comments {
    padding-left: 36px;
  }
  
  .load-more-replies {
    padding-left: 36px;
  }
  
  .comment-actions, .sub-comment-actions {
    gap: 12px;
  }
}
</style> 