<template>
  <div class="search-results-page">
    <!-- 顶部搜索栏 -->
    <div class="search-header">
      <div class="back-button" @click="goBack">
        <el-icon><ArrowLeft /></el-icon>
      </div>
      <div class="search-input-wrapper">
        <el-input
          v-model="searchValue"
          placeholder="搜索菜品名称"
          class="search-input"
          clearable
          @keyup.enter="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
      </div>
    </div>

    <!-- 搜索结果信息 -->
    <div class="search-info">
      <div class="search-count">
        <template v-if="loading">
          <el-icon class="loading-icon"><Loading /></el-icon>
          搜索中...
        </template>
        <template v-else>
          共 {{ searchCount }} 个搜索结果
        </template>
      </div>
      <div class="search-filters">
        <el-radio-group v-model="sortType" size="small" @change="handleSortChange" :disabled="loading">
          <el-radio-button value="default">默认</el-radio-button>
          <el-radio-button value="price-asc">价格从低到高</el-radio-button>
          <el-radio-button value="price-desc">价格从高到低</el-radio-button>
          <el-radio-button value="sales">销量优先</el-radio-button>
        </el-radio-group>
      </div>
    </div>

    <!-- 搜索结果列表 -->
    <div class="results-list">
      <!-- 加载状态 -->
      <div v-if="loading" class="loading-container">
        <el-icon class="loading-icon large"><Loading /></el-icon>
        <p>正在搜索中...</p>
      </div>
      
      <!-- 如果没有结果 -->
      <el-empty v-else-if="searchCount === 0 && searchValue.trim()" description="没有找到相关结果，请尝试其他关键词" />
      
      <!-- 展示搜索结果 - 仿美团样式 -->
      <div class="results-items">
        <div v-for="shop in groupedResults" :key="shop.id" class="shop-card">
          <!-- 店铺信息 -->
          <div class="shop-header">
            <div class="shop-avatar">
              <el-image :src="shop.image_url || ''" fit="cover">
                <template #error>
                  <div class="image-placeholder">
                    <el-icon><Picture /></el-icon>
                  </div>
                </template>
              </el-image>
            </div>
            <div class="shop-info">
              <div class="shop-name">{{ shop.name }}</div>
              <div class="shop-stats">
                <span class="shop-rating">
                  <el-rate v-model="shop.rating" disabled :max="5" />
                  <span class="rating-value">{{ shop.rating }}</span>
                </span>
                <span class="shop-sales">月售{{ shop.monthly_sales || 0 }}+</span>
                <span class="shop-time">{{ shop.delivery_time || 30 }}分钟送达</span>
              </div>
              <div class="shop-tags">
                <el-tag size="small" effect="plain" type="success" v-if="shop.is_featured">特色窗口</el-tag>
                <el-tag size="small" effect="plain" v-if="shop.status === 'open'">营业中</el-tag>
                <el-tag size="small" effect="plain" type="info" v-else>已打烊</el-tag>
              </div>
            </div>
          </div>
          
          <!-- 菜品列表 -->
          <div class="dish-list">
            <div 
              v-for="dish in shop.dishes" 
              :key="dish.id" 
              class="dish-item"
              @click="handleDishClick(dish)"
            >
              <div class="dish-image">
                <el-image :src="dish.image_url" fit="cover">
                  <template #error>
                    <div class="image-placeholder">
                      <el-icon><Food /></el-icon>
                    </div>
                  </template>
                </el-image>
                <div v-if="dish.stock <= 0" class="sold-out-mask">
                  <span>已售罄</span>
                </div>
              </div>
              <div class="dish-info">
                <div class="dish-name">{{ dish.name }}</div>
                <div class="dish-desc">{{ dish.description || '暂无描述' }}</div>
                <div class="dish-meta">
                  <span class="dish-sales">月售{{ dish.monthly_sales || 0 }}+</span>
                  <span class="dish-rating">好评率{{ Math.round(dish.positive_rate || 95) }}%</span>
                </div>
                <div class="dish-footer">
                  <div class="dish-price">
                    <span class="price-symbol">¥</span>
                    <span class="price-value">{{ dish.price.toFixed(2) }}</span>
                    <span v-if="dish.original_price" class="original-price">¥{{ dish.original_price.toFixed(2) }}</span>
                  </div>
                  <el-button 
                    type="primary" 
                    circle 
                    class="add-button"
                    :disabled="dish.stock <= 0"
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
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ArrowLeft, Search, Picture, Food, Plus, Loading } from '@element-plus/icons-vue';
import { ElMessage } from 'element-plus';
import { searchDishes } from '@/api/dish';
import { searchWindows } from '@/api/window';

const route = useRoute();
const router = useRouter();

const searchValue = ref('');
const sortType = ref('default');
const dishes = ref([]);
const windows = ref([]);
const loading = ref(false);
const searchCount = ref(0);

// 根据URL参数设置搜索值
onMounted(() => {
  if (route.query.keyword) {
    searchValue.value = route.query.keyword;
    fetchSearchResults();
  }
});

// 过滤后的菜品列表
const filteredDishes = computed(() => {
  if (!searchValue.value.trim()) return [];
  
  const query = searchValue.value.toLowerCase();
  return dishes.value.filter(dish => 
    dish.name.toLowerCase().includes(query) || 
    (dish.description && dish.description.toLowerCase().includes(query)) ||
    (dish.category && dish.category.toLowerCase().includes(query))
  );
});

// 按窗口分组的结果
const groupedResults = computed(() => {
  // 按windowId对菜品分组
  const dishGroups = {};
  
  filteredDishes.value.forEach(dish => {
    if (!dishGroups[dish.windowId]) {
      // 从windows中找到对应窗口
      const window = windows.value.find(w => w.id === dish.windowId) || {
        id: dish.windowId,
        name: dish.windowName || '未知窗口',
        status: 'open',
        rating: 4.5,
        monthly_sales: 500,
        delivery_time: 30
      };
      
      dishGroups[dish.windowId] = {
        ...window,
        dishes: []
      };
    }
    
    dishGroups[dish.windowId].dishes.push(dish);
  });
  
  // 转换为数组
  const result = Object.values(dishGroups);
  
  // 根据排序类型排序店铺
  if (sortType.value === 'price-asc') {
    // 按最低价格排序
    result.sort((a, b) => {
      const minPriceA = Math.min(...a.dishes.map(d => d.price));
      const minPriceB = Math.min(...b.dishes.map(d => d.price));
      return minPriceA - minPriceB;
    });
  } else if (sortType.value === 'price-desc') {
    // 按最高价格排序
    result.sort((a, b) => {
      const maxPriceA = Math.max(...a.dishes.map(d => d.price));
      const maxPriceB = Math.max(...b.dishes.map(d => d.price));
      return maxPriceB - maxPriceA;
    });
  } else if (sortType.value === 'sales') {
    // 按销量排序
    result.sort((a, b) => (b.monthly_sales || 0) - (a.monthly_sales || 0));
  }
  
  return result;
});

// 获取搜索结果
const fetchSearchResults = async () => {
  if (!searchValue.value.trim()) {
    dishes.value = [];
    windows.value = [];
    searchCount.value = 0;
    return;
  }

  loading.value = true;
  try {
    // 并行搜索菜品和窗口
    const [dishResponse, windowResponse] = await Promise.all([
      searchDishes({ 
        keyword: searchValue.value,
        page: 1,
        size: 50 
      }),
      searchWindows({ 
        keyword: searchValue.value,
        page: 1,
        size: 20 
      })
    ]);

    // 处理菜品搜索结果
    if (dishResponse.code === 200) {
      dishes.value = dishResponse.data.list || dishResponse.data.records || dishResponse.data || [];
    } else {
      dishes.value = [];
    }

    // 处理窗口搜索结果
    if (windowResponse.code === 200) {
      windows.value = windowResponse.data.list || windowResponse.data.records || windowResponse.data || [];
    } else {
      windows.value = [];
    }

    // 计算总搜索结果数
    searchCount.value = dishes.value.length + windows.value.length;

    if (searchCount.value === 0) {
      ElMessage.info('未找到相关结果，请尝试其他关键词');
    }

  } catch (error) {
    console.error('搜索失败:', error);
    ElMessage.error('搜索失败，请重试');
    dishes.value = [];
    windows.value = [];
    searchCount.value = 0;
  } finally {
    loading.value = false;
  }
};

// 处理排序方式变化
const handleSortChange = () => {
  // 已经通过计算属性实现了排序
  ElMessage.success(`已按${getSortTypeText()}排序`);
};

// 获取排序文本
const getSortTypeText = () => {
  switch (sortType.value) {
    case 'price-asc':
      return '价格从低到高';
    case 'price-desc':
      return '价格从高到低';
    case 'sales':
      return '销量优先';
    default:
      return '默认';
  }
};

// 处理搜索
const handleSearch = () => {
  if (!searchValue.value.trim()) return;
  
  // 更新URL参数但不重新加载页面
  router.replace({
    query: { ...route.query, keyword: searchValue.value }
  });
  
  // 重新获取搜索结果
  fetchSearchResults();
};

// 处理点击菜品
const handleDishClick = (dish) => {
  // 可以跳转到菜品详情页，或者弹出详情弹窗
  ElMessage.info(`查看菜品：${dish.name}`);
  
  // 返回到主页并显示菜品详情
  router.push({
    name: 'DishList',
    params: { showDish: dish.id }
  });
};

// 处理添加到购物车
const handleAddToCart = (dish) => {
  if (dish.stock <= 0) {
    ElMessage.warning('该菜品已售罄');
    return;
  }
  
  ElMessage.success(`已添加 ${dish.name} 到购物车`);
  
  // 在实际应用中，应该调用全局状态管理来添加购物车
};

// 返回上一页
const goBack = () => {
  router.back();
};
</script>

<style scoped>
.search-results-page {
  min-height: 100vh;
  background-color: #f5f7fa;
  padding-bottom: 20px;
}

.search-header {
  display: flex;
  align-items: center;
  padding: 10px;
  background-color: #fff;
  position: sticky;
  top: 0;
  z-index: 10;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.back-button {
  padding: 10px;
  cursor: pointer;
  color: #303133;
}

.search-input-wrapper {
  flex: 1;
  margin-right: 10px;
}

.search-input {
  width: 100%;
}

.search-info {
  padding: 15px;
  background-color: #fff;
  margin-top: 10px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}

.search-count {
  color: #606266;
  font-size: 14px;
}

.results-list {
  margin-top: 10px;
}

.shop-card {
  background-color: #fff;
  margin-bottom: 10px;
  padding: 15px;
}

.shop-header {
  display: flex;
  margin-bottom: 15px;
}

.shop-avatar {
  width: 60px;
  height: 60px;
  margin-right: 12px;
  border-radius: 4px;
  overflow: hidden;
  flex-shrink: 0;
}

.shop-avatar :deep(.el-image) {
  width: 100%;
  height: 100%;
}

.shop-info {
  flex: 1;
  min-width: 0;
}

.shop-name {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 6px;
  color: #333;
}

.shop-stats {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 6px;
  font-size: 12px;
  color: #666;
}

.shop-rating {
  display: flex;
  align-items: center;
}

.rating-value {
  margin-left: 5px;
}

.shop-tags {
  display: flex;
  gap: 6px;
}

.dish-list {
  margin-top: 10px;
  border-top: 1px solid #f0f0f0;
  padding-top: 10px;
}

.dish-item {
  display: flex;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
}

.dish-item:last-child {
  border-bottom: none;
}

.dish-image {
  width: 90px;
  height: 90px;
  margin-right: 12px;
  border-radius: 4px;
  overflow: hidden;
  flex-shrink: 0;
  position: relative;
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
  background-color: #f5f7fa;
  color: #909399;
}

.sold-out-mask {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: 600;
}

.dish-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.dish-name {
  font-size: 16px;
  font-weight: 500;
  margin-bottom: 6px;
  color: #333;
}

.dish-desc {
  font-size: 12px;
  color: #666;
  margin-bottom: 8px;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
}

.dish-meta {
  display: flex;
  gap: 10px;
  font-size: 12px;
  color: #999;
  margin-bottom: 8px;
}

.dish-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: auto;
}

.dish-price {
  display: flex;
  align-items: baseline;
}

.price-symbol {
  font-size: 12px;
  color: #f56c6c;
}

.price-value {
  font-size: 18px;
  font-weight: 600;
  color: #f56c6c;
}

.original-price {
  font-size: 12px;
  color: #999;
  margin-left: 5px;
  text-decoration: line-through;
}

.add-button {
  font-size: 14px;
}

/* 加载状态样式 */
.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  color: #606266;
}

.loading-icon {
  margin-bottom: 8px;
  animation: rotate 2s linear infinite;
}

.loading-icon.large {
  font-size: 32px;
  margin-bottom: 16px;
}

.search-count .loading-icon {
  margin-right: 8px;
  margin-bottom: 0;
  font-size: 14px;
}

@keyframes rotate {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

/* 移动端适配 */
@media screen and (max-width: 768px) {
  .search-info {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .shop-header {
    flex-direction: column;
  }
  
  .shop-avatar {
    margin-bottom: 10px;
  }
  
  .dish-item {
    flex-direction: row;
  }
  
  .dish-image {
    width: 80px;
    height: 80px;
  }
}
</style> 