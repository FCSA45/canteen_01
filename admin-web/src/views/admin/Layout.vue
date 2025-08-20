<template>
  <div class="admin-layout" :class="{ 'is-collapsed': isCollapsed }">
    <!-- 侧边栏导航 -->
    <aside class="aside">
      <div class="logo-container">
        <img src="@/imgs/logo/logo.png" alt="智慧食堂" class="logo" />
        <h1 v-show="!isCollapsed">智慧食堂</h1>
      </div>
      
      <el-menu
        :default-active="activeMenu"
        class="el-menu-vertical"
        :collapse="isCollapsed"
        @select="handleSelect"
        :collapse-transition="false"
        :unique-opened="true"
        :background-color="navBackground"
        text-color="#bfcbd9"
        :active-text-color="primaryColor"
        :key="`menu-${navBackground}-${primaryColor}`"
      >
        <el-menu-item index="/admin/home">
          <el-icon><House /></el-icon>
          <template #title>首页</template>
        </el-menu-item>
        
        <el-menu-item index="/admin/dashboard">
          <el-icon><Monitor /></el-icon>
          <template #title>数据看板</template>
        </el-menu-item>
        
        <el-menu-item index="/admin/restaurants">
          <el-icon><ShoppingBag /></el-icon>
          <template #title>餐厅管理</template>
        </el-menu-item>
        
        <el-sub-menu index="food-system">
          <template #title>
            <el-icon><Dish /></el-icon>
            <span>菜品系统</span>
          </template>
          <el-menu-item index="/admin/menus">
            <el-icon><Document /></el-icon>
            <template #title>菜单管理</template>
          </el-menu-item>
          
          <el-menu-item index="/admin/dishes">
            <el-icon><Food /></el-icon>
            <template #title>菜品管理</template>
          </el-menu-item>
          
       
        </el-sub-menu>
        
        <el-menu-item index="/admin/orders">
          <el-icon><ShoppingCart /></el-icon>
          <template #title>订单管理</template>
        </el-menu-item>
        
        <el-menu-item index="/admin/inventory">
          <el-icon><Box /></el-icon>
          <template #title>库存管理</template>
        </el-menu-item>
        
        <el-menu-item index="/admin/staff">
          <el-icon><UserFilled /></el-icon>
          <template #title>员工管理</template>
        </el-menu-item>
        
        <el-menu-item index="/admin/exchange">
          <el-icon><Trophy /></el-icon>
          <template #title>积分兑换</template>
        </el-menu-item>
        
        <el-menu-item index="/admin/reviews">
          <el-icon><ChatLineSquare /></el-icon>
          <template #title>评价管理</template>
        </el-menu-item>
        
        <el-menu-item index="/admin/notifications">
          <el-icon><Bell /></el-icon>
          <template #title>通知管理</template>
        </el-menu-item>
        
        <el-sub-menu index="community-system">
          <template #title>
            <el-icon><ChatDotSquare /></el-icon>
            <span>社区管理</span>
          </template>
          <el-menu-item index="/admin/community/overview">
            <el-icon><Management /></el-icon>
            <template #title>社区概览</template>
          </el-menu-item>
          
          <el-menu-item index="/admin/community/posts">
            <el-icon><Document /></el-icon>
            <template #title>帖子管理</template>
          </el-menu-item>
          
          <el-menu-item index="/admin/community/comments">
            <el-icon><ChatLineSquare /></el-icon>
            <template #title>评论管理</template>
          </el-menu-item>
          
          <el-menu-item index="/admin/community/reports">
            <el-icon><Bell /></el-icon>
            <template #title>举报管理</template>
          </el-menu-item>
        </el-sub-menu>
      </el-menu>
    </aside>

    <!-- 主内容区 -->
    <div class="main-container">
      <!-- 头部导航栏 -->
      <header class="header">
        <div class="left-section">
          <el-icon class="toggle-sidebar" @click="toggleSidebar">
            <component :is="isCollapsed ? 'Expand' : 'Fold'" />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/admin/home' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ currentRouteName }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        
        <div class="right-section">
          <el-tooltip content="全屏" placement="bottom">
            <el-icon class="action-icon" @click="toggleFullScreen">
              <FullScreen />
            </el-icon>
          </el-tooltip>
    
          
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="32" :src="userInfo?.avatar || ''" />
              <span class="username">{{ userInfo?.realName || userInfo?.name || '管理员' }}</span>
              <el-icon class="el-icon--right"><arrow-down /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="settings">系统设置</el-dropdown-item>
                <el-dropdown-item command="theme">主题设置</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>
      
      <!-- 内容区 -->
      <main class="main-content">
        <router-view v-slot="{ Component }">
          <transition :name="route.meta.transition || 'fade'" mode="out-in">
            <keep-alive :include="keepAliveComponents">
              <component :is="Component" />
            </keep-alive>
          </transition>
        </router-view>
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount, watch, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import useSettingsStore from '@/stores/settings.js'
import { ElMessageBox } from 'element-plus'
import { 
  Monitor, 
  Document, 
  Food, 
  Shop, 
  ShoppingCart,
  Box, 
  User, 
  TrendCharts, 
  UserFilled, 
  Setting,
  Bell, 
  FullScreen,
  Fold,
  Expand,
  House,
  ShoppingBag,
  ArrowDown,
  Dish,
  Link,
  ChatLineSquare,
  ChatDotSquare,
  Management,
  Trophy
} from '@element-plus/icons-vue'

// 响应式状态
const isCollapsed = ref(false)
const notificationCount = ref(0)
const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const settingsStore = useSettingsStore()

// 计算属性
const activeMenu = computed(() => route.path)
const userInfo = computed(() => userStore.userInfo)

const currentRouteName = computed(() => {
  const meta = route.meta
  if (meta && meta.title) {
    // 从标题中提取页面名称，去掉后缀
    return meta.title.split('-')[0].trim()
  }
  return route.name
})

const keepAliveComponents = computed(() => {
  return router.getRoutes()
    .filter(route => route.meta && route.meta.keepAlive)
    .map(route => route.name)
})

// 主题设置相关的计算属性
const primaryColor = computed(() => settingsStore.themeSettings.primaryColor || '#FF9E2C')
const navBackground = computed(() => settingsStore.themeSettings.navBackground || '#304156')
const contentBackground = computed(() => settingsStore.themeSettings.contentBackground || '#f5f7fa')
const themeMode = computed(() => settingsStore.themeSettings.mode || 'light')
const borderRadius = computed(() => `${settingsStore.themeSettings.borderRadius || 4}px`)

// 计算菜单hover颜色
const menuHoverColor = computed(() => {
  const color = primaryColor.value || '#FF9E2C';
  const rgb = hexToRgb(color);
  return `rgba(${rgb}, 0.2)`;
})

// 安全的Logo容器背景色计算
const logoContainerBg = computed(() => {
  const bgColor = navBackground.value || '#304156';
  return darkenColor(bgColor, 10);
})

// 方法
const toggleSidebar = () => {
  isCollapsed.value = !isCollapsed.value
  
  // 更新store中的设置
  settingsStore.setBasicSettings({
    collapseSidebar: isCollapsed.value
  })
  
  // 触发自定义事件，通知其他组件
  const event = new CustomEvent('sidebar-collapse-changed', {
    detail: isCollapsed.value
  })
  document.dispatchEvent(event)
}

const toggleFullScreen = () => {
  if (!document.fullscreenElement) {
    document.documentElement.requestFullscreen()
  } else {
    if (document.exitFullscreen) {
      document.exitFullscreen()
    }
  }
}

const handleSelect = (index) => {
  router.push(index)
}

const navigateTo = (path) => {
  router.push(path)
}

const handleCommand = (command) => {
  switch (command) {
    case 'profile':
      router.push('/admin/settings/profile')
      break
    case 'settings':
      router.push('/admin/settings')
      break
    case 'theme':
      router.push('/admin/settings/theme')
      break
    case 'logout':
      ElMessageBox.confirm('确定要退出登录吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        userStore.clearUserInfo()
        router.push('/login')
      }).catch(() => {})
      break
  }
}

// 生命周期钩子
onMounted(() => {
  // 初始化设置
  settingsStore.applyThemeSettings()
  
  // 添加全局事件监听器
  document.addEventListener('sidebar-collapse-changed', handleSidebarCollapseChanged)
  document.addEventListener('theme-settings-changed', handleThemeSettingsChanged)
  
  // 延迟执行主题应用，确保DOM完全渲染
  nextTick(() => {
    // 手动触发一次主题变更事件，确保初始样式正确应用
    handleThemeSettingsChanged({ detail: settingsStore.themeSettings })
    
    // 强制应用当前主题到导航栏
    const currentSettings = settingsStore.themeSettings;
    if (currentSettings.navBackground) {
      const asideElement = document.querySelector('.aside');
      const menuElements = document.querySelectorAll('.el-menu, .el-menu-vertical');
      
      if (asideElement) {
        asideElement.style.setProperty('background-color', currentSettings.navBackground, 'important');
      }
      
      menuElements.forEach(menu => {
        menu.style.setProperty('background-color', currentSettings.navBackground, 'important');
      });
      
      console.log('Layout: 初始主题强制应用完成', currentSettings.navBackground);
    }
  })
  
  // 获取通知计数
  fetchNotificationCount()
  
  console.log('Layout组件已挂载，主题设置已应用')
})

onBeforeUnmount(() => {
  // 移除全局事件监听器
  document.removeEventListener('sidebar-collapse-changed', handleSidebarCollapseChanged)
  document.removeEventListener('theme-settings-changed', handleThemeSettingsChanged)
})

// 监听主题设置变化
const handleThemeSettingsChanged = (event) => {
  if (event.detail) {
    const themeSettings = event.detail;
    console.log('Layout: 接收到主题变更事件', themeSettings);
    
    // 立即强制更新侧边栏背景色
    const asideElement = document.querySelector('.aside');
    if (asideElement && themeSettings.navBackground) {
      asideElement.style.backgroundColor = themeSettings.navBackground;
      console.log('Layout: 强制更新侧边栏背景色为', themeSettings.navBackground);
    }
    
    // 更新导航菜单样式 - 使用更强的选择器
    const menuElements = document.querySelectorAll('.el-menu, .el-menu-vertical, .aside .el-menu');
    menuElements.forEach(menu => {
      if (themeSettings.navBackground) {
        menu.style.setProperty('background-color', themeSettings.navBackground, 'important');
        console.log('Layout: 强制更新菜单元素背景色');
      }
    });
    
    // 更新所有菜单项背景色
    const menuItems = document.querySelectorAll('.el-menu-item, .el-sub-menu__title');
    menuItems.forEach(item => {
      if (!item.classList.contains('is-active') && !item.matches(':hover')) {
        item.style.setProperty('background-color', themeSettings.navBackground, 'important');
      }
    });
    
    // 更新菜单项激活颜色
    const activeMenuItems = document.querySelectorAll('.el-menu-item.is-active');
    activeMenuItems.forEach(item => {
      if (themeSettings.primaryColor) {
        item.style.setProperty('color', themeSettings.primaryColor, 'important');
        item.style.setProperty('border-right-color', themeSettings.primaryColor, 'important');
      }
    });
    
    // 更新子菜单激活颜色
    const activeSubMenuTitles = document.querySelectorAll('.el-sub-menu.is-active > .el-sub-menu__title');
    activeSubMenuTitles.forEach(title => {
      if (themeSettings.primaryColor) {
        title.style.setProperty('color', themeSettings.primaryColor, 'important');
      }
    });
    
    // 计算并更新hover背景色
    if (themeSettings.primaryColor) {
      const menuHoverColor = `rgba(${hexToRgb(themeSettings.primaryColor)}, 0.2)`;
      document.documentElement.style.setProperty('--menu-hover', menuHoverColor);
      console.log('Layout: 更新hover颜色为', menuHoverColor);
    }
    
    // 更新logo容器样式
    const logoContainer = document.querySelector('.logo-container');
    if (logoContainer && themeSettings.navBackground) {
      const darkerBackground = darkenColor(themeSettings.navBackground, 10);
      logoContainer.style.setProperty('background-color', darkerBackground, 'important');
      console.log('Layout: 更新logo容器背景色为', darkerBackground);
    }
    
    // 强制重新计算样式
    setTimeout(() => {
      if (asideElement) {
        asideElement.offsetHeight; // 触发重绘
      }
    }, 50);
    
    console.log('Layout: 主题设置已完全应用到导航栏');
  }
}

// 辅助函数：将十六进制颜色转换为RGB
const hexToRgb = (hex) => {
  // 参数验证：如果颜色为空或无效，返回默认RGB值
  if (!hex || typeof hex !== 'string') {
    return '255, 158, 44'; // 默认橙色的RGB值
  }
  
  // 移除#号
  hex = hex.replace('#', '');
  
  // 验证十六进制格式
  if (!/^[0-9A-Fa-f]{3}$|^[0-9A-Fa-f]{6}$/.test(hex)) {
    return '255, 158, 44'; // 无效格式时返回默认值
  }
  
  // 处理简写形式，例如 #FFF 转为 #FFFFFF
  if (hex.length === 3) {
    hex = hex.split('').map(h => h + h).join('');
  }
  
  // 解析RGB值
  const r = parseInt(hex.substring(0, 2), 16);
  const g = parseInt(hex.substring(2, 4), 16);
  const b = parseInt(hex.substring(4, 6), 16);
  
  return `${r}, ${g}, ${b}`;
}

// 辅助函数：将颜色变暗
const darkenColor = (color, percent) => {
  // 参数验证：如果颜色为空或无效，返回默认深色
  if (!color || typeof color !== 'string' || color.trim() === '') {
    return '#263445';
  }
  
  let r, g, b;
  
  // 处理rgba格式
  if (color.startsWith('rgba')) {
    const parts = color.match(/rgba\((\d+),\s*(\d+),\s*(\d+),\s*([\d.]+)\)/);
    if (parts) {
      r = parseInt(parts[1]);
      g = parseInt(parts[2]);
      b = parseInt(parts[3]);
    }
  } 
  // 处理rgb格式
  else if (color.startsWith('rgb')) {
    const parts = color.match(/rgb\((\d+),\s*(\d+),\s*(\d+)\)/);
    if (parts) {
      r = parseInt(parts[1]);
      g = parseInt(parts[2]);
      b = parseInt(parts[3]);
    }
  } 
  // 处理十六进制格式
  else if (color.startsWith('#')) {
    color = color.replace('#', '');
    if (color.length === 3) {
      color = color.split('').map(h => h + h).join('');
    }
    
    r = parseInt(color.substring(0, 2), 16);
    g = parseInt(color.substring(2, 4), 16);
    b = parseInt(color.substring(4, 6), 16);
  } else {
    // 默认返回深灰色
    return '#263445';
  }
  
  // 降低RGB值
  r = Math.max(0, r - Math.round(r * (percent / 100)));
  g = Math.max(0, g - Math.round(g * (percent / 100)));
  b = Math.max(0, b - Math.round(b * (percent / 100)));
  
  // 转换回十六进制
  return `#${((1 << 24) + (r << 16) + (g << 8) + b).toString(16).slice(1)}`;
}

// 监听侧边栏折叠状态变化
const handleSidebarCollapseChanged = (event) => {
  if (event.detail !== undefined) {
    isCollapsed.value = event.detail
  }
}

// 监听主题设置变化，确保导航栏正确更新
watch([navBackground, primaryColor], ([newNavBg, newPrimaryColor]) => {
  console.log('Layout: 响应式主题设置发生变化', { navBackground: newNavBg, primaryColor: newPrimaryColor })
  
  // 延迟执行，确保DOM已更新
  nextTick(() => {
    // 强制更新侧边栏背景色
    const asideElement = document.querySelector('.aside');
    if (asideElement && newNavBg) {
      asideElement.style.setProperty('background-color', newNavBg, 'important');
    }
    
    // 强制更新菜单背景色
    const menuElements = document.querySelectorAll('.el-menu, .el-menu-vertical');
    menuElements.forEach(menu => {
      if (newNavBg) {
        menu.style.setProperty('background-color', newNavBg, 'important');
      }
    });
    
    // 更新菜单项背景色
    const menuItems = document.querySelectorAll('.el-menu-item:not(.is-active), .el-sub-menu__title:not(.is-active)');
    menuItems.forEach(item => {
      if (newNavBg) {
        item.style.setProperty('background-color', newNavBg, 'important');
      }
    });
    
    console.log('Layout: Watch监听器已强制更新导航栏样式');
  });
}, { immediate: true, flush: 'post' })

// 模拟获取通知数量
const fetchNotificationCount = () => {
  // 这里应该是实际的API调用
  setTimeout(() => {
    notificationCount.value = 5
  }, 1000)
}
</script>

<style scoped>
.admin-layout {
  display: flex;
  height: 100vh;
  overflow: hidden;
  background-color: v-bind('contentBackground');
}

.aside {
  width: 220px;
  height: 100%;
  transition: width 0.28s ease-out;
  background-color: v-bind('navBackground') !important;
  position: relative;
  z-index: 10;
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.15);
  overflow-y: auto;
  overflow-x: hidden;
}

.is-collapsed .aside {
  width: 64px;
}

.logo-container {
  height: 60px;
  padding: 10px 15px;
  display: flex;
  align-items: center;
  background-color: v-bind('logoContainerBg');
  color: white;
  box-shadow: 0 1px 0 0 rgba(0, 0, 0, 0.1);
}

.logo {
  width: 32px;
  height: 32px;
  margin-right: 10px;
  transition: all 0.3s;
}

.logo-container h1 {
  font-size: 18px;
  font-weight: 600;
  white-space: nowrap;
  margin: 0;
  transition: opacity 0.3s;
}

.is-collapsed .logo-container {
  padding: 10px;
  justify-content: center;
}

.is-collapsed .logo-container h1 {
  display: none;
}

.el-menu-vertical:not(.el-menu--collapse) {
  width: 220px;
}

.el-menu-item {
  transition: background-color 0.3s, color 0.3s;
  margin: 4px 0;
}

:deep(.el-menu-item) {
  transition: background-color 0.3s, color 0.3s;
}

:deep(.el-menu-item:hover) {
  background-color: v-bind('menuHoverColor') !important;
}

:deep(.el-menu-item.is-active) {
  background-color: v-bind('menuHoverColor') !important;
  color: v-bind('primaryColor') !important;
  border-right: 3px solid v-bind('primaryColor') !important;
}

:deep(.el-sub-menu__title:hover) {
  background-color: v-bind('menuHoverColor') !important;
}

:deep(.el-sub-menu.is-active > .el-sub-menu__title) {
  color: v-bind('primaryColor') !important;
}

:deep(.el-menu--collapse .el-menu-item.is-active),
:deep(.el-menu--collapse .el-sub-menu.is-active > .el-sub-menu__title) {
  background-color: v-bind('menuHoverColor') !important;
}

/* 强制覆盖Element Plus的菜单背景色 - 最高优先级 */
.aside :deep(.el-menu),
.aside :deep(.el-menu.el-menu--vertical),
.aside :deep(.el-menu--vertical) {
  background-color: v-bind('navBackground') !important;
  border-right: none !important;
}

.aside :deep(.el-sub-menu .el-menu),
.aside :deep(.el-sub-menu .el-menu-item),
.aside :deep(.el-menu--inline) {
  background-color: v-bind('navBackground') !important;
}

/* 确保所有菜单元素都使用主题背景色 - 超强优先级 */
.aside :deep(.el-menu-item),
.aside :deep(.el-sub-menu__title) {
  background-color: v-bind('navBackground') !important;
  transition: background-color 0.3s !important;
}

.aside :deep(.el-menu-item:not(.is-active):not(:hover)),
.aside :deep(.el-sub-menu__title:not(.is-active):not(:hover)) {
  background-color: v-bind('navBackground') !important;
}

/* 强制所有菜单状态都使用正确的背景色 */
.aside :deep(.el-menu-item.is-disabled),
.aside :deep(.el-sub-menu__title.is-disabled) {
  background-color: v-bind('navBackground') !important;
}

/* 确保折叠状态下也正确应用背景色 */
.aside :deep(.el-menu--collapse .el-menu-item),
.aside :deep(.el-menu--collapse .el-sub-menu__title) {
  background-color: v-bind('navBackground') !important;
}

.main-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  background-color: var(--light-bg);
  transition: margin-left 0.28s;
}

.header {
  height: 60px;
  background-color: #fff;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  position: relative;
  z-index: 9;
}

.left-section, .right-section {
  display: flex;
  align-items: center;
}

.toggle-sidebar {
  font-size: 20px;
  cursor: pointer;
  margin-right: 20px;
  color: #606266;
  transition: color 0.3s;
}

.toggle-sidebar:hover {
  color: v-bind('primaryColor');
}

.action-icon {
  font-size: 20px;
  cursor: pointer;
  margin: 0 12px;
  color: #606266;
  transition: color 0.3s, transform 0.2s;
}

.action-icon:hover {
  color: v-bind('primaryColor');
  transform: scale(1.1);
}

.notification-badge {
  margin: 0 15px;
  cursor: pointer;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 5px 10px;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.user-info:hover {
  background-color: rgba(0, 0, 0, 0.03);
}

.username {
  margin: 0 8px;
  font-size: 14px;
  color: #606266;
}

.main-content {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
  background-color: v-bind('contentBackground');
}

/* 过渡动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

.slide-enter-active,
.slide-leave-active {
  transition: all 0.3s ease-out;
}

.slide-enter-from {
  opacity: 0;
  transform: translateX(30px);
}

.slide-leave-to {
  opacity: 0;
  transform: translateX(-30px);
}

.zoom-enter-active,
.zoom-leave-active {
  transition: all 0.3s cubic-bezier(0.55, 0, 0.1, 1);
}

.zoom-enter-from,
.zoom-leave-to {
  opacity: 0;
  transform: scale(0.95);
}

.float-enter-active,
.float-leave-active {
  transition: all 0.3s cubic-bezier(0.55, 0, 0.1, 1);
}

.float-enter-from {
  opacity: 0;
  transform: translateY(20px);
}

.float-leave-to {
  opacity: 0;
  transform: translateY(-20px);
}

/* Add responsiveness */
@media (max-width: 768px) {
  .aside {
    position: absolute;
    left: 0;
    height: 100%;
    transform: translateX(-100%);
    z-index: 1001;
  }
  
  .is-collapsed .aside {
    transform: translateX(0);
  }
  
  .main-container {
    margin-left: 0 !important;
  }
}
</style>
