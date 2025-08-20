<template>
  <div class="warm-tips">
    <div class="tips-content">
      <!-- 小喇叭图标 -->
      <div class="tips-icon">
        <el-icon><Bell /></el-icon>
      </div>
      
      <!-- 提示文字 -->
      <div class="tips-text">
        {{ tipsText }}
      </div>
    </div>
  </div>
</template>

<script setup>
import { Bell } from '@element-plus/icons-vue';

const props = defineProps({
  tipsText: {
    type: String,
    default: '请适量点餐，环保又健康'
  }
});
</script>

<style scoped>
.warm-tips {
  background: linear-gradient(90deg, #fff7e6 0%, #ffe7ba 100%);
  border-left: 3px solid #ff6b35;
  margin: 0 12px 8px;
  border-radius: 6px;
  overflow: hidden;
}

.tips-content {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 12px;
}

.tips-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 20px;
  height: 20px;
  flex-shrink: 0;
}

.tips-icon .el-icon {
  color: #ff6b35;
  font-size: 16px;
  animation: gentle-shake 2s ease-in-out infinite;
}

.tips-text {
  flex: 1;
  font-size: 13px;
  color: #8B4513;
  line-height: 1.4;
  font-weight: 500;
}

/* 小喇叭轻微摇摆动画 */
@keyframes gentle-shake {
  0%, 100% {
    transform: rotate(0deg);
  }
  25% {
    transform: rotate(-2deg);
  }
  75% {
    transform: rotate(2deg);
  }
}

/* 移动端适配 */
@media screen and (max-width: 480px) {
  .warm-tips {
    margin: 0 8px 6px;
  }
  
  .tips-content {
    padding: 8px 10px;
    gap: 6px;
  }
  
  .tips-icon {
    width: 18px;
    height: 18px;
  }
  
  .tips-icon .el-icon {
    font-size: 14px;
  }
  
  .tips-text {
    font-size: 12px;
  }
}

/* 超小屏幕适配 */
@media screen and (max-width: 360px) {
  .warm-tips {
    margin: 0 4px 4px;
  }
  
  .tips-content {
    padding: 6px 8px;
  }
  
  .tips-text {
    font-size: 11px;
  }
}
</style> 