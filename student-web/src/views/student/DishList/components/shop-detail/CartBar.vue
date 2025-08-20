<template>
  <div class="cart-bar">
    <div class="cart-content">
      <!-- 左侧购物车图标 -->
      <div class="cart-icon-area" @click="handleCartClick">
        <div class="cart-icon">
          <el-icon><ShoppingCart /></el-icon>
          <!-- 数量徽章 -->
          <div class="cart-badge" v-if="totalItems > 0">
            {{ totalItems > 99 ? '99+' : totalItems }}
          </div>
        </div>
      </div>
      
      <!-- 中间价格信息 -->
      <div class="price-info">
        <div class="total-price">¥{{ totalPrice.toFixed(2) }}</div>
        <div class="delivery-info">{{ deliveryText }}</div>
      </div>
      
      <!-- 右侧结算按钮 -->
      <div class="checkout-button" 
           :class="{ disabled: totalItems === 0 }"
           @click="handleCheckout">
        <span>{{ checkoutText }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue';
import { ShoppingCart } from '@element-plus/icons-vue';

const props = defineProps({
  cartItems: {
    type: Array,
    default: () => []
  },
  totalPrice: {
    type: Number,
    default: 0
  },
  deliveryFee: {
    type: Number,
    default: 0
  }
});

const emit = defineEmits(['cart-click', 'checkout']);

// 计算总商品数量
const totalItems = computed(() => {
  return props.cartItems.reduce((total, item) => total + item.quantity, 0);
});

// 配送费文本
const deliveryText = computed(() => {
  if (props.deliveryFee === 0) {
    return '堂食外带';
  }
  return `服务费¥${props.deliveryFee.toFixed(2)}`;
});

// 结算按钮文本
const checkoutText = computed(() => {
  if (totalItems.value === 0) {
    return '选择商品';
  }
  return '去结算';
});

const handleCartClick = () => {
  emit('cart-click');
};

const handleCheckout = () => {
  if (totalItems.value > 0) {
    emit('checkout');
  }
};
</script>

<style scoped>
.cart-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: #ffffff;
  border-top: 1px solid #f0f0f0;
  z-index: 2020;
  box-shadow: 0 -2px 8px rgba(0, 0, 0, 0.1);
}

.cart-content {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  max-width: 100%;
  gap: 12px;
}

/* 左侧购物车图标 */
.cart-icon-area {
  position: relative;
  cursor: pointer;
}

.cart-icon {
  position: relative;
  width: 48px;
  height: 48px;
  background: #ff4757;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s ease;
}

.cart-icon:hover {
  transform: scale(1.05);
}

.cart-icon .el-icon {
  color: #ffffff;
  font-size: 20px;
}

.cart-badge {
  position: absolute;
  top: -4px;
  right: -4px;
  background: #ff6b35;
  color: #ffffff;
  border-radius: 10px;
  min-width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 10px;
  font-weight: 600;
  border: 2px solid #ffffff;
}

/* 中间价格信息 */
.price-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}

.total-price {
  font-size: 18px;
  font-weight: 600;
  color: #333333;
}

.delivery-info {
  font-size: 12px;
  color: #666666;
}

/* 右侧结算按钮 */
.checkout-button {
  background: linear-gradient(135deg, #ff69b4 0%, #ff1493 100%);
  color: #ffffff;
  padding: 12px 24px;
  border-radius: 24px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s ease;
  white-space: nowrap;
  min-width: 80px;
  text-align: center;
}

.checkout-button:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(255, 105, 180, 0.3);
}

.checkout-button:active {
  transform: translateY(0);
}

.checkout-button.disabled {
  background: #f0f0f0;
  color: #999999;
  cursor: not-allowed;
}

.checkout-button.disabled:hover {
  transform: none;
  box-shadow: none;
}

/* 移动端适配 */
@media screen and (max-width: 480px) {
  .cart-content {
    padding: 10px 12px;
    gap: 10px;
  }
  
  .cart-icon {
    width: 44px;
    height: 44px;
  }
  
  .cart-icon .el-icon {
    font-size: 18px;
  }
  
  .cart-badge {
    min-width: 18px;
    height: 18px;
    font-size: 9px;
    top: -3px;
    right: -3px;
  }
  
  .total-price {
    font-size: 16px;
  }
  
  .delivery-info {
    font-size: 11px;
  }
  
  .checkout-button {
    padding: 10px 20px;
    font-size: 14px;
    min-width: 70px;
  }
}

/* 超小屏幕适配 */
@media screen and (max-width: 360px) {
  .cart-content {
    padding: 8px 8px;
    gap: 8px;
  }
  
  .cart-icon {
    width: 40px;
    height: 40px;
  }
  
  .cart-icon .el-icon {
    font-size: 16px;
  }
  
  .cart-badge {
    min-width: 16px;
    height: 16px;
    font-size: 8px;
  }
  
  .total-price {
    font-size: 15px;
  }
  
  .delivery-info {
    font-size: 10px;
  }
  
  .checkout-button {
    padding: 8px 16px;
    font-size: 13px;
    min-width: 60px;
  }
}
</style> 