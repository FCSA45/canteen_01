<template>
  <div class="content-area">
    <div class="content-scroll" ref="scrollContainer" @scroll="handleScroll">
      <!-- 活动模块 -->
      <div class="category-section" :data-category="'activity'" ref="categorySection-activity">
        <div class="section-title">
          <span>活动</span>
        </div>
        <ActivityModule 
          :dishes="getDishesByCategory('activity')"
          @dish-click="handleDishClick"
          @add-to-cart="handleAddToCart"
        />
      </div>
      
      <!-- 所有分类的菜品 -->
      <div 
        v-for="category in categories.filter(c => c.id !== 'activity')" 
        :key="category.id"
        class="category-section"
        :data-category="category.id"
        :ref="el => setCategoryRef(category.id, el)"
      >
        <!-- 分类标题 -->
        <div class="section-title">
          <span>{{ getCategoryName(category.id) }}</span>
        </div>
        
        <!-- 菜品列表 -->
        <div class="dishes-list" v-if="getDishesByCategory(category.id).length > 0">
          <DishCard
            v-for="dish in getDishesByCategory(category.id)"
            :key="dish.id"
            :dish="dish"
            @click="handleDishClick(dish)"
            @add-to-cart="handleAddToCart(dish)"
          />
        </div>
        
        <!-- 空状态 -->
        <div class="empty-dishes" v-else>
          <div class="empty-content">
            <el-empty 
              :image-size="80" 
              :description="`${getCategoryName(category.id)}暂无菜品`"
            />
          </div>
        </div>
      </div>
      
      <!-- 底部留白 -->
      <div class="bottom-spacer"></div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue';
import { ElEmpty } from 'element-plus';

// 引入子组件
import ActivityModule from './ActivityModule.vue';
import DishCard from './DishCard.vue';

const props = defineProps({
  activeCategory: {
    type: String,
    required: true
  },
  allDishes: {
    type: Array,
    default: () => []
  },
  categories: {
    type: Array,
    default: () => []
  },
  isLoading: {
    type: Boolean,
    default: false
  }
});

const emit = defineEmits(['dish-click', 'add-to-cart', 'category-change']);

// 滚动容器引用
const scrollContainer = ref(null);
const categoryRefs = ref({});

// IntersectionObserver实例
let observer = null;
// 滚动状态锁，防止程序化滚动触发IntersectionObserver
let isScrollingProgrammatically = false;

// 设置分类引用
const setCategoryRef = (categoryId, el) => {
  if (el) {
    categoryRefs.value[categoryId] = el;
  }
};

// 根据分类获取菜品
const getDishesByCategory = (categoryId) => {
  if (categoryId === 'activity') {
    // 活动分类返回活动商品
    return [
      {
        id: 'activity-1',
        name: '营业期间正常配送请点我',
        description: '正常配送｜正常配送点我',
        image: '',
        price: 0.01,
        originalPrice: 10,
        salesCount: 200,
        rating: 97,
        tags: [
          { text: '单点不送', type: 'info' },
          { text: '0.1折限1件', type: 'danger' }
        ],
        isActivity: true
      }
    ];
  }
  
  return props.allDishes.filter(dish => dish.categoryId === categoryId);
};

const getCategoryName = (categoryId) => {
  // 优先从真实分类数据中查找
  const category = props.categories.find(cat => cat.id === categoryId);
  if (category) {
    return category.name;
  }
  
  // 活动分类的特殊处理
  if (categoryId === 'activity') {
    return '活动';
  }
  
  // 如果找不到对应分类，返回默认名称
  return '未知分类';
};

const handleDishClick = (dish) => {
  emit('dish-click', dish);
};

const handleAddToCart = (dish) => {
  emit('add-to-cart', dish);
};

// 滚动处理函数
const handleScroll = () => {
  // 通过IntersectionObserver处理，这里可以添加额外的滚动逻辑
};

// 跳转到指定分类
const scrollToCategory = (categoryId) => {
  const categoryElement = categoryRefs.value[categoryId];
  
  if (categoryElement && scrollContainer.value) {
    // 设置滚动锁，防止触发IntersectionObserver
    isScrollingProgrammatically = true;
    
    const elementTop = categoryElement.offsetTop - 20; // 留一些顶部边距
    
    scrollContainer.value.scrollTo({
      top: elementTop,
      behavior: 'smooth'
    });
    
    // 滚动完成后释放锁
    setTimeout(() => {
      isScrollingProgrammatically = false;
    }, 1200); // 延长锁定时间，确保滚动动画完全完成
  }
};

// 设置IntersectionObserver
const setupIntersectionObserver = () => {
  if (!scrollContainer.value) return;
  
  const options = {
    root: scrollContainer.value,
    rootMargin: '-20% 0px -30% 0px', // 当分类在中部40%区域时触发
    threshold: 0.6 // 分类区域60%可见时触发，避免过于敏感
  };
  
  observer = new IntersectionObserver((entries) => {
    // 如果正在程序化滚动，忽略IntersectionObserver事件
    if (isScrollingProgrammatically) {
      return;
    }
    
    // 找到最大intersectionRatio的entry
    let maxRatio = 0;
    let activeEntry = null;
    
    entries.forEach(entry => {
      if (entry.isIntersecting && entry.intersectionRatio > maxRatio) {
        maxRatio = entry.intersectionRatio;
        activeEntry = entry;
      }
    });
    
    if (activeEntry) {
      const categoryId = activeEntry.target.dataset.category;
      if (categoryId && categoryId !== props.activeCategory) {
        console.log('切换到分类:', categoryId);
        // 添加节流，避免频繁触发
        clearTimeout(observer.timer);
        observer.timer = setTimeout(() => {
          emit('category-change', categoryId, 'scroll'); // 标识来源为滚动
        }, 300); // 增加节流时间到300ms，避免频繁切换
      }
    }
    
    // 备用逻辑：如果没有找到最大ratio的entry，使用第一个可见的
    if (!activeEntry) {
      entries.forEach(entry => {
        if (entry.isIntersecting) {
          const categoryId = entry.target.dataset.category;
          if (categoryId && categoryId !== props.activeCategory) {
            clearTimeout(observer.timer);
            observer.timer = setTimeout(() => {
              emit('category-change', categoryId, 'scroll'); // 标识来源为滚动
            }, 300); // 统一节流时间
          }
        }
      });
    }
  }, options);
  
  // 观察所有分类区域
  nextTick(() => {
    const activitySection = scrollContainer.value?.querySelector('[data-category="activity"]');
    if (activitySection) {
      observer.observe(activitySection);
    }
    
    Object.values(categoryRefs.value).forEach(el => {
      if (el) {
        observer.observe(el);
      }
    });
  });
};

// 生命周期
onMounted(() => {
  nextTick(() => {
    setupIntersectionObserver();
  });
});

onUnmounted(() => {
  if (observer) {
    clearTimeout(observer.timer);
    observer.disconnect();
  }
});

// 暴露方法给父组件
defineExpose({
  scrollToCategory
});
</script>

<style scoped>
.content-area {
  flex: 1;
  background: #ffffff;
  display: flex;
  flex-direction: column;
  height: 100%; /* 使用父容器的完整高度 */
  position: relative; /* 确保滚动容器定位正确 */
  overflow: hidden; /* 防止外层滚动 */
}

.content-scroll {
  flex: 1;
  overflow-y: auto; /* 确保可以滚动 */
  overflow-x: hidden; /* 隐藏横向滚动 */
  padding: 16px;
  -webkit-overflow-scrolling: touch; /* iOS滚动优化 */
  /* 使用更精确的高度计算 */
  /* 250px头部 + 70px底部 = 320px，再减去一些边距 */
  max-height: calc(100vh - 340px);
  height: calc(100vh - 340px);
}

/* 分类区域 */
.category-section {
  margin-bottom: 20px;
}

.category-section:last-child {
  margin-bottom: 0;
}

/* 菜品区域 */
.dishes-section {
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding-bottom: 20px; /* 底部留白 */
  /* 移除min-height限制，让内容自然展开 */
}

.section-title {
  display: flex;
  align-items: center;
  padding: 12px 0 8px 0;
  border-bottom: 2px solid #ff4757;
  margin-bottom: 12px;
  position: sticky;
  top: 0;
  background: #ffffff;
  z-index: 100; /* 提高z-index，确保不被其他元素遮挡 */
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1); /* 添加阴影增强层次感 */
}

.section-title span {
  font-size: 16px;
  font-weight: 600;
  color: #ff4757;
}

/* 加载状态 */
.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  gap: 12px;
  color: #909399;
}

.loading-container .el-icon {
  font-size: 32px;
}

.loading-container span {
  font-size: 14px;
}

/* 菜品列表 */
.dishes-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

/* 空状态 */
.empty-dishes {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  min-height: 120px;
}

.empty-content {
  width: 100%;
  max-width: 300px;
}

.empty-description {
  text-align: center;
  color: #666666;
}

.empty-description p {
  margin: 8px 0;
  font-size: 14px;
}

.empty-tip {
  font-size: 12px;
  color: #999999;
}

.empty-actions {
  margin-top: 16px;
  text-align: center;
}

/* 底部留白 */
.bottom-spacer {
  height: 50px;
}

/* 移动端适配 */
@media screen and (max-width: 480px) {
  .content-scroll {
    padding: 12px;
    /* 移动端头部250px，底部70px，调整为320px */
    max-height: calc(100vh - 320px);
    height: calc(100vh - 320px);
  }
  
  .dishes-section {
    gap: 12px;
  }
  
  .section-title {
    padding: 6px 0;
    margin-bottom: 6px;
  }
  
  .section-title span {
    font-size: 15px;
  }
  
  .loading-container {
    padding: 30px 16px;
    gap: 10px;
  }
  
  .loading-container .el-icon {
    font-size: 28px;
  }
  
  .loading-container span {
    font-size: 13px;
  }
  
  .dishes-list {
    gap: 10px;
  }
  
  .empty-dishes {
    padding: 30px 16px;
  }
}

/* 超小屏幕适配 */
@media screen and (max-width: 360px) {
  .content-scroll {
    padding: 8px;
    /* 超小屏幕头部230px，底部70px，调整为300px */
    max-height: calc(100vh - 300px);
    height: calc(100vh - 300px);
  }
  
  .dishes-section {
    gap: 10px;
  }
  
  .section-title span {
    font-size: 14px;
  }
  
  .loading-container {
    padding: 24px 12px;
    gap: 8px;
  }
  
  .loading-container .el-icon {
    font-size: 24px;
  }
  
  .loading-container span {
    font-size: 12px;
  }
  
  .dishes-list {
    gap: 8px;
  }
  
  .empty-dishes {
    padding: 24px 12px;
  }
}

/* 滚动条样式 */
.content-scroll::-webkit-scrollbar {
  width: 6px;
}

.content-scroll::-webkit-scrollbar-track {
  background: #f5f5f5;
}

.content-scroll::-webkit-scrollbar-thumb {
  background: #ddd;
  border-radius: 3px;
}

.content-scroll::-webkit-scrollbar-thumb:hover {
  background: #ccc;
}
</style> 