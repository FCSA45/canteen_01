<template>
  <div class="activity-module">
    <!-- 温馨提示标题 -->
    <div class="activity-header">
      <h3 class="activity-title">温馨提示，请适量点餐</h3>
      <div class="discount-badge">
        <span>折扣</span>
      </div>
    </div>
    
    <!-- 活动商品列表 -->
    <div class="activity-dishes">
      <div
        v-for="dish in dishes"
        :key="dish.id"
        class="activity-dish-card"
        @click="handleDishClick(dish)"
      >
        <!-- 左侧蓝色渐变图片区域 -->
        <div class="dish-image-area">
          <div class="delivery-badge">
            <span>即时配送</span>
          </div>
          <el-image
            v-if="dish.image"
            :src="dish.image"
            fit="cover"
            class="dish-image"
          >
            <template #error>
              <div class="image-placeholder">
                <el-icon><Picture /></el-icon>
              </div>
            </template>
          </el-image>
          <div v-else class="image-placeholder">
            <el-icon><Picture /></el-icon>
          </div>
        </div>
        
        <!-- 右侧商品信息 -->
        <div class="dish-info">
          <!-- 商品标题 -->
          <h4 class="dish-title">{{ dish.name }}</h4>
          
          <!-- 商品描述 -->
          <p class="dish-description">{{ dish.description }}</p>
          
          <!-- 统计信息 -->
          <div class="dish-stats">
            <span class="sales-count">{{ dish.salesCount }}+人想买</span>
            <span class="rating">好评率{{ dish.rating }}%</span>
          </div>
          
          <!-- 标签组 -->
          <div class="dish-tags">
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
              <span v-if="dish.originalPrice" class="original-price">¥{{ dish.originalPrice }}</span>
            </div>
            
            <!-- 添加按钮 -->
            <div class="add-button" @click.stop="handleAddToCart(dish)">
              <el-icon><Plus /></el-icon>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { Picture, Plus } from '@element-plus/icons-vue';

const props = defineProps({
  dishes: {
    type: Array,
    default: () => []
  }
});

const emit = defineEmits(['dish-click', 'add-to-cart']);

const handleDishClick = (dish) => {
  emit('dish-click', dish);
};

const handleAddToCart = (dish) => {
  emit('add-to-cart', dish);
};
</script>

<style scoped>
.activity-module {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

/* 活动头部 */
.activity-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 0;
}

.activity-title {
  font-size: 16px;
  font-weight: 600;
  color: #333333;
  margin: 0;
  text-align: center;
  flex: 1;
}

.discount-badge {
  background: linear-gradient(135deg, #ff4757 0%, #ff6b35 100%);
  color: #ffffff;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 600;
}

/* 活动商品列表 */
.activity-dishes {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.activity-dish-card {
  display: flex;
  background: #ffffff;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  cursor: pointer;
  transition: all 0.2s ease;
}

.activity-dish-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
  transform: translateY(-2px);
}

/* 左侧图片区域 */
.dish-image-area {
  position: relative;
  width: 120px;
  height: 120px;
  background: linear-gradient(135deg, #4A90E2 0%, #7BB3F0 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.delivery-badge {
  position: absolute;
  top: 8px;
  left: 8px;
  background: rgba(255, 255, 255, 0.9);
  color: #4A90E2;
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 10px;
  font-weight: 500;
  z-index: 2;
}

.dish-image {
  width: 100%;
  height: 100%;
}

.image-placeholder {
  width: 60px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: rgba(255, 255, 255, 0.7);
  font-size: 24px;
}

/* 右侧商品信息 */
.dish-info {
  flex: 1;
  padding: 12px;
  display: flex;
  flex-direction: column;
  gap: 8px;
  position: relative;
}

.dish-title {
  font-size: 15px;
  font-weight: 600;
  color: #333333;
  margin: 0;
  line-height: 1.3;
}

.dish-description {
  font-size: 13px;
  color: #666666;
  margin: 0;
  line-height: 1.4;
}

.dish-stats {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 12px;
  color: #999999;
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
  .activity-header {
    padding: 12px 0;
  }
  
  .activity-title {
    font-size: 15px;
  }
  
  .discount-badge {
    font-size: 11px;
    padding: 3px 6px;
  }
  
  .activity-dishes {
    gap: 10px;
  }
  
  .dish-image-area {
    width: 100px;
    height: 100px;
  }
  
  .delivery-badge {
    font-size: 9px;
    padding: 1px 4px;
  }
  
  .dish-info {
    padding: 10px;
    gap: 6px;
  }
  
  .dish-title {
    font-size: 14px;
  }
  
  .dish-description {
    font-size: 12px;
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
  .activity-header {
    padding: 10px 0;
  }
  
  .activity-title {
    font-size: 14px;
  }
  
  .dish-image-area {
    width: 80px;
    height: 80px;
  }
  
  .dish-info {
    padding: 8px;
    gap: 4px;
  }
  
  .dish-title {
    font-size: 13px;
  }
  
  .dish-description {
    font-size: 11px;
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