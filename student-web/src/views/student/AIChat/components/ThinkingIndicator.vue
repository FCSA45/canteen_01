<template>
  <div class="thinking-indicator">
    <!-- 思考内容 - 移除AI头像，直接显示思考状态 -->
    <div class="thinking-content">
      <div class="thinking-bubble">
        <div class="thinking-dots">
          <span class="dot"></span>
          <span class="dot"></span>
          <span class="dot"></span>
        </div>
        <div class="thinking-text">
          正在深度思考（{{ thinkingTime }}秒）...
        </div>
        <!-- 添加取消按钮 -->
        <div class="thinking-actions">
          <button class="cancel-btn" @click="handleCancel" title="取消AI请求">
            ✕ 取消
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'ThinkingIndicator',
  props: {
    thinkingTime: {
      type: Number,
      default: 0
    }
  },
  emits: ['cancel'],
  methods: {
    handleCancel() {
      this.$emit('cancel')
    }
  }
}
</script>

<style scoped>
.thinking-indicator {
  display: flex;
  align-items: flex-start;
  justify-content: flex-start;
  padding: 0 16px 16px 48px; /* 左边距与MessageItem的头像对齐 */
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

.thinking-content {
  flex: 1;
  max-width: calc(100% - 40px);
}

.thinking-bubble {
  background: #f8f9fa;
  border: 1px solid #e9ecef;
  border-radius: 18px 18px 18px 4px;
  padding: 12px 16px;
  position: relative;
  display: inline-block;
}

.thinking-dots {
  display: flex;
  gap: 4px;
  margin-bottom: 8px;
}

.dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #007AFF;
  animation: thinking 1.4s ease-in-out infinite both;
}

.dot:nth-child(1) {
  animation-delay: -0.32s;
}

.dot:nth-child(2) {
  animation-delay: -0.16s;
}

.dot:nth-child(3) {
  animation-delay: 0s;
}

@keyframes thinking {
  0%, 80%, 100% {
    transform: scale(0.8);
    opacity: 0.5;
  }
  40% {
    transform: scale(1);
    opacity: 1;
  }
}

.thinking-text {
  font-size: 14px;
  color: #666;
  font-style: italic;
  margin-bottom: 8px;
}

.thinking-actions {
  display: flex;
  justify-content: flex-end;
}

.cancel-btn {
  background: #ff6b6b;
  border: none;
  color: white;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s ease;
  display: flex;
  align-items: center;
  gap: 4px;
}

.cancel-btn:hover {
  background: #ff5252;
  transform: scale(1.05);
}

.cancel-btn:active {
  transform: scale(0.95);
}

/* 响应式适配 */
@media (max-width: 480px) {
  .thinking-indicator {
    padding: 0 12px 16px 44px;
  }
  
  .thinking-bubble {
    padding: 10px 14px;
    border-radius: 16px 16px 16px 4px;
  }
  
  .thinking-text {
    font-size: 13px;
  }
  
  .dot {
    width: 6px;
    height: 6px;
  }
  
  .cancel-btn {
    padding: 3px 10px;
    font-size: 11px;
  }
}

/* 闪烁效果 */
.thinking-bubble {
  animation: pulse 2s ease-in-out infinite;
}

@keyframes pulse {
  0% {
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  }
  50% {
    box-shadow: 0 4px 8px rgba(0, 122, 255, 0.1);
  }
  100% {
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  }
}
</style> 