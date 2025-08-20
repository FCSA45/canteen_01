<template>
  <div class="all-dishes-container">
    <div class="section-title">全部菜品</div>
    <div class="dishes-grid">
      <div 
        v-for="dish in filteredDishes" 
        :key="dish.id" 
        class="dish-card"
        :class="{ 'out-of-stock': dish.stock <= 0 }"
        @click="$emit('dish-click', dish)"
      >
        <!-- 菜品卡片内容 -->
        <div class="dish-card-content">
          <el-image :src="getImageUrl(dish)" class="dish-image" fit="cover">
            <template #error>
              <div class="image-placeholder">
                <el-icon><Picture /></el-icon>
              </div>
            </template>
          </el-image>
          
          <div class="dish-info">
            <div class="dish-header">
              <div class="dish-title">
                <h4 class="dish-name">{{ dish.name }}</h4>
                <div class="dish-window-info">
                  <el-tag size="small" effect="plain" type="info">
                    {{ dish.windowName }} · {{ getFloorByWindowId(dish.windowId) }}层
                  </el-tag>
                </div>
              </div>
              <el-tag 
                size="small" 
                :type="getCategoryType(dish.category)">
                {{ dish.category }}
              </el-tag>
            </div>
            
            <p class="dish-description">{{ dish.description }}</p>
            
            <div class="dish-tags">
              <el-tag size="small" effect="plain" :type="getTasteTagType(dish.taste)">
                {{ getTasteLabel(dish.taste) }}
              </el-tag>
              <el-tag size="small" effect="plain" :type="dish.stock > 0 ? 'success' : 'danger'">
                {{ dish.stock > 0 ? `库存: ${dish.stock}` : '已售罄' }}
              </el-tag>
              <el-tag size="small" effect="plain" type="warning">
                周销量: {{ dish.weekSales }}
              </el-tag>
            </div>

            <div class="dish-footer">
              <div class="price-info">
                <span class="price-symbol">¥</span>
                <span class="price-value">{{ dish.price.toFixed(2) }}</span>
              </div>
              <el-button 
                type="primary" 
                size="small" 
                class="add-button"
                :disabled="dish.stock === 0"
                @click.stop="handleAddToCart(dish)"
              >
                <el-icon><Plus /></el-icon>
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { Picture, Plus } from '@element-plus/icons-vue';
import { getTasteLabel, getTasteTagType, getCategoryType } from '../utils/dishUtils';
// 引入图片URL处理工具
import { transformImageUrl } from '@/utils/imageUtils';

const props = defineProps({
  dishes: {
    type: Array,
    required: true
  },
  filteredDishes: {
    type: Array,
    required: true
  },
  getFloorByWindowId: {
    type: Function,
    required: true
  }
});

const emit = defineEmits(['dish-click', 'add-to-cart']);

// 获取菜品图片URL - 兼容不同的字段名并转换URL
const getImageUrl = (dish) => {
  const rawUrl = dish.image_url || dish.imageUrl || dish.image || '';
  return transformImageUrl(rawUrl);
};

const handleDishClick = (dish) => {
  emit('dish-click', dish);
};

const handleAddToCart = (dish) => {
  emit('add-to-cart', dish);
};
</script>

<style scoped>
.all-dishes-container {
  margin-bottom: 20px;
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 15px;
  color: #303133;
}

.dishes-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 8px;
  padding: 2px;
  width: 100%;
}

.dish-card {
  background: #ffffff;
  border-radius: 8px;
  overflow: hidden;
  transition: all 0.3s;
  cursor: pointer;
  border: 1px solid #ebeef5;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.05);
  animation: fadeIn 0.3s ease-in-out;
}

.dish-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.1);
}

.dish-card-content {
  padding: 0;
}

.dish-image {
  width: 100%;
  height: 160px;
  object-fit: cover;
  border-radius: 8px 8px 0 0;
}

.image-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f5f7fa;
  color: #909399;
  font-size: 24px;
}

.dish-info {
  padding: 8px;
}

.dish-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 5px;
}

.dish-title {
  flex: 1;
  min-width: 0;
}

.dish-name {
  margin: 0 0 5px 0;
  font-size: 16px;
  font-weight: 500;
  color: #303133;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
}

.dish-window-info {
  margin-top: 4px;
}

.dish-description {
  font-size: 12px;
  color: #606266;
  margin: 5px 0;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
}

.dish-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
  margin: 6px 0;
}

.dish-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 6px;
}

.price-info {
  display: flex;
  align-items: baseline;
}

.price-symbol {
  font-size: 12px;
  color: #f56c6c;
}

.price-value {
  font-size: 20px;
  font-weight: 500;
  color: #f56c6c;
  margin-left: 2px;
}

.add-button {
  padding: 8px;
  transition: all 0.3s;
}

.add-button:hover {
  transform: scale(1.1);
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(5px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 移动端适配 - 保持双列 */
@media screen and (max-width: 768px) {
  .dishes-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 6px;
    padding: 1px;
  }
  
  .dish-image {
    height: 100px;
  }
  
  .dish-info {
    padding: 6px;
  }
  
  .dish-name {
    font-size: 13px;
  }
  
  .dish-description {
    font-size: 11px;
    margin: 3px 0;
    -webkit-line-clamp: 1;
  }
  
  .price-value {
    font-size: 16px;
  }
  
  .add-button {
    padding: 5px;
  }
}

/* 超小屏幕适配 - 保持双列 */
@media screen and (max-width: 393px) {
  .dishes-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 4px;
    padding: 1px;
  }
  
  .dish-card {
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  }
  
  .dish-image {
    height: 80px;
  }
  
  .dish-info {
    padding: 4px;
  }
  
  .dish-header {
    margin-bottom: 3px;
  }
  
  .dish-name {
    font-size: 12px;
    line-height: 1.2;
    margin-bottom: 2px;
  }
  
  .dish-tags {
    gap: 2px;
    margin: 2px 0;
  }
  
  .dish-tags .el-tag {
    font-size: 9px;
    padding: 0 3px;
  }
  
  .dish-description {
    display: none; /* 在超小屏幕上隐藏描述以节省空间 */
  }
  
  .dish-footer {
    margin-top: 3px;
  }
  
  .price-symbol {
    font-size: 10px;
  }
  
  .price-value {
    font-size: 14px;
  }
  
  .add-button {
    padding: 4px;
    min-height: 24px;
    min-width: 24px;
  }
}

/* 超窄屏幕适配 - 确保在极小屏幕上也能保持双列 */
@media screen and (max-width: 320px) {
  .dishes-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 4px;
    padding: 2px;
  }
  
  .dish-card {
    border-radius: 6px;
  }
  
  .dish-image {
    height: 70px;
  }
  
  .dish-info {
    padding: 4px;
  }
  
  .dish-name {
    font-size: 11px;
    margin: 0 0 2px 0;
    -webkit-line-clamp: 1;
  }
  
  .dish-window-info .el-tag {
    transform: scale(0.9);
    transform-origin: left;
  }
  
  .price-value {
    font-size: 12px;
  }
  
  .add-button {
    padding: 2px;
    min-height: 20px;
    min-width: 20px;
    font-size: 10px;
  }
}
</style> 