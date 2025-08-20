<template>
  <div class="top-navigation">
    <div class="nav-content">
      <!-- 左侧返回按钮 -->
      <div class="nav-left">
        <el-button 
          class="back-button"
          @click="handleBack"
          text
        >
          <el-icon><ArrowLeft /></el-icon>
        </el-button>
      </div>
      
      <!-- 中间标题 -->
      <div class="nav-center">
        <span class="nav-title">{{ shopName }}</span>
      </div>
      
      <!-- 右侧功能图标 -->
      <div class="nav-right">
        <el-button 
          class="nav-icon-button"
          @click="handleSearch"
          text
        >
          <el-icon><Search /></el-icon>
        </el-button>
        
        <el-button 
          class="nav-icon-button"
          @click="handleFavorite"
          text
        >
          <el-icon><Star /></el-icon>
        </el-button>
        
        <el-button 
          class="nav-icon-button"
          @click="handleMessage"
          text
        >
          <el-icon><Message /></el-icon>
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ArrowLeft, Search, Star, Message } from '@element-plus/icons-vue';

const props = defineProps({
  shopName: {
    type: String,
    default: '桂林电子科技大学'
  }
});

const emit = defineEmits(['back', 'search', 'favorite', 'message']);

const handleBack = () => {
  emit('back');
};

const handleSearch = () => {
  emit('search');
};

const handleFavorite = () => {
  emit('favorite');
};

const handleMessage = () => {
  emit('message');
};
</script>

<style scoped>
.top-navigation {
  height: 50px;
  background: linear-gradient(135deg, #8B4513 0%, #D2691E 100%);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.nav-content {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 16px;
  max-width: 100%;
}

.nav-left,
.nav-right {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 0;
}

.nav-center {
  flex: 1;
  display: flex;
  justify-content: center;
  align-items: center;
  margin: 0 16px;
  min-width: 0;
}

.nav-title {
  color: #ffffff;
  font-size: 16px;
  font-weight: 600;
  text-align: center;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 100%;
}

.back-button,
.nav-icon-button {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s ease;
  background: transparent;
  border: none;
  padding: 0;
  min-height: auto;
}

.back-button :deep(.el-icon),
.nav-icon-button :deep(.el-icon) {
  color: #ffffff;
  font-size: 18px;
}

.back-button:hover,
.nav-icon-button:hover {
  background: rgba(255, 255, 255, 0.1);
  transform: scale(1.05);
}

.back-button:active,
.nav-icon-button:active {
  transform: scale(0.95);
}

/* 移动端适配 */
@media screen and (max-width: 480px) {
  .nav-content {
    padding: 0 12px;
  }
  
  .nav-center {
    margin: 0 12px;
  }
  
  .nav-title {
    font-size: 15px;
  }
  
  .back-button,
  .nav-icon-button {
    width: 28px;
    height: 28px;
  }
  
  .back-button :deep(.el-icon),
  .nav-icon-button :deep(.el-icon) {
    font-size: 16px;
  }
}

/* 超小屏幕适配 */
@media screen and (max-width: 360px) {
  .nav-content {
    padding: 0 8px;
  }
  
  .nav-center {
    margin: 0 8px;
  }
  
  .nav-title {
    font-size: 14px;
  }
  
  .nav-right {
    gap: 4px;
  }
}
</style> 