<template>
  <div class="message-item" :class="messageRole">
    <!-- 用户消息 -->
    <div v-if="message.role === 'user'" class="user-message">
      <div class="message-bubble user-bubble">
        {{ message.content }}
      </div>
    </div>

    <!-- AI消息 -->
    <div v-else class="assistant-message">
      <!-- AI头像 -->
      <div class="avatar">
        <img src="@/img/AI助手头像/GUET饭堂智能助手头像.png" alt="AI" />
      </div>
      
      <!-- 消息内容 -->
      <div class="message-content">
        <!-- 思考状态 -->
        <div v-if="message.thinkingTime" class="thinking-status">
          已深度思考（用时 {{ message.thinkingTime }} 秒）
        </div>
        
        <!-- 思考过程区域 -->
        <div v-if="hasThinkingContent && deepThinkingMode" class="thinking-section">
          <button @click="toggleThinking" class="thinking-toggle">
            <svg width="12" height="12" viewBox="0 0 24 24" fill="none" :style="{ transform: showThinking ? 'rotate(90deg)' : 'rotate(0deg)' }">
              <path d="M9 18L15 12L9 6" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
            {{ showThinking ? '收起' : '查看' }}思考过程
          </button>
          
          <div v-show="showThinking" class="thinking-content">
            <div class="thinking-text">
              {{ displayedThinking }}<span class="cursor" v-if="isTypingThinking">|</span>
            </div>
            <div class="thinking-controls" v-if="hasThinkingContent">
              <button @click="skipThinkingAnimation" class="control-btn" :disabled="!isTypingThinking">
                跳过动画
              </button>
              <button @click="toggleTypingSpeed" class="control-btn">
                {{ typingSpeed === 50 ? '2x速度' : '正常速度' }}
              </button>
            </div>
          </div>
        </div>
        
        <!-- 最终回答 -->
        <div class="answer-section">
          <div class="message-text">
            <span v-html="formattedAnswer"></span><span class="cursor" v-if="isTypingAnswer">|</span>
          </div>
        </div>
        
        <!-- 操作按钮 -->
        <div class="message-actions">
          <button 
            class="action-btn"
            @click="handleCopy"
            title="复制">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none">
              <path d="M8 2V5H16V2H8Z" stroke="currentColor" stroke-width="1.5" fill="none"/>
              <path d="M8 4H16C17.1046 4 18 4.89543 18 6V20C18 21.1046 17.1046 22 16 22H8C6.89543 22 6 21.1046 6 20V6C6 4.89543 6.89543 4 8 4Z" stroke="currentColor" stroke-width="1.5" fill="none"/>
            </svg>
          </button>
          
          <button 
            class="action-btn"
            @click="handleRegenerate"
            title="重新生成">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none">
              <path d="M21 12C21 16.9706 16.9706 21 12 21C7.02944 21 3 16.9706 3 12C3 7.02944 7.02944 3 12 3C16.9706 3 21 7.02944 21 12Z" stroke="currentColor" stroke-width="1.5"/>
              <path d="M12 8V12L15 15" stroke="currentColor" stroke-width="1.5"/>
            </svg>
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted, onUnmounted } from 'vue'

export default {
  name: 'MessageItem',
  props: {
    message: {
      type: Object,
      required: true
    },
    deepThinkingMode: {
      type: Boolean,
      default: false
    }
  },
  emits: ['copy', 'regenerate'],
  setup(props, { emit }) {
    // 响应式数据
    const showThinking = ref(false)
    const isTypingThinking = ref(false)
    const isTypingAnswer = ref(false)
    const displayedThinking = ref('')
    const displayedAnswer = ref('')
    const typingSpeed = ref(50)
    const thinkingTimer = ref(null)
    const answerTimer = ref(null)
    const isStreamingMode = ref(false)
    const streamingContent = ref('')
    const displayedStreamingContent = ref('') // 用于流式打字机显示的内容
    const streamingTypingSpeed = ref(50) // 优化流式打字机速度到30ms，提升响应体验
    
    // 解析消息内容
    const parseMessageContent = () => {
      const content = props.message.content || ''
      const thinkMatch = content.match(/<think>([\s\S]*?)<\/think>/i)
      const thinkingContent = thinkMatch ? thinkMatch[1].trim() : ''
      const finalAnswer = content.replace(/<think>[\s\S]*?<\/think>/gi, '').trim()
      
      return { thinkingContent, finalAnswer }
    }
    
    const { thinkingContent, finalAnswer } = parseMessageContent()
    
    // 计算属性
    const messageRole = computed(() => {
      return props.message.role === 'user' ? 'user-message-item' : 'assistant-message-item'
    })
    
    const hasThinkingContent = computed(() => {
      return thinkingContent.length > 0 && props.deepThinkingMode
    })
    
    const formattedAnswer = computed(() => {
      // 流式模式使用displayedStreamingContent，非流式使用displayedAnswer
      const content = isStreamingMode.value ? displayedStreamingContent.value : displayedAnswer.value
      return content
        .replace(/\n/g, '<br>')
        .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
        .replace(/\*(.*?)\*/g, '<em>$1</em>')
        .replace(/```([\s\S]*?)```/g, '<pre><code>$1</code></pre>')
        .replace(/`([^`]*)`/g, '<code>$1</code>')
    })
    
    // 流式更新内容
    const updateStreamingContent = (content) => {
      console.log('🔄 MessageItem接收到updateStreamingContent调用:', {
        newContentLength: content.length,
        currentDisplayedLength: displayedStreamingContent.value.length,
        isStreamingMode: isStreamingMode.value,
        isTypingAnswer: isTypingAnswer.value
      })
      
      streamingContent.value = content
      isStreamingMode.value = true
      
      // 只有在没有进行打字动画时才启动新的打字机效果
      if (!isTypingAnswer.value) {
        startStreamingTypeWriter()
      } else {
        console.log('⏳ 打字机正在运行，跳过本次启动')
      }
    }
    
    // 流式打字机动画
    const startStreamingTypeWriter = () => {
      if (!streamingContent.value) {
        console.log('⚠️ startStreamingTypeWriter: 没有内容')
        return
      }
      
      // 计算需要新增显示的内容
      const currentDisplayedLength = displayedStreamingContent.value.length
      const totalContentLength = streamingContent.value.length
      
      if (currentDisplayedLength >= totalContentLength) {
        console.log('⚠️ startStreamingTypeWriter: 内容已全部显示')
        return
      }
      
      console.log('⌨️ 开始流式打字机效果:', {
        totalLength: totalContentLength,
        displayedLength: currentDisplayedLength,
        remainingLength: totalContentLength - currentDisplayedLength,
        typingSpeed: streamingTypingSpeed.value
      })
      
      // 清除之前的定时器
      if (answerTimer.value) {
        clearInterval(answerTimer.value)
      }
      
      isTypingAnswer.value = true
      
      answerTimer.value = setInterval(() => {
        const currentLength = displayedStreamingContent.value.length
        if (currentLength < streamingContent.value.length) {
          // 按2-3字符组添加内容，提升显示速度
          const charsToAdd = Math.min(3, streamingContent.value.length - currentLength)
          displayedStreamingContent.value = streamingContent.value.substring(0, currentLength + charsToAdd)
        } else {
          // 打字完成
          clearInterval(answerTimer.value)
          answerTimer.value = null
          isTypingAnswer.value = false
          console.log('✅ 打字机动画完成')
        }
      }, streamingTypingSpeed.value)
    }
    
    // 完成流式更新
    const completeStreaming = () => {
      console.log('🎬 MessageItem接收到completeStreaming调用:', {
        streamingContentLength: streamingContent.value.length,
        displayedStreamingContentLength: displayedStreamingContent.value.length,
        isStreamingMode: isStreamingMode.value
      })
      
      // 确保所有内容都显示完毕
      if (displayedStreamingContent.value !== streamingContent.value) {
        console.log('🔄 更新显示内容到最终状态')
        displayedStreamingContent.value = streamingContent.value
      }
      
      // 清除打字动画
      if (answerTimer.value) {
        clearInterval(answerTimer.value)
        answerTimer.value = null
      }
      isTypingAnswer.value = false
      
      isStreamingMode.value = false
      displayedAnswer.value = streamingContent.value
      
      // 重新解析内容，因为可能包含思考过程
      const parsed = parseMessageContent()
      if (parsed.thinkingContent && props.deepThinkingMode) {
        displayedThinking.value = parsed.thinkingContent
      }
      
      console.log('✅ 流式更新完成')
    }
    
    // 打字机动画函数
    const startTypeWriter = (text, targetRef, isTypingRef, speed, callback) => {
      if (!text) {
        if (callback) callback()
        return
      }
      
      let index = 0
      targetRef.value = ''
      isTypingRef.value = true
      
      const timer = setInterval(() => {
        if (index < text.length) {
          targetRef.value += text[index]
          index++
        } else {
          clearInterval(timer)
          isTypingRef.value = false
          if (callback) callback()
        }
      }, speed)
      
      return timer
    }
    
    // 开始思考过程动画
    const startThinkingAnimation = () => {
      if (!thinkingContent) return
      
      // 根据深度思考模式调整动画速度
      const animationSpeed = props.deepThinkingMode ? 30 : typingSpeed.value
      
      thinkingTimer.value = startTypeWriter(
        thinkingContent, 
        displayedThinking, 
        isTypingThinking, 
        animationSpeed,
        () => {
          // 思考完成后，开始显示回答
          setTimeout(() => {
            if (!isStreamingMode.value) {
              startAnswerAnimation()
            }
          }, props.deepThinkingMode ? 800 : 500)
        }
      )
    }
    
    // 开始回答动画
    const startAnswerAnimation = () => {
      if (!finalAnswer || isStreamingMode.value) return
      
      // 深度思考模式使用更慢的速度展示最终答案
      const animationSpeed = props.deepThinkingMode ? 40 : typingSpeed.value
      
      answerTimer.value = startTypeWriter(
        finalAnswer, 
        displayedAnswer, 
        isTypingAnswer, 
        animationSpeed
      )
    }
    
    // 切换思考过程显示
    const toggleThinking = () => {
      showThinking.value = !showThinking.value
      
      if (showThinking.value && displayedThinking.value === '') {
        // 第一次展开，开始动画
        startThinkingAnimation()
      }
    }
    
    // 跳过思考动画
    const skipThinkingAnimation = () => {
      if (thinkingTimer.value) {
        clearInterval(thinkingTimer.value)
        thinkingTimer.value = null
        isTypingThinking.value = false
        displayedThinking.value = thinkingContent
        
        // 立即开始回答动画
        setTimeout(() => {
          if (!isStreamingMode.value) {
            startAnswerAnimation()
          }
        }, 100)
      }
    }
    
    // 跳过回答动画
    const skipAnswerAnimation = () => {
      if (answerTimer.value) {
        clearInterval(answerTimer.value)
        answerTimer.value = null
        isTypingAnswer.value = false
        displayedAnswer.value = finalAnswer
      }
    }
    
    // 切换打字速度
    const toggleTypingSpeed = () => {
      typingSpeed.value = typingSpeed.value === 50 ? 25 : 50
    }
    
    // 复制消息
    const handleCopy = () => {
      const content = isStreamingMode.value ? streamingContent.value : finalAnswer
      emit('copy', content)
    }
    
    // 重新生成消息
    const handleRegenerate = () => {
      emit('regenerate', props.message.id)
    }
    
    // 清理定时器
    const clearTimers = () => {
      if (thinkingTimer.value) {
        clearInterval(thinkingTimer.value)
        thinkingTimer.value = null
      }
      if (answerTimer.value) {
        clearInterval(answerTimer.value)
        answerTimer.value = null
      }
    }
    
    // 组件挂载时的初始化
    onMounted(() => {
      // 区分历史消息和新消息 - 优先检查isStreaming标识
      const isHistoryMessage = props.message.isStreaming === false && props.message.content
      
      console.log('🚀 MessageItem挂载初始化:', {
        messageId: props.message.id,
        role: props.message.role,
        hasContent: !!props.message.content,
        isStreaming: props.message.isStreaming,
        isHistoryMessage,
        contentLength: props.message.content?.length || 0
      })
      
      if (props.message.role === 'assistant') {
        if (isHistoryMessage) {
          // 历史消息直接显示全部内容，不需要动画
          console.log('📚 识别为历史消息，直接显示完整内容')
          displayedAnswer.value = finalAnswer
          if (hasThinkingContent.value) {
            displayedThinking.value = thinkingContent
          }
        } else if (props.message.isStreaming === true) {
          // 流式消息，等待流式更新方法调用
          console.log('🌊 识别为流式消息，等待流式更新调用')
          isStreamingMode.value = true
        } else if (!isStreamingMode.value) {
          // 新消息且不是流式模式，开始打字机动画
          console.log('✨ 识别为新消息，准备开始动画')
          if (hasThinkingContent.value && showThinking.value) {
            // 如果有思考内容且正在显示，先显示思考过程
            setTimeout(() => {
              startThinkingAnimation()
            }, 300)
          } else {
            // 直接显示答案动画
            setTimeout(() => {
              startAnswerAnimation()
            }, 300)
          }
        }
      }
    })
    
    // 组件卸载时清理
    onUnmounted(() => {
      clearTimers()
    })
    
    // 暴露方法给父组件
    return {
      showThinking,
      isTypingThinking,
      isTypingAnswer,
      displayedThinking,
      displayedAnswer,
      streamingContent,
      isStreamingMode,
      typingSpeed,
      messageRole,
      hasThinkingContent,
      formattedAnswer,
      toggleThinking,
      skipThinkingAnimation,
      skipAnswerAnimation,
      toggleTypingSpeed,
      handleCopy,
      handleRegenerate,
      updateStreamingContent,
      completeStreaming
    }
  }
}
</script>

<style scoped>
.message-item {
  padding: 8px 16px;
  animation: slideInUp 0.3s ease;
}

@keyframes slideInUp {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 用户消息 */
.user-message {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 16px;
}

.user-bubble {
  background: #007AFF;
  color: white;
  max-width: 70%;
  padding: 12px 16px;
  border-radius: 18px 18px 4px 18px;
  font-size: 15px;
  line-height: 1.4;
  word-wrap: break-word;
  box-shadow: 0 2px 8px rgba(0, 122, 255, 0.2);
}

/* AI消息 */
.assistant-message {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  margin-bottom: 16px;
}

.avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  overflow: hidden;
  flex-shrink: 0;
  margin-top: 4px;
}

.avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.message-content {
  flex: 1;
  max-width: calc(100% - 40px);
}

.thinking-status {
  font-size: 12px;
  color: #666;
  margin-bottom: 6px;
  font-style: italic;
}

.assistant-bubble {
  background: white;
  color: #333;
  padding: 12px 16px;
  border-radius: 18px 18px 18px 4px;
  font-size: 15px;
  line-height: 1.5;
  word-wrap: break-word;
  border: 1px solid #e5e5e5;
  position: relative;
}

.message-text {
  margin-bottom: 8px;
}

.message-text:last-child {
  margin-bottom: 0;
}

.message-actions {
  display: flex;
  gap: 8px;
  opacity: 0;
  transition: opacity 0.2s ease;
  margin-top: 8px;
}

.assistant-bubble:hover .message-actions {
  opacity: 1;
}

.action-btn {
  width: 28px;
  height: 28px;
  border: none;
  background: #f5f5f5;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #666;
  cursor: pointer;
  transition: all 0.2s ease;
}

.action-btn:hover {
  background: #e5e5e5;
  color: #333;
}

.action-btn:active {
  transform: scale(0.95);
}

/* 响应式适配 */
@media (max-width: 480px) {
  .message-item {
    padding: 6px 12px;
  }
  
  .user-bubble {
    max-width: 80%;
    padding: 10px 14px;
    font-size: 14px;
    border-radius: 16px 16px 4px 16px;
  }
  
  .assistant-bubble {
    padding: 10px 14px;
    font-size: 14px;
    border-radius: 16px 16px 16px 4px;
  }
  
  .avatar {
    width: 28px;
    height: 28px;
  }
  
  .thinking-status {
    font-size: 11px;
  }
  
  .action-btn {
    width: 24px;
    height: 24px;
  }
  
  .action-btn svg {
    width: 14px;
    height: 14px;
  }
}

/* 文本样式 */
.message-text :deep(strong) {
  font-weight: 600;
}

.message-text :deep(em) {
  font-style: italic;
  color: #666;
}

/* 长文本处理 */
.message-text {
  word-break: break-word;
  white-space: pre-wrap;
}

/* 选中文本样式 */
.message-text::selection {
  background: rgba(0, 122, 255, 0.2);
}

/* 思考过程样式 */
.thinking-section {
  margin-bottom: 12px;
  border-left: 3px solid #e0e0e0;
  padding-left: 12px;
}

.thinking-toggle {
  display: flex;
  align-items: center;
  gap: 6px;
  background: none;
  border: none;
  color: #666;
  font-size: 13px;
  cursor: pointer;
  padding: 6px 0;
  transition: color 0.2s ease;
}

.thinking-toggle:hover {
  color: #007AFF;
}

.thinking-toggle svg {
  transition: transform 0.2s ease;
}

.thinking-content {
  margin-top: 8px;
  padding: 12px;
  background: #f8f9fa;
  border-radius: 8px;
  border: 1px solid #e5e5e5;
}

.thinking-text {
  font-size: 13px;
  line-height: 1.5;
  color: #666;
  font-style: italic;
  margin-bottom: 8px;
  white-space: pre-wrap;
  word-break: break-word;
}

.thinking-controls {
  display: flex;
  gap: 8px;
  margin-top: 12px;
}

.control-btn {
  padding: 4px 8px;
  font-size: 11px;
  background: #fff;
  border: 1px solid #ddd;
  border-radius: 4px;
  color: #666;
  cursor: pointer;
  transition: all 0.2s ease;
}

.control-btn:hover:not(:disabled) {
  background: #007AFF;
  color: white;
  border-color: #007AFF;
}

.control-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.answer-section {
  /* 最终回答区域样式 */
}

/* 打字机光标动画 */
.cursor {
  display: inline-block;
  background-color: #007AFF;
  width: 2px;
  animation: blink 1s infinite;
  margin-left: 1px;
}

@keyframes blink {
  0%, 50% { opacity: 1; }
  51%, 100% { opacity: 0; }
}

/* 响应式适配 - 思考过程 */
@media (max-width: 480px) {
  .thinking-section {
    margin-bottom: 10px;
    padding-left: 8px;
  }
  
  .thinking-toggle {
    font-size: 12px;
    padding: 4px 0;
  }
  
  .thinking-content {
    padding: 8px;
    margin-top: 6px;
  }
  
  .thinking-text {
    font-size: 12px;
  }
  
  .thinking-controls {
    gap: 6px;
    margin-top: 8px;
  }
  
  .control-btn {
    padding: 3px 6px;
    font-size: 10px;
  }
}
</style> 