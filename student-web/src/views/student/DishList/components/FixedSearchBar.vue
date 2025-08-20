<template>
  <div class="fixed-search-bar" :class="{ 'scrolled': isSearchBarScrolled }">
    <div class="location-display">
      <el-icon><Location /></el-icon>
      <span class="location-name">{{ canteenName || '校园食堂' }}</span>
      <el-icon><ArrowRight /></el-icon>
    </div>
    <!-- 将搜索输入框改为可点击跳转的样式 -->
    <div class="search-input-wrapper" @click="goToSearchPage">
      <div class="search-fake-input">
        <el-icon class="search-icon"><Search /></el-icon>
        <span class="search-placeholder">{{ searchValue || '搜索菜品名称' }}</span>
      </div>
    </div>
    <!-- 快捷操作按钮组 -->
    <div class="quick-actions">
      <el-button 
        class="action-icon-btn traffic-btn" 
        type="primary" 
        circle
        @click="goToTrafficMonitor"
        title="实时客流"
      >
        <el-icon><DataAnalysis /></el-icon>
      </el-button>
      <el-button 
        class="action-icon-btn floor-btn" 
        type="primary" 
        :plain="!isFloorNavVisible"
        circle
        @click="$emit('toggle-floor-nav')"
        title="楼层导航"
      >
        <el-icon><component :is="isFloorNavVisible ? 'ArrowUp' : 'OfficeBuilding'" /></el-icon>
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, watch, onMounted, onUnmounted } from 'vue';
import { useRouter } from 'vue-router';
import { Location, Search, ArrowRight, DataAnalysis, ArrowUp, OfficeBuilding } from '@element-plus/icons-vue';

const router = useRouter();

const props = defineProps({
  searchQuery: {
    type: String,
    default: ''
  },
  canteenName: {
    type: String,
    default: ''
  },
  isFloorNavVisible: {
    type: Boolean,
    default: false
  }
});

const emit = defineEmits(['search', 'traffic-monitor', 'toggle-floor-nav']);

// 本地维护的搜索值，用于在用户输入时更新
const searchValue = ref(props.searchQuery);

// 监听props变化，更新本地值
watch(() => props.searchQuery, (newVal) => {
  searchValue.value = newVal;
});

// 跳转到客流量监控页面 - 直接导航，不触发父组件事件
const goToTrafficMonitor = (event) => {
  event.preventDefault(); // 阻止默认行为
  
  try {
    // 直接导航到CanteenTrafficMonitor组件页面
    router.push({
      path: '/student/traffic-monitor' // 使用path方式，避免name可能的配置问题
    });
  } catch (error) {
    console.error('导航到客流量页面失败:', error);
  }
};

// 跳转到搜索页面
const goToSearchPage = () => {
  router.push({
    path: '/student/dish-list/search',
    query: searchValue.value ? { keyword: searchValue.value } : {}
  });
};

// 向父组件发送搜索事件
const handleSearch = () => {
  if (!searchValue.value.trim()) return;
  emit('search', searchValue.value);
};

// 实时向父组件发送搜索值变化
const onSearchInput = () => {
  emit('search', searchValue.value);
};

// 搜索栏滚动效果
const isSearchBarScrolled = ref(false);
let scrollHandler = null;

onMounted(() => {
  // 初始状态检查
  if (window.scrollY > 10) {
    isSearchBarScrolled.value = true;
  }
  
  // 滚动处理函数
  scrollHandler = function() {
    if (window.scrollY > 5) {
      isSearchBarScrolled.value = true;
    } else {
      isSearchBarScrolled.value = false;
    }
  };
  
  // 添加滚动监听
  window.addEventListener('scroll', scrollHandler, { passive: true });
});

onUnmounted(() => {
  // 移除滚动监听
  if (scrollHandler) {
    window.removeEventListener('scroll', scrollHandler);
  }
});
</script>

<style scoped>
/* Add fixed search bar at the top */
.fixed-search-bar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  background-color: #ffd900; /* 美团黄色 */
  padding: 6px 15px;
  z-index: 1001;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.15);
  transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
  max-height: 48px;
  width: 100%;
  box-sizing: border-box;
}

/* 滚动时的搜索栏样式 - 美团风格 */
.fixed-search-bar.scrolled {
  background-color: rgba(255, 217, 0, 0.98);
  padding: 4px 15px;
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.15);
  max-height: 42px;
}

/* 美团风格的位置显示 */
.location-display {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #333;
  font-size: 14px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  flex: 0 0 auto;
  max-width: 35%;
  background-color: rgba(255, 255, 255, 0.4); /* 增加不透明度提高可读性 */
  padding: 6px 10px;
  border-radius: 16px;
  backdrop-filter: blur(2px);
  -webkit-backdrop-filter: blur(2px);
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.08); /* 轻微增强阴影 */
  transition: all 0.2s ease;
}

.location-display:hover {
  background-color: rgba(255, 255, 255, 0.6); /* 增加悬停状态下的不透明度 */
  transform: translateY(-1px);
}

.location-display .el-icon {
  color: #333; /* 加深图标颜色以提高对比度 */
  font-size: 16px;
}

.location-name {
  font-size: 14px;
  font-weight: 600;
  overflow: hidden;
  text-overflow: ellipsis;
  color: #222; /* 加深文字颜色以提高对比度 */
}

/* 美团风格的搜索框 */
.search-input-wrapper {
  flex: 1;
  margin: 0 12px;
  max-width: 50%;
  transition: all 0.3s ease;
  cursor: pointer;
}

/* 虚拟搜索输入框样式 */
.search-fake-input {
  width: 100%;
  background-color: #fff;
  border-radius: 20px;
  box-shadow: 0 2px 5px rgba(0, 0, 0, 0.08);
  padding: 0 12px;
  height: 40px;
  display: flex;
  align-items: center;
  transition: all 0.3s ease;
}

.search-fake-input:hover {
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.12);
  transform: translateY(-1px);
}

.search-icon {
  color: #666;
  font-size: 16px;
  margin-right: 8px;
}

.search-placeholder {
  color: #999;
  font-size: 14px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* 快捷操作按钮组样式 */
.quick-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-left: 8px;
}

/* 操作图标按钮样式 */
.action-icon-btn {
  width: 36px;
  height: 36px;
  padding: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.action-icon-btn .el-icon {
  font-size: 18px;
  margin: 0;
}

/* 实时客流按钮样式 */
.traffic-btn {
  background-color: #FF6A00; /* 美团橙色 */
  border-color: #FF6A00;
  box-shadow: 0 2px 5px rgba(255, 106, 0, 0.2);
}

.traffic-btn:hover, .traffic-btn:focus {
  background-color: #FF5500;
  border-color: #FF5500;
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(255, 106, 0, 0.3);
}

/* 地图按钮样式 */
.floor-btn {
  background-color: #2C8EFF;
  border-color: #2C8EFF;
  box-shadow: 0 2px 5px rgba(44, 142, 255, 0.2);
}

.floor-btn:hover, .floor-btn:focus {
  background-color: #1A7AE6;
  border-color: #1A7AE6;
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(44, 142, 255, 0.3);
}

.floor-btn[plain] {
  background-color: #fff;
  color: #2C8EFF;
  border-color: #2C8EFF;
}

.floor-btn[plain]:hover, .floor-btn[plain]:focus {
  background-color: #EBF5FF;
  color: #1A7AE6;
  border-color: #1A7AE6;
}

/* 移动响应式调整 */
@media screen and (max-width: 768px) {
  .fixed-search-bar {
    padding: 8px 12px;
  }
  
  /* 添加中等屏幕下的位置显示调整 */
  .location-display {
    padding: 5px 8px;
    background-color: rgba(255, 255, 255, 0.5); /* 在中等屏幕上增加不透明度 */
    max-width: 30%;
  }
  
  .location-name {
    font-weight: 700; /* 增加字体粗细 */
  }
  
  .quick-actions {
    gap: 6px;
  }
  
  .action-icon-btn {
    width: 32px;
    height: 32px;
  }
  
  .action-icon-btn .el-icon {
    font-size: 16px;
  }
  
  .search-fake-input {
    height: 36px;
  }
}

@media screen and (max-width: 480px) {
  .fixed-search-bar {
    padding: 6px 10px;
  }
  
  .quick-actions {
    gap: 4px;
  }
  
  .action-icon-btn {
    width: 30px;
    height: 30px;
  }
  
  .action-icon-btn .el-icon {
    font-size: 14px;
  }
  
  .location-display {
    max-width: 35%; /* 增加位置信息的最大宽度 */
    padding: 4px 7px;
    background-color: rgba(255, 255, 255, 0.65); /* 进一步增加不透明度 */
    box-shadow: 0 1px 4px rgba(0, 0, 0, 0.12); /* 增强阴影效果 */
  }
  
  .location-name {
    font-size: 12px; /* 稍微减小字体大小以适应小屏幕 */
    font-weight: 700; /* 增加字体粗细提高可读性 */
    color: #000; /* 使文字颜色更深，提高在明亮背景下的可读性 */
  }
  
  .location-display .el-icon {
    font-size: 14px; /* 减小图标尺寸 */
    color: #222; /* 加深图标颜色 */
  }
  
  .search-input-wrapper {
    max-width: 40%;
    margin: 0 6px;
  }
  
  .search-fake-input {
    height: 32px;
    padding: 0 8px;
  }
  
  .search-icon {
    font-size: 14px;
    margin-right: 4px;
  }
  
  .search-placeholder {
    font-size: 12px;
  }
}

/* 添加超小屏幕的适配 */
@media screen and (max-width: 360px) {
  .location-display {
    max-width: 40%;
    padding: 3px 6px;
    gap: 4px;
  }
  
  .location-name {
    font-size: 11px;
  }
  
  .location-display .el-icon {
    font-size: 12px;
  }
}
</style> 