import { createRouter, createWebHistory } from 'vue-router'

// 创建路由实例
const router = createRouter({
  history: createWebHistory(),
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) {
      return savedPosition
    } else {
      return { top: 0 }
    }
  },
  routes: [
    {
      path: '/',
      redirect: '/admin/home'
    },
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/admin/Login.vue'),
      meta: {
        title: '登录 - 智慧食堂管理系统',
        transition: 'fade'
      }
    },
    {
      path: '/admin',
      component: () => import('@/views/admin/Layout.vue'),
      redirect: '/admin/home',
      children: [
        {
          path: 'home',
          name: 'Home',
          component: () => import('@/views/admin/Home.vue'),
          meta: {
            title: '首页 - 智慧食堂管理系统',
            transition: 'fade',
            keepAlive: true
          }
        },
        {
          path: 'dashboard',
          name: 'Dashboard',
          component: () => import('@/views/admin/Dashboard.vue'),
          meta: {
            title: '数据看板 - 智慧食堂管理系统',
            transition: 'float',
            keepAlive: true
          }
        },
        {
          path: 'dishes',
          name: 'DishManagement',
          component: () => import('@/views/admin/DishManagement.vue'),
          meta: {
            title: '菜品管理 - 智慧食堂管理系统',
            transition: 'slide',
            keepAlive: true
          }
        },
        {
          path: 'menus',
          name: 'MenuManagement',
          component: () => import('@/views/admin/MenuManagement/index.vue'),
          meta: {
            title: '菜单管理 - 智慧食堂管理系统',
            transition: 'slide',
            keepAlive: true
          }
        },
      
        {
          path: 'traffic',
          name: 'TrafficMonitor',
          component: () => import('@/views/admin/TrafficMonitor.vue'),
          meta: {
            title: '客流量监控 - 智慧食堂管理系统',
            transition: 'float',
            keepAlive: true
          }
        },
        {
          path: 'staff',
          name: 'Staff',
          component: () => import('@/views/admin/Staff.vue'),
          meta: {
            title: '员工管理 - 智慧食堂管理系统',
            transition: 'slide',
            keepAlive: true
          }
        },
        {
          path: 'inventory',
          name: 'Inventory',
          component: () => import('@/views/admin/Inventory.vue'),
          meta: {
            title: '库存管理 - 智慧食堂管理系统',
            transition: 'slide',
            keepAlive: true
          }
        },
        {
          path: 'orders',
          name: 'OrderManagement',
          component: () => import('@/views/admin/OrderManagement.vue'),
          meta: {
            title: '订单管理 - 智慧食堂管理系统',
            transition: 'slide',
            keepAlive: true
          }
        },
        {
          path: 'restaurants',
          name: 'RestaurantManagement',
          component: () => import('@/views/admin/RestaurantManagement.vue'),
          meta: {
            title: '餐厅管理 - 智慧食堂管理系统',
            transition: 'slide',
            keepAlive: true
          }
        },
       
        {
          path: 'restaurants/:restaurantId/floors',
          name: 'RestaurantFloors',
          component: () => import('@/views/admin/RestaurantFloors.vue'),
          meta: {
            title: '楼层管理 - 智慧食堂管理系统',
            transition: 'slide',
            keepAlive: true
          }
          
        },

        {
          path: 'restaurants/:id/edit',
          name: 'RestaurantEdit',
          component: () => import('@/views/admin/RestaurantEdit.vue'),
          meta: {
            title: '编辑餐厅 - 智慧食堂管理系统',
            transition: 'slide',
            keepAlive: false
          }
        },
        {
          path: 'restaurants/new',
          name: 'RestaurantAdd',
          component: () => import('@/views/admin/RestaurantEdit.vue'),
          meta: {
            title: '添加餐厅 - 智慧食堂管理系统',
            transition: 'slide',
            keepAlive: false
          }
        },
        {
          path: 'restaurants/:restaurantId/windows',
          name: 'RestaurantWindows',
          component: () => import('@/views/admin/RestaurantWindows.vue'),
          meta: {
            title: '窗口管理 - 智慧食堂管理系统',
            transition: 'slide',
            keepAlive: true
          }
        },
        {
          path: 'settings',
          component: () => import('@/views/admin/settings/index.vue'),
          redirect: '/admin/settings/system',
          meta: {
            title: '系统设置 - 智慧食堂管理系统'
          },
          children: [
            {
              path: 'system',
              name: 'SystemSettings',
              component: () => import('@/views/admin/settings/Settings.vue'),
              meta: {
                title: '系统设置 - 智慧食堂管理系统',
                transition: 'fade',
                keepAlive: true
              }
            },
            {
              path: 'profile',
              name: 'UserProfile',
              component: () => import('@/views/admin/settings/Settings.vue'),
              props: { tab: 'profile' },
              meta: {
                title: '个人信息 - 智慧食堂管理系统',
                transition: 'fade',
                keepAlive: true
              }
            },
            {
              path: 'theme',
              name: 'ThemeSettings',
              component: () => import('@/views/admin/settings/Settings.vue'),
              props: { tab: 'theme' },
              meta: {
                title: '主题设置 - 智慧食堂管理系统',
                transition: 'fade',
                keepAlive: true
              }
            }
          ]
        },
        {
          path: 'todos',
          name: 'TodoManagement',
          component: () => import('@/views/admin/TodoManagement.vue'),
          meta: {
            title: '待办事项管理 - 智慧食堂管理系统',
            transition: 'slide',
            keepAlive: true
          }
        },
        {
          path: 'notifications',
          name: 'NotificationManagement',
          component: () => import('@/views/admin/NotificationManagement.vue'),
          meta: {
            title: '通知管理 - 智慧食堂管理系统',
            transition: 'slide',
            keepAlive: true
          }
        },
        {
          path: 'canteens',
          name: 'CanteenManagement',
          component: () => import('@/views/admin/CanteenManagement.vue'),
          meta: {
            title: '食堂管理 - 智慧食堂管理系统',
            transition: 'slide',
            keepAlive: true
          }
        },
        {
          path: 'exchange',
          name: 'ExchangeManagement',
          component: () => import('@/views/admin/ExchangeManagement.vue'),
          meta: {
            title: 'GUET积分兑换管理 - 智慧食堂管理系统',
            transition: 'slide',
            keepAlive: true
          }
        },
        {
          path: 'reviews',
          name: 'ReviewManagement',
          component: () => import('@/views/admin/ReviewManagement.vue'),
          meta: {
            title: '评价管理 - 智慧食堂管理系统',
            transition: 'slide',
            keepAlive: true
          }
        },
        // 社区管理路由
        {
          path: 'community',
          component: () => import('@/views/admin/community/Layout.vue'),
          redirect: '/admin/community/overview',
          meta: {
            title: '社区管理 - 智慧食堂管理系统'
          },
          children: [
            {
              path: 'overview',
              name: 'CommunityOverview',
              component: () => import('@/views/admin/community/index.vue'),
              meta: {
                title: '社区概览 - 智慧食堂管理系统',
                transition: 'slide',
                keepAlive: true
              }
            },
            {
              path: 'posts',
              name: 'CommunityPostManagement',
              component: () => import('@/views/admin/community/PostManagement.vue'),
              meta: {
                title: '帖子管理 - 智慧食堂管理系统',
                transition: 'slide',
                keepAlive: true
              }
            },
            {
              path: 'comments',
              name: 'CommunityCommentManagement',
              component: () => import('@/views/admin/community/CommentManagement.vue'),
              meta: {
                title: '评论管理 - 智慧食堂管理系统',
                transition: 'slide',
                keepAlive: true
              }
            },
            {
              path: 'reports',
              name: 'CommunityReportManagement',
              component: () => import('@/views/admin/community/ReportManagement.vue'),
              meta: {
                title: '举报管理 - 智慧食堂管理系统',
                transition: 'slide',
                keepAlive: true
              }
            }
          ]
        }
      ]
    },
    {
      path: '/:pathMatch(.*)*',
      name: 'NotFound',
      component: () => import('@/views/admin/NotFound.vue'),
      meta: {
        title: '页面不存在 - 智慧食堂管理系统',
        transition: 'fade'
      }
    }
  ]
})

// 路由守卫
router.beforeEach((to, from, next) => {
  if (to.meta.title) {
    document.title = to.meta.title
  }
  
  // 检查默认页面跳转逻辑
  if (to.path === '/admin' || to.path === '/admin/') {
    const defaultPage = window.__DEFAULT_PAGE || '/admin/home'
    console.log('Redirecting to default page:', defaultPage)
    return next(defaultPage)
  }
  
  // 如果从登录页跳转到首页，检查是否有设置的默认页面
  if (from.name === 'Login' && to.path === '/admin/home') {
    const defaultPage = window.__DEFAULT_PAGE
    if (defaultPage && defaultPage !== '/admin/home') {
      console.log('Redirecting from login to default page:', defaultPage)
      return next(defaultPage)
    }
  }
  
  // 添加路由错误处理，如果路由加载失败将显示错误
  const handleRouteError = (error) => {
    console.error('路由加载错误:', error)
    
    // 如果组件加载失败，重定向到首页
    if (to.path !== '/admin/home') {
      next('/admin/home')
    } else {
      // 如果是首页加载失败，简单继续以避免无限循环
      next()
    }
  }
  
  next()
})

// 全局路由错误处理
router.onError((error) => {
  console.error('全局路由错误:', error)
})

export default router 