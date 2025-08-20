<template>
  <div class="sidebar-container">
    <!-- 遮罩层 -->
    <div 
      v-if="visible" 
      class="sidebar-overlay"
      @click="$emit('update:visible', false)">
    </div>

    <!-- 侧边栏 -->
    <div 
      class="chat-sidebar"
      :class="{ 'sidebar-visible': visible }">
      
      <!-- 侧边栏头部 -->
      <div class="sidebar-header">
        <h3 class="sidebar-title">聊天记录</h3>
        <button 
          class="close-btn"
          @click="$emit('update:visible', false)">
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none">
            <path d="M18 6L6 18M6 6L18 18" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
          </svg>
        </button>
      </div>

      <!-- 历史对话列表 -->
      <div class="chat-list">
        <div 
          v-if="chatHistory.length === 0"
          class="empty-state">
          <p>暂无聊天记录</p>
        </div>
        
        <div 
          v-for="chat in chatHistory"
          :key="chat.id"
          class="chat-item"
          @click="handleSelectChat(chat)">
          
          <div class="chat-item-content">
            <h4 class="chat-title">{{ chat.title }}</h4>
            <p class="chat-preview">{{ chat.lastMessage }}</p>
            <span class="chat-time">{{ formatTime(chat.timestamp) }}</span>
          </div>
          
          <button 
            class="delete-btn"
            @click.stop="handleDeleteChat(chat.id)">
            <svg width="14" height="14" viewBox="0 0 24 24" fill="none">
              <path d="M3 6H21M8 6V4C8 3.44772 8.44772 3 9 3H15C15.5523 3 16 3.44772 16 4V6M19 6V20C19 20.5523 18.5523 21 18 21H6C5.44772 21 5 20.5523 5 20V6H19Z" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
            </svg>
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'ChatSidebar',
  props: {
    visible: {
      type: Boolean,
      default: false
    },
    chatHistory: {
      type: Array,
      default: () => []
    }
  },
  emits: ['update:visible', 'select-chat', 'delete-chat'],
  methods: {
    handleSelectChat(chat) {
      this.$emit('select-chat', chat)
    },
    
    handleDeleteChat(chatId) {
      this.$emit('delete-chat', chatId)
    },
    
    formatTime(timestamp) {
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
        month: 'numeric',
        day: 'numeric'
      })
    }
  }
}
</script>

<style scoped>
.sidebar-container {
  position: relative;
}

.sidebar-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  z-index: 100;
  opacity: 0;
  animation: fadeIn 0.2s ease forwards;
}

@keyframes fadeIn {
  to { opacity: 1; }
}

.chat-sidebar {
  position: fixed;
  top: 0;
  left: 0;
  bottom: 0;
  width: 280px;
  background: white;
  z-index: 101;
  transform: translateX(-100%);
  transition: transform 0.3s ease;
  display: flex;
  flex-direction: column;
  border-right: 1px solid #e5e5e5;
}

.sidebar-visible {
  transform: translateX(0);
}

.sidebar-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px;
  border-bottom: 1px solid #e5e5e5;
  background: #f8f9fa;
}

.sidebar-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0;
}

.close-btn {
  width: 32px;
  height: 32px;
  border: none;
  background: none;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #666;
  cursor: pointer;
  transition: all 0.2s ease;
}

.close-btn:hover {
  background: #e5e5e5;
  color: #333;
}

.chat-list {
  flex: 1;
  overflow-y: auto;
  padding: 8px 0;
}

.empty-state {
  text-align: center;
  padding: 40px 20px;
  color: #999;
}

.empty-state p {
  margin: 0;
  font-size: 14px;
}

.chat-item {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  cursor: pointer;
  transition: background 0.2s ease;
  border-bottom: 1px solid #f0f0f0;
}

.chat-item:hover {
  background: #f8f9fa;
}

.chat-item:active {
  background: #e5e5e5;
}

.chat-item-content {
  flex: 1;
  min-width: 0;
}

.chat-title {
  font-size: 14px;
  font-weight: 500;
  color: #333;
  margin: 0 0 4px 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.chat-preview {
  font-size: 12px;
  color: #666;
  margin: 0 0 4px 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  line-height: 1.3;
}

.chat-time {
  font-size: 11px;
  color: #999;
}

.delete-btn {
  width: 28px;
  height: 28px;
  border: none;
  background: none;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #999;
  cursor: pointer;
  transition: all 0.2s ease;
  opacity: 0;
  margin-left: 8px;
}

.chat-item:hover .delete-btn {
  opacity: 1;
}

.delete-btn:hover {
  background: #ffe6e6;
  color: #e74c3c;
}

/* 滚动条样式 */
.chat-list::-webkit-scrollbar {
  width: 4px;
}

.chat-list::-webkit-scrollbar-track {
  background: transparent;
}

.chat-list::-webkit-scrollbar-thumb {
  background: rgba(0, 0, 0, 0.1);
  border-radius: 2px;
}

/* 响应式适配 */
@media (max-width: 480px) {
  .chat-sidebar {
    width: 260px;
  }
  
  .sidebar-header {
    padding: 12px;
  }
  
  .sidebar-title {
    font-size: 15px;
  }
  
  .chat-item {
    padding: 10px 12px;
  }
  
  .chat-title {
    font-size: 13px;
  }
  
  .chat-preview {
    font-size: 11px;
  }
  
  .chat-time {
    font-size: 10px;
  }
}
</style> 