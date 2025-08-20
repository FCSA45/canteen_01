<template>
  <div class="promotion-banner" v-if="promotions.length > 0">
    <div class="banner-content">
      <!-- 小狗图标 -->
      <div class="dog-icon">
        <el-icon><Sunny /></el-icon>
      </div>
      
      <!-- 优惠信息 -->
      <div class="promotion-text">
        <span class="promotion-title">本店优惠</span>
        <span class="promotion-list">{{ promotionText }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue';
import { Sunny } from '@element-plus/icons-vue';

const props = defineProps({
  promotions: {
    type: Array,
    default: () => []
  }
});

// 将优惠数组转换为文本
const promotionText = computed(() => {
  if (props.promotions.length === 0) return '';
  return props.promotions.join('、');
});
</script>

<style scoped>
.promotion-banner {
  background: linear-gradient(135deg, #ff4757 0%, #ff6b35 100%);
  margin: 8px 12px;
  border-radius: 8px;
  overflow: hidden;
  position: relative;
}

.banner-content {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  color: #ffffff;
}

/* 小狗图标 */
.dog-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 24px;
  height: 24px;
  flex-shrink: 0;
}

.dog-icon .el-icon {
  font-size: 20px;
  color: #ffffff;
  animation: bounce 2s ease-in-out infinite;
}

/* 优惠信息 */
.promotion-text {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  line-height: 1.4;
}

.promotion-title {
  font-weight: 600;
  white-space: nowrap;
}

.promotion-list {
  flex: 1;
  text-align: center;
}

/* 小狗跳跃动画 */
@keyframes bounce {
  0%, 20%, 50%, 80%, 100% {
    transform: translateY(0);
  }
  40% {
    transform: translateY(-4px);
  }
  60% {
    transform: translateY(-2px);
  }
}

/* 移动端适配 */
@media screen and (max-width: 480px) {
  .promotion-banner {
    margin: 6px 8px;
  }
  
  .banner-content {
    padding: 10px 12px;
    gap: 10px;
  }
  
  .dog-icon {
    width: 20px;
    height: 20px;
  }
  
  .dog-icon .el-icon {
    font-size: 18px;
  }
  
  .promotion-text {
    font-size: 13px;
    gap: 6px;
  }
}

/* 超小屏幕适配 */
@media screen and (max-width: 360px) {
  .promotion-banner {
    margin: 4px 4px;
  }
  
  .banner-content {
    padding: 8px 10px;
    gap: 8px;
  }
  
  .dog-icon {
    width: 18px;
    height: 18px;
  }
  
  .dog-icon .el-icon {
    font-size: 16px;
  }
  
  .promotion-text {
    font-size: 12px;
    gap: 4px;
  }
  
  .promotion-list {
    font-size: 11px;
  }
}
</style> 