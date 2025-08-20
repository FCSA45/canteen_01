<template>
  <div class="empty-cart">
    <div class="empty-cart-icon">
      <el-icon><ShoppingCart /></el-icon>
    </div>
    <div class="empty-cart-text">
      <p class="empty-title">购物车空空如也</p>
      <p class="empty-desc">快去犒劳一下自己吧~</p>
    </div>
    <div class="action-btn">
      <el-button type="primary" @click="goShopping">
        去选购美食
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ShoppingCart } from '@element-plus/icons-vue';

const emit = defineEmits(['goShopping']);

const goShopping = () => {
  emit('goShopping');
};
</script>

<style scoped>
.empty-cart {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  background: #fff;
  min-height: 400px;
}

.empty-cart-icon {
  font-size: 70px;
  color: #ffccc7;
  margin-bottom: 20px;
}

.empty-cart-text {
  text-align: center;
  margin-bottom: 25px;
}

.empty-title {
  font-size: 18px;
  color: #333;
  margin-bottom: 8px;
  font-weight: 600;
}

.empty-desc {
  color: #999;
  font-size: 14px;
}

.action-btn :deep(.el-button--primary) {
  background-color: #ff4d4f;
  border-color: #ff4d4f;
  padding: 10px 24px;
  font-size: 15px;
}

/* 深色模式优化 */
@media (prefers-color-scheme: dark) {
  .empty-cart {
    background: #242424;
  }
  
  .empty-cart-icon {
    color: #ff9f9f;
  }
  
  .empty-title {
    color: #e0e0e0;
  }
  
  .empty-desc {
    color: #aaa;
  }
}
</style> 