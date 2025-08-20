<template>
  <el-card class="canteen-info">
    <!-- 餐厅导航栏 -->
    <div class="canteen-nav" ref="canteenNavRef" :class="{ 'is-sticky': isCanteenNavSticky }">
      <el-tabs v-model="activeTab" type="card" @tab-click="handleTabClick" class="scrollable-tabs">
        <el-tab-pane 
          v-for="canteen in canteens" 
          :key="canteen.id" 
          :name="canteen.id">
          <template #label>
            <div class="canteen-tab-label">
              <span>{{ canteen.name }}</span>
              <el-badge :value="canteen.floors + '层'" class="floor-badge" type="info" />
            </div>
          </template>
        </el-tab-pane>
      </el-tabs>
    </div>
    
    <!-- 餐厅基本信息 -->
    <div class="canteen-header">
      <div class="canteen-basic">
        <h3>{{ canteen?.name }}</h3>
        <div class="status-tags">
          <el-tag 
            :type="isCanteenOpen(canteen) ? 'success' : 'info'"
            size="small">
            {{ isCanteenOpen(canteen) ? '营业中' : '已打烊' }}
          </el-tag>
          <el-tag 
            :type="getCrowdLevelType(canteen)"
            size="small"
            effect="dark">
            {{ getCrowdLevelText(canteen) }}
          </el-tag>
        </div>
      </div>
    </div>
    <div class="canteen-details">
      <p><el-icon><Timer /></el-icon> {{ formatCanteenBusinessHours(canteen) }}</p>
      <p v-if="!isCanteenOpen(canteen)"><el-icon><Timer /></el-icon> {{ getCanteenNextBusinessHours(canteen) }}</p>
      <p><el-icon><Position /></el-icon> 位置：{{ canteen?.location }}</p>
      <p v-if="canteen?.floors"><el-icon><OfficeBuilding /></el-icon> 楼层数：{{ canteen.floors }}层</p>
    </div>
  </el-card>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch } from 'vue';
import { Timer, Position, OfficeBuilding } from '@element-plus/icons-vue';
import { isCanteenOpen, formatCanteenBusinessHours, getCanteenNextBusinessHours } from '@/utils/timeUtils';

const props = defineProps({
  canteen: {
    type: Object,
    required: true
  },
  canteens: {
    type: Array,
    required: true
  },
  activeCanteen: {
    type: [String, Number],
    required: true
  }
});

const emit = defineEmits(['update:activeCanteen']);

// 同步activeCanteen到本地
const activeTab = ref(props.activeCanteen);

// 监听props变化
watch(() => props.activeCanteen, (newVal) => {
  activeTab.value = newVal;
});

// 监听本地变化，向父组件发送事件
watch(activeTab, (newVal) => {
  emit('update:activeCanteen', newVal);
});

// 处理标签页点击
const handleTabClick = (tab) => {
  emit('update:activeCanteen', parseInt(tab.props.name));
};

// 导航栏的粘性行为
const canteenNavRef = ref(null);
const isCanteenNavSticky = ref(false);
let navObserver = null;

onMounted(() => {
  // 使用IntersectionObserver API监听元素是否在视口中
  if (canteenNavRef.value && window.IntersectionObserver) {
    const options = {
      root: null,
      rootMargin: '-60px 0px 0px 0px',
      threshold: 0
    };
    
    navObserver = new IntersectionObserver((entries) => {
      const entry = entries[0];
      isCanteenNavSticky.value = !entry.isIntersecting;
    }, options);
    
    navObserver.observe(canteenNavRef.value);
  }
});

onUnmounted(() => {
  if (navObserver) {
    navObserver.disconnect();
    navObserver = null;
  }
});

// 获取拥挤程度类型
const getCrowdLevelType = (canteen) => {
  if (!canteen || !canteen.crowdLevel) return 'info';
  
  const level = canteen.crowdLevel;
  if (level > 80) return 'danger';
  if (level > 60) return 'warning';
  if (level > 30) return 'success';
  return 'info';
};

// 获取拥挤程度文字描述
const getCrowdLevelText = (canteen) => {
  if (!canteen || !canteen.crowdLevel) return '客流量正常';
  
  const level = canteen.crowdLevel;
  if (level > 80) return '客流量大';
  if (level > 60) return '客流量中';
  if (level > 30) return '客流量小';
  return '客流量很少';
};
</script>

<style scoped>
.canteen-info {
  margin-bottom: 15px;
  border-radius: 8px;
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.05);
}

/* 餐厅导航样式 */
.canteen-nav {
  margin-bottom: 0;
  padding: 12px 15px 8px;
  overflow-x: auto;
  -webkit-overflow-scrolling: touch;
  width: 100%;
  background-color: transparent;
  border-radius: 0;
  box-sizing: border-box;
  transition: background-color 0.3s ease;
}

/* 鼠标悬停效果 */
.canteen-nav:hover {
  box-shadow: 0 6px 15px rgba(0, 0, 0, 0.15);
  background-color: rgba(255, 255, 255, 0.98);
}

/* 隐藏滚动条但保持功能 */
.canteen-nav::-webkit-scrollbar {
  display: none;
}

.canteen-nav {
  -ms-overflow-style: none;
  scrollbar-width: none;
}

/* 活跃状态 - 当用户滚动并且导航栏固定时 */
.canteen-nav.is-sticky {
  background-color: rgba(255, 255, 255, 0.98);
}

/* 自定义tabs样式 */
.scrollable-tabs {
  white-space: nowrap;
  width: 100%;
}

.scrollable-tabs :deep(.el-tabs__header) {
  margin: 0;
  overflow-x: auto;
  overflow-y: hidden;
}

.scrollable-tabs :deep(.el-tabs__nav-wrap) {
  padding-bottom: 0;
  overflow: visible;
}

.scrollable-tabs :deep(.el-tabs__nav-scroll) {
  overflow: visible;
  white-space: nowrap;
  width: 100%;
}

.scrollable-tabs :deep(.el-tabs__nav) {
  display: inline-flex;
  gap: 8px;
  padding: 0 12px;
  width: auto;
  min-width: 100%;
}

.scrollable-tabs :deep(.el-tabs__item) {
  flex-shrink: 0;
  padding: 0 16px;
  height: 32px;
  line-height: 32px;
  font-size: 14px;
  border-radius: 18px;
  background: #f5f7fa;
  border: none;
  transition: all 0.3s;
  min-width: max-content;
}

.scrollable-tabs :deep(.el-tabs__item.is-active) {
  background: #409eff;
  color: #fff;
}

.scrollable-tabs :deep(.el-tabs__nav-wrap::after) {
  display: none;
}

/* 餐厅信息结构 */
.canteen-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-top: 0;
  padding-top: 10px;
  padding-bottom: 10px;
  border-top: 1px solid #f0f0f0;
}

.canteen-basic h3 {
  margin: 0 0 10px;
  font-size: 18px;
  color: #333;
}

.status-tags {
  display: flex;
  gap: 10px;
}

.canteen-details {
  margin-top: 15px;
  color: #666;
  padding-bottom: 15px;
}

.canteen-details p {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 5px 0;
}

/* 移动端适配 */
@media screen and (max-width: 768px) {
  /* 减小移动端整体卡片边距 */
  .canteen-info {
    margin-bottom: 8px;
    border-radius: 6px;
    margin-left: -8px;
    margin-right: -8px;
    width: calc(100% + 16px);
  }
  
  /* 减小移动端导航栏内边距 */
  .canteen-nav {
    padding: 8px 8px 4px;
  }
  
  /* 减小移动端选项卡内边距 */
  .scrollable-tabs :deep(.el-tabs__nav) {
    padding: 0 5px;
    gap: 4px;
  }

  .scrollable-tabs :deep(.el-tabs__item) {
    padding: 0 12px;
    height: 30px;
    line-height: 30px;
    font-size: 13px;
  }
  
  /* 减小移动端餐厅头部信息内边距 */
  .canteen-header {
    padding: 0 8px;
    padding-top: 6px;
    padding-bottom: 6px;
  }
  
  .canteen-basic h3 {
    font-size: 16px;
    margin-bottom: 6px;
  }
  
  /* 减小移动端餐厅详情内边距 */
  .canteen-details {
    margin-top: 8px;
    padding: 0 8px;
    padding-bottom: 8px;
  }
  
  .canteen-details p {
    font-size: 12px;
    margin: 3px 0;
  }
}

/* 自定义餐厅标签样式 */
.canteen-tab-label {
  display: flex;
  align-items: center;
  gap: 5px;
}

.floor-badge {
  margin-left: 2px;
  transform: scale(0.8);
}

.floor-badge :deep(.el-badge__content) {
  border: none;
  font-size: 10px;
  padding: 0 4px;
  height: 16px;
  line-height: 16px;
}

/* 餐厅信息卡片样式，适配el-card的默认样式 */
.canteen-info {
  margin-bottom: 15px;
  border-radius: 8px;
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.05);
}

/* 餐厅信息内容区域 */
.canteen-header,
.canteen-details {
  padding: 0 15px;
}

.canteen-details {
  margin-top: 15px;
  color: #666;
  padding-bottom: 15px;
}

/* 在卡片内的标签页样式优化 */
.canteen-nav .scrollable-tabs {
  width: 100%;
}

.canteen-nav .scrollable-tabs :deep(.el-tabs__header) {
  margin: 0;
}

.canteen-nav .scrollable-tabs :deep(.el-tabs__nav-wrap) {
  padding: 0;
}

.canteen-nav .scrollable-tabs :deep(.el-tabs__item) {
  height: 32px;
  line-height: 32px;
  font-size: 13px;
  padding: 0 14px;
}
</style> 