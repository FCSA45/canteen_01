<template>
  <div class="stream-test-container">
    <h1>流式聊天测试</h1>
    
    <div class="chat-area">
      <div v-for="message in messages" :key="message.id" class="message" :class="message.role">
        <strong>{{ message.role === 'user' ? '用户' : 'AI' }}:</strong> 
        <span v-html="formatMessage(message.content)"></span>
        <span v-if="message.role === 'assistant' && message.thinkingTime" class="thinking-time">
          (思考时间: {{ message.thinkingTime }}秒)
        </span>
      </div>
      
      <div v-if="isStreaming" class="streaming-indicator">
        <span>AI正在回复...</span>
        <span class="cursor">|</span>
      </div>
    </div>
    
    <div class="input-area">
      <div class="mode-toggle">
        <label>
          <input type="checkbox" v-model="deepThinkingMode" />
          深度思考模式
        </label>
      </div>
      
      <div class="input-row">
        <input 
          v-model="inputText" 
          @keyup.enter="sendMessage"
          placeholder="输入消息..."
          :disabled="isStreaming" />
        <button @click="sendMessage" :disabled="isStreaming || !inputText.trim()">
          发送
        </button>
      </div>
    </div>
    
    <div class="status">
      <div>会话ID: {{ currentSessionId || '未设置' }}</div>
      <div>深度思考: {{ deepThinkingMode ? '开启' : '关闭' }}</div>
      <div>连接状态: {{ connectionStatus }}</div>
    </div>
  </div>
</template>

<script>
import { ref, computed } from 'vue'
import { streamChatMessage } from '@/api/ai'
import { ElMessage } from 'element-plus'

export default {
  name: 'StreamTest',
  setup() {
    const messages = ref([])
    const inputText = ref('')
    const isStreaming = ref(false)
    const deepThinkingMode = ref(false)
    const currentSessionId = ref(null)
    const connectionStatus = ref('就绪')
    
    const formatMessage = (content) => {
      return content
        .replace(/\n/g, '<br>')
        .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
        .replace(/\*(.*?)\*/g, '<em>$1</em>')
        .replace(/<think>([\s\S]*?)<\/think>/gi, '<div class="thinking-process">💭 思考过程: $1</div>')
    }
    
    const sendMessage = async () => {
      if (!inputText.value.trim() || isStreaming.value) return
      
      const userContent = inputText.value.trim()
      inputText.value = ''
      
      // 添加用户消息
      const userMessage = {
        id: Date.now(),
        role: 'user',
        content: userContent,
        timestamp: new Date()
      }
      messages.value.push(userMessage)
      
      // 创建AI消息占位符
      const aiMessage = {
        id: Date.now() + 1,
        role: 'assistant',
        content: '',
        timestamp: new Date(),
        thinkingTime: 0
      }
      messages.value.push(aiMessage)
      const aiMessageIndex = messages.value.length - 1
      
      isStreaming.value = true
      connectionStatus.value = '连接中...'
      
      try {
        const requestData = {
          sessionId: currentSessionId.value,
          messages: messages.value.slice(0, -1), // 排除AI占位符
          createNewSession: currentSessionId.value === null,
          sessionTitle: currentSessionId.value === null ? userContent : undefined
        }
        
        let currentContent = ''
        let startTime = Date.now()
        
        connectionStatus.value = '接收数据...'
        
        for await (const event of streamChatMessage(requestData)) {
          console.log('收到事件:', event)
          
          if (event.type === 'start') {
            if (event.sessionId) {
              currentSessionId.value = event.sessionId
            }
            connectionStatus.value = '流式传输中...'
            
          } else if (event.type === 'message') {
            currentContent += event.data
            messages.value[aiMessageIndex].content = currentContent
            
          } else if (event.type === 'complete') {
            const endTime = Date.now()
            const actualThinkingTime = Math.floor((endTime - startTime) / 1000)
            
            messages.value[aiMessageIndex].content = event.data.message || currentContent
            messages.value[aiMessageIndex].thinkingTime = event.data.thinkingTime || actualThinkingTime
            
            connectionStatus.value = '完成'
            ElMessage.success('回复完成')
            break
            
          } else if (event.type === 'error') {
            throw new Error(event.data || '流式响应出错')
          }
        }
        
      } catch (error) {
        console.error('流式请求失败:', error)
        messages.value[aiMessageIndex].content = `错误: ${error.message}`
        connectionStatus.value = '错误'
        ElMessage.error(`请求失败: ${error.message}`)
      } finally {
        isStreaming.value = false
        setTimeout(() => {
          if (connectionStatus.value !== '错误') {
            connectionStatus.value = '就绪'
          }
        }, 2000)
      }
    }
    
    return {
      messages,
      inputText,
      isStreaming,
      deepThinkingMode,
      currentSessionId,
      connectionStatus,
      formatMessage,
      sendMessage
    }
  }
}
</script>

<style scoped>
.stream-test-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
}

.chat-area {
  height: 400px;
  overflow-y: auto;
  border: 1px solid #ddd;
  padding: 15px;
  margin-bottom: 20px;
  background: #f9f9f9;
}

.message {
  margin-bottom: 15px;
  padding: 10px;
  border-radius: 8px;
}

.message.user {
  background: #007bff;
  color: white;
  margin-left: 20%;
  text-align: right;
}

.message.assistant {
  background: #28a745;
  color: white;
  margin-right: 20%;
}

.thinking-time {
  font-size: 0.9em;
  opacity: 0.8;
  margin-left: 10px;
}

.streaming-indicator {
  display: flex;
  align-items: center;
  gap: 5px;
  color: #666;
  font-style: italic;
}

.cursor {
  animation: blink 1s infinite;
}

@keyframes blink {
  0%, 50% { opacity: 1; }
  51%, 100% { opacity: 0; }
}

.input-area {
  border: 1px solid #ddd;
  padding: 15px;
  border-radius: 8px;
}

.mode-toggle {
  margin-bottom: 10px;
}

.input-row {
  display: flex;
  gap: 10px;
}

.input-row input {
  flex: 1;
  padding: 8px 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
}

.input-row button {
  padding: 8px 16px;
  background: #007bff;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.input-row button:disabled {
  background: #6c757d;
  cursor: not-allowed;
}

.status {
  margin-top: 15px;
  padding: 10px;
  background: #f8f9fa;
  border-radius: 4px;
  font-size: 0.9em;
  color: #666;
}

.status div {
  margin: 2px 0;
}

.thinking-process {
  background: rgba(255, 255, 255, 0.2);
  padding: 8px;
  margin: 8px 0;
  border-radius: 4px;
  border-left: 3px solid #ffc107;
  font-style: italic;
}
</style> 