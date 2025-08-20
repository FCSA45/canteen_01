<template>
  <div class="mobile-menu-layout">
    <!-- 分类标签 -->
    <div class="category-tabs">
      <div 
        v-for="category in categories" 
        :key="category"
        class="category-tab"
        :class="{ 'active': activeCategory === category }"
        @click="activeCategory = category">
        {{ category }}
      </div>
    </div>
    
    <!-- 菜品列表 -->
    <div class="dish-list">
      <div 
        v-for="dish in filteredDishes" 
        :key="dish.id"
        class="mobile-dish-item">
        <img :src="dish.image || '/default-dish.jpg'" :alt="dish.name">
        <div class="dish-content">
          <h6>{{ dish.name }}</h6>
          <p class="dish-desc">{{ dish.description || '经典美味' }}</p>
          <div class="dish-price">¥{{ dish.price }}</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, computed } from 'vue'

export default {
  name: 'MobileMenuLayout',
  props: {
    dishes: {
      type: Array,
      default: () => []
    },
    categories: {
      type: Array,
      default: () => []
    }
  },
  setup(props) {
    const activeCategory = ref(props.categories[0] || '全部')
    
    const filteredDishes = computed(() => {
      if (!activeCategory.value || activeCategory.value === '全部') {
        return props.dishes
      }
      return props.dishes.filter(dish => dish.category_name === activeCategory.value)
    })
    
    return {
      activeCategory,
      filteredDishes
    }
  }
}
</script>

<style scoped>
.mobile-menu-layout {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.category-tabs {
  display: flex;
  overflow-x: auto;
  padding: 8px 12px;
  background: #f8f9fa;
  border-bottom: 1px solid #eee;
}

.category-tab {
  padding: 6px 12px;
  margin-right: 8px;
  border-radius: 12px;
  background: #fff;
  border: 1px solid #eee;
  font-size: 12px;
  white-space: nowrap;
  cursor: pointer;
  transition: all 0.3s ease;
}

.category-tab.active {
  background: #409eff;
  color: white;
  border-color: #409eff;
}

.dish-list {
  flex: 1;
  overflow-y: auto;
  padding: 8px;
}

.mobile-dish-item {
  display: flex;
  padding: 8px;
  margin-bottom: 8px;
  background: white;
  border-radius: 6px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.mobile-dish-item img {
  width: 50px;
  height: 50px;
  object-fit: cover;
  border-radius: 4px;
  margin-right: 10px;
}

.dish-content {
  flex: 1;
}

.dish-content h6 {
  margin: 0 0 4px 0;
  font-size: 14px;
  color: #303133;
}

.dish-desc {
  margin: 0 0 4px 0;
  font-size: 11px;
  color: #909399;
  line-height: 1.2;
}

.dish-price {
  font-weight: bold;
  color: #f56c6c;
  font-size: 13px;
}
</style> 