<template>
  <div class="chat-input">
    <div class="input-container">
      <!-- 深度思考模式开关 -->
      <div class="thinking-mode-toggle">
        <button 
          class="deep-thinking-btn" 
          :class="{ 'active': deepThinkingMode }"
          @click="handleToggleDeepThinking" 
          :title="deepThinkingMode ? '关闭深度思考模式' : '开启深度思考模式'">
          <img 
            src="@/views/student/AIChat/AI助手头像/深度思考.png" 
            alt="深度思考" 
            class="deep-thinking-icon" />
        </button>
        <span class="thinking-mode-label" :class="{ 'active': deepThinkingMode }">
          {{ deepThinkingMode ? '深度思考' : '快速模式' }}
        </span>
      </div>
      
      <!-- 输入框 -->
      <div class="input-wrapper">
        <textarea
          ref="textareaRef"
          v-model="inputText"
          :placeholder="placeholder"
          :disabled="disabled"
          class="input-field"
          rows="1"
          @keydown="handleKeydown"
          @input="handleInput"
          @focus="handleFocus"
          @blur="handleBlur"></textarea>
        
        <!-- 发送按钮 -->
        <button 
          :disabled="!canSend"
          class="send-btn"
          :class="{ 'send-btn-active': canSend }"
          @click="handleSend">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none">
            <path d="M22 2L2 8.67L9.33 12L13 19.33L22 2Z" fill="currentColor"/>
            <path d="M9.33 12L22 2L13 19.33" stroke="currentColor" stroke-width="1" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </button>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, computed, nextTick } from 'vue'

export default {
  name: 'ChatInput',
  props: {
    disabled: {
      type: Boolean,
      default: false
    },
    deepThinkingMode: {
      type: Boolean,
      default: false
    }
  },
  emits: ['send', 'toggle-deep-thinking'],
  setup(props, { emit }) {
    const inputText = ref('')
    const textareaRef = ref(null)
    const isFocused = ref(false)
    
    const placeholder = computed(() => {
      return props.disabled ? '正在思考中...' : '给 GUET饭小团 发送消息'
    })
    
    const canSend = computed(() => {
      return !props.disabled && inputText.value.trim().length > 0
    })
    
    // 自动调整高度
    const adjustHeight = () => {
      nextTick(() => {
        if (textareaRef.value) {
          textareaRef.value.style.height = 'auto'
          const scrollHeight = textareaRef.value.scrollHeight
          const maxHeight = 120 // 最大高度
          textareaRef.value.style.height = Math.min(scrollHeight, maxHeight) + 'px'
        }
      })
    }
    
    const handleInput = () => {
      adjustHeight()
    }
    
    const handleKeydown = (event) => {
      if (event.key === 'Enter' && !event.shiftKey) {
        event.preventDefault()
        handleSend()
      }
    }
    
    const handleSend = () => {
      if (canSend.value) {
        const text = inputText.value.trim()
        inputText.value = ''
        emit('send', text)
        
        // 重置高度
        nextTick(() => {
          if (textareaRef.value) {
            textareaRef.value.style.height = 'auto'
          }
        })
      }
    }
    
    const handleFocus = () => {
      isFocused.value = true
    }
    
    const handleBlur = () => {
      isFocused.value = false
    }
    
    const handleToggleDeepThinking = () => {
      emit('toggle-deep-thinking')
    }
    
    return {
      inputText,
      textareaRef,
      isFocused,
      placeholder,
      canSend,
      handleInput,
      handleKeydown,
      handleSend,
      handleFocus,
      handleBlur,
      handleToggleDeepThinking
    }
  }
}
</script>

<style scoped>
.chat-input {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: #ffffff;
  border-top: 1px solid #e5e5e5;
  padding: 12px 16px;
  padding-bottom: calc(12px + env(safe-area-inset-bottom));
  z-index: 1000;
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
  box-shadow: 0 -2px 8px rgba(0, 0, 0, 0.1);
}

.input-container {
  max-width: 100%;
  margin: 0 auto;
}

.input-wrapper {
  display: flex;
  align-items: flex-end;
  gap: 8px;
  background: white;
  border: 1px solid #e5e5e5;
  border-radius: 20px;
  padding: 8px 12px;
  transition: all 0.2s ease;
  position: relative;
}

.input-wrapper:focus-within {
  border-color: #007AFF;
  box-shadow: 0 0 0 3px rgba(0, 122, 255, 0.1);
}

.input-field {
  flex: 1;
  border: none;
  outline: none;
  resize: none;
  font-size: 15px;
  line-height: 1.4;
  color: #333;
  background: transparent;
  min-height: 20px;
  max-height: 120px;
  padding: 4px 0;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
}

.input-field::placeholder {
  color: #999;
}

.input-field:disabled {
  color: #999;
  cursor: not-allowed;
}

.send-btn {
  width: 32px;
  height: 32px;
  border: none;
  background: #e5e5e5;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s ease;
  color: #999;
  flex-shrink: 0;
}

.send-btn:disabled {
  cursor: not-allowed;
  opacity: 0.6;
}

.send-btn-active {
  background: #007AFF;
  color: white;
}

.send-btn-active:hover {
  background: #0051D0;
  transform: scale(1.05);
}

.send-btn-active:active {
  transform: scale(0.95);
}

/* 响应式适配 */
@media (max-width: 480px) {
  .chat-input {
    padding: 8px 12px;
    padding-bottom: calc(8px + env(safe-area-inset-bottom)); /* 移动端减少底部间距 */
  }
  
  .input-wrapper {
    padding: 6px 10px;
    border-radius: 18px;
  }
  
  .input-field {
    font-size: 16px; /* iOS防缩放 */
  }
  
  .send-btn {
    width: 28px;
    height: 28px;
  }
  
  .send-btn svg {
    width: 16px;
    height: 16px;
  }
}

/* 键盘弹起时的适配 */
@media (max-width: 480px) and (max-height: 600px) {
  .chat-input {
    padding: 6px 10px;
    padding-bottom: calc(6px + env(safe-area-inset-bottom));
  }
}

/* 防止输入框在iOS上缩放 */
@supports (-webkit-touch-callout: none) {
  .input-field {
    font-size: 16px;
  }
}

@media (max-width: 480px) and (-webkit-min-device-pixel-ratio: 2) {
  .input-field {
    font-size: 16px;
  }
}

/* 滚动条样式 */
.input-field::-webkit-scrollbar {
  width: 4px;
}

.input-field::-webkit-scrollbar-track {
  background: transparent;
}

.input-field::-webkit-scrollbar-thumb {
  background: rgba(0, 0, 0, 0.2);
  border-radius: 2px;
}

/* 深度思考模式开关样式 */
.thinking-mode-toggle {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
  padding: 0 4px;
}

.deep-thinking-btn {
  width: 32px;
  height: 32px;
  border: none;
  background: #f5f5f5;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #666;
  cursor: pointer;
  transition: all 0.2s ease;
  flex-shrink: 0;
}

.deep-thinking-btn.active {
  background: #007AFF;
  color: white;
  box-shadow: 0 2px 8px rgba(0, 122, 255, 0.3);
}

.deep-thinking-btn:hover:not(.active) {
  background: #e8e8e8;
  color: #333;
}

.deep-thinking-btn:active {
  transform: scale(0.95);
}

.deep-thinking-icon {
  width: 16px;
  height: 16px;
  object-fit: contain;
  transition: all 0.2s ease;
  opacity: 0.8;
}

.deep-thinking-btn.active .deep-thinking-icon {
  opacity: 1;
  filter: brightness(0) invert(1); /* 在激活状态下将图标变为白色 */
}

.deep-thinking-btn:hover:not(.active) .deep-thinking-icon {
  opacity: 1;
}

.thinking-mode-label {
  font-size: 13px;
  color: #666;
  font-weight: 500;
  transition: all 0.2s ease;
  user-select: none;
}

.thinking-mode-label.active {
  color: #007AFF;
  font-weight: 600;
}

/* 移动端优化 */
@media (max-width: 480px) {
  .thinking-mode-toggle {
    margin-bottom: 6px;
    padding: 0 2px;
  }
  
  .deep-thinking-btn {
    width: 28px;
    height: 28px;
  }
  
  .deep-thinking-icon {
    width: 14px;
    height: 14px;
  }
  
  .thinking-mode-label {
    font-size: 12px;
  }
}
</style> 