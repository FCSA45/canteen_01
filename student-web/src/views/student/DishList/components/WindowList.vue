<template>
  <div class="window-list-container">
    <!-- 楼层标题栏 -->
    <div class="floor-header">
      <div class="floor-title">
        <el-icon><OfficeBuilding /></el-icon>
        <span>{{ selectedFloor }}层窗口</span>
        <el-tag size="small" type="info" class="window-count-tag">
          {{ windows.length }} 个窗口
        </el-tag>
      </div>
    </div>
    
    <!-- 窗口商家卡片列表 -->
    <div class="merchant-cards-container">
      <el-empty v-if="windows.length === 0" description="暂无窗口" />
      
      <!-- 窗口商家卡片 -->
      <div
        v-for="window in windows"
        :key="window.id"
        class="merchant-card"
        @click="handleMerchantClick(window)"
      >
        <!-- 商家信息栏 -->
        <div class="merchant-info">
          <!-- 商家头像 -->
          <div class="merchant-avatar">
            <el-image
              :src="transformImageUrl(window.imageUrl || '')"
              fit="cover"
              :lazy="true">
              <template #placeholder>
                <div class="avatar-placeholder">
                  <el-icon><Loading /></el-icon>
                </div>
              </template>
              <template #error>
                <div class="avatar-placeholder">
                  <el-icon><Picture /></el-icon>
                </div>
              </template>
            </el-image>
          </div>
          
          <!-- 商家详情 -->
          <div class="merchant-details">
            <!-- 商家名称 -->
            <div class="merchant-name">{{ window.name }}</div>
            
            <!-- 评分和销量 -->
            <div class="merchant-rating">
              <el-rate
                :model-value="window.rating || 4.5"
                disabled
                :max="5"
                :size="12"
                :show-score="false"
              />
              <span class="rating-score">{{ (window.rating || 4.5).toFixed(1) }}</span>
              <span class="sales-info">月售{{ window.monthlyOrders || window.todaySales || 0 }}+</span>
            </div>
            
            <!-- 商家状态和信息 -->
            <div class="merchant-status">
              <el-tag 
                :type="window.status === 'open' ? 'success' : 'info'" 
                size="small"
                class="status-tag">
                {{ window.status === 'open' ? '营业中' : '已打烊' }}
              </el-tag>
              <span v-if="window.queueCount > 0" class="queue-info">
                排队{{ window.queueCount }}人
              </span>
              <span v-if="window.estimatedWaitTime > 0" class="wait-time">
                预计{{ window.estimatedWaitTime }}分钟
              </span>
            </div>
          </div>
        </div>
        
        <!-- 商品列表栏 -->
        <div class="dishes-section">
          <!-- 加载状态 -->
          <div v-if="loadingDishes[window.id]" class="dishes-loading">
            <el-icon class="is-loading"><Loading /></el-icon>
            <span>加载菜品中...</span>
          </div>
          
          <!-- 菜品横向滚动列表 -->
          <div v-else-if="windowDishes[window.id] && windowDishes[window.id].length > 0" class="dishes-scroll">
            <div class="dishes-list">
              <div
                v-for="dish in windowDishes[window.id].slice(0, 6)"
                :key="dish.id"
                class="dish-item"
                @click.stop="handleDishClick(dish)"
              >
                <!-- 菜品图片 -->
                <div class="dish-image">
                  <el-image
                    :src="transformImageUrl(dish.image || '')"
                    fit="cover"
                    :lazy="true">
                    <template #placeholder>
                      <div class="dish-image-placeholder">
                        <el-icon><Loading /></el-icon>
                      </div>
                    </template>
                    <template #error>
                      <div class="dish-image-placeholder">
                        <el-icon><Picture /></el-icon>
                      </div>
                    </template>
                  </el-image>
                  
                  <!-- 菜品标签 -->
                  <div class="dish-tags">
                    <el-tag v-if="dish.isRecommended" size="small" type="warning" class="dish-tag">
                      推荐
                    </el-tag>
                    <el-tag v-if="dish.isHot" size="small" type="danger" class="dish-tag">
                      热销
                    </el-tag>
                    <el-tag v-if="dish.isNew" size="small" type="success" class="dish-tag">
                      新品
                    </el-tag>
                  </div>
                </div>
                
                <!-- 菜品信息 -->
                <div class="dish-info">
                  <div class="dish-name">{{ dish.name }}</div>
                  <div class="dish-price">
                    <span class="current-price">¥{{ dish.price }}</span>
                    <span v-if="dish.originalPrice && dish.originalPrice > dish.price" class="original-price">
                      ¥{{ dish.originalPrice }}
                    </span>
                  </div>
                  <div class="dish-sales">月售{{ dish.salesCount || 0 }}</div>
                </div>
                
                <!-- 添加按钮 -->
                <div class="add-button" @click.stop="handleAddToCart(dish)">
                  <el-icon><Plus /></el-icon>
                </div>
              </div>
            </div>
            
            <!-- 查看更多按钮 -->
            <div v-if="windowDishes[window.id].length > 6" class="view-more">
              <el-button 
                text 
                size="small" 
                @click.stop="handleViewMore(window)">
                查看全部{{ windowDishes[window.id].length }}个商品
                <el-icon><ArrowRight /></el-icon>
              </el-button>
            </div>
          </div>
          
          <!-- 暂无菜品 -->
          <div v-else class="no-dishes">
            <span>暂无菜品</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue';
import { useRouter } from 'vue-router';
import { OfficeBuilding, Picture, Loading, Plus, ArrowRight } from '@element-plus/icons-vue';
import { ElMessage } from 'element-plus';
// 引入图片URL处理工具
import { transformImageUrl } from '@/utils/imageUtils';

const router = useRouter();

const props = defineProps({
  windows: {
    type: Array,
    required: true
  },
  selectedFloor: {
    type: Number,
    required: true
  },
  selectedWindow: {
    type: Object,
    default: null
  },
  windowSortType: {
    type: String,
    default: 'default'
  },
  isWindowOpen: {
    type: Function,
    required: true
  },
  getWindowDishesCount: {
    type: Function,
    required: true
  },
  windowDishes: {
    type: Object,
    default: {}
  },
  loadingDishes: {
    type: Object,
    default: {}
  }
});

const emit = defineEmits(['update:selectedWindow', 'update:windowSortType']);

// 处理窗口选择
const handleSelectWindow = (window) => {
  console.log('选择的窗口:', window);
  // 使用路由导航到窗口详情页面
  router.push(`/student/window/${window.id}`);
};

// 处理商家点击
const handleMerchantClick = (window) => {
  console.log('选择的窗口:', window);
  // 使用路由导航到窗口详情页面
  router.push(`/student/window/${window.id}`);
};

// 处理菜品点击
const handleDishClick = (dish) => {
  console.log('选择的菜品:', dish);
  // 使用命名路由，避免路径拼写错误
  router.push({ name: 'DishDetail', params: { id: dish.id } });
};

// 处理添加到购物车
const handleAddToCart = async (dish) => {
  console.log('添加到购物车:', dish);
  
  if (dish.stock <= 0) {
    ElMessage.warning('该菜品已售罄');
    return;
  }
  
  try {
    // 导入addToCart API
    const { addToCart } = await import('@/api/cart');
    
    // 构建添加到购物车的请求数据
    const addToCartData = {
      dishId: dish.id,
      windowId: dish.windowId || dish.window_id,
      restaurantId: dish.restaurantId,
      quantity: 1,
      price: dish.price,
      specifications: dish.specifications || '',
      remark: ''
    };
    
    console.log('添加到购物车数据:', addToCartData);
    
    // 调用API添加到购物车
    const response = await addToCart(addToCartData);
    
    if (response.code === 200) {
      ElMessage.success(`已添加 ${dish.name} 到购物车`);
    } else {
      ElMessage.error(response.message || '添加到购物车失败');
    }
  } catch (error) {
    console.error('添加到购物车失败:', error);
    
    // 如果是认证错误，提示用户登录
    if (error.response?.status === 401 || error.message?.includes('未登录')) {
      ElMessage.error('请先登录后再添加商品到购物车');
    } else {
      ElMessage.error('添加到购物车失败，请稍后重试');
    }
  }
};

// 处理查看更多
const handleViewMore = (window) => {
  console.log('查看更多:', window);
  // 实现查看更多的逻辑
};
</script>

<style scoped>
/* 窗口列表容器样式 */
.window-list-container {
  width: 100%;
  background: #f5f5f5;
  display: flex;
  flex-direction: column;
  padding: 0;
}

/* 楼层标题栏 */
.floor-header {
  background: #ffffff;
  padding: 16px;
  border-bottom: 1px solid #ebeef5;
  position: sticky;
  top: 0;
  z-index: 10;
}

.floor-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  font-size: 16px;
  color: #303133;
}

.window-count-tag {
  margin-left: 8px;
}

/* 商家卡片容器 */
.merchant-cards-container {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 8px 0;
}

/* 商家卡片 */
.merchant-card {
  background: #ffffff;
  border-radius: 8px;
  margin: 0 12px;
  overflow: hidden;
  cursor: pointer;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  transition: all 0.2s ease;
}

.merchant-card:hover {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

/* 商家信息栏 */
.merchant-info {
  display: flex;
  align-items: flex-start;
  padding: 16px;
  gap: 12px;
  border-bottom: 1px solid #f0f0f0;
}

/* 商家头像 */
.merchant-avatar {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  overflow: hidden;
  flex-shrink: 0;
}

.merchant-avatar :deep(.el-image) {
  width: 100%;
  height: 100%;
}

.avatar-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f5f7fa;
  color: #909399;
  font-size: 20px;
}

/* 商家详情 */
.merchant-details {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.merchant-name {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  line-height: 1.3;
  margin-bottom: 4px;
}

.merchant-rating {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 4px;
}

.rating-score {
  font-size: 12px;
  color: #ff6b35;
  font-weight: 500;
}

.sales-info {
  font-size: 12px;
  color: #909399;
  margin-left: 4px;
}

.merchant-status {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.status-tag {
  font-size: 11px;
}

.queue-info, .wait-time {
  font-size: 11px;
  color: #909399;
}

/* 商品列表栏 */
.dishes-section {
  padding: 12px 16px 16px;
}

/* 加载状态 */
.dishes-loading {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 20px;
  color: #909399;
  font-size: 13px;
}

/* 菜品横向滚动 */
.dishes-scroll {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.dishes-list {
  display: flex;
  gap: 12px;
  overflow-x: auto;
  padding-bottom: 4px;
  scrollbar-width: none;
  -ms-overflow-style: none;
}

.dishes-list::-webkit-scrollbar {
  display: none;
}

/* 菜品项 */
.dish-item {
  position: relative;
  min-width: 120px;
  background: #ffffff;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  border: 1px solid #f0f0f0;
  transition: all 0.2s ease;
}

.dish-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

/* 菜品图片 */
.dish-image {
  position: relative;
  width: 120px;
  height: 80px;
  overflow: hidden;
}

.dish-image :deep(.el-image) {
  width: 100%;
  height: 100%;
}

.dish-image-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f5f7fa;
  color: #c0c4cc;
  font-size: 16px;
}

/* 菜品标签 */
.dish-tags {
  position: absolute;
  top: 4px;
  left: 4px;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.dish-tag {
  font-size: 10px;
  height: 16px;
  line-height: 16px;
  padding: 0 4px;
  border: none;
}

/* 菜品信息 */
.dish-info {
  padding: 8px;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.dish-name {
  font-size: 13px;
  font-weight: 500;
  color: #303133;
  line-height: 1.2;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 1;
  overflow: hidden;
}

.dish-price {
  display: flex;
  align-items: center;
  gap: 4px;
}

.current-price {
  font-size: 14px;
  font-weight: 600;
  color: #ff6b35;
}

.original-price {
  font-size: 11px;
  color: #909399;
  text-decoration: line-through;
}

.dish-sales {
  font-size: 11px;
  color: #909399;
}

/* 添加按钮 */
.add-button {
  position: absolute;
  bottom: 8px;
  right: 8px;
  width: 24px;
  height: 24px;
  background: #ff6b35;
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s ease;
  font-size: 12px;
}

.add-button:hover {
  background: #e55a2b;
  transform: scale(1.1);
}

/* 查看更多按钮 */
.view-more {
  display: flex;
  justify-content: center;
  margin-top: 8px;
}

.view-more .el-button {
  font-size: 12px;
  color: #409eff;
}

/* 暂无菜品 */
.no-dishes {
  display: flex;
  justify-content: center;
  padding: 20px;
  color: #909399;
  font-size: 13px;
}

/* 移动端适配 */
@media screen and (max-width: 480px) {
  .floor-header {
    padding: 12px;
  }
  
  .merchant-card {
    margin: 0 8px;
  }
  
  .merchant-info {
    padding: 12px;
    gap: 10px;
  }
  
  .merchant-avatar {
    width: 50px;
    height: 50px;
  }
  
  .merchant-name {
    font-size: 15px;
  }
  
  .dishes-section {
    padding: 10px 12px 12px;
  }
  
  .dish-item {
    min-width: 100px;
  }
  
  .dish-image {
    width: 100px;
    height: 70px;
  }
  
  .dishes-list {
    gap: 8px;
  }
}

/* 超小屏幕适配 */
@media screen and (max-width: 360px) {
  .merchant-card {
    margin: 0 4px;
  }
  
  .merchant-info {
    padding: 10px;
    gap: 8px;
  }
  
  .merchant-avatar {
    width: 45px;
    height: 45px;
  }
  
  .merchant-name {
    font-size: 14px;
  }
  
  .dish-item {
    min-width: 90px;
  }
  
  .dish-image {
    width: 90px;
    height: 60px;
  }
}
</style> 