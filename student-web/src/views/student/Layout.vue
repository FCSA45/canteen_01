<template>
  <div class="layout-root">
    <div class="status-bar"></div>
    
    <div class="student-layout">
      <el-container>
        <el-header>
          <div class="header-title">GUET智慧食堂</div>
        </el-header>

        <el-main :class="{ 'no-bottom-nav': !showBottomNav }">
          <div class="touch-container">
            <router-view v-slot="{ Component }">
              <transition
                :name="transitionName"
                mode="out-in"
              >
                <keep-alive :include="['DishList', 'OrderList', 'RecommendationSquare', 'AIChat']">
                  <div 
                    class="page-container" 
                    :style="{ zIndex: transitionDepth }"
                    v-if="Component"
                    :key="$route.fullPath"
                  >
                    <component :is="Component" />
                  </div>
                </keep-alive>
              </transition>
            </router-view>
          </div>
        </el-main>

        <!-- 添加全局购物车按钮 -->
        <div class="global-cart-button" @click="goToCart" v-show="showCartButton">
          <el-badge :value="cartCount" :max="99" class="cart-badge">
            <el-button type="primary" circle class="cart-button">
              <el-icon><ShoppingCart /></el-icon>
            </el-button>
          </el-badge>
        </div>

        <el-footer height="55px" class="footer" v-show="showBottomNav">
          <div class="nav-buttons">
            <div class="nav-button" :class="{ active: isActive('/home') }" @click="navigateTo('/home')">
              <el-icon><Food /></el-icon>
              <div class="button-text">首页</div>
            </div>
            <div class="nav-button" :class="{ active: isActive('/community') }" @click="navigateTo('/community')">
              <el-icon><ChatSquare /></el-icon>
              <div class="button-text">交流广场</div>
            </div>
            <div class="nav-button" :class="{ active: isActive('/ai-chat') }" @click="navigateTo('/ai-chat')">
              <el-icon><ChatDotRound /></el-icon>
              <div class="button-text">AI助手</div>
            </div>
            <div class="nav-button" :class="{ active: isActive('/orders') }" @click="navigateTo('/orders')">
              <el-icon><List /></el-icon>
              <div class="button-text">订单</div>
            </div>
            <div class="nav-button" :class="{ active: isActive('/profile') }" @click="navigateTo('/profile')">
              <el-icon><User /></el-icon>
              <div class="button-text">我的</div>
            </div>
          </div>
        </el-footer>
      </el-container>
    </div>
  </div>
</template>

<script>
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { provide, ref, onMounted, computed, onUnmounted, watch } from 'vue'
import { Food, List, User, ChatSquare, ChatDotRound, ShoppingCart } from '@element-plus/icons-vue'
import gsap from 'gsap'

export default {
  name: 'StudentLayout',
  components: {
    Food,
    List,
    User,
    ChatSquare,
    ChatDotRound,
    ShoppingCart
  },
  setup() {
    const router = useRouter()
    const route = useRoute()
    const activeTab = ref(router.currentRoute.value.path)
    const transitionDepth = ref(0)
    const transitionName = ref('fade')
    
    // 判断是否显示底部导航栏
    const showBottomNav = computed(() => {
      const navPages = [
        '/student/home',
        '/student/community',
        '/student/ai-chat',
        '/student/orders',
        '/student/profile'
      ]
      return navPages.includes(route.path)
    })
    
    // 测试数据 - 食堂状态
    const canteenStatus = ref({
      '中央食堂': true,
      '沁园餐厅': true,
      '馨园餐厅': false,  // 已打烊
      '仲园餐厅': true,
      '雅园餐厅': true,
      '服务点': false,    // 已打烊
    })

    // 测试数据 - 窗口信息
    const floorWindows = ref({
      '中央食堂': {
        1: [
          { id: 1, name: '特色炒菜', operatingHours: '10:30-13:30, 16:30-19:00', status: true },
          { id: 2, name: '面食档口', operatingHours: '10:30-13:30, 16:30-19:00', status: true },
          { id: 3, name: '盖浇饭', operatingHours: '10:30-13:30, 16:30-19:00', status: false },
        ],
        2: [
          { id: 4, name: '清真档口', operatingHours: '10:30-13:30, 16:30-19:00', status: true },
          { id: 5, name: '粥品档口', operatingHours: '07:00-09:00', status: false },
        ],
        3: [
          { id: 6, name: '自选档口', operatingHours: '10:30-13:30, 16:30-19:00', status: true },
        ]
      },
      '沁园餐厅': {
        1: [
          { id: 7, name: '快餐', operatingHours: '10:30-13:30, 16:30-19:00', status: true },
          { id: 8, name: '小炒', operatingHours: '10:30-13:30, 16:30-19:00', status: true },
        ],
        2: [
          { id: 9, name: '面档', operatingHours: '10:30-13:30, 16:30-19:00', status: true },
        ]
      }
    })

    // 测试数据 - 拥挤程度
    const crowdLevels = ref({
      '中央食堂': { type: 'warning', text: '较拥挤' },
      '沁园餐厅': { type: 'success', text: '空闲' },
      '馨园餐厅': { type: 'info', text: '已打烊' },
      '仲园餐厅': { type: 'danger', text: '拥挤' },
      '雅园餐厅': { type: 'success', text: '空闲' },
      '服务点': { type: 'info', text: '已打烊' },
    })

    // 测试数据 - 窗口菜品数量
    const windowDishCounts = ref({
      1: 15,
      2: 8,
      3: 12,
      4: 10,
      5: 6,
      6: 20,
      7: 8,
      8: 12,
      9: 5,
    })

    // 提供函数实现
    const isCanteenOpen = (canteen) => canteenStatus.value[canteen?.name || canteen] || false
    const getFloorWindows = (canteenName, floor) => floorWindows.value[canteenName]?.[floor] || []
    const isWindowOpen = (window) => window?.status ?? false
    const getCrowdLevelType = (canteenName) => crowdLevels.value[canteenName]?.type || 'info'
    const getCrowdLevelText = (canteenName) => crowdLevels.value[canteenName]?.text || '未知'
    const getWindowDishCount = (windowId) => windowDishCounts.value[windowId] || 0

    // 提供给子组件
    provide('isCanteenOpen', isCanteenOpen)
    provide('getFloorWindows', getFloorWindows)
    provide('isWindowOpen', isWindowOpen)
    provide('getCrowdLevelType', getCrowdLevelType)
    provide('getCrowdLevelText', getCrowdLevelText)
    provide('getWindowDishCount', getWindowDishCount)

    // 判断当前路由是否激活
    const isActive = (path) => {
      if (!path.startsWith('/student/')) {
        path = '/student' + path
      }
      return route.path === path
    }

    // 导航处理函数
    const navigateTo = (path) => {
      if (!path.startsWith('/student/')) {
        path = '/student' + path
      }
      router.push(path)
    }

    // 监视底部导航栏的可见性变化并更新CSS变量
    watch(showBottomNav, (newValue) => {
      document.documentElement.style.setProperty('--bottom-nav-visible', newValue ? '55px' : '0px');
    }, { immediate: true });

    // 添加状态栏高度检测
    onMounted(() => {
      // 获取状态栏高度
      const statusBarHeight = window.statusBarHeight || 0;
      document.documentElement.style.setProperty('--status-bar-height', `${statusBarHeight}px`);
      
      // 获取底部安全区域高度
      const safeAreaBottom = window.safeAreaInsetBottom || 0;
      document.documentElement.style.setProperty('--safe-area-inset-bottom', `${safeAreaBottom}px`);
      
      // 设置底部导航栏可见性初始值
      document.documentElement.style.setProperty('--bottom-nav-visible', showBottomNav.value ? '55px' : '0px');
    })

    // 添加路由切换前的处理
    router.beforeEach((to, from, next) => {
      // 设置过渡动画类型
      if (to.meta.index > from.meta.index) {
        transitionName.value = 'slide-left';
      } else if (to.meta.index < from.meta.index) {
        transitionName.value = 'slide-right';
      } else {
        transitionName.value = 'fade';
      }
      next();
    });

    // 更简化的enter和leave方法，只管理深度
    const enter = () => {
      transitionDepth.value += 1;
    };

    const leave = () => {
      transitionDepth.value -= 1;
    };

    // 移除触摸相关的状态和方法
    const touchStart = ref({ x: 0, y: 0 })
    const touchEnd = ref({ x: 0, y: 0 })
    const minSwipeDistance = 50
    const maxVerticalDistance = 50

    const handleTouchStart = () => {}
    const handleTouchMove = () => {}
    const handleTouchEnd = () => {}

    // 添加购物车相关逻辑
    const cartCount = ref(0)
    
    // 加载购物车数据
    const loadCartCount = async () => {
      try {
        const { getCartList } = await import('@/api/cart')
        const response = await getCartList()
        
        if (response.code === 200 && response.data) {
          let count = 0
          response.data.forEach(cart => {
            cart.items.forEach(item => {
              count += item.quantity
            })
          })
          cartCount.value = count
        } else {
          cartCount.value = 0
        }
      } catch (error) {
        console.error('加载购物车数量失败:', error)
        cartCount.value = 0
      }
    }
    
    // 页面加载时获取购物车数量
    onMounted(() => {
      loadCartCount()
      
      // 监听购物车更新事件
      window.addEventListener('cartUpdated', loadCartCount)
    })
    
    // 清理事件监听
    onUnmounted(() => {
      window.removeEventListener('cartUpdated', loadCartCount)
    })

    // 添加控制购物车按钮显示的计算属性
    const showCartButton = computed(() => {
      // 在这些页面显示全局购物车按钮（不再依赖数量，防止“有时不见了”）
      const cartPages = [
        '/student/home',
        '/student/dishes',
        '/student/community'
      ];
      const isWindowDetailPage = route.path.includes('/student/window/');
      return cartPages.includes(route.path) || isWindowDetailPage;
    })

    const goToCart = () => {
      router.push('/student/cart')
    }

    return {
      isActive,
      navigateTo,
      activeTab,
      Food,
      List,
      User,
      ChatSquare,
      ChatDotRound,
      enter,
      leave,
      transitionDepth,
      handleTouchStart,
      handleTouchMove,
      handleTouchEnd,
      transitionName,
      cartCount,
      goToCart,
      ShoppingCart,
      showCartButton,
      showBottomNav
    }
  }
}
</script>

<style scoped>
.layout-root {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.status-bar {
  height: var(--status-bar-height, 0px);
  width: 100%;
  background-color: #fff;
}

.student-layout {
  height: calc(100vh - var(--status-bar-height, 0px));
  display: flex;
  flex-direction: column;
  perspective: 1000px;
  transform-style: preserve-3d;
}

.el-container {
  height: 100%;
}

.el-header {
  padding: 0 12px;
  height: 44px !important;
  line-height: 44px;
  border-bottom: 1px solid #eee;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-title {
  font-size: 16px;
  font-weight: bold;
}

.header-right {
  margin-right: 20px;
}

.el-main {
  padding: 10px 8px;
  padding-bottom: calc(55px + var(--safe-area-inset-bottom, 0px));
  overflow-y: auto;
  flex: 1;
  -webkit-overflow-scrolling: touch;
  background-color: #f5f7fa;
  position: relative;
}

/* 当不显示底部导航栏时，移除底部内边距 */
.el-main.no-bottom-nav {
  padding-bottom: var(--safe-area-inset-bottom, 0px);
}

.footer {
  padding: 0;
  border-top: 1px solid #f5f5f5;
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background-color: #fff;
  box-shadow: 0 -1px 8px rgba(0, 0, 0, 0.05);
  padding-bottom: var(--safe-area-inset-bottom, 0px);
  width: 100%;
  z-index: 100;
}

.nav-buttons {
  display: flex;
  height: 100%;
  width: 100%;
}

.nav-button {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 6px 0;
  cursor: pointer;
  user-select: none;
  transition: transform 0.2s cubic-bezier(0.4, 0, 0.2, 1),
              opacity 0.2s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  background-color: transparent;
  border: none;
  outline: none;
}

.nav-button:active {
  transform: scale(0.95);
}

.nav-button.active {
  color: var(--el-color-primary);
}

.nav-button .el-icon {
  font-size: 24px;
  margin-bottom: 4px;
  color: #909399;
  transition: all 0.3s ease;
}

.nav-button.active .el-icon {
  color: var(--el-color-primary);
  transform: scale(1.1);
}

.button-text {
  font-size: 12px;
  color: #909399;
  transition: all 0.3s ease;
}

.nav-button.active .button-text {
  color: var(--el-color-primary);
  font-weight: 500;
}

/* 添加按钮点击涟漪效果 */
.nav-button::after {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  width: 100%;
  height: 100%;
  background-color: var(--el-color-primary);
  opacity: 0;
  transform: translate(-50%, -50%) scale(0);
  transition: transform 0.3s ease, opacity 0.3s ease;
  border-radius: 50%;
}

.nav-button:active::after {
  transform: translate(-50%, -50%) scale(1);
  opacity: 0.1;
}

/* 页面容器基础样式 */
.page-container {
  width: 100%;
  height: calc(100vh - 44px - var(--status-bar-height, 0px) - (var(--bottom-nav-visible, 55px)));
  contain: content;
  backface-visibility: hidden;
  transform-style: preserve-3d;
  will-change: transform, opacity;
  overflow-y: auto;
  -webkit-overflow-scrolling: touch;
  position: relative;
}

/* 当不显示底部导航栏时的页面容器高度 */
.el-main.no-bottom-nav .page-container {
  height: calc(100vh - 44px - var(--status-bar-height, 0px));
}

/* 降级备用动画 */
.page-enter-active,
.page-leave-active {
  transition: all 0.5s cubic-bezier(0.4, 0, 0.2, 1);
}

.page-enter-from {
  opacity: 0;
  transform: translateX(40px) scale(0.98);
}

.page-leave-to {
  opacity: 0;
  transform: translateX(-40px) scale(0.98);
}

.touch-container {
  width: 100%;
  height: 100%;
  position: relative;
}

/* 页面过渡动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

.slide-left-enter-active,
.slide-left-leave-active,
.slide-right-enter-active,
.slide-right-leave-active {
  transition: all 0.3s ease-out;
  position: absolute;
  width: 100%;
  height: 100%;
}

.slide-left-enter-from {
  opacity: 0;
  transform: translateX(30px);
}

.slide-left-leave-to {
  opacity: 0;
  transform: translateX(-30px);
}

.slide-right-enter-from {
  opacity: 0;
  transform: translateX(-30px);
}

.slide-right-leave-to {
  opacity: 0;
  transform: translateX(30px);
}

/* 提高渲染性能 */
.layout > * {
  will-change: transform, opacity;
  backface-visibility: hidden;
}

/* 添加全局购物车按钮样式 */
.global-cart-button {
  position: fixed;
  right: 16px;
  bottom: calc(var(--bottom-nav-visible, 55px) + var(--safe-area-inset-bottom, 0px) + 16px);
  z-index: 1200; /* 提升层级，避免被其它浮层遮挡 */
  cursor: pointer;
  transition: all 0.3s ease;
  transform: translateZ(0);
  -webkit-transform: translateZ(0);
  will-change: transform;
}

.cart-button {
  width: 50px;
  height: 50px;
  font-size: 22px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  background: linear-gradient(135deg, #ff4d4f, #ff7875);
  border: none;
  transition: all 0.3s ease;
  transform: translateZ(0);
  -webkit-transform: translateZ(0);
  display: flex;
  align-items: center;
  justify-content: center;
}

.cart-button:hover {
  transform: scale(1.05) translateZ(0);
  -webkit-transform: scale(1.05) translateZ(0);
  box-shadow: 0 6px 16px rgba(255, 77, 79, 0.25);
}

.cart-badge :deep(.el-badge__content) {
  background-color: #ff4d4f;
  position: absolute;
  top: 0;
  right: 0;
  transform: translate(50%, -50%);
  z-index: 1;
  font-weight: bold;
  font-size: 12px;
  padding: 0 4px;
  height: 18px;
  line-height: 18px;
  border-radius: 9px;
  box-shadow: 0 2px 6px rgba(255, 77, 79, 0.2);
  transform: translate(50%, -50%) translateZ(0);
  -webkit-transform: translate(50%, -50%) translateZ(0);
}

/* 移动端适配 */
@media screen and (max-width: 768px) {
  .global-cart-button {
    right: 12px;
    bottom: calc(var(--bottom-nav-visible, 55px) + var(--safe-area-inset-bottom, 0px) + 12px);
  }

  .cart-button {
    width: 46px;
    height: 46px;
    font-size: 20px;
  }

  .cart-badge :deep(.el-badge__content) {
    font-size: 11px;
    padding: 0 3px;
    height: 16px;
    line-height: 16px;
    border-radius: 8px;
  }
}

/* 小屏幕手机适配 */
@media screen and (max-width: 393px) {
  .global-cart-button {
    right: 10px;
    bottom: calc(var(--bottom-nav-visible, 55px) + var(--safe-area-inset-bottom, 0px) + 10px);
  }

  .cart-button {
    width: 42px;
    height: 42px;
    font-size: 18px;
  }
}

/* 添加触摸反馈效果 */
@media (hover: none) {
  .cart-button:active {
    transform: scale(0.95) translateZ(0);
    -webkit-transform: scale(0.95) translateZ(0);
  }
}
</style> 