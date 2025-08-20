<template>
  <div class="shop-detail-page" ref="shopRootRef">
    <!-- 2. 可滚动主内容区域 -->
    <div class="scrollable-content">
      <!-- 主内容区域 -->
      <div class="main-content" v-show="activeTab === 'order'">
        <div class="content-layout">
          <!-- 左侧分类导航 -->
          <CategorySidebar 
            :categories="categories"
            :active-category="activeCategory"
            @category-change="handleCategoryChange"
          />
          
          <!-- 右侧内容区域 -->
          <ContentArea 
            ref="contentAreaRef"
            :active-category="activeCategory"
            :all-dishes="dishes"
            :categories="categories"
            :is-loading="isLoadingDishes"
            @dish-click="handleDishClick"
            @add-to-cart="handleAddToCart"
            @category-change="handleCategoryChange"
          />
        </div>
      </div>
      
      <!-- Tab内容区域 - 评价 -->
      <div class="review-content" v-show="activeTab === 'review'">
        <div class="review-toolbar">
          <div class="spacer"></div>
          <el-button type="primary" size="small" @click="openReviewDialog">
            写评价
          </el-button>
        </div>
        <ReviewContent ref="reviewRef" :window-id="Number(shopInfo.id)" v-if="shopInfo.id" @update-count="(n) => shopInfo.reviewCount = n" />
      </div>
      
      <!-- Tab内容区域 - 商家 -->
      <div class="merchant-content" v-show="activeTab === 'merchant'">
        <MerchantInfo ref="merchantRef" :window-id="Number(shopInfo.id)" v-if="shopInfo.id" />
      </div>
    </div>
  </div>

  <!-- 1. 固定顶部区域 - 使用Teleport传送到body -->
  <Teleport to="body">
    <div class="fixed-header" v-if="$route.path.includes('shop-detail') || $route.path.includes('/window/')">
      <!-- 顶部导航栏 -->
      <TopNavigation 
        :shop-name="shopInfo.name || '桂林电子科技大学'"
        @back="handleBack"
        @search="handleSearch"
        @favorite="handleFavorite"
        @message="handleMessage"
      />
      
      <!-- 店铺信息卡片 -->
      <ShopInfoCard 
        :shop-info="shopInfo"
        :is-loading="isLoadingShop"
      />
      
      <!-- 温馨提示栏 -->
      <WarmTips />
      
      <!-- 主导航Tab -->
      <TabNavigation 
        :active-tab="activeTab"
        :review-count="shopInfo.reviewCount || 0"
        @tab-change="handleTabChange"
      />
    </div>
  </Teleport>

  <!-- 3. 固定底部购物车栏 - 使用Teleport传送到body -->
  <Teleport to="body">
    <CartBar 
      v-if="($route.path.includes('shop-detail') || $route.path.includes('/window/')) && activeTab === 'order'"
      :cart-items="cartItems"
      :total-price="totalPrice"
      :delivery-fee="shopInfo.deliveryFee ?? deliveryFee"
      @cart-click="handleCartClick"
      @checkout="handleCheckout"
    />
    <CartDrawer
      :visible="isCartDrawerVisible"
      :items="cartItems"
      :restaurant-id="shopInfo.restaurantId"
      @update:visible="isCartDrawerVisible = $event"
      @refresh="updateLocalCartItems"
      @checkout="handleDrawerCheckout"
    />

    <!-- 写评价弹窗 -->
    <el-dialog
      v-model="reviewDialogVisible"
      title="发表评价"
      width="520px"
      append-to-body
    >
      <ReviewForm
        v-if="currentReviewOrder && userId && shopInfo.id"
        :order-id="currentReviewOrder.id"
        :user-id="userId"
        :restaurant-id="currentReviewOrder.restaurantId"
        :window-id="Number(shopInfo.id)"
        @success="onReviewSuccess"
        @cancel="() => (reviewDialogVisible = false)"
      />
      <template #footer>
        <span></span>
      </template>
    </el-dialog>
  </Teleport>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch, nextTick } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { ElMessage, ElEmpty } from 'element-plus';

// 引入子组件
import TopNavigation from './components/shop-detail/TopNavigation.vue';
import ShopInfoCard from './components/shop-detail/ShopInfoCard.vue';
import WarmTips from './components/shop-detail/WarmTips.vue';
import TabNavigation from './components/shop-detail/TabNavigation.vue';
import CategorySidebar from './components/shop-detail/CategorySidebar.vue';
import ContentArea from './components/shop-detail/ContentArea.vue';
import CartBar from './components/shop-detail/CartBar.vue';
import ReviewContent from './components/shop-detail/ReviewContent.vue';
import MerchantInfo from './components/shop-detail/MerchantInfo.vue';
import CartDrawer from './components/CartDrawer.vue';
import ReviewForm from '@/components/ReviewForm.vue';

// 引入API
import { addToCart, getCartByRestaurant, getCartList } from '@/api/cart';
import { getWindowDetail, getWindowDishes, getWindowReviews } from '@/api/window';
import { getDishCategories } from '@/api/dish';
import { getUserOrdersWithFilter, canReviewOrder as canReviewOrderOrderAPI } from '@/api/order';
import { canReviewOrder as canReviewOrderReviewAPI } from '@/api/review';
import { useUserStore } from '@/stores/user';

const router = useRouter();
const route = useRoute();

// ContentArea组件引用
const contentAreaRef = ref(null);
// 评价/商家组件引用
const reviewRef = ref(null);
const merchantRef = ref(null);

// 页面状态
const isLoadingShop = ref(true);
const isLoadingDishes = ref(true);

// Tab状态
const activeTab = ref('order'); // order, review, merchant
const allowedTabs = new Set(['order', 'review', 'merchant']);

// 店铺信息
const shopInfo = ref({
  id: null,
  name: '',
  image: '',
  rating: 0,
  monthlyOrders: 0,
  deliveryTime: 0,
  tags: [],
  promotions: []
});

// 分类和菜品数据
const categories = ref([]);
const activeCategory = ref('');
const dishes = ref([]);
const reviewCount = ref(0);

// 购物车数据
const cartItems = ref([]);
const deliveryFee = ref(0);
const isCartDrawerVisible = ref(false);

// 评价弹窗与选择的订单
const reviewDialogVisible = ref(false);
const currentReviewOrder = ref(null);
const userStore = useUserStore();
const userId = computed(() => userStore.userId);

// 计算属性
const totalPrice = computed(() => {
  return cartItems.value.reduce((total, item) => {
    return total + (item.price * item.quantity);
  }, 0);
});

// 事件处理函数
const handleBack = () => {
  router.back();
};

const handleSearch = () => {
  ElMessage.info('搜索功能开发中...');
};

const handleFavorite = () => {
  ElMessage.info('收藏功能开发中...');
};

const handleMessage = () => {
  ElMessage.info('消息功能开发中...');
};

const handleTabChange = async (tab) => {
  activeTab.value = tab;
  // 同步到路由query，便于返回/分享定位
  const q = { ...route.query, tab };
  router.replace({ path: route.path, query: q });
  await nextTick();
  if (tab === 'review' && reviewRef.value?.refresh) {
    reviewRef.value.refresh();
  } else if (tab === 'merchant' && merchantRef.value?.refresh) {
    merchantRef.value.refresh();
  }
};

const handleCategoryChange = (categoryId, source = 'click') => {
  const categoryIdStr = String(categoryId);
  if (activeCategory.value !== categoryIdStr) {
    activeCategory.value = categoryIdStr;
    
    // 只有点击左侧导航时才滚动到对应分类
    // 滚动触发的分类切换不执行滚动，避免干扰用户体验
    if (source === 'click' && contentAreaRef.value && contentAreaRef.value.scrollToCategory) {
      contentAreaRef.value.scrollToCategory(categoryIdStr);
    }
  }
};

const handleDishClick = (dish) => {
  console.log('点击菜品:', dish);
  // 这里可以打开菜品详情弹窗或跳转到菜品详情页
};

const handleAddToCart = async (dish) => {
  console.log('添加到购物车:', dish);
  
  try {
    // 兜底：确保餐厅ID存在（优先取shopInfo，其次取dish自带的restaurantId）
    const ensureRestaurantId = shopInfo.value.restaurantId || dish.restaurantId;
    if (!ensureRestaurantId) {
      ElMessage.error('无法识别餐厅ID，请刷新后重试');
      return;
    }
    // 构建添加到购物车的请求数据
    const addToCartData = {
      dishId: dish.id,
      windowId: shopInfo.value.id,
      restaurantId: ensureRestaurantId,
      quantity: 1,
      price: dish.price,
      specifications: dish.specifications || '',
      remark: ''
    };
    
    // 调用API添加到购物车
    const response = await addToCart(addToCartData);
    
    if (response.code === 200) {
      ElMessage.success(`已添加 ${dish.name} 到购物车`);
      
      // 更新本地购物车状态
      const existingItem = cartItems.value.find(item => item.dishId === dish.id);
      if (existingItem) {
        existingItem.quantity += 1;
      } else {
        cartItems.value.push({
          dishId: dish.id,
          name: dish.name,
          price: dish.price,
          quantity: 1,
          image: dish.image
        });
      }
  // 与后端同步一次，保证与首页一致
  await updateLocalCartItems();
  // 广播全局事件，驱动首页全局购物车按钮和其它页同步
  window.dispatchEvent(new CustomEvent('cartUpdated'));
    } else {
      ElMessage.error(response.message || '添加到购物车失败');
    }
  } catch (error) {
    console.error('添加到购物车失败:', error);
    
    if (error.response?.status === 401 || error.message?.includes('未登录')) {
      ElMessage.error('请先登录后再添加商品到购物车');
    } else {
      ElMessage.error('添加到购物车失败，请稍后重试');
    }
  }
};

const handleCartClick = () => {
  isCartDrawerVisible.value = true;
  updateLocalCartItems();
};

const handleDrawerCheckout = ({ items, total }) => {
  // 与首页一致，跳转到集中购物车页，并预选当前餐厅
  if (!items || items.length === 0) return;
  isCartDrawerVisible.value = false;
  const rid = shopInfo.value.restaurantId;
  const q = rid ? { restaurantId: String(rid) } : {};
  // 避免与当前路由相同导致不跳转，追加时间戳
  const curr = router.currentRoute?.value;
  if (curr?.path === '/student/cart' && String(curr?.query?.restaurantId || '') === String(q.restaurantId || '')) {
    q.t = Date.now().toString();
  }
  router.push({ path: '/student/cart', query: q });
};

// 底部栏“去结算”
const handleCheckout = async () => {
  // 先同步一次，避免未刷新的本地状态
  await updateLocalCartItems();
  const rid = shopInfo.value.restaurantId;
  const q = rid ? { restaurantId: String(rid) } : {};
  const curr = router.currentRoute?.value;
  if (curr?.path === '/student/cart' && String(curr?.query?.restaurantId || '') === String(q.restaurantId || '')) {
    q.t = Date.now().toString();
  }
  router.push({ path: '/student/cart', query: q });
};

// 打开“写评价”弹窗（校验该窗口是否有可评价的已完成订单）
const openReviewDialog = async () => {
  try {
    if (!userStore.isLoggedIn) {
      ElMessage.warning('请先登录后再进行评价');
      return;
    }
    if (!shopInfo.value?.id) {
      ElMessage.error('窗口信息缺失');
      return;
    }
    // 1) 优先按“已完成 + 当前窗口”筛选（部分后端支持 windowId 参数，会自动生效）
    const q1 = { page: 1, size: 50, status: 'completed', windowId: shopInfo.value.id };
    const q2 = { page: 1, size: 50, status: 'completed' }; // 兜底：不带窗口过滤
    let eligibleOrder = null;

    const pickCandidate = async (orders) => {
      const list = orders || [];
      // 过滤出当前窗口候选（多字段兜底）
      const candidate = list.filter(o => {
        const wid = o.windowId ?? o.window_id ?? o.window?.id;
        return String(wid) === String(shopInfo.value.id);
      });
      for (const ord of candidate) {
        // 前端直观字段先判定
        if (ord.status === 'completed' && (ord.hasReviewed === false || ord.canReview === true)) {
          return ord;
        }
        // 依次尝试两个 can-review 接口（orders 优先，失败再走 reviews 兜底）
        try {
          const r1 = await canReviewOrderOrderAPI(ord.id).catch(() => null);
          if (r1?.code === 200 && (r1.data?.canReview ?? r1.data === true)) return ord;
        } catch {}
        try {
          const r2 = await canReviewOrderReviewAPI(ord.id).catch(() => null);
          if (r2?.code === 200 && (r2.data?.canReview ?? r2.data === true)) return ord;
        } catch {}
      }
      return null;
    };

    // 并行拉取两次，优先使用更精确的结果
    const [rExact, rAll] = await Promise.all([
      getUserOrdersWithFilter(q1).catch(() => null),
      getUserOrdersWithFilter(q2).catch(() => null)
    ]);
    const listExact = rExact?.data?.list || rExact?.data?.records || rExact?.data || [];
    const listAll = rAll?.data?.list || rAll?.data?.records || rAll?.data || [];

    eligibleOrder = await pickCandidate(listExact);
    if (!eligibleOrder) {
      eligibleOrder = await pickCandidate(listAll);
    }

    if (!eligibleOrder) {
      ElMessage.info('仅支持对已完成订单进行评价，您在该窗口暂无可评价订单，可在“订单-历史订单”找到已完成订单后评价');
      return;
    }

    currentReviewOrder.value = {
      id: eligibleOrder.id,
      restaurantId: eligibleOrder.restaurantId || shopInfo.value.restaurantId || dishes.value?.[0]?.restaurantId || null
    };
    reviewDialogVisible.value = true;
  } catch (e) {
    ElMessage.error('检查可评价订单失败');
  }
};

// 提交评价成功后回调：关闭弹窗并刷新评价列表与统计
const onReviewSuccess = () => {
  reviewDialogVisible.value = false;
  // 一些后端会对新评价做审核，先友好提示
  ElMessage.success('评价提交成功，审核通过后将在商店页展示');
  // 刷新评价模块
  if (reviewRef.value?.refresh) reviewRef.value.refresh();
  // 更新Tab计数由子组件emit完成
};

// 初始化数据
const initShopData = async () => {
  try {
    isLoadingShop.value = true;
    isLoadingDishes.value = true;
    
    // 从路由参数获取窗口ID
    const windowId = Number(route.params.id);
    if (!windowId || isNaN(windowId)) {
      throw new Error('无效的窗口ID');
    }
    
    shopInfo.value.id = windowId;
    
    console.log('正在加载窗口数据，窗口ID:', windowId);
    
    // 并行获取窗口详情、菜品分类、窗口菜品和评价统计
  const [windowDetailResponse, categoriesResponse, dishesResponse, reviewsResponse] = await Promise.all([
      getWindowDetail(windowId),
      getDishCategories({ includeCount: true }),
      getWindowDishes(windowId),
      getWindowReviews(windowId, { page: 1, size: 5 }).catch(err => {
        console.warn('获取评价失败，使用默认值:', err);
        return { data: { total: 0, records: [] } };
      })
    ]);
    
    console.log('窗口详情响应:', windowDetailResponse);
    console.log('分类响应:', categoriesResponse);
    console.log('菜品响应:', dishesResponse);
    console.log('评价响应:', reviewsResponse);
    
    // 处理窗口详情数据
    if (windowDetailResponse && windowDetailResponse.code === 200 && windowDetailResponse.data) {
      const windowData = windowDetailResponse.data;
      
      // 更新店铺信息
      shopInfo.value = {
        ...shopInfo.value,
        id: windowData.id,
  restaurantId: windowData.restaurantId || shopInfo.value.restaurantId,
        name: windowData.name || '未知店铺',
        description: windowData.description || '暂无描述',
        image: windowData.image || windowData.imageUrl || '/default-shop.jpg',
        rating: windowData.rating || 0,
        ratingCount: windowData.ratingCount || 0,
        monthSales: windowData.monthSales || 0,
        monthlyOrders: windowData.monthlyOrders || 0,
        deliveryTime: windowData.avgWaitTime || 0,
        deliveryFee: windowData.deliveryFee || 3,
        minAmount: windowData.minAmount || 20,
        openTime: windowData.openTime || '07:00',
        closeTime: windowData.closeTime || '21:00',
        status: windowData.status || 'open',
        tags: [
          { text: '堂食外带', type: 'warning' },
          { text: '选择商品', type: 'success' }
        ],
        promotions: []
      };
      
      // 更新评价统计
      if (reviewsResponse && reviewsResponse.data) {
        shopInfo.value.reviewCount = reviewsResponse.data.total || 0;
      }
      
      console.log('处理后的shopInfo:', shopInfo.value);
      isLoadingShop.value = false;
    } else {
      throw new Error('获取窗口详情失败: ' + (windowDetailResponse?.message || '未知错误'));
    }
    
    // 处理菜品分类数据
    if (categoriesResponse && categoriesResponse.code === 200 && categoriesResponse.data) {
      const categoryData = categoriesResponse.data;
      
      // 转换分类数据格式
      categories.value = categoryData.map(category => ({
        id: category.id,
        name: category.name,
        icon: category.icon || '',
        isActivity: false,
        isActive: false
      }));
      
      // 如果有分类，设置第一个分类为激活状态
      if (categories.value.length > 0) {
        activeCategory.value = String(categories.value[0].id);
        categories.value[0].isActive = true;
      }
      
      console.log('处理后的分类数据:', categories.value);
    } else {
      console.warn('获取菜品分类失败，使用默认分类');
      // 使用默认分类
      categories.value = [
        { id: 1, name: '主食', icon: '🍚', isActivity: false, isActive: true },
        { id: 2, name: '大荤', icon: '🥩', isActivity: false, isActive: false },
        { id: 3, name: '小荤', icon: '🐟', isActivity: false, isActive: false },
        { id: 4, name: '素菜', icon: '🥬', isActivity: false, isActive: false },
        { id: 5, name: '汤品', icon: '🍲', isActivity: false, isActive: false },
        { id: 8, name: '饮品', icon: '🥤', isActivity: false, isActive: false }
      ];
      activeCategory.value = "1";
    }
    
    // 处理菜品数据
    if (dishesResponse && dishesResponse.code === 200 && dishesResponse.data) {
      dishes.value = mapDishData(dishesResponse.data);
      // 如果窗口详情未带出餐厅ID，则从菜品中兜底设置（后端购物车校验需要）
      if (!shopInfo.value.restaurantId && dishes.value.length > 0 && dishes.value[0].restaurantId) {
        shopInfo.value.restaurantId = dishes.value[0].restaurantId;
      }
      console.log('处理后的菜品数据:', dishes.value);
    } else {
      console.warn('获取菜品数据失败:', dishesResponse);
      dishes.value = [];
    }
    
  // 首次进入详情页后，加载一次购物车
  await updateLocalCartItems();
    
  } catch (error) {
    console.error('加载店铺数据失败:', error);
    ElMessage.error('加载店铺数据失败: ' + (error.message || '网络错误'));
  } finally {
    isLoadingShop.value = false;
    isLoadingDishes.value = false;
  }
};

// 生成菜品标签的辅助函数
const generateDishTags = (dish) => {
  const tags = [];
  
  // 根据菜品属性生成标签
  if (dish.isRecommended) {
    tags.push({ text: '推荐', type: 'warning' });
  }
  
  if (dish.isNew) {
    tags.push({ text: '新品', type: 'success' });
  }
  
  if (dish.isHot) {
    tags.push({ text: '热销', type: 'danger' });
  }
  
  if (dish.originalPrice && dish.originalPrice > dish.price) {
    const discount = Math.round((dish.price / dish.originalPrice) * 10);
    tags.push({ text: `${discount}折`, type: 'danger' });
  }
  
  if (dish.isSpicy) {
    const spicyLevels = ['不辣', '微辣', '中辣', '重辣'];
    tags.push({ text: spicyLevels[dish.spicyLevel] || '辣', type: 'warning' });
  }
  
  if (dish.stock <= 0) {
    tags.push({ text: '售完', type: 'info' });
  } else if (dish.stock <= dish.warningStock) {
    tags.push({ text: '库存不足', type: 'warning' });
  }
  
  return tags;
};

// 生命周期
onMounted(() => {
  initShopData();
  // 监听全局购物车更新事件
  window.addEventListener('cartUpdated', onCartUpdated);
  // 读取URL中的tab参数
  const initTab = String(route.query?.tab || '').toLowerCase();
  if (allowedTabs.has(initTab)) {
    activeTab.value = initTab;
  }
  // 计算并设置固定头部高度，避免遮挡内容
  setTimeout(updateHeaderHeightVar, 0);
  window.addEventListener('resize', updateHeaderHeightVar);
});

// 统一的菜品数据映射
function mapDishData(dishData) {
  return (dishData || []).map(dish => ({
    id: dish.id,
    categoryId: dish.categoryId,
    name: dish.name,
    description: dish.description || '暂无描述',
    image: dish.image || '',
    price: parseFloat(dish.price),
    originalPrice: dish.originalPrice ? parseFloat(dish.originalPrice) : null,
    salesCount: dish.salesCount || 0,
    rating: dish.rating || 0,
    stock: dish.stock || 0,
    status: dish.status,
  restaurantId: dish.restaurantId,
    tags: generateDishTags(dish)
  }));
}

// 轻量轮询以实现“实时”刷新（每10秒拉取一次）
let dishesPollTimer = null;
async function refreshDishesIfNeeded() {
  try {
    if (!shopInfo.value.id) return;
    const res = await getWindowDishes(shopInfo.value.id);
    if (res && res.code === 200 && Array.isArray(res.data)) {
      const next = mapDishData(res.data);
      // 仅在数据有变更时更新，减少不必要的重渲染
      const currStr = JSON.stringify(dishes.value?.map(d => ({ id: d.id, price: d.price, stock: d.stock })) || []);
      const nextStr = JSON.stringify(next.map(d => ({ id: d.id, price: d.price, stock: d.stock })));
      if (currStr !== nextStr) {
        dishes.value = next;
        console.log('已刷新窗口菜品（检测到变更）');
      }
    }
  } catch (e) {
    console.warn('轮询刷新菜品失败：', e?.message || e);
  }
}

watch(() => shopInfo.value.id, (id) => {
  if (!id) return;
  // 启动/重置轮询
  if (dishesPollTimer) clearInterval(dishesPollTimer);
  dishesPollTimer = setInterval(refreshDishesIfNeeded, 10000); // 10s
  // 首次立即触发一次刷新
  refreshDishesIfNeeded();
  // 切换窗口时刷新评价与商家信息
  if (reviewRef.value?.refresh) reviewRef.value.refresh();
  if (merchantRef.value?.refresh) merchantRef.value.refresh();
});

onUnmounted(() => {
  if (dishesPollTimer) {
    clearInterval(dishesPollTimer);
    dishesPollTimer = null;
  }
  window.removeEventListener('cartUpdated', onCartUpdated);
  window.removeEventListener('resize', updateHeaderHeightVar);
});

// 从后端刷新本地购物车（优先按餐厅维度）
const updateLocalCartItems = async () => {
  try {
    const restaurantId = shopInfo.value.restaurantId;
    let items = [];
    if (restaurantId) {
      const res = await getCartByRestaurant(restaurantId);
      if (res?.code === 200 && res.data) {
        const list = Array.isArray(res.data.items) ? res.data.items : [];
        items = list.map(it => ({
          dishId: it.dishId,
          name: it.dishName,
          price: Number(it.price) || 0,
          quantity: it.quantity || 0,
          image: it.dishImage || ''
        }));
      }
    }
    // 如果按餐厅获取不到，降级为获取全部购物车再合并
    if (!items.length) {
      const all = await getCartList();
      if (all?.code === 200 && Array.isArray(all.data)) {
        const arr = [];
        all.data.forEach(cart => {
          if (!restaurantId || cart.restaurantId === restaurantId) {
            (cart.items || []).forEach(it => {
              arr.push({
                dishId: it.dishId,
                name: it.dishName,
                price: Number(it.price) || 0,
                quantity: it.quantity || 0,
                image: it.dishImage || ''
              });
            });
          }
        });
        items = arr;
      }
    }
    cartItems.value = items;
  } catch (e) {
    console.warn('刷新购物车失败：', e?.message || e);
  }
};

// 全局事件回调
function onCartUpdated() {
  updateLocalCartItems();
}

// 当餐厅ID就绪或变化时，刷新购物车
watch(() => shopInfo.value.restaurantId, (rid) => {
  if (rid) updateLocalCartItems();
});

// 监听路由query的tab变化（例如浏览器返回）
watch(() => route.query?.tab, (t) => {
  const v = String(t || '').toLowerCase();
  if (allowedTabs.has(v)) activeTab.value = v;
});

// 根容器与头部高度适配
const shopRootRef = ref(null);
function updateHeaderHeightVar() {
  try {
    const headerEl = document.querySelector('.fixed-header');
    const h = (headerEl?.offsetHeight || 244) + 'px';
    if (shopRootRef.value) {
      shopRootRef.value.style.setProperty('--fixed-header-height', h);
    } else {
      document.documentElement.style.setProperty('--fixed-header-height', h);
    }
  } catch {}
}
</script>

<style scoped>
.shop-detail-page {
  min-height: 100vh;
  background-color: #f8f8f8;
  display: flex;
  flex-direction: column;
  position: relative;
}

.fixed-header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 2010; /* 大幅提高z-index，超过Layout的层级 */
  background-color: #ffffff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.scrollable-content {
  flex: 1;
  padding-top: var(--fixed-header-height, 244px); /* 使用动态头部高度，避免遮挡 */
  padding-bottom: 70px; /* 为固定底部预留空间 */
  min-height: calc(100vh - var(--fixed-header-height, 244px) - 70px);
}

.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-height: 100%; /* 确保主内容填满整个可用高度 */
}

.content-layout {
  display: flex;
  flex: 1;
  height: calc(100vh - (var(--fixed-header-height, 244px) + 70px));
  min-height: 500px;
  max-height: calc(100vh - (var(--fixed-header-height, 244px) + 70px));
  overflow: hidden; /* 防止整个容器滚动 */
}

.review-content,
.merchant-content {
  flex: 1;
  padding: 20px;
  background: #ffffff;
  margin: 8px 12px;
  border-radius: 8px;
  min-height: 60vh;
  overflow-y: auto;
}

.review-toolbar {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  padding: 6px 0 10px 0;
}
.review-toolbar .spacer { flex: 1; }

.review-placeholder,
.merchant-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 200px;
}

/* 移动端适配 */
@media screen and (max-width: 480px) {
  .scrollable-content {
  padding-top: var(--fixed-header-height, 220px); /* 移动端头部空间调整 */
    padding-bottom: 60px;
  min-height: calc(100vh - var(--fixed-header-height, 220px) - 60px);
  }
  
  .content-layout {
  height: calc(100vh - (var(--fixed-header-height, 220px) + 60px));
    min-height: 400px;
  max-height: calc(100vh - (var(--fixed-header-height, 220px) + 60px));
  }
}

/* 超小屏幕适配 */
@media screen and (max-width: 360px) {
  .scrollable-content {
  padding-top: var(--fixed-header-height, 200px); /* 超小屏幕头部空间调整 */
    padding-bottom: 50px;
  min-height: calc(100vh - var(--fixed-header-height, 200px) - 50px);
  }
  
  .content-layout {
  height: calc(100vh - (var(--fixed-header-height, 200px) + 50px));
    min-height: 350px;
  max-height: calc(100vh - (var(--fixed-header-height, 200px) + 50px));
  }
  
  .review-content,
  .merchant-content {
    margin: 4px 8px;
    padding: 16px;
  }
}
</style>