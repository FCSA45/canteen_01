<template>
  <div class="category-sidebar" ref="sidebarContainer">
    <div class="category-list">
      <div
        v-for="category in categories"
        :key="category.id"
        class="category-item"
        :class="{ 
          active: activeCategory === category.id,
          activity: category.isActivity 
        }"
        @click="handleCategoryClick(category.id)"
      >
        <!-- 分类图标 -->
        <div class="category-icon" v-if="category.isActivity">
          <el-icon><Lightning /></el-icon>
        </div>
        
        <!-- 激活圆点 -->
        <div class="active-dot" v-if="category.isActive && !category.isActivity"></div>
        
        <!-- 分类名称 -->
        <span class="category-name">{{ category.name }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, watch, nextTick } from 'vue';
import { Lightning } from '@element-plus/icons-vue';

const props = defineProps({
  categories: {
    type: Array,
    required: true
  },
  activeCategory: {
    type: String,
    required: true
  }
});

const emit = defineEmits(['category-change']);

// 侧边栏容器引用
const sidebarContainer = ref(null);

const handleCategoryClick = (categoryId) => {
  if (categoryId !== props.activeCategory) {
    emit('category-change', categoryId, 'click');
  }
};

// 滚动到激活的分类项
const scrollToActiveCategory = () => {
  nextTick(() => {
    if (!sidebarContainer.value) return;
    
    const activeItem = sidebarContainer.value.querySelector('.category-item.active');
    if (activeItem) {
      const container = sidebarContainer.value;
      const containerHeight = container.clientHeight;
      const itemTop = activeItem.offsetTop;
      const itemHeight = activeItem.clientHeight;
      
      // 计算滚动位置，让激活项居中显示
      const scrollTop = itemTop - (containerHeight / 2) + (itemHeight / 2);
      
      container.scrollTo({
        top: Math.max(0, scrollTop),
        behavior: 'smooth'
      });
    }
  });
};

// 监听activeCategory变化，自动滚动到对应分类
watch(() => props.activeCategory, () => {
  scrollToActiveCategory();
}, { immediate: false });
</script>

<style scoped>
.category-sidebar {
  width: 120px;
  background: #ffffff;
  border-right: 1px solid #f0f0f0;
  flex-shrink: 0;
  height: 100%;
  overflow-y: auto;
  overflow-x: hidden;
  display: flex;
  flex-direction: column;
  -webkit-overflow-scrolling: touch;
  position: relative;
}

.category-list {
  display: flex;
  flex-direction: column;
  padding-bottom: 10px;
}

.category-item {
  position: relative;
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 16px 12px;
  cursor: pointer;
  transition: all 0.2s ease;
  border-bottom: 1px solid #f8f8f8;
  min-height: 56px;
  flex-shrink: 0;
}

.category-item:hover {
  background: #f8f8f8;
}

.category-item.active {
  background: #fff7f7;
  border-right: 3px solid #ff4757;
}

.category-item.active .category-name {
  color: #ff4757;
  font-weight: 600;
}

/* 分类图标 */
.category-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 16px;
  height: 16px;
  flex-shrink: 0;
}

.category-icon .el-icon {
  color: #ff6b35;
  font-size: 14px;
  animation: flicker 1.5s ease-in-out infinite alternate;
}

/* 激活圆点 */
.active-dot {
  width: 6px;
  height: 6px;
  background: #ff4757;
  border-radius: 50%;
  flex-shrink: 0;
}

/* 分类名称 */
.category-name {
  flex: 1;
  font-size: 13px;
  color: #333333;
  line-height: 1.3;
  word-break: break-all;
  transition: color 0.2s ease;
}

/* 火焰闪烁动画 */
@keyframes flicker {
  0% {
    opacity: 1;
    transform: scale(1);
  }
  100% {
    opacity: 0.7;
    transform: scale(1.1);
  }
}

/* 活动分类特殊样式 */
.category-item.activity {
  background: linear-gradient(90deg, #fff7e6 0%, #ffe7ba 100%);
  border-left: 3px solid #ff6b35;
}

.category-item.activity:hover {
  background: linear-gradient(90deg, #fff2d9 0%, #ffdc9a 100%);
}

.category-item.activity.active {
  background: linear-gradient(90deg, #fff7e6 0%, #ffe7ba 100%);
  border-right: 3px solid #ff6b35;
  border-left: 3px solid #ff6b35;
}

/* 移动端适配 */
@media screen and (max-width: 480px) {
  .category-sidebar {
    width: 100px;
  }
  
  .category-item {
    padding: 12px 8px;
    min-height: 48px;
    gap: 4px;
  }
  
  .category-name {
    font-size: 12px;
  }
  
  .category-icon {
    width: 14px;
    height: 14px;
  }
  
  .category-icon .el-icon {
    font-size: 12px;
  }
  
  .active-dot {
    width: 5px;
    height: 5px;
  }
}

/* 超小屏幕适配 */
@media screen and (max-width: 360px) {
  .category-sidebar {
    width: 80px;
  }
  
  .category-item {
    padding: 10px 6px;
    min-height: 44px;
    gap: 3px;
  }
  
  .category-name {
    font-size: 11px;
  }
  
  .category-icon {
    width: 12px;
    height: 12px;
  }
  
  .category-icon .el-icon {
    font-size: 10px;
  }
  
  .active-dot {
    width: 4px;
    height: 4px;
  }
}

/* 滚动条样式 */
.category-sidebar::-webkit-scrollbar {
  width: 4px;
}

.category-sidebar::-webkit-scrollbar-track {
  background: #f5f5f5;
}

.category-sidebar::-webkit-scrollbar-thumb {
  background: #ddd;
  border-radius: 2px;
}

.category-sidebar::-webkit-scrollbar-thumb:hover {
  background: #ccc;
}
</style> 