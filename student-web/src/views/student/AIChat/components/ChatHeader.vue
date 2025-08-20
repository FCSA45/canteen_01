<template>
  <div class="chat-header">
    <!-- 左侧返回主页按钮 -->
    <button class="back-btn" @click="handleGoHome" title="返回主页">
      <svg width="20" height="20" viewBox="0 0 24 24" fill="none">
        <path d="M19 12H5M12 19L5 12L12 5" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
      </svg>
    </button>

    <!-- 中间标题 -->
    <h1 class="header-title">{{ currentTitle }}</h1>

    <!-- 右侧菜单和新建按钮 -->
    <div class="header-actions">
      <button class="history-btn" @click="goToHistory" title="聊天记录">
        <svg width="18" height="18" viewBox="0 0 24 24" fill="none">
          <path d="M13 2L3 14H12L11 22L21 10H12L13 2Z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
        </svg>
      </button>
      
      <button class="new-chat-btn" @click="$emit('new-chat')" title="新建对话">
        <svg width="18" height="18" viewBox="0 0 24 24" fill="none">
          <path d="M12 5V19M5 12H19" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
        </svg>
      </button>
    </div>
  </div>
</template>

<script>
export default {
  name: 'ChatHeader',
  props: {
    currentTitle: {
      type: String,
      default: 'GUET饭小团'
    }
  },
  emits: ['new-chat'],
  methods: {
    handleGoHome() {
      // 返回主页
      this.$router.push('/student/home')
    },
    goToHistory() {
      // 跳转到聊天历史页面
      this.$router.push('/student/ai-chat-history')
    }
  }
}
</script>

<style scoped>
.chat-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  background: white;
  border-bottom: 1px solid #e5e5e5;
  height: 56px;
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
}

.back-btn, .history-btn, .new-chat-btn {
  width: 40px;
  height: 40px;
  border: none;
  background: none;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #333;
  cursor: pointer;
  transition: all 0.2s ease;
}

.back-btn:hover, .history-btn:hover, .new-chat-btn:hover {
  background: #f5f5f5;
}

.back-btn:active, .history-btn:active, .new-chat-btn:active {
  background: #e5e5e5;
  transform: scale(0.95);
}

.header-title {
  font-size: 16px;
  font-weight: 500;
  color: #333;
  margin: 0;
  text-align: center;
  flex: 1;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  padding: 0 12px;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

/* 响应式适配 */
@media (max-width: 480px) {
  .chat-header {
    padding: 10px 12px;
    height: 52px;
  }
  
  .back-btn, .history-btn, .new-chat-btn {
    width: 36px;
    height: 36px;
  }
  
  .header-title {
    font-size: 15px;
    padding: 0 8px;
  }
  
  .header-actions {
    gap: 4px;
  }
}
</style> 