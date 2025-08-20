<template>
  <div class="dish-card" @click="handleDishClick">
    <!-- 左侧菜品图片 -->
    <div class="dish-image">
      <el-image
        :src="dish.image || ''"
        fit="cover"
        :lazy="true"
      >
        <template #placeholder>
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
    
    <!-- 右侧菜品信息 -->
    <div class="dish-info">
      <!-- 菜品名称 -->
      <h4 class="dish-name">{{ dish.name }}</h4>
      
      <!-- 统计信息 -->
      <div class="dish-stats">
        <span class="sales-count">{{ dish.salesCount }}人想买</span>
        <span class="rating">好评率{{ dish.rating }}%</span>
      </div>
      
      <!-- 标签组 -->
      <div class="dish-tags" v-if="dish.tags && dish.tags.length > 0">
        <el-tag
          v-for="tag in dish.tags"
          :key="tag.text"
          :type="tag.type"
          size="small"
          class="dish-tag"
        >
          {{ tag.text }}
        </el-tag>
      </div>
      
      <!-- 价格区域 -->
      <div class="price-area">
        <div class="price-info">
          <span class="current-price">第1件¥{{ dish.price }}</span>
          <span v-if="dish.originalPrice && dish.originalPrice > dish.price" class="original-price">
            ¥{{ dish.originalPrice }}
          </span>
        </div>
        
        <!-- 添加按钮 -->
        <div class="add-button" @click.stop="handleAddToCart">
          <el-icon><Plus /></el-icon>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { Loading, Picture, Plus } from '@element-plus/icons-vue';

const props = defineProps({
  dish: {
    type: Object,
    required: true
  }
});

const emit = defineEmits(['dish-click', 'add-to-cart']);

const handleDishClick = () => {
  emit('dish-click', props.dish);
};

const handleAddToCart = () => {
  emit('add-to-cart', props.dish);
};
</script>

<style scoped>
.dish-card {
  display: flex;
  background: #ffffff;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  cursor: pointer;
  transition: all 0.2s ease;
  border: 1px solid #f0f0f0;
}

.dish-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  transform: translateY(-1px);
}

/* 左侧菜品图片 */
.dish-image {
  width: 100px;
  height: 100px;
  flex-shrink: 0;
  overflow: hidden;
}

.dish-image :deep(.el-image) {
  width: 100%;
  height: 100%;
}

.image-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
  color: #c0c4cc;
  font-size: 20px;
}

/* 右侧菜品信息 */
.dish-info {
  flex: 1;
  padding: 12px;
  display: flex;
  flex-direction: column;
  gap: 6px;
  position: relative;
  min-width: 0;
}

.dish-name {
  font-size: 15px;
  font-weight: 600;
  color: #333333;
  margin: 0;
  line-height: 1.3;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
}

/* 统计信息 */
.dish-stats {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 12px;
}

.sales-count {
  color: #666666;
}

.rating {
  color: #52c41a;
}

/* 标签组 */
.dish-tags {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
}

.dish-tag {
  font-size: 10px;
  height: 18px;
  line-height: 18px;
  padding: 0 4px;
  border: none;
}

.dish-tag.el-tag--info {
  background: #f0f0f0;
  color: #666666;
}

.dish-tag.el-tag--danger {
  background: #ff4757;
  color: #ffffff;
}

.dish-tag.el-tag--warning {
  background: #ff6b35;
  color: #ffffff;
}

.dish-tag.el-tag--success {
  background: #52c41a;
  color: #ffffff;
}

/* 价格区域 */
.price-area {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: auto;
}

.price-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.current-price {
  font-size: 16px;
  font-weight: 600;
  color: #ff4757;
}

.original-price {
  font-size: 12px;
  color: #999999;
  text-decoration: line-through;
}

/* 添加按钮 */
.add-button {
  width: 28px;
  height: 28px;
  background: #ff4757;
  color: #ffffff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s ease;
  font-size: 14px;
  flex-shrink: 0;
}

.add-button:hover {
  background: #e63946;
  transform: scale(1.1);
}

.add-button:active {
  transform: scale(0.95);
}

/* 移动端适配 */
@media screen and (max-width: 480px) {
  .dish-image {
    width: 80px;
    height: 80px;
  }
  
  .dish-info {
    padding: 10px;
    gap: 5px;
  }
  
  .dish-name {
    font-size: 14px;
  }
  
  .dish-stats {
    gap: 8px;
    font-size: 11px;
  }
  
  .current-price {
    font-size: 15px;
  }
  
  .original-price {
    font-size: 11px;
  }
  
  .add-button {
    width: 26px;
    height: 26px;
    font-size: 12px;
  }
}

/* 超小屏幕适配 */
@media screen and (max-width: 360px) {
  .dish-image {
    width: 70px;
    height: 70px;
  }
  
  .dish-info {
    padding: 8px;
    gap: 4px;
  }
  
  .dish-name {
    font-size: 13px;
  }
  
  .dish-stats {
    gap: 6px;
    font-size: 10px;
  }
  
  .current-price {
    font-size: 14px;
  }
  
  .add-button {
    width: 24px;
    height: 24px;
    font-size: 11px;
  }
}
</style> 