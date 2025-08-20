<template>
  <div class="cart-header">
    <div class="header-left">
      <el-button 
        @click="goBack" 
        icon="ArrowLeft"
        text
        class="back-button">
        返回
      </el-button>
      <h2>购物车</h2>
    </div>
    <div class="header-right">
      <el-checkbox 
        v-if="hasCartItems"
        :model-value="selectAll"
        @update:model-value="$emit('update:selectAll', $event)"
        class="select-all">
        全选
      </el-checkbox>
      <el-button 
        type="danger" 
        plain 
        size="small" 
        @click="clearAllCart" 
        v-if="hasCartItems">
        清空
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ArrowLeft } from '@element-plus/icons-vue';
import { computed } from 'vue';

const props = defineProps({
  hasCartItems: {
    type: Boolean,
    required: true
  },
  selectAll: {
    type: Boolean,
    required: true
  }
});

const emit = defineEmits(['update:selectAll', 'clearAllCart', 'goBack']);

const clearAllCart = () => {
  emit('clearAllCart');
};

const goBack = () => {
  emit('goBack');
};
</script>

<style scoped>
.cart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin: 0;
  background: #fff;
  padding: 12px 16px;
  position: sticky;
  top: 0;
  z-index: 100;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 10px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.back-button {
  padding: 0;
  font-size: 16px;
}

.cart-header h2 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #333;
}

.header-right :deep(.el-button--danger.is-plain) {
  padding: 5px 12px;
  height: 28px;
  font-size: 13px;
  border: none;
  color: #ff4d4f;
  background: #fff1f0;
}

/* 移动端适配 */
@media (max-width: 768px) {
  .cart-header {
    padding: 2px 2px;
  }
  
  .header-right {
    gap: 8px;
  }
}

/* 深色模式优化 */
@media (prefers-color-scheme: dark) {
  .cart-header {
    background: #242424;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
  }
  
  .cart-header h2 {
    color: #e0e0e0;
  }
}
</style> 