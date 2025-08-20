import { createRouter, createWebHistory } from 'vue-router'
import Login from '@/views/admin/Login.vue'
import Layout from '@/views/admin/Layout.vue'

// 使用异步组件加载
const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      redirect: '/admin/home'
    },
    {
      path: '/login',
      name: 'Login',
      component: Login,
      meta: {
        title: '登录 - 智慧食堂管理系统',
        transition: 'zoom'
      }
    },
    {
      path: '/admin',
      component: Layout,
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
          component: () => import('@/views/admin/MenuManagement.vue'),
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
        }
      ]
    }
  ]
})

// 路由守卫
router.beforeEach((to, from, next) => {
  if (to.meta.title) {
    document.title = to.meta.title
  }
  next()
})

export default router 