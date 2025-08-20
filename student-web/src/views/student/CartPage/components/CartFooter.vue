<template>
  <div class="cart-footer">
    <div class="footer-left">
      <el-checkbox 
        :model-value="selectAll"
        @update:model-value="$emit('update:selectAll', $event)">
        全选
      </el-checkbox>
      <div class="total-info">
        <span>合计:</span>
        <span class="total-price">¥{{ totalPrice.toFixed(2) }}</span>
      </div>
    </div>
    <div class="checkout-btn" :class="{ 'disabled': selectedItemsCount <= 0 }" @click="selectedItemsCount > 0 && batchCheckout()">
      去结算<span v-if="selectedItemsCount > 0">({{ selectedItemsCount }})</span>
    </div>
  </div>
</template>

<script setup>
const props = defineProps({
  selectAll: {
    type: Boolean,
    required: true
  },
  totalPrice: {
    type: Number,
    required: true
  },
  selectedItemsCount: {
    type: Number,
    required: true
  }
});

const emit = defineEmits(['update:selectAll', 'batchCheckout']);

const batchCheckout = () => {
  emit('batchCheckout');
};
</script>

<style scoped>
.cart-footer {
  position: fixed;
  bottom: 20px;
  left: 0;
  right: 0;
  width: 92%;
  height: 56px;
  margin-left: auto;
  margin-right: auto;
  background: #fff;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
  z-index: 1000;
  border-radius: 28px;
  transition: all 0.3s ease;
}

.footer-left {
  display: flex;
  align-items: center;
  padding: 0 20px;
  gap: 12px;
  height: 100%;
}

.total-info {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 14px;
}

.total-price {
  color: #ff4d4f;
  font-size: 18px;
  font-weight: 600;
}

.checkout-btn {
  background: #ff4d4f;
  color: white;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 25px;
  font-size: 16px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
  border-radius: 0 28px 28px 0;
}

.checkout-btn.disabled {
  background: #cccccc;
  cursor: not-allowed;
}

.checkout-btn:not(.disabled):active {
  opacity: 0.9;
}

/* 移动端适配 */
@media (max-width: 768px) {
  .cart-footer {
    width: 94%;
    height: 50px;
    bottom: 15px;
  }
  
  .footer-left {
    padding: 0 15px;
    gap: 8px;
  }
  
  .total-price {
    font-size: 16px;
  }
  
  .checkout-btn {
    padding: 0 20px;
    font-size: 15px;
  }
}

/* 小屏幕手机适配 */
@media (max-width: 359px) {
  .cart-footer {
    width: 96%;
    bottom: 12px;
  }
  
  .footer-left {
    padding: 0 10px;
  }
  
  .checkout-btn {
    padding: 0 16px;
  }
}

/* 深色模式优化 */
@media (prefers-color-scheme: dark) {
  .cart-footer {
    background: #242424;
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.3);
  }
  
  .checkout-btn.disabled {
    background: #444444;
    color: #999999;
  }
}
</style> 