<template>
  <transition name="fade-scale">
    <div class="empty-state">
      <div class="empty-illustration">
        <el-icon class="empty-icon"><TakeawayBox /></el-icon>
        <div class="empty-decoration"></div>
      </div>
      <div class="empty-content">
        <p class="empty-text">暂无进行中的订单</p>
        <p class="empty-desc">您可以去点餐页面挑选美味的餐品</p>
        <el-button type="primary" class="action-btn" @click="$emit('go-order')">
          <el-icon><Plus /></el-icon>
          去点餐
        </el-button>
      </div>
    </div>
  </transition>
</template>

<script setup>
import { TakeawayBox, Plus } from '@element-plus/icons-vue'

defineEmits(['go-order'])
</script>

<style scoped>
.empty-state {
  padding: 40px 20px;
  display: flex;
  flex-direction: column;
  align-items: center;
  background: var(--el-fill-color-light);
  border-radius: 16px;
  margin: 20px 0;
  box-shadow: inset 0 0 20px rgba(0, 0, 0, 0.03);
}

.empty-illustration {
  position: relative;
  width: 120px;
  height: 120px;
  margin-bottom: 20px;
}

.empty-icon {
  font-size: 80px;
  color: var(--el-color-info-light-3);
  position: absolute;
  top: 20px;
  left: 50%;
  transform: translateX(-50%);
  z-index: 1;
}

.empty-decoration {
  position: absolute;
  width: 100px;
  height: 100px;
  background: var(--el-color-primary-light-9);
  border-radius: 50%;
  top: 0;
  left: 50%;
  transform: translateX(-50%);
  z-index: 0;
  opacity: 0.7;
}

.empty-decoration::before,
.empty-decoration::after {
  content: '';
  position: absolute;
  border-radius: 50%;
  z-index: -1;
}

.empty-decoration::before {
  width: 30px;
  height: 30px;
  background: var(--el-color-primary-light-8);
  bottom: -10px;
  right: -10px;
}

.empty-decoration::after {
  width: 20px;
  height: 20px;
  background: var(--el-color-info-light-8);
  top: 15px;
  left: -5px;
}

.empty-content {
  text-align: center;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
}

.empty-text {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.empty-desc {
  margin: 0;
  font-size: 14px;
  color: var(--el-text-color-secondary);
}

.action-btn {
  margin-top: 10px;
  height: 44px;
  font-size: 15px;
  padding: 0 24px;
  border-radius: 22px;
  display: flex;
  align-items: center;
  gap: 8px;
  transition: all 0.3s;
  background: linear-gradient(120deg, var(--el-color-primary), #6c9bff);
  border: none;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
}

.action-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(64, 158, 255, 0.4);
}

.action-btn:active {
  transform: translateY(0);
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.3);
}

/* 动画 */
.fade-scale-enter-active,
.fade-scale-leave-active {
  transition: all 0.5s;
}

.fade-scale-enter-from,
.fade-scale-leave-to {
  opacity: 0;
  transform: scale(0.9);
}

/* 移动端优化 */
@media screen and (max-width: 480px) {
  .empty-state {
    padding: 30px 15px;
  }
  
  .empty-illustration {
    width: 100px;
    height: 100px;
  }
  
  .empty-icon {
    font-size: 70px;
  }
  
  .empty-text {
    font-size: 17px;
  }
  
  .action-btn {
    width: 80%;
    max-width: 200px;
  }
}
</style> 