<template>
  <div class="chat-history-container">
    <!-- 头部 -->
    <div class="history-header">
      <button class="back-btn" @click="goBack">
        <svg width="20" height="20" viewBox="0 0 24 24" fill="none">
          <path d="M19 12H5M12 19L5 12L12 5" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
        </svg>
      </button>
      <h1 class="page-title">聊天记录</h1>
      <div class="header-actions">
        <button class="clear-btn" @click="handleClearAll" v-if="chatHistory.length > 0">
          清空记录
        </button>
      </div>
    </div>

    <!-- 内容区域 -->
    <div class="history-content">
      <!-- 加载状态 -->
      <div v-if="loading" class="loading-state">
        <div class="loading-spinner"></div>
        <p>加载中...</p>
      </div>

      <!-- 空状态 -->
      <div v-else-if="chatHistory.length === 0" class="empty-state">
        <div class="empty-icon">
          <svg width="64" height="64" viewBox="0 0 24 24" fill="none">
            <path d="M21 15C21 15.5304 20.7893 16.0391 20.4142 16.4142C20.0391 16.7893 19.5304 17 19 17H7L3 21V5C3 4.46957 3.21071 3.96086 3.58579 3.58579C3.96086 3.21071 4.46957 3 5 3H19C19.5304 3 20.0391 3.21071 20.4142 3.58579C20.7893 3.96086 21 4.46957 21 5V15Z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </div>
        <h3>暂无聊天记录</h3>
        <p>开始与GUET饭小团对话吧！</p>
        <button class="start-chat-btn" @click="startNewChat">
          开始新对话
        </button>
      </div>

      <!-- 聊天记录列表 -->
      <div v-else class="history-list">
        <div class="list-header">
          <span class="total-count">共 {{ chatHistory.length }} 个对话</span>
        </div>
        
        <div 
          v-for="chat in chatHistory"
          :key="chat.id"
          class="history-item"
          @click="selectChat(chat)">
          
          <div class="item-content">
            <div class="item-header">
              <h3 class="chat-title">{{ chat.title }}</h3>
              <span class="chat-time">{{ formatTime(chat.timestamp) }}</span>
            </div>
            
            <p class="chat-preview">{{ chat.lastMessage }}</p>
            
            <div class="item-footer">
              <span class="message-count">{{ chat.messageCount }} 条消息</span>
              <div class="item-actions">
                <button 
                  class="action-btn edit-btn"
                  @click.stop="editChatTitle(chat)"
                  title="编辑标题">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none">
                    <path d="M11 4H4C3.46957 4 2.96086 4.21071 2.58579 4.58579C2.21071 4.96086 2 5.46957 2 6V20C2 20.5304 2.21071 21.0391 2.58579 21.4142C2.96086 21.7893 3.46957 22 4 22H18C18.5304 22 19.0391 21.7893 19.4142 21.4142C19.7893 21.0391 20 20.5304 20 20V13" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                    <path d="M18.5 2.5C18.8978 2.10217 19.4374 1.87868 20 1.87868C20.5626 1.87868 21.1022 2.10217 21.5 2.5C21.8978 2.89782 22.1213 3.43739 22.1213 4C22.1213 4.56261 21.8978 5.10217 21.5 5.5L12 15L8 16L9 12L18.5 2.5Z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                  </svg>
                </button>
                <button 
                  class="action-btn delete-btn"
                  @click.stop="deleteChat(chat.id)"
                  title="删除对话">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none">
                    <path d="M3 6H21M8 6V4C8 3.44772 8.44772 3 9 3H15C15.5523 3 16 3.44772 16 4V6M19 6V20C19 20.5523 18.5523 21 18 21H6C5.44772 21 5 20.5523 5 20V6H19Z" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
                  </svg>
                </button>
              </div>
            </div>
          </div>
          
          <div class="item-arrow">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none">
              <path d="M9 18L15 12L9 6" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
          </div>
        </div>
      </div>
    </div>

    <!-- 编辑标题对话框 -->
    <el-dialog 
      v-model="showEditDialog" 
      title="编辑对话标题" 
      width="400px"
      :show-close="false">
      <el-input 
        v-model="editingTitle" 
        placeholder="请输入新标题"
        maxlength="50"
        show-word-limit
        @keyup.enter="saveTitle" />
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="showEditDialog = false">取消</el-button>
          <el-button type="primary" @click="saveTitle">保存</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getUserSessions, deleteSession, updateSessionTitle } from '@/api/ai'
import { useUserStore } from '@/stores/user'

export default {
  name: 'ChatHistory',
  setup() {
    const router = useRouter()
    const chatHistory = ref([])
    const loading = ref(true)
    const showEditDialog = ref(false)
    const editingTitle = ref('')
    const editingChat = ref(null)

    // 返回上一页
    const goBack = () => {
      router.back()
    }

    // 开始新对话
    const startNewChat = () => {
      router.push('/student/ai-chat')
    }

    // 选择对话
    const selectChat = (chat) => {
      router.push({
        path: '/student/ai-chat',
        query: { sessionId: chat.id }
      })
    }

    // 编辑对话标题
    const editChatTitle = (chat) => {
      editingChat.value = chat
      editingTitle.value = chat.title
      showEditDialog.value = true
    }

    // 保存标题
    const saveTitle = async () => {
      if (!editingTitle.value.trim()) {
        ElMessage.warning('标题不能为空')
        return
      }

      try {
        await updateSessionTitle(editingChat.value.id, editingTitle.value.trim())
        
        // 更新本地数据
        const index = chatHistory.value.findIndex(chat => chat.id === editingChat.value.id)
        if (index !== -1) {
          chatHistory.value[index].title = editingTitle.value.trim()
        }
        
        showEditDialog.value = false
        ElMessage.success('标题更新成功')
      } catch (error) {
        ElMessage.error('更新失败，请重试')
      }
    }

    // 删除对话
    const deleteChat = async (chatId) => {
      try {
        await ElMessageBox.confirm(
          '确定要删除这个对话吗？删除后无法恢复。',
          '确认删除',
          {
            confirmButtonText: '删除',
            cancelButtonText: '取消',
            type: 'warning',
            confirmButtonClass: 'el-button--danger'
          }
        )

        await deleteSession(chatId)
        
        // 从列表中移除
        const index = chatHistory.value.findIndex(chat => chat.id === chatId)
        if (index !== -1) {
          chatHistory.value.splice(index, 1)
        }
        
        ElMessage.success('对话已删除')
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('删除失败，请重试')
        }
      }
    }

    // 清空所有记录
    const handleClearAll = async () => {
      try {
        await ElMessageBox.confirm(
          '确定要清空所有聊天记录吗？此操作无法恢复。',
          '确认清空',
          {
            confirmButtonText: '清空',
            cancelButtonText: '取消',
            type: 'warning',
            confirmButtonClass: 'el-button--danger'
          }
        )

        // 批量删除所有会话
        const deletePromises = chatHistory.value.map(chat => deleteSession(chat.id))
        await Promise.all(deletePromises)
        
        chatHistory.value = []
        ElMessage.success('所有记录已清空')
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('清空失败，请重试')
        }
      }
    }

    // 格式化时间
    const formatTime = (timestamp) => {
      const date = new Date(timestamp)
      const now = new Date()
      const diffMs = now - date
      const diffMins = Math.floor(diffMs / 60000)
      
      if (diffMins < 1) return '刚刚'
      if (diffMins < 60) return `${diffMins}分钟前`
      
      const diffHours = Math.floor(diffMins / 60)
      if (diffHours < 24) return `${diffHours}小时前`
      
      const diffDays = Math.floor(diffHours / 24)
      if (diffDays < 7) return `${diffDays}天前`
      
      return date.toLocaleDateString('zh-CN', {
        year: 'numeric',
        month: 'numeric',
        day: 'numeric'
      })
    }

    // 加载聊天历史
    const loadChatHistory = async () => {
      try {
        loading.value = true
        
        // 确保用户已认证
        const userStore = useUserStore()
        if (!userStore.token) {
          userStore.setToken('test-token-for-ai-chat')
          userStore.setUserInfo({
            id: 1,
            username: 'test-user',
            nickname: 'AI聊天测试用户'
          })
        }

        const response = await getUserSessions()
        console.log('ChatHistory - getUserSessions响应:', response)
        
        if (response && response.data && Array.isArray(response.data)) {
          console.log('ChatHistory - 收到会话数据:', response.data.length, '条记录')
          const validSessions = []
          
          for (let i = 0; i < response.data.length; i++) {
            const session = response.data[i]
            
            if (!session || !session.id) continue
            
            try {
              let timestamp = new Date()
              if (session.lastActiveTime) {
                try {
                  const dateStr = session.lastActiveTime.toString().replace('T', ' ').replace('Z', '')
                  const parsedDate = new Date(dateStr)
                  if (!isNaN(parsedDate.getTime())) {
                    timestamp = parsedDate
                  }
                } catch (dateError) {
                  // 使用默认时间
                }
              }

              const processedSession = {
                id: session.id,
                title: session.title || '新的对话',
                timestamp: timestamp,
                lastMessage: session.lastMessage || '',
                messageCount: parseInt(session.messageCount) || 0
              }
              
              validSessions.push(processedSession)
            } catch (sessionError) {
              // 跳过处理失败的会话
            }
          }

          // 按时间排序，最新的在前面
          validSessions.sort((a, b) => b.timestamp - a.timestamp)
          chatHistory.value = validSessions
          console.log('ChatHistory - 最终处理的会话数据:', validSessions.length, '条记录')
          console.log('ChatHistory - chatHistory.value设置为:', chatHistory.value)
        } else {
          console.warn('ChatHistory - 响应数据格式不正确或为空:', response)
          chatHistory.value = []
        }
      } catch (error) {
        console.error('加载聊天历史失败:', error)
        ElMessage.error('加载聊天记录失败')
        chatHistory.value = []
      } finally {
        loading.value = false
      }
    }

    onMounted(() => {
      loadChatHistory()
      
      // 监听聊天历史更新事件
      const handleHistoryUpdate = () => {
        loadChatHistory()
      }
      window.addEventListener('chatHistoryUpdated', handleHistoryUpdate)
      
      // 页面可见性改变时重新加载数据
      const handleVisibilityChange = () => {
        if (!document.hidden) {
          loadChatHistory()
        }
      }
      document.addEventListener('visibilitychange', handleVisibilityChange)
      
      // 清理事件监听器
      onUnmounted(() => {
        window.removeEventListener('chatHistoryUpdated', handleHistoryUpdate)
        document.removeEventListener('visibilitychange', handleVisibilityChange)
      })
    })

    return {
      chatHistory,
      loading,
      showEditDialog,
      editingTitle,
      goBack,
      startNewChat,
      selectChat,
      editChatTitle,
      saveTitle,
      deleteChat,
      handleClearAll,
      formatTime
    }
  }
}
</script>

<style scoped>
.chat-history-container {
  min-height: 100vh;
  background: #f8f9fa;
  display: flex;
  flex-direction: column;
}

.history-header {
  background: white;
  border-bottom: 1px solid #e5e5e5;
  padding: 16px 20px;
  display: flex;
  align-items: center;
  position: sticky;
  top: 0;
  z-index: 10;
}

.back-btn {
  width: 40px;
  height: 40px;
  border: none;
  background: none;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #666;
  cursor: pointer;
  transition: all 0.2s ease;
  margin-right: 12px;
}

.back-btn:hover {
  background: #f0f0f0;
  color: #333;
}

.page-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin: 0;
  flex: 1;
}

.header-actions {
  display: flex;
  gap: 8px;
}

.clear-btn {
  padding: 8px 16px;
  border: 1px solid #e5e5e5;
  background: white;
  color: #666;
  border-radius: 6px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.clear-btn:hover {
  background: #f8f9fa;
  border-color: #d0d0d0;
}

.history-content {
  flex: 1;
  padding: 20px;
}

.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  color: #666;
}

.loading-spinner {
  width: 32px;
  height: 32px;
  border: 3px solid #e5e5e5;
  border-top: 3px solid #409eff;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 16px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.empty-state {
  text-align: center;
  padding: 80px 20px;
  color: #666;
}

.empty-icon {
  margin-bottom: 20px;
  color: #ccc;
}

.empty-state h3 {
  font-size: 18px;
  color: #333;
  margin: 0 0 8px 0;
}

.empty-state p {
  margin: 0 0 24px 0;
  font-size: 14px;
}

.start-chat-btn {
  padding: 12px 24px;
  background: #409eff;
  color: white;
  border: none;
  border-radius: 6px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.start-chat-btn:hover {
  background: #66b1ff;
}

.history-list {
  max-width: 800px;
  margin: 0 auto;
}

.list-header {
  margin-bottom: 16px;
  padding: 0 4px;
}

.total-count {
  font-size: 14px;
  color: #666;
}

.history-item {
  background: white;
  border: 1px solid #e5e5e5;
  border-radius: 8px;
  margin-bottom: 12px;
  padding: 20px;
  cursor: pointer;
  transition: all 0.2s ease;
  display: flex;
  align-items: center;
}

.history-item:hover {
  border-color: #409eff;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.1);
}

.item-content {
  flex: 1;
  min-width: 0;
}

.item-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
}

.chat-title {
  font-size: 16px;
  font-weight: 500;
  color: #333;
  margin: 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 400px;
}

.chat-time {
  font-size: 12px;
  color: #999;
  flex-shrink: 0;
  margin-left: 12px;
}

.chat-preview {
  font-size: 14px;
  color: #666;
  margin: 0 0 12px 0;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.item-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.message-count {
  font-size: 12px;
  color: #999;
}

.item-actions {
  display: flex;
  gap: 4px;
  opacity: 0;
  transition: opacity 0.2s ease;
}

.history-item:hover .item-actions {
  opacity: 1;
}

.action-btn {
  width: 28px;
  height: 28px;
  border: none;
  background: none;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s ease;
}

.edit-btn {
  color: #666;
}

.edit-btn:hover {
  background: #e6f7ff;
  color: #409eff;
}

.delete-btn {
  color: #999;
}

.delete-btn:hover {
  background: #ffe6e6;
  color: #e74c3c;
}

.item-arrow {
  color: #ccc;
  margin-left: 12px;
  flex-shrink: 0;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}

/* 响应式适配 */
@media (max-width: 768px) {
  .history-header {
    padding: 12px 16px;
  }
  
  .page-title {
    font-size: 16px;
  }
  
  .history-content {
    padding: 16px;
  }
  
  .history-item {
    padding: 16px;
  }
  
  .chat-title {
    max-width: 200px;
  }
  
  .item-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 4px;
  }
  
  .chat-time {
    margin-left: 0;
  }
}
</style> 