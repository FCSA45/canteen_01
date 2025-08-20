<template>
  <div class="chat-container">
    <!-- 使用 Teleport 将头部传送到 body -->
    <Teleport to="body">
    <chat-header 
        :current-title="currentChatTitle"
        @new-chat="handleNewChat" />
    </Teleport>

    <!-- 聊天主体区域 -->
    <div class="chat-main" ref="chatMainRef">
      <!-- 欢迎区域 -->
      <div v-if="messages.length === 0" class="welcome-area">
        <div class="welcome-avatar">
          <img src="@/img/AI助手头像/GUET饭堂智能助手头像.png" alt="GUET饭小团" />
        </div>
        <h2 class="welcome-title">GUET饭小团</h2>
        <p class="welcome-subtitle">您的智能食堂助手，随时为您服务</p>
        
        <div class="quick-questions">
          <div 
            v-for="question in quickQuestions"
            :key="question"
            class="quick-question-item"
            @click="handleQuickQuestion(question)">
            {{ question }}
          </div>
        </div>
      </div>

      <!-- 消息列表 -->
      <div v-else class="messages-area">
        <message-item
          v-for="message in messages"
          :key="message.id"
          :message="message"
          :deep-thinking-mode="deepThinkingMode"
          :data-message-id="message.id"
          :ref="(el) => setMessageItemRef(message.id, el)"
          @copy="handleCopyMessage"
          @regenerate="handleRegenerateMessage" />
        
        <!-- AI思考指示器 -->
        <thinking-indicator 
          v-if="isThinking" 
          :thinking-time="thinkingTime"
          @cancel="cancelAIRequest" />
      </div>
    </div>

    <!-- 使用 Teleport 将输入框传送到 body -->
    <Teleport to="body">
    <chat-input
        :disabled="isThinking"
        :deep-thinking-mode="deepThinkingMode"
        @send="handleSendMessage"
        @toggle-deep-thinking="toggleDeepThinkingMode" />
    </Teleport>
    
    <!-- 网络错误提示 -->
    <div v-if="networkError" class="network-error">
      <p>网络连接异常，请检查网络后重试</p>
      <button @click="retryConnection" class="retry-btn">重试</button>
    </div>
  </div>
</template>

<script>
import { ref, reactive, onMounted, onUnmounted, nextTick, computed, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import ChatHeader from './components/ChatHeader.vue'
import MessageItem from './components/MessageItem.vue'
import ThinkingIndicator from './components/ThinkingIndicator.vue'
import ChatInput from './components/ChatInput.vue'
import { 
  sendChatMessage, 
  streamChatMessage,
  getUserSessions, 
  getSessionDetail, 
  createSession,
  deleteSession 
} from '@/api/ai'
import { useUserStore } from '@/stores/user'

export default {
  name: 'AIChat',
  components: {
    ChatHeader,
    MessageItem,
    ThinkingIndicator,
    ChatInput
  },
  setup() {
    const route = useRoute()
    
    // 响应式数据
    const messages = ref([])
    const isThinking = ref(false)
    const thinkingTime = ref(0)
    const currentSessionId = ref(null)
    const currentSession = ref(null)
    const chatMainRef = ref(null)
    const networkError = ref(false)
    const deepThinkingMode = ref(false)
    
    // 快速问题
    const quickQuestions = ref([
      '今天食堂有什么菜？',
      '哪个食堂人比较少？',
      '推荐一些健康的搭配',
      '食堂营业时间是什么时候？'
    ])

    // 当前聊天标题
    const currentChatTitle = computed(() => {
      if (currentSession.value) {
        return currentSession.value.title
      }
      if (messages.value.length === 0) return 'GUET饭小团'
      const firstUserMessage = messages.value.find(m => m.role === 'user')
      if (firstUserMessage) {
        const title = firstUserMessage.content
        return title.length > 15 ? title.substring(0, 15) + '...' : title
      }
      return '新的对话'
    })

    // 计时器相关
    const thinkingTimer = ref(null)
    
    // 消息组件引用管理
    const messageItemRefs = ref(new Map())
    
    // 设置消息组件引用
    const setMessageItemRef = (messageId, el) => {
      if (el) {
        messageItemRefs.value.set(messageId, el)
      } else {
        messageItemRefs.value.delete(messageId)
      }
    }
    
    // 获取消息组件引用
    const getMessageItemRef = (messageId) => {
      return messageItemRefs.value.get(messageId)
    }

    // 开始思考计时
    const startThinking = () => {
      isThinking.value = true
      thinkingTime.value = 0
      
      thinkingTimer.value = setInterval(() => {
        thinkingTime.value += 1
        
        // 优化超时保护：根据AI模型调整超时时间（chat模型比reasoner快）
        const maxThinkingTime = deepThinkingMode.value ? 180 : 120 // 增加超时时间适应AI模型
        
        if (thinkingTime.value >= maxThinkingTime) {
          console.warn(`思考超时(${maxThinkingTime}秒)，强制停止`)
          stopThinking()
          ElMessage.error(`AI响应超时，请重试或尝试简化问题`)
        }
      }, 1000)
    }

    // 停止思考
    const stopThinking = () => {
      isThinking.value = false
      if (thinkingTimer.value) {
        clearInterval(thinkingTimer.value)
        thinkingTimer.value = null
      }
    }

    // 手动取消AI请求
    const cancelAIRequest = () => {
      if (isThinking.value) {
        stopThinking()
        // 移除最后一条空的AI消息
        if (messages.value.length > 0 && messages.value[messages.value.length - 1].role === 'assistant' && 
            messages.value[messages.value.length - 1].content === '') {
          messages.value.pop()
        }
        ElMessage.info('已取消AI请求')
      }
    }

    // 滚动到底部
    const scrollToBottom = () => {
      nextTick(() => {
        if (chatMainRef.value) {
          chatMainRef.value.scrollTop = chatMainRef.value.scrollHeight
        }
      })
    }

    // 加载会话历史记录
    const loadChatHistory = async () => {
      try {
        const response = await getUserSessions()
        
        if (response && response.data) {
          if (Array.isArray(response.data)) {
            const validSessions = []
            
            for (let i = 0; i < response.data.length; i++) {
              const session = response.data[i]
              
              // 检查会话是否有效
              if (!session || !session.id) {
                continue
              }
              
              try {
                // 安全的日期解析
                let timestamp = new Date()
                if (session.lastActiveTime) {
                  try {
                    // 处理不同格式的日期字符串
                    const dateStr = session.lastActiveTime.toString().replace('T', ' ').replace('Z', '')
                    const parsedDate = new Date(dateStr)
                    if (!isNaN(parsedDate.getTime())) {
                      timestamp = parsedDate
                    }
                  } catch (dateError) {
                    // 日期解析失败，使用当前时间
                  }
                }

                const processedSession = {
                  id: session.id,
                  title: session.title || '新的对话',
                  messages: [], // 消息将在选择会话时加载
                  timestamp: timestamp,
                  lastMessage: session.lastMessage || '',
                  messageCount: parseInt(session.messageCount) || 0
                }
                
                validSessions.push(processedSession)
              } catch (sessionError) {
                // 跳过处理失败的会话
              }
            }

            // 这里不需要保存到本地变量，因为不再需要侧边栏
          } else {
            // 响应数据格式不正确
          }
        } else {
          // 响应无效
        }
      } catch (error) {
        // 如果无法连接后端，使用本地存储作为后备
        loadLocalChatHistory()
      }
    }

    // 加载本地聊天历史（后备方案）
    const loadLocalChatHistory = () => {
      try {
        const saved = localStorage.getItem('guet_chat_history')
        if (saved) {
          const localHistory = JSON.parse(saved)
          // 如果后端不可用，显示本地历史但标记为离线
          // 这里不需要保存到本地变量
        }
      } catch (error) {
        console.error('加载本地聊天历史失败:', error)
      }
    }

    // 保存到本地存储（后备方案）
    const saveToLocalStorage = () => {
      try {
        // 这里可以保存当前会话信息
        const currentSessionData = {
          id: currentSessionId.value,
          title: currentSession.value?.title || '新的对话',
          messages: messages.value
        }
        localStorage.setItem('guet_current_chat', JSON.stringify(currentSessionData))
      } catch (error) {
        console.error('保存本地历史失败:', error)
      }
    }

    // 复制消息
    const handleCopyMessage = async (content) => {
      try {
        await navigator.clipboard.writeText(content)
        ElMessage.success('已复制到剪贴板')
      } catch (error) {
        ElMessage.error('复制失败')
      }
    }

    // 重新生成消息
    const handleRegenerateMessage = async (messageId) => {
      const messageIndex = messages.value.findIndex(msg => msg.id === messageId)
      if (messageIndex === -1) return

      // 删除从该消息开始的所有后续消息
      messages.value = messages.value.slice(0, messageIndex)
      
      // 重新发送最后一条用户消息
      const lastUserMessage = [...messages.value].reverse().find(msg => msg.role === 'user')
      if (lastUserMessage) {
        handleSendMessage(lastUserMessage.content)
      }
    }

    // 处理发送消息
    const handleSendMessage = async (content) => {
      if (!content.trim() || isThinking.value) return

      // 添加用户消息到界面
      const userMessage = {
        id: Date.now().toString(),
        role: 'user',
        content: content.trim(),
        timestamp: new Date()
      }
      messages.value.push(userMessage)
      scrollToBottom()

      // 开始AI思考
      startThinking()

      // 创建AI消息占位符
      const aiMessage = {
        id: (Date.now() + 1).toString(),
        role: 'assistant',
        content: '',
        timestamp: new Date(),
        thinkingTime: 0,
        isStreaming: true
      }
      messages.value.push(aiMessage)
      
      // 获取AI消息的引用用于实时更新
      const aiMessageIndex = messages.value.length - 1
      let currentContent = ''
      let hasStarted = false

      try {
        // 准备发送到后端的数据
        const requestData = {
          sessionId: currentSessionId.value,
          messages: messages.value.slice(0, -1), // 排除刚添加的AI消息占位符
          createNewSession: currentSessionId.value === null,
          sessionTitle: currentSessionId.value === null ? generateSessionTitle(content) : undefined
        }

        // 使用流式API
        try {
          console.log('开始流式API调用，请求数据:', requestData)
          let eventCount = 0
          
          for await (const event of streamChatMessage(requestData)) {
            eventCount++
            console.log(`收到流式事件 #${eventCount}:`, event)
            
            if (event.type === 'start') {
              hasStarted = true
              if (event.sessionId && !currentSessionId.value) {
                currentSessionId.value = event.sessionId
                console.log('更新会话ID:', event.sessionId)
              }
              
            } else if (event.type === 'message') {
              // 实时更新AI消息内容
              const messageContent = event.content || event.data || ''
              currentContent += messageContent
              
              // 直接更新消息数组中的内容
              if (messages.value[aiMessageIndex]) {
                messages.value[aiMessageIndex].content = currentContent
                
                // 强制触发组件更新
                nextTick(() => {
                  const messageItemComponent = getMessageItemRef(aiMessage.id)
                  console.log('🔍 查找MessageItem组件:', {
                    messageId: aiMessage.id,
                    component: messageItemComponent,
                    hasUpdateMethod: messageItemComponent?.updateStreamingContent ? '✅' : '❌'
                  })
                  
                  if (messageItemComponent && messageItemComponent.updateStreamingContent) {
                    console.log('📝 调用updateStreamingContent，内容长度:', currentContent.length)
                    messageItemComponent.updateStreamingContent(currentContent)
                  } else {
                    console.warn('⚠️ 无法调用updateStreamingContent方法')
                  }
                })
              }
              
              scrollToBottom()
              
            } else if (event.type === 'complete') {
              // 流式完成
              console.log('流式完成，最终数据:', event)
              console.log('流式事件总数:', eventCount)
              
              // 更新最终消息内容和元数据
              const finalContent = event.content || event.data?.message || currentContent
              if (messages.value[aiMessageIndex]) {
                messages.value[aiMessageIndex].content = finalContent
                messages.value[aiMessageIndex].thinkingTime = event.data?.thinkingTime || thinkingTime.value
                messages.value[aiMessageIndex].isStreaming = false
                
                // 通知MessageItem组件完成流式更新
                nextTick(() => {
                  const messageItemComponent = getMessageItemRef(aiMessage.id)
                  console.log('🏁 流式完成，查找MessageItem组件:', {
                    messageId: aiMessage.id,
                    component: messageItemComponent,
                    hasCompleteMethod: messageItemComponent?.completeStreaming ? '✅' : '❌'
                  })
                  
                  if (messageItemComponent && messageItemComponent.completeStreaming) {
                    console.log('🎯 调用completeStreaming')
                    messageItemComponent.completeStreaming()
                  } else {
                    console.warn('⚠️ 无法调用completeStreaming方法')
                  }
                })
              }
              
              // 停止思考
              stopThinking()
              console.log('已停止思考状态')
              
              break
              
            } else if (event.type === 'error') {
              console.error('收到错误事件:', event)
              throw new Error(event.content || event.data || '流式响应出错')
            } else {
              console.warn('未知事件类型:', event)
            }
          }
          
          console.log('流式循环结束，总共处理事件:', eventCount)
          
          // 如果流没有正常开始，fallback到传统模式
          if (!hasStarted) {
            console.warn('流式响应未正常开始，切换到传统模式')
            throw new Error('流式响应未开始')
          }
          
          // 如果循环结束但思考还在继续，强制停止
          if (isThinking.value) {
            console.warn('流式处理结束但思考状态未停止，强制停止')
            stopThinking()
          }
          
        } catch (streamError) {
          console.warn('流式API失败，切换到传统模式:', streamError)
          
          // Fallback到传统API
          try {
            const response = await sendChatMessage(requestData)
            stopThinking()

            if (response && response.data) {
              let responseData = response.data
              
              // 处理Result包装
              if (responseData.data && typeof responseData.data === 'object') {
                responseData = responseData.data
              }
              
              // 更新会话ID
              if (responseData.sessionId && !currentSessionId.value) {
                currentSessionId.value = responseData.sessionId
              }

              // 更新AI消息
              messages.value[aiMessageIndex].content = responseData.message || responseData
              messages.value[aiMessageIndex].thinkingTime = responseData.thinkingTime || thinkingTime.value
              messages.value[aiMessageIndex].isStreaming = false
              
              scrollToBottom()
              
            } else {
              throw new Error('传统API响应数据格式不正确')
            }
          } catch (fallbackError) {
            throw fallbackError
          }
        }

        // 独立处理会话历史加载
        try {
          await loadChatHistory()
          console.log('会话历史加载成功')
          
          // 通知其他页面数据已更新
          window.dispatchEvent(new CustomEvent('chatHistoryUpdated', { 
            detail: { sessionId: currentSessionId.value } 
          }))
        } catch (historyError) {
          console.warn('会话历史加载失败，不影响消息显示:', historyError)
        }
        
        console.log('AI响应处理完成')

      } catch (error) {
        stopThinking()
        console.error('AI响应处理失败:', error)
        
        // 移除失败的AI消息占位符
        if (messages.value[aiMessageIndex] && messages.value[aiMessageIndex].isStreaming) {
          messages.value.splice(aiMessageIndex, 1)
        }
        
        // 检查是否是网络错误
        if (error.code === 'NETWORK_ERROR' || !navigator.onLine) {
          networkError.value = true
          ElMessage.error('网络连接失败，请检查网络连接')
        } else {
          ElMessage.error(`AI回复失败: ${error.message || '未知错误'}，请重试`)
        }

        // 保存到本地存储作为后备
        saveToLocalStorage()
      }
    }

    // 生成会话标题
    const generateSessionTitle = (firstMessage) => {
      if (!firstMessage) return '新的对话'
      return firstMessage.length > 30 ? firstMessage.substring(0, 30) + '...' : firstMessage
    }

    // 处理快速问题
    const handleQuickQuestion = (question) => {
      handleSendMessage(question)
    }

    // 新建对话
    const handleNewChat = () => {
      // 清空当前对话
      messages.value = []
      currentSessionId.value = null
      currentSession.value = null
      messageItemRefs.value.clear()
      ElMessage.success('开始新对话')
    }

    // 切换深度思考模式
    const toggleDeepThinkingMode = () => {
      deepThinkingMode.value = !deepThinkingMode.value
      console.log('深度思考模式:', deepThinkingMode.value ? '开启' : '关闭')
      
      // 如果有已存在的AI消息，重新渲染思考过程
      messages.value.forEach(message => {
        if (message.role === 'assistant') {
          const messageItemComponent = getMessageItemRef(message.id)
          if (messageItemComponent && messageItemComponent.clearTimers) {
            messageItemComponent.clearTimers()
          }
        }
      })
    }

    // 重试连接
    const retryConnection = () => {
      networkError.value = false
      ElMessage.info('正在重试连接...')
    }

    // 加载特定会话
    const loadSpecificSession = async (sessionId) => {
      try {
        const response = await getSessionDetail(sessionId)
        if (response && response.data) {
          currentSessionId.value = sessionId
          currentSession.value = response.data
          
          // 确保历史消息没有isStreaming标识，让它们立即显示
          const historyMessages = (response.data.messages || []).map(msg => ({
            ...msg,
            isStreaming: false // 确保历史消息标记为非流式
          }))
          
          messages.value = historyMessages
          scrollToBottom()
        }
      } catch (error) {
        console.error('加载会话失败:', error)
        ElMessage.error('加载会话失败')
      }
    }

    // 监听路由变化（如果需要从URL参数加载特定会话）
    watch(() => route.query.sessionId, (newSessionId) => {
      if (newSessionId && newSessionId !== currentSessionId.value) {
        loadSpecificSession(newSessionId)
      }
    }, { immediate: true })

    // 页面挂载时初始化
    onMounted(() => {
      loadChatHistory()
    })

    // 页面卸载时清理
    onUnmounted(() => {
      if (thinkingTimer.value) {
        clearInterval(thinkingTimer.value)
      }
      messageItemRefs.value.clear()
    })

    return {
      // 响应式数据
      messages,
      isThinking,
      thinkingTime,
      currentSessionId,
      currentSession,
      chatMainRef,
      networkError,
      deepThinkingMode,
      quickQuestions,
      
      // 计算属性
      currentChatTitle,
      
      // 方法
      handleSendMessage,
      handleCopyMessage,
      handleRegenerateMessage,
      handleQuickQuestion,
      handleNewChat,
      toggleDeepThinkingMode,
      retryConnection,
      setMessageItemRef,
      getMessageItemRef,
      scrollToBottom,
      startThinking,
      stopThinking,
      loadChatHistory,
      saveToLocalStorage,
      cancelAIRequest
    }
  }
}
</script>

<style scoped>
@import './styles/mobile.scss';

.chat-container {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: #f8f9fa;
  overflow: hidden;
}

.chat-main {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  padding: 0;
  position: relative;
  background: #f8f9fa;
  padding-top: 56px;
  padding-bottom: 80px; /* 增加底部间距，为输入框留出空间 */
}

/* 欢迎区域 */
.welcome-area {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 60px 20px 40px;
  text-align: center;
  min-height: calc(100vh - 140px);
  justify-content: center;
}

.welcome-avatar {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  overflow: hidden;
  margin-bottom: 20px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.welcome-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.welcome-title {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin: 0 0 8px 0;
}

.welcome-subtitle {
  font-size: 14px;
  color: #666;
  margin: 0 0 40px 0;
  line-height: 1.5;
}

.quick-questions {
  display: flex;
  flex-direction: column;
  gap: 12px;
  width: 100%;
  max-width: 300px;
}

.quick-question-item {
  padding: 12px 16px;
  background: white;
  border: 1px solid #e0e0e0;
  border-radius: 20px;
  font-size: 14px;
  color: #333;
  cursor: pointer;
  transition: all 0.2s ease;
  text-align: center;
}

.quick-question-item:hover {
  background: #f0f0f0;
  border-color: #d0d0d0;
}

.quick-question-item:active {
  transform: scale(0.98);
}

/* 消息区域 */
.messages-area {
  padding: 16px 0 20px;
  min-height: calc(100vh - 140px);
}

/* 网络错误提示 */
.network-error {
  position: fixed;
  top: 60px;
  left: 50%;
  transform: translateX(-50%);
  background: #ff6b6b;
  color: white;
  padding: 12px 20px;
  border-radius: 8px;
  z-index: 1000;
  display: flex;
  align-items: center;
  gap: 12px;
  box-shadow: 0 4px 12px rgba(255, 107, 107, 0.3);
}

.retry-btn {
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.3);
  color: white;
  padding: 4px 12px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 12px;
  transition: all 0.2s ease;
}

.retry-btn:hover {
  background: rgba(255, 255, 255, 0.3);
}

/* 滚动条样式 */
.chat-main::-webkit-scrollbar {
  width: 4px;
}

.chat-main::-webkit-scrollbar-track {
  background: transparent;
}

.chat-main::-webkit-scrollbar-thumb {
  background: rgba(0, 0, 0, 0.1);
  border-radius: 2px;
}

.chat-main::-webkit-scrollbar-thumb:hover {
  background: rgba(0, 0, 0, 0.2);
}

/* 响应式适配 */
@media (max-width: 480px) {
  .chat-main {
    padding-top: 52px;
    padding-bottom: 70px; /* 移动端调整底部间距 */
  }
  
  .welcome-area {
    padding: 40px 16px 30px;
  }
  
  .welcome-avatar {
    width: 60px;
    height: 60px;
  }
  
  .welcome-title {
    font-size: 20px;
  }
  
  .welcome-subtitle {
    font-size: 13px;
  }
  
  .quick-questions {
    max-width: 280px;
  }
  
  .quick-question-item {
    padding: 10px 14px;
    font-size: 13px;
  }
  
  .network-error {
    top: 55px;
    left: 10px;
    right: 10px;
    transform: none;
    font-size: 14px;
  }
  
  /* 消息区域移动端优化 */
  .messages-area {
    padding: 12px 0 16px;
  }
}

/* 固定输入框样式 */
.chat-container :deep(.chat-input) {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  z-index: 100;
  background: white;
  border-top: 1px solid #e0e0e0;
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
}
</style> 