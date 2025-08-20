<template>
  <div class="tab-navigation">
    <div class="tab-container">
      <!-- 点餐Tab -->
      <div 
        class="tab-item"
        :class="{ active: activeTab === 'order' }"
        @click="handleTabClick('order')"
      >
        <span class="tab-text">点餐</span>
        <div class="tab-underline" v-show="activeTab === 'order'"></div>
      </div>
      
      <!-- 评价Tab -->
      <div 
        class="tab-item"
        :class="{ active: activeTab === 'review' }"
        @click="handleTabClick('review')"
      >
        <span class="tab-text">评价</span>
        <span class="tab-count">{{ reviewCount }}</span>
        <div class="tab-underline" v-show="activeTab === 'review'"></div>
      </div>
      
      <!-- 商家Tab -->
      <div 
        class="tab-item"
        :class="{ active: activeTab === 'merchant' }"
        @click="handleTabClick('merchant')"
      >
        <span class="tab-text">商家</span>
        <div class="tab-underline" v-show="activeTab === 'merchant'"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
const props = defineProps({
  activeTab: {
    type: String,
    default: 'order'
  },
  reviewCount: {
    type: Number,
    default: 0
  }
});

const emit = defineEmits(['tab-change']);

const handleTabClick = (tab) => {
  if (tab !== props.activeTab) {
    emit('tab-change', tab);
  }
};
</script>

<style scoped>
.tab-navigation {
  background: #ffffff;
  border-bottom: 1px solid #f0f0f0;
  position: sticky;
  top: 50px; /* 顶部导航栏高度 */
  z-index: 100;
}

.tab-container {
  display: flex;
  align-items: center;
  padding: 0 16px;
  height: 48px;
}

.tab-item {
  position: relative;
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 12px 16px;
  cursor: pointer;
  transition: all 0.3s ease;
  border-radius: 4px 4px 0 0;
  margin-right: 8px;
}

.tab-item:hover {
  background: rgba(255, 71, 87, 0.05);
}

.tab-text {
  font-size: 15px;
  font-weight: 500;
  color: #666666;
  transition: color 0.3s ease;
  white-space: nowrap;
}

.tab-count {
  font-size: 12px;
  color: #999999;
  transition: color 0.3s ease;
}

.tab-underline {
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 20px;
  height: 3px;
  background: #ff4757;
  border-radius: 2px 2px 0 0;
  animation: slideIn 0.3s ease;
}

/* 激活状态 */
.tab-item.active .tab-text {
  color: #ff4757;
  font-weight: 600;
}

.tab-item.active .tab-count {
  color: #ff4757;
}

/* 下划线滑入动画 */
@keyframes slideIn {
  from {
    width: 0;
    opacity: 0;
  }
  to {
    width: 20px;
    opacity: 1;
  }
}

/* 移动端适配 */
@media screen and (max-width: 480px) {
  .tab-container {
    padding: 0 12px;
    height: 44px;
  }
  
  .tab-item {
    padding: 10px 12px;
    margin-right: 4px;
  }
  
  .tab-text {
    font-size: 14px;
  }
  
  .tab-count {
    font-size: 11px;
  }
  
  .tab-underline {
    width: 16px;
    height: 2px;
  }
}

/* 超小屏幕适配 */
@media screen and (max-width: 360px) {
  .tab-container {
    padding: 0 8px;
    height: 40px;
  }
  
  .tab-item {
    padding: 8px 10px;
    margin-right: 2px;
  }
  
  .tab-text {
    font-size: 13px;
  }
  
  .tab-count {
    font-size: 10px;
  }
  
  .tab-underline {
    width: 14px;
  }
}
</style> 