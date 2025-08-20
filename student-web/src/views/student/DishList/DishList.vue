<!-- DishList.vue - 菜品列表主组件 -->

<template>
  <div class="dish-list-page">
    <!-- 加载屏幕 -->
    <LoadingScreen :is-loading="isLoading" loading-text="正在加载菜品数据..." />
    
    <!-- 顶部搜索栏 -->
    <FixedSearchBar
      :search-query="searchQuery"
      :canteen-name="getCurrentCanteen?.name || ''"
      :is-floor-nav-visible="isFloorNavVisible"
      @search="handleSearch"
      @toggle-floor-nav="toggleFloorNav"
      @traffic-monitor="showTrafficMonitor"
    />
    
    <!-- 浮动楼层导航 -->
    <FloorNavigation
      :canteen="getCurrentCanteen"
      :active-canteen="String(activeCanteen || '')"
      :selected-floor="selectedFloor"
      :floors="floors"
      :visible="isFloorNavVisible"
      @update:selectedFloor="handleUpdateSelectedFloor"
      @update:visible="isFloorNavVisible = $event"
    />
    
    <!-- 页面主内容 -->
    <div class="main-content">
      <!-- 餐厅信息卡片 -->
      <CanteenInfo
        :canteen="getCurrentCanteen"
        :canteens="canteens"
        :active-canteen="activeCanteen"
        @update:activeCanteen="activeCanteen = $event"
        :is-canteen-open="isCanteenOpen"
        :get-crowd-level-type="getCrowdLevelType"
        :get-crowd-level-text="getCrowdLevelText"
      />
      
      <!-- 窗口和菜品部分 -->
      <div class="content-section">
        <!-- 根据显示模式切换内容 -->
        <template v-if="displayMode === 'windows'">
          <!-- 窗口列表 - 选择楼层时显示 -->
          <WindowList
            :windows="filteredWindows"
            :selected-floor="selectedFloor"
            :window-sort-type="windowSortType"
            @update:windowSortType="windowSortType = $event"
            :is-window-open="isWindowOpen"
            :get-window-dishes-count="getWindowDishesCount"
            :window-dishes="windowDishes"
            :loading-dishes="loadingDishes"
          />
        </template>
        
        <template v-else>
          <!-- 全部菜品双列布局 - 未选择楼层时显示 -->
          <AllDishesGrid
            :dishes="dishes"
            :filtered-dishes="filteredDishes"
            :get-floor-by-window-id="getFloorByWindowId"
            @dish-click="handleDishClick"
            @add-to-cart="handleAddToCart"
          />
        </template>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch, nextTick } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { debounce, saveCurrentState } from './utils/dishUtils';
import { useRouter } from 'vue-router';
import { getCanteenList, getCanteenDetail, getCanteenHours } from '@/api/canteen';
import { getWindowList, getWindowDishes } from '@/api/window';
import { getDishList } from '@/api/dish';
import { isCanteenOpen, getCurrentMealPeriod } from '@/utils/timeUtils';

// 引入所有组件
import FixedSearchBar from './components/FixedSearchBar.vue';
import CanteenInfo from './components/CanteenInfo.vue';
import FloorNavigation from './components/FloorNavigation.vue';
import AllDishesGrid from './components/AllDishesGrid.vue';
import WindowList from './components/WindowList.vue';
import LoadingScreen from './components/LoadingScreen.vue';
import FloatingCart from './components/FloatingCart.vue';

// 引入API
import { getDishCategories, getRecommendedDishes, getPopularDishes } from '@/api/dish'
import { getCanteenFloors } from '@/api/canteen'
// 引入图片URL处理工具
import { transformImageUrl, transformImageUrls } from '@/utils/imageUtils'

// 获取router实例
const router = useRouter();

// 页面初始加载状态
const isLoading = ref(true);

// 餐厅数据和选择
const canteens = ref([]);
const canteen = ref({}); // 添加缺失的canteen变量定义
const activeCanteen = ref(null); // 改为null初始值，避免类型问题
const selectedFloor = ref(null); // 未选择楼层则显示全部菜品
const windowSortType = ref('default');

// 窗口、菜品和楼层数据
const windows = ref([]);
const dishes = ref([]);
const floors = ref([]); // 当前餐厅的楼层数据

// 搜索功能
const searchQuery = ref('');
const handleSearch = debounce((query) => {
  searchQuery.value = query;
}, 300);

// 购物车数据和状态 - 统一管理
const cartItems = ref([]);
const isCartDrawerVisible = ref(false);

// 楼层导航控制
const isFloorNavVisible = ref(false);

// 窗口菜品数据管理
const windowDishes = ref({}); // 存储每个窗口的菜品数据 {windowId: [dishes]}
const loadingDishes = ref({}); // 存储每个窗口的加载状态 {windowId: boolean}

// 从当前餐厅ID获取餐厅对象
const getCurrentCanteen = computed(() => {
  const current = canteens.value.find(c => c.id === activeCanteen.value) || {};
  console.log('当前餐厅信息:', current);
  return current;
});

// 根据选择的楼层过滤窗口
const filteredWindows = computed(() => {
  if (!activeCanteen.value || selectedFloor.value === null) return [];
  
  console.log('过滤窗口 - 当前餐厅ID:', activeCanteen.value);
  console.log('过滤窗口 - 选择楼层:', selectedFloor.value);
  console.log('过滤窗口 - 所有窗口数据:', windows.value);
  console.log('过滤窗口 - 楼层数据:', floors.value);
  
  // 使用正确的字段名进行过滤
  let currentWindows = windows.value.filter(window => {
    // 使用后端返回的正确字段名
    const windowFloor = window.floorNumber || window.floor; // floorNumber是正确的字段名
    const windowRestaurantId = window.restaurantId; // 这个字段名是正确的
    
    console.log(`窗口 ${window.name}: floorNumber=${windowFloor}, restaurantId=${windowRestaurantId}`);
    
    // 同时匹配餐厅ID和楼层号
    return windowRestaurantId == activeCanteen.value && windowFloor == selectedFloor.value;
  });
  
  console.log(`找到${currentWindows.length}个窗口:`, currentWindows);
  
  // 根据排序类型排序
  if (windowSortType.value === 'rating') {
    return [...currentWindows].sort((a, b) => (b.rating || 0) - (a.rating || 0));
  } else if (windowSortType.value === 'sales') {
    return [...currentWindows].sort((a, b) => (b.sales || 0) - (a.sales || 0));
  }
  
  return currentWindows;
});

// 根据搜索查询过滤菜品
const filteredDishes = computed(() => {
  if (!searchQuery.value.trim()) return dishes.value;
  
  const query = searchQuery.value.toLowerCase();
  return dishes.value.filter(dish => 
    dish.name.toLowerCase().includes(query) || 
    (dish.description && dish.description.toLowerCase().includes(query)) ||
    (dish.category && dish.category.toLowerCase().includes(query))
  );
});

// 根据窗口ID查询楼层
const getFloorByWindowId = (windowId) => {
  console.log('查找窗口ID:', windowId);
  const window = windows.value.find(w => w.id === windowId);
  return window ? window.floor : 1; // 默认返回1楼
};

// 检查窗口是否营业中
const isWindowOpen = (window) => {
  if (!window) return false;
  return window.status === 'open';
};

// 获取指定楼层的窗口
const getFloorWindows = (canteenId, floorLevel) => {
  console.log(`查找楼层窗口：餐厅${canteenId}, ${floorLevel}层`);
  
  // 直接根据餐厅ID和楼层号过滤
  const floorWindows = windows.value.filter(window => {
    const windowFloor = window.floorNumber || window.floor; // 使用正确的字段名
    const windowRestaurantId = window.restaurantId;
    
    return windowRestaurantId == canteenId && windowFloor == floorLevel;
  });
  
  console.log(`找到楼层窗口：餐厅${canteenId}, ${floorLevel}层, ${floorWindows.length}个窗口`, floorWindows);
  return floorWindows;
};

// 获取窗口的菜品数量
const getWindowDishesCount = (windowId) => {
  const windowDishes = dishes.value.filter(dish => dish.windowId === windowId);
  return windowDishes.length;
};

// 获取窗口名称
const getWindowName = (windowId) => {
  const window = windows.value.find(w => w.id === windowId);
  return window ? window.name : '未知窗口';
};

// 加载餐厅列表
const loadCanteens = async () => {
  try {
    const response = await getCanteenList();
    if (response.code === 200) {
      canteens.value = response.data || [];
      console.log('餐厅列表加载成功:', canteens.value);
      
      // 如果有餐厅数据，设置第一个为默认选中
      if (canteens.value.length > 0 && !activeCanteen.value) {
        activeCanteen.value = canteens.value[0].id;
        canteen.value = canteens.value[0];
        console.log('默认选中餐厅:', canteen.value);
      }
    }
  } catch (error) {
    console.error('加载餐厅列表失败:', error);
    ElMessage.error('加载餐厅列表失败');
  }
};

// 加载餐厅详情
const loadCanteenDetail = async (canteenId) => {
  try {
    const response = await getCanteenDetail(canteenId);
    if (response.code === 200) {
      canteen.value = response.data;
      console.log('餐厅详情加载成功:', canteen.value);
      console.log('营业时间:', {
        openTime: canteen.value?.openTime,
        closeTime: canteen.value?.closeTime,
        isOpen: isCanteenOpenFunc(canteen.value)
      });
    }
  } catch (error) {
    console.error('加载餐厅详情失败:', error);
    ElMessage.error('加载餐厅详情失败');
  }
};

// 加载楼层列表
const loadFloors = async () => {
  if (!activeCanteen.value) return;
  
  try {
    const response = await getCanteenFloors(activeCanteen.value);
    if (response.code === 200) {
      floors.value = response.data || [];
      console.log('加载的楼层数据:', floors.value);
    }
  } catch (error) {
    console.error('加载楼层列表失败:', error);
    ElMessage.error('加载楼层列表失败');
  }
};

// 加载窗口列表
const loadWindows = async () => {
  if (!activeCanteen.value) {
    console.log('没有选择餐厅，跳过加载窗口');
    return;
  }
  
  try {
    // 调用按餐厅ID获取窗口的API
    const response = await getWindowList({
      restaurantId: activeCanteen.value
    });
    
    if (response.code === 200) {
      console.log('原始后端返回数据:', response.data);
      console.log('第一个窗口原始数据:', response.data[0]);
      
      // 处理窗口数据，确保字段映射正确
      windows.value = (response.data || []).map(window => {
        console.log('处理窗口数据 - 原始window:', window);
        const processedWindow = {
          ...window,
          // 字段映射：统一使用驼峰命名（但保持后端返回的字段名）
          // 后端已经通过MyBatis映射正确返回了floorNumber和restaurantId
          // 兼容性处理
          floorNumber: window.floorNumber || window.floor,
          restaurantId: window.restaurantId || window.restaurant_id,
          windowType: window.windowType || window.window_type || window.type,
          queueCount: window.queueCount || window.queue_count || window.currentCount || 0,
          businessHours: window.businessHours || window.business_hours || window.operatingHours,
          ratingCount: window.ratingCount || window.rating_count || 0,
          createdAt: window.createdAt || window.created_at,
          updatedAt: window.updatedAt || window.updated_at,
          // 确保月销量字段
          monthlyOrders: window.monthlyOrders || window.monthly_orders || window.monthly_sales || window.todaySales || 0,
          // 图片字段统一映射到imageUrl
          imageUrl: window.imageUrl || window.image_url || window.image || ''
        };
        console.log('处理窗口数据 - 处理后window:', processedWindow);
        console.log('restaurantId映射结果:', {
          original: window.restaurantId,
          restaurant_id: window.restaurant_id,
          final: processedWindow.restaurantId
        });
        return processedWindow;
      });
      
      console.log('窗口数据加载成功:', windows.value.length, '个窗口');
      console.log('窗口数据示例:', windows.value[0]);
      console.log('所有窗口完整数据:', windows.value);
    }
  } catch (error) {
    console.error('加载窗口列表失败:', error);
    ElMessage.error('加载窗口列表失败');
  }
};

// 加载菜品列表
const loadDishes = async () => {
  try {
    const response = await getDishList({
      restaurantId: activeCanteen.value
    });
    
    if (response.code === 200) {
      // 处理菜品数据，确保图片字段正确映射并转换图片URL
      dishes.value = (response.data || []).map(dish => ({
        ...dish,
        // 统一图片字段名，兼容后端不同的字段名，并转换URL
        image_url: transformImageUrl(dish.image_url || dish.imageUrl || dish.image || ''),
        // 确保窗口信息正确
        windowId: dish.windowId || dish.mainWindowId,
        windowName: dish.windowName || dish.mainWindowName || getWindowName(dish.windowId || dish.mainWindowId)
      }));
      
      console.log('菜品数据加载成功:', dishes.value.length, '个菜品');
      console.log('菜品示例:', dishes.value[0]);
    } else {
      console.error('加载菜品失败:', response.message);
      ElMessage.error(response.message || '加载菜品失败');
    }
  } catch (error) {
    console.error('加载菜品失败:', error);
    ElMessage.error('加载菜品失败');
  }
};

// 加载指定窗口的菜品数据
const loadWindowDishes = async (windowId) => {
  if (!windowId || loadingDishes.value[windowId]) {
    return; // 避免重复加载
  }
  
  try {
    loadingDishes.value[windowId] = true;
    console.log(`开始加载窗口 ${windowId} 的菜品数据`);
    
    const response = await getWindowDishes(windowId);
    
    if (response.code === 200) {
      // 处理菜品数据并转换图片URL
      const dishes = (response.data || []).map(dish => ({
        ...dish,
        // 统一图片字段名并转换URL
        image: transformImageUrl(dish.image || dish.imageUrl || dish.image_url || ''),
        // 确保价格是数字
        price: parseFloat(dish.price || 0),
        originalPrice: dish.originalPrice ? parseFloat(dish.originalPrice) : null,
        // 确保销量和库存
        salesCount: dish.salesCount || dish.sales_count || 0,
        stock: dish.stock || 99
      }));
      
      windowDishes.value[windowId] = dishes;
      console.log(`窗口 ${windowId} 菜品加载成功:`, dishes.length, '个菜品');
    } else {
      console.error(`加载窗口 ${windowId} 菜品失败:`, response.message);
      windowDishes.value[windowId] = [];
    }
  } catch (error) {
    console.error(`加载窗口 ${windowId} 菜品失败:`, error);
    windowDishes.value[windowId] = [];
  } finally {
    loadingDishes.value[windowId] = false;
  }
};

// 当filteredWindows变化时，加载这些窗口的菜品数据
watch(filteredWindows, async (newWindows) => {
  if (newWindows && newWindows.length > 0) {
    console.log('开始加载窗口菜品数据，窗口数量:', newWindows.length);
    
    // 并行加载所有窗口的菜品数据
    const loadPromises = newWindows.map(window => {
      return loadWindowDishes(window.id);
    });
    
    await Promise.all(loadPromises);
    console.log('所有窗口菜品数据加载完成');
  }
}, { immediate: true });

// 获取客流量级别类型
const getCrowdLevelType = (canteen) => {
  if (!canteen || !canteen.crowdLevel) return 'info';
  
  const level = canteen.crowdLevel;
  if (level > 80) return 'danger';
  if (level > 60) return 'warning';
  if (level > 30) return 'success';
  return 'info';
};

// 获取客流量级别文字描述
const getCrowdLevelText = (canteen) => {
  if (!canteen || !canteen.crowdLevel) return '客流量正常';
  
  const level = canteen.crowdLevel;
  if (level > 80) return '客流量大';
  if (level > 60) return '客流量中';
  if (level > 30) return '客流量小';
  return '客流量很少';
};

// 检查食堂是否开放
const isCanteenOpenFunc = (canteen) => {
  return isCanteenOpen(canteen);
};

// 获取当前用餐时段
const getMealStatus = () => {
  return getCurrentMealPeriod();
};

// 修改处理点击菜品函数，现在直接跳转到窗口详情页
const handleDishClick = (dish) => {
  // 获取窗口ID
  const windowId = dish.window_id || dish.windowId;
  
  if (!windowId) {
    ElMessage.warning('无法获取该菜品的窗口信息');
    return;
  }
  
  // 跳转到窗口详情页，并传递选中的菜品信息
  router.push({
    name: 'WindowDetail',
    params: { id: windowId },
    query: { selectedDishId: dish.id }
  });
};

// 处理添加菜品到购物车 - 使用真实API
const handleAddToCart = async (dish) => {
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
      windowId: dish.windowId, // 使用后端返回的windowId字段
      restaurantId: dish.restaurantId || activeCanteen.value, // 使用后端返回的restaurantId字段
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
      
      // 更新本地购物车状态用于显示
      updateLocalCartItems();
      
      // 触发全局购物车更新事件
      window.dispatchEvent(new CustomEvent('cartUpdated'));
    } else {
      ElMessage.error(response.message || '添加到购物车失败');
    }
  } catch (error) {
    console.error('添加到购物车失败:', error);
    
    // 如果是认证错误，提示用户登录
    if (error.response?.status === 401 || error.message?.includes('未登录')) {
      ElMessage.error('请先登录后再添加商品到购物车');
      // 可以跳转到登录页面
      // router.push('/login');
    } else {
      ElMessage.error('添加到购物车失败，请稍后重试');
    }
  }
};

// 更新本地购物车状态 - 从API获取最新数据
const updateLocalCartItems = async () => {
  try {
    // 导入getCartList API
    const { getCartList } = await import('@/api/cart');
    
    const response = await getCartList();
    
    if (response.code === 200 && response.data) {
      const allItems = [];
      
      // 处理后端返回的购物车数据
      response.data.forEach(cart => {
        cart.items.forEach(item => {
          allItems.push({
            dish: {
              id: item.dishId,
              name: item.dishName,
              price: item.price,
              image_url: item.dishImage
            },
            quantity: item.quantity
          });
        });
      });
      
      cartItems.value = allItems;
    } else {
      cartItems.value = [];
    }
  } catch (error) {
    console.error('更新购物车状态失败:', error);
    // 如果获取失败，保持当前状态
  }
};

// 处理结账
const handleCheckout = () => {
  if (cartItems.value.length === 0) {
    ElMessage.warning('购物车为空，无法结算');
    return;
  }
  
  // TODO: 跳转到结算页面或展示结算弹窗
  ElMessageBox.confirm('确定要结算购物车中的商品吗？', '提示', {
    confirmButtonText: '确定结算',
    cancelButtonText: '再看看',
    type: 'info'
  }).then(() => {
    ElMessage.success('订单已提交，即将跳转到支付页面...');
    // 这里可以进行路由导航到支付页面
    // router.push('/student/payment');
  }).catch(() => {});
};

// 切换楼层导航显示
const toggleFloorNav = () => {
  isFloorNavVisible.value = !isFloorNavVisible.value;
};

// 修复楼层选择逻辑
const handleUpdateSelectedFloor = (floor) => {
  selectedFloor.value = floor;
  console.log('选择楼层:', floor);
  
  // 当选择楼层时，重新加载该楼层的窗口
  if (floor) {
    loadWindows();
  }
};

// 显示客流量监控
const showTrafficMonitor = () => {
  // 导航到客流量监控页面
  router.push({
    path: '/student/traffic-monitor'
  });
};

// 计算属性：当前显示模式
const displayMode = computed(() => {
  if (selectedFloor.value) {
    return 'windows'; // 显示窗口列表
  } else {
    return 'dishes'; // 显示菜品双列布局
  }
});

// 初始化数据
const initializeData = async () => {
  isLoading.value = true;
  
  try {
    // 首先加载餐厅列表
    await loadCanteens();
    
    // 如果有默认餐厅，加载其详情
    if (activeCanteen.value) {
      await loadCanteenDetail(activeCanteen.value);
    }
    
    // 并行加载其他数据
    await Promise.all([
      loadFloors(),
      loadWindows(),
      loadDishes()
    ]);
  } catch (error) {
    console.error('初始化数据失败:', error);
    ElMessage.error('加载数据失败');
  } finally {
    isLoading.value = false;
  }
};

// 页面初始化
onMounted(async () => {
  try {
    // 从 localStorage 恢复状态（如果有）
    const savedState = localStorage.getItem('dishListState');
    if (savedState) {
      try {
        const state = JSON.parse(savedState);
        if (state.activeCanteen) activeCanteen.value = state.activeCanteen;
        if (state.selectedFloor !== undefined) selectedFloor.value = state.selectedFloor;
      } catch (e) {
        console.error('Failed to parse saved state:', e);
      }
    }
    
    // 加载购物车状态
    updateLocalCartItems();
    
    // 初始化数据
    await initializeData();
  } catch (error) {
    console.error('Failed to load initial data:', error);
    ElMessage.error('加载数据失败，请重试');
    isLoading.value = false;
  }
});

// 监听餐厅变化，重新加载菜品数据
watch(activeCanteen, async () => {
  if (!activeCanteen.value) return;
  
  try {
    isLoading.value = true;
    
    // 重置选择
    selectedFloor.value = null;
    
    // 重新加载楼层和菜品数据
    await Promise.all([
      loadFloors(),
      loadDishes()
    ]);
    
    await nextTick();
    isLoading.value = false;
    
    // 保存当前状态到 localStorage
    saveCurrentState({
      activeCanteen: activeCanteen.value,
      selectedFloor: selectedFloor.value,
      cartItems: cartItems.value
    });
  } catch (error) {
    console.error('Failed to update data on canteen change:', error);
    ElMessage.error('更新数据失败，请重试');
    isLoading.value = false;
  }
});

// 监听购物车变化，更新状态
watch(cartItems, () => {
  // 保存购物车状态
  saveCurrentState({
    activeCanteen: activeCanteen.value,
    selectedFloor: selectedFloor.value,
    cartItems: cartItems.value
  });
}, { deep: true });

// 监听选中楼层变化，保存状态
watch(selectedFloor, () => {
  saveCurrentState({
    activeCanteen: activeCanteen.value,
    selectedFloor: selectedFloor.value,
    cartItems: cartItems.value
  });
});

// 组件卸载时移除事件监听
onUnmounted(() => {
  console.log('滚动监听已移除');
  
  // 清理所有可能的blob URL
  cleanupBlobUrls();
});

// 清理blob URL的函数
const cleanupBlobUrls = () => {
  // 清理菜品图片中的blob URL
  dishes.value.forEach(dish => {
    if (dish.image_url && dish.image_url.startsWith('blob:')) {
      try {
        URL.revokeObjectURL(dish.image_url);
      } catch (e) {
        console.warn('Failed to revoke blob URL:', dish.image_url);
      }
    }
  });
  
  // 清理窗口菜品中的blob URL
  Object.values(windowDishes.value).forEach(dishList => {
    if (Array.isArray(dishList)) {
      dishList.forEach(dish => {
        if (dish.image && dish.image.startsWith('blob:')) {
          try {
            URL.revokeObjectURL(dish.image);
          } catch (e) {
            console.warn('Failed to revoke blob URL:', dish.image);
          }
        }
      });
    }
  });
  
  // 清理餐厅图片中的blob URL
  canteens.value.forEach(canteen => {
    if (canteen.imageUrl && canteen.imageUrl.startsWith('blob:')) {
      try {
        URL.revokeObjectURL(canteen.imageUrl);
      } catch (e) {
        console.warn('Failed to revoke blob URL:', canteen.imageUrl);
      }
    }
  });
  
  // 清理窗口图片中的blob URL
  windows.value.forEach(window => {
    if (window.imageUrl && window.imageUrl.startsWith('blob:')) {
      try {
        URL.revokeObjectURL(window.imageUrl);
      } catch (e) {
        console.warn('Failed to revoke blob URL:', window.imageUrl);
      }
    }
  });
};

// 处理餐厅切换
const handleCanteenChange = async (canteenId) => {
  activeCanteen.value = canteenId;
  
  // 从餐厅列表中找到对应的餐厅
  const selectedCanteen = canteens.value.find(c => c.id === canteenId);
  if (selectedCanteen) {
    canteen.value = selectedCanteen;
    console.log('切换到餐厅:', canteen.value);
  }
  
  // 加载餐厅详情（获取完整的营业时间信息）
  await loadCanteenDetail(canteenId);
  
  // 重置楼层选择
  activeFloor.value = null;
  
  // 重新加载数据
  await Promise.all([
    loadFloors(),
    loadWindows(),
    loadDishes()
  ]);
};
</script>

<style scoped>
/* 页面容器 */
.dish-list-page {
  padding-top: 48px; /* 为固定的搜索栏留出空间 */
  position: relative;
  min-height: calc(100vh - 48px);
  background-color: #f5f7fa;
}

/* 主内容区域 */
.main-content {
  max-width: 100%;
  margin: 0 auto;
  padding: 15px 8px;
  transition: all 0.3s ease;
}

/* 内容部分 */
.content-section {
  margin-top: 15px;
}

/* 移动端适配 */
@media screen and (max-width: 768px) {
  .dish-list-page {
    padding-top: 42px;
    min-height: calc(100vh - 42px);
  }
  
  .main-content {
    padding: 10px 5px;
  }
}
</style>