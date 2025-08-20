<template>
  <div class="floating-cart" :class="{ 'has-items': hasItems }">
    <div class="cart-summary">
      <div class="cart-icon" @click="toggleCartDrawer">
        <el-badge :value="totalCount" :hidden="!hasItems" class="cart-badge">
          <el-icon size="24"><ShoppingCart /></el-icon>
        </el-badge>
      </div>
      <div class="cart-info" v-if="hasItems">
        <div class="cart-price">
          <span class="price-symbol">¥</span>
          <span class="price-value">{{ totalPrice.toFixed(2) }}</span>
        </div>
        <div class="cart-count">{{ totalCount }}件</div>
      </div>
      <div class="cart-empty" v-else>
        <span>购物车是空的</span>
      </div>
    </div>
    <div class="cart-action">
      <el-button 
        type="primary" 
        size="large" 
        class="checkout-button" 
        :disabled="!hasItems"
        @click="handleCheckout"
      >
        {{ hasItems ? '去结算' : '请添加商品' }}
      </el-button>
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
  isCartDrawerVisible: {
    type: Boolean,
    default: false
  }
});

const emit = defineEmits(['update:isCartDrawerVisible', 'checkout']);

// 是否有商品
const hasItems = computed(() => {
  return props.cartItems.length > 0;
});

// 商品总数
const totalCount = computed(() => {
  return props.cartItems.reduce((count, item) => count + item.quantity, 0);
});

// 商品总价
const totalPrice = computed(() => {
  return props.cartItems.reduce((total, item) => total + (item.dish.price * item.quantity), 0);
});

// 切换购物车抽屉显示状态
const toggleCartDrawer = () => {
  emit('update:isCartDrawerVisible', !props.isCartDrawerVisible);
};

// 结算
const handleCheckout = () => {
  if (hasItems.value) {
    emit('checkout');
  }
};
</script>

<style scoped>
.floating-cart {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 60px;
  display: flex;
  background-color: #ffffff;
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.1);
  z-index: 99;
  transition: all 0.3s ease;
}

.floating-cart.has-items {
  background-color: #f5f7fa;
}

.cart-summary {
  flex: 1;
  display: flex;
  align-items: center;
  padding: 0 16px;
}

.cart-icon {
  position: relative;
  width: 50px;
  height: 50px;
  padding: 0;
  margin-top: -25px;
  margin-right: 16px;
  background-color: #409eff;
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.15);
  transform: translateY(0);
  transition: transform 0.2s ease;
}

.floating-cart.has-items .cart-icon {
  background-color: #f56c6c;
}

.cart-icon:active {
  transform: translateY(2px);
}

.cart-badge :deep(.el-badge__content) {
  background-color: #ffffff;
  color: #f56c6c;
  border: none;
}

.cart-info {
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.cart-price {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.price-symbol {
  font-size: 14px;
  margin-right: 2px;
}

.cart-count {
  font-size: 12px;
  color: #909399;
}

.cart-empty {
  display: flex;
  align-items: center;
  color: #909399;
  font-size: 14px;
}

.cart-action {
  display: flex;
  align-items: center;
  padding-right: 16px;
}

.checkout-button {
  height: 40px;
  padding: 0 20px;
  border-radius: 20px;
  font-weight: 600;
}

@media screen and (max-width: 768px) {
  .floating-cart {
    height: 56px;
  }
  
  .cart-icon {
    width: 45px;
    height: 45px;
    margin-top: -22px;
    margin-right: 12px;
  }
  
  .cart-price {
    font-size: 16px;
  }
  
  .checkout-button {
    height: 36px;
    padding: 0 16px;
    font-size: 14px;
  }
}
</style> 