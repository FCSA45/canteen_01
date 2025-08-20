<template>
  <div class="cart-item" :class="{ 'selected': item.selected }">
    <div class="item-checkbox">
      <el-checkbox v-model="selected" @change="handleSelectChange"></el-checkbox>
    </div>
    <div class="image-container">
      <el-image 
        :src="item.dishImage || ''" 
        class="cart-item-image"
        fit="cover">
        <template #loading>
          <div class="image-placeholder">
            <el-icon><Loading /></el-icon>
          </div>
        </template>
        <template #error>
          <div class="image-placeholder">
            <el-icon><Picture /></el-icon>
          </div>
        </template>
      </el-image>
    </div>
    
    <div class="cart-item-info">
      <div class="cart-item-name">{{ item.dishName || '未知菜品' }}</div>
      <div class="cart-item-price">¥{{ formatPrice(item.price) }}</div>
    </div>
    
    <div class="cart-item-actions">
      <div class="quantity-control">
        <el-button class="ctrl-btn minus-btn" icon="Minus" circle @click="decreaseQuantity"></el-button>
        <span class="quantity-value">{{ quantity }}</span>
        <el-button class="ctrl-btn plus-btn" icon="Plus" circle @click="increaseQuantity"></el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue';
import { Picture, Loading, Plus, Minus } from '@element-plus/icons-vue';

const props = defineProps({
  item: {
    type: Object,
    required: true
  }
});

const emit = defineEmits(['update:selected', 'update:quantity', 'delete']);

const selected = ref(props.item.selected);
const quantity = ref(props.item.quantity);

watch(() => props.item.selected, (newValue) => {
  selected.value = newValue;
});

watch(() => props.item.quantity, (newValue) => {
  quantity.value = newValue;
});

const handleSelectChange = (value) => {
  emit('update:selected', value);
};

const increaseQuantity = () => {
  const newQuantity = quantity.value + 1;
  if (newQuantity <= 99) {
    emit('update:quantity', newQuantity);
  }
};

const decreaseQuantity = () => {
  const newQuantity = quantity.value - 1;
  if (newQuantity <= 0) {
    emit('delete');
  } else {
    emit('update:quantity', newQuantity);
  }
};

// 添加安全的价格格式化方法
const formatPrice = (price) => {
  if (typeof price !== 'number' || isNaN(price)) {
    return '0.00';
  }
  return price.toFixed(2);
};
</script>

<style scoped>
.cart-item {
  display: flex;
  align-items: center;
  padding: 14px 0 14px 40px;
  border-bottom: 1px solid #f5f5f5;
  position: relative;
  transition: all 0.3s ease;
  margin-bottom: 5px;
  background-color: #fff;
}

/* 调整菜品卡片中复选框的位置 */
.item-checkbox {
  position: absolute;
  left: 5px;
}

/* 优化图片容器样式 */
.image-container {
  position: relative;
  width: 70px;
  height: 70px;
  min-width: 70px;
  border-radius: 6px;
  margin-right: 12px;
  overflow: hidden;
  flex-shrink: 0;
}

.cart-item-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.image-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f5f7fa;
  color: #909399;
  font-size: 20px;
}

/* 商品信息布局 */
.cart-item-info {
  flex: 1;
  min-width: 0;
  padding: 0 8px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.cart-item-name {
  font-weight: 500;
  color: #333;
  margin-bottom: 8px;
  font-size: 15px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  line-height: 1.3;
}

.cart-item-price {
  font-weight: 600;
  color: #f56c6c;
  font-size: 15px;
}

/* 数量控制 */
.cart-item-actions {
  margin-left: auto;
  flex-shrink: 0;
}

.quantity-control {
  display: flex;
  align-items: center;
  gap: 4px;
}

.ctrl-btn {
  padding: 0;
  height: 24px;
  width: 24px;
  min-width: 24px;
  background: white;
  color: #666;
  border: 1px solid #dcdfe6;
}

.minus-btn {
  color: #999;
}

.plus-btn {
  color: #f56c6c;
  border-color: #f56c6c;
}

.quantity-value {
  width: 30px;
  text-align: center;
  font-size: 16px;
}

/* 移动端适配 */
@media (max-width: 768px) {
  .cart-item {
    padding: 12px 0 12px 36px;
  }
  
  .image-container {
    width: 60px;
    height: 60px;
    min-width: 60px;
    margin-right: 10px;
  }
  
  .cart-item-info {
    padding: 0 4px;
  }
  
  .cart-item-name {
    font-size: 14px;
    margin-bottom: 6px;
  }
  
  .cart-item-price {
    font-size: 14px;
  }
}

/* 窄屏幕手机适配 */
@media (max-width: 359px) {
  .cart-item {
    flex-wrap: wrap;
    padding: 12px 0 12px 36px;
    gap: 8px;
  }
  
  .cart-item-info {
    padding: 0;
    flex-basis: calc(100% - 80px);
  }
  
  .cart-item-actions {
    margin-top: 5px;
  }
}

/* 深色模式样式 */
@media (prefers-color-scheme: dark) {
  .cart-item {
    background-color: #242424;
    border-color: #333;
  }
  
  .cart-item-name {
    color: #e0e0e0;
  }
  
  .image-placeholder {
    background-color: #333;
    color: #aaa;
  }
}
</style> 