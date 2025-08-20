<template>
  <div class="restaurant-card">
    <div class="restaurant-header">
      <div class="header-left">
        <el-checkbox 
          :model-value="windowSelected"
          @update:model-value="$emit('update:windowSelected', $event)"
          class="restaurant-checkbox">
        </el-checkbox>
        <div class="restaurant-info">
          <div class="restaurant-title">
          
            <span class="restaurant-name">{{ getWindowName }}</span>
        
          </div>
          <div class="restaurant-address">
            <el-icon><Location /></el-icon>
            <span>{{ address }}</span>
          </div>
        </div>
      </div>
      <div class="header-right">
        <el-button 
          type="danger" 
          plain 
          size="small"
          @click="clearWindow">
          清空
        </el-button>
      </div>
    </div>
    
    <div class="restaurant-items">
      <slot name="items"></slot>
      
      <!-- 每个窗口的小计和结算按钮 -->
      <div class="restaurant-footer">
        <div class="subtotal-info">
          <span class="total-label">选中小计:</span>
          <span class="total-price">¥{{ totalPrice.toFixed(2) }}</span>
        </div>
        <el-button 
          type="primary" 
          size="small"
          @click="checkout"
          :disabled="!hasSelectedItems">
          结算选中({{ selectedItemsCount }}件)
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue';
import { Location } from '@element-plus/icons-vue';

const props = defineProps({
  windowId: {
    type: String,
    required: true
  },
  items: {
    type: Array,
    required: true
  },
  windowSelected: {
    type: Boolean,
    required: true
  },

  address: {
    type: String,
    default: '校园食堂'
  }
});

const emit = defineEmits([
  'update:windowSelected', 
  'clearWindow', 
  'checkout'
]);

const clearWindow = () => {
  emit('clearWindow');
};

const checkout = () => {
  emit('checkout');
};

// 计算所选商品的总价
const totalPrice = computed(() => {
  return props.items.reduce((total, item) => {
    if (!item.selected) return total;
    return total + (item.price * item.quantity);
  }, 0);
});

// 计算所选商品的数量
const selectedItemsCount = computed(() => {
  return props.items.reduce((count, item) => {
    if (!item.selected) return count;
    return count + item.quantity;
  }, 0);
});

// 是否有选中的商品
const hasSelectedItems = computed(() => {
  return selectedItemsCount.value > 0;
});

// 获取窗口名称，从items中获取真实的窗口名称
const getWindowName = computed(() => {
  // 从购物车商品中获取第一个商品的窗口名称
  if (props.items && props.items.length > 0) {
    const firstItem = props.items[0];
    if (firstItem.windowName) {
      return firstItem.windowName;
    }
  }
  
  // 如果没有窗口名称，使用餐厅名称作为备选
  return props.address || `${props.windowId}号窗口`;
});
</script>

<style scoped>
.restaurant-card {
  background: #fff;
  border-radius: 8px 8px 8px 8px;
  margin-bottom: 16px;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
}

.restaurant-header {
  padding: 14px 16px;
  border-bottom: 1px solid #f5f5f5;
  display: flex;
  justify-content: space-between;
  align-items: center;
  position: relative;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.restaurant-checkbox {
  margin-right: 5px;
}

.restaurant-info {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.restaurant-title {
  display: flex;
  align-items: center;
  gap: 8px;
}

.delivery-tag {
  background-color: #ffd161;
  color: #664500;
  padding: 1px 5px;
  border-radius: 2px;
  font-size: 12px;
  font-weight: 500;
  line-height: 1.5;
}

.restaurant-name {
  font-weight: 600;
  font-size: 16px;
}



.restaurant-address {
  color: #999;
  font-size: 13px;
  display: flex;
  align-items: center;
  gap: 4px;
}

.header-right {
  display: flex;
  align-items: center;
}

.header-right :deep(.el-button--danger.is-plain) {
  padding: 5px 10px;
  height: 24px;
  font-size: 12px;
  background: transparent;
  border: none;
  color: #ff4d4f;
}

.header-right :deep(.el-button--danger.is-plain:hover) {
  background: rgba(255, 77, 79, 0.1);
}

.restaurant-items {
  padding: 8px 12px;
}

.restaurant-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 16px;
  border-top: 1px dashed #f0f0f0;
  margin-top: 10px;
}

.subtotal-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.total-label {
  color: #606266;
  font-size: 14px;
}

.total-price {
  color: #ff4d4f;
  font-size: 18px;
  font-weight: 600;
}

/* 移动端适配 */
@media (max-width: 768px) {
  .restaurant-card {
    margin-bottom: 12px;
  }

  .restaurant-header {
    padding: 12px 14px;
  }

  .header-left {
    gap: 8px;
  }
  
  .restaurant-footer {
    flex-wrap: wrap;
    gap: 10px;
  }
  
  .restaurant-footer .el-button {
    margin-left: auto;
  }
}

/* 深色模式优化 */
@media (prefers-color-scheme: dark) {
  .restaurant-card {
    background: #242424;
    box-shadow: 0 2px 6px rgba(0, 0, 0, 0.15);
  }

  .restaurant-header {
    border-bottom-color: #333;
  }
  
  .delivery-tag {
    background-color: #8c6b10;
    color: #ffd161;
  }

  .restaurant-footer {
    border-top-color: #333;
  }
}
</style> 