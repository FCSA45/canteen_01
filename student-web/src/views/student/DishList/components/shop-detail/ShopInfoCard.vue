<template>
  <div class="shop-info-card">
    <div class="card-content">
      <!-- 店铺图片 -->
      <div class="shop-image">
        <el-image
          :src="shopInfo.image || ''"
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
      
      <!-- 店铺信息 -->
      <div class="shop-info">
        <!-- 店铺名称 -->
        <div class="shop-name">{{ shopInfo.name || '未知窗口' }}</div>
        
        <!-- 标签组 -->
        <div class="shop-tags">
          <el-tag
            v-for="tag in shopInfo.tags"
            :key="tag.text"
            :type="tag.type"
            size="small"
            class="shop-tag"
          >
            {{ tag.text }}
          </el-tag>
        </div>
        
        <!-- 统计信息 -->
        <div class="shop-stats">
          <!-- 评分 -->
          <div class="stat-item">
            <el-rate
              :model-value="shopInfo.rating || 0"
              disabled
              :max="5"
              size="small"
              :show-score="false"
            />
            <span class="rating-score">{{ (shopInfo.rating || 0).toFixed(1) }}</span>
          </div>
          
          <!-- 销量 -->
          <div class="stat-item">
            <span class="stat-text">已售{{ formatSales(shopInfo.monthlyOrders || 0) }}+</span>
          </div>
          
          <!-- 制作时间 -->
          <div class="stat-item">
            <span class="stat-text">{{ shopInfo.deliveryTime || 0 }}分钟制作</span>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 加载状态 -->
    <div v-if="isLoading" class="loading-overlay">
      <el-icon class="is-loading"><Loading /></el-icon>
      <span>加载中...</span>
    </div>
  </div>
</template>

<script setup>
import { Loading, Picture } from '@element-plus/icons-vue';

const props = defineProps({
  shopInfo: {
    type: Object,
    required: true
  },
  isLoading: {
    type: Boolean,
    default: false
  }
});

// 格式化销量显示
const formatSales = (sales) => {
  if (sales >= 10000) {
    return (sales / 10000).toFixed(1) + '万';
  } else if (sales >= 1000) {
    return (sales / 1000).toFixed(1) + 'k';
  }
  return sales;
};
</script>

<style scoped>
.shop-info-card {
  position: relative;
  background: linear-gradient(135deg, #8B4513 0%, #D2691E 100%);
  padding: 16px;
  color: #ffffff;
}

.card-content {
  display: flex;
  align-items: flex-start;
  gap: 12px;
}

/* 店铺图片 */
.shop-image {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  overflow: hidden;
  flex-shrink: 0;
}

.shop-image :deep(.el-image) {
  width: 100%;
  height: 100%;
}

.image-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.1);
  color: rgba(255, 255, 255, 0.6);
  font-size: 24px;
}

/* 店铺信息 */
.shop-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
  min-width: 0;
}

.shop-name {
  font-size: 20px;
  font-weight: bold;
  color: #ffffff;
  line-height: 1.2;
  margin-bottom: 4px;
}

/* 标签组 */
.shop-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-bottom: 4px;
}

.shop-tag {
  font-size: 11px;
  height: 20px;
  line-height: 20px;
  padding: 0 6px;
  border: none;
  border-radius: 10px;
}

.shop-tag.el-tag--warning {
  background: #ff6b35;
  color: #ffffff;
}

.shop-tag.el-tag--success {
  background: #52c41a;
  color: #ffffff;
}

/* 统计信息 */
.shop-stats {
  display: flex;
  align-items: center;
  gap: 16px;
  flex-wrap: wrap;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
}

.rating-score {
  color: #ffd700;
  font-weight: 500;
  font-size: 12px;
}

.stat-text {
  color: rgba(255, 255, 255, 0.9);
  font-size: 12px;
}

/* 评分组件样式覆盖 */
.stat-item :deep(.el-rate) {
  height: auto;
}

.stat-item :deep(.el-rate__item) {
  margin-right: 2px;
}

.stat-item :deep(.el-rate__icon) {
  color: #ffd700;
  font-size: 12px;
}

/* 加载状态 */
.loading-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(139, 69, 19, 0.8);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #ffffff;
  font-size: 14px;
}

.loading-overlay .el-icon {
  font-size: 24px;
}

/* 移动端适配 */
@media screen and (max-width: 480px) {
  .shop-info-card {
    padding: 12px;
  }
  
  .card-content {
    gap: 10px;
  }
  
  .shop-image {
    width: 70px;
    height: 70px;
  }
  
  .shop-name {
    font-size: 18px;
  }
  
  .shop-stats {
    gap: 12px;
  }
  
  .stat-item {
    font-size: 11px;
  }
  
  .rating-score {
    font-size: 11px;
  }
  
  .stat-text {
    font-size: 11px;
  }
}

/* 超小屏幕适配 */
@media screen and (max-width: 360px) {
  .shop-info-card {
    padding: 10px;
  }
  
  .card-content {
    gap: 8px;
  }
  
  .shop-image {
    width: 60px;
    height: 60px;
  }
  
  .shop-name {
    font-size: 16px;
  }
  
  .shop-tags {
    gap: 4px;
  }
  
  .shop-tag {
    font-size: 10px;
    height: 18px;
    line-height: 18px;
    padding: 0 5px;
  }
  
  .shop-stats {
    gap: 8px;
    flex-direction: column;
    align-items: flex-start;
  }
}
</style> 