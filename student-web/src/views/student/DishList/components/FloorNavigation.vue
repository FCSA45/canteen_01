<template>
  <div class="nav-section floor-nav" :class="{ 'visible': visible }" v-show="visible">
    <div class="nav-header">
      <div class="nav-title">
        <el-icon><OfficeBuilding /></el-icon> 
        <span>楼层选择 - {{ canteen?.name || '餐厅' + activeCanteen }}</span>
      </div>
      <div class="nav-close" @click="closeNav">
        <el-icon><Close /></el-icon>
      </div>
    </div>
    <div class="nav-list">
      <template v-if="floors && floors.length > 0">
        <el-tooltip 
          v-for="floor in floors"
          :key="floor.id"
          :content="`查看${floor.level}层窗口和菜品 - ${floor.name}`" 
          placement="top" 
          effect="light">
          <div
            class="nav-item"
            :class="{ active: selectedFloor === floor.level }"
            @click="selectFloor(floor.level)">
            <span class="floor-number">{{ floor.level }}</span>
            <span class="floor-text">层</span>
            <span class="window-count">({{ floor.windowCount || 0 }})</span>
          </div>
        </el-tooltip>
      </template>
      <div 
        class="nav-item all-floors"
        :class="{ active: selectedFloor === null }"
        @click="selectFloor(null)">
        <el-icon><Menu /></el-icon> 
        <span>全部</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue';
import { OfficeBuilding, Menu, Close } from '@element-plus/icons-vue';

const props = defineProps({
  canteen: {
    type: Object,
    required: true
  },
  activeCanteen: {
    type: String,
    required: true
  },
  selectedFloor: {
    type: Number,
    default: null
  },
  floors: {
    type: Array,
    default: () => []
  },
  visible: {
    type: Boolean,
    default: false
  }
});

const emit = defineEmits(['update:selectedFloor', 'update:visible']);

// 楼层数据由父组件传入，不需要再生成

// 关闭导航面板
const closeNav = () => {
  emit('update:visible', false);
};

// 选择楼层
const selectFloor = (floor) => {
  // 如果点击的是当前选中的楼层，则取消选择，显示全部菜品
  if (props.selectedFloor === floor) {
    emit('update:selectedFloor', null);
  } else {
    // 否则选择新的楼层
    emit('update:selectedFloor', floor);
  }
  // 选择完楼层后关闭导航面板
  closeNav();
};
</script>

<style scoped>
/* 楼层导航样式 - 浮动面板 */
.nav-section.floor-nav {
  position: fixed;
  top: 60px;
  right: 16px;
  width: 300px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
  padding: 0;
  margin-bottom: 0;
  z-index: 1000;
  opacity: 0;
  transform: translateY(-20px);
  pointer-events: none;
  transition: all 0.3s ease;
  overflow: hidden;
}

.nav-section.floor-nav.visible {
  opacity: 1;
  transform: translateY(0);
  pointer-events: all;
}

.nav-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 15px;
  border-bottom: 1px solid #ebeef5;
}

.nav-close {
  cursor: pointer;
  padding: 5px;
}

.nav-close:hover {
  color: #409eff;
}

.nav-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  margin-bottom: 0;
}

.nav-list {
  display: flex;
  flex-direction: column;
  gap: 5px;
  padding: 10px 15px;
  max-height: 400px;
  overflow-y: auto;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 12px 15px;
  margin-bottom: 6px;
  transition: all 0.3s;
  border-radius: 8px;
  cursor: pointer;
}

.nav-item.all-floors {
  margin-top: 10px;
  border-top: 1px solid #eee;
  padding-top: 15px;
}

.floor-number {
  font-weight: bold;
  font-size: 16px;
}

.window-count {
  color: #909399;
  font-size: 12px;
}

.nav-item:hover {
  background-color: #f0f9ff;
  transform: translateX(3px);
}

.nav-item.active {
  background-color: #409eff;
  color: white;
}

.nav-item.active .window-count {
  color: #e6f1fc;
}

/* 移动端楼层导航样式 - 水平排列 */
@media screen and (max-width: 768px) {
  .nav-section.floor-nav {
    padding: 10px;
    overflow-x: auto;
    white-space: nowrap;
    -webkit-overflow-scrolling: touch;
  }
  
  .nav-title {
    margin-bottom: 8px;
    font-size: 14px;
  }
  
  .nav-list {
    flex-wrap: nowrap;
    overflow-x: auto;
    padding-bottom: 5px;
    scrollbar-width: none;
    -ms-overflow-style: none;
  }
  
  .nav-list::-webkit-scrollbar {
    display: none;
  }
  
  .nav-item {
    flex: 0 0 auto;
    white-space: nowrap;
    font-size: 13px;
    padding: 8px 12px;
    margin-bottom: 0;
  }
  
  .floor-number {
    font-size: 14px;
  }
  
  .window-count {
    font-size: 11px;
  }
  
  .nav-item.all-floors {
    margin-top: 0;
    border-top: none;
    padding-top: 8px;
  }
  
  .nav-item:hover {
    transform: translateY(-2px);
  }
}

/* 更小屏幕进一步优化 */
@media screen and (max-width: 480px) {
  .nav-section.floor-nav {
    padding: 8px;
  }
  
  .nav-title {
    font-size: 13px;
    margin-bottom: 6px;
  }
  
  .nav-item {
    padding: 6px 10px;
    font-size: 12px;
    gap: 4px;
  }
  
  .floor-number {
    font-size: 13px;
  }
  
  .window-count {
    font-size: 10px;
  }
}
</style> 